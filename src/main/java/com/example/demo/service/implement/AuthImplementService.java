package com.example.demo.service.implement;

import com.example.demo.dto.AuthResponse;
import com.example.demo.dto.LoginRequest;
import com.example.demo.service.AuthService;
import com.example.demo.util.JwtUtil;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
@Slf4j
public class AuthImplementService implements AuthService {

    private final JwtUtil jwtUtil;
    private final PasswordEncoder passwordEncoder;

    @Value("${jwt.expiration}")
    private Long jwtExpiration;

    @Override
    public AuthResponse login(LoginRequest loginRequest) {
        try {
            // TODO: Replace this with actual user repository lookup
            // For demo purposes, we're using hardcoded credentials
            String storedPassword = passwordEncoder.encode("password");

            if (loginRequest.getUsername().equals("admin") &&
                passwordEncoder.matches(loginRequest.getPassword(), storedPassword)) {

                String accessToken = jwtUtil.generateToken(loginRequest.getUsername());
                String refreshToken = jwtUtil.generateRefreshToken(loginRequest.getUsername());

                log.info("User {} logged in successfully", loginRequest.getUsername());

                return AuthResponse.builder()
                        .accessToken(accessToken)
                        .refreshToken(refreshToken)
                        .tokenType("Bearer")
                        .expiresIn(jwtExpiration / 1000) // Convert to seconds
                        .username(loginRequest.getUsername())
                        .build();
            } else {
                log.warn("Invalid login attempt for username: {}", loginRequest.getUsername());
                throw new RuntimeException("Invalid credentials");
            }
        } catch (Exception e) {
            log.error("Login error: {}", e.getMessage());
            throw new RuntimeException("Authentication failed: " + e.getMessage());
        }
    }

    @Override
    public AuthResponse refreshToken(String refreshToken) {
        try {
            if (jwtUtil.validateToken(refreshToken)) {
                String username = jwtUtil.extractUsername(refreshToken);
                String newAccessToken = jwtUtil.generateToken(username);
                String newRefreshToken = jwtUtil.generateRefreshToken(username);

                log.info("Token refreshed for user: {}", username);

                return AuthResponse.builder()
                        .accessToken(newAccessToken)
                        .refreshToken(newRefreshToken)
                        .tokenType("Bearer")
                        .expiresIn(jwtExpiration / 1000)
                        .username(username)
                        .build();
            } else {
                throw new RuntimeException("Invalid refresh token");
            }
        } catch (Exception e) {
            log.error("Token refresh error: {}", e.getMessage());
            throw new RuntimeException("Token refresh failed: " + e.getMessage());
        }
    }

    @Override
    public Boolean validateToken(String token) {
        try {
            return jwtUtil.validateToken(token);
        } catch (Exception e) {
            log.error("Token validation error: {}", e.getMessage());
            return false;
        }
    }
}
