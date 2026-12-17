package com.openplatform.service.impl;

import cn.hutool.core.lang.UUID;
import cn.hutool.core.util.URLUtil;
import cn.hutool.http.HttpRequest;
import cn.hutool.http.HttpResponse;
import cn.hutool.json.JSONUtil;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.openplatform.common.ErrorCode;
import com.openplatform.common.constant.HeaderConstant;
import com.openplatform.common.utils.SignUtils;
import com.openplatform.exception.ThrowUtils;
import com.openplatform.mapper.AppMapper;
import com.openplatform.mapper.InterfaceInfoMapper;
import com.openplatform.model.dto.interfaces.InterfaceInvokeRequest;
import com.openplatform.model.entity.App;
import com.openplatform.model.entity.InterfaceInfo;
import com.openplatform.model.enums.InterfaceStatusEnum;
import com.openplatform.model.vo.interfaces.InterfaceInvokeVO;
import com.openplatform.service.InterfaceInvokeService;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.nio.charset.StandardCharsets;
import java.util.HashMap;
import java.util.Map;

@Service
@Slf4j
public class InterfaceInvokeServiceImpl implements InterfaceInvokeService {

    private static final int APP_STATUS_NORMAL = 1;
    private static final String CONTENT_TYPE_JSON = "application/json;charset=UTF-8";

    @Value("${open.gateway-host:http://127.0.0.1:8080}")
    private String gatewayHost;

    @Resource
    private AppMapper appMapper;

    @Resource
    private InterfaceInfoMapper interfaceInfoMapper;

    @Override
    public InterfaceInvokeVO invoke(InterfaceInvokeRequest request, Long userId) {
        ThrowUtils.throwIf(request == null || userId == null, ErrorCode.PARAMS_ERROR);

        App app = appMapper.selectOne(new QueryWrapper<App>()
                .eq("id", request.getAppId())
                .eq("userId", userId));
        ThrowUtils.throwIf(app == null, ErrorCode.NOT_FOUND_ERROR, "应用不存在或无权使用");
        ThrowUtils.throwIf(app.getStatus() == null || app.getStatus() != APP_STATUS_NORMAL,
                ErrorCode.FORBIDDEN_ERROR, "应用未启用，无法调用");

        InterfaceInfo info = interfaceInfoMapper.selectById(request.getInterfaceId());
        ThrowUtils.throwIf(info == null, ErrorCode.NOT_FOUND_ERROR, "接口不存在");
        ThrowUtils.throwIf(info.getStatus() == null
                        || info.getStatus() != InterfaceStatusEnum.ONLINE.getValue(),
                ErrorCode.FORBIDDEN_ERROR, "接口未上线，无法调用");
        ThrowUtils.throwIf(StringUtils.isAnyBlank(info.getUrl(), info.getMethod()),
                ErrorCode.PARAMS_ERROR, "接口 url/method 配置不完整");

        String method = info.getMethod().trim().toUpperCase();
        Map<String, Object> bizParams = request.getParams() == null
                ? new HashMap<String, Object>()
                : request.getParams();

        Map<String, String> signBiz = SignUtils.toSignParams(bizParams);
        String timestamp = String.valueOf(System.currentTimeMillis());
        String nonce = UUID.randomUUID().toString(true);

        Map<String, String> signParams = new HashMap<String, String>(16);
        signParams.putAll(signBiz);
        signParams.put(HeaderConstant.ACCESS_KEY, app.getAccessKey());
        signParams.put(HeaderConstant.TIMESTAMP, timestamp);
        signParams.put(HeaderConstant.NONCE, nonce);
        String sign = SignUtils.genSign(signParams, app.getSecretKey());

        Map<String, String> headers = new HashMap<String, String>(8);
        headers.put(HeaderConstant.ACCESS_KEY, app.getAccessKey());
        headers.put(HeaderConstant.TIMESTAMP, timestamp);
        headers.put(HeaderConstant.NONCE, nonce);
        headers.put(HeaderConstant.SIGN, sign);
        headers.put(HeaderConstant.CONTENT_TYPE, CONTENT_TYPE_JSON);

        String host = gatewayHost.endsWith("/")
                ? gatewayHost.substring(0, gatewayHost.length() - 1)
                : gatewayHost;
        String path = info.getUrl().startsWith("/") ? info.getUrl() : "/" + info.getUrl();
        String url = host + path;
        String jsonBody = null;

        if ("GET".equals(method) || "DELETE".equals(method)) {
            if (!bizParams.isEmpty()) {
                url = url + "?" + URLUtil.buildQuery(bizParams, StandardCharsets.UTF_8);
            }
        } else {
            jsonBody = JSONUtil.toJsonStr(bizParams);
        }

        HttpRequest httpRequest;
        if ("GET".equals(method)) {
            httpRequest = HttpRequest.get(url);
        } else if ("POST".equals(method)) {
            httpRequest = HttpRequest.post(url).body(jsonBody);
        } else if ("PUT".equals(method)) {
            httpRequest = HttpRequest.put(url).body(jsonBody);
        } else if ("DELETE".equals(method)) {
            httpRequest = HttpRequest.delete(url);
            if (jsonBody != null) {
                httpRequest.body(jsonBody);
            }
        } else {
            throw new com.openplatform.exception.BusinessException(ErrorCode.PARAMS_ERROR, "不支持的 method: " + method);
        }
        httpRequest.addHeaders(headers).timeout(15000);

        HttpResponse response = null;
        try {
            response = httpRequest.execute();
            InterfaceInvokeVO vo = new InterfaceInvokeVO();
            vo.setHttpStatus(response.getStatus());
            vo.setRequestUrl(url);
            vo.setMethod(method);
            vo.setBody(response.body());
            return vo;
        } finally {
            if (response != null) {
                response.close();
            }
        }
    }
}
