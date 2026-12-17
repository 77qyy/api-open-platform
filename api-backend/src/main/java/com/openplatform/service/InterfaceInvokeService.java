package com.openplatform.service;

import com.openplatform.model.dto.interfaces.InterfaceInvokeRequest;
import com.openplatform.model.vo.interfaces.InterfaceInvokeVO;

public interface InterfaceInvokeService {

    /**
     * 使用用户自己的应用密钥签名，经网关调用开放接口。
     */
    InterfaceInvokeVO invoke(InterfaceInvokeRequest request, Long userId);
}
