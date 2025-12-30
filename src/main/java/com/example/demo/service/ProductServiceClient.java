package com.example.demo.service;

import com.example.demo.config.ServiceConfig;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.web.reactive.function.client.WebClient;
import reactor.core.publisher.Mono;

import java.time.Duration;

@Service
@RequiredArgsConstructor
@Slf4j
public class ProductServiceClient {

    private final WebClient.Builder webClientBuilder;
    private final ServiceConfig serviceConfig;

    public <T> Mono<T> get(String path, Class<T> responseType) {
        ServiceConfig.ServiceProperties config = serviceConfig.getProductService();
        
        log.debug("Calling Product Service: GET {}{}", config.getUrl(), path);
        
        return webClientBuilder.build()
                .get()
                .uri(config.getUrl() + path)
                .retrieve()
                .bodyToMono(responseType)
                .timeout(Duration.ofMillis(config.getTimeout()))
                .doOnError(error -> log.error("Error calling Product Service: {}", error.getMessage()));
    }

    public <T, R> Mono<R> post(String path, T body, Class<R> responseType) {
        ServiceConfig.ServiceProperties config = serviceConfig.getProductService();
        
        log.debug("Calling Product Service: POST {}{}", config.getUrl(), path);
        
        return webClientBuilder.build()
                .post()
                .uri(config.getUrl() + path)
                .bodyValue(body)
                .retrieve()
                .bodyToMono(responseType)
                .timeout(Duration.ofMillis(config.getTimeout()))
                .doOnError(error -> log.error("Error calling Product Service: {}", error.getMessage()));
    }

    public <T, R> Mono<R> put(String path, T body, Class<R> responseType) {
        ServiceConfig.ServiceProperties config = serviceConfig.getProductService();
        
        log.debug("Calling Product Service: PUT {}{}", config.getUrl(), path);
        
        return webClientBuilder.build()
                .put()
                .uri(config.getUrl() + path)
                .bodyValue(body)
                .retrieve()
                .bodyToMono(responseType)
                .timeout(Duration.ofMillis(config.getTimeout()))
                .doOnError(error -> log.error("Error calling Product Service: {}", error.getMessage()));
    }

    public Mono<Void> delete(String path) {
        ServiceConfig.ServiceProperties config = serviceConfig.getProductService();
        
        log.debug("Calling Product Service: DELETE {}{}", config.getUrl(), path);
        
        return webClientBuilder.build()
                .delete()
                .uri(config.getUrl() + path)
                .retrieve()
                .bodyToMono(Void.class)
                .timeout(Duration.ofMillis(config.getTimeout()))
                .doOnError(error -> log.error("Error calling Product Service: {}", error.getMessage()));
    }
}

