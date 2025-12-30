package com.example.demo.controller;

import com.example.demo.service.OrderServiceClient;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import reactor.core.publisher.Mono;

import java.util.Map;

@RestController
@RequestMapping("/api/orders")
@RequiredArgsConstructor
@Slf4j
public class OrderController {

    private final OrderServiceClient orderServiceClient;

    @GetMapping
    public Mono<ResponseEntity<Object>> getAllOrders() {
        log.info("Gateway: Getting all orders");
        return orderServiceClient.get("/orders", Object.class)
                .map(ResponseEntity::ok)
                .onErrorResume(error -> {
                    log.error("Error fetching orders: {}", error.getMessage());
                    return Mono.just(ResponseEntity.status(500)
                            .body(Map.of("error", "Failed to fetch orders")));
                });
    }

    @GetMapping("/{id}")
    public Mono<ResponseEntity<Object>> getOrderById(@PathVariable String id) {
        log.info("Gateway: Getting order by id: {}", id);
        return orderServiceClient.get("/orders/" + id, Object.class)
                .map(ResponseEntity::ok)
                .onErrorResume(error -> {
                    log.error("Error fetching order {}: {}", id, error.getMessage());
                    return Mono.just(ResponseEntity.status(500)
                            .body(Map.of("error", "Failed to fetch order")));
                });
    }

    @PostMapping
    public Mono<ResponseEntity<Object>> createOrder(@RequestBody Map<String, Object> orderData) {
        log.info("Gateway: Creating new order");
        return orderServiceClient.post("/orders", orderData, Object.class)
                .map(ResponseEntity::ok)
                .onErrorResume(error -> {
                    log.error("Error creating order: {}", error.getMessage());
                    return Mono.just(ResponseEntity.status(500)
                            .body(Map.of("error", "Failed to create order")));
                });
    }

    @PutMapping("/{id}")
    public Mono<ResponseEntity<Object>> updateOrder(@PathVariable String id, @RequestBody Map<String, Object> orderData) {
        log.info("Gateway: Updating order: {}", id);
        return orderServiceClient.put("/orders/" + id, orderData, Object.class)
                .map(ResponseEntity::ok)
                .onErrorResume(error -> {
                    log.error("Error updating order {}: {}", id, error.getMessage());
                    return Mono.just(ResponseEntity.status(500)
                            .body(Map.of("error", "Failed to update order")));
                });
    }

    @DeleteMapping("/{id}")
    public Mono<ResponseEntity<Object>> deleteOrder(@PathVariable String id) {
        log.info("Gateway: Deleting order: {}", id);
        return orderServiceClient.delete("/orders/" + id)
                .then(Mono.just(ResponseEntity.ok().body((Object) Map.of("message", "Order deleted successfully"))))
                .onErrorResume(error -> {
                    log.error("Error deleting order {}: {}", id, error.getMessage());
                    return Mono.just(ResponseEntity.status(500)
                            .body((Object) Map.of("error", "Failed to delete order")));
                });
    }
}

