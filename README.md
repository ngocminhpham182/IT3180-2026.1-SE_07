# Hướng dẫn xây dựng README cho BlueMoon

## 1. Mục đích

README ở **root repository** đóng vai trò là trang giới thiệu và điểm bắt đầu cho bất kỳ ai truy cập repository BlueMoon.

Người đọc cần nhanh chóng hiểu được:

- Dự án là gì?
- Hệ thống giải quyết vấn đề gì?
- Có những chức năng chính nào?
- Sử dụng công nghệ gì?
- Giao diện hệ thống ra sao?
- Làm thế nào để cài đặt và chạy dự án?

README không nên chứa toàn bộ tài liệu thiết kế, API hay hướng dẫn cài đặt quá chi tiết. Thay vào đó, hãy giới thiệu ngắn gọn và cung cấp liên kết đến các tài liệu chuyên sâu trong thư mục `docs/`.

## 2. Cấu trúc README đề xuất

README nên bao gồm các phần sau:

| # | Section | Nội dung |
|---|---|---|
| 1 | Project Title | Tên BlueMoon và mô tả ngắn gọn |
| 2 | Overview | Giới thiệu bài toán, mục tiêu và đối tượng sử dụng |
| 3 | Key Features | Các chức năng chính của hệ thống |
| 4 | User Roles | Bốn vai trò: BQT, Kế toán, Cư dân, Cơ quan chức năng |
| 5 | Technology Stack | Backend, frontend, database và các công nghệ liên quan |
| 6 | System Architecture | Sơ đồ kiến trúc tổng quan của hệ thống |
| 7 | Screenshots | Một số ảnh giao diện tiêu biểu |
| 8 | Project Structure | Cấu trúc thư mục chính |
| 9 | Getting Started | Điều kiện tiên quyết và hướng dẫn cài đặt, chạy dự án |
| 10 | Documentation | Liên kết đến các tài liệu trong `docs/` |

## 3. Hướng dẫn nội dung từng phần

### 3.1. Project Overview

Giới thiệu ngắn gọn về dự án:

- BlueMoon là hệ thống quản lý chung cư.
- Những vấn đề mà hệ thống giải quyết trong quản lý và vận hành chung cư.
- Các đối tượng sử dụng hệ thống.
- Mục tiêu của dự án.

Không cần viết dài như phần Introduction trong tài liệu Software Requirements Specification.

### 3.2. Key Features

Nên chia chức năng theo các module nghiệp vụ thay vì liệt kê từng API.

Các module có thể được giới thiệu như sau:

- **Authentication & User Management:** Đăng nhập, phân quyền và quản lý tài khoản.
- **Household & Resident Management:** Quản lý căn hộ, hộ gia đình và nhân khẩu.
- **Fee & Billing Management:** Quản lý khoản thu, kỳ thu, công nợ và thanh toán.
- **Resident Requests:** Tiếp nhận và xử lý đề nghị của cư dân.
- **Notifications & Feedback:** Quản lý thông báo, góp ý và đánh giá.

### 3.3. User Roles

Giới thiệu bốn vai trò chính của hệ thống:

**Ban quản trị (BQT)**

Quản lý hoạt động chung cư, cư dân, khoản thu và giám sát vận hành.

**Kế toán (ACCOUNTANT)**

Quản lý thu phí, phiếu thu, thanh toán và theo dõi công nợ.

**Cư dân (RESIDENT)**

Tra cứu thông tin hộ gia đình, theo dõi công nợ, nộp phí và gửi đề nghị.

**Cơ quan chức năng (AUTHORITY)**

Tra cứu và giám sát thông tin theo phạm vi quyền hạn.

### 3.4. Technology Stack

Có thể trình bày công nghệ sử dụng bằng bảng:

| Layer | Technology |
|---|---|
| Frontend | ReactJS, Vite |
| Backend | Java, Spring Boot |
| Database | PostgreSQL |
| Database Migration | Flyway |
| Authentication | JWT |
| API | RESTful API |

**Lưu ý:** Chỉ liệt kê những công nghệ thực sự được sử dụng trong codebase.

### 3.5. System Architecture

Nên có một sơ đồ kiến trúc tổng quan thể hiện cách các thành phần chính giao tiếp với nhau.

Ví dụ:

```text
          Users
            |
            v
     ReactJS Frontend
            |
         REST API
            |
            v
     Spring Boot Backend
            |
            v
       PostgreSQL
```

Có thể bổ sung JWT Authentication và Flyway vào sơ đồ nếu muốn thể hiện rõ hơn cơ chế xác thực và quản lý database migration.

