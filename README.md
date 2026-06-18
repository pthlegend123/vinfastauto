# VinFast Auto Backend

Backend API cho he thong VinFast ecommerce: xac thuc khach hang/nhan vien, OTP Telegram, don hang, lai thu, bao duong, hoa don, VNPay, Cloudinary va notification.

## Yeu Cau

- Java 21
- MySQL 8.x
- Maven wrapper da co san trong repo: `mvnw`, `mvnw.cmd`
- Telegram bot token neu muon dung OTP/notification qua Telegram
- Cloudinary account neu muon upload anh KYC/san pham
- VNPay sandbox hoac thong tin gia lap de app khoi dong local

## Cau Truc Chinh

```text
src/main/java/com/graduation/project/ecommerce/vinfastauto
  configs/       Cau hinh JWT, security, Cloudinary, Telegram, VNPay
  controllers/   REST API controllers
  entities/      JPA entities
  repositories/  Spring Data JPA repositories
  services/      Business logic
  mappers/       MapStruct mappers
src/main/resources/application.properties
src/test/java/... Unit va Spring context tests
```

## Tao Database

Tu thu muc goc project, tao database bang file SQL:

Bash/macOS/Linux:

```bash
mysql -u root -p < "vinfast-ecommerce DB/db_create_products.sql"
mysql -u root -p vinfast_ecommerce < "vinfast-ecommerce DB/db_insert_data_products.sql"
```

PowerShell:

```powershell
Get-Content -Path "vinfast-ecommerce DB\db_create_products.sql" | mysql -u root -p
Get-Content -Path "vinfast-ecommerce DB\db_insert_data_products.sql" | mysql -u root -p vinfast_ecommerce
```

Neu database da ton tai va chi can cap nhat cot Telegram chat id:

Bash/macOS/Linux:

```bash
mysql -u root -p vinfast_ecommerce < "vinfast-ecommerce DB/db_migrate_add_customer_telegram_chat_id.sql"
```

PowerShell:

```powershell
Get-Content -Path "vinfast-ecommerce DB\db_migrate_add_customer_telegram_chat_id.sql" | mysql -u root -p vinfast_ecommerce
```

Luu y: backend dang dung `spring.jpa.hibernate.ddl-auto=validate`, nen schema DB phai khop entity truoc khi app chay.

## Cau Hinh Moi Truong

Tao file `.env` trong thu muc `vinfastauto`. File `.env` da bi ignore, khong commit file nay.

```env
SPRING_DATASOURCE_URL=jdbc:mysql://localhost:3306/vinfast_ecommerce?useSSL=false&serverTimezone=UTC&allowPublicKeyRetrieval=true
SPRING_DATASOURCE_USERNAME=root
SPRING_DATASOURCE_PASSWORD=123456
SPRING_JPA_SHOW_SQL=true
SPRING_JPA_FORMAT_SQL=true

JWT_SECRET=VmlGYXN0QXV0b1NlY3JldEtleUZvckpXVEF1dGhlbnRpY2F0aW9uMjAyNQ==
JWT_EXPIRATION=604800000

CLOUDINARY_URL=cloudinary://<api-key>:<api-secret>@<cloud-name>

TELEGRAM_BOT_TOKEN=<telegram-bot-token>
TELEGRAM_API_URL=https://api.telegram.org/bot
TELEGRAM_BOT_URL=https://t.me/<bot-username>?start

VNP_HASH_SECRET=<vnpay-hash-secret>
VNP_TMN_CODE=<vnpay-terminal-code>
VNP_RETURN_URL=http://localhost:5173/payment-result
VNP_INTERNAL_RETURN_URL=http://localhost:5174/payment-result

GEMINI_API_KEY=<gemini-api-key>
GEMINI_MODEL=gemini-3.1-flash-lite
GEMINI_TIMEOUT_SECONDS=12
```

Co the override bang environment variables thay vi `.env`.

## Chay Local

Windows:

```bash
cd vinfastauto
.\mvnw.cmd spring-boot:run
```

macOS/Linux:

```bash
cd vinfastauto
./mvnw spring-boot:run
```

Mac dinh API chay tai:

```text
http://localhost:8080/api/v1
```

Swagger UI:

```text
http://localhost:8080/api/v1/swagger-ui.html
```

Health check:

```text
http://localhost:8080/api/v1/actuator/health
```

## Test Va Build

Chay test:

```bash
.\mvnw.cmd test
```

Build jar:

```bash
.\mvnw.cmd clean package
```

Chay jar:

```bash
java -jar target/vinfastauto-0.0.1-SNAPSHOT.jar
```

## Ghi Chu Telegram Notification

- Khi user lay OTP qua Telegram va chia se contact, backend luu `customers.telegram_chat_id`.
- Notification trong app se duoc gui them qua Telegram neu customer da lien ket bot.
- Job nhac lich chay moi ngay luc 08:00 gio Viet Nam.
- Neu muon doi lich cron, set environment variable cua he dieu hanh truoc khi chay app:

```powershell
$env:APP_REMINDERS_CRON="0 0 8 * * *"
.\mvnw.cmd spring-boot:run
```

Trong Spring property, ten tuong ung la `app.reminders.cron`. Neu khong set, app dung mac dinh `0 0 8 * * *`.

## Loi Thuong Gap

- `Missing required environment variable`: thieu bien trong `.env`.
- `Schema validation: missing column`: DB chua chay migration moi.
- Frontend khong goi duoc API: kiem tra CORS, backend port va `VITE_API_DOMAIN` cua frontend.
- VNPay return sai trang: kiem tra `VNP_RETURN_URL` va `VNP_INTERNAL_RETURN_URL`.

Khong commit `.env`, token, key, certificate hoac password production.
