package com.openplatform.gateway.service;

import com.openplatform.gateway.config.RateLimitProperties;
import lombok.extern.slf4j.Slf4j;
import org.springframework.core.io.ClassPathResource;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.data.redis.core.script.DefaultRedisScript;
import org.springframework.scripting.support.ResourceScriptSource;
import org.springframework.stereotype.Service;

import java.util.Collections;
import java.util.Iterator;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

@Service
@Slf4j
public class TokenBucketRateLimiter {

    private static final String KEY_PREFIX = "rate:tb:";

    private final StringRedisTemplate stringRedisTemplate;
    private final RateLimitProperties properties;
    private final DefaultRedisScript<Long> redisScript;

    /** 本地降级：dimension -> 桶状态 */
    private final ConcurrentHashMap<String, LocalBucket> localBuckets =
            new ConcurrentHashMap<String, LocalBucket>();

    public TokenBucketRateLimiter(StringRedisTemplate stringRedisTemplate,
                                  RateLimitProperties properties) {
        this.stringRedisTemplate = stringRedisTemplate;
        this.properties = properties;
        this.redisScript = buildScript();
    }

    public boolean tryAcquire(String dimension) {
        if (!properties.isEnabled()) {
            return true;
        }
        if (dimension == null || dimension.isEmpty()) {
            dimension = "anonymous";
        }
        try {
            return tryAcquireByRedis(dimension);
        } catch (Exception e) {
            log.warn("Redis 令牌桶不可用，降级本地限流: {}", e.getMessage());
            if (!properties.isLocalFallbackEnabled()) {
                return false;
            }
            return tryAcquireByLocal(dimension);
        }
    }

    // 后面补三个方法：buildScript / tryAcquireByRedis / tryAcquireByLocal
    private DefaultRedisScript<Long> buildScript() {
        DefaultRedisScript<Long> script = new DefaultRedisScript<Long>();
        script.setResultType(Long.class);
        // 从 classpath 读取 lua/token_bucket.lua
        script.setScriptSource(
                new ResourceScriptSource(new ClassPathResource("lua/token_bucket.lua"))
        );
        return script;
    }

    private boolean tryAcquireByRedis(String dimension) {
        String key = KEY_PREFIX + dimension;
        Long allowed = stringRedisTemplate.execute(
                redisScript,
                Collections.singletonList(key),
                String.valueOf(properties.getReplenishRate()),
                String.valueOf(properties.getBurstCapacity()),
                String.valueOf(Math.max(properties.getRequestedTokens(), 1)),
                String.valueOf(System.currentTimeMillis())
        );
        return allowed != null && allowed == 1L;
    }

    private static final class LocalBucket {
        private double tokens;
        private long timestamp;

        private LocalBucket(double tokens, long timestamp) {
            this.tokens = tokens;
            this.timestamp = timestamp;
        }
    }

    private boolean tryAcquireByLocal(String dimension) {
        long now = System.currentTimeMillis();
        int rate = Math.max(properties.getReplenishRate(), 1);
        int capacity = Math.max(properties.getBurstCapacity(), rate);
        int requested = Math.max(properties.getRequestedTokens(), 1);

        // 偶尔清理，避免 map 无限涨
        if (localBuckets.size() > 10000) {
            localBuckets.clear();
        }

        LocalBucket bucket = localBuckets.computeIfAbsent(
                dimension, k -> new LocalBucket(capacity, now));

        synchronized (bucket) {
            double delta = Math.max(0, now - bucket.timestamp);
            bucket.tokens = Math.min(capacity, bucket.tokens + delta * rate / 1000.0);
            bucket.timestamp = now;
            if (bucket.tokens >= requested) {
                bucket.tokens -= requested;
                return true;
            }
            return false;
        }
    }
}