# JWT Authentication API Examples

## เริ่มต้นใช้งาน

### 1. รันแอปพลิเคชัน
```bash
./mvnw spring-boot:run
```

Application จะรันที่ `http://localhost:8082`

---

## 📝 ตัวอย่างการใช้งาน

### Example 1: Login และรับ JWT Token

**Request:**
```http
POST http://localhost:8082/auth/login
Content-Type: application/json

{
  "username": "admin",
  "password": "password"
}
```

**Response (200 OK):**
```json
{
  "accessToken": "eyJhbGciOiJIUzI1NiJ9.eyJzdWIiOiJhZG1pbiIsImlhdCI6MTcwMzg0MTQ0OCwiZXhwIjoxNzAzOTI3ODQ4fQ.signature",
  "refreshToken": "eyJhbGciOiJIUzI1NiJ9.eyJ0eXBlIjoicmVmcmVzaCIsInN1YiI6ImFkbWluIiwiaWF0IjoxNzAzODQxNDQ4LCJleHAiOjE3MDQ0NDYyNDh9.signature",
  "tokenType": "Bearer",
  "expiresIn": 86400,
  "username": "admin"
}
```

**cURL:**
```bash
curl -X POST http://localhost:8082/auth/login \
  -H "Content-Type: application/json" \
  -d '{"username":"admin","password":"password"}'
```

**PowerShell:**
```powershell
$body = @{
    username = "admin"
    password = "password"
} | ConvertTo-Json

$response = Invoke-RestMethod -Uri "http://localhost:8082/auth/login" `
    -Method Post `
    -ContentType "application/json" `
    -Body $body

Write-Host "Access Token: $($response.accessToken)"
```

---

### Example 2: ใช้ Access Token เพื่อเข้าถึง Protected Endpoint

**Request:**
```http
GET http://localhost:8082/auth/me
Authorization: Bearer eyJhbGciOiJIUzI1NiJ9.eyJzdWIiOiJhZG1pbiIsImlhdCI6MTcwMzg0MTQ0OCwiZXhwIjoxNzAzOTI3ODQ4fQ.signature
```

**Response (200 OK):**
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

**cURL:**
```bash
curl -X GET http://localhost:8082/auth/me \
  -H "Authorization: Bearer YOUR_ACCESS_TOKEN_HERE"
```

**PowerShell:**
```powershell
$token = "YOUR_ACCESS_TOKEN_HERE"
$headers = @{
    Authorization = "Bearer $token"
}

$user = Invoke-RestMethod -Uri "http://localhost:8082/auth/me" `
    -Method Get `
    -Headers $headers

Write-Host "Current User: $($user.username)"
```

---

### Example 3: Validate Token

**Request:**
```http
GET http://localhost:8082/auth/validate
Authorization: Bearer eyJhbGciOiJIUzI1NiJ9.eyJzdWIiOiJhZG1pbiIsImlhdCI6MTcwMzg0MTQ0OCwiZXhwIjoxNzAzOTI3ODQ4fQ.signature
```

**Response (200 OK):**
```json
{
  "valid": true,
  "username": "admin"
}
```

**cURL:**
```bash
curl -X GET http://localhost:8082/auth/validate \
  -H "Authorization: Bearer YOUR_ACCESS_TOKEN_HERE"
```

**PowerShell:**
```powershell
$token = "YOUR_ACCESS_TOKEN_HERE"
$headers = @{ Authorization = "Bearer $token" }

$validation = Invoke-RestMethod -Uri "http://localhost:8082/auth/validate" `
    -Method Get `
    -Headers $headers

Write-Host "Token is valid: $($validation.valid)"
```

---

### Example 4: Refresh Token (ขอ Access Token ใหม่)

**Request:**
```http
POST http://localhost:8082/auth/refresh
Content-Type: application/json

{
  "refreshToken": "eyJhbGciOiJIUzI1NiJ9.eyJ0eXBlIjoicmVmcmVzaCIsInN1YiI6ImFkbWluIiwiaWF0IjoxNzAzODQxNDQ4LCJleHAiOjE3MDQ0NDYyNDh9.signature"
}
```

**Response (200 OK):**
```json
{
  "accessToken": "eyJhbGciOiJIUzI1NiJ9.NEW_ACCESS_TOKEN.signature",
  "refreshToken": "eyJhbGciOiJIUzI1NiJ9.NEW_REFRESH_TOKEN.signature",
  "tokenType": "Bearer",
  "expiresIn": 86400,
  "username": "admin"
}
```

**cURL:**
```bash
curl -X POST http://localhost:8082/auth/refresh \
  -H "Content-Type: application/json" \
  -d '{"refreshToken":"YOUR_REFRESH_TOKEN_HERE"}'
```

**PowerShell:**
```powershell
$refreshToken = "YOUR_REFRESH_TOKEN_HERE"
$body = @{ refreshToken = $refreshToken } | ConvertTo-Json

$response = Invoke-RestMethod -Uri "http://localhost:8082/auth/refresh" `
    -Method Post `
    -ContentType "application/json" `
    -Body $body

Write-Host "New Access Token: $($response.accessToken)"
```

---

### Example 5: ตรวจสอบสถานะ Service

**Request:**
```http
GET http://localhost:8082/auth/status
```

**Response (200 OK):**
```json
{
  "status": "running",
  "service": "Authentication Service"
}
```

