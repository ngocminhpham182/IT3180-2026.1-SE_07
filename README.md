# BlueMoon – Hệ thống quản lý chung cư

BlueMoon là ứng dụng web giúp Ban quản trị chung cư quản lý căn hộ, hộ gia đình, nhân khẩu và toàn bộ việc thu phí, đồng thời cho cư dân tự tra cứu công nợ, thanh toán và gửi đề nghị trực tuyến.

Đồ án môn IT3180 – Nhập môn Công nghệ phần mềm, kỳ 2026.1, nhóm SE_07.

## Tổng quan

Việc quản lý chung cư bằng sổ sách và bảng tính rời rạc dẫn tới ba vấn đề: dữ liệu hộ khẩu và nhân khẩu khó cập nhật, công nợ từng hộ khó đối soát, và cư dân không có kênh chính thức để xem khoản phải nộp hay gửi yêu cầu.

BlueMoon gom các nghiệp vụ đó vào một hệ thống:

- Một nguồn dữ liệu chung cho căn hộ, hộ gia đình, nhân khẩu và biến động cư trú.
- Khoản thu, kỳ thu, công nợ và phiếu thu được lập và theo dõi theo từng hộ; phí hằng tháng được lập tự động vào đầu tháng.
- Cư dân xem công nợ, lấy mã QR chuyển khoản, nhận thông báo, gửi đề nghị và góp ý.
- Ban quản trị và cơ quan chức năng có báo cáo thu phí, vận động đóng góp và dân cư, xuất được ra Excel, PDF, Word.

## Chức năng chính

| Phân hệ | Chức năng |
|---|---|
| Xác thực và tài khoản | Đăng nhập bằng JWT, phân quyền theo vai trò, đổi mật khẩu, quản lý và khóa tài khoản |
| Căn hộ, hộ gia đình, nhân khẩu | Quản lý căn hộ và hộ gia đình, nhân khẩu, tạm trú – tạm vắng, lịch sử biến động, tra cứu cư trú |
| Khoản thu và công nợ | Danh mục khoản thu, kỳ thu, lập khoản phải thu theo diện tích hoặc mức cố định, thu tiền mặt, phiếu thu, mã QR chuyển khoản, nhắc nợ |
| Thu hộ và gửi xe | Nhập chỉ số và tiền điện, nước, internet (kể cả từ file Excel), đăng ký phương tiện và tính phí gửi xe |
| Vận động đóng góp | Tạo đợt vận động, ghi nhận đóng góp, bàn giao và thống kê |
| Đề nghị của cư dân | Cư dân gửi đề nghị thay đổi nhân khẩu, tạm trú – tạm vắng, sửa chữa; Ban quản trị duyệt và xử lý |
| Thông báo và góp ý | Gửi thông báo theo hộ, tầng hoặc toàn chung cư; cư dân góp ý và đánh giá dịch vụ; Ban quản trị phản hồi |
| Báo cáo | Tổng quan thu phí, báo cáo thu phí, thống kê vận động, báo cáo dân cư; xuất XLSX, PDF, DOCX |

## Vai trò người dùng

| Vai trò | Mã | Phạm vi |
|---|---|---|
| Ban quản trị | `BQT` | Quản lý căn hộ, hộ gia đình, nhân khẩu, tài khoản, khoản thu, vận động, thông báo; duyệt đề nghị; xem báo cáo |
| Kế toán | `ACCOUNTANT` | Lập kỳ thu và khoản phải thu, thu tiền, lập phiếu thu, nhập khoản thu hộ, theo dõi và nhắc nợ |
| Cư dân | `RESIDENT` | Xem thông tin hộ của mình, công nợ, thông báo; thanh toán bằng QR; gửi đề nghị và góp ý |
| Cơ quan chức năng | `AUTHORITY` | Tra cứu cư trú và xem báo cáo dân cư, chỉ đọc |

## Công nghệ

| Tầng | Công nghệ |
|---|---|
| Frontend | React 18, Vite 6, React Router 7 |
| Backend | Java 25, Spring Boot 4.1 (Web MVC, Security, Data JPA, Validation) |
| Cơ sở dữ liệu | PostgreSQL 17 |
| Migration | Flyway |
| Xác thực | JWT (JJWT), mật khẩu băm bằng BCrypt |
| API | REST, JSON |
| Xuất báo cáo | Apache POI (Excel, Word), OpenPDF (PDF) |
| Kiểm thử | JUnit 5, Mockito, MockMvc, Vitest, Testing Library, Playwright |
| Đóng gói | Docker Compose, Nginx |

## Kiến trúc

```text
                Người dùng (trình duyệt)
                          |
                          v
        +-----------------------------------+
        |  Frontend: React + Vite (SPA)     |
        |  Nginx khi triển khai             |
        +-----------------------------------+
                          |
              REST/JSON qua /api/v1
              Authorization: Bearer <JWT>
                          v
        +-----------------------------------+
        |  Backend: Spring Boot             |
        |  Security filter (JWT, vai trò)   |
        |  Controller -> Service -> Repo    |
        |  Tác vụ lập phí tự động đầu tháng |
        +-----------------------------------+
                          |
                   JPA / JDBC
                          v
        +-----------------------------------+
        |  PostgreSQL                       |
        |  Schema và dữ liệu mẫu do Flyway  |
        |  tạo khi backend khởi động        |
        +-----------------------------------+
```

Thiết kế chi tiết nằm trong [Software Design Description](docs/SOFTWARE_DESIGN_DESCRIPTION.md).

## Giao diện

