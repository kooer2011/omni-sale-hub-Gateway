package com.example.demo.controller;

import com.example.demo.service.UserServiceClient;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import reactor.core.publisher.Mono;

import java.util.Map;

@RestController
@RequestMapping("/api/users")
@RequiredArgsConstructor
@Slf4j
public class UserController {

    private final UserServiceClient userServiceClient;

    @GetMapping
    public Mono<ResponseEntity<Object>> getAllUsers() {
        log.info("Gateway: Getting all users");
        return userServiceClient.get("/users", Object.class)
                .map(ResponseEntity::ok)
                .onErrorResume(error -> {
                    log.error("Error fetching users: {}", error.getMessage());
                    return Mono.just(ResponseEntity.status(500)
                            .body((Object) Map.of("error", "Failed to fetch users")));
                });
    }

    @GetMapping("/{id}")
    public Mono<ResponseEntity<Object>> getUserById(@PathVariable String id) {
        log.info("Gateway: Getting user by id: {}", id);
        return userServiceClient.get("/users/" + id, Object.class)
                .map(ResponseEntity::ok)
                .onErrorResume(error -> {
                    log.error("Error fetching user {}: {}", id, error.getMessage());
                    return Mono.just(ResponseEntity.status(500)
                            .body((Object) Map.of("error", "Failed to fetch user")));
                });
    }

    @PostMapping
    public Mono<ResponseEntity<Object>> createUser(@RequestBody Map<String, Object> userData) {
        log.info("Gateway: Creating new user");
        return userServiceClient.post("/users", userData, Object.class)
                .map(ResponseEntity::ok)
                .onErrorResume(error -> {
                    log.error("Error creating user: {}", error.getMessage());
                    return Mono.just(ResponseEntity.status(500)
                            .body((Object) Map.of("error", "Failed to create user")));
                });
    }

    @PutMapping("/{id}")
    public Mono<ResponseEntity<Object>> updateUser(@PathVariable String id, @RequestBody Map<String, Object> userData) {
        log.info("Gateway: Updating user: {}", id);
        return userServiceClient.put("/users/" + id, userData, Object.class)
                .map(ResponseEntity::ok)
                .onErrorResume(error -> {
                    log.error("Error updating user {}: {}", id, error.getMessage());
                    return Mono.just(ResponseEntity.status(500)
                            .body((Object) Map.of("error", "Failed to update user")));
                });
    }

    @DeleteMapping("/{id}")
    public Mono<ResponseEntity<Object>> deleteUser(@PathVariable String id) {
        log.info("Gateway: Deleting user: {}", id);
        return userServiceClient.delete("/users/" + id)
                .then(Mono.just(ResponseEntity.ok().body((Object) Map.of("message", "User deleted successfully"))))
                .onErrorResume(error -> {
                    log.error("Error deleting user {}: {}", id, error.getMessage());
                    return Mono.just(ResponseEntity.status(500)
                            .body((Object) Map.of("error", "Failed to delete user")));
                });
    }
}

