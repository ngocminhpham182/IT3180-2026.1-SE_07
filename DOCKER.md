# Chạy BlueMoon bằng Docker

Yêu cầu: Docker Engine và Compose v2 hoặc Docker Desktop chạy Linux containers.
Không cần cài Java, Node.js hay PostgreSQL trên máy host. Lần build đầu cần Internet.

## Chạy bản demo

Tại thư mục gốc repo, dùng PowerShell:

```powershell
Copy-Item .env.example .env
# Sửa DB_PASSWORD, JWT_SECRET và DEMO_PASSWORD trong .env nếu cần.
docker compose config --quiet
docker compose up -d --build --wait --wait-timeout 300
docker compose ps
```

Mở http://localhost:3000. Nếu cổng này bận, đổi `WEB_PORT` trong `.env`.
Trên Linux/macOS dùng `cp .env.example .env`. Không ghi đè `.env` đã có cấu hình của bạn.

Khi backend khởi động lần đầu, Flyway chạy `backend/src/main/resources/db/migration/` để tạo schema
và nạp dữ liệu mẫu (42 căn hộ, 26 hộ, 77 nhân khẩu, kỳ thu 12/2026 và tài khoản cho bốn vai trò):

| Tên đăng nhập | Vai trò |
| --- | --- |
| `haian`, `quyet` | Ban quản trị |
| `mailan`, `hoangnam` | Kế toán |
| `vanan`, `tranbinh`, `qvinh`, `dungbui`, `vandung`, `phgia` | Cư dân |
| `vanthang` | Cơ quan chức năng |

Mật khẩu của các tài khoản mẫu nằm trong `docs/database/account.json`. Chỉ dùng cho demo local.
Các thao tác trên UI dùng API và PostgreSQL thật, không dùng mock.

`DEMO_ENABLED` và `DEMO_PASSWORD` thuộc bộ tạo dữ liệu demo cũ (`bqt01`, `ketoan01`, `cudan01`, `coquan01`).
Bộ này chỉ chạy khi database chưa có tài khoản, căn hộ, hộ hay cư dân nào; vì migration đã nạp dữ liệu mẫu
nên nó không còn tạo gì. Có thể để `DEMO_ENABLED=false`.

## Development frontend

```powershell
docker compose -f compose.yaml -f compose.dev.yaml up -d --build --wait --wait-timeout 300
```

Vẫn mở http://localhost:3000. Sửa `frontend/src`, `public` hoặc `index.html` sẽ hot reload.
Dependencies nằm trong image Linux, không dùng `node_modules` của Windows.
Sau khi sửa package.json/package-lock.json, chạy lại lệnh build phía trên.
Backend vẫn chạy JAR; sửa Java thì build lại service:

```powershell
docker compose -f compose.yaml -f compose.dev.yaml up -d --build --force-recreate backend frontend
```

Chế độ dev mở backend tại localhost:8080 và PostgreSQL tại localhost:5433
(database/user: `bluemoon`, password từ `.env`). Dùng cổng 5433 để tránh xung đột PostgreSQL cài sẵn.
Muốn về bản FE đã build: `docker compose up -d --build --force-recreate frontend`.

## Kiến trúc và dữ liệu

- Frontend: Node 22 build Vite, Nginx phục vụ SPA; `/api/v1/` được bỏ tiền tố và proxy tới backend:8080.
- Backend: Maven + Java 25 build JAR, Java 25 runtime chạy user không phải root, profile `docker`.
- Database: PostgreSQL 17, named volume `bluemoon_postgres_data` mặc định. Compose không mở cổng database ở bản demo thường.
- Healthcheck chờ PostgreSQL sẵn sàng, backend hoàn tất startup và truy vấn được database, rồi mới chạy frontend.
- `/health` chỉ trả `UP`/`DOWN`, không trả thông tin kết nối. `/healthz` kiểm tra Nginx.
- Schema và dữ liệu mẫu do Flyway tạo (`V1__initial_database_setup.sql`; `beforeMigrate.sql` tạo hàm `f_unaccent` trước khi migrate). Profile `docker` còn bật Hibernate `update` và các initializer của repo để bổ sung phần thiếu. Thay đổi schema mới phải viết thành migration có phiên bản.

```powershell
docker compose logs --tail=100 backend
docker compose logs -f frontend
docker compose down
```

`down` giữ dữ liệu database. **`docker compose down -v` xóa dữ liệu vĩnh viễn**;
chỉ dùng nếu chủ động muốn tạo lại demo từ đầu.
Đổi `DB_PASSWORD` trong `.env` không tự đổi mật khẩu của database trong volume đã tồn tại.

## Kiểm tra sau khi khởi động

1. Ba service đều healthy trong `docker compose ps`.
2. Đăng nhập `haian`, xem Trang chủ; tải lại `/ho-so` không bị 404.
3. Chuyển dark mode, tải lại trang và kiểm tra lựa chọn vẫn được giữ.
4. Đăng nhập `vanan` và kiểm tra hộ ở căn 207.
5. Tạo dữ liệu qua UI, chạy `docker compose down` rồi `up -d`; dữ liệu vẫn còn.

`.env`, cấu hình local, build output, ảnh kiểm thử và node_modules không được đóng vào image.
Các giá trị trong `.env.example` chỉ dành cho demo local. Trước khi public: tắt demo,
đặt secrets riêng, HTTPS, backup và pin image digest theo quy trình triển khai.

Tham khảo image Java/Maven: https://hub.docker.com/_/maven và https://hub.docker.com/_/eclipse-temurin.
