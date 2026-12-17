package com.openplatform.gateway.config;

import lombok.Data;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.stereotype.Component;

@Data
@Component
@ConfigurationProperties(prefix = "gateway.rate-limit")
public class RateLimitProperties {

    /** 是否开启限流 */
    private boolean enabled = true;

    /** 每秒放入令牌数 */
    private int replenishRate = 10;

    /** 桶最大容量 */
    private int burstCapacity = 20;

    /** 每次请求消耗令牌数 */
    private int requestedTokens = 1;

    /** Redis 故障时是否降级本地令牌桶 */
    private boolean localFallbackEnabled = true;
}