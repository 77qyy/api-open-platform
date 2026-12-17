package com.openplatform.gateway.filter;

import cn.hutool.json.JSONUtil;
import com.openplatform.common.constant.HeaderConstant;
import com.openplatform.common.model.vo.AppAuthVO;
import com.openplatform.common.service.InnerAppService;
import com.openplatform.common.service.InnerInterfaceInfoService;
import com.openplatform.common.service.InnerUserQuotaService;
import com.openplatform.common.utils.SignUtils;
import com.openplatform.gateway.service.InvokeStatService;
import com.openplatform.gateway.service.NonceService;
import org.apache.dubbo.config.annotation.DubboReference;
import org.springframework.cloud.gateway.filter.GatewayFilterChain;
import org.springframework.cloud.gateway.filter.GlobalFilter;
import org.springframework.core.Ordered;
import org.springframework.core.io.buffer.DataBuffer;
import org.springframework.core.io.buffer.DataBufferUtils;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpMethod;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.server.reactive.ServerHttpRequest;
import org.springframework.http.server.reactive.ServerHttpRequestDecorator;
import org.springframework.http.server.reactive.ServerHttpResponse;
import org.springframework.stereotype.Component;
import org.springframework.util.MultiValueMap;
import org.springframework.web.server.ServerWebExchange;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

import javax.annotation.Resource;
import java.nio.charset.StandardCharsets;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * 开放接口签名校验过滤器。
 * <p>
 * 仅拦截 /api/open/**。签名采用参数字典排序规则：
 * 业务参数（GET=query / 有 body 的方法=JSON 一层字段）+ accessKey + timestamp + nonce。
 * 验签通过且接口已上线后，校验用户剩余调用次数；上游 HTTP 2xx 成功后再原子扣减。
 */
@Component
public class ValidateFilter implements GlobalFilter, Ordered {

    private static final String OPEN_API_PREFIX = "/api/open/";
    private static final long TIMESTAMP_WINDOW_MS = 5 * 60 * 1000L;
    private static final int APP_STATUS_NORMAL = 1;

    @DubboReference
    private InnerAppService innerAppService;

    @DubboReference
    private InnerInterfaceInfoService innerInterfaceInfoService;

    @DubboReference
    private InnerUserQuotaService innerUserQuotaService;

    @Resource
    private NonceService nonceService;

    @Resource
    private InvokeStatService invokeStatService;

    @Override
    public Mono<Void> filter(ServerWebExchange exchange, GatewayFilterChain chain) {
        ServerHttpRequest request = exchange.getRequest();
        String path = request.getURI().getPath();
        if (path == null || !path.startsWith(OPEN_API_PREFIX)) {
            return chain.filter(exchange);
        }

        HttpHeaders headers = request.getHeaders();
        String accessKey = headers.getFirst(HeaderConstant.ACCESS_KEY);
        String nonce = headers.getFirst(HeaderConstant.NONCE);
        String timestamp = headers.getFirst(HeaderConstant.TIMESTAMP);
        String sign = headers.getFirst(HeaderConstant.SIGN);

        if (accessKey == null || nonce == null || timestamp == null || sign == null) {
            return unauthorized(exchange, "请求头缺少部分参数");
        }

        long ts;
        try {
            ts = Long.parseLong(timestamp);
        } catch (NumberFormatException e) {
            return unauthorized(exchange, "timestamp 格式错误");
        }
        if (Math.abs(System.currentTimeMillis() - ts) > TIMESTAMP_WINDOW_MS) {
            return unauthorized(exchange, "当前请求已过期");
        }

        AppAuthVO appAuthVO;
        try {
            appAuthVO = innerAppService.getSecretKeyByAccessKey(accessKey);
        } catch (Exception e) {
            return unauthorized(exchange, "鉴权服务暂时不可用");
        }
        if (appAuthVO == null) {
            return unauthorized(exchange, "accessKey不存在");
        }
        if (appAuthVO.getStatus() == null || appAuthVO.getStatus() != APP_STATUS_NORMAL) {
            return unauthorized(exchange, "应用已禁用或不可用");
        }
        if (appAuthVO.getUserId() == null) {
            return unauthorized(exchange, "应用未绑定用户");
        }

        HttpMethod method = request.getMethod();
        String httpMethod = method == null ? "" : method.name();
        try {
            if (!innerInterfaceInfoService.isOnline(path, httpMethod)) {
                return unauthorized(exchange, "接口不存在或已下线");
            }
        } catch (Exception e) {
            return unauthorized(exchange, "接口目录服务暂时不可用");
        }

        // GET：无 body，业务参数在 query，直接验签放行
        if (method == HttpMethod.GET) {
            Map<String, String> signParams = buildSignParams(accessKey, timestamp, nonce,
                    collectQueryParams(request), null);
            if (!SignUtils.verify(signParams, appAuthVO.getSecretKey(), sign)) {
                return unauthorized(exchange, "签名不一致");
            }
            if (!nonceService.tryUse(accessKey, nonce)) {
                return unauthorized(exchange, "请求重复，nonce 已使用");
            }
            return checkQuotaAndForward(exchange, chain, appAuthVO.getUserId(), httpMethod, path);
        }

        // POST / PUT / DELETE：读 body → 验签 → 写回
        final Long userId = appAuthVO.getUserId();
        return DataBufferUtils.join(request.getBody())
                .map(dataBuffer -> {
                    byte[] bytes = new byte[dataBuffer.readableByteCount()];
                    dataBuffer.read(bytes);
                    DataBufferUtils.release(dataBuffer);
                    return bytes;
                })
                .defaultIfEmpty(new byte[0])
                .flatMap(bytes -> {
                    String body = new String(bytes, StandardCharsets.UTF_8);
                    Map<String, String> signParams = buildSignParams(accessKey, timestamp, nonce,
                            collectQueryParams(request), body);
                    if (!SignUtils.verify(signParams, appAuthVO.getSecretKey(), sign)) {
                        return unauthorized(exchange, "签名不一致");
                    }
                    if (!nonceService.tryUse(accessKey, nonce)) {
                        return unauthorized(exchange, "请求重复，nonce 已使用");
                    }

                    HttpHeaders newHeaders = new HttpHeaders();
                    newHeaders.putAll(request.getHeaders());
                    newHeaders.remove(HttpHeaders.TRANSFER_ENCODING);
                    newHeaders.setContentLength(bytes.length);

                    ServerHttpRequest newRequest = new ServerHttpRequestDecorator(request) {
                        @Override
                        public HttpHeaders getHeaders() {
                            return newHeaders;
                        }

                        @Override
                        public Flux<DataBuffer> getBody() {
                            if (bytes.length == 0) {
                                return Flux.empty();
                            }
                            return Flux.defer(() ->
                                    Flux.just(exchange.getResponse().bufferFactory().wrap(bytes)));
                        }
                    };
                    return checkQuotaAndForward(exchange.mutate().request(newRequest).build(), chain, userId, httpMethod, path);
                });
    }