| Tổng quan của Ban quản trị | Tổng quan của Kế toán |
|---|---|
| ![Dashboard Ban quản trị](docs/ux-ui_design/sprint2/screens/bqt__01-dashboard.png) | ![Dashboard Kế toán](docs/ux-ui_design/sprint2/screens/ketoan__01-dashboard.png) |

| Theo dõi công nợ | Thu tiền mặt và lập phiếu thu |
|---|---|
| ![Công nợ](docs/ux-ui_design/sprint2/screens/bqt__US16-cong-no.png) | ![Thu tiền mặt](docs/ux-ui_design/sprint2/screens/ketoan__US15-thu-tien-mat.png) |

| Trang chủ của Cư dân | Công nợ của hộ |
|---|---|
| ![Dashboard Cư dân](docs/ux-ui_design/sprint2/screens/cudan__01-dashboard.png) | ![Công nợ của tôi](docs/ux-ui_design/sprint2/screens/cudan__US17-cong-no-cua-toi.png) |

Toàn bộ ảnh màn hình: [docs/ux-ui_design/sprint2/screens/](docs/ux-ui_design/sprint2/screens/).

## Cấu trúc thư mục

```text
.
├── backend/                  Spring Boot
│   ├── src/main/java/com/example/bluemoon/
│   │   ├── controller/       REST controller
│   │   ├── service/          Nghiệp vụ
│   │   ├── repository/       Truy cập dữ liệu (Spring Data JPA)
│   │   ├── model/            Entity và enum
│   │   ├── dto/              Request và response
│   │   ├── security/         JWT, bộ lọc xác thực
│   │   └── config/           Cấu hình, tác vụ định kỳ
│   └── src/main/resources/
│       ├── application.example.properties
│       └── db/migration/     Script Flyway
├── frontend/                 React + Vite
│   ├── src/                  pages, components, api, auth, utils
│   └── tests/                Vitest, node:test, Playwright
├── docs/                     Tài liệu dự án
├── compose.yaml              Docker Compose
└── DOCKER.md                 Hướng dẫn chạy bằng Docker
```

## Bắt đầu

Phần này là bản tóm tắt. Hướng dẫn đầy đủ, danh sách biến môi trường và cách xử lý lỗi thường gặp nằm trong [docs/DEVELOPMENT_SETUP.md](docs/DEVELOPMENT_SETUP.md).

### 1. Cài đặt trước

- JDK 25
- Node.js 22.12 trở lên
- PostgreSQL 17

### 2. Tải mã nguồn

```bash
git clone https://github.com/ngocminhpham182/IT3180-2026.1-SE_07.git
cd IT3180-2026.1-SE_07
```

### 3. Tạo cơ sở dữ liệu

Tạo một database trống:

```sql
CREATE DATABASE bluemoon;
```

Không cần chạy `Schema.sql` hay `insert_data.sql`. Khi backend khởi động, Flyway tự chạy migration để tạo bảng và nạp dữ liệu mẫu.

### 4. Cấu hình

Tạo tệp cấu hình backend từ tệp mẫu rồi đặt bốn biến môi trường (PowerShell):

```powershell
Copy-Item backend/src/main/resources/application.example.properties backend/src/main/resources/application.properties

$env:DB_URL = "jdbc:postgresql://localhost:5432/bluemoon"
$env:DB_USERNAME = "postgres"
$env:DB_PASSWORD = "<mật khẩu PostgreSQL của bạn>"
$env:JWT_SECRET = "<chuỗi bí mật tự đặt, ít nhất 32 ký tự>"
```

### 5. Chạy backend

```powershell
cd backend
.\mvnw.cmd spring-boot:run
```

Backend chạy tại `http://localhost:8080`. Trên Linux và macOS dùng `./mvnw spring-boot:run`.

### 6. Chạy frontend

Mở một cửa sổ dòng lệnh khác:

```bash
cd frontend
npm install
npm run dev
```

### 7. Mở ứng dụng

Truy cập `http://localhost:5173` và đăng nhập bằng một tài khoản mẫu. Danh sách tài khoản mẫu theo từng vai trò nằm trong [docs/database/account.json](docs/database/account.json); các tài khoản này chỉ dùng cho môi trường phát triển.

## Tài liệu

| Tài liệu | Nội dung |
|---|---|
| [docs/DEVELOPMENT_SETUP.md](docs/DEVELOPMENT_SETUP.md) | Cài đặt môi trường, database, biến môi trường, chạy và kiểm thử |
| [docs/SOFTWARE_REQUIREMENTS_SPEIFICATION.md](docs/SOFTWARE_REQUIREMENTS_SPEIFICATION.md) | Đặc tả yêu cầu phần mềm |
| [docs/SOFTWARE_DESIGN_DESCRIPTION.md](docs/SOFTWARE_DESIGN_DESCRIPTION.md) | Mô tả thiết kế phần mềm |
| [docs/API_CONTRACT.md](docs/API_CONTRACT.md) | Đặc tả API |
| [docs/database/ERD.svg](docs/database/ERD.svg) | Sơ đồ cơ sở dữ liệu |
| [docs/database/Schema.sql](docs/database/Schema.sql) | Cấu trúc database để tham khảo |
| [docs/UML/](docs/UML/) | User story, use case, sơ đồ lớp, hoạt động, tuần tự, triển khai |
| [docs/ux-ui_design/sprint2/README.md](docs/ux-ui_design/sprint2/README.md) | Thiết kế giao diện |
| [docs/testing/](docs/testing/) | Test case, kiểm thử API và báo cáo kiểm thử |
| [DOCKER.md](DOCKER.md) | Chạy bằng Docker Compose |
