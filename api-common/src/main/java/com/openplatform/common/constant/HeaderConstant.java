package com.openplatform.common.constant;

/**
 * 开放平台签名相关请求头名称（SDK 与网关约定一致）
 */
public final class HeaderConstant {

    private HeaderConstant() {
    }

    public static final String ACCESS_KEY = "accessKey";
    public static final String SECRET_KEY = "secretKey";
    public static final String TIMESTAMP = "timestamp";
    public static final String NONCE = "nonce";
    public static final String SIGN = "sign";
    public static final String CONTENT_TYPE = "Content-Type";
}