    /**
     * 转发前检查剩余次数；上游 HTTP 2xx 后再原子扣减。
     */
    private Mono<Void> checkQuotaAndForward(ServerWebExchange exchange, GatewayFilterChain chain, Long userId, String method, String path) {
        try {
            if (!innerUserQuotaService.hasRemaining(userId)) {
                return unauthorized(exchange, "调用次数不足");
            }
        } catch (Exception e) {
            return unauthorized(exchange, "额度服务暂时不可用");
        }
        return chain.filter(exchange).then(Mono.fromRunnable(new Runnable() {
            @Override
            public void run() {
                HttpStatus status = exchange.getResponse().getStatusCode();
                boolean success = status != null && status.is2xxSuccessful();
                if (success) {
                    try {
                        innerUserQuotaService.deductOne(userId);
                    } catch (Exception ignored) {
                        // 扣减失败不影响已成功响应
                    }
                    invokeStatService.recordSuccess(method, path);
                } else {
                    invokeStatService.recordFail(method, path);
                }
            }
        }));
    }

    private Map<String, String> buildSignParams(String accessKey, String timestamp, String nonce,
                                                Map<String, String> queryParams, String jsonBody) {
        Map<String, String> signParams = new HashMap<String, String>(16);
        if (queryParams != null) {
            signParams.putAll(queryParams);
        }
        if (jsonBody != null && !jsonBody.isEmpty()) {
            signParams.putAll(SignUtils.parseJsonBodyParams(jsonBody));
        }
        signParams.put(HeaderConstant.ACCESS_KEY, accessKey);
        signParams.put(HeaderConstant.TIMESTAMP, timestamp);
        signParams.put(HeaderConstant.NONCE, nonce);
        return signParams;
    }

    private Map<String, String> collectQueryParams(ServerHttpRequest request) {
        Map<String, String> result = new HashMap<String, String>(8);
        MultiValueMap<String, String> queryParams = request.getQueryParams();
        if (queryParams == null || queryParams.isEmpty()) {
            return result;
        }
        for (Map.Entry<String, List<String>> entry : queryParams.entrySet()) {
            String key = entry.getKey();
            List<String> values = entry.getValue();
            if (key == null || values == null || values.isEmpty() || values.get(0) == null) {
                continue;
            }
            if (HeaderConstant.SIGN.equals(key) || HeaderConstant.SECRET_KEY.equals(key)) {
                continue;
            }
            result.put(key, values.get(0));
        }
        return result;
    }

    private Mono<Void> unauthorized(ServerWebExchange exchange, String message) {
        ServerHttpResponse response = exchange.getResponse();
        response.setStatusCode(HttpStatus.UNAUTHORIZED);
        response.getHeaders().setContentType(MediaType.APPLICATION_JSON);
        Map<String, Object> result = new HashMap<String, Object>(4);
        result.put("code", 40100);
        result.put("message", message);
        byte[] bytes = JSONUtil.toJsonStr(result).getBytes(StandardCharsets.UTF_8);
        DataBuffer buffer = response.bufferFactory().wrap(bytes);
        return response.writeWith(Mono.just(buffer));
    }

    @Override
    public int getOrder() {
        return -100;
    }
}
