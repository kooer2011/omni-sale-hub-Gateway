# API Gateway Microservice

API Gateway สำหรับเชื่อมต่อระหว่าง Web Application และ Microservices อื่นๆ

## โครงสร้างโปรเจค

```
demo/
├── src/main/java/com/example/demo/
│   ├── DemoApplication.java          # Main application class
│   ├── config/
│   │   ├── SecurityConfig.java       # Spring Security configuration
│   │   ├── ServiceConfig.java        # Service URLs configuration
│   │   └── WebClientConfig.java      # WebClient configuration
│   ├── controller/
│   │   ├── HealthController.java     # Health check endpoint
│   │   ├── UserController.java       # User service gateway
│   │   ├── ProductController.java    # Product service gateway
│   │   └── OrderController.java      # Order service gateway
│   └── service/
│       ├── UserServiceClient.java    # Client for User Service
│       ├── ProductServiceClient.java # Client for Product Service
│       └── OrderServiceClient.java   # Client for Order Service
└── src/main/resources/
    └── application.yaml              # Application configuration
```

## คุณสมบัติ

- ✅ API Gateway Pattern - รับ request จาก web และส่งต่อไปยัง downstream services
- ✅ WebClient - Non-blocking HTTP client สำหรับเรียก microservices อื่นๆ
- ✅ Spring Security - Basic security configuration
- ✅ Health Check - Endpoint สำหรับตรวจสอบสถานะของ service
- ✅ Actuator - Monitoring และ metrics
- ✅ Timeout Configuration - กำหนด timeout สำหรับแต่ละ service
- ✅ Error Handling - จัดการ error จาก downstream services
- ✅ Logging - Log requests และ responses

## การตั้งค่า

### Prerequisites

- Java 21+
- Maven 3.6+
- PostgreSQL (ถ้าต้องการใช้ database)

### Downstream Services

Gateway นี้เชื่อมต่อกับ services ต่อไปนี้ (ตั้งค่าใน `application.yaml`):

- **User Service**: http://localhost:8081
- **Product Service**: http://localhost:8082
- **Order Service**: http://localhost:8083

### การติดตั้ง

1. Clone repository
2. แก้ไขไฟล์ `application.yaml` ตามต้องการ:
   - Database URL, username, password
   - Downstream service URLs
   - Timeout values

3. Build โปรเจค:
```bash
mvn clean install
```

4. รันแอปพลิเคชัน:
```bash
mvn spring-boot:run
```

หรือรันจากไฟล์ JAR:
```bash
java -jar target/demo-0.0.1-SNAPSHOT.jar
```

## API Endpoints

### Health Check
- `GET /health` - ตรวจสอบสถานะของ gateway
- `GET /` - ข้อมูลเบื้องต้นของ service
- `GET /actuator/health` - Actuator health endpoint

### User Service (Gateway)
- `GET /api/users` - ดึงข้อมูล users ทั้งหมด
- `GET /api/users/{id}` - ดึงข้อมูล user ตาม id
- `POST /api/users` - สร้าง user ใหม่
- `PUT /api/users/{id}` - อัพเดทข้อมูล user
- `DELETE /api/users/{id}` - ลบ user

### Product Service (Gateway)
- `GET /api/products` - ดึงข้อมูล products ทั้งหมด
- `GET /api/products/{id}` - ดึงข้อมูล product ตาม id
- `POST /api/products` - สร้าง product ใหม่
- `PUT /api/products/{id}` - อัพเดทข้อมูล product
- `DELETE /api/products/{id}` - ลบ product

### Order Service (Gateway)
- `GET /api/orders` - ดึงข้อมูล orders ทั้งหมด
- `GET /api/orders/{id}` - ดึงข้อมูล order ตาม id
- `POST /api/orders` - สร้าง order ใหม่
- `PUT /api/orders/{id}` - อัพเดทข้อมูล order
- `DELETE /api/orders/{id}` - ลบ order

## Configuration

### application.yaml

```yaml
server:
  port: 8080  # Gateway port

services:
  user-service:
    url: http://localhost:8081
    timeout: 5000  # milliseconds
  product-service:
    url: http://localhost:8082
    timeout: 5000
  order-service:
    url: http://localhost:8083
    timeout: 5000
```

### Environment Variables

สามารถ override configuration ด้วย environment variables:

```bash
export SPRING_DATASOURCE_URL=jdbc:postgresql://localhost:5432/gateway_db
export SPRING_DATASOURCE_USERNAME=postgres
export SPRING_DATASOURCE_PASSWORD=your_password
export SERVICES_USER_SERVICE_URL=http://user-service:8081
```

## ทดสอบ API

### ตัวอย่าง Request

```bash
# Health check
curl http://localhost:8080/health

# Get all users
curl http://localhost:8080/api/users

# Get user by ID
curl http://localhost:8080/api/users/1

# Create new user
curl -X POST http://localhost:8080/api/users \
  -H "Content-Type: application/json" \
  -d '{"name": "John Doe", "email": "john@example.com"}'

# Update user
curl -X PUT http://localhost:8080/api/users/1 \
  -H "Content-Type: application/json" \
  -d '{"name": "Jane Doe", "email": "jane@example.com"}'

# Delete user
curl -X DELETE http://localhost:8080/api/users/1
```

## Monitoring

Actuator endpoints สำหรับ monitoring:

- `/actuator/health` - Health status
- `/actuator/info` - Application info
- `/actuator/metrics` - Metrics
- `/actuator/prometheus` - Prometheus metrics

## Security

- Spring Security ถูก configure เพื่อ:
  - อนุญาต public access สำหรับ `/health` และ `/actuator/**`
  - ต้อง authentication สำหรับ `/api/**`
  - Stateless session (เหมาะสำหรับ microservices)

หากต้องการปรับแต่ง security เพิ่มเติม แก้ไขที่ `SecurityConfig.java`

## Error Handling

Gateway จัดการ errors ดังนี้:
- Timeout errors จาก downstream services
- Connection errors
- HTTP errors (4xx, 5xx)
- ส่ง standardized error response กลับไปยัง client

## การพัฒนาต่อ

### เพิ่ม Service ใหม่

1. เพิ่ม configuration ใน `application.yaml`:
```yaml
services:
  new-service:
    url: http://localhost:8084
    timeout: 5000
```

2. สร้าง Service Client ใหม่:
```java
@Service
public class NewServiceClient {
    private final WebClient.Builder webClientBuilder;
    private final ServiceConfig serviceConfig;
    // ... implement methods
}
```

3. สร้าง Controller ใหม่:
```java
@RestController
@RequestMapping("/api/new-service")
public class NewServiceController {
    private final NewServiceClient newServiceClient;
    // ... implement endpoints
}
```

### เพิ่ม Authentication

แก้ไข `SecurityConfig.java` เพื่อเพิ่ม JWT หรือ OAuth2:
```java
// Add JWT filter
// Configure OAuth2 resource server
```

## Troubleshooting

### Service Connection Error
- ตรวจสอบว่า downstream services ทำงานอยู่
- ตรวจสอบ URL และ port ใน `application.yaml`

### Timeout Error
- เพิ่มค่า timeout ใน configuration
- ตรวจสอบ performance ของ downstream services

### Database Error
- ตรวจสอบ PostgreSQL connection
- ตรวจสอบ credentials ใน `application.yaml`

## License

MIT License

