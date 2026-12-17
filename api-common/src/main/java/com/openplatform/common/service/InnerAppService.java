package com.openplatform.common.service;

import com.openplatform.common.model.vo.AppAuthVO;

/**
 * 应用内部服务（Dubbo 共用接口，供网关等模块远程调用）
 */
public interface InnerAppService {

    /**
     * 根据 accessKey 查询应用鉴权信息（含 secretKey、status）
     *
     * @param accessKey 访问密钥
     * @return 鉴权信息，不存在时返回 null
     */
    AppAuthVO getSecretKeyByAccessKey(String accessKey);
}
