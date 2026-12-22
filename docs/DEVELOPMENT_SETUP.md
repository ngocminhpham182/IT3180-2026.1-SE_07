# Thiết lập môi trường phát triển BlueMoon

Tài liệu này hướng dẫn cài đặt và chạy BlueMoon trên máy cá nhân: cài Java, Node.js, PostgreSQL; tải mã nguồn; tạo database; cấu hình biến môi trường; chạy backend, frontend và bộ kiểm thử.

Các lệnh mẫu viết cho Windows PowerShell. Trên Linux và macOS, thay `.\mvnw.cmd` bằng `./mvnw` và `$env:TEN = "gia_tri"` bằng `export TEN="gia_tri"`.

## Mục lục

1. [Phần mềm cần cài](#1-phần-mềm-cần-cài)
2. [Tải mã nguồn](#2-tải-mã-nguồn)
3. [Tạo database](#3-tạo-database)
4. [Flyway, migration và dữ liệu mẫu](#4-flyway-migration-và-dữ-liệu-mẫu)
5. [Biến môi trường và cấu hình](#5-biến-môi-trường-và-cấu-hình)
6. [Chạy backend](#6-chạy-backend)
7. [Chạy frontend](#7-chạy-frontend)
8. [Đăng nhập thử](#8-đăng-nhập-thử)
9. [Chạy kiểm thử](#9-chạy-kiểm-thử)
10. [Chạy bằng Docker](#10-chạy-bằng-docker)
11. [Lỗi thường gặp](#11-lỗi-thường-gặp)

## 1. Phần mềm cần cài

| Phần mềm | Phiên bản | Ghi chú |
|---|---|---|
| JDK | 25 | `pom.xml` đặt `java.version` là 25. Không cần cài Maven, dự án có Maven Wrapper. |
| Node.js | 22.12 trở lên | Kèm npm. `frontend/package.json` yêu cầu `>=22.12.0`. |
| PostgreSQL | 17 | Cần quyền tạo extension `pg_trgm`, `pgcrypto`, `unaccent`. |
| Git | Bất kỳ bản gần đây | |

### Java

1. Tải JDK 25 từ [Adoptium](https://adoptium.net/) hoặc [Oracle](https://www.oracle.com/java/technologies/downloads/) và cài đặt.
2. Đặt biến `JAVA_HOME` trỏ tới thư mục JDK và thêm `%JAVA_HOME%\bin` vào `PATH`.
3. Kiểm tra:

```powershell
java -version
```

Kết quả phải ghi phiên bản 25.

### Node.js

1. Tải bản LTS (22 hoặc 24) từ [nodejs.org](https://nodejs.org/) và cài đặt.
2. Kiểm tra:

```powershell
node -v
npm -v
```

### PostgreSQL

1. Tải PostgreSQL 17 từ [postgresql.org/download](https://www.postgresql.org/download/) và cài đặt. Ghi lại mật khẩu của người dùng `postgres` và cổng (mặc định 5432).
2. Trên Windows, thêm thư mục `bin` của PostgreSQL (ví dụ `C:\Program Files\PostgreSQL\17\bin`) vào `PATH` để dùng lệnh `psql`.
3. Kiểm tra:

```powershell
psql --version
```

## 2. Tải mã nguồn

```powershell
git clone https://github.com/ngocminhpham182/IT3180-2026.1-SE_07.git
cd IT3180-2026.1-SE_07
```

Thư mục chính:

| Thư mục | Nội dung |
|---|---|
| `backend/` | Spring Boot |
| `frontend/` | React + Vite |
| `docs/` | Tài liệu |

## 3. Tạo database

Mở `psql` bằng người dùng quản trị:

```powershell
psql -U postgres
```

Tạo database:

```sql
CREATE DATABASE bluemoon;
```

Người dùng database mà backend dùng phải có quyền tạo extension (`pg_trgm`, `pgcrypto`, `unaccent`). Người dùng `postgres` mặc định có quyền này.

Database phải **trống** (chưa có bảng nào) ở lần chạy đầu. Nếu database đã có bảng tạo từ `Schema.sql` cũ, xem [mục 11](#11-lỗi-thường-gặp).

Không chạy tay `docs/database/Schema.sql` và `docs/database/insert_data.sql`. Hai tệp này chỉ để tham khảo; Flyway mới là nguồn khởi tạo database.

## 4. Flyway, migration và dữ liệu mẫu

### Flyway hoạt động thế nào

Backend dùng Flyway để quản lý phiên bản database. Cấu hình nằm trong `application.properties`:

```properties
spring.flyway.enabled=true
spring.flyway.locations=classpath:db/migration
spring.jpa.hibernate.ddl-auto=validate
```

Mỗi lần backend khởi động:

1. Flyway chạy callback `beforeMigrate.sql`, rồi đọc các script phiên bản trong `backend/src/main/resources/db/migration/`.
2. Flyway so với bảng `flyway_schema_history` trong database và chạy những script chưa được chạy, theo thứ tự phiên bản.
3. Hibernate kiểm tra (`validate`) rằng các bảng khớp với entity. Hibernate không tự tạo hay sửa bảng.
4. Một số lớp khởi tạo trong `config/` (`ApartmentSchemaMigrationInitializer`, `NotificationSchemaInitializer`, `ReportingSchemaInitializer`, `DatabaseSequenceSynchronizer`) bổ sung phần schema còn thiếu và đồng bộ sequence.

Bạn không cần chạy lệnh Flyway nào bằng tay.

### Script hiện có

| Script | Nội dung |
|---|---|
| `beforeMigrate.sql` | Callback, chạy trước mỗi lần migrate: tạo extension `unaccent` và hàm `f_unaccent` nếu chưa có |
| `V1__initial_database_setup.sql` | Tạo extension, 29 bảng, chỉ mục, ràng buộc và nạp dữ liệu mẫu (695 lệnh `INSERT`) |

### Dữ liệu mẫu

Sau lần khởi động đầu tiên, database có sẵn:

- 42 căn hộ, 26 hộ gia đình, 77 nhân khẩu.
- 8 khoản thu, kỳ thu tháng 12/2026 đang mở với 146 khoản phải thu, 16 phiếu thu.
- 2 đợt vận động đóng góp, 18 phương tiện.
- Tài khoản mẫu cho cả bốn vai trò (xem [mục 8](#8-đăng-nhập-thử)).

### Thêm migration mới

1. Tạo tệp mới trong `backend/src/main/resources/db/migration/` theo mẫu `V<số>__<mô_tả>.sql`, ví dụ `V2__add_receipt_cancel_reason.sql`. Số phiên bản phải lớn hơn số hiện có; có hai dấu gạch dưới sau số.
2. Viết lệnh SQL cho PostgreSQL.
3. Chạy lại backend. Flyway tự áp dụng script mới.

Không sửa script đã được áp dụng (kể cả `V1`). Flyway lưu checksum của từng script; sửa nội dung sẽ làm backend dừng với lỗi `Migration checksum mismatch` trên những máy đã chạy script đó.

### Tạo lại database từ đầu

```sql
DROP DATABASE bluemoon;
```

Sau đó làm lại [mục 3](#3-tạo-database) và chạy backend.

## 5. Biến môi trường và cấu hình

### Backend

Tệp `application.properties` không nằm trong repository (đã khai báo trong `.gitignore`). Tạo nó từ tệp mẫu:

```powershell
Copy-Item backend/src/main/resources/application.example.properties backend/src/main/resources/application.properties
```

Tệp này đọc giá trị từ biến môi trường. Bốn biến bắt buộc:

| Biến | Bắt buộc | Ý nghĩa | Ví dụ |
|---|---|---|---|
| `DB_URL` | Có | Chuỗi kết nối JDBC | `jdbc:postgresql://localhost:5432/bluemoon` |
| `DB_USERNAME` | Có | Người dùng PostgreSQL | `postgres` |
| `DB_PASSWORD` | Có | Mật khẩu PostgreSQL | |
| `JWT_SECRET` | Có | Khóa ký JWT, ít nhất 32 ký tự (256 bit) | Một chuỗi ngẫu nhiên tự đặt |

Đặt biến trong phiên PowerShell hiện tại:

```powershell
$env:DB_URL = "jdbc:postgresql://localhost:5432/bluemoon"
$env:DB_USERNAME = "postgres"
$env:DB_PASSWORD = "<mật khẩu PostgreSQL của bạn>"
$env:JWT_SECRET = "<chuỗi bí mật tự đặt, ít nhất 32 ký tự>"
```

Biến đặt theo cách này chỉ có hiệu lực trong cửa sổ đang mở. Có hai cách khác:

- **Trong IDE:** khai báo bốn biến trong cấu hình chạy (IntelliJ: Run/Debug Configurations → Environment variables; VS Code: mục `env` trong `launch.json`).
- **Ghi thẳng vào `application.properties`:** thay `${DB_URL}` và các biến còn lại bằng giá trị thật. Tệp này không được commit, nên không lộ mật khẩu lên repository.

Các thuộc tính tùy chọn, đặt trong `application.properties`:

| Thuộc tính | Mặc định | Ý nghĩa |
|---|---|---|
| `jwt.expiration-seconds` | `28800` | Thời hạn token, tính bằng giây (8 giờ) |
| `bluemoon.auto-billing.enabled` | `true` | Bật tác vụ lập phí tự động |
| `bluemoon.auto-billing.cron` | `0 0 0 1 * *` | Lịch chạy: 0 giờ ngày 1 hằng tháng |
| `bluemoon.feedback.limit-per-day` | `10` | Số góp ý tối đa mỗi tài khoản mỗi ngày |
| `bluemoon.report.max-export-rows` | `20000` | Số dòng tối đa khi xuất báo cáo |
| `spring.servlet.multipart.max-file-size` | `5MB` | Dung lượng tối đa của một tệp tải lên |
| `spring.jpa.show-sql` | `false` | In câu SQL ra log |

### Frontend

Frontend chạy được ngay với giá trị mặc định. Nếu cần đổi, tạo tệp `frontend/.env` từ `frontend/.env.example`:

| Biến | Mặc định | Ý nghĩa |
|---|---|---|
| `VITE_API_BASE_URL` | `/api/v1` | Tiền tố đường dẫn API mà frontend gọi |
| `API_PROXY_TARGET` | `http://localhost:8080` | Địa chỉ backend mà máy chủ dev của Vite chuyển tiếp tới |

Khi chạy `npm run dev`, Vite nhận request `/api/v1/...`, bỏ tiền tố `/api/v1` rồi chuyển tới backend. Không đặt mật khẩu hay khóa bí mật vào biến `VITE_*`, vì các biến này được đóng gói vào mã chạy trên trình duyệt.

### Docker Compose

Tệp `.env.example` ở thư mục gốc chỉ dùng khi chạy bằng Docker:

| Biến | Ý nghĩa |
|---|---|
| `WEB_PORT` | Cổng truy cập ứng dụng, mặc định 3000 |
| `DB_PASSWORD` | Mật khẩu PostgreSQL trong container |
| `JWT_SECRET` | Khóa ký JWT |
| `DEMO_ENABLED`, `DEMO_PASSWORD` | Bật bộ tạo dữ liệu demo và mật khẩu tài khoản demo |

## 6. Chạy backend

Trong cửa sổ đã đặt biến môi trường:

```powershell
cd backend
.\mvnw.cmd spring-boot:run
```

Lần đầu Maven tải thư viện nên mất vài phút. Backend sẵn sàng khi log có dòng `Started BluemoonApplication`. Kiểm tra bằng cách đăng nhập thử:

```powershell
curl.exe -X POST http://localhost:8080/auth/login -H "Content-Type: application/json" -d '{\"username\":\"haian\",\"password\":\"<mật khẩu trong account.json>\"}'
```

Phản hồi có `"success":true` và một `accessToken` là backend đã chạy đúng. Endpoint `/health` chỉ có ở profile `docker`.

Đóng gói thành tệp JAR:

```powershell
.\mvnw.cmd -DskipTests package
java -jar target/bluemoon-0.0.1-SNAPSHOT.jar
```

## 7. Chạy frontend

Mở cửa sổ dòng lệnh thứ hai:

```powershell
cd frontend
npm install
npm run dev
```

Mở `http://localhost:5173`. Các lệnh khác:

| Lệnh | Tác dụng |
|---|---|
| `npm run build` | Tạo bản build trong `frontend/dist/` |
| `npm run preview` | Chạy thử bản build |
| `npm run format` | Định dạng mã bằng Prettier |

## 8. Đăng nhập thử

Tài khoản mẫu do migration tạo:

| Vai trò | Tên đăng nhập |
|---|---|
| Ban quản trị | `haian`, `quyet` |
| Kế toán | `mailan`, `hoangnam` |
| Cơ quan chức năng | `vanthang` |
| Cư dân | `vanan`, `tranbinh`, `qvinh`, `dungbui`, `vandung`, `phgia` |

Mật khẩu của từng tài khoản nằm trong [database/account.json](database/account.json). Đây là tài khoản dùng cho phát triển; không dùng trên môi trường thật.

## 9. Chạy kiểm thử

Backend:

```powershell
cd backend
.\mvnw.cmd test
```

Bộ test backend dùng H2 trong bộ nhớ, không cần PostgreSQL, biến môi trường hay `application.properties`. Chạy riêng bộ test tích hợp API:

```powershell
.\mvnw.cmd test "-Dtest=ReportingApiIntegrationTest"
```

Frontend:

```powershell
cd frontend
npm run check                      # node:test + Vitest
npx playwright install chromium    # chỉ cần lần đầu
npm run build
npm run test:browser               # Playwright, chạy trên bản build
```

Kết quả lần chạy gần nhất và danh sách lỗi đang mở: [testing/TEST_REPORT.md](testing/TEST_REPORT.md).

## 10. Chạy bằng Docker

Hướng dẫn nằm trong [DOCKER.md](../DOCKER.md). Cách này không cần cài Java, Node.js hay PostgreSQL trên máy.

## 11. Lỗi thường gặp

| Hiện tượng | Nguyên nhân | Cách xử lý |
|---|---|---|
| `'url' must start with "jdbc"` khi chạy backend | Chưa đặt `DB_URL` trong cửa sổ đang chạy, hoặc chưa tạo `application.properties` | Làm lại [mục 5](#5-biến-môi-trường-và-cấu-hình) trong đúng cửa sổ chạy backend |
| `function f_unaccent(text) does not exist` | Thiếu tệp `db/migration/beforeMigrate.sql`, hoặc người dùng database không có quyền tạo extension `unaccent` | Kiểm tra tệp còn trong mã nguồn; dùng người dùng database có quyền tạo extension |
| `Found non-empty schema(s) "public" but no schema history table` | Database đã có bảng từ trước khi dùng Flyway | Dùng database trống. Nếu cần giữ dữ liệu cũ, thêm tạm `spring.flyway.baseline-on-migrate=true` vào `application.properties` |
| `Migration checksum mismatch` | Script đã áp dụng bị sửa nội dung | Hoàn tác thay đổi trong script, hoặc tạo lại database |
| `Schema-validation: missing table` hoặc `missing column` | Entity và database lệch nhau | Kiểm tra migration đã chạy đủ chưa; viết migration mới cho thay đổi schema |
| `password authentication failed for user` | Sai `DB_USERNAME` hoặc `DB_PASSWORD` | Thử đăng nhập bằng `psql` với cùng thông tin |
| `WeakKeyException` khi khởi động | `JWT_SECRET` ngắn hơn 32 ký tự | Đặt chuỗi dài hơn |
| `Port 8080 was already in use` | Cổng đang bị chương trình khác dùng | Tắt chương trình đó, hoặc thêm `server.port=8081` và đặt `API_PROXY_TARGET=http://localhost:8081` cho frontend |
| Frontend báo lỗi mạng khi đăng nhập | Backend chưa chạy hoặc sai `API_PROXY_TARGET` | Kiểm tra log backend đã có dòng `Started BluemoonApplication` và đúng cổng |
| `npm install` báo `Unsupported engine` | Node.js cũ hơn 22.12 | Nâng cấp Node.js |
