package com.openplatform.gateway.config;

import com.alibaba.nacos.api.PropertyKeyConst;
import lombok.Data;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.context.annotation.Configuration;
import org.springframework.util.StringUtils;

import java.util.Properties;

/**
 * 动态路由在 Nacos 配置中心的连接与定位信息（仅 serverAddr/namespace 用于创建客户端）。
 */
@Data
@Configuration
@ConfigurationProperties(prefix = "gateway.nacos")
public class NacosProperties {

    private String serverAddr = "localhost:8848";

    /** 默认 public 命名空间请留空，不要填 "public" */
    private String namespace = "";

    private String dataId = "gateway-routes.json";

    private String group = "DEFAULT_GROUP";

    private long timeout = 5000L;

    public Properties toClientProperties() {
        Properties properties = new Properties();
        properties.put(PropertyKeyConst.SERVER_ADDR, serverAddr);
        if (StringUtils.hasText(namespace)) {
            properties.put(PropertyKeyConst.NAMESPACE, namespace.trim());
        }
        return properties;
    }
}
