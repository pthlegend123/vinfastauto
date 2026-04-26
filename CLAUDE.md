# vinfastauto — Spring Boot Backend Reference

> Last scanned: 2026-04-26 (removed employee forgot-password; DB Migration V5; OtpPurpose=REGISTER|CUSTOMER_FORGOT_PASSWORD)
> Base package: `com.graduation.project.ecommerce.vinfastauto`

---

## Tech Stack

| Technology | Version | Notes |
|---|---|---|
| Java | 21 | |
| Spring Boot | 4.0.5 | |
| Maven | via `mvnw` | |
| MySQL | 8.x | port 3306, db: `vinfast_ecommerce` |
| JJWT | 0.12.6 | HS256, stateless, 7-day expiry |
| Spring Security | bundled | BCrypt passwords, CSRF disabled |
| MapStruct | 1.5.5 | compile-time DTO ↔ Entity mapping |
| Cloudinary | 2.0.0 | image upload via HTTP5 SDK |
| SpringDoc / Swagger UI | 2.8.5 | |
| dotenv-java | 2.2.4 | `.env` support |
| Lombok | latest | |
| Spring Session JDBC | bundled | |

---

## Running

```bash
cd vinfastauto
./mvnw spring-boot:run
# or build and run jar
./mvnw clean package && java -jar target/vinfastauto-*.jar
```

- API base: `http://localhost:8080/api/v1`
- Swagger UI: `http://localhost:8080/swagger-ui.html`
- Dev DB: `root / 123456`
- `spring.jpa.hibernate.ddl-auto=validate` — schema must exist before starting

---

## Package Structure