### 3.6. Screenshots

Không cần đưa toàn bộ ảnh trong `docs/design/sprint2/screens/` vào README.

Chỉ nên chọn khoảng 4–6 ảnh giao diện tiêu biểu, chẳng hạn:

- Dashboard BQT.
- Dashboard kế toán.
- Giao diện cư dân.
- Quản lý hộ gia đình.
- Quản lý khoản thu.
- Tra cứu công nợ.

Ảnh cần có chất lượng tốt, kích thước phù hợp và thể hiện rõ chức năng của hệ thống.

### 3.7. Getting Started

Đây là phần quan trọng đối với những người muốn clone repository và chạy dự án trên máy cá nhân.

Nên bao gồm các bước:

1. **Prerequisites:** Giới thiệu các phần mềm cần cài đặt như Java, Node.js và PostgreSQL.
2. **Clone Repository:** Hướng dẫn tải source code.
3. **Database Setup:** Hướng dẫn tạo database PostgreSQL.
4. **Environment Configuration:** Hướng dẫn cấu hình các biến môi trường.
5. **Run Backend:** Hướng dẫn khởi chạy Spring Boot bằng Maven Wrapper.
6. **Run Frontend:** Hướng dẫn cài dependencies và chạy ReactJS.
7. **Access Application:** Hướng dẫn truy cập ứng dụng trên trình duyệt.

Ví dụ lệnh chạy backend:

```powershell
cd backend
.\mvnw.cmd spring-boot:run
```

Lệnh chạy frontend:

```bash
cd frontend
npm install
npm run dev
```

**Lưu ý về database:**

Nếu Flyway đã được cấu hình hoàn chỉnh, README cần mô tả rõ rằng Flyway tự động thực hiện migration khi backend khởi động.

Không yêu cầu người dùng chạy thủ công `Schema.sql` và `insert_data.sql` nếu Flyway đã trở thành nguồn khởi tạo database chính thức của dự án.

### 3.8. Documentation

README nên cung cấp liên kết đến các tài liệu chuyên sâu hiện có trong thư mục `docs/`.

| Document | Description |
|---|---|
| `docs/API_CONTRACT.md` | Đặc tả API |
| `docs/Software_Requirements_Specification.md` | Đặc tả yêu cầu phần mềm |
| `docs/database/ERD.svg` | Sơ đồ cơ sở dữ liệu |
| `docs/database/Schema.sql` | Tham khảo cấu trúc database |
| `docs/UML/` | Các sơ đồ UML |
| `docs/design/sprint2/README.md` | Tài liệu thiết kế giao diện |

## 4. Những nội dung không nên đưa vào README

Tránh biến README thành một tài liệu báo cáo hoặc đặc tả kỹ thuật quá dài.

Không nên đưa vào:

- Chi tiết từng API endpoint.
- Toàn bộ danh sách bảng database.
- Toàn bộ Use Case và Sequence Diagram.
- Hướng dẫn cài đặt quá chi tiết.
- Tài khoản, mật khẩu thật hoặc thông tin kết nối database cá nhân.
- Nhật ký làm việc từng ngày hoặc báo cáo tiến độ môn học.

Những nội dung này nên được đặt trong các tài liệu chuyên biệt thuộc `docs/`.

## 5. Thứ tự ưu tiên khi xây dựng README

Nếu muốn README chuyên nghiệp và hữu ích cho người truy cập GitHub, nên ưu tiên theo thứ tự:

1. **Overview & Features:** Giúp người đọc hiểu dự án và những gì hệ thống cung cấp.
2. **Screenshots:** Giúp người đọc hình dung sản phẩm thực tế.
3. **Technology Stack & Architecture:** Giúp người đọc hiểu cách hệ thống được xây dựng.
4. **Getting Started:** Giúp người khác có thể tự cài đặt và chạy dự án.
5. **Documentation:** Giúp người đọc tìm hiểu sâu hơn về hệ thống.

## 6. Định hướng chung

README nên giống một trang giới thiệu sản phẩm kết hợp với hướng dẫn khởi chạy, không phải một báo cáo đồ án.

Đối với BlueMoon, cần đặc biệt chú trọng hai phần:

- **Screenshots:** Thể hiện sản phẩm có giao diện và chức năng thực tế.
- **Getting Started:** Đảm bảo người khác có thể clone repository, thiết lập môi trường và chạy dự án trên máy cá nhân.

Nên hoàn thiện nội dung README trước, sau đó bổ sung ảnh giao diện và kiểm tra lại các đường dẫn tài liệu khi đã chốt cấu trúc thư mục.