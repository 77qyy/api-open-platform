package com.openplatform.gateway.listener;

import com.alibaba.nacos.api.NacosFactory;
import com.alibaba.nacos.api.config.ConfigService;
import com.alibaba.nacos.api.config.listener.Listener;
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.openplatform.gateway.config.NacosProperties;
import com.openplatform.gateway.service.DynamicRouteService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.CommandLineRunner;
import org.springframework.cloud.gateway.route.RouteDefinition;
import org.springframework.stereotype.Component;
import org.springframework.util.StringUtils;

import java.util.Collections;
import java.util.List;
import java.util.concurrent.Executor;

/**
 * 启动时从 Nacos 拉取路由 JSON，并监听变更后全量同步到网关。
 */
@Component
@Slf4j
public class NacosRouteListener implements CommandLineRunner {

    private final NacosProperties nacosProperties;
    private final DynamicRouteService dynamicRouteService;
    private final ObjectMapper objectMapper;

    public NacosRouteListener(NacosProperties nacosProperties,
                              DynamicRouteService dynamicRouteService,
                              ObjectMapper objectMapper) {
        this.nacosProperties = nacosProperties;
        this.dynamicRouteService = dynamicRouteService;
        this.objectMapper = objectMapper;
    }

    @Override
    public void run(String... args) throws Exception {
        ConfigService configService = NacosFactory.createConfigService(nacosProperties.toClientProperties());
        String dataId = nacosProperties.getDataId();
        String group = nacosProperties.getGroup();

        applyConfig(configService.getConfig(dataId, group, nacosProperties.getTimeout()));

        configService.addListener(dataId, group, new Listener() {
            @Override
            public Executor getExecutor() {
                return null;
            }

            @Override
            public void receiveConfigInfo(String configInfo) {
                try {
                    applyConfig(configInfo);
                } catch (Exception e) {
                    log.error("Nacos 路由变更同步失败", e);
                }
            }
        });
        log.info("已监听 Nacos 路由配置 dataId={}, group={}", dataId, group);
    }

    private void applyConfig(String config) throws Exception {
        if (!StringUtils.hasText(config)) {
            log.warn("Nacos 路由配置为空，清空动态路由");
            dynamicRouteService.refresh(Collections.<RouteDefinition>emptyList());
            return;
        }
        List<RouteDefinition> routes = objectMapper.readValue(
                config, new TypeReference<List<RouteDefinition>>() {
                });
        dynamicRouteService.refresh(routes);
    }
}
