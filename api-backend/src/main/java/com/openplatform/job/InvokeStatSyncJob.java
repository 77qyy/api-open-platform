package com.openplatform.job;

import com.openplatform.common.constant.RedisKeyConstant;
import com.openplatform.service.InterfaceInvokeStatService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import javax.annotation.Resource;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Set;

/**
 * 每分钟把 Redis 调用计数离线汇总进 MySQL。
 */
@Component
@Slf4j
public class InvokeStatSyncJob {

    @Resource
    private StringRedisTemplate stringRedisTemplate;

    @Resource
    private InterfaceInvokeStatService interfaceInvokeStatService;

    @Scheduled(cron = "0 * * * * ?")
    public synchronized void sync() {
        Set<String> dirtyKeys = stringRedisTemplate.opsForSet()
                .members(RedisKeyConstant.INVOKE_STAT_DIRTY_SET);
        if (dirtyKeys == null || dirtyKeys.isEmpty()) {
            return;
        }

        SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd");
        for (String key : dirtyKeys) {
            try {
                // 取出当前累计值并清零（避免漏计：先 get 再减；演示可用 getAndDelete）
                String raw = stringRedisTemplate.opsForValue().getAndDelete(key);
                stringRedisTemplate.opsForSet().remove(RedisKeyConstant.INVOKE_STAT_DIRTY_SET, key);

                if (raw == null || raw.isEmpty()) {
                    continue;
                }
                long delta = Long.parseLong(raw);
                if (delta <= 0) {
                    continue;
                }

                // invoke:stat:success:2026-03-26:GET:/api/open/name
                String[] parts = key.split(":", 6);
                if (parts.length < 6) {
                    log.warn("无法解析统计 key: {}", key);
                    continue;
                }
                // parts: invoke, stat, success|fail, date, METHOD, path
                String type = parts[2];
                Date statDate = sdf.parse(parts[3]);
                String method = parts[4];
                String path = parts[5];

                long success = "success".equals(type) ? delta : 0L;
                long fail = "fail".equals(type) ? delta : 0L;
                interfaceInvokeStatService.addCount(path, method, statDate, success, fail);
            } catch (Exception e) {
                log.error("同步调用统计失败, key={}", key, e);
            }
        }
    }
}