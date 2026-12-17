package com.openplatform.model.dto.app;

import lombok.Data;

import javax.validation.constraints.NotBlank;
import javax.validation.constraints.Size;
import java.io.Serializable;

@Data
public class AppAddRequest implements Serializable {

    @NotBlank(message = "应用描述不能为空")
    @Size(min = 1, max = 1024, message = "应用描述需在 1-1024 之间")
    private String appDesc;

    private static final long serialVersionUID = 1L;
}
