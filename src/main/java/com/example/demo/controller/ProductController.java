package com.example.demo.controller;

import com.example.demo.service.ProductServiceClient;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import reactor.core.publisher.Mono;

import java.util.Map;

@RestController
@RequestMapping("/api/products")
@RequiredArgsConstructor
@Slf4j
public class ProductController {

    private final ProductServiceClient productServiceClient;

    @GetMapping
    public Mono<ResponseEntity<Object>> getAllProducts() {
        log.info("Gateway: Getting all products");
        return productServiceClient.get("/products", Object.class)
                .map(ResponseEntity::ok)
                .onErrorResume(error -> {
                    log.error("Error fetching products: {}", error.getMessage());
                    return Mono.just(ResponseEntity.status(500)
                            .body(Map.of("error", "Failed to fetch products")));
                });
    }

    @GetMapping("/{id}")
    public Mono<ResponseEntity<Object>> getProductById(@PathVariable String id) {
        log.info("Gateway: Getting product by id: {}", id);
        return productServiceClient.get("/products/" + id, Object.class)
                .map(ResponseEntity::ok)
                .onErrorResume(error -> {
                    log.error("Error fetching product {}: {}", id, error.getMessage());
                    return Mono.just(ResponseEntity.status(500)
                            .body(Map.of("error", "Failed to fetch product")));
                });
    }

    @PostMapping
    public Mono<ResponseEntity<Object>> createProduct(@RequestBody Map<String, Object> productData) {
        log.info("Gateway: Creating new product");
        return productServiceClient.post("/products", productData, Object.class)
                .map(ResponseEntity::ok)
                .onErrorResume(error -> {
                    log.error("Error creating product: {}", error.getMessage());
                    return Mono.just(ResponseEntity.status(500)
                            .body(Map.of("error", "Failed to create product")));
                });
    }

    @PutMapping("/{id}")
    public Mono<ResponseEntity<Object>> updateProduct(@PathVariable String id, @RequestBody Map<String, Object> productData) {
        log.info("Gateway: Updating product: {}", id);
        return productServiceClient.put("/products/" + id, productData, Object.class)
                .map(ResponseEntity::ok)
                .onErrorResume(error -> {
                    log.error("Error updating product {}: {}", id, error.getMessage());
                    return Mono.just(ResponseEntity.status(500)
                            .body(Map.of("error", "Failed to update product")));
                });
    }

    @DeleteMapping("/{id}")
    public Mono<ResponseEntity<Object>> deleteProduct(@PathVariable String id) {
        log.info("Gateway: Deleting product: {}", id);
        return productServiceClient.delete("/products/" + id)
                .then(Mono.just(ResponseEntity.ok().body((Object) Map.of("message", "Product deleted successfully"))))
                .onErrorResume(error -> {
                    log.error("Error deleting product {}: {}", id, error.getMessage());
                    return Mono.just(ResponseEntity.status(500)
                            .body((Object) Map.of("error", "Failed to delete product")));
                });
    }
}