```
src/main/java/com/graduation/project/ecommerce/vinfastauto/
├── VinfastautoApplication.java
├── commons/
│   ├── constants/
│   │   └── AppConstants.java          — DEFAULT_SORT_BY, DEFAULT_SORT_DIR, pagination defaults
│   └── utils/
│       └── StringUtils.java
├── configs/
│   ├── CloudinaryConfig.java          — Cloudinary SDK bean
│   ├── CorsConfig.java                — CORS rules
│   └── security/
│       ├── JwtAuthFilter.java         — extracts + validates Bearer token, sets SecurityContext
│       ├── JwtProperties.java         — @ConfigurationProperties: secret, expiration
│       ├── JwtService.java            — generateToken(), extractUsername/Role/Code(), isTokenValid()
│       └── SecurityConfig.java        — stateless session, public URL whitelist, BCrypt bean
├── controllers/
│   ├── CustomerAuthController.java    — POST /auth/customer/register, /login
│   ├── InternalAuthController.java    — POST /internal/auth/login
│   ├── EmployeeController.java        — GET/PUT /internal/employees/** (MANAGER, Sprint 2)
│   ├── ProductController.java         — GET /products/get-all, /{productCode}
│   ├── InternalProductController.java — GET /internal/products/** (SALES/MANAGER, Sprint 2)
│   ├── InternalDashboardController.java — GET /internal/dashboard/stats (Sprint 2)
│   └── OtpController.java             — POST /otp/send, /verify, /register
├── dtos/
│   ├── CarDto.java
│   ├── CustomerDto.java
│   ├── EmployeeDto.java
│   ├── InvoiceDto.java
│   ├── MasterColorDto.java
│   ├── MotorcycleDto.java
│   ├── NotificationDto.java
│   ├── OrderDto.java
│   ├── OrderStatusHistoryDto.java
│   ├── OtpVerificationDto.java
│   ├── ProductDto.java
│   ├── ProductImageDto.java
│   ├── ProductSkuDto.java
│   ├── ProductVariantDto.java
│   ├── TestDriveDto.java
│   ├── VariantColorDto.java
│   ├── request/
│   │   ├── CustomerRegisterRequest.java
│   │   ├── EmployeeRegisterRequest.java
│   │   ├── LoginRequest.java           — username + password
│   │   ├── OtpSendRequest.java         — phone
│   │   ├── OtpVerifyRequest.java       — phone + otpCode
│   │   └── PhoneRegisterRequest.java   — phone + fullName + password (post-OTP)
│   └── response/
│       ├── EmployeeLoginResponse.java
│       ├── LoginResponse.java          — accessToken + CustomerDto
│       └── PagedResponse.java          — content, page, size, totalElements, totalPages, last
├── entities/
│   ├── BaseEntity.java                — @MappedSuperclass: createdAt, updatedAt, status
│   ├── Car.java                       — product_code FK → products, seating/drivetrain/adas/airbags
│   ├── Customer.java                  — eKYC fields, isPhoneVerified, KycStatus, Status
│   ├── Employee.java                  — EmployeeRole, Status
│   ├── Invoice.java                   — InvoiceType, PaymentMethod, InvoiceStatus
│   ├── MasterColor.java               — color_code, color_hex, color_hex_2
│   ├── Motorcycle.java                — motor_power, waterproof_standard, trunk_volume
│   ├── Notification.java              — NotificationType, is_readed
│   ├── Order.java                     — OrderStatus lifecycle, deposit/total, test_drive_date, handover_date
│   ├── OrderStatusHistory.java        — audit trail per order
│   ├── OtpVerification.java           — phone, otp_code, expires_at, is_verified
│   ├── Product.java                   — ProductType enum, @OneToOne Car/Motorcycle, @OneToMany variants
│   ├── ProductImage.java              — image_url, is_thumbnail, display_order
│   ├── ProductSku.java                — sku, stock_quantity, FK variant+color
│   ├── ProductVariant.java            — variant_code, price, battery_capacity, range_per_charge
│   └── TestDrive.java                 — TestDriveStatus, scheduled_date, cancellation_reason
├── enums/
│   ├── EmployeeRole.java              — SALES, MANAGER
│   ├── InvoiceStatus.java             — PENDING, PAID, CANCELLED
│   ├── InvoiceType.java               — DEPOSIT, FINAL_PAYMENT, DIRECT_PURCHASE, REFUND
│   ├── KycStatus.java                 — UNVERIFIED, PENDING, VERIFIED, REJECTED
│   ├── NotificationType.java          — ORDER, TEST_DRIVE
│   ├── OrderStatus.java               — PENDING_DEPOSIT → DEPOSIT_PAID → SALES_CONFIRMED → DELIVERED | CANCELLED → REFUND_PENDING → REFUNDED
│   ├── OtpPurpose.java                — REGISTER | CUSTOMER_FORGOT_PASSWORD
│   ├── PaymentMethod.java             — CASH, BANK_TRANSFER, CREDIT_CARD
│   ├── ProductType.java               — CAR, MOTORCYCLE
│   ├── Role.java                      — generic CUSTOMER / EMPLOYEE/MANAGER roles for JWT
│   ├── Status.java                    — ACTIVE, INACTIVE (used by BaseEntity)
│   └── TestDriveStatus.java           — PENDING, CONFIRMED, COMPLETED, CANCELLED
├── exceptions/
│   ├── AppException.java              — wraps ErrorCode, extends RuntimeException
│   ├── ErrorCode.java                 — enum: code (int) + message (String) + HttpStatus
│   └── handler/
│       └── GlobalExceptionHandler.java — @RestControllerAdvice, maps AppException → ApiResponse
├── mappers/                           — MapStruct interfaces (compile-time generated)
│   ├── BaseMapper.java
│   ├── CarMapper.java
│   ├── CustomerMapper.java
│   ├── EmployeeMapper.java
│   ├── MasterColorMapper.java
│   ├── MotorcycleMapper.java
│   ├── ProductImageMapper.java
│   ├── ProductMapper.java
│   ├── ProductSkuMapper.java
│   ├── ProductVariantMapper.java
│   └── VariantColorMapper.java
├── payloads/
│   └── ApiResponse.java               — success(msg, data) / error(errorCode, msg) static factories
├── repositories/                      — Spring Data JPA interfaces
│   ├── CarRepository.java
│   ├── CustomerRepository.java        — existsByUsername/Phone/Email/CustomerCode, findByUsername
│   ├── EmployeeRepository.java
│   ├── InvoiceRepository.java
│   ├── MasterColorRepository.java
│   ├── MotorcycleRepository.java
│   ├── NotificationRepository.java
│   ├── OrderRepository.java
│   ├── OrderStatusHistoryRepository.java
│   ├── OtpVerificationRepository.java
│   ├── ProductImageRepository.java
│   ├── ProductRepository.java
│   ├── ProductSkuRepository.java
│   ├── ProductVariantRepository.java
│   ├── TestDriveRepository.java
│   └── VariantColorRepository.java
└── services/
    ├── CloudinaryService.java
    ├── CustomerService.java
    ├── DashboardService.java          — getStats() ← Sprint 2
    ├── EmployeeService.java
    ├── OtpService.java
    ├── ProductService.java
    └── impl/
        ├── CustomerServiceImpl.java
        ├── DashboardServiceImpl.java  — aggregates counts + recent 5 orders/test-drives ← Sprint 2
        ├── EmployeeServiceImpl.java
        ├── OtpServiceImpl.java
        └── ProductServiceImpl.java
```

---

## API Endpoints

### Customer Auth — `/auth/customer` (Public)

