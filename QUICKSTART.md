# วิธีการใช้งาน API Gateway

## สรุปโครงสร้างโปรเจค

โปรเจคนี้เป็น **API Gateway Microservice** ที่ทำหน้าที่เป็นตัวกลางระหว่าง web client และ microservices อื่นๆ

### คุณสมบัติหลัก:
1. ✅ รับ HTTP requests จาก web/mobile apps
2. ✅ ส่งต่อ requests ไปยัง downstream services (User, Product, Order services)
3. ✅ จัดการ error และ timeout
4. ✅ มี security configuration พื้นฐาน
5. ✅ มี health check และ monitoring endpoints
6. ✅ รองรับ non-blocking I/O ด้วย WebClient และ Reactor

## โครงสร้างไฟล์

```
src/main/java/com/example/demo/
├── config/                         # Configuration classes
│   ├── SecurityConfig.java         # Spring Security setup
│   ├── ServiceConfig.java          # Downstream service URLs
│   └── WebClientConfig.java        # WebClient configuration
├── controller/                     # REST Controllers
│   ├── HealthController.java       # Health check endpoints
│   ├── UserController.java         # User service gateway
│   ├── ProductController.java      # Product service gateway
│   └── OrderController.java        # Order service gateway
└── service/                        # Service clients
    ├── UserServiceClient.java      # Client for User Service
    ├── ProductServiceClient.java   # Client for Product Service
    └── OrderServiceClient.java     # Client for Order Service
```

## การรันโปรเจค

### 1. ตรวจสอบ Prerequisites
- Java 21 หรือสูงกว่า
- PostgreSQL (ถ้าต้องการใช้ database)

### 2. แก้ไข Configuration
แก้ไขไฟล์ `src/main/resources/application.yaml`:

```yaml
# เปลี่ยน URLs ของ services ตามที่คุณติดตั้ง
services:
  user-service:
    url: http://localhost:8081
  product-service:
    url: http://localhost:8082
  order-service:
    url: http://localhost:8083
```

### 3. Build Project
```powershell
.\mvnw.cmd clean package
```

### 4. รันแอปพลิเคชัน
```powershell
.\mvnw.cmd spring-boot:run
```

หรือรันจากไฟล์ JAR:
```powershell
java -jar target\demo-0.0.1-SNAPSHOT.jar
```

Gateway จะรันที่ **http://localhost:8080**

## ทดสอบ API

### Health Check
```powershell
# ตรวจสอบสถานะ Gateway
curl http://localhost:8080/health

# Actuator health endpoint
curl http://localhost:8080/actuator/health
```

### User Service Endpoints
```powershell
# Get all users
curl http://localhost:8080/api/users

# Get user by ID
curl http://localhost:8080/api/users/1

# Create user
curl -X POST http://localhost:8080/api/users `
  -H "Content-Type: application/json" `
  -d '{\"name\": \"John Doe\", \"email\": \"john@example.com\"}'

# Update user
curl -X PUT http://localhost:8080/api/users/1 `
  -H "Content-Type: application/json" `
  -d '{\"name\": \"Jane Doe\", \"email\": \"jane@example.com\"}'

# Delete user
curl -X DELETE http://localhost:8080/api/users/1
```

### Product Service Endpoints
```powershell
# Get all products
curl http://localhost:8080/api/products

# Get product by ID
curl http://localhost:8080/api/products/1
```

### Order Service Endpoints
```powershell
# Get all orders
curl http://localhost:8080/api/orders

# Get order by ID
curl http://localhost:8080/api/orders/1
```

## การเพิ่ม Service ใหม่

### ขั้นตอนที่ 1: เพิ่ม Configuration
แก้ไข `application.yaml`:
```yaml
services:
  payment-service:
    url: http://localhost:8084
    timeout: 5000
```

### ขั้นตอนที่ 2: สร้าง Service Client
สร้างไฟล์ `PaymentServiceClient.java` ใน package `service`:

