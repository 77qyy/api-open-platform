package com.openplatform.common.service;

/**
 * 用户调用额度内部服务（Dubbo，供网关扣减）
 */
public interface InnerUserQuotaService {

    /**
     * 是否还有剩余次数
     */
    boolean hasRemaining(Long userId);

    /**
     * 原子扣减 1 次（仅当 leftNum &gt; 0）
     *
     * @return true=扣减成功；false=次数不足或无额度记录
     */
    boolean deductOne(Long userId);
}
