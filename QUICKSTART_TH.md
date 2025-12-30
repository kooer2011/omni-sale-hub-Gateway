# JWT Authentication - Quick Start Guide

## 🚀 เริ่มต้นใช้งาน (Quick Start)

### 1. รันแอปพลิเคชัน
```bash
./mvnw spring-boot:run
```

### 2. ทดสอบ Authentication
```powershell
# Windows PowerShell
.\test-jwt-auth.ps1
```

## 📝 การใช้งานพื้นฐาน

### Login (เข้าสู่ระบบ)
```bash
curl -X POST http://localhost:8082/auth/login \
  -H "Content-Type: application/json" \
  -d '{"username":"admin","password":"password"}'
```

**ได้รับ:**
```json
{
  "accessToken": "eyJhbG...",
  "refreshToken": "eyJhbG...",
  "tokenType": "Bearer",
  "expiresIn": 86400,
  "username": "admin"
}
```

### ใช้ Token เพื่อเข้าถึง Protected Endpoints
```bash
curl -X GET http://localhost:8082/auth/me \
  -H "Authorization: Bearer YOUR_ACCESS_TOKEN"
```

### Refresh Token (ขอ Token ใหม่)
```bash
curl -X POST http://localhost:8082/auth/refresh \
  -H "Content-Type: application/json" \
  -d '{"refreshToken":"YOUR_REFRESH_TOKEN"}'
```

## 🔐 Security Features

✅ **JWT with HMAC-SHA256 Signature**
- Token ถูกเซ็นด้วย secret key
- ป้องกันการแก้ไข token

✅ **Access Token & Refresh Token**
- Access Token: หมดอายุใน 24 ชั่วโมง
- Refresh Token: หมดอายุใน 7 วัน

✅ **BCrypt Password Hashing**
- Password ถูกเข้ารหัสด้วย BCrypt + Salt
- ไม่เก็บ password แบบ plain text

✅ **Stateless Authentication**
- ไม่ต้องเก็บ session บน server
- รองรับ horizontal scaling

## 📁 โครงสร้างไฟล์สำคัญ

```
src/main/java/com/example/demo/
├── util/
│   └── JwtUtil.java                    # JWT utility (สร้าง, verify token)
├── filter/
│   └── JwtAuthenticationFilter.java    # JWT filter (ตรวจสอบ token ทุก request)
├── config/
│   └── SecurityConfig.java             # Spring Security config
├── service/
│   ├── AuthService.java                # Authentication interface
│   └── implement/
│       └── AuthImplementService.java   # Authentication logic
├── controller/
│   └── AuthController.java             # REST API endpoints
└── dto/
    ├── LoginRequest.java               # Login request DTO
    ├── AuthResponse.java               # Auth response DTO
    └── RefreshTokenRequest.java        # Refresh token request DTO
```

## 🎯 API Endpoints

| Method | Endpoint | Access | Description |
|--------|----------|--------|-------------|
| POST | `/auth/login` | Public | เข้าสู่ระบบ |
| POST | `/auth/refresh` | Public | ขอ token ใหม่ |
| GET | `/auth/validate` | Protected | ตรวจสอบ token |
| GET | `/auth/me` | Protected | ดูข้อมูล user ปัจจุบัน |
| GET | `/auth/status` | Public | ตรวจสอบสถานะ service |

## ⚙️ Configuration (application.yaml)

```yaml
jwt:
  secret: YourSuperSecretKeyForJWTSignatureThatShouldBeAtLeast256BitsLongForHS256Algorithm
  expiration: 86400000 # 24 hours
  refresh-expiration: 604800000 # 7 days

server:
  port: 8082
```

## 🔧 Best Practices ที่ใช้

1. **Strong Secret Key**: ใช้ secret key ยาวอย่างน้อย 256 bits
2. **Token Expiration**: กำหนดอายุ token ให้เหมาะสม
3. **Password Hashing**: ใช้ BCrypt ไม่เก็บ plain text
4. **Stateless Sessions**: ใช้ JWT แทน session cookies
5. **Error Handling**: จัดการ error อย่างถูกต้อง
6. **Logging**: บันทึก security events
7. **Separation of Concerns**: แยก layer อย่างชัดเจน

## 💡 ตัวอย่างการใช้ใน PowerShell

```powershell
# 1. Login
$body = @{
    username = "admin"
    password = "password"
} | ConvertTo-Json

$response = Invoke-RestMethod -Uri "http://localhost:8082/auth/login" `
    -Method Post -ContentType "application/json" -Body $body

$token = $response.accessToken

# 2. ใช้ Token
$headers = @{ Authorization = "Bearer $token" }

$user = Invoke-RestMethod -Uri "http://localhost:8082/auth/me" `
    -Method Get -Headers $headers

Write-Host "Logged in as: $($user.username)"
```

## 🚨 Production Checklist

- [ ] เปลี่ยน JWT secret เป็น environment variable
- [ ] เปิดใช้ HTTPS/TLS
- [ ] เชื่อมต่อกับ database จริง (ไม่ใช่ hardcoded credentials)
- [ ] เพิ่ม rate limiting
- [ ] ใช้ Redis สำหรับ token blacklist
- [ ] เพิ่ม monitoring และ logging
- [ ] ทำ security audit
- [ ] เพิ่ม unit tests และ integration tests

## 📚 เอกสารเพิ่มเติม

ดูเอกสารฉบับเต็มที่: `JWT_AUTHENTICATION_README.md`

## 🧪 Testing

```bash
# รัน tests
./mvnw test

# รัน test script
./test-jwt-auth.ps1
```

## 📞 Demo Credentials

- **Username**: `admin`
- **Password**: `password`

## ⚠️ Important Notes

1. **Production**: เปลี่ยน demo credentials และ JWT secret
2. **HTTPS**: ใช้ HTTPS ใน production เสมอ
3. **Database**: แทนที่ hardcoded credentials ด้วย database
4. **Monitoring**: ติดตั้ง monitoring สำหรับ failed login attempts

---

สร้างโดย: JWT Authentication Best Practice Implementation