| Method | Path | Request Body | Response |
|---|---|---|---|
| POST | `/auth/customer/register` | `CustomerRegisterRequest` | `ApiResponse<CustomerDto>` 201 |
| POST | `/auth/customer/login` | `LoginRequest` | `ApiResponse<LoginResponse>` 200 |

### OTP Flow — `/otp` (Public, 3-step phone verification for customer registration)

| Method | Path | Request Body | Description |
|---|---|---|---|
| POST | `/otp/send` | `{ phone }` | Sends OTP (5-min expiry; dev: logs to console) — purpose: REGISTER |
| POST | `/otp/verify` | `{ phone, otpCode }` | Sets `is_verified = true` on OTP record |
| POST | `/otp/register` | `{ phone, fullName, password }` | Registers Customer after verified OTP, deletes OTP record |

**Note:** OTP records are differentiated by `purpose` column (`OtpPurpose` enum):
- `REGISTER` — customer phone-verification signup flow (`/otp/**`)
- `CUSTOMER_FORGOT_PASSWORD` — customer password reset (`/auth/customer/forgot-password/**`)

Employees do **not** have a forgot-password OTP flow. Self-service password change uses `PUT /internal/employees/change-password` (requires current password); manager force-reset uses `PUT /internal/employees/{code}/change-password`.

### Internal Auth — `/internal/auth` (Public)

| Method | Path | Request Body | Response |
|---|---|---|---|
| POST | `/internal/auth/login` | `LoginRequest` | `ApiResponse<EmployeeLoginResponse>` |

### Employee Management — `/internal/employees` (JWT required)

| Method | Path | Auth | Request Body / Params | Response |
|---|---|---|---|---|
| POST | `/internal/employees/register` | MANAGER | `EmployeeRegisterRequest` | `ApiResponse<EmployeeDto>` 201 |
| GET | `/internal/employees` | MANAGER | `?page=0&size=10&role=&status=` | `ApiResponse<PagedResponse<EmployeeDto>>` |
| GET | `/internal/employees/{employeeCode}` | MANAGER | — | `ApiResponse<EmployeeDto>` |
| PUT | `/internal/employees/{employeeCode}` | MANAGER | `UpdateEmployeeRequest` | `ApiResponse<EmployeeDto>` |
| PUT | `/internal/employees/{employeeCode}/deactivate` | MANAGER | — | `ApiResponse<EmployeeDto>` |
| PUT | `/internal/employees/{employeeCode}/activate` | MANAGER | — | `ApiResponse<EmployeeDto>` |
| PUT | `/internal/employees/change-password` | Any Employee JWT | `{ currentPassword, newPassword }` | Self-service change; validates current password |
| PUT | `/internal/employees/{employeeCode}/change-password` | MANAGER JWT | `{ newPassword }` | Force-reset any employee's password (no current password needed) |

### Internal Products — `/internal/products` (JWT required, SALES or MANAGER role)

| Method | Path | Query Params | Response |
|---|---|---|---|
| GET | `/internal/products` | `page=0, size=10, search=` | `ApiResponse<PagedResponse<ProductDto>>` |
| GET | `/internal/products/{productCode}` | — | `ApiResponse<ProductDto>` |

### Dashboard — `/internal/dashboard` (JWT required, SALES or MANAGER role)

| Method | Path | Response |
|---|---|---|
| GET | `/internal/dashboard/stats` | `ApiResponse<DashboardStatsDto>` — totals + 5 recent orders + 5 recent test drives |

### Products — `/products` (Public)

| Method | Path | Query Params | Response |
|---|---|---|---|
| GET | `/products/get-all` | `page=0, size=10, sortBy, sortDir` | `ApiResponse<PagedResponse<ProductDto>>` |
| GET | `/products/{productCode}` | — | `ApiResponse<ProductDto>` |

---

## Security

### Public URL Whitelist (`SecurityConfig.java`)

```
/auth/customer/**
/internal/auth/**
/otp/**
/products/**
/swagger-ui/**
/api-docs/**
/actuator/**
```

All other paths require `Authorization: Bearer <token>`.

### JWT (`JwtService.java`)

Claims stored in token:
- `sub` — username
- `role` — `"CUSTOMER"` or `"EMPLOYEE"`
- `code` — customerCode or employeeCode

Methods: `generateToken()`, `extractUsername()`, `extractRole()`, `extractCode()`, `isTokenValid()`

---

## Entity Relationships

