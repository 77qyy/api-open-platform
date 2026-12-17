package com.openplatform.common.utils;

import cn.hutool.crypto.digest.HMac;
import cn.hutool.crypto.digest.HmacAlgorithm;
import cn.hutool.json.JSONObject;
import cn.hutool.json.JSONUtil;
import com.openplatform.common.constant.HeaderConstant;
import com.openplatform.common.constant.SignConstant;

import java.nio.charset.StandardCharsets;
import java.util.Map;
import java.util.TreeMap;

/**
 * 签名工具：参数字典排序后统一签名（SDK 与网关共用）。
 * <p>
 * 规则：
 * <ol>
 *   <li>收集业务参数 + accessKey + timestamp + nonce</li>
 *   <li>排除 sign、secretKey</li>
 *   <li>按参数名字典序排序，拼成 {@code key1=value1&key2=value2&...}</li>
 *   <li>使用 secretKey 做 HMAC-SHA256，输出小写十六进制</li>
 * </ol>
 * GET 的业务参数来自 query；POST/PUT/DELETE 来自 JSON body（一层字段）。
 */
public final class SignUtils {

    private SignUtils() {
    }

    /**
     * 生成签名。
     *
     * @param params    参与签名的参数（勿放入 sign / secretKey）
     * @param secretKey 密钥，仅作 HMAC key，不进入参数串
     */
    public static String genSign(Map<String, String> params, String secretKey) {
        if (secretKey == null || secretKey.isEmpty()) {
            throw new IllegalArgumentException("secretKey 不能为空");
        }
        String content = buildSignContent(params);
        HMac hmac = new HMac(HmacAlgorithm.HmacSHA256, secretKey.getBytes(StandardCharsets.UTF_8));
        return hmac.digestHex(content);
    }

    /**
     * 校验签名是否一致。
     */
    public static boolean verify(Map<String, String> params, String secretKey, String sign) {
        if (sign == null || sign.isEmpty()) {
            return false;
        }
        String expected = genSign(params, secretKey);
        return expected.equalsIgnoreCase(sign);
    }

    /**
     * 将参数按字典序拼接为待签名字符串。
     */
    public static String buildSignContent(Map<String, String> params) {
        if (params == null || params.isEmpty()) {
            return "";
        }
        TreeMap<String, String> sorted = new TreeMap<String, String>();
        for (Map.Entry<String, String> entry : params.entrySet()) {
            String key = entry.getKey();
            if (key == null || key.isEmpty()) {
                continue;
            }
            if (HeaderConstant.SIGN.equals(key) || HeaderConstant.SECRET_KEY.equals(key)) {
                continue;
            }
            String value = entry.getValue();
            if (value == null) {
                continue;
            }
            sorted.put(key, value);
        }
        StringBuilder sb = new StringBuilder();
        for (Map.Entry<String, String> entry : sorted.entrySet()) {
            if (sb.length() > 0) {
                sb.append(SignConstant.SIGN_SEPARATOR);
            }
            sb.append(entry.getKey()).append("=").append(entry.getValue());
        }
        return sb.toString();
    }

    /**
     * 把业务 Map 转为签名用的 String Map（null 跳过；复杂类型转 JSON 字符串）。
     */
    public static Map<String, String> toSignParams(Map<String, ?> bizParams) {
        Map<String, String> result = new TreeMap<String, String>();
        if (bizParams == null || bizParams.isEmpty()) {
            return result;
        }
        for (Map.Entry<String, ?> entry : bizParams.entrySet()) {
            String key = entry.getKey();
            Object value = entry.getValue();
            if (key == null || key.isEmpty() || value == null) {
                continue;
            }
            if (HeaderConstant.SIGN.equals(key) || HeaderConstant.SECRET_KEY.equals(key)) {
                continue;
            }
            result.put(key, formatValue(value));
        }
        return result;
    }

    /**
     * 解析 JSON 对象为扁平签名参数（仅一层；嵌套值转为 JSON 字符串）。
     */
    public static Map<String, String> parseJsonBodyParams(String jsonBody) {
        Map<String, String> result = new TreeMap<String, String>();
        if (jsonBody == null || jsonBody.trim().isEmpty()) {
            return result;
        }
        JSONObject obj = JSONUtil.parseObj(jsonBody);
        for (String key : obj.keySet()) {
            if (HeaderConstant.SIGN.equals(key) || HeaderConstant.SECRET_KEY.equals(key)) {
                continue;
            }
            Object value = obj.get(key);
            if (value == null) {
                continue;
            }
            result.put(key, formatValue(value));
        }
        return result;
    }

    private static String formatValue(Object value) {
        if (value instanceof String
                || value instanceof Number
                || value instanceof Boolean) {
            return String.valueOf(value);
        }
        return JSONUtil.toJsonStr(value);
    }
}
