package com.openplatform.model.dto.app;

import lombok.Data;

import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;
import java.io.Serializable;

@Data
public class AppUpdateRequest implements Serializable {

    @NotNull(message = "id不能为空")
    private Long id;

    @NotBlank(message = "应用描述不能为空")
    private String appDesc;

    private Long userId;

    private static final long serialVersionUID = 1L;
}
