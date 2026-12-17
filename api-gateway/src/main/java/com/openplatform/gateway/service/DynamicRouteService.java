package com.openplatform.gateway.service;

import lombok.extern.slf4j.Slf4j;
import org.springframework.cloud.gateway.event.RefreshRoutesEvent;
import org.springframework.cloud.gateway.route.RouteDefinition;
import org.springframework.cloud.gateway.route.RouteDefinitionWriter;
import org.springframework.cloud.gateway.support.NotFoundException;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.stereotype.Service;
import reactor.core.publisher.Mono;

import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;

/**
 * 动态路由增删：save 覆盖写入；全量 refresh 时删除 Nacos 中已移除的路由。
 */
@Service
@Slf4j
public class DynamicRouteService {

    private final RouteDefinitionWriter routeDefinitionWriter;
    private final ApplicationEventPublisher publisher;
    /** 仅记录由 Nacos 下发的动态路由 id，避免误删 yml 静态路由 */
    private final Set<String> dynamicRouteIds = ConcurrentHashMap.newKeySet();

    public DynamicRouteService(RouteDefinitionWriter routeDefinitionWriter,
                               ApplicationEventPublisher publisher) {
        this.routeDefinitionWriter = routeDefinitionWriter;
        this.publisher = publisher;
    }

    /**
     * 按 Nacos 最新列表全量同步：upsert 新路由，删除已不在列表中的动态路由，最后刷新一次。
     */
    public synchronized void refresh(List<RouteDefinition> definitions) {
        Set<String> nextIds = new HashSet<String>();
        if (definitions != null) {
            for (RouteDefinition definition : definitions) {
                if (definition == null || definition.getId() == null) {
                    continue;
                }
                save(definition);
                nextIds.add(definition.getId());
            }
        }
        for (String oldId : dynamicRouteIds) {
            if (!nextIds.contains(oldId)) {
                deleteQuietly(oldId);
            }
        }
        dynamicRouteIds.clear();
        dynamicRouteIds.addAll(nextIds);
        publisher.publishEvent(new RefreshRoutesEvent(this));
        log.info("动态路由已同步，共 {} 条: {}", dynamicRouteIds.size(), dynamicRouteIds);
    }

    public void save(RouteDefinition definition) {
        routeDefinitionWriter.save(Mono.just(definition)).block();
        log.debug("保存路由 {}", definition.getId());
    }

    public void deleteQuietly(String routeId) {
        routeDefinitionWriter.delete(Mono.just(routeId))
                .onErrorResume(NotFoundException.class, e -> Mono.empty())
                .block();
        log.info("删除动态路由 {}", routeId);
    }
}
