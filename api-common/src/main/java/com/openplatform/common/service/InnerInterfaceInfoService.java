package com.openplatform.common.service;

/**
 * 接口目录内部服务（Dubbo，供网关校验上下线）
 */
public interface InnerInterfaceInfoService {

    /**
     * 判断开放接口是否存在且已上线
     *
     * @param url    请求 path，如 /api/open/name
     * @param method HTTP 方法，如 GET
     * @return true=可调用；false=不存在或已下线
     */
    boolean isOnline(String url, String method);
}
