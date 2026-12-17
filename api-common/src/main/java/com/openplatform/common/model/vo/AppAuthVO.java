package com.openplatform.common.model.vo;

import lombok.Data;

import java.io.Serializable;

/**
 * 应用鉴权信息（按 accessKey 查询，供网关验签使用）
 */
@Data
public class AppAuthVO implements Serializable {

    private Long id;

    private String accessKey;

    private String secretKey;

    private Integer status;

    /** 应用所属用户，供网关扣减调用额度 */
    private Long userId;

    private static final long serialVersionUID = 1L;
}
