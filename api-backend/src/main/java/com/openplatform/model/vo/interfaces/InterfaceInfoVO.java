package com.openplatform.model.vo.interfaces;

import lombok.Data;

import java.io.Serializable;
import java.util.Date;

/**
 * 接口目录 VO（列表摘要 / 文档详情共用）
 */
@Data
public class InterfaceInfoVO implements Serializable {

    private Long id;

    private String name;

    private String description;

    private String url;

    private String method;

    /** 0-下线 1-上线 */
    private Integer status;

    private String requestParams;

    private String responseParams;

    private String requestExample;

    private String responseExample;

    private Date createTime;

    private Date updateTime;

    private static final long serialVersionUID = 1L;
}
