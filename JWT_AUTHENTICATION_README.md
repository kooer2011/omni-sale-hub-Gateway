# JWT Authentication Implementation

## Overview
This is a complete JWT (JSON Web Token) authentication implementation for Spring Boot using JJWT library with best practices including:

- **JWT Token Generation & Validation** with HMAC SHA-256 signature
- **Refresh Token** mechanism
- **Stateless Authentication** using Spring Security
- **Password Encryption** using BCrypt
- **Proper Error Handling**
- **Request/Response Filters**

## Technologies
- Spring Boot 4.0.1
- Spring Security
- JJWT 0.12.5 (latest)
- PostgreSQL
- Lombok
- BCrypt Password Encoder

## Configuration

### application.yaml
```yaml
jwt:
  secret: YourSuperSecretKeyForJWTSignatureThatShouldBeAtLeast256BitsLongForHS256Algorithm
  expiration: 86400000 # 24 hours in milliseconds
  refresh-expiration: 604800000 # 7 days in milliseconds
```

**IMPORTANT**: In production, use environment variables for the JWT secret:
```yaml
jwt:
  secret: ${JWT_SECRET}
  expiration: ${JWT_EXPIRATION:86400000}
  refresh-expiration: ${JWT_REFRESH_EXPIRATION:604800000}
```

## API Endpoints

### 1. Login (Public)
**POST** `/auth/login`

Request:
```json
{
  "username": "admin",
  "password": "password"
}
```

Response (200 OK):
```json
{
  "accessToken": "eyJhbGciOiJIUzI1NiJ9...",
  "refreshToken": "eyJhbGciOiJIUzI1NiJ9...",
  "tokenType": "Bearer",
  "expiresIn": 86400,
  "username": "admin"
}
```

### 2. Refresh Token (Public)
**POST** `/auth/refresh`

Request:
```json
{
  "refreshToken": "eyJhbGciOiJIUzI1NiJ9..."
}
```

Response (200 OK):
```json
{
  "accessToken": "eyJhbGciOiJIUzI1NiJ9...",
  "refreshToken": "eyJhbGciOiJIUzI1NiJ9...",
  "tokenType": "Bearer",
  "expiresIn": 86400,
  "username": "admin"
}
```

### 3. Validate Token (Protected)
**GET** `/auth/validate`

Headers:
```
Authorization: Bearer eyJhbGciOiJIUzI1NiJ9...
```

Response (200 OK):
```json
{
  "valid": true,
  "username": "admin"
}
```

### 4. Get Current User (Protected)
**GET** `/auth/me`

Headers:
```
Authorization: Bearer eyJhbGciOiJIUzI1NiJ9...
```

Response (200 OK):
```json
{
  "username": "admin",
  "authorities": [
    {
      "authority": "ROLE_USER"
    }
  ]
}
```

### 5. Status Check (Public)
**GET** `/auth/status`

Response (200 OK):
```json
{
  "status": "running",
  "service": "Authentication Service"
}
```

## Usage Examples

### Using cURL

#### Login
```bash
curl -X POST http://localhost:8082/auth/login \
  -H "Content-Type: application/json" \
  -d '{"username": "admin", "password": "password"}'
```

#### Access Protected Endpoint
```bash
curl -X GET http://localhost:8082/auth/me \
  -H "Authorization: Bearer YOUR_ACCESS_TOKEN_HERE"
```

#### Refresh Token
```bash
curl -X POST http://localhost:8082/auth/refresh \
  -H "Content-Type: application/json" \
  -d '{"refreshToken": "YOUR_REFRESH_TOKEN_HERE"}'
```

### Using PowerShell (Invoke-RestMethod)

#### Login
```powershell
$body = @{
    username = "admin"
    password = "password"
} | ConvertTo-Json

$response = Invoke-RestMethod -Uri "http://localhost:8082/auth/login" `
    -Method Post `
    -ContentType "application/json" `
    -Body $body

$accessToken = $response.accessToken
Write-Host "Access Token: $accessToken"
```

#### Access Protected Endpoint
```powershell
$headers = @{
    Authorization = "Bearer $accessToken"
}

$user = Invoke-RestMethod -Uri "http://localhost:8082/auth/me" `
    -Method Get `
    -Headers $headers

Write-Host "Current User: $($user.username)"
```

### Using Postman

1. **Login**:
   - Method: POST
   - URL: `http://localhost:8082/auth/login`
   - Body (raw, JSON):
   ```json
   {
     "username": "admin",
     "password": "password"
   }
   ```

2. **Use Access Token**:
   - Copy the `accessToken` from login response
   - For protected endpoints:
     - Add Header: `Authorization: Bearer {accessToken}`

3. **Refresh Token**:
   - Method: POST
   - URL: `http://localhost:8082/auth/refresh`
   - Body (raw, JSON):
   ```json
   {
     "refreshToken": "{your_refresh_token}"
   }
   ```

## Security Features

### 1. JWT Signature
- Uses HMAC-SHA256 algorithm
- Secret key must be at least 256 bits
- Tokens are signed and verified on every request

