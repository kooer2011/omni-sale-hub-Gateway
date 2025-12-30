package com.example.demo.config;

import lombok.Data;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.context.annotation.Configuration;

import java.util.HashMap;
import java.util.Map;

@Configuration
@ConfigurationProperties(prefix = "services")
@Data
public class ServiceConfig {
    
    private Map<String, ServiceProperties> services = new HashMap<>();
    
    public ServiceProperties getUserService() {
        return services.get("user-service");
    }
    
    public ServiceProperties getProductService() {
        return services.get("product-service");
    }
    
    public ServiceProperties getOrderService() {
        return services.get("order-service");
    }
    
    @Data
    public static class ServiceProperties {
        private String url;
        private int timeout;
    }
}

