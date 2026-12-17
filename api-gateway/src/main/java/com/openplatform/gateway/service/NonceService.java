package com.openplatform.gateway.service;

import lombok.extern.slf4j.Slf4j;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Service;

import java.util.concurrent.TimeUnit;

@Service
@Slf4j
public class NonceService {

    /** 与时间窗一致，例如 5 分钟 */
    private static final long NONCE_TTL_SECONDS = 5 * 60;

    private final StringRedisTemplate stringRedisTemplate;

    public NonceService(StringRedisTemplate stringRedisTemplate) {
        this.stringRedisTemplate = stringRedisTemplate;
    }

    /**
     * 尝试占用 nonce。
     *
     * @return true = 首次使用，已写入 Redis；false = 已用过（重放）
     */
    public boolean tryUse(String accessKey, String nonce) {
        String key = "nonce:" + accessKey + ":" + nonce;
        Boolean success = stringRedisTemplate.opsForValue()
                .setIfAbsent(key, "1", NONCE_TTL_SECONDS, TimeUnit.SECONDS);
        return Boolean.TRUE.equals(success);
    }
}
