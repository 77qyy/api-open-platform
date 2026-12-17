package com.openplatform.model.vo.quota;

import lombok.Data;

import java.io.Serializable;

/**
 * 用户调用额度
 */
@Data
public class UserQuotaVO implements Serializable {

    private Long userId;

    private Integer totalNum;

    private Integer leftNum;

    private static final long serialVersionUID = 1L;
}
