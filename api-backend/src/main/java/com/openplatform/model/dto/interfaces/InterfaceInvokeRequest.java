package com.openplatform.model.dto.interfaces;

import lombok.Data;

import javax.validation.constraints.NotNull;
import java.io.Serializable;
import java.util.Map;

/**
 * 控制台在线调试：用户只传业务参数，后端签名后转发网关。
 */
@Data
public class InterfaceInvokeRequest implements Serializable {

    @NotNull(message = "应用 id 不能为空")
    private Long appId;

    @NotNull(message = "接口 id 不能为空")
    private Long interfaceId;

    /** 业务参数（GET=query，POST 等=JSON 一层字段）；可为空（如每日一言） */
    private Map<String, Object> params;

    private static final long serialVersionUID = 1L;
}
