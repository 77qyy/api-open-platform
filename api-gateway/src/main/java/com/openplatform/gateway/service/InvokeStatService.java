package com.openplatform.gateway.service;

import com.openplatform.common.constant.RedisKeyConstant;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;

@Service
@Slf4j
public class InvokeStatService {

    private static final DateTimeFormatter DAY_FORMAT = DateTimeFormatter.ofPattern("yyyy-MM-dd");

    private final StringRedisTemplate stringRedisTemplate;

    public InvokeStatService(StringRedisTemplate stringRedisTemplate) {
        this.stringRedisTemplate = stringRedisTemplate;
    }

    public void recordSuccess(String method, String path) {
        incr(RedisKeyConstant.INVOKE_SUCCESS_PREFIX, method, path);
    }

    public void recordFail(String method, String path) {
        incr(RedisKeyConstant.INVOKE_FAIL_PREFIX, method, path);
    }

    private void incr(String prefix, String method, String path) {
        if (method == null || path == null || path.isEmpty()) {
            return;
        }
        String normalizedMethod = method.trim().toUpperCase();
        String day = LocalDate.now().format(DAY_FORMAT);
        // 例：invoke:stat:success:2026-03-26:GET:/api/open/name
        String key = prefix + day + ":" + normalizedMethod + ":" + path;
        try {
            stringRedisTemplate.opsForValue().increment(key);
            stringRedisTemplate.opsForSet().add(RedisKeyConstant.INVOKE_STAT_DIRTY_SET, key);
        } catch (Exception e) {
            // 统计挂了不能影响开放调用
            log.debug("写入调用统计失败: {}", e.getMessage());
        }
    }
}