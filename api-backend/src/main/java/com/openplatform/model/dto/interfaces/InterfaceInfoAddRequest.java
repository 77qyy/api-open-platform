package com.openplatform.model.dto.interfaces;

import lombok.Data;

import javax.validation.constraints.NotBlank;
import java.io.Serializable;

@Data
public class InterfaceInfoAddRequest implements Serializable {

    @NotBlank(message = "接口名称不能为空")
    private String name;

    private String description;

    @NotBlank(message = "接口路径不能为空")
    private String url;

    @NotBlank(message = "请求方法不能为空")
    private String method;

    private String requestParams;

    private String responseParams;

    private String requestExample;

    private String responseExample;

    private static final long serialVersionUID = 1L;
}
