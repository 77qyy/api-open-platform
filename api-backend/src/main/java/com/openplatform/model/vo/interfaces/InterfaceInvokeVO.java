package com.openplatform.model.vo.interfaces;

import lombok.Data;

import java.io.Serializable;

/**
 * 在线调试调用结果
 */
@Data
public class InterfaceInvokeVO implements Serializable {

    /** 网关返回的 HTTP 状态码 */
    private Integer httpStatus;

    /** 实际请求的完整 URL */
    private String requestUrl;

    /** HTTP 方法 */
    private String method;

    /** 响应原文 */
    private String body;

    private static final long serialVersionUID = 1L;
}
