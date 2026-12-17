package com.openplatform.model.vo.app;

import lombok.Data;

import java.io.Serializable;
import java.util.Date;

@Data
public class AppVO implements Serializable {

    private Long id;

    private String appDesc;

    private String accessKey;

    private Integer status;

    private Date createTime;

    private static final long serialVersionUID = 1L;
}