```java
@Service
@RequiredArgsConstructor
@Slf4j
public class PaymentServiceClient {
    private final WebClient.Builder webClientBuilder;
    private final ServiceConfig serviceConfig;

    public <T> Mono<T> get(String path, Class<T> responseType) {
        // Implementation similar to other service clients
    }
    
    // ... other methods
}
```

### ขั้นตอนที่ 3: สร้าง Controller
สร้างไฟล์ `PaymentController.java` ใน package `controller`:

```java
@RestController
@RequestMapping("/api/payments")
@RequiredArgsConstructor
@Slf4j
public class PaymentController {
    private final PaymentServiceClient paymentServiceClient;

    @GetMapping
    public Mono<ResponseEntity<Object>> getAllPayments() {
        return paymentServiceClient.get("/payments", Object.class)
                .map(ResponseEntity::ok)
                .onErrorResume(error -> {
                    log.error("Error: {}", error.getMessage());
                    return Mono.just(ResponseEntity.status(500)
                            .body((Object) Map.of("error", "Failed")));
                });
    }
}
```

### ขั้นตอนที่ 4: เพิ่ม Getter Method ใน ServiceConfig
แก้ไข `ServiceConfig.java`:

```java
public ServiceProperties getPaymentService() {
    return services.get("payment-service");
}
```

## การปรับแต่ง Security

แก้ไขไฟล์ `SecurityConfig.java` เพื่อกำหนด authentication:

```java
@Bean
public SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception {
    http
        .csrf(csrf -> csrf.disable())
        .sessionManagement(session -> session.sessionCreationPolicy(SessionCreationPolicy.STATELESS))
        .authorizeHttpRequests(auth -> auth
            .requestMatchers("/api/public/**", "/health", "/actuator/**").permitAll()
            .requestMatchers("/api/**").authenticated()  // ต้อง login
            .anyRequest().permitAll()
        );
    
    return http.build();
}
```

## Monitoring & Logging

### Actuator Endpoints
- `/actuator/health` - Health status
- `/actuator/info` - Application info
- `/actuator/metrics` - Application metrics

### Log Levels
แก้ไข logging level ใน `application.yaml`:
```yaml
logging:
  level:
    root: INFO
    com.example.demo: DEBUG          # Debug logs สำหรับ application
    org.springframework.web: DEBUG   # Debug HTTP requests
```

## Environment Variables

สามารถ override configuration ด้วย environment variables:

```powershell
# Windows PowerShell
$env:SPRING_DATASOURCE_URL="jdbc:postgresql://localhost:5432/gateway_db"
$env:SERVICES_USER_SERVICE_URL="http://user-service:8081"
.\mvnw.cmd spring-boot:run
```

## การ Deploy

### Docker
สร้าง `Dockerfile`:
```dockerfile
FROM eclipse-temurin:21-jre
COPY target/demo-0.0.1-SNAPSHOT.jar app.jar
ENTRYPOINT ["java", "-jar", "/app.jar"]
```

Build และรัน:
```powershell
docker build -t api-gateway .
docker run -p 8080:8080 api-gateway
```

## Troubleshooting

### ปัญหา: Connection refused
- ตรวจสอบว่า downstream services ทำงานอยู่
- ตรวจสอบ URL และ port ใน `application.yaml`

### ปัญหา: Timeout
- เพิ่มค่า timeout ใน configuration
- ตรวจสอบ performance ของ downstream services

### ปัญหา: Database connection error
- ตรวจสอบว่า PostgreSQL ทำงานอยู่
- ตรวจสอบ username/password ใน `application.yaml`

## ตัวอย่าง Response Format

### Success Response
```json
{
  "id": 1,
  "name": "John Doe",
  "email": "john@example.com"
}
```

### Error Response
```json
{
  "error": "Failed to fetch users"
}
```

## สรุป

โปรเจคนี้พร้อมใช้งานแล้วเป็น API Gateway ที่:
1. รับ requests จาก web/mobile
2. ส่งต่อไปยัง microservices อื่นๆ
3. จัดการ errors และ timeouts
4. มี monitoring และ health checks

สามารถเริ่มใช้งานได้ทันทีโดยแก้ไข URLs ของ downstream services ใน `application.yaml`