### 2. Password Security
- BCrypt hashing with salt
- Never stores plain text passwords
- Configurable password encoder strength

### 3. Stateless Authentication
- No server-side session storage
- JWT contains all necessary information
- Horizontally scalable

### 4. Token Expiration
- Access tokens expire in 24 hours (configurable)
- Refresh tokens expire in 7 days (configurable)
- Expired tokens are automatically rejected

### 5. CSRF Protection
- Disabled for stateless API (no cookies)
- Use HTTPS in production

## Architecture

### Components

1. **JwtUtil** (`util/JwtUtil.java`)
   - Generates JWT tokens with signature
   - Validates and parses tokens
   - Extracts claims from tokens
   - Handles token expiration

2. **JwtAuthenticationFilter** (`filter/JwtAuthenticationFilter.java`)
   - Intercepts all requests
   - Extracts JWT from Authorization header
   - Validates token and sets Spring Security context
   - Runs before every controller

3. **SecurityConfig** (`config/SecurityConfig.java`)
   - Configures Spring Security
   - Defines public/protected endpoints
   - Adds JWT filter to security chain
   - Creates password encoder bean

4. **AuthService** (`service/AuthService.java`)
   - Business logic for authentication
   - Login with credentials
   - Token refresh
   - Token validation

5. **AuthController** (`controller/AuthController.java`)
   - REST endpoints for authentication
   - Handles login, refresh, validate requests
   - Returns proper HTTP status codes

## Best Practices Implemented

1. ✅ **Strong Secret Key**: 256-bit secret for HMAC-SHA256
2. ✅ **Token Expiration**: Access tokens expire, refresh tokens have longer life
3. ✅ **Password Hashing**: BCrypt with salt
4. ✅ **Stateless Sessions**: JWT in Authorization header
5. ✅ **Error Handling**: Proper exceptions and error responses
6. ✅ **Logging**: SLF4J logging for security events
7. ✅ **Separation of Concerns**: Clean architecture with services, controllers, filters
8. ✅ **DTOs**: Separate request/response objects
9. ✅ **Claims Validation**: Subject, expiration, signature verification
10. ✅ **HTTPS Ready**: Configure SSL in production

## Production Recommendations

### 1. Environment Variables
```yaml
jwt:
  secret: ${JWT_SECRET}
  expiration: ${JWT_EXPIRATION:86400000}
  refresh-expiration: ${JWT_REFRESH_EXPIRATION:604800000}
```

### 2. HTTPS/TLS
Enable SSL in application.yaml:
```yaml
server:
  ssl:
    enabled: true
    key-store: classpath:keystore.p12
    key-store-password: ${KEYSTORE_PASSWORD}
    key-store-type: PKCS12
```

### 3. Database Integration
Replace hardcoded credentials with database lookup:
```java
// In AuthImplementService
@Autowired
private UserRepository userRepository;

public AuthResponse login(LoginRequest loginRequest) {
    User user = userRepository.findByUsername(loginRequest.getUsername())
        .orElseThrow(() -> new RuntimeException("User not found"));
    
    if (passwordEncoder.matches(loginRequest.getPassword(), user.getPassword())) {
        // Generate tokens...
    }
}
```

### 4. Token Blacklist
Implement token revocation using Redis:
```java
@Autowired
private RedisTemplate<String, String> redisTemplate;

public void logout(String token) {
    String username = jwtUtil.extractUsername(token);
    redisTemplate.opsForValue().set("blacklist:" + token, username, 
        Duration.ofMillis(jwtExpiration));
}
```

### 5. Rate Limiting
Add rate limiting to prevent brute force attacks:
```java
@Bean
public RateLimiter rateLimiter() {
    return RateLimiter.create(100.0); // 100 requests per second
}
```

### 6. Monitoring
Add metrics and alerts:
- Failed login attempts
- Token validation failures
- Unusual access patterns

## Testing

### Demo Credentials
- Username: `admin`
- Password: `password`

### Run Application
```bash
./mvnw spring-boot:run
```

### Run Tests
```bash
./mvnw test
```

## Error Handling

### Common Errors

1. **401 Unauthorized**: Invalid credentials or expired token
2. **400 Bad Request**: Missing or invalid Authorization header
3. **403 Forbidden**: Valid token but insufficient permissions
4. **500 Internal Server Error**: Server-side error

### Error Response Format
```json
{
  "error": "Authentication failed",
  "message": "Invalid credentials"
}
```

## Troubleshooting

### Token Always Invalid
- Check JWT secret matches between generation and validation
- Verify token hasn't expired
- Ensure Authorization header format: `Bearer {token}`

### Cannot Autowire PasswordEncoder
- Ensure SecurityConfig has `@Bean` for PasswordEncoder
- Check component scanning includes config package

### 403 on Public Endpoints
- Verify SecurityConfig permits the endpoint
- Check filter order in security chain

## License
MIT License

## Author
Demo Application - Spring Boot JWT Authentication

## Support
For issues or questions, please create an issue in the repository.

