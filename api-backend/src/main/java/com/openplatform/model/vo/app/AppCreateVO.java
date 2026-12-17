package com.openplatform.model.vo.app;

import lombok.Data;

import java.io.Serializable;

@Data
public class AppCreateVO implements Serializable {

    private String accessKey;

    private String secretKey;

    private static final long serialVersionUID = 1L;
}