```
Product
  ├── @OneToOne  → Car          (cascade ALL, FK: product_code)
  ├── @OneToOne  → Motorcycle   (cascade ALL, FK: product_code)
  └── @OneToMany → ProductVariant (cascade ALL)
        └── @ManyToOne → ProductSku  (FK: variant_code + color_code)
              └── @OneToMany → ProductImage (cascade ALL)

Customer
  ├── @OneToMany → Order        (cascade ALL)
  ├── @OneToMany → TestDrive    (cascade ALL)
  └── @OneToMany → Notification (cascade ALL)

Employee
  ├── @OneToMany → TestDrive    (lazy, no cascade)
  ├── @OneToMany → Order        (lazy, no cascade)
  └── @OneToMany → Invoice      (cascade ALL)

Order
  ├── @ManyToOne → Customer
  ├── @ManyToOne → Employee (assignedEmployee, nullable)
  ├── @ManyToOne → ProductSku
  ├── @OneToMany → OrderStatusHistory (cascade ALL)
  └── @OneToMany → Invoice (cascade ALL)
```

---

## Error Codes (`ErrorCode.java`)

| Code | Key | HTTP Status |
|---|---|---|
| 9999 | UNCATEGORIZED_EXCEPTION | 500 |
| 1001 | INVALID_KEY | 400 |
| 1002 | UNAUTHENTICATED | 401 |
| 1003 | UNAUTHORIZED | 403 |
| 1004 | NOT_FOUND | 404 |
| 1005 | INVALID_REQUEST | 400 |
| 2001 | USER_NOT_FOUND | 404 |
| 2002 | USER_ALREADY_EXISTS | 409 |
| 2003 | WRONG_PASSWORD | 400 |
| 3001 | PRODUCT_NOT_FOUND | 404 |
| 4001 | CUSTOMER_NOT_FOUND | 404 |
| 5001 | EMPLOYEE_NOT_FOUND | 404 |
| 6001 | USERNAME_ALREADY_EXISTS | 409 |
| 6002 | PHONE_ALREADY_EXISTS | 409 |
| 6003 | EMAIL_ALREADY_EXISTS | 409 |
| 6004 | IMAGE_UPLOAD_FAILED | 500 |
| 7001 | OTP_NOT_FOUND | 400 |
| 7002 | OTP_INVALID | 400 |
| 7003 | OTP_NOT_VERIFIED | 400 |

---

## Key Service Logic

### `CustomerServiceImpl`

- `register()` — validates uniqueness (username, phone, email), BCrypt-encodes password, generates `CUS-XXXXXXXX` code (UUID-based, unique-checked loop), saves Customer.
- `login()` — finds by username, validates password with BCrypt, checks `Status.ACTIVE`, generates JWT with `role=CUSTOMER`.

### `OtpServiceImpl`

1. `sendOtp(phone)` — creates `OtpVerification` with 5-min expiry; dev: logs OTP to console.
2. `verifyOtp(phone, code)` — validates code + expiry, sets `is_verified = true`.
3. `registerAfterVerify(phone, fullName, password)` — requires `is_verified = true`, creates Customer without username/password_hash requirement, deletes OTP record.

### `JwtService`

- `generateToken(username, role, code)` — HS256, expiry from `JwtProperties.expiration` (7 days).
- `isTokenValid(token)` — parses and checks expiration; returns `false` on any `JwtException`.

---

## API Response Envelope

```java
// ApiResponse<T>
{
  "success": true,
  "message": "...",
  "data": { ... },       // null on error
  "errorCode": null      // set on error
}

// PagedResponse<T>
{
  "content": [...],
  "page": 0,
  "size": 10,
  "totalElements": 42,
  "totalPages": 5,
  "last": false
}
```

---

## Development Notes

1. **OTP stub** — `OtpServiceImpl` logs OTP to `System.out.println`. No SMS integration in dev.
2. **Hardcoded credentials** — `root/123456` in `application.properties`. Use `.env` (dotenv-java) for prod.
3. **JWT secret** — Base64-encoded in `application.properties`. Rotate before production.
4. **ddl-auto=validate** — Hibernate does NOT create/alter tables. Run SQL scripts first.
5. **Employee role in DB** — DB uses `SALES`/`MANAGER`; `EmployeeRole` enum matches. Note: `Role.java` enum holds generic `CUSTOMER`/`EMPLOYEE` values used in JWT claims, not in the `employees` table.
6. **OTP purpose namespacing** — `OtpPurpose` enum has 2 values: `REGISTER`, `CUSTOMER_FORGOT_PASSWORD`. DB column also retains a legacy `FORGOT_PASSWORD` value (Migration V3) for backward compatibility; Java code never writes it. All OTP comparisons use `timingSafeEquals()` (via `MessageDigest.isEqual`) to prevent timing attacks.
7. **Manager force-reset** — `EmployeeService.forceChangePassword(code, newPassword)` bypasses current-password validation. Separate from `changePassword()` which requires the current password. Controller routes: `PUT /change-password` (self) vs `PUT /{code}/change-password` (manager).