**cURL:**
```bash
curl -X GET http://localhost:8082/auth/status
```

**PowerShell:**
```powershell
$status = Invoke-RestMethod -Uri "http://localhost:8082/auth/status" -Method Get
Write-Host "Service Status: $($status.status)"
```

---

## 🔴 Error Responses

### 1. Invalid Credentials (401 Unauthorized)

**Request:**
```json
{
  "username": "admin",
  "password": "wrongpassword"
}
```

**Response:**
```json
{
  "error": "Authentication failed",
  "message": "Invalid credentials"
}
```

---

### 2. Missing or Invalid Token (401 Unauthorized)

**Request:** (no Authorization header)
```http
GET http://localhost:8082/auth/me
```

**Response:** 401 Unauthorized

---

### 3. Expired Token (401 Unauthorized)

**Response:**
```json
{
  "valid": false,
  "error": "JWT token is expired"
}
```

---

### 4. Invalid Authorization Header (400 Bad Request)

**Request:**
```http
GET http://localhost:8082/auth/validate
Authorization: InvalidFormat
```

**Response:**
```json
{
  "error": "Invalid Authorization header"
}
```

---

## 🧪 Complete Flow Example (PowerShell)

```powershell
# 1. Login
$loginBody = @{
    username = "admin"
    password = "password"
} | ConvertTo-Json

$loginResponse = Invoke-RestMethod -Uri "http://localhost:8082/auth/login" `
    -Method Post `
    -ContentType "application/json" `
    -Body $loginBody

$accessToken = $loginResponse.accessToken
$refreshToken = $loginResponse.refreshToken

Write-Host "✓ Logged in successfully" -ForegroundColor Green
Write-Host "  Username: $($loginResponse.username)"
Write-Host "  Token expires in: $($loginResponse.expiresIn) seconds"
Write-Host ""

# 2. Get current user info
$headers = @{ Authorization = "Bearer $accessToken" }

$currentUser = Invoke-RestMethod -Uri "http://localhost:8082/auth/me" `
    -Method Get `
    -Headers $headers

Write-Host "✓ Current user info retrieved" -ForegroundColor Green
Write-Host "  Username: $($currentUser.username)"
Write-Host "  Roles: $($currentUser.authorities.authority -join ', ')"
Write-Host ""

# 3. Validate token
$validation = Invoke-RestMethod -Uri "http://localhost:8082/auth/validate" `
    -Method Get `
    -Headers $headers

Write-Host "✓ Token validated" -ForegroundColor Green
Write-Host "  Valid: $($validation.valid)"
Write-Host "  Username: $($validation.username)"
Write-Host ""

# 4. Refresh token
$refreshBody = @{ refreshToken = $refreshToken } | ConvertTo-Json

$refreshResponse = Invoke-RestMethod -Uri "http://localhost:8082/auth/refresh" `
    -Method Post `
    -ContentType "application/json" `
    -Body $refreshBody

Write-Host "✓ Token refreshed successfully" -ForegroundColor Green
Write-Host "  New access token received"
Write-Host ""

Write-Host "All operations completed successfully!" -ForegroundColor Cyan
```

---

## 📱 Using with Postman

### 1. Create a Collection

1. Open Postman
2. Create new Collection: "JWT Authentication"
3. Add environment variables:
   - `baseUrl`: `http://localhost:8082`
   - `accessToken`: (will be set automatically)

### 2. Login Request

**Request:**
- Method: `POST`
- URL: `{{baseUrl}}/auth/login`
- Body (raw, JSON):
```json
{
  "username": "admin",
  "password": "password"
}
```

**Tests Script:** (Auto-save token)
```javascript
if (pm.response.code === 200) {
    const response = pm.response.json();
    pm.environment.set("accessToken", response.accessToken);
    pm.environment.set("refreshToken", response.refreshToken);
}
```

### 3. Protected Endpoints

**Headers:**
- Key: `Authorization`
- Value: `Bearer {{accessToken}}`

Or use Postman's Authorization tab:
- Type: Bearer Token
- Token: `{{accessToken}}`

---

## 🔒 Security Best Practices

### ✅ DO:
- ✅ Store tokens securely (httpOnly cookies in browser, secure storage in mobile)
- ✅ Use HTTPS in production
- ✅ Implement token refresh before expiration
- ✅ Clear tokens on logout
- ✅ Validate tokens on every protected request

### ❌ DON'T:
- ❌ Store tokens in localStorage (XSS vulnerable)
- ❌ Use the same secret across environments
- ❌ Send tokens in URL parameters
- ❌ Use tokens over HTTP (not HTTPS)
- ❌ Share tokens between users

---

## 📞 Support

หากมีปัญหาในการใช้งาน:

1. ตรวจสอบว่า application รันอยู่: `http://localhost:8082/auth/status`
2. ตรวจสอบ token format: `Bearer {token}`
3. ตรวจสอบ expiration time
4. ดู logs ที่ console

---

## 🎯 Next Steps

1. ทดลองใช้ API ด้วย PowerShell script: `./test-jwt-auth.ps1`
2. ทดสอบด้วย Postman
3. Integrate กับ frontend application
4. เพิ่ม User database
5. Deploy to production

---

**ระบบพร้อมใช้งานแล้ว! 🚀**

