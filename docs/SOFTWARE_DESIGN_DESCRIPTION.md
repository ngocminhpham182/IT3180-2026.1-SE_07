# **TÀI LIỆU MÔ TẢ THIẾT KẾ PHẦN MỀM (SOFTWARE DESIGN DESCRIPTION - SDD)**

## **Dự án:** Hệ thống quản lý hộ gia đình, nhân khẩu và thu phí chung cư **BlueMoon**

> Bản cập nhật ngày 22/12/2026, đối chiếu với mã nguồn nhánh `sprint_2` (sau Sprint 2). Tài liệu mô tả hệ thống ở trạng thái hiện tại, không còn giới hạn trong phạm vi Sprint 1. Khi tài liệu này khác với mã nguồn thì mã nguồn là căn cứ.

## MỤC LỤC

1. [TỔNG QUAN](#1-tổng-quan)
    * [1.1 Phạm vi hệ thống](#11-phạm-vi-hệ-thống)
    * [1.2 Mục đích tài liệu](#12-mục-đích-tài-liệu)
    * [1.3 Đối tượng sử dụng tài liệu](#13-đối-tượng-sử-dụng-tài-liệu)
    * [1.4 Các bên liên quan (Stakeholders)](#14-các-bên-liên-quan-stakeholders)
    * [1.5 Công nghệ sử dụng](#15-công-nghệ-sử-dụng)
2. [ĐỊNH NGHĨA VÀ THUẬT NGỮ](#2-định-nghĩa-và-thuật-ngữ)
    * [2.1 Thuật ngữ nghiệp vụ](#21-thuật-ngữ-nghiệp-vụ)
    * [2.2 Thuật ngữ kỹ thuật](#22-thuật-ngữ-kỹ-thuật)
    * [2.3 Thuật ngữ bảo mật](#23-thuật-ngữ-bảo-mật)
3. [PHÂN TÍCH YÊU CẦU](#3-phân-tích-yêu-cầu)
    * [3.1 Actor của hệ thống](#31-actor-của-hệ-thống)
    * [3.2 Danh sách module chức năng](#32-danh-sách-module-chức-năng)
    * [3.3 Yêu cầu chức năng (Functional Requirements)](#33-yêu-cầu-chức-năng-functional-requirements)
    * [3.4 Yêu cầu phi chức năng (Non-Functional Requirements)](#34-yêu-cầu-phi-chức-năng-non-functional-requirements)
    * [3.5 Bảng phân quyền hệ thống (RBAC Matrix)](#35-bảng-phân-quyền-hệ-thống-rbac-matrix)
4. [USE CASE DIAGRAM](#4-use-case-diagram)
    * [4.1 Use Case diagram tổng quan](#41-use-case-diagram-tổng-quan)
    * [4.2 Use Case diagram theo phân hệ](#42-use-case-diagram-theo-phân-hệ)
    * [4.3 Danh mục use case](#43-danh-mục-use-case)
    * [4.4 Đặc tả chi tiết các use case trọng điểm](#44-đặc-tả-chi-tiết-các-use-case-trọng-điểm)
5. [THIẾT KẾ KIẾN TRÚC](#5-thiết-kế-kiến-trúc)
    * [5.1 Kiến trúc tổng quan](#51-kiến-trúc-tổng-quan)
    * [5.2 Sơ đồ thành phần (Component Diagram)](#52-sơ-đồ-thành-phần-component-diagram)
    * [5.3 Sơ đồ triển khai (Deployment Diagram)](#53-sơ-đồ-triển-khai-deployment-diagram)
    * [5.4 Cấu trúc Backend (Spring Boot)](#54-cấu-trúc-backend-spring-boot)
    * [5.5 Cấu trúc Frontend (React)](#55-cấu-trúc-frontend-react)
    * [5.6 Quy ước REST API & danh mục endpoint](#56-quy-ước-rest-api--danh-mục-endpoint)
6. [THIẾT KẾ LỚP](#6-thiết-kế-lớp)
    * [6.1 Tổng quan các lớp chính](#61-tổng-quan-các-lớp-chính)
    * [6.2 Sơ đồ lớp mô hình miền (Domain Model)](#62-sơ-đồ-lớp-mô-hình-miền-domain-model)
    * [6.3 Sơ đồ lớp Xác thực & Phân quyền](#63-sơ-đồ-lớp-xác-thực--phân-quyền)
    * [6.4 Sơ đồ lớp Quản lý Tài khoản & Hồ sơ cá nhân](#64-sơ-đồ-lớp-quản-lý-tài-khoản--hồ-sơ-cá-nhân)
    * [6.5 Sơ đồ lớp Cư trú](#65-sơ-đồ-lớp-cư-trú)
    * [6.6 Sơ đồ lớp Đề nghị của cư dân và tra cứu của cơ quan chức năng](#66-sơ-đồ-lớp-đề-nghị-của-cư-dân-và-tra-cứu-của-cơ-quan-chức-năng)
    * [6.7 Sơ đồ lớp Khoản thu & Kỳ thu](#67-sơ-đồ-lớp-khoản-thu--kỳ-thu)
    * [6.8 Sơ đồ lớp Thu tiền, Công nợ, Chuyển khoản QR](#68-sơ-đồ-lớp-thu-tiền-công-nợ-chuyển-khoản-qr)
    * [6.9 Sơ đồ lớp Đợt vận động và biên bản giao nhận](#69-sơ-đồ-lớp-đợt-vận-động-và-biên-bản-giao-nhận)
    * [6.10 Sơ đồ lớp Thông báo](#610-sơ-đồ-lớp-thông-báo)
    * [6.11 Sơ đồ lớp Thu hộ, Góp ý, Thống kê và Báo cáo](#611-sơ-đồ-lớp-thu-hộ-góp-ý-thống-kê-và-báo-cáo)
    * [6.12 Sơ đồ lớp Yêu cầu sửa chữa và Đăng ký gửi xe](#612-sơ-đồ-lớp-yêu-cầu-sửa-chữa-và-đăng-ký-gửi-xe)
7. [THIẾT KẾ CƠ SỞ DỮ LIỆU](#7-thiết-kế-cơ-sở-dữ-liệu)
    * [7.1 Sơ đồ thực thể quan hệ (ERD)](#71-sơ-đồ-thực-thể-quan-hệ-erd)
    * [7.2 Hệ quản trị cơ sở dữ liệu và cách khởi tạo lược đồ](#72-hệ-quản-trị-cơ-sở-dữ-liệu-và-cách-khởi-tạo-lược-đồ)
    * [7.3 Cấu trúc chi tiết 29 bảng dữ liệu](#73-cấu-trúc-chi-tiết-29-bảng-dữ-liệu)
    * [7.4 Ràng buộc toàn vẹn & quy tắc dữ liệu quan trọng](#74-ràng-buộc-toàn-vẹn--quy-tắc-dữ-liệu-quan-trọng)
8. [THIẾT KẾ GIAO DIỆN](#8-thiết-kế-giao-diện)
    * [8.1 Danh sách màn hình](#81-danh-sách-màn-hình)
    * [8.2 Quy ước giao diện chung](#82-quy-ước-giao-diện-chung)
    * [8.3 Đặc tả các màn hình chức năng chính](#83-đặc-tả-các-màn-hình-chức-năng-chính)
9. [ACTIVITY DIAGRAM](#9-activity-diagram)
    * [Danh mục sơ đồ hoạt động](#danh-mục-sơ-đồ-hoạt-động)
10. [SEQUENCE DIAGRAM](#10-sequence-diagram)
    * [Danh mục sơ đồ tuần tự](#danh-mục-sơ-đồ-tuần-tự)
11. [THIẾT KẾ BẢO MẬT](#11-thiết-kế-bảo-mật)
    * [11.1 Tổng quan kiến trúc bảo mật](#111-tổng-quan-kiến-trúc-bảo-mật)
    * [11.2 Sơ đồ luồng xác thực và phân quyền JWT](#112-sơ-đồ-luồng-xác-thực-và-phân-quyền-jwt)
    * [11.3 Chính sách mật khẩu](#113-chính-sách-mật-khẩu)
    * [11.4 Ma trận bảo vệ endpoint](#114-ma-trận-bảo-vệ-endpoint)
    * [11.5 Các cơ chế bảo vệ khác](#115-các-cơ-chế-bảo-vệ-khác)
    * [11.6 Hạn chế bảo mật đã biết](#116-hạn-chế-bảo-mật-đã-biết)
12. [KẾT LUẬN](#12-kết-luận)
    * [12.1 Tóm tắt thiết kế hệ thống](#121-tóm-tắt-thiết-kế-hệ-thống)
    * [12.2 Mức độ đáp ứng yêu cầu](#122-mức-độ-đáp-ứng-yêu-cầu)
    * [12.3 Hạn chế đã biết và hướng phát triển](#123-hạn-chế-đã-biết-và-hướng-phát-triển)

## 1. TỔNG QUAN

### 1.1 Phạm vi hệ thống

**BlueMoon** là ứng dụng web giúp Ban quản trị và kế toán chung cư BlueMoon thay sổ giấy và các tệp Excel rời rạc trong việc quản lý cư trú, thu phí và tương tác với cư dân. Hệ thống gồm một ứng dụng một trang (SPA) viết bằng React, một máy chủ REST API viết bằng Spring Boot và cơ sở dữ liệu PostgreSQL.

Các nhóm chức năng hiện có trong mã nguồn:

* **Tài khoản và phân quyền:** đăng nhập bằng JWT, đăng xuất, xem và sửa hồ sơ cá nhân, đổi mật khẩu; Ban quản trị tạo tài khoản, gán vai trò, khóa / mở khóa, đặt lại mật khẩu.
* **Quản lý cư trú:** danh mục căn hộ; hộ gia đình gắn với căn hộ; nhân khẩu; đổi chủ hộ; ghi nhận biến động cư trú (chuyển đến, chuyển đi, chuyển hộ, sinh, mất, tạm vắng, tạm trú, trở về); xóa mềm nhân khẩu; tìm kiếm nhanh có hỗ trợ gõ không dấu.
* **Cổng cư dân:** cư dân xem hộ của mình, gửi đề nghị cập nhật hồ sơ, khai báo tạm vắng, tạm trú; Ban quản trị duyệt hoặc từ chối.
* **Thu phí và công nợ:** danh mục khoản thu, tính thử phí, kỳ thu, lập danh sách khoản phải thu (thủ công và tự động đầu tháng), thu tiền mặt và lập phiếu thu, theo dõi công nợ theo kỳ, cư dân xem công nợ và lịch sử nộp, cấu hình tài khoản ngân hàng và mã QR tĩnh.
* **Đóng góp tự nguyện và thu hộ:** đợt vận động, ghi nhận đóng góp, thống kê và biên bản giao nhận; cấu hình đơn giá và nhập khoản thu hộ điện, nước, internet (nhập tay hoặc tệp Excel); đăng ký gửi xe và lập phí gửi xe.
* **Thông báo và góp ý:** thông báo thu phí, nhắc nợ, thông báo chung, hộp thư của cư dân; góp ý và đánh giá dịch vụ; yêu cầu sửa chữa kèm ảnh.
* **Báo cáo, thống kê:** tổng quan thu phí, báo cáo thu phí (xuất Excel / PDF), thống kê đợt vận động, báo cáo cư trú, biến động và phòng cháy chữa cháy cho cơ quan chức năng; tra cứu xác thực cư trú có ghi nhật ký truy cập.

Những nội dung **nằm ngoài phạm vi** của phiên bản hiện tại (theo SRS mục 1.2 và đúng với mã nguồn): quản lý khoản chi và công khai thu chi quỹ; cổng thanh toán tự động, ví điện tử, hóa đơn điện tử; gửi thông báo qua SMS / email / Zalo; ứng dụng di động gốc; tích hợp thiết bị IoT. Mục 12.3 liệt kê thêm các hạn chế đã biết.

### 1.2 Mục đích tài liệu

Tài liệu Mô tả Thiết kế Phần mềm (SDD) này đặc tả kiến trúc và thiết kế chi tiết của hệ thống, đóng vai trò:

* Là cầu nối giữa tài liệu Yêu cầu phần mềm ([SRS](SOFTWARE_REQUIREMENTS_SPEIFICATION.md)) và mã nguồn thực tế của dự án.
* Là tài liệu tham chiếu cho lập trình viên Backend, Frontend và người quản trị cơ sở dữ liệu khi bảo trì, mở rộng hệ thống.
* Là căn cứ cho người kiểm thử xây dựng kịch bản kiểm thử theo đúng luồng dữ liệu và nghiệp vụ.

Tài liệu không lặp lại toàn bộ nội dung của các tài liệu khác mà tóm tắt và dẫn liên kết:

| Nội dung | Tài liệu gốc |
| --- | --- |
| Yêu cầu, user story, tiêu chí chấp nhận, NFR | [SOFTWARE_REQUIREMENTS_SPEIFICATION.md](SOFTWARE_REQUIREMENTS_SPEIFICATION.md) |
| Đặc tả từng endpoint, mã lỗi, DTO | [API_CONTRACT.md](API_CONTRACT.md) |
| Đặc tả 45 use case | [UML/07_UseCase_Specification/DacTa_UseCase.md](UML/07_UseCase_Specification/DacTa_UseCase.md) |
| Toàn bộ sơ đồ hoạt động và sơ đồ tuần tự | [UML/05_Activity/ActivityDiagram_DayDu.md](UML/05_Activity/ActivityDiagram_DayDu.md), [UML/06_Sequence/SequenceDiagram_DayDu.md](UML/06_Sequence/SequenceDiagram_DayDu.md) |
| Lược đồ cơ sở dữ liệu | [database/Schema.sql](database/Schema.sql), [database/ERD.svg](database/ERD.svg) |
| Hướng dẫn cài đặt, chạy | [DEVELOPMENT_SETUP.md](DEVELOPMENT_SETUP.md), [../DOCKER.md](../DOCKER.md) |

### 1.3 Đối tượng sử dụng tài liệu

| Đối tượng | Cách thức sử dụng tài liệu |
| --- | --- |
| **Quản lý dự án / Product Owner** | Theo dõi phạm vi đã thực hiện, đối chiếu thiết kế với yêu cầu |
| **Lập trình viên Backend** | Tra cứu cấu trúc Controller - Service - Repository, quy tắc nghiệp vụ, cấu hình bảo mật và danh mục REST API |
| **Lập trình viên Frontend** | Tra cứu cấu trúc trang, định tuyến, phân quyền phía giao diện và cách gọi API |
| **Người thiết kế & quản trị CSDL** | Tra cứu cấu trúc 29 bảng, ràng buộc, chỉ mục và cách lược đồ được khởi tạo |
| **Kiểm thử viên (QA/QC)** | Xây dựng ca kiểm thử theo sơ đồ hoạt động, sơ đồ tuần tự và ma trận phân quyền |

### 1.4 Các bên liên quan (Stakeholders)

* **Ban quản trị tòa nhà (BQT):** vận hành hệ thống, quản lý dữ liệu cư trú, tài khoản, đóng sổ kỳ thu, gửi thông báo chung, xử lý góp ý.
* **Bộ phận Kế toán (ACCOUNTANT):** quản lý khoản thu, kỳ thu, thu tiền, công nợ, thu hộ, báo cáo thu phí.
* **Cư dân tòa nhà (RESIDENT):** xem thông tin hộ, công nợ, thông báo; gửi đề nghị, góp ý, yêu cầu sửa chữa, đăng ký gửi xe.
* **Cơ quan chức năng (AUTHORITY):** cán bộ được BQT cấp tài khoản để tra cứu xác thực cư trú và xem báo cáo dân cư ở chế độ chỉ đọc.
* **Đội ngũ phát triển phần mềm:** nhóm phân tích, thiết kế, lập trình, kiểm thử.

### 1.5 Công nghệ sử dụng

Hệ thống theo mô hình **Web Client - Server (SPA kết hợp RESTful API)**. Phiên bản dưới đây lấy từ `backend/pom.xml`, `frontend/package.json`, `compose.yaml` và hai `Dockerfile`:

| Tầng / Thành phần | Công nghệ | Ghi chú |
| --- | --- | --- |
| **Frontend** | **React ^18.3.1, React Router DOM ^7.18.5, Vite ^6.0.5** | Ứng dụng một trang; yêu cầu Node.js ≥ 22.12 (`engines`); plugin `@vitejs/plugin-react` ^4.3.4 |
| **Giao diện & biểu tượng** | **CSS thuần (`styles.css`, `theme.css`, `Workspace.css`…) + `lucide-react` ^0.468.0** | Không dùng thư viện UI; có giao diện sáng / tối (`ThemeToggle`, `public/theme-init.js`) |
| **Tầng gọi API phía FE** | **Fetch API bọc trong `src/api/http.js`, hàm gọi theo nghiệp vụ trong `src/api/services.js`** | Tự gắn Bearer token, chuẩn hóa lỗi, phát sự kiện khi phiên hết hạn; tiền tố mặc định `/api/v1` (`VITE_API_BASE_URL`) |
| **Backend** | **Java 25, Spring Boot 4.1.2** | `spring-boot-starter-webmvc`, `-data-jpa`, `-security`, `-validation`, `-flyway`; Lombok; DevTools |
| **Xác thực & bảo mật** | **JJWT 0.12.6 + BCrypt** | JWT ký HMAC, hạn mặc định 28.800 giây (8 giờ, `jwt.expiration-seconds`); phân quyền theo vai trò trong `SecurityConfig` |
| **Cơ sở dữ liệu** | **PostgreSQL 17** (image `postgres:17-alpine`) | Extension `pg_trgm`, `unaccent`, `pgcrypto`; driver `org.postgresql:postgresql` |
| **Quản lý lược đồ** | **Flyway** (`flyway-core`, `flyway-database-postgresql`, phiên bản do Spring Boot quản lý) | Migration `db/migration/V1__initial_database_setup.sql`; xem mục 7.2 |
| **Xuất báo cáo** | **Apache POI `poi-ooxml` 5.5.1, OpenPDF 3.0.7, `jasperreports-fonts` 7.1.1** | Xuất XLSX / DOCX bằng POI, PDF bằng OpenPDF với phông DejaVu (có dấu tiếng Việt) |
| **Giao thức** | **REST, JSON qua HTTP** | Khuôn phản hồi `ApiResponse<T>`, `PageResponse<T>`, `ApiErrorResponse` |
| **Kiểm thử Backend** | **Các starter `*-test` của Spring Boot (JUnit, Mockito, MockMvc), H2** | Kiểm thử tích hợp chạy trên H2 chế độ PostgreSQL |
| **Kiểm thử Frontend** | **Vitest ^4.1.12, Testing Library (`@testing-library/react` ^16.3.0), jsdom ^26.1.0, Playwright ^1.64.1, `node --test`** | `npm run check` chạy kiểm thử đơn vị; `npm run test:browser` chạy Playwright |
| **Đóng gói & triển khai** | **Docker Compose** (`compose.yaml`, `compose.dev.yaml`) | Backend build bằng `maven:3.10.2-eclipse-temurin-25-noble`, chạy trên `eclipse-temurin:25-jre-jammy`; frontend build bằng `node:22-alpine`, phục vụ bằng `nginx:stable-alpine` |
| **Mã nguồn & build** | **Git, Maven Wrapper (`mvnw`), npm** | Backend cổng **8080**; Vite dev server cổng **5173** (proxy `/api/v1` và `/api` về 8080); bản Docker mở web ở `127.0.0.1:3000` |

---

## 2. ĐỊNH NGHĨA VÀ THUẬT NGỮ

### 2.1 Thuật ngữ nghiệp vụ

| Thuật ngữ | Định nghĩa nghiệp vụ |
| --- | --- |
| **Ban quản trị (BQT)** | Đại diện cư dân quản lý chung cư; trong hệ thống có toàn quyền về cư trú, tài khoản, đóng sổ kỳ thu, thông báo chung, góp ý, đợt vận động. |
| **Kế toán (ACCOUNTANT)** | Bộ phận phụ trách thu phí: khoản thu, kỳ thu, thu tiền, công nợ, thu hộ, báo cáo; được xem dữ liệu cư trú. |
| **Cư dân (RESIDENT)** | Người sống tại chung cư, có tài khoản gắn 1–1 với một hồ sơ nhân khẩu; chỉ thao tác trên dữ liệu của hộ mình. |
| **Cơ quan chức năng (AUTHORITY)** | Cán bộ công an, chính quyền được cấp tài khoản để tra cứu và xem báo cáo cư trú ở chế độ chỉ đọc. |
| **Căn hộ (Apartment)** | Đơn vị nhà ở, có số căn hộ, tầng và diện tích (m²). Là danh mục độc lập; diện tích là căn cứ tính phí theo m². |
| **Hộ gia đình (Household)** | Nhóm nhân khẩu ở một căn hộ, có mã hộ và trạng thái `ACTIVE` / `INACTIVE`. Mỗi căn hộ gắn tối đa một hộ. |
| **Chủ hộ (Household Head)** | Nhân khẩu đại diện cho hộ; mỗi hộ có tối đa một chủ hộ (ràng buộc chỉ mục duy nhất `uq_resident_household_head`). |
| **Nhân khẩu (Resident)** | Cá nhân thuộc một hộ, có họ tên, ngày sinh, giới tính, CCCD/CMND, số điện thoại, quan hệ với chủ hộ. |
| **Tình trạng cư trú (ResidencyStatus)** | `RESIDING` (thường trú), `TEMPORARILY_ABSENT` (tạm vắng), `TEMPORARY_RESIDENCE` (tạm trú), `MOVED_OUT` (đã chuyển đi), `DECEASED` (đã mất). |
| **Biến động cư trú (Resident Movement)** | Sự kiện thay đổi cư trú: `MOVE_IN`, `MOVE_OUT`, `TRANSFER`, `BIRTH`, `DEATH`, `TEMPORARY_ABSENCE`, `TEMPORARY_RESIDENCE`, `RETURN`. Ứng dụng chỉ thêm, không cung cấp chức năng sửa / xóa. |
| **Đề nghị của cư dân (Resident Request)** | Yêu cầu cư dân gửi BQT: `PROFILE_UPDATE`, `TEMPORARY_ABSENCE`, `TEMPORARY_RESIDENCE`; trạng thái `PENDING`, `APPROVED`, `REJECTED`, `CANCELLED`. |
| **Khoản thu (Fee Category)** | Loại phí: bắt buộc (`MANDATORY`) hoặc tự nguyện (`VOLUNTARY`); cách tính `PER_AREA`, `FIXED`, `MANUAL`; chu kỳ `MONTHLY`, `ONE_TIME`. |
| **Kỳ thu (Billing Period)** | Đợt thu theo khoảng ngày, trạng thái `OPEN` / `CLOSED`. Kỳ tự động có mã `PERIOD-yyyyMM`. |
| **Khoản phải thu (Receivable)** | Số tiền một hộ phải nộp cho một khoản thu trong một kỳ; có số đã nộp và trạng thái `UNPAID`, `PARTIALLY_PAID`, `PAID`. |
| **Phiếu thu (Payment Receipt)** | Chứng từ ghi nhận một lần nộp tiền của hộ cho một hoặc nhiều khoản phải thu; mã dạng `PT-yyyyMM-NNNN`. |
| **Tính thử phí (Fee Calculation Preview)** | Tính trước số tiền của một hộ theo các khoản thu, không ghi dữ liệu. |
| **Đợt vận động (Donation Campaign)** | Đợt quyên góp tự nguyện, có mục tiêu, thời gian, trạng thái `OPEN` / `CLOSED`; kèm các khoản đóng góp và biên bản giao nhận. |
| **Khoản thu hộ (Utility Charge)** | Tiền điện, nước, internet, gửi xe mà BQT thu hộ nhà cung cấp theo kỳ; mỗi khoản thu hộ sinh một khoản phải thu tương ứng. |
| **Đợt gửi thông báo (Notification Batch)** | Một lần gửi thông báo tới nhiều hộ; loại `FEE_NOTICE`, `DEBT_REMINDER`, `MAINTENANCE`, `UTILITY`, `SECURITY`, `GENERAL`. |
| **Góp ý (Feedback)** | Góp ý, khiếu nại hoặc đánh giá dịch vụ của cư dân; trạng thái `NEW`, `IN_PROGRESS`, `RESOLVED`, `REJECTED`. |
| **Yêu cầu sửa chữa (Repair Request)** | Phản ánh sự cố kỹ thuật kèm ảnh; trạng thái `NEW`, `IN_PROGRESS`, `DONE`, `REJECTED`. |
| **Nhật ký truy cập (Report Access Log)** | Bản ghi ai đã tra cứu, xem hay xuất dữ liệu cư trú, lúc nào, với tham số gì. |

### 2.2 Thuật ngữ kỹ thuật

| Thuật ngữ | Định nghĩa kỹ thuật |
| --- | --- |
| **SPA** | Single Page Application – ứng dụng web một trang viết bằng React, chuyển trang không tải lại toàn bộ. |
| **RESTful API** | Giao diện lập trình dùng các phương thức HTTP (GET, POST, PUT, PATCH, DELETE) và dữ liệu JSON. |
| **API Envelope** | Khuôn phản hồi chung: `success`, `message`, `data`; khi lỗi có `code`, `message`, `errors`, `details`. |
| **DTO** | Data Transfer Object – đối tượng truyền dữ liệu giữa client, Controller và Service (gói `dto/`). |
| **ORM / Spring Data JPA** | Tầng ánh xạ entity Java xuống bảng PostgreSQL; dùng cho 17 entity nghiệp vụ. |
| **`Db` (JDBC mỏng)** | Lớp `support/Db.java` bọc `NamedParameterJdbcTemplate`, dùng cho các bảng không có entity và các truy vấn báo cáo. |
| **Flyway** | Công cụ quản lý phiên bản lược đồ CSDL; chạy các tệp `V<n>__*.sql` khi ứng dụng khởi động. |
| **Trigram & Unaccent** | Extension `pg_trgm`, `unaccent` và chỉ mục GIN phục vụ tìm kiếm tiếng Việt gần đúng, không phân biệt dấu. |
| **Khóa bi quan / lạc quan** | `SELECT … FOR UPDATE` (`@Lock(PESSIMISTIC_WRITE)`) và cột `version` (`@Version`) để tránh xung đột khi nhiều người cùng thao tác. |

### 2.3 Thuật ngữ bảo mật

| Thuật ngữ | Định nghĩa bảo mật |
| --- | --- |
| **JWT** | JSON Web Token – chuỗi ký số chứa tên đăng nhập, `userId`, danh sách vai trò; gửi trong header `Authorization: Bearer <token>`. |
| **BCrypt** | Thuật toán băm mật khẩu một chiều có salt ngẫu nhiên. |
| **RBAC** | Role-Based Access Control – kiểm soát truy cập theo vai trò `BQT`, `ACCOUNTANT`, `RESIDENT`, `AUTHORITY`. |
| **Stateless Session** | Máy chủ không lưu phiên (`SessionCreationPolicy.STATELESS`); mỗi request tự mang token. |
| **Soft Delete** | Xóa mềm – đánh dấu `deleted_at` thay vì xóa vật lý; áp dụng cho nhân khẩu. |

---

## 3. PHÂN TÍCH YÊU CẦU

Chương này tóm tắt yêu cầu ở mức đủ để đọc phần thiết kế. Nội dung đầy đủ (user story, tiêu chí chấp nhận, NFR) nằm trong [SRS](SOFTWARE_REQUIREMENTS_SPEIFICATION.md).

### 3.1 Actor của hệ thống

Hệ thống có **4 vai trò người dùng** và **1 tác nhân thời gian**:

| Actor | Mã Role (`RoleCode`) | Mô tả & thẩm quyền chính |
| --- | --- | --- |
| **Ban quản trị** | `BQT` | Quản lý tài khoản và vai trò; căn hộ, hộ gia đình, nhân khẩu, biến động; duyệt đề nghị của cư dân; khoản thu, kỳ thu, đóng / mở lại kỳ; thu tiền, công nợ, thu hộ, cấu hình đơn giá thu hộ và tài khoản ngân hàng; đợt vận động và biên bản giao nhận; mọi loại thông báo; xử lý góp ý, yêu cầu sửa chữa, đăng ký gửi xe; tổng quan, báo cáo thu phí và báo cáo dân cư. |
| **Kế toán** | `ACCOUNTANT` | Khoản thu, kỳ thu (không được đóng / mở lại kỳ), lập danh sách phải thu, thu tiền, công nợ, nhập khoản thu hộ, ghi nhận đóng góp, thông báo thu phí và nhắc nợ, tổng quan và báo cáo thu phí; xử lý yêu cầu sửa chữa, duyệt đăng ký gửi xe; chỉ xem dữ liệu căn hộ, hộ, nhân khẩu. |
| **Cư dân** | `RESIDENT` | Xem hộ của mình, công nợ, lịch sử nộp, thông tin chuyển khoản / QR, thông báo, đợt vận động và đóng góp của hộ; gửi đề nghị cư trú, góp ý, yêu cầu sửa chữa; đăng ký gửi xe. |
| **Cơ quan chức năng** | `AUTHORITY` | Tra cứu xác thực cư trú, xem hồ sơ hộ / nhân khẩu ở chế độ chỉ đọc; xem và xuất báo cáo cư trú, biến động, PCCC. Mọi lượt tra cứu đều được ghi nhật ký. |
| **Bộ lập lịch** | — | `MonthlyAutoBillingScheduler` chạy lúc 00:00 ngày 1 hằng tháng (giờ Việt Nam): tạo kỳ thu, lập khoản phải thu, lập phí gửi xe và gửi thông báo thu phí. |

Một tài khoản có thể mang nhiều vai trò (bảng `user_role`); menu phía frontend gộp các nhóm chức năng của từng vai trò (`components/navigation.js`).

*Về truy cập công khai:* hệ thống không có chức năng tự đăng ký; mọi tài khoản do BQT tạo. Các endpoint không cần đăng nhập chỉ gồm `POST /auth/login`, `GET /health` (chỉ tồn tại ở profile `docker`) và các request `OPTIONS`.

### 3.2 Danh sách module chức năng

Hệ thống được chia thành **6 phân hệ nghiệp vụ** và **1 nhóm tác vụ tự động**, trùng với cách chia của SRS (mục 3.1 – 3.7):

```
BlueMoon
│
├── M1. Tài khoản và phân quyền                       (US-08, US-09, US-10)
│   ├── Đăng nhập, đăng xuất
│   ├── Hồ sơ cá nhân, đổi mật khẩu
│   └── Quản lý tài khoản: tạo, gán vai trò, khóa / mở khóa, đặt lại mật khẩu
│
├── M2. Quản lý cư trú                                 (US-38, US-01 … US-07)
│   ├── Danh mục căn hộ
│   ├── Hộ gia đình: tạo kèm chủ hộ, sửa, đổi chủ hộ, ngừng / kích hoạt lại
│   ├── Nhân khẩu: thêm, sửa, xóa mềm
│   ├── Biến động cư trú và lịch sử biến động
│   ├── Tìm kiếm nhanh hộ, nhân khẩu
│   ├── Cổng cư dân: xem hộ của tôi, gửi / theo dõi / hủy đề nghị
│   ├── Duyệt, từ chối đề nghị
│   └── Tra cứu xác thực cư trú cho cơ quan chức năng (có nhật ký truy cập)
│
├── M3. Thu phí và công nợ                             (US-12 … US-17, US-21)
│   ├── Danh mục khoản thu, tính thử phí
│   ├── Kỳ thu: tạo, sửa, xóa, đóng / mở lại
│   ├── Lập danh sách khoản phải thu (có chạy thử)
│   ├── Thu tiền mặt, phiếu thu
│   ├── Theo dõi công nợ theo kỳ, chi tiết công nợ của hộ
│   ├── Cư dân xem công nợ, lịch sử nộp
│   └── Tài khoản ngân hàng, mã QR tĩnh, cú pháp chuyển khoản
│
├── M4. Đóng góp tự nguyện và thu hộ                   (US-18, US-28, US-29, US-30)
│   ├── Đợt vận động, ghi nhận đóng góp, đóng góp của hộ
│   ├── Cấu hình đơn giá thu hộ (phẳng / bậc thang, VAT)
│   ├── Nhập khoản thu hộ điện, nước, internet: nhập tay, tệp Excel
│   └── Đăng ký gửi xe, duyệt, xếp chỗ; lập phí gửi xe từ xe đang gửi
│
├── M5. Thông báo và góp ý                             (US-24 … US-27, US-31, US-32, US-33)
│   ├── Thông báo thu phí, nhắc nợ, thông báo chung; theo dõi đợt gửi, gửi lại
│   ├── Hộp thư thông báo của cư dân
│   ├── Góp ý, khiếu nại, đánh giá dịch vụ và phản hồi
│   └── Yêu cầu sửa chữa kèm ảnh, cập nhật tiến độ
│
├── M6. Báo cáo, thống kê                              (US-34 … US-37)
│   ├── Trang chủ (dashboard) theo vai trò
│   ├── Tổng quan thu phí, thống kê theo tháng / năm, hộ nợ nhiều nhất
│   ├── Báo cáo thu phí, xuất XLSX / PDF
│   ├── Thống kê đợt vận động, biên bản giao nhận (PDF / DOCX)
│   └── Báo cáo cư trú, biến động, PCCC (XLSX / PDF)
│
└── M7. Tác vụ tự động
    └── Lập kỳ thu, khoản phải thu, phí gửi xe và thông báo thu phí đầu tháng
```

### 3.3 Yêu cầu chức năng (Functional Requirements)

Yêu cầu chức năng được quản lý theo user story (US) trong SRS. Bảng dưới đây ánh xạ từng US sang thành phần thiết kế chính; tiêu chí chấp nhận xem SRS mục 3, đặc tả API xem [API_CONTRACT.md](API_CONTRACT.md).

| US | Yêu cầu (tóm tắt) | Module | Vai trò | Thành phần backend chính |
| --- | --- | :---: | --- | --- |
| **US-08** | Đăng nhập bằng tài khoản được cấp, nhận JWT; đăng xuất | M1 | Tất cả | `AuthController`, `AuthService`, `JwtService` |
| **US-09** | Tạo tài khoản, gán vai trò, khóa / mở khóa, đặt lại mật khẩu | M1 | BQT | `UserController`, `RoleController`, `UserService` |
| **US-10** | Xem, sửa hồ sơ cá nhân; đổi mật khẩu | M1 | Tất cả | `MeController`, `MeService` |
| **US-38** | Quản lý danh mục căn hộ (số căn hộ, tầng, diện tích) | M2 | BQT (ghi), Kế toán (xem) | `ApartmentController`, `ApartmentService` |
| **US-01** | Thêm, sửa, ngừng / kích hoạt lại hộ gia đình | M2 | BQT (ghi), Kế toán (xem) | `HouseholdController`, `HouseholdService` |
| **US-02** | Quản lý nhân khẩu trong hộ, xóa mềm, đổi chủ hộ | M2 | BQT (ghi), Kế toán (xem) | `ResidentController`, `ResidentService`, `HouseholdService.changeHouseholdHead` |
| **US-03** | Ghi nhận biến động cư trú và lưu lịch sử | M2 | BQT (ghi), Kế toán (xem) | `ResidentService.recordMovement` |
| **US-04** | Tìm kiếm nhanh hộ, nhân khẩu (gõ không dấu) | M2 | BQT, Kế toán | `SearchController`, `SearchService` |
| **US-05** | Cư dân xem hộ, gửi đề nghị cập nhật hồ sơ | M2 | Cư dân; BQT duyệt | `MeController`, `ResidentRequestController`, `ResidentRequestService` |
| **US-06** | Cư dân khai báo tạm vắng, tạm trú | M2 | Cư dân; BQT duyệt | `ResidentRequestService` |
| **US-07** | Tra cứu xác thực cư trú, chỉ xem | M2 | Cơ quan chức năng | `AuthorityController`, `AuthorityService`, `ReportAccessLogService` |
| **US-12** | Tạo, sửa, bật / tắt khoản thu | M3 | BQT, Kế toán | `FeeCategoryController`, `FeeCategoryService` |
| **US-13** | Tính phí theo diện tích / cố định, tính thử cho một hộ | M3 | BQT, Kế toán | `FeeCalculationController`, `FeeCalculationService` |
| **US-14** | Quản lý kỳ thu, lập danh sách khoản phải thu, đóng / mở lại kỳ | M3 | BQT, Kế toán (đóng / mở: chỉ BQT) | `BillingPeriodController`, `BillingGenerationController`, `BillingPeriodService`, `BillingGenerationService`, `MonthlyAutoBillingService` |
| **US-15** | Thu tiền mặt, lập phiếu thu, cập nhật công nợ | M3 | BQT, Kế toán | `PaymentController`, `PaymentService` |
| **US-16** | Theo dõi hộ đã nộp, nộp một phần, chưa nộp, quá hạn | M3 | BQT, Kế toán | `DebtTrackingController`, `DebtTrackingService` |
| **US-17** | Cư dân xem công nợ và lịch sử nộp | M3 | Cư dân | `MeController`, `MeFinanceService` |
| **US-21** | Tài khoản ngân hàng, QR tĩnh, cú pháp chuyển khoản | M3 | BQT (sửa), Kế toán (xem), Cư dân (xem) | `PaymentConfigController`, `MePaymentController`, `PaymentInfoService` |
| **US-18** | Đợt vận động và ghi nhận đóng góp | M4 | BQT (quản lý), Kế toán (ghi nhận), Cư dân (xem) | `DonationCampaignController`, `DonationCampaignService` |
| **US-29** | Cấu hình đơn giá, nhập khoản thu hộ theo kỳ (tay / Excel) | M4 | BQT, Kế toán (đơn giá: chỉ BQT sửa) | `UtilityRateController`, `UtilityChargeController`, `UtilityRateService`, `UtilityChargeService`, `UtilityImportService` |
| **US-28** | Quản lý phương tiện, lập phí gửi xe theo kỳ | M4 | BQT, Kế toán | `VehicleController`, `VehicleService`, `ParkingBillingService` |
| **US-30** | Cư dân đăng ký gửi xe, xem phương tiện của hộ | M4 | Cư dân | `MeVehicleController`, `VehicleService` |
| **US-24** | Gửi thông báo thu phí của kỳ | M5 | BQT, Kế toán | `BillingNotificationController`, `NotificationService` |
| **US-25** | Nhắc nợ; gửi lại phần lỗi | M5 | BQT, Kế toán | `BillingNotificationController`, `NotificationController`, `NotificationService` |
| **US-26** | Thông báo chung tới một hộ, nhóm hộ, theo tầng, toàn bộ | M5 | BQT | `NotificationController`, `NotificationService` |
| **US-27** | Cư dân xem, lọc, đánh dấu đã đọc thông báo | M5 | Cư dân | `MeNotificationController`, `ResidentNotificationService` |
| **US-31** | Cư dân gửi yêu cầu sửa chữa kèm ảnh, theo dõi | M5 | Cư dân | `MeRepairRequestController`, `RepairRequestService` |
| **US-32** | Tiếp nhận, cập nhật tiến độ sửa chữa | M5 | BQT, Kế toán | `RepairRequestController`, `RepairRequestService` |
| **US-33** | Góp ý, khiếu nại, đánh giá dịch vụ; phản hồi, đổi trạng thái | M5 | Cư dân gửi; BQT xử lý | `MeFeedbackController`, `FeedbackController`, `FeedbackService` |
| **US-34** | Tổng quan thu phí, thống kê, hộ nợ nhiều | M6 | BQT, Kế toán | `DashboardController`, `FeeStatisticsService` |
| **US-35** | Báo cáo thu phí, xuất Excel / PDF | M6 | BQT, Kế toán | `FeeReportController`, `FeeReportService`, `ExportService` |
| **US-36** | Thống kê đợt vận động, biên bản giao nhận | M6 | BQT (lập / hủy), Kế toán (xem, xuất) | `DonationStatisticsController`, `DonationHandoverController`, `DonationHandoverService` |
| **US-37** | Báo cáo cư trú, biến động, PCCC | M6 | Cơ quan chức năng, BQT | `AuthorityReportController`, `AuthorityReportService`, `ResidencyDashboardService` |

### 3.4 Yêu cầu phi chức năng (Non-Functional Requirements)

SRS mục 5 định nghĩa 27 yêu cầu phi chức năng (NFR-01 … NFR-27). Bảng dưới đây gom theo nhóm và nêu cơ chế thiết kế tương ứng; cột trạng thái ghi theo những gì kiểm chứng được trong mã nguồn.

| Nhóm | NFR trong SRS | Cơ chế thiết kế | Trạng thái |
| --- | --- | --- | --- |
| **Hiệu năng** | NFR-01, 02, 03, 04 | Mọi danh sách đều phân trang (`PageResponse`, mặc định 20, tối đa 100 dòng ở lớp `Db`); chỉ mục trên các cột lọc; lập khoản phải thu bằng một câu `INSERT … SELECT` hàng loạt. | Có trong thiết kế; **chưa có số đo hiệu năng** trong kho mã |
| **Bảo mật mật khẩu** | NFR-05 | `BCryptPasswordEncoder` (độ mạnh mặc định); API không trả `password_hash`. | Đáp ứng |
| **Xác thực, phân quyền** | NFR-06 | JWT không trạng thái; quy tắc theo URL và phương thức trong `SecurityConfig`; service của cư dân luôn lấy hộ từ tài khoản đăng nhập (`CurrentHouseholdResolver`). | Đáp ứng |
| **Chống dò mật khẩu** | NFR-07 | Hệ thống không có chức năng khóa tạm khi đăng nhập sai nhiều lần; yêu cầu này đã loại khỏi phạm vi (22/12/2026). | **Không áp dụng** |
| **Truy vết** | NFR-08, 09 | `report_access_log` ghi lượt tra cứu của cơ quan chức năng, lượt xem báo cáo mức cá nhân và mọi lượt xuất báo cáo dân cư; các bảng nghiệp vụ lưu người tạo và thời điểm. Chưa có bảng audit chung cho thao tác thêm / sửa / xóa. | Đáp ứng một phần |
| **Quyền riêng tư** | NFR-10, 11 | Báo cáo dân cư mặc định ở mức tổng hợp (`SUMMARY`); mức cá nhân (`PERSONAL`) phải nêu mục đích và số văn bản yêu cầu. | Đáp ứng một phần |
| **Toàn vẹn dữ liệu** | NFR-12, 13, 15 | Đề nghị của cư dân chỉ có hiệu lực sau khi BQT duyệt; khoản thu đã phát sinh giao dịch bị khóa sửa các trường cốt lõi (`HAS_TRANSACTIONS`); kỳ đã đóng không ghi thêm (`PERIOD_CLOSED`); báo cáo truy vấn trực tiếp dữ liệu giao dịch. | Đáp ứng |
| **Độ chính xác tiền tệ** | NFR-14, 25 | `BigDecimal` ở backend, `NUMERIC(12,2)` / `NUMERIC(14,2)` ở CSDL; làm tròn `HALF_UP` về đồng; cú pháp chuyển khoản mặc định `{APARTMENT_NO} {PERIOD_CODE}`. | Đáp ứng |
| **Cấu hình** | NFR-16 | Đơn giá nằm trong `fee_category`, `utility_rate`, `utility_rate_tier`; không ghi cứng trong mã. | Đáp ứng |
| **Lưu trữ, độ tin cậy** | NFR-17, 18, 19 | Không xóa cứng dữ liệu nghiệp vụ; volume Docker `postgres_data`; container `restart: unless-stopped` và có health check. Chưa có kịch bản sao lưu định kỳ. | Đáp ứng một phần |
| **Ràng buộc công nghệ** | NFR-20, 27 | Java 25 + Spring Boot 4.1, React 18 + Vite 6, PostgreSQL 17, Docker Compose; backend chia lớp Controller – Service – Repository, frontend chia `pages` / `components` / `api`. | Đáp ứng |
| **Đồng thời** | NFR-21 | Khóa bi quan trên kỳ thu, khoản phải thu, nhân khẩu, đề nghị, đợt thông báo; khóa lạc quan bằng cột `version` trên `receivable`, `utility_charge`. | Đáp ứng |
| **Khả năng sử dụng, tương thích** | NFR-22, 23, 24, 26 | Giao diện tiếng Việt, có chế độ tối; dữ liệu UTF-8; xuất XLSX, PDF, DOCX; thông báo phân mức `IMPORTANT` / `NORMAL`. | Đáp ứng |

### 3.5 Bảng phân quyền hệ thống (RBAC Matrix)

Ma trận dưới đây phản ánh cấu hình trong `backend/.../security/SecurityConfig.java` và các điều kiện vai trò của route trong `frontend/src/App.jsx`, `frontend/src/auth/permissions.js`. Backend không dùng `@PreAuthorize`; toàn bộ quy tắc phân quyền theo vai trò nằm trong `SecurityConfig`. Ký hiệu: ✔ được phép, ✖ không được phép, "Xem" là chỉ đọc.

| Module | Nhóm chức năng | BQT | Kế toán | Cư dân | CQCN |
| --- | --- | :---: | :---: | :---: | :---: |
| **M1** | Đăng nhập, đăng xuất, hồ sơ cá nhân, đổi mật khẩu (`/auth/**`, `/me`, `/me/password`) | ✔ | ✔ | ✔ | ✔ |
| | Quản lý tài khoản, vai trò (`/users/**`, `/roles`) | ✔ | ✖ | ✖ | ✖ |
| **M2** | Căn hộ (`/apartments`) | ✔ | Xem | ✖ | ✖ |
| | Hộ gia đình, nhân khẩu, lịch sử biến động (`/households/**`, `/residents/**`) | ✔ | Xem | ✖ | ✖ |
| | Ghi nhận biến động, đổi chủ hộ, đổi trạng thái hộ, xóa mềm nhân khẩu | ✔ | ✖ | ✖ | ✖ |
| | Tìm kiếm nhanh (`/search`) | ✔ | ✔ | ✖ | ✖ |
| | Xem hộ của tôi, gửi / hủy đề nghị (`/me/household`, `/me/resident-requests/**`) | ✖ | ✖ | ✔ | ✖ |
| | Duyệt, từ chối đề nghị (`/resident-requests/**`) | ✔ | ✖ | ✖ | ✖ |
| | Tra cứu xác thực cư trú (`/authority/residence/verify`, `/authority/households/{id}`, `/authority/residents/{id}`) | ✖ | ✖ | ✖ | ✔ |
| **M3** | Khoản thu, tính thử phí (`/fee-categories/**`, `/fee-calculation/preview`) | ✔ | ✔ | ✖ | ✖ |
| | Kỳ thu: tạo, sửa, xóa, xem, lập danh sách phải thu (`/billing-periods/**`) | ✔ | ✔ | ✖ | ✖ |
| | Đóng / mở lại kỳ thu (`PATCH /billing-periods/{id}/status`) | ✔ | ✖ | ✖ | ✖ |
| | Thu tiền mặt, phiếu thu (`/payments/**`) | ✔ | ✔ | ✖ | ✖ |
| | Theo dõi công nợ (`…/household-debts`, `…/debt-summary`, `/households/{id}/debt-details`) | ✔ | ✔ | ✖ | ✖ |
| | Công nợ, lịch sử nộp, thông tin chuyển khoản của hộ mình (`/me/receivables/**`, `/me/payments/**`, `/me/payment-info`) | ✖ | ✖ | ✔ | ✖ |
| | Tài khoản ngân hàng nhận tiền (`/payment-settings/bank-transfer`) | ✔ | Xem | ✖ | ✖ |
| **M4** | Đợt vận động: tạo, sửa, đóng / mở (`/donation-campaigns`) | ✔ | ✖ | ✖ | ✖ |
| | Xem danh sách, chi tiết đợt vận động | ✔ | ✔ | ✔ | ✖ |
| | Ghi nhận, xem danh sách đóng góp (`/donation-campaigns/{id}/donations`) | ✔ | ✔ | ✖ | ✖ |
| | Đóng góp của hộ mình (`/me/donations`) | ✖ | ✖ | ✔ | ✖ |
| | Đơn giá thu hộ (`/utility-rates`) | ✔ | Xem | ✖ | ✖ |
| | Khoản thu hộ theo kỳ, nhập Excel, lập phí gửi xe (`/billing-periods/{id}/utility-charges/**`) | ✔ | ✔ | ✖ | ✖ |
| | Duyệt, quản lý đăng ký gửi xe (`/vehicles/**`) | ✔ | ✔ | ✖ | ✖ |
| | Đăng ký gửi xe, xem xe của hộ (`/me/vehicles/**`) | ✖ | ✖ | ✔ | ✖ |
| **M5** | Thông báo thu phí, nhắc nợ; lịch sử đợt gửi, gửi lại | ✔ | ✔ | ✖ | ✖ |
| | Thông báo chung (`POST /notifications/broadcast`) | ✔ | ✖ | ✖ | ✖ |
| | Hộp thư thông báo (`/me/notifications/**`) | ✖ | ✖ | ✔ | ✖ |
| | Gửi, theo dõi góp ý (`/me/feedbacks/**`) | ✖ | ✖ | ✔ | ✖ |
| | Xử lý góp ý (`/feedbacks/**`) | ✔ | ✖ | ✖ | ✖ |
| | Gửi, theo dõi yêu cầu sửa chữa (`/me/repair-requests/**`) | ✖ | ✖ | ✔ | ✖ |
| | Xử lý yêu cầu sửa chữa (`/repair-requests/**`) | ✔ | ✔ | ✖ | ✖ |
| **M6** | Tổng quan và báo cáo thu phí (`/dashboard/**`, `/reports/**`) | ✔ | ✔ | ✖ | ✖ |
| | Thống kê đợt vận động, xem / xuất biên bản giao nhận | ✔ | ✔ | ✖ | ✖ |
| | Lập, hủy biên bản giao nhận; xuất bản nháp biên bản | ✔ | ✖ | ✖ | ✖ |
| | Báo cáo cư trú, biến động, PCCC (`/authority/reports/**`) | ✔ | ✖ | ✖ | ✔ |

Ma trận chi tiết theo từng mẫu URL nằm ở mục 11.4.

---

## 4. USE CASE DIAGRAM

### 4.1 Use Case diagram tổng quan

Hệ thống có 45 use case (UC01 – UC45) của 4 tác nhân người dùng **Ban quản trị**, **Kế toán**, **Cư dân**, **Cơ quan chức năng** và tác nhân thời gian **Bộ lập lịch**. Mã nguồn PlantUML và ảnh của các sơ đồ nằm trong thư mục [`UML/02_UseCase/`](UML/02_UseCase/).

![Use case tổng quan](UML/02_UseCase/UC00_TongQuan.png)

*Hình 4.1 – Use case tổng quan ([UC00_TongQuan.puml](UML/02_UseCase/UC00_TongQuan.puml))*

### 4.2 Use Case diagram theo phân hệ

| Sơ đồ | Phân hệ | Use case |
| --- | --- | --- |
| [UC01_TaiKhoan](UML/02_UseCase/UC01_TaiKhoan.png) | M1. Tài khoản và phân quyền | UC01 – UC05 |
| [UC02_CuTru](UML/02_UseCase/UC02_CuTru.png) | M2. Quản lý cư trú | UC06 – UC15 |
| [UC03_ThuPhi](UML/02_UseCase/UC03_ThuPhi.png) | M3. Thu phí và công nợ | UC16 – UC25 |
| [UC04_DongGop_ThuHo](UML/02_UseCase/UC04_DongGop_ThuHo.png) | M4. Đóng góp tự nguyện và thu hộ | UC26 – UC30, UC44, UC45 |
| [UC05_ThongBao_GopY](UML/02_UseCase/UC05_ThongBao_GopY.png) | M5. Thông báo và góp ý | UC31 – UC37, UC42, UC43 |
| [UC06_BaoCao](UML/02_UseCase/UC06_BaoCao.png) | M6. Báo cáo, thống kê | UC38 – UC41 |

![Use case tài khoản](UML/02_UseCase/UC01_TaiKhoan.png)

*Hình 4.2 – Tài khoản và phân quyền*

![Use case cư trú](UML/02_UseCase/UC02_CuTru.png)

*Hình 4.3 – Quản lý cư trú*

![Use case thu phí](UML/02_UseCase/UC03_ThuPhi.png)

*Hình 4.4 – Thu phí và công nợ*

![Use case đóng góp, thu hộ](UML/02_UseCase/UC04_DongGop_ThuHo.png)

*Hình 4.5 – Đóng góp tự nguyện và thu hộ*

![Use case thông báo, góp ý](UML/02_UseCase/UC05_ThongBao_GopY.png)

*Hình 4.6 – Thông báo và góp ý*

![Use case báo cáo](UML/02_UseCase/UC06_BaoCao.png)

*Hình 4.7 – Báo cáo, thống kê*

### 4.3 Danh mục use case

Đặc tả đầy đủ của từng use case (tiền điều kiện, luồng chính, luồng ngoại lệ, quy tắc nghiệp vụ) nằm trong [DacTa_UseCase.md](UML/07_UseCase_Specification/DacTa_UseCase.md). Cột AD / SD dẫn tới sơ đồ hoạt động (chương 9) và sơ đồ tuần tự (chương 10) tương ứng.

| Mã | Use case | Tác nhân chính | US | AD | SD |
| --- | --- | --- | --- | --- | --- |
| UC01 | Đăng nhập | Mọi vai trò | US-08 | 9.1, 9.2 | 10.1, 10.2 |
| UC02 | Đăng xuất | Mọi vai trò | US-08 | — | — |
| UC03 | Xem, sửa hồ sơ cá nhân | Mọi vai trò | US-10 | — | — |
| UC04 | Đổi mật khẩu | Mọi vai trò | US-10 | 9.5 | 10.5 |
| UC05 | Quản lý tài khoản người dùng | BQT | US-09 | 9.3, 9.4 | 10.3, 10.4 |
| UC06 | Quản lý danh mục căn hộ | BQT | US-38 | 9.20 | 10.20 |
| UC07 | Quản lý hộ gia đình | BQT | US-01 | 9.6 | 10.6 |
| UC08 | Đổi chủ hộ | BQT | US-02 | 9.7 | 10.7 |
| UC09 | Quản lý nhân khẩu | BQT | US-02 | 9.8, 9.9 | 10.8, 10.9 |
| UC10 | Ghi nhận biến động nhân khẩu | BQT | US-03 | 9.10a, 9.10b | 10.10 |
| UC11 | Tra cứu hộ gia đình, nhân khẩu | BQT, Kế toán | US-04 | 9.11 | 10.11 |
| UC12 | Xem hộ của tôi | Cư dân | US-05 | 9.12 | 10.12 |
| UC13 | Gửi, theo dõi, hủy đề nghị | Cư dân | US-05, US-06 | 9.12, 9.14 | 10.12, 10.14 |
| UC14 | Duyệt, từ chối đề nghị | BQT | US-05, US-06 | 9.13, 9.14 | 10.13, 10.14 |
| UC15 | Tra cứu xác thực cư trú | Cơ quan chức năng | US-07 | 9.35 | 10.35 |
| UC16 | Quản lý khoản thu | Kế toán, BQT | US-12 | 9.15 | 10.15 |
| UC17 | Tính thử phí cho một hộ | Kế toán, BQT | US-13 | 9.16 | 10.16 |
| UC18 | Quản lý kỳ thu | Kế toán, BQT | US-14 | 9.17, 9.19 | 10.17, 10.19 |
| UC19 | Lập danh sách khoản phải thu | Kế toán, BQT, Bộ lập lịch | US-14 | 9.18, 9.37 | 10.18, 10.37 |
| UC20 | Thu tiền mặt | Kế toán, BQT | US-15 | 9.21 | 10.21 |
| UC21 | Xem phiếu thu | Kế toán, BQT | US-15 | 9.21 | 10.21 |
| UC22 | Theo dõi công nợ | Kế toán, BQT | US-16 | 9.22 | 10.22 |
| UC23 | Xem công nợ của hộ | Cư dân | US-17 | 9.23 | 10.23 |
| UC24 | Cấu hình tài khoản nhận tiền | BQT | US-21 | 9.24 | 10.24 |
| UC25 | Xem thông tin chuyển khoản, QR | Cư dân | US-21 | 9.24 | 10.24 |
| UC26 | Quản lý đợt vận động | BQT | US-18 | 9.25 | 10.25 |
| UC27 | Ghi nhận đóng góp | Kế toán, BQT | US-18 | 9.25 | 10.25 |
| UC28 | Xem đóng góp của hộ | Cư dân | US-18 | 9.25 | 10.25 |
| UC29 | Cấu hình đơn giá thu hộ | BQT | US-29 | 9.27 | 10.27 |
| UC30 | Nhập khoản thu hộ | Kế toán, BQT | US-29 | 9.27 | 10.27 |
| UC31 | Gửi thông báo thu phí | Kế toán, BQT, Bộ lập lịch | US-24 | 9.28 | 10.28 |
| UC32 | Nhắc nợ | Kế toán, BQT | US-25 | 9.29 | 10.29 |
| UC33 | Gửi thông báo chung | BQT | US-26 | 9.30 | 10.30 |
| UC34 | Theo dõi đợt gửi, gửi lại | Kế toán, BQT | US-24, 25, 26 | 9.29 | 10.29 |
| UC35 | Xem thông báo | Cư dân | US-27 | 9.31 | 10.31 |
| UC36 | Gửi, theo dõi góp ý | Cư dân | US-33 | 9.32 | 10.32 |
| UC37 | Xử lý góp ý | BQT | US-33 | 9.33 | 10.33 |
| UC38 | Xem tổng quan thu phí | BQT, Kế toán | US-34 | 9.34 | 10.38 |
| UC39 | Lập, xuất báo cáo thu phí | Kế toán, BQT | US-35 | 9.34 | 10.34 |
| UC40 | Thống kê đóng góp, biên bản giao nhận | BQT | US-36 | 9.26 | 10.26 |
| UC41 | Báo cáo cư trú, biến động, PCCC | Cơ quan chức năng, BQT | US-37 | 9.36 | 10.36 |
| UC42 | Gửi, theo dõi yêu cầu sửa chữa | Cư dân | US-31 | 9.38 | 10.39 |
| UC43 | Xử lý yêu cầu sửa chữa | BQT, Kế toán | US-32 | 9.38 | 10.39 |
| UC44 | Đăng ký gửi xe, xem phương tiện của hộ | Cư dân | US-30 | 9.39 | 10.40 |
| UC45 | Duyệt, quản lý đăng ký gửi xe | BQT, Kế toán | US-28, US-30 | 9.39 | 10.40 |

### 4.4 Đặc tả chi tiết các use case trọng điểm

Mục này đặc tả 11 use case tiêu biểu, mỗi phân hệ ít nhất một use case. Các use case còn lại xem [DacTa_UseCase.md](UML/07_UseCase_Specification/DacTa_UseCase.md).

#### UC01: Đăng nhập hệ thống

| Mục | Nội dung |
| --- | --- |
| **Tên use case** | Đăng nhập hệ thống và khởi tạo phiên làm việc |
| **Actor** | Tất cả người dùng (BQT, Kế toán, Cư dân, CQCN) |
| **Mục đích** | Xác thực người dùng bằng tên đăng nhập / mật khẩu và cấp JWT |
| **Tiền điều kiện** | Người dùng đã được BQT cấp tài khoản và tài khoản đang hoạt động (`is_active = true`) |
| **Hậu điều kiện** | Người dùng nhận JWT (mặc định hiệu lực 8 giờ), frontend lưu vào `sessionStorage` và mở trang chủ theo vai trò |
| **Luồng chính** | 1. Người dùng nhập `username`, `password` trên trang `/dang-nhap`.<br/>2. Frontend kiểm tra dữ liệu và gọi `POST /auth/login`.<br/>3. Backend tìm tài khoản theo `username` (không phân biệt hoa thường).<br/>4. Backend kiểm tra tài khoản đang hoạt động và so khớp mật khẩu bằng `PasswordEncoder.matches()`.<br/>5. Backend cập nhật `lastLoginAt`, sinh JWT chứa `sub` (username), `userId`, `roles`.<br/>6. Backend trả `LoginResponse` (`accessToken`, `tokenType = Bearer`, thời hạn, thông tin người dùng kèm `mustChangePassword`).<br/>7. Frontend lưu token, gọi `GET /me` lấy hồ sơ đầy đủ rồi chuyển tới `/` (trang chủ hiển thị dashboard theo vai trò); tài khoản không có vai trò hợp lệ được chuyển tới `/ho-so`.<br/>8. Nếu `mustChangePassword = true`, mọi route đều bị chuyển hướng về `/ho-so` cho tới khi đổi mật khẩu. |
| **Ngoại lệ** | - Thiếu dữ liệu hoặc sai định dạng: `400 VALIDATION_ERROR`.<br/>- Không có tài khoản, tài khoản bị khóa hoặc sai mật khẩu: cùng trả `401 INVALID_CREDENTIALS` để không lộ thông tin tài khoản. |

#### UC05: Ban quản trị tạo tài khoản người dùng

| Mục | Nội dung |
| --- | --- |
| **Tên use case** | Tạo tài khoản nội bộ hoặc tài khoản cư dân |
| **Actor** | Ban quản trị (BQT) |
| **Mục đích** | Cấp tài khoản cho nhân sự, cơ quan chức năng hoặc cư dân (gắn với hồ sơ nhân khẩu) |
| **Tiền điều kiện** | Người thao tác đã đăng nhập với vai trò `BQT` |
| **Hậu điều kiện** | Tài khoản mới được lưu vào `app_user` với `is_active = true`, `must_change_password = true` và các vai trò đã chọn |
| **Luồng chính** | 1. BQT mở trang `/tai-khoan`, mở form tạo tài khoản, nhập username, họ tên, email, số điện thoại, mật khẩu ban đầu và chọn vai trò.<br/>2. Nếu chọn vai trò `RESIDENT`, BQT chọn nhân khẩu (`residentId`) để gắn tài khoản.<br/>3. Frontend gọi `POST /users`.<br/>4. Backend kiểm tra trùng `username`, `email`, `residentId`.<br/>5. Backend băm mật khẩu bằng BCrypt, đặt `mustChangePassword = true`, lưu và trả `UserResponse`.<br/>6. Frontend báo thành công và tải lại danh sách. |
| **Ngoại lệ** | - Trùng `username`, `email` hoặc nhân khẩu đã có tài khoản: `409 DUPLICATE`.<br/>- Vai trò `RESIDENT` nhưng thiếu `residentId`: `422 RESIDENT_LINK_REQUIRED`.<br/>- Dữ liệu không hợp lệ (mật khẩu dưới 6 ký tự, vai trò không tồn tại…): `400 VALIDATION_ERROR`. |

#### UC07: Tạo hộ gia đình kèm chủ hộ

| Mục | Nội dung |
| --- | --- |
| **Tên use case** | Tạo hộ gia đình gắn với căn hộ và khai báo chủ hộ |
| **Actor** | Ban quản trị (BQT) |
| **Mục đích** | Tạo hộ, gắn hộ với một căn hộ trong danh mục và tạo hồ sơ chủ hộ |
| **Tiền điều kiện** | BQT đã đăng nhập; căn hộ đã có trong danh mục (UC06) và chưa có hộ |
| **Hậu điều kiện** | Trong cùng một giao dịch: thêm `household` (`ACTIVE`), `resident` (chủ hộ) và `resident_movement` (`MOVE_IN`, `is_initial = true`) |
| **Luồng chính** | 1. Form tạo hộ tải danh mục căn hộ bằng `GET /apartments`.<br/>2. BQT nhập mã hộ, chọn căn hộ, nhập thông tin chủ hộ (họ tên, ngày sinh, giới tính, CCCD, số điện thoại).<br/>3. Frontend gọi `POST /households` với `householdCode`, `apartmentId`, `head`.<br/>4. Backend chuẩn hóa dữ liệu (cắt khoảng trắng, viết hoa mã hộ), kiểm tra căn hộ tồn tại.<br/>5. Backend kiểm tra trùng mã hộ, căn hộ đã có hộ, trùng CCCD chủ hộ.<br/>6. Backend lưu hộ, chủ hộ và biến động ban đầu, trả `HouseholdResponse`.<br/>7. Frontend mở trang chi tiết hộ. |
| **Ngoại lệ** | - Không tìm thấy căn hộ: `404 NOT_FOUND`.<br/>- Trùng mã hộ, căn hộ đã có hộ hoặc trùng CCCD: `409 DUPLICATE` kèm lỗi theo từng trường.<br/>- Dữ liệu không hợp lệ: `400 VALIDATION_ERROR`. |

#### UC10: Ghi nhận biến động cư trú

| Mục | Nội dung |
| --- | --- |
| **Tên use case** | Ghi nhận biến động nhân khẩu (chuyển đi, chuyển hộ, tạm vắng, tạm trú, qua đời, trở về) |
| **Actor** | Ban quản trị (BQT) |
| **Mục đích** | Cập nhật tình trạng cư trú và lưu lịch sử biến động |
| **Tiền điều kiện** | Nhân khẩu tồn tại, chưa bị xóa mềm và ở tình trạng cho phép chuyển đổi |
| **Hậu điều kiện** | Tình trạng nhân khẩu được cập nhật; thêm một dòng `resident_movement`; nếu chủ hộ rời hộ thì chủ hộ mới được chỉ định |
| **Luồng chính** | 1. BQT mở hồ sơ nhân khẩu (`/nhan-khau/:id`), chọn loại biến động.<br/>2. BQT nhập ngày hiệu lực, khoảng ngày (với tạm vắng / tạm trú), hộ đích (với chuyển hộ), ghi chú.<br/>3. Frontend gọi `POST /residents/{id}/movements`.<br/>4. Backend khóa dòng nhân khẩu (`SELECT … FOR UPDATE`), kiểm tra chuyển trạng thái và ngày hiệu lực.<br/>5. Nếu nhân khẩu là chủ hộ và rời hộ (`MOVE_OUT`, `TRANSFER`, `DEATH`), backend yêu cầu chỉ định chủ hộ mới.<br/>6. Backend cập nhật nhân khẩu, thêm dòng biến động và trả `RecordMovementResponse`. |
| **Ngoại lệ** | - Chuyển trạng thái không hợp lệ: `422 INVALID_TRANSITION`.<br/>- Chủ hộ rời hộ mà chưa chọn chủ hộ mới: `422 HEAD_REQUIRED` kèm danh sách ứng viên.<br/>- Chủ hộ mới không hợp lệ: `422 INVALID_NEW_HEAD`. |

#### UC13: Cư dân gửi đề nghị

| Mục | Nội dung |
| --- | --- |
| **Tên use case** | Cư dân gửi đề nghị cập nhật hồ sơ, khai báo tạm vắng hoặc tạm trú |
| **Actor** | Cư dân (RESIDENT) |
| **Mục đích** | Cho cư dân gửi yêu cầu thay đổi thông tin cư trú mà không cần gặp trực tiếp BQT |
| **Tiền điều kiện** | Tài khoản cư dân đã gắn với nhân khẩu thuộc một hộ |
| **Hậu điều kiện** | Thêm `resident_request` ở trạng thái `PENDING`; hồ sơ nhân khẩu chưa thay đổi |
| **Luồng chính** | 1. Cư dân mở trang "Hộ của tôi" (`/ho-cua-toi`), chọn loại đề nghị.<br/>2. Cập nhật hồ sơ: chọn thành viên và nhập dữ liệu mới. Tạm vắng: chọn thành viên, nhập khoảng ngày. Tạm trú: nhập thông tin khách và thời gian lưu trú.<br/>3. Frontend gọi `POST /me/resident-requests`.<br/>4. Backend xác định hộ từ tài khoản đăng nhập, kiểm tra nhân khẩu thuộc hộ, với `PROFILE_UPDATE` thì chụp dữ liệu hiện tại vào `before_values`.<br/>5. Backend lưu đề nghị `PENDING`, trả `201 Created`.<br/>6. Cư dân theo dõi tại `/de-nghi`, có thể hủy khi còn `PENDING` (`POST /me/resident-requests/{id}/cancel`). |
| **Ngoại lệ** | - Nhân khẩu không thuộc hộ của người gửi: `403 RESIDENT_NOT_IN_HOUSEHOLD`.<br/>- Đã có đề nghị cùng loại đang chờ: `409 PENDING_REQUEST_EXISTS`.<br/>- Không có thay đổi so với hiện tại: `422 NO_CHANGES`. |

#### UC14: Ban quản trị duyệt / từ chối đề nghị

| Mục | Nội dung |
| --- | --- |
| **Tên use case** | Duyệt hoặc từ chối đề nghị của cư dân |
| **Actor** | Ban quản trị (BQT) |
| **Mục đích** | Xử lý đề nghị và đưa thay đổi vào dữ liệu cư trú |
| **Tiền điều kiện** | Đề nghị đang `PENDING` |
| **Hậu điều kiện** | Duyệt: đề nghị thành `APPROVED`, hồ sơ nhân khẩu được cập nhật hoặc sinh biến động tương ứng. Từ chối: đề nghị thành `REJECTED` kèm lý do |
| **Luồng chính** | 1. BQT mở `/duyet-de-nghi`, chọn một đề nghị.<br/>2. Trang chi tiết hiển thị dữ liệu trước và sau thay đổi.<br/>3. Duyệt: BQT bấm "Phê duyệt" (`POST /resident-requests/{id}/approve`). Backend khóa đề nghị, kiểm tra dữ liệu gốc chưa thay đổi, áp dụng vào `resident` hoặc gọi `recordMovement()`.<br/>4. Từ chối: BQT nhập lý do và bấm "Từ chối" (`POST /resident-requests/{id}/reject`). |
| **Ngoại lệ** | - Hồ sơ đã bị sửa trong lúc chờ duyệt: `409 REQUEST_OUTDATED`.<br/>- Đề nghị đã được xử lý: `409 REQUEST_NOT_PENDING`. |

#### UC15: Tra cứu xác thực cư trú

| Mục | Nội dung |
| --- | --- |
| **Tên use case** | Cơ quan chức năng tra cứu và xác thực thông tin cư trú |
| **Actor** | Cơ quan chức năng (AUTHORITY) |
| **Mục đích** | Tra cứu thông tin cư trú ở chế độ chỉ đọc, có lưu vết |
| **Tiền điều kiện** | Tài khoản có vai trò `AUTHORITY` |
| **Hậu điều kiện** | Dữ liệu cư trú không đổi; mỗi lượt tra cứu, xem chi tiết thành công thêm một dòng `report_access_log` |
| **Luồng chính** | 1. Cán bộ mở `/tra-cuu-cu-tru`, chọn kiểu tra cứu (`IDENTITY_NUMBER`, `HOUSEHOLD_CODE`, `APARTMENT_NO`, `FULL_NAME`) và nhập từ khóa.<br/>2. Frontend gọi `GET /authority/residence/verify`.<br/>3. Backend tìm kiếm, ghi nhật ký truy cập rồi trả kết quả.<br/>4. Cán bộ mở chi tiết hộ (`GET /authority/households/{id}`) hoặc nhân khẩu (`GET /authority/residents/{id}`); mỗi lượt xem cũng được ghi nhật ký. |
| **Ngoại lệ** | - Từ khóa không hợp lệ: `400 VALIDATION_ERROR`.<br/>- Không tìm thấy hộ / nhân khẩu: `404 NOT_FOUND`. |

#### UC19: Lập danh sách khoản phải thu

| Mục | Nội dung |
| --- | --- |
| **Tên use case** | Lập danh sách khoản phải thu cho một kỳ thu |
| **Actor** | Kế toán, Ban quản trị; Bộ lập lịch (tự động đầu tháng) |
| **Mục đích** | Sinh khoản phải thu cho các hộ đang hoạt động theo các khoản thu bắt buộc đang áp dụng |
| **Tiền điều kiện** | Kỳ thu `OPEN`, chưa lập danh sách (`generated_at IS NULL`); có ít nhất một khoản thu bắt buộc đang áp dụng |
| **Hậu điều kiện** | Kỳ thu được ghi `generated_at`, `generated_by`; các dòng `receivable` được thêm hàng loạt |
| **Luồng chính** | 1. Người dùng mở trang chi tiết kỳ thu (`/ky-thu/:id`), bấm xem trước.<br/>2. Frontend gọi `POST /billing-periods/{id}/generate?dryRun=true`; backend tính số khoản, tổng tiền và các hộ bị bỏ qua (ví dụ căn hộ thiếu diện tích) mà không ghi dữ liệu.<br/>3. Người dùng xác nhận; frontend gọi `POST /billing-periods/{id}/generate`.<br/>4. Backend khóa kỳ thu, chèn hàng loạt vào `receivable` bằng `INSERT … SELECT`, cập nhật `generated_at`, `generated_by`.<br/>5. Backend trả `BillingGenerationResponse`. |
| **Ngoại lệ** | - Kỳ đã đóng: `PERIOD_CLOSED`. Kỳ đã lập: `409 ALREADY_GENERATED`.<br/>- Không có khoản thu bắt buộc đang áp dụng: `NO_ACTIVE_FEE`. Không sinh được khoản nào: `NOTHING_TO_GENERATE`. |
| **Ghi chú** | Luồng tự động (`MonthlyAutoBillingService`) tạo kỳ `PERIOD-yyyyMM` nếu chưa có, lập khoản phải thu cho các khoản bắt buộc, hằng tháng, tính theo diện tích hoặc cố định, sau đó lập phí gửi xe và gửi thông báo thu phí. |

#### UC20: Thu tiền mặt

| Mục | Nội dung |
| --- | --- |
| **Tên use case** | Thu tiền mặt tại quầy và lập phiếu thu |
| **Actor** | Kế toán, Ban quản trị |
| **Mục đích** | Ghi nhận tiền nộp cho một hoặc nhiều khoản phải thu của một hộ và cập nhật công nợ |
| **Tiền điều kiện** | Hộ `ACTIVE`; có khoản còn nợ; kỳ thu chưa đóng |
| **Hậu điều kiện** | `receivable.paid_amount` và `payment_status` được cập nhật; thêm `payment_receipt` (`CASH`) và các dòng `payment_receipt_detail` |
| **Luồng chính** | 1. Người thu mở `/thu-tien`, chọn hộ; hệ thống hiển thị các khoản còn nợ.<br/>2. Người thu chọn khoản, nhập số tiền và ngày thu.<br/>3. Frontend gọi `POST /payments/cash` kèm phiên bản mong đợi của từng khoản.<br/>4. Backend khóa các khoản phải thu, kiểm tra từng khoản.<br/>5. Backend cập nhật các khoản, tạo phiếu thu mã `PT-yyyyMM-NNNN`.<br/>6. Frontend mở trang phiếu thu `/phieu-thu/:id`. |
| **Ngoại lệ** | - Dữ liệu không hợp lệ: `400 VALIDATION_ERROR`.<br/>- Hộ ngừng hoạt động: `422 HOUSEHOLD_INACTIVE`. Kỳ đã đóng: `PERIOD_CLOSED`.<br/>- Dữ liệu đã bị người khác thay đổi: `409 VERSION_CONFLICT`.<br/>- Khoản đã thu đủ: `409 RECEIVABLE_ALREADY_PAID`.<br/>- Số tiền không hợp lệ hoặc vượt số còn nợ: `422 INVALID_PAYMENT_AMOUNT`. |
| **Ghi chú** | Mọi lỗi đều hoàn tác cả phiếu thu (một giao dịch). Hệ thống chưa có chức năng hủy phiếu thu và chưa ghi nhận thanh toán chuyển khoản. |

#### UC30: Nhập khoản thu hộ

| Mục | Nội dung |
| --- | --- |
| **Tên use case** | Nhập khoản thu hộ điện, nước, internet, gửi xe theo kỳ |
| **Actor** | Kế toán, Ban quản trị |
| **Mục đích** | Ghi nhận số tiền / chỉ số / số lượng của từng hộ và sinh khoản phải thu tương ứng |
| **Tiền điều kiện** | Kỳ thu `OPEN`; dịch vụ đã được BQT cấu hình đơn giá (UC29) |
| **Hậu điều kiện** | Các dòng `utility_charge` và `receivable` liên kết được tạo hoặc cập nhật |
| **Luồng chính** | 1. Người dùng mở `/thu-ho`, chọn kỳ thu và dịch vụ.<br/>2. Nhập tay rồi lưu (`PUT /billing-periods/{id}/utility-charges`), hoặc tải tệp mẫu (`GET …/import-template`) và nhập tệp Excel (`POST …/import`).<br/>3. Backend kiểm tra từng dòng, tính tiền theo đơn giá (phẳng hoặc bậc thang) và VAT.<br/>4. Với dịch vụ gửi xe, người dùng lập khoản thu hộ từ các xe đang gửi của từng hộ (`POST …/utility-charges/parking/generate`).<br/>5. Hệ thống hiển thị tổng hợp (`GET …/utility-charges/summary`). |
| **Ngoại lệ** | - Kỳ đã đóng hoặc chưa mở: `PERIOD_CLOSED` / `PERIOD_NOT_OPEN`.<br/>- Chưa cấu hình đơn giá: `UTILITY_RATE_NOT_CONFIGURED`.<br/>- Tệp sai định dạng hoặc lớn hơn 5 MB: `400 VALIDATION_ERROR`.<br/>- Khoản đã thu tiền nên không sửa / xóa được: `UTILITY_CHARGE_LOCKED`. |

#### UC31: Gửi thông báo thu phí

| Mục | Nội dung |
| --- | --- |
| **Tên use case** | Gửi thông báo số tiền phải nộp của kỳ cho từng hộ |
| **Actor** | Kế toán, Ban quản trị; Bộ lập lịch |
| **Mục đích** | Thay cho việc soạn và phát giấy báo thủ công |
| **Tiền điều kiện** | Kỳ thu đã lập danh sách khoản phải thu |
| **Hậu điều kiện** | Thêm một `notification_batch` loại `FEE_NOTICE` và các dòng `household_notification` |
| **Luồng chính** | 1. Người dùng mở trang chi tiết kỳ thu, bấm gửi thông báo thu phí.<br/>2. Frontend gọi `POST /billing-periods/{id}/notifications/fee-notices`.<br/>3. Backend chọn các hộ còn phải nộp, tạo đợt gửi và gửi tới từng hộ qua kênh trong ứng dụng (`InAppNotificationChannel`).<br/>4. Frontend hiển thị số đã gửi / lỗi / bỏ qua. |
| **Ngoại lệ** | - Kỳ chưa lập danh sách: `PERIOD_NOT_GENERATED`.<br/>- Kỳ đã gửi thông báo thu phí: `409 ALREADY_NOTIFIED` (chỉ mục duy nhất `uq_notif_batch_fee_period`).<br/>- Không có hộ nào cần gửi: `NO_TARGET_HOUSEHOLDS`. |
| **Ghi chú** | Phần gửi lỗi được gửi lại bằng `POST /notifications/batches/{batchId}/retry` (UC34). |

---

## 5. THIẾT KẾ KIẾN TRÚC

### 5.1 Kiến trúc tổng quan

Hệ thống theo **kiến trúc 3 tầng**:

* **Tầng trình diễn (Frontend):** ứng dụng một trang React 18 build bằng Vite 6. Ở bản Docker, tệp tĩnh được phục vụ bằng nginx; nginx đồng thời chuyển tiếp `/api/v1/` và `/api/` sang backend (bỏ tiền tố).
* **Tầng nghiệp vụ (Backend):** ứng dụng Spring Boot 4.1.2 trên Java 25, tổ chức theo lớp Controller – Service – Repository. Backend xác thực và phân quyền (Spring Security + JJWT), thực thi nghiệp vụ, xuất báo cáo và chạy tác vụ định kỳ.
* **Tầng dữ liệu:** PostgreSQL 17 với 29 bảng; lược đồ do Flyway quản lý.

```mermaid
graph TB
    subgraph ClientLayer["Tầng Client (trình duyệt)"]
        Browser["React 18 SPA (Vite 6)<br/>41 trang, dashboard theo vai trò<br/>JWT lưu trong sessionStorage"]
    end

    subgraph ProxyLayer["nginx (bản Docker) / Vite dev server (phát triển)"]
        Proxy["Phục vụ tệp tĩnh<br/>/api/v1/ và /api/ → backend:8080"]
    end

    subgraph ServerLayer["Tầng Server (Spring Boot 4.1.2, Java 25)"]
        Security["SecurityConfig + JwtAuthenticationFilter<br/>Bearer JWT, phân quyền theo vai trò"]
        Controller["36 REST Controller, 141 endpoint"]
        Service["36 lớp service nghiệp vụ<br/>+ ExportService, NotificationChannel"]
        Scheduler["MonthlyAutoBillingScheduler<br/>cron 0 0 0 1 * *"]
        Repository["17 Spring Data JPA Repository<br/>+ Db (NamedParameterJdbcTemplate)"]
    end

    subgraph DataLayer["Tầng dữ liệu"]
        Postgres["PostgreSQL 17<br/>29 bảng, Flyway V1"]
    end

    Browser -- "HTTP, JSON<br/>Authorization: Bearer <token>" --> Proxy
    Proxy --> Security
    Security --> Controller
    Controller --> Service
    Scheduler --> Service
    Service --> Repository
    Repository -- "JDBC (HikariCP)" --> Postgres
```

Các quyết định thiết kế chính:

* **Không trạng thái:** backend không lưu phiên; mỗi request mang JWT và được kiểm tra lại với CSDL (tài khoản còn hoạt động, token cấp sau lần đổi mật khẩu gần nhất, vai trò lấy mới từ CSDL).
* **Hai cách truy cập dữ liệu:** 17 entity nghiệp vụ dùng Spring Data JPA; 11 bảng của các chức năng thu hộ, góp ý, sửa chữa, gửi xe, biên bản giao nhận, nhật ký truy cập và các truy vấn thống kê dùng SQL trực tiếp qua lớp `Db` (xem mục 7.2).
* **Xử lý lỗi tập trung:** `GlobalExceptionHandler` chuyển mọi ngoại lệ nghiệp vụ thành `ApiErrorResponse` có mã lỗi ổn định.
* **Múi giờ nghiệp vụ:** `TimeConfig` cung cấp `Clock` theo `Asia/Ho_Chi_Minh` để xác định "hôm nay" khi xét quá hạn và khi chạy tác vụ đầu tháng.

### 5.2 Sơ đồ thành phần (Component Diagram)

![Sơ đồ thành phần](UML/04_Component_Deployment/CP01_Component.png)

*Hình 5.1 – Sơ đồ thành phần ([CP01_Component.puml](UML/04_Component_Deployment/CP01_Component.puml))*

| Thành phần | Vai trò |
| --- | --- |
| **UI Pages, Role Dashboards** | 41 trang nghiệp vụ trong `frontend/src/pages/` và 4 dashboard theo vai trò trong `pages/dashboards/` |
| **Router & Access Guard** | `App.jsx` (component `Protected`), `Layout.jsx`, `auth/permissions.js`, `components/navigation.js` |
| **AuthContext** | Giữ token, người dùng hiện tại; lưu / xóa token trong `sessionStorage` |
| **API Client** | `api/http.js` (fetch, gắn token, xử lý lỗi, tải tệp) và `api/services.js` (hàm gọi theo nghiệp vụ) |
| **Reverse proxy** | nginx trong container frontend, chuyển `/api/v1/`, `/api/` tới `backend:8080` |
| **Security** | `SecurityConfig`, `JwtAuthenticationFilter`, `JwtService` |
| **REST Controllers (36)** | Chia theo nhóm: tài khoản & hệ thống; cư trú; thu phí & công nợ; đóng góp, thu hộ & gửi xe; thông báo, góp ý & sửa chữa; báo cáo |
| **Domain Services** | Quy tắc nghiệp vụ và giao dịch (`@Transactional`) |
| **Export Engine** | `service/export/ExportService` tạo XLSX / DOCX (Apache POI) và PDF (OpenPDF, phông DejaVu) |
| **Notification Channel** | Giao diện `NotificationChannel`, hiện chỉ có `InAppNotificationChannel` |
| **Scheduler** | `MonthlyAutoBillingScheduler` gọi `MonthlyAutoBillingService` |
| **Repositories** | Spring Data JPA và lớp JDBC `Db` |
| **Schema Initializers** | `ApartmentSchemaMigrationInitializer`, `NotificationSchemaInitializer`, `ReportingSchemaInitializer`, `DatabaseSequenceSynchronizer` chạy khi khởi động |
| **GlobalExceptionHandler** | Chuẩn hóa phản hồi lỗi |

> Lưu ý: tiêu đề sơ đồ còn ghi thư mục frontend là `frontend2/`; mã nguồn frontend hiện nằm ở `frontend/`.

### 5.3 Sơ đồ triển khai (Deployment Diagram)

![Sơ đồ triển khai](UML/04_Component_Deployment/DP01_Deployment.png)

*Hình 5.2 – Sơ đồ triển khai bằng Docker Compose ([DP01_Deployment.puml](UML/04_Component_Deployment/DP01_Deployment.puml))*

`compose.yaml` định nghĩa ba service trên một máy chủ Docker:

| Service | Image | Cổng | Ghi chú |
| --- | --- | --- | --- |
| `db` | `postgres:17-alpine` | Không mở ra ngoài (bản dev: `127.0.0.1:5433`) | CSDL `bluemoon`, volume `postgres_data`, health check `pg_isready` |
| `backend` | Build từ `backend/Dockerfile`, chạy trên `eclipse-temurin:25-jre-jammy` bằng người dùng không phải root | Không mở ra ngoài (bản dev: `127.0.0.1:8080`) | Profile `docker`; biến môi trường `DB_URL`, `DB_USERNAME`, `DB_PASSWORD`, `JWT_SECRET`, `BLUEMOON_DEMO_ENABLED`, `BLUEMOON_DEMO_PASSWORD`; health check `GET /health` |
| `frontend` | Build đa giai đoạn, stage `production` dùng `nginx:stable-alpine` | `127.0.0.1:${WEB_PORT:-3000}` → 80 | Phục vụ `dist/`, proxy API, health check `/healthz` |

Thứ tự khởi động: `db` (healthy) → `backend` (healthy) → `frontend`. Cổng web chỉ gắn vào `127.0.0.1`, nên muốn truy cập từ máy khác phải đổi cấu hình cổng. `compose.dev.yaml` chạy frontend bằng Vite dev server (hot reload) và mở thêm cổng backend, CSDL trên `127.0.0.1`.

Khi chạy không dùng Docker: backend chạy bằng `mvnw spring-boot:run` (cổng 8080, cấu hình theo `application.example.properties`), frontend chạy bằng `npm run dev` (cổng 5173, proxy `/api/v1` và `/api` về 8080). Chi tiết xem [DEVELOPMENT_SETUP.md](DEVELOPMENT_SETUP.md) và [../DOCKER.md](../DOCKER.md).

### 5.4 Cấu trúc Backend (Spring Boot)

Mã nguồn backend nằm trong gói `com.example.bluemoon`:

```
backend/src/main/java/com/example/bluemoon/
├── BluemoonApplication.java              // @SpringBootApplication, @EnableScheduling
├── config/                               // 8 lớp cấu hình và khởi tạo
│   ├── PasswordConfig.java               // Bean BCryptPasswordEncoder
│   ├── TimeConfig.java                   // Clock theo múi giờ Asia/Ho_Chi_Minh
│   ├── MonthlyAutoBillingScheduler.java  // Lịch lập kỳ thu đầu tháng
│   ├── ApartmentSchemaMigrationInitializer.java // Chuyển cột căn hộ cũ của household sang apartment
│   ├── NotificationSchemaInitializer.java       // Tạo chỉ mục một phần cho thông báo
│   ├── ReportingSchemaInitializer.java   // CREATE TABLE IF NOT EXISTS cho các bảng dùng JDBC, trigger góp ý
│   ├── DatabaseSequenceSynchronizer.java // Đồng bộ sequence IDENTITY khi khởi động
│   └── DemoDataInitializer.java          // Dữ liệu demo (profile docker, bật bằng bluemoon.demo.enabled)
├── controller/                           // 36 REST Controller (141 endpoint)
├── dto/                                  // 104 lớp request / response
├── exception/                            // 52 lớp ngoại lệ + GlobalExceptionHandler
├── model/                                // 17 entity JPA
│   └── enums/                            // 37 enum nghiệp vụ
├── repository/                           // 17 Spring Data JPA Repository
│   └── specification/                    // ResidentRequestSpecification, UserSpecification
├── response/                             // ApiResponse<T>, ApiErrorResponse
├── security/                             // SecurityConfig, JwtAuthenticationFilter, JwtService
├── service/                              // 36 lớp service
│   ├── export/                           // ExportService, ExportFile, ReportDocument, VndNumberToWords
│   └── notification/                     // NotificationChannel, InAppNotificationChannel, NotificationTexts, NotificationDeliveryException
└── support/
    └── Db.java                           // Lớp truy vấn SQL mỏng trên NamedParameterJdbcTemplate

backend/src/main/resources/
├── application.example.properties        // Mẫu cấu hình (sao chép thành application.properties)
├── application-docker.properties         // Cấu hình profile docker
└── db/migration/V1__initial_database_setup.sql // Migration Flyway: lược đồ + dữ liệu mẫu
```

Phân nhóm controller và service theo phân hệ:

| Phân hệ | Controller | Service |
| --- | --- | --- |
| **M1** | `AuthController`, `UserController`, `RoleController`, `MeController`, `HealthController` | `AuthService`, `UserService`, `MeService` |
| **M2** | `ApartmentController`, `HouseholdController`, `ResidentController`, `SearchController`, `ResidentRequestController`, `AuthorityController` | `ApartmentService`, `HouseholdService`, `ResidentService`, `SearchService`, `ResidentRequestService`, `AuthorityService`, `ReportAccessLogService` |
| **M3** | `FeeCategoryController`, `FeeCalculationController`, `BillingPeriodController`, `BillingGenerationController`, `PaymentController`, `DebtTrackingController`, `PaymentConfigController`, `MePaymentController` | `FeeCategoryService`, `FeeCalculationService`, `BillingPeriodService`, `BillingGenerationService`, `PaymentService`, `DebtTrackingService`, `MeFinanceService`, `PaymentInfoService`, `HouseholdDueService` |
| **M4** | `DonationCampaignController`, `UtilityRateController`, `UtilityChargeController`, `VehicleController`, `MeVehicleController` | `DonationCampaignService`, `UtilityRateService`, `UtilityChargeService`, `UtilityImportService`, `VehicleService`, `ParkingBillingService` |
| **M5** | `BillingNotificationController`, `NotificationController`, `MeNotificationController`, `FeedbackController`, `MeFeedbackController`, `RepairRequestController`, `MeRepairRequestController` | `NotificationService`, `ResidentNotificationService`, `FeedbackService`, `RepairRequestService` |
| **M6** | `DashboardController`, `FeeReportController`, `DonationStatisticsController`, `DonationHandoverController`, `AuthorityReportController` | `FeeStatisticsService`, `FeeReportService`, `DonationHandoverService`, `AuthorityReportService`, `ResidencyDashboardService`, `ExportService` |
| **M7 / dùng chung** | — | `MonthlyAutoBillingService`, `CurrentHouseholdResolver` |

### 5.5 Cấu trúc Frontend (React)

Mã nguồn frontend nằm trong `frontend/`:

```
frontend/
├── index.html, vite.config.js, vitest.config.js, playwright.config.js
├── Dockerfile, nginx.conf
├── public/                    // fonts, images, theme-init.js
├── tests/                     // Kiểm thử Vitest / node:test; tests/browser/ chứa kịch bản Playwright
└── src/
    ├── main.jsx               // Điểm khởi đầu: BrowserRouter + AuthProvider
    ├── App.jsx                // Khai báo route và component Protected (kiểm tra token, vai trò, mustChangePassword)
    ├── api/
    │   ├── http.js            // Bọc fetch(): base URL, Bearer token, chuẩn hóa lỗi, phát sự kiện khi 401, tải tệp
    │   └── services.js        // Hàm gọi API theo nghiệp vụ
    ├── auth/
    │   ├── AuthContext.jsx    // Phiên đăng nhập: token, user, login() / signOut(), xác minh lại bằng GET /me
    │   └── permissions.js     // Hàm kiểm tra quyền theo vai trò (canManage, canCollectPayment, …)
    ├── components/            // 23 tệp component dùng chung + navigation.js + CSS
    │   ├── Layout.jsx         // Khung trang: sidebar theo vai trò, thanh trên, vùng nội dung
    │   ├── navigation.js      // Cấu trúc menu theo vai trò (MENUS, buildMenu)
    │   ├── UI.jsx             // Thành phần cơ sở: Field, TextInput, SelectInput, Alert, StatusBadge, Modal,
    │   │                      // Confirm, PageHeader, EmptyState, Pagination, Panel…
    │   ├── *Form.jsx          // ApartmentForm, HouseholdForm, ResidentForm, UserForm, FeeForm, PeriodForm,
    │   │                      // CampaignForm, DonationForm, BroadcastForm, ResidentRequestForm
    │   ├── Finance.jsx, FeePreview.jsx, PeriodNotifications.jsx, MovementPanel.jsx,
    │   │   HouseholdPicker.jsx, DatePicker.jsx, ExportButtons.jsx, ThemeToggle.jsx
    │   └── NotificationBits.jsx, FeedbackBits.jsx, ServiceBits.jsx
    ├── pages/                 // 41 trang (xem mục 8.1)
    │   └── dashboards/        // ManagerDashboard, AccountantDashboard, ResidentDashboard, AuthorityDashboard, DashboardKit
    ├── utils/                 // format, validation, finance, notifications, reports, residentRequests,
    │                          // services, supplement, useResource
    └── styles.css, theme.css  // Hệ thống style và biến màu (sáng / tối)
```

Nguyên tắc tổ chức:

* **Định tuyến và bảo vệ route:** mọi route nghiệp vụ nằm trong `<Protected>`; component này chuyển về `/dang-nhap` khi chưa có token, chuyển về `/ho-so` khi tài khoản phải đổi mật khẩu, và hiện trang "Không có quyền truy cập" khi vai trò không phù hợp.
* **Một trang, hai chế độ:** các trang `ResidentRequestsPage`, `FeedbackPage`, `RepairRequestsPage`, `VehiclesPage` và trang chi tiết tương ứng dùng chung cho cư dân và người quản lý qua prop `management`.
* **Phân quyền phía giao diện chỉ để ẩn / hiện:** quyền thực sự do backend kiểm tra ở mỗi request.

### 5.6 Quy ước REST API & danh mục endpoint

* **Địa chỉ gọi:** frontend gọi `/api/v1/...`; nginx (hoặc Vite dev server) bỏ tiền tố rồi chuyển tới backend. Các controller ánh xạ trực tiếp `/auth`, `/households`, … (không có tiền tố `/api/v1` ở backend).
* **Xác thực:** mọi endpoint, trừ `POST /auth/login` và `GET /health`, yêu cầu header `Authorization: Bearer <accessToken>`.
* **Khuôn phản hồi:**
  * Thành công: `{ "success": true, "message": "...", "data": <T> }`
  * Phân trang: `data: { "content": [...], "page": 1, "size": 20, "totalElements": 100, "totalPages": 5 }`
  * Lỗi: `{ "success": false, "code": "ERROR_CODE", "message": "...", "errors": {...}, "details": {...} }`
* **Mã lỗi thường gặp:** `VALIDATION_ERROR` (400); `UNAUTHORIZED`, `TOKEN_INVALID`, `INVALID_CREDENTIALS` (401); `FORBIDDEN` (403); `NOT_FOUND` (404); `DUPLICATE`, `VERSION_CONFLICT`, `ALREADY_GENERATED`, `ALREADY_NOTIFIED` (409); các lỗi nghiệp vụ như `HEAD_REQUIRED`, `INVALID_TRANSITION`, `INVALID_PAYMENT_AMOUNT` (422); `FEEDBACK_LIMIT_EXCEEDED` (429). Bảng đầy đủ ở [API_CONTRACT.md](API_CONTRACT.md) mục 3.
* **Xuất tệp:** các endpoint `/export` trả tệp nhị phân kèm header `Content-Disposition`; CORS cho phép frontend đọc thêm `X-Export-Id`, `X-Document-Status`.
* **Tải tệp lên:** `multipart/form-data`, giới hạn 5 MB mỗi tệp, 6 MB mỗi request (`spring.servlet.multipart.*`).

#### Danh mục endpoint theo phân hệ

Backend có **141 endpoint** trong **36 controller**. Bảng dưới đây tóm tắt theo nhóm; đặc tả request / response của từng endpoint nằm trong [API_CONTRACT.md](API_CONTRACT.md) mục 4 và 5.

| Nhóm | Endpoint | Quyền | Mục đích |
| --- | --- | --- | --- |
| **Xác thực, hệ thống** (3) | `POST /auth/login` | Công khai | Đăng nhập, nhận JWT |
| | `POST /auth/logout` | Đã đăng nhập | Trả 204; phiên không trạng thái nên frontend tự xóa token |
| | `GET /health` | Công khai | Kiểm tra sống (chỉ có ở profile `docker`) |
| **Cá nhân** (3) | `GET /me`, `PUT /me`, `PATCH /me/password` | Đã đăng nhập | Hồ sơ cá nhân, đổi mật khẩu |
| **Tài khoản, vai trò** (7) | `POST /users`, `GET /users`, `GET /users/{id}`, `PUT /users/{id}/roles`, `PATCH /users/{id}/status`, `POST /users/{id}/password-reset`, `GET /roles` | BQT | Quản lý tài khoản và vai trò |
| **Căn hộ** (4) | `GET /apartments`, `GET /apartments/{id}` | BQT, Kế toán | Xem danh mục căn hộ |
| | `POST /apartments`, `PUT /apartments/{id}` | BQT | Thêm, sửa căn hộ |
| **Hộ gia đình** (6) | `GET /households`, `GET /households/{id}` | BQT, Kế toán | Danh sách, chi tiết hộ |
| | `POST /households`, `PUT /households/{id}`, `PUT /households/{id}/head`, `PATCH /households/{id}/status` | BQT | Tạo, sửa, đổi chủ hộ, ngừng / kích hoạt lại |
| **Nhân khẩu, biến động** (8) | `GET /households/{id}/residents`, `GET /residents`, `GET /residents/{id}`, `GET /residents/{id}/movements` | BQT, Kế toán | Xem nhân khẩu và lịch sử biến động |
| | `POST /households/{id}/residents`, `PUT /residents/{id}`, `DELETE /residents/{id}`, `POST /residents/{id}/movements` | BQT | Thêm, sửa, xóa mềm, ghi nhận biến động |
| **Tìm kiếm** (1) | `GET /search` | BQT, Kế toán | Tìm nhanh hộ, nhân khẩu |
| **Cổng cư dân, đề nghị** (9) | `GET /me/household` | Cư dân | Xem hộ của tôi |
| | `POST /me/resident-requests`, `GET /me/resident-requests`, `GET /me/resident-requests/{id}`, `POST /me/resident-requests/{id}/cancel` | Cư dân | Gửi, theo dõi, hủy đề nghị |
| | `GET /resident-requests`, `GET /resident-requests/{id}`, `POST /resident-requests/{id}/approve`, `POST /resident-requests/{id}/reject` | BQT | Duyệt, từ chối đề nghị |
| **Tra cứu của CQCN** (3) | `GET /authority/residence/verify`, `GET /authority/households/{id}`, `GET /authority/residents/{id}` | CQCN | Tra cứu xác thực cư trú (có ghi nhật ký) |
| **Khoản thu, tính thử** (6) | `POST /fee-categories`, `GET /fee-categories`, `GET /fee-categories/{id}`, `PUT /fee-categories/{id}`, `PATCH /fee-categories/{id}/status`, `POST /fee-calculation/preview` | BQT, Kế toán | Danh mục khoản thu, tính thử phí |
| **Kỳ thu** (8) | `POST /billing-periods`, `GET /billing-periods`, `GET /billing-periods/{id}`, `PUT /billing-periods/{id}`, `DELETE /billing-periods/{id}`, `GET /billing-periods/{id}/receivables`, `POST /billing-periods/{id}/generate` | BQT, Kế toán | Quản lý kỳ thu, lập danh sách phải thu (`?dryRun=true` để chạy thử) |
| | `PATCH /billing-periods/{id}/status` | BQT | Đóng, mở lại kỳ thu |
| **Thu tiền, phiếu thu** (3) | `POST /payments/cash`, `GET /payments/receipts`, `GET /payments/receipts/{id}` | BQT, Kế toán | Thu tiền mặt, tra cứu phiếu thu |
| **Công nợ** (3) | `GET /billing-periods/{id}/household-debts`, `GET /billing-periods/{id}/debt-summary`, `GET /households/{id}/debt-details` | BQT, Kế toán | Theo dõi công nợ theo kỳ và theo hộ |
| **Tài chính của cư dân** (6) | `GET /me/receivables`, `GET /me/receivables/summary`, `GET /me/payments`, `GET /me/payments/{id}`, `GET /me/donations`, `GET /me/payment-info` | Cư dân | Công nợ, lịch sử nộp, đóng góp, thông tin chuyển khoản / QR |
| **Tài khoản nhận tiền** (2) | `GET /payment-settings/bank-transfer` | BQT, Kế toán | Xem cấu hình |
| | `PUT /payment-settings/bank-transfer` | BQT | Sửa cấu hình |
| **Đợt vận động** (7) | `GET /donation-campaigns`, `GET /donation-campaigns/{id}` | BQT, Kế toán, Cư dân | Xem đợt vận động |
| | `POST /donation-campaigns`, `PUT /donation-campaigns/{id}`, `PATCH /donation-campaigns/{id}/status` | BQT | Tạo, sửa, đóng / mở đợt |
| | `POST /donation-campaigns/{id}/donations`, `GET /donation-campaigns/{id}/donations` | BQT, Kế toán | Ghi nhận, xem đóng góp |
| **Thống kê đóng góp, biên bản** (8) | `GET /donation-campaigns/{id}/statistics`, `GET …/statistics/export`, `GET …/handovers`, `GET /donation-handovers/{id}`, `GET /donation-handovers/{id}/export` | BQT, Kế toán | Thống kê, xem và xuất biên bản |
| | `GET /donation-campaigns/{id}/handover-draft/export`, `POST /donation-campaigns/{id}/handovers`, `PATCH /donation-handovers/{id}/cancel` | BQT | Xuất bản nháp, lập, hủy biên bản |
| **Thu hộ** (9) | `GET /utility-rates` | BQT, Kế toán | Xem đơn giá |
| | `PUT /utility-rates/{serviceType}` | BQT | Cấu hình đơn giá |
| | `GET /billing-periods/{id}/utility-charges`, `PUT …/utility-charges`, `DELETE …/utility-charges/{chargeId}`, `GET …/utility-charges/import-template`, `POST …/utility-charges/import`, `GET …/utility-charges/summary`, `POST …/utility-charges/parking/generate` | BQT, Kế toán | Nhập, xóa, nhập Excel, tổng hợp, lập phí gửi xe |
| **Gửi xe** (5) | `GET /me/vehicles`, `POST /me/vehicles`, `POST /me/vehicles/{id}/cancel` | Cư dân | Đăng ký, xem, hủy đăng ký |
| | `GET /vehicles`, `PATCH /vehicles/{id}/status` | BQT, Kế toán | Duyệt, từ chối, xếp chỗ |
| **Thông báo** (11) | `POST /billing-periods/{id}/notifications/fee-notices`, `POST …/notifications/debt-reminders` | BQT, Kế toán | Thông báo thu phí, nhắc nợ |
| | `POST /notifications/broadcast` | BQT | Thông báo chung |
| | `GET /notifications/batches`, `GET /notifications/batches/{batchId}`, `GET …/{batchId}/deliveries`, `POST …/{batchId}/retry` | BQT, Kế toán | Lịch sử đợt gửi, gửi lại |
| | `GET /me/notifications`, `GET /me/notifications/{id}`, `PATCH /me/notifications/{id}/read`, `PATCH /me/notifications/read-all` | Cư dân | Hộp thư thông báo |
| **Góp ý** (8) | `POST /me/feedbacks`, `GET /me/feedbacks`, `GET /me/feedbacks/{id}` | Cư dân | Gửi, theo dõi góp ý |
| | `GET /feedbacks`, `GET /feedbacks/statistics`, `GET /feedbacks/{id}`, `POST /feedbacks/{id}/responses`, `PATCH /feedbacks/{id}/status` | BQT | Xử lý, phản hồi, thống kê |
| **Sửa chữa** (9) | `POST /me/repair-requests`, `GET /me/repair-requests`, `GET /me/repair-requests/{id}`, `POST /me/repair-requests/attachments`, `GET /me/repair-requests/attachments/{attachmentId}` | Cư dân | Gửi yêu cầu, tải ảnh, theo dõi |
| | `GET /repair-requests`, `GET /repair-requests/{id}`, `PATCH /repair-requests/{id}/status`, `GET /repair-requests/attachments/{attachmentId}` | BQT, Kế toán | Tiếp nhận, cập nhật tiến độ |
| **Tổng quan, báo cáo thu phí** (5) | `GET /dashboard/fee-overview`, `GET /dashboard/fee-statistics`, `GET /dashboard/top-debtors`, `GET /reports/fee-collection`, `GET /reports/fee-collection/export` | BQT, Kế toán | Số liệu tổng quan, báo cáo và xuất tệp |
| **Báo cáo dân cư** (7) | `GET /authority/reports/dashboard`, `GET …/residence`, `GET …/residence/export`, `GET …/movements`, `GET …/movements/export`, `GET …/fire-safety`, `GET …/fire-safety/export` | CQCN, BQT | Báo cáo cư trú, biến động, PCCC |

---

## 6. THIẾT KẾ LỚP

### 6.1 Tổng quan các lớp chính

Backend áp dụng kiến trúc phân lớp của Spring. Số lượng lớp hiện có trong mã nguồn:

* **17 entity JPA** (gói `model/`): `Apartment`, `AppRole`, `AppUser`, `BankPaymentConfig`, `BillingPeriod`, `DonationCampaign`, `DonationRecord`, `FeeCategory`, `Household`, `HouseholdNotification`, `NotificationBatch`, `PaymentReceipt`, `PaymentReceiptDetail`, `Receivable`, `Resident`, `ResidentMovement`, `ResidentRequest`.
* **37 enum** (gói `model/enums/`), gồm các nhóm: vai trò (`RoleCode`); cư trú (`Gender`, `HouseholdStatus`, `ResidencyStatus`, `ResidentEntryType`, `MovementType`, `ResidentRequestType`, `ResidentRequestStatus`, `SearchType`, `AuthoritySearchType`); thu phí (`FeeKind`, `CalculationMethod`, `BillingCycle`, `BillingPeriodStatus`, `PaymentMethod`, `PaymentStatus`); đóng góp (`DonationCampaignStatus`); thu hộ, gửi xe (`UtilityServiceType`, `UtilityInputMode`, `PricingModel`, `VehicleType`, `VehicleStatus`); thông báo (`NotificationType`, `NotificationPriority`, `NotificationTargetType`, `NotificationBatchStatus`, `NotificationDeliveryStatus`); góp ý, sửa chữa (`FeedbackType`, `FeedbackStatus`, `ServiceCategory`, `RepairCategory`, `RepairStatus`); báo cáo (`ExportFormat`, `FeeReportType`, `ReportDetailLevel`, `ResidenceGroupBy`, `StatisticGranularity`).
* **36 REST Controller:** nhận request, kiểm tra dữ liệu đầu vào (`@Valid`) và chuyển cho service. Phân quyền theo vai trò không đặt ở controller mà ở `SecurityConfig`.
* **36 lớp service** (cùng `ExportService` và các lớp kênh thông báo): chứa quy tắc nghiệp vụ và ranh giới giao dịch (`@Transactional`).
* **17 Spring Data JPA Repository** và 2 lớp `Specification` cho lọc động; lớp `Db` cho SQL trực tiếp.
* **104 DTO**, **53 lớp trong gói `exception`** (52 ngoại lệ và `GlobalExceptionHandler`).

Mã nguồn PlantUML và ảnh của 11 sơ đồ lớp nằm trong [`UML/03_Class/`](UML/03_Class/).

### 6.2 Sơ đồ lớp mô hình miền (Domain Model)

![Mô hình miền](UML/03_Class/CL00_DomainModel.png)

*Hình 6.1 – Mô hình miền ([CL00_DomainModel.puml](UML/03_Class/CL00_DomainModel.puml))*

Mô hình miền gồm 28 khái niệm ứng với 28 bảng thực thể (bảng nối `user_role` không có lớp riêng). Các quan hệ chính:

* `Apartment` 1 — 0..1 `Household`; `Household` 1 — n `Resident`; `Resident` 1 — n `ResidentMovement`.
* `AppUser` n — n `AppRole`; `AppUser` 0..1 — 1 `Resident` (tài khoản cư dân).
* `Household` 1 — n `Receivable`; `Receivable` thuộc một `FeeCategory` và một `BillingPeriod`; `PaymentReceipt` 1 — n `PaymentReceiptDetail`, mỗi chi tiết trỏ tới một `Receivable`.
* `UtilityRate` 1 — n `UtilityRateTier`; `UtilityCharge` thuộc một kỳ, một hộ, một dịch vụ và liên kết 1 — 1 với `Receivable`.
* `DonationCampaign` 1 — n `DonationRecord`, 1 — n `DonationHandover`.
* `NotificationBatch` 1 — n `HouseholdNotification`.
* `Feedback` 1 — n `FeedbackResponse`; `RepairRequest` 1 — n `RepairRequestHistory`, 1 — n `RepairAttachment`.

Trong 28 khái niệm này, 17 khái niệm là entity JPA; 11 khái niệm còn lại (`UtilityRate`, `UtilityRateTier`, `UtilityCharge`, `Vehicle`, `Feedback`, `FeedbackResponse`, `RepairRequest`, `RepairRequestHistory`, `RepairAttachment`, `DonationHandover`, `ReportAccessLog`) chỉ tồn tại ở mức bảng và được service đọc / ghi bằng SQL.

### 6.3 Sơ đồ lớp Xác thực & Phân quyền

![Lớp xác thực, phân quyền](UML/03_Class/CL01_XacThuc_PhanQuyen.png)

*Hình 6.2 – [CL01_XacThuc_PhanQuyen](UML/03_Class/CL01_XacThuc_PhanQuyen.puml)*

* `SecurityConfig`: khai báo `SecurityFilterChain`, quy tắc theo URL, CORS, phản hồi 401 / 403 dạng JSON.
* `JwtAuthenticationFilter`: lọc mỗi request, kiểm tra token, nạp `AppUser` từ CSDL và đặt `Authentication`.
* `JwtService`: sinh và kiểm tra JWT. `PasswordConfig`: bean `PasswordEncoder`.
* `AuthController` → `AuthService`: đăng nhập, trả `LoginResponse`.

### 6.4 Sơ đồ lớp Quản lý Tài khoản & Hồ sơ cá nhân

![Lớp tài khoản, hồ sơ](UML/03_Class/CL02_TaiKhoan_HoSo.png)

*Hình 6.3 – [CL02_TaiKhoan_HoSo](UML/03_Class/CL02_TaiKhoan_HoSo.puml)*

* `UserController`, `RoleController` → `UserService`: tạo tài khoản, gán vai trò, khóa / mở khóa, đặt lại mật khẩu; chặn tự khóa và tự đặt lại mật khẩu của chính mình (`SELF_LOCKOUT`, `SELF_RESET_NOT_ALLOWED`).
* `MeController` → `MeService`: hồ sơ cá nhân, đổi mật khẩu.
* `UserSpecification`: lọc danh sách tài khoản theo từ khóa, vai trò, trạng thái.

### 6.5 Sơ đồ lớp Cư trú

![Lớp cư trú](UML/03_Class/CL03_CuTru.png)

*Hình 6.4 – [CL03_CuTru](UML/03_Class/CL03_CuTru.puml)*

* `ApartmentController` → `ApartmentService`: danh mục căn hộ, kiểm tra trùng số căn hộ.
* `HouseholdController` → `HouseholdService`: tạo hộ kèm chủ hộ, sửa, đổi chủ hộ, đổi trạng thái.
* `ResidentController` → `ResidentService`: thêm, sửa, xóa mềm nhân khẩu; `recordMovement()` xử lý biến động và việc thay chủ hộ.
* `SearchController` → `SearchService`: tìm nhanh hộ và nhân khẩu.

### 6.6 Sơ đồ lớp Đề nghị của cư dân và tra cứu của cơ quan chức năng

![Lớp đề nghị cư dân](UML/03_Class/CL04_DeNghiCuDan.png)

*Hình 6.5 – [CL04_DeNghiCuDan](UML/03_Class/CL04_DeNghiCuDan.puml)*

* `ResidentRequestController` → `ResidentRequestService`: gửi, hủy, duyệt, từ chối; khi duyệt gọi sang `ResidentService`.
* `AuthorityController` → `AuthorityService`: tra cứu chỉ đọc; mỗi lượt gọi `ReportAccessLogService` để ghi `report_access_log` qua `Db`.

### 6.7 Sơ đồ lớp Khoản thu & Kỳ thu

![Lớp khoản thu, kỳ thu](UML/03_Class/CL05_KhoanThu_KyThu.png)

*Hình 6.6 – [CL05_KhoanThu_KyThu](UML/03_Class/CL05_KhoanThu_KyThu.puml)*

* `FeeCategoryController` → `FeeCategoryService`; `FeeCalculationController` → `FeeCalculationService`.
* `BillingPeriodController` → `BillingPeriodService`; `BillingGenerationController` → `BillingGenerationService`.
* `MonthlyAutoBillingScheduler` → `MonthlyAutoBillingService` (dùng thêm `ParkingBillingService`, `NotificationService`).

### 6.8 Sơ đồ lớp Thu tiền, Công nợ, Chuyển khoản QR

![Lớp thu tiền, công nợ](UML/03_Class/CL06_ThuTien_CongNo.png)

*Hình 6.7 – [CL06_ThuTien_CongNo](UML/03_Class/CL06_ThuTien_CongNo.puml)*

* `PaymentController` → `PaymentService`: thu tiền mặt, phiếu thu.
* `DebtTrackingController` → `DebtTrackingService`: công nợ theo kỳ, theo hộ.
* `MeController` → `MeFinanceService`: công nợ và lịch sử nộp của cư dân.
* `PaymentConfigController`, `MePaymentController` → `PaymentInfoService`: tài khoản nhận tiền, QR, cú pháp chuyển khoản.
* `HouseholdDueService`: tính số tiền còn phải nộp của hộ, dùng chung cho công nợ và thông báo. `CurrentHouseholdResolver`: xác định hộ của tài khoản cư dân đang đăng nhập.

### 6.9 Sơ đồ lớp Đợt vận động và biên bản giao nhận

![Lớp đóng góp](UML/03_Class/CL07_DongGop.png)

*Hình 6.8 – [CL07_DongGop](UML/03_Class/CL07_DongGop.puml)*

* `DonationCampaignController` → `DonationCampaignService`: đợt vận động và khoản đóng góp.
* `DonationStatisticsController`, `DonationHandoverController` → `DonationHandoverService`: thống kê, lập / hủy biên bản, xuất tệp qua `ExportService`.

### 6.10 Sơ đồ lớp Thông báo

![Lớp thông báo](UML/03_Class/CL08_ThongBao.png)

*Hình 6.9 – [CL08_ThongBao](UML/03_Class/CL08_ThongBao.puml)*

* `BillingNotificationController`, `NotificationController` → `NotificationService`: thông báo thu phí, nhắc nợ, thông báo chung, gửi lại.
* `MeNotificationController` → `ResidentNotificationService`: hộp thư của cư dân.
* `NotificationChannel` (giao diện) và `InAppNotificationChannel` (cài đặt duy nhất hiện có).

### 6.11 Sơ đồ lớp Thu hộ, Góp ý, Thống kê và Báo cáo

![Lớp thu hộ, góp ý, báo cáo](UML/03_Class/CL09_ThuHo_GopY_BaoCao.png)

*Hình 6.10 – [CL09_ThuHo_GopY_BaoCao](UML/03_Class/CL09_ThuHo_GopY_BaoCao.puml)*

* `UtilityRateController` → `UtilityRateService`; `UtilityChargeController` → `UtilityChargeService`, `UtilityImportService`.
* `MeFeedbackController`, `FeedbackController` → `FeedbackService`.
* `DashboardController` → `FeeStatisticsService`; `FeeReportController` → `FeeReportService`; `AuthorityReportController` → `AuthorityReportService`, `ResidencyDashboardService`.
* Các service này dùng `Db` để truy vấn và `ExportService` để xuất tệp.

### 6.12 Sơ đồ lớp Yêu cầu sửa chữa và Đăng ký gửi xe

![Lớp sửa chữa, gửi xe](UML/03_Class/CL10_SuaChua_GuiXe.png)

*Hình 6.11 – [CL10_SuaChua_GuiXe](UML/03_Class/CL10_SuaChua_GuiXe.puml)*

* `MeRepairRequestController`, `RepairRequestController` → `RepairRequestService`: gửi yêu cầu, tải ảnh (tối đa 5 ảnh, mỗi ảnh tối đa 5 MB, kiểu JPEG / PNG / WebP), đổi trạng thái và lưu lịch sử.
* `MeVehicleController`, `VehicleController` → `VehicleService`: đăng ký, hủy, duyệt, xếp chỗ.
* `ParkingBillingService`: lập khoản thu hộ gửi xe từ các xe `ACTIVE` của từng hộ.

---

## 7. THIẾT KẾ CƠ SỞ DỮ LIỆU

### 7.1 Sơ đồ thực thể quan hệ (ERD)

Cơ sở dữ liệu của BlueMoon gồm **29 bảng**: 17 bảng ánh xạ entity JPA, 1 bảng nối (`user_role`) và 11 bảng chỉ truy cập bằng SQL.

![Sơ đồ thực thể quan hệ](database/ERD.svg)

*Hình 7.1 – ERD ([database/ERD.svg](database/ERD.svg)); lược đồ dạng SQL: [database/Schema.sql](database/Schema.sql)*

| Nhóm | Bảng |
| --- | --- |
| Tài khoản và phân quyền (3) | `app_role`, `app_user`, `user_role` |
| Cư trú (5) | `apartment`, `household`, `resident`, `resident_movement`, `resident_request` |
| Thu phí và công nợ (6) | `fee_category`, `billing_period`, `receivable`, `payment_receipt`, `payment_receipt_detail`, `bank_payment_config` |
| Đóng góp tự nguyện (3) | `donation_campaign`, `donation_record`, `donation_handover` |
| Thu hộ và gửi xe (4) | `utility_rate`, `utility_rate_tier`, `utility_charge`, `vehicle` |
| Thông báo, góp ý, sửa chữa (7) | `notification_batch`, `household_notification`, `feedback`, `feedback_response`, `repair_request`, `repair_request_history`, `repair_attachment` |
| Truy vết (1) | `report_access_log` |

### 7.2 Hệ quản trị cơ sở dữ liệu và cách khởi tạo lược đồ

* **Hệ quản trị:** PostgreSQL 17 (image `postgres:17-alpine`). Thời điểm lưu bằng `TIMESTAMPTZ`; múi giờ nghiệp vụ `Asia/Ho_Chi_Minh` (`TimeConfig`).
* **Extension:** `pg_trgm`, `unaccent`, `pgcrypto` (tạo trong migration V1).
* **Kiểm thử:** bộ kiểm thử tích hợp backend chạy trên H2 ở chế độ PostgreSQL; lớp `Db` và `ReportingSchemaInitializer` có nhánh xử lý riêng cho H2 (thay `JSONB`, `TEXT`, `BYTEA` bằng kiểu tương đương).

#### Flyway

Lược đồ được quản lý bằng Flyway (`spring-boot-starter-flyway`, `flyway-database-postgresql`). Thư mục `backend/src/main/resources/db/migration/` hiện có một migration:

| Tệp | Nội dung |
| --- | --- |
| `V1__initial_database_setup.sql` | Tạo 3 extension; tạo 29 bảng kèm khóa chính, khóa ngoại, ràng buộc `UNIQUE` / `CHECK` và chỉ mục; chèn dữ liệu mẫu (695 lệnh `INSERT` cho 27 bảng); đồng bộ lại sequence của các cột `IDENTITY` bằng `setval` |

Tệp [database/Schema.sql](database/Schema.sql) trùng với phần định nghĩa lược đồ (DDL) của migration V1.

#### Cấu hình theo profile

| Cấu hình | Mặc định (`application.example.properties`) | Profile `docker` (`application-docker.properties`) |
| --- | --- | --- |
| `spring.jpa.hibernate.ddl-auto` | `validate` – Hibernate chỉ kiểm tra entity khớp lược đồ | `update` – Hibernate được phép bổ sung bảng / cột còn thiếu |
| Flyway | `spring.flyway.enabled=true`, `spring.flyway.locations=classpath:db/migration` | Không khai báo riêng, dùng mặc định của Spring Boot (bật, `classpath:db/migration`) |
| Kết nối | `DB_URL`, `DB_USERNAME`, `DB_PASSWORD` | Như bên trái |
| Khác | `bluemoon.auto-billing.enabled=true`, `bluemoon.auto-billing.cron=0 0 0 1 * *`; giới hạn tải tệp 5 MB / 6 MB | `bluemoon.demo.enabled`, `bluemoon.demo.password`; `server.shutdown=graceful` |

`application.properties` không nằm trong kho mã (bị `.gitignore`); lập trình viên sao chép từ `application.example.properties`.

#### Các lớp khởi tạo trong `config/`

Sau khi Flyway và Hibernate chạy xong, các `ApplicationRunner` sau chạy mỗi lần ứng dụng khởi động. Tất cả đều viết theo kiểu chạy lại nhiều lần vẫn an toàn (`IF NOT EXISTS`, kiểm tra trước khi làm):

| Lớp | Việc làm |
| --- | --- |
| `ApartmentSchemaMigrationInitializer` | Nếu bảng `household` còn cột cũ `apartment_no` thì chuyển dữ liệu căn hộ sang bảng `apartment`, gắn `household.apartment_id` rồi xóa các cột cũ `apartment_no`, `floor`, `area`; xóa cột `deleted_at` của `household`, `apartment` nếu còn. Với lược đồ tạo từ V1 (không có `apartment_no`) lớp này không làm gì. |
| `ReportingSchemaInitializer` | `CREATE TABLE IF NOT EXISTS` cho các bảng phiếu thu, đóng góp và 11 bảng dùng SQL trực tiếp; tạo các chỉ mục liên quan. Riêng trên PostgreSQL: tạo các chỉ mục một phần và trigger `feedback_immutable` chặn sửa nội dung góp ý đã gửi. |
| `NotificationSchemaInitializer` | Tạo hai chỉ mục một phần `uq_notif_batch_fee_period`, `idx_hn_household_unread` nếu chưa có. |
| `DatabaseSequenceSynchronizer` | Đặt lại sequence của cột `id` mỗi bảng theo `MAX(id)`. |
| `DemoDataInitializer` | Chỉ ở profile `docker` và khi `bluemoon.demo.enabled=true`: nếu chưa có tài khoản, căn hộ, hộ, nhân khẩu nào thì tạo căn hộ `A101`, hộ `DEMO001` và 4 tài khoản `bqt01`, `ketoan01`, `cudan01`, `coquan01` (mật khẩu demo tối thiểu 12 ký tự). Vì migration V1 đã chèn dữ liệu mẫu nên trên CSDL khởi tạo bằng V1 lớp này bỏ qua. |

Với lược đồ đã tạo đầy đủ bằng V1, các lệnh của ba lớp đầu không thay đổi gì ngoài việc tạo trigger `feedback_immutable` (trigger này không nằm trong V1).

#### Hai cách truy cập dữ liệu

* **JPA:** 17 entity và `user_role` qua 17 repository. Truy vấn phức tạp dùng `@Query` (JPQL hoặc native), lọc động dùng `Specification`.
* **SQL trực tiếp qua `support/Db.java`:** 11 bảng `utility_rate`, `utility_rate_tier`, `utility_charge`, `vehicle`, `feedback`, `feedback_response`, `repair_request`, `repair_request_history`, `repair_attachment`, `donation_handover`, `report_access_log` không có entity. Các service tương ứng viết SQL với tham số đặt tên; `Db` trả mỗi dòng thành `Map` theo bí danh cột (trùng tên trường JSON của API), hỗ trợ phân trang (mặc định 20, tối đa 100 dòng), chèn lấy khóa sinh tự động và ép kiểu `JSONB`. Các service thống kê, báo cáo (`FeeStatisticsService`, `FeeReportService`, `AuthorityReportService`, `ResidencyDashboardService`) cũng dùng `Db` để đọc trực tiếp dữ liệu giao dịch.

#### Điểm cần lưu ý của lược đồ hiện tại

* Chỉ mục `idx_resident_name_trgm` trong V1 và các truy vấn tìm kiếm trong `ResidentRepository` gọi hàm `f_unaccent(...)`, và V1 không tạo hàm này. Hàm (bản bọc bất biến của `unaccent`) được tạo bởi callback Flyway `db/migration/beforeMigrate.sql`, chạy trước mỗi lần migrate và bỏ qua nếu hàm đã có. Ngày 22/12/2026 đã chạy thử trên PostgreSQL 17.2 trống: không có callback thì V1 dừng với lỗi `function f_unaccent(text) does not exist`; có callback thì V1 áp dụng thành công và backend khởi động được.
* V1 gộp cả lược đồ và dữ liệu mẫu trong một migration.
* Bảng `household` còn hai cột cũ `area`, `floor` không được entity sử dụng (dữ liệu mẫu để `NULL`).
* Tính duy nhất của `household.household_code` và `apartment.apartment_no` chỉ được kiểm tra ở tầng service, chưa có ràng buộc `UNIQUE` trong CSDL.

### 7.3 Cấu trúc chi tiết 29 bảng dữ liệu

Cấu trúc dưới đây được lập trực tiếp từ migration V1. Ký hiệu: `IDENTITY` là cột tự tăng; khóa ngoại mặc định `ON DELETE RESTRICT` trừ khi ghi khác; `CHECK ∈ {…}` là ràng buộc tập giá trị.

#### A. Tài khoản và phân quyền

**1. `app_role` – Vai trò** (Entity JPA `AppRole`)

| Cột | Kiểu | Ràng buộc | Mô tả |
| --- | --- | --- | --- |
| `id` | BIGINT | PK, IDENTITY | Khóa chính tự tăng |
| `code` | VARCHAR(50) | NOT NULL, UNIQUE | Mã vai trò: `BQT`, `ACCOUNTANT`, `RESIDENT`, `AUTHORITY` |
| `name` | VARCHAR(100) | NOT NULL | Tên hiển thị tiếng Việt |

**2. `app_user` – Tài khoản người dùng** (Entity JPA `AppUser`)

| Cột | Kiểu | Ràng buộc | Mô tả |
| --- | --- | --- | --- |
| `id` | BIGINT | PK, IDENTITY | Khóa chính tự tăng |
| `username` | VARCHAR(100) | NOT NULL | Tên đăng nhập; duy nhất không phân biệt hoa thường (index `uq_app_user_username`) |
| `password_hash` | VARCHAR(255) | NOT NULL | Mật khẩu đã băm BCrypt |
| `full_name` | VARCHAR(150) | NOT NULL | Họ tên người dùng |
| `email` | VARCHAR(255) | UNIQUE | Email liên hệ |
| `phone` | VARCHAR(20) | — | Số điện thoại |
| `resident_id` | BIGINT | UNIQUE, FK → `resident` | Nhân khẩu gắn với tài khoản cư dân (quan hệ 1–1) |
| `is_active` | BOOLEAN | NOT NULL, DEFAULT true | Tài khoản đang hoạt động; `false` là bị khóa |
| `last_login_at` | TIMESTAMPTZ | — | Lần đăng nhập thành công gần nhất |
| `password_changed_at` | TIMESTAMPTZ | — | Thời điểm đổi mật khẩu gần nhất; token cấp trước thời điểm này bị từ chối |
| `must_change_password` | BOOLEAN | NOT NULL, DEFAULT false | Buộc đổi mật khẩu trước khi dùng chức năng khác (frontend điều hướng về `/ho-so`) |
| `created_at` | TIMESTAMPTZ | NOT NULL, DEFAULT CURRENT_TIMESTAMP | Thời điểm tạo bản ghi |
| `updated_at` | TIMESTAMPTZ | NOT NULL, DEFAULT CURRENT_TIMESTAMP | Thời điểm cập nhật gần nhất |

Ràng buộc và chỉ mục khác:

- Index duy nhất `uq_app_user_username`: `(lower((username)))`

**3. `user_role` – Gán vai trò cho tài khoản** (Bảng nối `@ManyToMany` của `AppUser.roles`, không có entity riêng)

| Cột | Kiểu | Ràng buộc | Mô tả |
| --- | --- | --- | --- |
| `user_id` | BIGINT | PK, FK → `app_user` (ON DELETE CASCADE) | Tài khoản |
| `role_id` | BIGINT | PK, FK → `app_role` | Vai trò |

Ràng buộc và chỉ mục khác:

- Index `idx_user_role_role`: `(role_id)`

#### B. Cư trú

**4. `apartment` – Căn hộ** (Entity JPA `Apartment`)

| Cột | Kiểu | Ràng buộc | Mô tả |
| --- | --- | --- | --- |
| `id` | BIGINT | PK, IDENTITY | Khóa chính tự tăng |
| `apartment_no` | VARCHAR(20) | NOT NULL | Số căn hộ; tính duy nhất do `ApartmentService` kiểm tra |
| `area` | NUMERIC(10,2) | — | Diện tích (m²), căn cứ tính phí `PER_AREA` |
| `created_at` | TIMESTAMPTZ | NOT NULL | Thời điểm tạo bản ghi |
| `floor` | SMALLINT | — | Tầng |
| `updated_at` | TIMESTAMPTZ | NOT NULL | Thời điểm cập nhật gần nhất |

**5. `household` – Hộ gia đình** (Entity JPA `Household`)

| Cột | Kiểu | Ràng buộc | Mô tả |
| --- | --- | --- | --- |
| `id` | BIGINT | PK, IDENTITY | Khóa chính tự tăng |
| `household_code` | VARCHAR(30) | NOT NULL | Mã hộ; tính duy nhất do `HouseholdService` kiểm tra |
| `status` | VARCHAR(20) | NOT NULL, DEFAULT 'ACTIVE', CHECK ∈ {ACTIVE, INACTIVE} | Trạng thái hộ |
| `created_at` | TIMESTAMPTZ | NOT NULL, DEFAULT CURRENT_TIMESTAMP | Thời điểm tạo bản ghi |
| `updated_at` | TIMESTAMPTZ | NOT NULL, DEFAULT CURRENT_TIMESTAMP | Thời điểm cập nhật gần nhất |
| `apartment_id` | BIGINT | FK → `apartment` | Căn hộ hộ đang ở; mỗi căn hộ tối đa một hộ (kiểm tra ở tầng service) |
| `area` | NUMERIC(10,2) | — | Cột cũ, entity `Household` không ánh xạ; diện tích lấy từ `apartment.area` |
| `floor` | SMALLINT | — | Cột cũ, entity `Household` không ánh xạ; tầng lấy từ `apartment.floor` |

Ràng buộc và chỉ mục khác:

- Index `idx_household_code_trgm` (gin): `(lower((household_code)) gin_trgm_ops)`

**6. `resident` – Nhân khẩu** (Entity JPA `Resident`)

| Cột | Kiểu | Ràng buộc | Mô tả |
| --- | --- | --- | --- |
| `id` | BIGINT | PK, IDENTITY | Khóa chính tự tăng |
| `household_id` | BIGINT | NOT NULL, FK → `household` | Hộ gia đình của nhân khẩu |
| `full_name` | VARCHAR(150) | NOT NULL | Họ và tên |
| `date_of_birth` | DATE | NOT NULL | Ngày sinh |
| `gender` | VARCHAR(10) | CHECK ∈ {MALE, FEMALE, OTHER} | Giới tính (enum Java chỉ dùng `MALE`, `FEMALE`) |
| `identity_number` | VARCHAR(30) | — | Số CCCD/CMND; duy nhất trong các nhân khẩu chưa xóa |
| `phone` | VARCHAR(20) | — | Số điện thoại |
| `relationship_to_head` | VARCHAR(50) | — | Quan hệ với chủ hộ |
| `is_head` | BOOLEAN | NOT NULL, DEFAULT false | Là chủ hộ; mỗi hộ tối đa một chủ hộ chưa xóa |
| `residency_status` | VARCHAR(30) | NOT NULL, DEFAULT 'RESIDING', CHECK ∈ {RESIDING, TEMPORARILY_ABSENT, TEMPORARY_RESIDENCE, MOVED_OUT, DECEASED} | Tình trạng cư trú |
| `status_until` | DATE | — | Hạn tạm vắng / tạm trú |
| `move_in_date` | DATE | — | Ngày bắt đầu cư trú tại hộ |
| `move_out_date` | DATE | — | Ngày chuyển đi |
| `deleted_at` | TIMESTAMPTZ | — | Thời điểm xóa mềm |
| `created_at` | TIMESTAMPTZ | NOT NULL, DEFAULT CURRENT_TIMESTAMP | Thời điểm tạo bản ghi |
| `updated_at` | TIMESTAMPTZ | NOT NULL, DEFAULT CURRENT_TIMESTAMP | Thời điểm cập nhật gần nhất |

Ràng buộc và chỉ mục khác:

- CHECK `(move_out_date IS NULL OR move_in_date IS NULL OR move_out_date >= move_in_date)`
- Index `idx_resident_household`: `(household_id)`
- Index `idx_resident_name_trgm` (gin): `(f_unaccent(lower((full_name))) gin_trgm_ops)`
- Index duy nhất `uq_resident_household_head`: `(household_id) WHERE (is_head AND (deleted_at IS NULL))`
- Index duy nhất `uq_resident_identity`: `(identity_number) WHERE ((identity_number IS NOT NULL) AND (deleted_at IS NULL))`

**7. `resident_movement` – Biến động cư trú** (Entity JPA `ResidentMovement`)

| Cột | Kiểu | Ràng buộc | Mô tả |
| --- | --- | --- | --- |
| `id` | BIGINT | PK, IDENTITY | Khóa chính tự tăng |
| `resident_id` | BIGINT | NOT NULL, FK → `resident` | Nhân khẩu có biến động |
| `movement_type` | VARCHAR(30) | NOT NULL, CHECK ∈ {MOVE_IN, MOVE_OUT, TRANSFER, BIRTH, DEATH, TEMPORARY_ABSENCE, TEMPORARY_RESIDENCE, RETURN} | Loại biến động |
| `old_household_id` | BIGINT | FK → `household` | Hộ cũ (khi chuyển hộ, chuyển đi) |
| `new_household_id` | BIGINT | FK → `household` | Hộ mới (khi chuyển đến, chuyển hộ) |
| `effective_date` | DATE | NOT NULL | Ngày hiệu lực |
| `start_date` | DATE | — | Ngày bắt đầu tạm vắng / tạm trú |
| `end_date` | DATE | — | Ngày kết thúc tạm vắng / tạm trú |
| `note` | TEXT | — | Ghi chú |
| `recorded_by` | BIGINT | NOT NULL, FK → `app_user` | Tài khoản ghi nhận |
| `recorded_at` | TIMESTAMPTZ | NOT NULL, DEFAULT CURRENT_TIMESTAMP | Thời điểm ghi nhận |
| `is_initial` | BOOLEAN | NOT NULL, DEFAULT false | Bản ghi sinh tự động khi tạo hộ / thêm nhân khẩu lần đầu |

Ràng buộc và chỉ mục khác:

- CHECK `(end_date IS NULL OR start_date IS NULL OR end_date >= start_date)`
- CHECK `((movement_type <> ALL ('TEMPORARY_ABSENCE', 'TEMPORARY_RESIDENCE')) OR start_date IS NOT NULL)`
- Index `idx_movement_resident_date`: `(resident_id, effective_date DESC)`

**8. `resident_request` – Đề nghị của cư dân** (Entity JPA `ResidentRequest`)

| Cột | Kiểu | Ràng buộc | Mô tả |
| --- | --- | --- | --- |
| `id` | BIGINT | PK, IDENTITY | Khóa chính tự tăng |
| `request_type` | VARCHAR(30) | NOT NULL, CHECK ∈ {PROFILE_UPDATE, TEMPORARY_ABSENCE, TEMPORARY_RESIDENCE} | Loại đề nghị |
| `status` | VARCHAR(20) | NOT NULL, DEFAULT 'PENDING', CHECK ∈ {PENDING, APPROVED, REJECTED, CANCELLED} | Trạng thái xử lý |
| `household_id` | BIGINT | NOT NULL, FK → `household` | Hộ của người gửi |
| `resident_id` | BIGINT | FK → `resident` | Nhân khẩu được đề nghị (rỗng với khai báo tạm trú cho khách) |
| `submitted_by` | BIGINT | NOT NULL, FK → `app_user` | Tài khoản cư dân gửi |
| `submitted_at` | TIMESTAMPTZ | NOT NULL, DEFAULT CURRENT_TIMESTAMP | Thời điểm gửi |
| `note` | VARCHAR(500) | — | Lời nhắn của cư dân |
| `proposed` | JSONB | NOT NULL | Dữ liệu đề nghị (JSON) |
| `before_values` | JSONB | — | Ảnh chụp dữ liệu hiện tại lúc gửi, chỉ có với `PROFILE_UPDATE` |
| `decided_by` | BIGINT | FK → `app_user` | Tài khoản BQT xử lý |
| `decided_at` | TIMESTAMPTZ | — | Thời điểm xử lý |
| `decision_reason` | VARCHAR(500) | — | Lý do từ chối |
| `decision_note` | VARCHAR(500) | — | Ghi chú khi duyệt |
| `result_resident_id` | BIGINT | FK → `resident` | Nhân khẩu được tạo / cập nhật khi duyệt |
| `result_movement_id` | BIGINT | FK → `resident_movement` | Biến động sinh ra khi duyệt |

Ràng buộc và chỉ mục khác:

- CHECK `((request_type = 'PROFILE_UPDATE') = (before_values IS NOT NULL))`
- CHECK `((status = 'PENDING') = (decided_at IS NULL))`
- CHECK `(status = 'PENDING' OR decided_by IS NOT NULL)`
- CHECK `(request_type <> 'TEMPORARY_RESIDENCE' OR resident_id IS NULL)`
- CHECK `(status <> 'REJECTED' OR decision_reason IS NOT NULL AND btrim(decision_reason) <> '')`
- CHECK `(request_type = 'TEMPORARY_RESIDENCE' OR resident_id IS NOT NULL)`
- CHECK `(status = 'APPROVED' OR result_resident_id IS NULL AND result_movement_id IS NULL)`
- CHECK `(decision_note IS NULL OR char_length(decision_note) <= 500)`
- CHECK `(decision_reason IS NULL OR char_length(decision_reason) <= 500)`
- CHECK `(note IS NULL OR char_length(note) <= 500)`
- Index `idx_rr_household`: `(household_id, status)`
- Index `idx_rr_status_submitted`: `(status, submitted_at)`
- Index `idx_rr_submitter`: `(submitted_by, submitted_at DESC)`
- Index duy nhất `uq_rr_pending_absence`: `(resident_id) WHERE (((status) = 'PENDING') AND ((request_type) = 'TEMPORARY_ABSENCE'))`
- Index duy nhất `uq_rr_pending_guest_identity`: `(((proposed #>> '{person,identityNumber}'))) WHERE (((status) = 'PENDING') AND ((request_type) = 'TEMPORARY_RESIDENCE') AND ((proposed #>> '{person,identityNumber}') IS NOT NULL))`
- Index duy nhất `uq_rr_pending_profile`: `(resident_id) WHERE (((status) = 'PENDING') AND ((request_type) = 'PROFILE_UPDATE'))`

#### C. Thu phí và công nợ

**9. `fee_category` – Danh mục khoản thu** (Entity JPA `FeeCategory`)

| Cột | Kiểu | Ràng buộc | Mô tả |
| --- | --- | --- | --- |
| `id` | BIGINT | PK, IDENTITY | Khóa chính tự tăng |
| `code` | VARCHAR(30) | NOT NULL, UNIQUE | Mã khoản thu |
| `name` | VARCHAR(150) | NOT NULL | Tên khoản thu |
| `description` | VARCHAR(1000) | — | Mô tả |
| `fee_kind` | VARCHAR(20) | NOT NULL, CHECK ∈ {MANDATORY, VOLUNTARY} | Bắt buộc hay tự nguyện |
| `calculation_method` | VARCHAR(20) | NOT NULL, CHECK ∈ {PER_AREA, FIXED, MANUAL} | Cách tính: theo diện tích, cố định theo hộ, nhập tay |
| `unit_price` | NUMERIC(12,2) | NOT NULL, DEFAULT 0 | Đơn giá (VND) |
| `billing_cycle` | VARCHAR(20) | NOT NULL, DEFAULT 'MONTHLY', CHECK ∈ {MONTHLY, ONE_TIME} | Chu kỳ thu |
| `due_day` | INTEGER | — | Ngày đến hạn trong tháng (1–28) |
| `is_active` | BOOLEAN | NOT NULL, DEFAULT true | Đang áp dụng |
| `created_at` | TIMESTAMPTZ | NOT NULL, DEFAULT CURRENT_TIMESTAMP | Thời điểm tạo bản ghi |
| `updated_at` | TIMESTAMPTZ | NOT NULL, DEFAULT CURRENT_TIMESTAMP | Thời điểm cập nhật gần nhất |

Ràng buộc và chỉ mục khác:

- CHECK `(calculation_method = 'MANUAL' OR unit_price > 0)`
- CHECK `(fee_kind = 'VOLUNTARY' OR due_day IS NOT NULL)`
- CHECK `(due_day >= 1 AND due_day <= 28)`
- CHECK `(unit_price >= 0)`

**10. `billing_period` – Kỳ thu** (Entity JPA `BillingPeriod`)

| Cột | Kiểu | Ràng buộc | Mô tả |
| --- | --- | --- | --- |
| `id` | BIGINT | PK, IDENTITY | Khóa chính tự tăng |
| `code` | VARCHAR(30) | NOT NULL, UNIQUE | Mã kỳ thu (kỳ tự động có dạng `PERIOD-yyyyMM`) |
| `name` | VARCHAR(100) | NOT NULL | Tên kỳ thu |
| `start_date` | DATE | NOT NULL | Ngày bắt đầu |
| `end_date` | DATE | NOT NULL | Ngày kết thúc |
| `status` | VARCHAR(20) | NOT NULL, DEFAULT 'OPEN', CHECK ∈ {OPEN, CLOSED} | Trạng thái kỳ |
| `generated_at` | TIMESTAMPTZ | — | Thời điểm lập danh sách khoản phải thu |
| `generated_by` | BIGINT | FK → `app_user` | Tài khoản lập danh sách |
| `closed_at` | TIMESTAMPTZ | — | Thời điểm đóng sổ |
| `closed_by` | BIGINT | FK → `app_user` | Tài khoản đóng sổ |

Ràng buộc và chỉ mục khác:

- CHECK `(end_date >= start_date)`
- Index `idx_billing_period_start`: `(start_date)`

**11. `receivable` – Khoản phải thu** (Entity JPA `Receivable`)

| Cột | Kiểu | Ràng buộc | Mô tả |
| --- | --- | --- | --- |
| `id` | BIGINT | PK, IDENTITY | Khóa chính tự tăng |
| `household_id` | BIGINT | NOT NULL, FK → `household` | Hộ phải nộp |
| `fee_category_id` | BIGINT | NOT NULL, FK → `fee_category` | Khoản thu |
| `billing_period_id` | BIGINT | NOT NULL, FK → `billing_period` | Kỳ thu |
| `quantity` | NUMERIC(10,2) | — | Số lượng / diện tích tính phí |
| `unit_price_applied` | NUMERIC(14,2) | NOT NULL | Đơn giá áp dụng lúc lập |
| `amount_due` | NUMERIC(14,2) | NOT NULL | Số tiền phải nộp |
| `due_date` | DATE | NOT NULL | Hạn nộp |
| `description` | TEXT | — | Diễn giải |
| `created_by` | BIGINT | FK → `app_user` | Tài khoản lập |
| `created_at` | TIMESTAMPTZ | NOT NULL, DEFAULT CURRENT_TIMESTAMP | Thời điểm tạo bản ghi |
| `version` | BIGINT | NOT NULL, DEFAULT 0 | Phiên bản cho khóa lạc quan (`@Version`) |
| `paid_amount` | NUMERIC(14,2) | NOT NULL, DEFAULT 0 | Số tiền đã nộp |
| `payment_status` | VARCHAR(20) | NOT NULL, DEFAULT 'UNPAID', CHECK ∈ {UNPAID, PARTIALLY_PAID, PAID} | Trạng thái thanh toán |

Ràng buộc và chỉ mục khác:

- UNIQUE (`household_id`, `fee_category_id`, `billing_period_id`)
- CHECK `(amount_due >= 0)`
- CHECK `(unit_price_applied >= 0)`
- Index `idx_receivable_due_date`: `(due_date) WHERE ((payment_status) <> 'PAID')`
- Index `idx_receivable_household`: `(household_id)`
- Index `idx_receivable_period`: `(billing_period_id)`
- Index `idx_receivable_period_status`: `(billing_period_id, payment_status)`

**12. `payment_receipt` – Phiếu thu** (Entity JPA `PaymentReceipt`)

| Cột | Kiểu | Ràng buộc | Mô tả |
| --- | --- | --- | --- |
| `id` | BIGINT | PK, IDENTITY | Khóa chính tự tăng |
| `receipt_code` | VARCHAR(30) | NOT NULL, UNIQUE | Mã phiếu thu, dạng `PT-yyyyMM-NNNN` (số thứ tự theo tháng) |
| `household_id` | BIGINT | NOT NULL, FK → `household` | Hộ nộp tiền |
| `total_amount` | NUMERIC(14,2) | NOT NULL | Tổng tiền của phiếu |
| `payment_method` | VARCHAR(20) | NOT NULL, DEFAULT 'CASH', CHECK ∈ {CASH, TRANSFER} | Hình thức nộp (luồng hiện có chỉ ghi `CASH`) |
| `payment_date` | DATE | NOT NULL | Ngày thu |
| `note` | VARCHAR(500) | — | Ghi chú |
| `created_by` | BIGINT | NOT NULL, FK → `app_user` | Tài khoản lập phiếu |
| `created_at` | TIMESTAMPTZ | NOT NULL, DEFAULT CURRENT_TIMESTAMP | Thời điểm tạo bản ghi |

Ràng buộc và chỉ mục khác:

- CHECK `(total_amount > 0)`
- Index `idx_receipt_date`: `(payment_date DESC)`
- Index `idx_receipt_household`: `(household_id)`

**13. `payment_receipt_detail` – Chi tiết phiếu thu** (Entity JPA `PaymentReceiptDetail`)

| Cột | Kiểu | Ràng buộc | Mô tả |
| --- | --- | --- | --- |
| `id` | BIGINT | PK, IDENTITY | Khóa chính tự tăng |
| `receipt_id` | BIGINT | NOT NULL, FK → `payment_receipt` (ON DELETE CASCADE) | Phiếu thu |
| `receivable_id` | BIGINT | NOT NULL, FK → `receivable` | Khoản phải thu được thanh toán |
| `amount_paid` | NUMERIC(14,2) | NOT NULL | Số tiền nộp cho khoản này |
| `created_at` | TIMESTAMPTZ | NOT NULL, DEFAULT CURRENT_TIMESTAMP | Thời điểm tạo bản ghi |

Ràng buộc và chỉ mục khác:

- CHECK `(amount_paid > 0)`
- Index `idx_receipt_detail_receivable`: `(receivable_id)`

**14. `bank_payment_config` – Tài khoản nhận tiền và QR** (Entity JPA `BankPaymentConfig`)

| Cột | Kiểu | Ràng buộc | Mô tả |
| --- | --- | --- | --- |
| `id` | BIGINT | PK, IDENTITY | Khóa chính tự tăng |
| `account_holder` | VARCHAR(150) | NOT NULL | Tên chủ tài khoản |
| `account_number` | VARCHAR(50) | NOT NULL | Số tài khoản |
| `is_active` | BOOLEAN | NOT NULL | Cấu hình đang dùng |
| `bank_code` | VARCHAR(30) | NOT NULL | Mã ngân hàng |
| `bank_name` | VARCHAR(150) | NOT NULL | Tên ngân hàng |
| `qr_image_url` | TEXT | NOT NULL | Ảnh mã QR tĩnh |
| `syntax_template` | VARCHAR(100) | NOT NULL | Mẫu cú pháp nội dung chuyển khoản |
| `updated_at` | TIMESTAMPTZ | NOT NULL | Thời điểm cập nhật gần nhất |
| `updated_by` | BIGINT | FK → `app_user` | Tài khoản cập nhật gần nhất |

#### D. Đóng góp tự nguyện

**15. `donation_campaign` – Đợt vận động** (Entity JPA `DonationCampaign`)

| Cột | Kiểu | Ràng buộc | Mô tả |
| --- | --- | --- | --- |
| `id` | BIGINT | PK, IDENTITY | Khóa chính tự tăng |
| `code` | VARCHAR(30) | NOT NULL, UNIQUE | Mã đợt vận động |
| `title` | VARCHAR(200) | NOT NULL | Tên đợt |
| `description` | TEXT | — | Mô tả |
| `target_amount` | NUMERIC(14,2) | DEFAULT 0 | Số tiền mục tiêu |
| `start_date` | DATE | NOT NULL | Ngày bắt đầu |
| `end_date` | DATE | NOT NULL | Ngày kết thúc |
| `status` | VARCHAR(20) | NOT NULL, DEFAULT 'OPEN', CHECK ∈ {OPEN, CLOSED} | Trạng thái đợt |
| `created_by` | BIGINT | NOT NULL, FK → `app_user` | Tài khoản BQT tạo đợt |
| `created_at` | TIMESTAMPTZ | NOT NULL, DEFAULT CURRENT_TIMESTAMP | Thời điểm tạo bản ghi |
| `updated_at` | TIMESTAMPTZ | NOT NULL, DEFAULT CURRENT_TIMESTAMP | Thời điểm cập nhật gần nhất |

Ràng buộc và chỉ mục khác:

- CHECK `(end_date >= start_date)`
- CHECK `(target_amount >= 0)`

**16. `donation_record` – Khoản đóng góp** (Entity JPA `DonationRecord`)

| Cột | Kiểu | Ràng buộc | Mô tả |
| --- | --- | --- | --- |
| `id` | BIGINT | PK, IDENTITY | Khóa chính tự tăng |
| `campaign_id` | BIGINT | NOT NULL, FK → `donation_campaign` | Đợt vận động |
| `household_id` | BIGINT | FK → `household` | Hộ đóng góp (có thể rỗng) |
| `resident_id` | BIGINT | FK → `resident` | Nhân khẩu đóng góp (có thể rỗng) |
| `donor_name` | VARCHAR(150) | NOT NULL | Tên người / đơn vị đóng góp |
| `amount` | NUMERIC(14,2) | NOT NULL | Số tiền đóng góp |
| `donation_date` | DATE | NOT NULL | Ngày đóng góp |
| `note` | VARCHAR(500) | — | Ghi chú |
| `recorded_by` | BIGINT | NOT NULL, FK → `app_user` | Tài khoản ghi nhận |
| `recorded_at` | TIMESTAMPTZ | NOT NULL, DEFAULT CURRENT_TIMESTAMP | Thời điểm ghi nhận |

Ràng buộc và chỉ mục khác:

- CHECK `(amount > 0)`
- Index `idx_donation_campaign`: `(campaign_id)`
- Index `idx_donation_household`: `(household_id)`

**17. `donation_handover` – Biên bản giao nhận tiền đóng góp** (Không có entity; truy cập bằng SQL qua `support/Db.java` trong `DonationHandoverService`)

| Cột | Kiểu | Ràng buộc | Mô tả |
| --- | --- | --- | --- |
| `id` | BIGINT | PK, IDENTITY | Khóa chính tự tăng |
| `code` | VARCHAR(30) | NOT NULL, UNIQUE | Mã biên bản giao nhận |
| `campaign_id` | BIGINT | NOT NULL, FK → `donation_campaign` | Đợt vận động |
| `handover_date` | DATE | NOT NULL | Ngày giao nhận |
| `amount` | NUMERIC(14,2) | NOT NULL | Số tiền giao nhận |
| `location` | VARCHAR(255) | NOT NULL | Địa điểm |
| `deliverer_representative` | VARCHAR(150) | NOT NULL | Đại diện bên giao |
| `deliverer_position` | VARCHAR(100) | NOT NULL | Chức vụ bên giao |
| `receiver_organization` | VARCHAR(255) | NOT NULL | Đơn vị nhận |
| `receiver_representative` | VARCHAR(150) | NOT NULL | Đại diện bên nhận |
| `receiver_position` | VARCHAR(100) | NOT NULL | Chức vụ bên nhận |
| `receiver_phone` | VARCHAR(20) | — | Điện thoại bên nhận |
| `witnesses` | JSONB | NOT NULL, DEFAULT '[]' | Danh sách người chứng kiến (JSON) |
| `stats_snapshot` | JSONB | NOT NULL | Ảnh chụp số liệu thống kê lúc lập biên bản (JSON) |
| `note` | VARCHAR(500) | — | Ghi chú |
| `status` | VARCHAR(20) | NOT NULL, DEFAULT 'ACTIVE', CHECK ∈ {ACTIVE, CANCELLED} | Trạng thái biên bản |
| `cancel_reason` | VARCHAR(500) | — | Lý do hủy |
| `cancelled_by` | BIGINT | FK → `app_user` | Tài khoản hủy |
| `cancelled_at` | TIMESTAMPTZ | — | Thời điểm hủy |
| `created_by` | BIGINT | NOT NULL, FK → `app_user` | Tài khoản lập biên bản |
| `created_at` | TIMESTAMPTZ | NOT NULL, DEFAULT CURRENT_TIMESTAMP | Thời điểm tạo bản ghi |

Ràng buộc và chỉ mục khác:

- CHECK `(amount > 0)`
- Index `idx_handover_campaign`: `(campaign_id)`

#### E. Thu hộ và gửi xe

**18. `utility_rate` – Cấu hình đơn giá thu hộ** (Không có entity; truy cập bằng SQL qua `support/Db.java` trong `UtilityRateService`)

| Cột | Kiểu | Ràng buộc | Mô tả |
| --- | --- | --- | --- |
| `id` | BIGINT | PK, IDENTITY | Khóa chính tự tăng |
| `service_type` | VARCHAR(30) | NOT NULL, UNIQUE, CHECK ∈ {ELECTRICITY, WATER, INTERNET, PARKING_CAR, PARKING_MOTORBIKE, PARKING_BICYCLE} | Dịch vụ thu hộ; mỗi dịch vụ một dòng cấu hình |
| `fee_category_id` | BIGINT | NOT NULL, FK → `fee_category` | Khoản thu dùng để sinh khoản phải thu |
| `provider_name` | VARCHAR(150) | — | Nhà cung cấp |
| `input_mode` | VARCHAR(20) | NOT NULL, CHECK ∈ {FIXED_AMOUNT, METER_READING, QUANTITY} | Cách nhập: số tiền, chỉ số công tơ, số lượng |
| `pricing_model` | VARCHAR(10) | CHECK ∈ {FLAT, TIERED} | Đơn giá phẳng hay bậc thang |
| `unit_price` | NUMERIC(12,2) | — | Đơn giá (khi `FLAT`) |
| `unit_label` | VARCHAR(20) | — | Đơn vị tính |
| `vat_rate` | NUMERIC(5,2) | NOT NULL, DEFAULT 0 | Thuế suất VAT (%) |
| `is_active` | BOOLEAN | NOT NULL, DEFAULT true | Đang áp dụng |
| `updated_by` | BIGINT | FK → `app_user` | Tài khoản cập nhật gần nhất |
| `updated_at` | TIMESTAMPTZ | NOT NULL, DEFAULT CURRENT_TIMESTAMP | Thời điểm cập nhật gần nhất |

Ràng buộc và chỉ mục khác:

- CHECK `(unit_price >= 0)`
- CHECK `(vat_rate >= 0 AND vat_rate <= 100)`

**19. `utility_rate_tier` – Bậc giá thu hộ** (Không có entity; truy cập bằng SQL qua `support/Db.java` trong `UtilityRateService`)

| Cột | Kiểu | Ràng buộc | Mô tả |
| --- | --- | --- | --- |
| `id` | BIGINT | PK, IDENTITY | Khóa chính tự tăng |
| `utility_rate_id` | BIGINT | NOT NULL, FK → `utility_rate` (ON DELETE CASCADE) | Cấu hình dịch vụ |
| `tier_no` | SMALLINT | NOT NULL | Thứ tự bậc |
| `from_unit` | NUMERIC(12,2) | NOT NULL | Từ mức |
| `to_unit` | NUMERIC(12,2) | — | Đến mức (rỗng là bậc cuối) |
| `unit_price` | NUMERIC(12,2) | NOT NULL | Đơn giá của bậc |

Ràng buộc và chỉ mục khác:

- UNIQUE (`utility_rate_id`, `tier_no`)
- CHECK `(from_unit >= 0)`
- CHECK `(tier_no >= 1)`
- CHECK `(unit_price >= 0)`

**20. `utility_charge` – Khoản thu hộ theo kỳ** (Không có entity; truy cập bằng SQL qua `support/Db.java` trong `UtilityChargeService, UtilityImportService, ParkingBillingService`)

| Cột | Kiểu | Ràng buộc | Mô tả |
| --- | --- | --- | --- |
| `id` | BIGINT | PK, IDENTITY | Khóa chính tự tăng |
| `billing_period_id` | BIGINT | NOT NULL, FK → `billing_period` | Kỳ thu |
| `household_id` | BIGINT | NOT NULL, FK → `household` | Hộ gia đình liên quan |
| `service_type` | VARCHAR(30) | NOT NULL | Dịch vụ thu hộ |
| `input_mode` | VARCHAR(20) | NOT NULL | Cách nhập đã dùng |
| `previous_index` | NUMERIC(12,2) | — | Chỉ số cũ |
| `current_index` | NUMERIC(12,2) | — | Chỉ số mới |
| `quantity` | NUMERIC(12,2) | — | Lượng tiêu thụ / số lượng |
| `subtotal` | NUMERIC(14,2) | NOT NULL | Tiền trước thuế |
| `vat_amount` | NUMERIC(14,2) | NOT NULL, DEFAULT 0 | Tiền VAT |
| `amount` | NUMERIC(14,2) | NOT NULL | Tổng tiền |
| `provider_reference` | VARCHAR(100) | — | Mã tham chiếu của nhà cung cấp |
| `pricing_snapshot` | JSONB | NOT NULL, DEFAULT '{}' | Ảnh chụp đơn giá lúc tính (JSON) |
| `receivable_id` | BIGINT | UNIQUE, FK → `receivable` | Khoản phải thu tương ứng (quan hệ 1–1) |
| `note` | VARCHAR(500) | — | Ghi chú |
| `version` | BIGINT | NOT NULL, DEFAULT 0 | Phiên bản cho kiểm tra xung đột cập nhật |
| `created_by` | BIGINT | NOT NULL, FK → `app_user` | Tài khoản nhập |
| `updated_by` | BIGINT | FK → `app_user` | Tài khoản sửa gần nhất |
| `created_at` | TIMESTAMPTZ | NOT NULL, DEFAULT CURRENT_TIMESTAMP | Thời điểm tạo bản ghi |
| `updated_at` | TIMESTAMPTZ | NOT NULL, DEFAULT CURRENT_TIMESTAMP | Thời điểm cập nhật gần nhất |

Ràng buộc và chỉ mục khác:

- UNIQUE (`billing_period_id`, `household_id`, `service_type`)
- CHECK `(amount >= 0)`
- CHECK `(current_index IS NULL OR previous_index IS NULL OR current_index >= previous_index)`
- CHECK `(quantity >= 0)`
- CHECK `(subtotal >= 0)`
- CHECK `(vat_amount >= 0)`
- Index `idx_utility_charge_household`: `(household_id, service_type)`
- Index `idx_utility_charge_period`: `(billing_period_id, service_type)`

**21. `vehicle` – Phương tiện đăng ký gửi** (Không có entity; truy cập bằng SQL qua `support/Db.java` trong `VehicleService, ParkingBillingService`)

| Cột | Kiểu | Ràng buộc | Mô tả |
| --- | --- | --- | --- |
| `id` | BIGINT | PK, IDENTITY | Khóa chính tự tăng |
| `household_id` | BIGINT | NOT NULL, FK → `household` | Hộ đăng ký |
| `vehicle_type` | VARCHAR(20) | NOT NULL, CHECK ∈ {MOTORBIKE, CAR, BICYCLE} | Loại xe |
| `license_plate` | VARCHAR(20) | — | Biển số (bắt buộc trừ xe đạp) |
| `brand` | VARCHAR(100) | — | Hãng xe |
| `color` | VARCHAR(50) | — | Màu xe |
| `note` | VARCHAR(500) | — | Ghi chú của cư dân |
| `parking_slot` | VARCHAR(30) | — | Chỗ để xe được xếp |
| `status` | VARCHAR(20) | NOT NULL, DEFAULT 'PENDING', CHECK ∈ {PENDING, ACTIVE, REJECTED, CANCELLED} | Trạng thái đăng ký |
| `review_note` | VARCHAR(500) | — | Ghi chú khi duyệt / từ chối |
| `requested_by` | BIGINT | NOT NULL, FK → `app_user` | Tài khoản cư dân đăng ký |
| `reviewed_by` | BIGINT | FK → `app_user` | Tài khoản duyệt |
| `reviewed_at` | TIMESTAMPTZ | — | Thời điểm duyệt |
| `created_at` | TIMESTAMPTZ | NOT NULL, DEFAULT CURRENT_TIMESTAMP | Thời điểm tạo bản ghi |
| `updated_at` | TIMESTAMPTZ | NOT NULL, DEFAULT CURRENT_TIMESTAMP | Thời điểm cập nhật gần nhất |

Ràng buộc và chỉ mục khác:

- CHECK `(vehicle_type = 'BICYCLE' OR license_plate IS NOT NULL)`
- Index `idx_vehicle_household`: `(household_id, status)`
- Index `idx_vehicle_plate`: `(license_plate)`
- Index duy nhất `uq_vehicle_plate_live`: `(license_plate) WHERE ((status) = ANY (('PENDING', 'ACTIVE')))`
- Index duy nhất `uq_vehicle_slot_active`: `(lower((parking_slot))) WHERE (((status) = 'ACTIVE') AND (parking_slot IS NOT NULL))`

#### F. Thông báo, góp ý, sửa chữa

**22. `notification_batch` – Đợt gửi thông báo** (Entity JPA `NotificationBatch`)

| Cột | Kiểu | Ràng buộc | Mô tả |
| --- | --- | --- | --- |
| `id` | BIGINT | PK, IDENTITY | Khóa chính tự tăng |
| `content` | TEXT | NOT NULL | Nội dung |
| `created_at` | TIMESTAMPTZ | NOT NULL | Thời điểm tạo bản ghi |
| `failed_count` | INTEGER | NOT NULL | Số hộ gửi lỗi |
| `priority` | VARCHAR(20) | NOT NULL, CHECK ∈ {IMPORTANT, NORMAL} | Mức quan trọng |
| `sent_count` | INTEGER | NOT NULL | Số hộ đã gửi |
| `skipped_count` | INTEGER | NOT NULL | Số hộ bỏ qua |
| `status` | VARCHAR(20) | NOT NULL, CHECK ∈ {COMPLETED, PARTIAL_FAILURE, FAILED} | Kết quả đợt gửi |
| `target_type` | VARCHAR(30) | NOT NULL, CHECK ∈ {SINGLE_HOUSEHOLD, HOUSEHOLD_GROUP, BY_FLOOR, ALL_HOUSEHOLDS} | Phạm vi người nhận |
| `title` | VARCHAR(200) | NOT NULL | Tiêu đề |
| `total_targets` | INTEGER | NOT NULL | Tổng số hộ nhận |
| `type` | VARCHAR(30) | NOT NULL, CHECK ∈ {FEE_NOTICE, DEBT_REMINDER, MAINTENANCE, UTILITY, SECURITY, GENERAL} | Loại thông báo |
| `billing_period_id` | BIGINT | FK → `billing_period` | Kỳ thu (với thông báo thu phí, nhắc nợ) |
| `created_by` | BIGINT | NOT NULL, FK → `app_user` | Tài khoản gửi |

Ràng buộc và chỉ mục khác:

- Index `idx_notif_batch_created`: `(created_at)`
- Index `idx_notif_batch_period`: `(billing_period_id)`
- Index duy nhất `uq_notif_batch_fee_period`: `(billing_period_id) WHERE (((type) = 'FEE_NOTICE') AND (billing_period_id IS NOT NULL))`

**23. `household_notification` – Thông báo tới từng hộ** (Entity JPA `HouseholdNotification`)

| Cột | Kiểu | Ràng buộc | Mô tả |
| --- | --- | --- | --- |
| `id` | BIGINT | PK, IDENTITY | Khóa chính tự tăng |
| `amount_due` | NUMERIC(14,2) | — | Số tiền cần nộp (thông báo thu phí, nhắc nợ) |
| `content` | TEXT | NOT NULL | Nội dung |
| `created_at` | TIMESTAMPTZ | NOT NULL | Thời điểm tạo bản ghi |
| `delivery_status` | VARCHAR(20) | NOT NULL, CHECK ∈ {SENT, FAILED, SKIPPED} | Kết quả gửi tới hộ |
| `due_date` | DATE | — | Hạn nộp |
| `failure_reason` | VARCHAR(255) | — | Lý do gửi lỗi |
| `priority` | VARCHAR(20) | NOT NULL, CHECK ∈ {IMPORTANT, NORMAL} | Mức quan trọng |
| `is_read` | BOOLEAN | NOT NULL | Hộ đã đọc |
| `read_at` | TIMESTAMPTZ | — | Thời điểm đọc |
| `sent_at` | TIMESTAMPTZ | — | Thời điểm gửi |
| `title` | VARCHAR(200) | NOT NULL | Tiêu đề |
| `type` | VARCHAR(30) | NOT NULL, CHECK ∈ {FEE_NOTICE, DEBT_REMINDER, MAINTENANCE, UTILITY, SECURITY, GENERAL} | Loại thông báo |
| `batch_id` | BIGINT | NOT NULL, FK → `notification_batch` | Đợt gửi |
| `household_id` | BIGINT | NOT NULL, FK → `household` | Hộ nhận |

Ràng buộc và chỉ mục khác:

- UNIQUE (`batch_id`, `household_id`)
- Index `idx_hn_household_created`: `(household_id, created_at)`
- Index `idx_hn_household_unread`: `(household_id, is_read) WHERE ((delivery_status) = 'SENT')`

**24. `feedback` – Góp ý, đánh giá dịch vụ** (Không có entity; truy cập bằng SQL qua `support/Db.java` trong `FeedbackService`)

| Cột | Kiểu | Ràng buộc | Mô tả |
| --- | --- | --- | --- |
| `id` | BIGINT | PK, IDENTITY | Khóa chính tự tăng |
| `code` | VARCHAR(30) | NOT NULL, UNIQUE | Mã góp ý |
| `created_by` | BIGINT | NOT NULL, FK → `app_user` | Tài khoản gửi |
| `sender_role` | VARCHAR(20) | NOT NULL, CHECK ∈ {RESIDENT, BQT, ACCOUNTANT} | Vai trò người gửi |
| `household_id` | BIGINT | FK → `household` | Hộ của người gửi |
| `resident_id` | BIGINT | FK → `resident` | Nhân khẩu của người gửi |
| `feedback_type` | VARCHAR(20) | NOT NULL, CHECK ∈ {SUGGESTION, COMPLAINT, SERVICE_RATING} | Loại: góp ý, khiếu nại, đánh giá dịch vụ |
| `category` | VARCHAR(30) | NOT NULL, CHECK ∈ {SECURITY, CLEANING, ELEVATOR, PARKING, ELECTRICITY_WATER, TECHNICAL, RECEPTION, FEE_BILLING, OTHER} | Nhóm dịch vụ |
| `rating` | SMALLINT | — | Điểm đánh giá 1–5 (bắt buộc với `SERVICE_RATING`) |
| `title` | VARCHAR(200) | — | Tiêu đề |
| `content` | TEXT | NOT NULL | Nội dung |
| `attachment_urls` | JSONB | NOT NULL, DEFAULT '[]' | Danh sách tệp đính kèm (JSON) |
| `status` | VARCHAR(20) | NOT NULL, DEFAULT 'NEW', CHECK ∈ {NEW, IN_PROGRESS, RESOLVED, REJECTED} | Trạng thái xử lý |
| `resolved_at` | TIMESTAMPTZ | — | Thời điểm kết thúc xử lý |
| `sender_last_read_at` | TIMESTAMPTZ | — | Lần cuối người gửi xem; dùng để đếm phản hồi chưa đọc |
| `created_at` | TIMESTAMPTZ | NOT NULL, DEFAULT CURRENT_TIMESTAMP | Thời điểm tạo bản ghi |
| `updated_at` | TIMESTAMPTZ | NOT NULL, DEFAULT CURRENT_TIMESTAMP | Thời điểm cập nhật gần nhất |

Ràng buộc và chỉ mục khác:

- CHECK `(feedback_type <> 'SERVICE_RATING' OR rating IS NOT NULL)`
- CHECK `(sender_role <> 'RESIDENT' OR household_id IS NOT NULL)`
- CHECK `(TRIM(BOTH FROM content) <> '')`
- CHECK `(rating >= 1 AND rating <= 5)`
- Index `idx_feedback_creator`: `(created_by, created_at DESC)`
- Index `idx_feedback_household`: `(household_id, created_at DESC)`
- Index `idx_feedback_status`: `(status, created_at DESC)`

**25. `feedback_response` – Phản hồi góp ý** (Không có entity; truy cập bằng SQL qua `support/Db.java` trong `FeedbackService`)

| Cột | Kiểu | Ràng buộc | Mô tả |
| --- | --- | --- | --- |
| `id` | BIGINT | PK, IDENTITY | Khóa chính tự tăng |
| `feedback_id` | BIGINT | NOT NULL, FK → `feedback` | Góp ý |
| `responder_id` | BIGINT | NOT NULL, FK → `app_user` | Tài khoản phản hồi |
| `content` | TEXT | NOT NULL | Nội dung phản hồi |
| `is_internal` | BOOLEAN | NOT NULL, DEFAULT false | Ghi chú nội bộ, không tính là phản hồi cho cư dân |
| `created_at` | TIMESTAMPTZ | NOT NULL, DEFAULT CURRENT_TIMESTAMP | Thời điểm tạo bản ghi |

Ràng buộc và chỉ mục khác:

- Index `idx_feedback_response`: `(feedback_id, created_at)`

**26. `repair_request` – Yêu cầu sửa chữa** (Không có entity; truy cập bằng SQL qua `support/Db.java` trong `RepairRequestService`)

| Cột | Kiểu | Ràng buộc | Mô tả |
| --- | --- | --- | --- |
| `id` | BIGINT | PK, IDENTITY | Khóa chính tự tăng |
| `code` | VARCHAR(40) | NOT NULL, UNIQUE | Mã yêu cầu |
| `created_by` | BIGINT | NOT NULL, FK → `app_user` | Tài khoản gửi |
| `household_id` | BIGINT | NOT NULL, FK → `household` | Hộ gửi yêu cầu |
| `resident_id` | BIGINT | FK → `resident` | Nhân khẩu của người gửi |
| `category` | VARCHAR(20) | NOT NULL, CHECK ∈ {ELECTRICITY, WATER, ELEVATOR, STRUCTURE, EQUIPMENT, OTHER} | Nhóm sự cố |
| `title` | VARCHAR(200) | NOT NULL | Tiêu đề |
| `description` | TEXT | NOT NULL | Mô tả sự cố |
| `location` | VARCHAR(200) | NOT NULL | Vị trí |
| `occurred_at` | TIMESTAMPTZ | — | Thời điểm xảy ra |
| `attachment_urls` | JSONB | NOT NULL, DEFAULT '[]' | Danh sách tệp đính kèm (JSON) |
| `status` | VARCHAR(20) | NOT NULL, DEFAULT 'NEW', CHECK ∈ {NEW, IN_PROGRESS, DONE, REJECTED} | Trạng thái xử lý |
| `resolved_at` | TIMESTAMPTZ | — | Thời điểm kết thúc xử lý |
| `created_at` | TIMESTAMPTZ | NOT NULL, DEFAULT CURRENT_TIMESTAMP | Thời điểm tạo bản ghi |
| `updated_at` | TIMESTAMPTZ | NOT NULL, DEFAULT CURRENT_TIMESTAMP | Thời điểm cập nhật gần nhất |

Ràng buộc và chỉ mục khác:

- CHECK `(TRIM(BOTH FROM description) <> '')`
- Index `idx_repair_creator`: `(created_by, created_at DESC)`
- Index `idx_repair_household`: `(household_id, created_at DESC)`
- Index `idx_repair_status`: `(status, created_at DESC)`

**27. `repair_request_history` – Lịch sử trạng thái yêu cầu sửa chữa** (Không có entity; truy cập bằng SQL qua `support/Db.java` trong `RepairRequestService`)

| Cột | Kiểu | Ràng buộc | Mô tả |
| --- | --- | --- | --- |
| `id` | BIGINT | PK, IDENTITY | Khóa chính tự tăng |
| `repair_request_id` | BIGINT | NOT NULL, FK → `repair_request` (ON DELETE CASCADE) | Yêu cầu sửa chữa |
| `from_status` | VARCHAR(20) | — | Trạng thái trước |
| `to_status` | VARCHAR(20) | NOT NULL | Trạng thái sau |
| `note` | VARCHAR(1000) | — | Ghi chú xử lý |
| `changed_by` | BIGINT | NOT NULL, FK → `app_user` | Tài khoản đổi trạng thái |
| `changed_at` | TIMESTAMPTZ | NOT NULL, DEFAULT CURRENT_TIMESTAMP | Thời điểm đổi |

Ràng buộc và chỉ mục khác:

- Index `idx_repair_history`: `(repair_request_id, changed_at)`

**28. `repair_attachment` – Ảnh đính kèm yêu cầu sửa chữa** (Không có entity; truy cập bằng SQL qua `support/Db.java` trong `RepairRequestService`)

| Cột | Kiểu | Ràng buộc | Mô tả |
| --- | --- | --- | --- |
| `id` | BIGINT | PK, IDENTITY | Khóa chính tự tăng |
| `repair_request_id` | BIGINT | FK → `repair_request` (ON DELETE CASCADE) | Yêu cầu sửa chữa (rỗng khi ảnh mới tải lên, chưa gắn yêu cầu) |
| `household_id` | BIGINT | NOT NULL, FK → `household` | Hộ của người tải |
| `uploaded_by` | BIGINT | NOT NULL, FK → `app_user` | Tài khoản tải lên |
| `file_name` | VARCHAR(200) | NOT NULL | Tên tệp |
| `content_type` | VARCHAR(50) | NOT NULL, CHECK ∈ {image/jpeg, image/png, image/webp} | Kiểu tệp |
| `size_bytes` | BIGINT | NOT NULL | Dung lượng (byte) |
| `content` | BYTEA | NOT NULL | Nội dung ảnh lưu trực tiếp trong CSDL |
| `created_at` | TIMESTAMPTZ | NOT NULL, DEFAULT CURRENT_TIMESTAMP | Thời điểm tạo bản ghi |

Ràng buộc và chỉ mục khác:

- CHECK `(size_bytes > 0)`
- Index `idx_repair_attachment_request`: `(repair_request_id)`
- Index `idx_repair_attachment_uploader`: `(uploaded_by, repair_request_id)`

#### G. Truy vết

**29. `report_access_log` – Nhật ký truy cập báo cáo, tra cứu** (Không có entity; truy cập bằng SQL qua `support/Db.java` trong `ReportAccessLogService`)

| Cột | Kiểu | Ràng buộc | Mô tả |
| --- | --- | --- | --- |
| `id` | BIGINT | PK, IDENTITY | Khóa chính tự tăng |
| `report_code` | VARCHAR(50) | NOT NULL | Mã báo cáo / chức năng tra cứu |
| `action` | VARCHAR(10) | NOT NULL, CHECK ∈ {VIEW, EXPORT} | Xem hay xuất file |
| `format` | VARCHAR(10) | CHECK ∈ {XLSX, PDF, DOCX} | Định dạng xuất |
| `detail_level` | VARCHAR(10) | CHECK ∈ {SUMMARY, PERSONAL} | Mức chi tiết: tổng hợp hay cá nhân |
| `params` | JSONB | NOT NULL, DEFAULT '{}' | Tham số truy vấn (JSON) |
| `row_count` | INTEGER | NOT NULL, DEFAULT 0 | Số dòng trả về |
| `purpose` | VARCHAR(255) | — | Mục đích truy cập |
| `request_reference` | VARCHAR(100) | — | Số văn bản yêu cầu |
| `accessed_by` | BIGINT | NOT NULL, FK → `app_user` | Tài khoản truy cập |
| `accessed_at` | TIMESTAMPTZ | NOT NULL, DEFAULT CURRENT_TIMESTAMP | Thời điểm truy cập |

Ràng buộc và chỉ mục khác:

- Index `idx_access_log_personal`: `(accessed_at DESC) WHERE ((detail_level) = 'PERSONAL')`
- Index `idx_access_log_user`: `(accessed_by, accessed_at DESC)`

### 7.4 Ràng buộc toàn vẹn & quy tắc dữ liệu quan trọng

1. **Một căn hộ – tối đa một hộ:** `HouseholdService` từ chối tạo hoặc chuyển hộ vào căn hộ đã có hộ (`existsByApartment_Id`). Hộ không bị xóa mà chuyển sang `INACTIVE`.
2. **Chủ hộ:** chỉ mục duy nhất một phần `uq_resident_household_head` bảo đảm mỗi hộ có tối đa một chủ hộ chưa bị xóa mềm; khi chủ hộ rời hộ, service buộc chỉ định chủ hộ mới (`HEAD_REQUIRED`).
3. **Định danh nhân khẩu:** `uq_resident_identity` bảo đảm số CCCD/CMND không trùng trong các nhân khẩu chưa xóa.
4. **Lịch sử biến động:** ứng dụng chỉ thêm dòng vào `resident_movement`, không có API sửa hay xóa. Lược đồ V1 **không** có trigger chặn `UPDATE` / `DELETE` trên bảng này, nên tính "chỉ ghi thêm" được bảo đảm ở tầng ứng dụng.
5. **Đề nghị của cư dân:** các `CHECK` `ck_rr_*` bảo đảm trạng thái `PENDING` tương đương chưa có `decided_at`; từ chối phải có lý do; kết quả (`result_*`) chỉ có khi đã duyệt; mỗi nhân khẩu chỉ có một đề nghị `PENDING` cho mỗi loại (các chỉ mục `uq_rr_pending_*`).
6. **Không sinh trùng khoản phải thu:** `UNIQUE (household_id, fee_category_id, billing_period_id)` trên `receivable`; khi lập danh sách, kỳ thu được khóa bằng `PESSIMISTIC_WRITE`.
7. **Thu tiền:** các khoản phải thu được khóa trước khi cập nhật; cột `version` phát hiện dữ liệu đã bị người khác thay đổi (`VERSION_CONFLICT`); `payment_receipt_detail.amount_paid > 0`.
8. **Thu hộ:** `UNIQUE (billing_period_id, household_id, service_type)` trên `utility_charge`; mỗi khoản thu hộ gắn với đúng một khoản phải thu (`receivable_id` duy nhất).
9. **Thông báo:** mỗi kỳ chỉ có một đợt thông báo thu phí (`uq_notif_batch_fee_period`); mỗi hộ nhận tối đa một thông báo trong một đợt (`uq_batch_household`).
10. **Gửi xe:** một biển số chỉ có một đăng ký đang chờ hoặc đang gửi (`uq_vehicle_plate_live`); một chỗ để xe chỉ xếp cho một xe đang gửi (`uq_vehicle_slot_active`).
11. **Góp ý:** nội dung góp ý không sửa được sau khi gửi (trigger `feedback_immutable` do `ReportingSchemaInitializer` tạo trên PostgreSQL); mỗi tài khoản gửi tối đa 10 góp ý mỗi ngày theo mặc định (`bluemoon.feedback.limit-per-day`).
12. **Xóa dữ liệu:** hầu hết khóa ngoại là `ON DELETE RESTRICT`; chỉ `user_role`, `payment_receipt_detail`, `utility_rate_tier`, `repair_request_history`, `repair_attachment` xóa theo bản ghi cha (`CASCADE`).

---

## 8. THIẾT KẾ GIAO DIỆN

### 8.1 Danh sách màn hình

`frontend/src/App.jsx` khai báo **48 route** (kể cả trang chủ) dùng **41 trang** trong `frontend/src/pages/`. Một số trang phục vụ cả cư dân lẫn người quản lý qua prop `management`.

| Mã MH | Màn hình | Route | Tệp mã nguồn | Vai trò |
| --- | --- | --- | --- | --- |
| **SC-01** | Đăng nhập | `/dang-nhap` | `LoginPage.jsx` | Chưa đăng nhập |
| **SC-02** | Trang chủ (dashboard theo vai trò) | `/` | `HomePage.jsx`, `dashboards/*Dashboard.jsx` | Tất cả |
| **SC-03** | Hồ sơ cá nhân, đổi mật khẩu | `/ho-so` | `ProfilePage.jsx` | Tất cả |
| **SC-04** | Tài khoản & phân quyền | `/tai-khoan` | `UsersPage.jsx` | BQT |
| **SC-05** | Danh mục căn hộ | `/can-ho` | `ApartmentsPage.jsx` | BQT, Kế toán |
| **SC-06** | Danh sách hộ gia đình | `/ho-gia-dinh` | `HouseholdsPage.jsx` | BQT, Kế toán |
| **SC-07** | Chi tiết hộ gia đình | `/ho-gia-dinh/:id` | `HouseholdDetailPage.jsx` | BQT, Kế toán |
| **SC-08** | Danh sách nhân khẩu | `/nhan-khau` | `ResidentsPage.jsx` | BQT, Kế toán |
| **SC-09** | Chi tiết nhân khẩu, biến động | `/nhan-khau/:id` | `ResidentDetailPage.jsx` | BQT, Kế toán |
| **SC-10** | Tìm kiếm nhanh | `/tim-kiem` | `SearchPage.jsx` | BQT, Kế toán |
| **SC-11** | Duyệt đề nghị | `/duyet-de-nghi`, `/duyet-de-nghi/:id` | `ResidentRequestsPage.jsx`, `ResidentRequestDetailPage.jsx` (`management`) | BQT |
| **SC-12** | Hộ của tôi | `/ho-cua-toi` | `MyHouseholdPage.jsx` | Cư dân |
| **SC-13** | Đề nghị của tôi | `/de-nghi`, `/de-nghi/:id` | `ResidentRequestsPage.jsx`, `ResidentRequestDetailPage.jsx` | Cư dân |
| **SC-14** | Tra cứu cư trú | `/tra-cuu-cu-tru` | `AuthorityLookupPage.jsx` | CQCN |
| **SC-15** | Hồ sơ hộ (chỉ đọc) | `/tra-cuu-cu-tru/ho/:id` | `AuthorityHouseholdPage.jsx` | CQCN |
| **SC-16** | Hồ sơ nhân khẩu (chỉ đọc) | `/tra-cuu-cu-tru/nhan-khau/:id` | `AuthorityResidentPage.jsx` | CQCN |
| **SC-17** | Danh mục khoản thu | `/khoan-thu` | `FeesPage.jsx` | BQT, Kế toán |
| **SC-18** | Danh sách kỳ thu | `/ky-thu` | `PeriodsPage.jsx` | BQT, Kế toán |
| **SC-19** | Chi tiết kỳ thu, lập danh sách phải thu, thông báo của kỳ | `/ky-thu/:id` | `PeriodDetailPage.jsx` | BQT, Kế toán |
| **SC-20** | Thu hộ điện, nước, internet, gửi xe | `/thu-ho` | `UtilityChargesPage.jsx` | BQT, Kế toán |
| **SC-21** | Thu tiền mặt | `/thu-tien` | `CashPaymentPage.jsx` | BQT, Kế toán |
| **SC-22** | Danh sách phiếu thu | `/phieu-thu` | `ReceiptsPage.jsx` | BQT, Kế toán |
| **SC-23** | Chi tiết phiếu thu | `/phieu-thu/:id` | `ReceiptDetailPage.jsx` | BQT, Kế toán |
| **SC-24** | Theo dõi công nợ | `/cong-no` | `DebtTrackingPage.jsx` | BQT, Kế toán |
| **SC-25** | Tài khoản ngân hàng nhận tiền | `/tai-khoan-ngan-hang` | `BankConfigPage.jsx` | BQT (sửa), Kế toán (xem) |
| **SC-26** | Công nợ & nộp phí của hộ | `/cong-no-cua-toi` | `MyFinancePage.jsx` | Cư dân |
| **SC-27** | Chuyển khoản & mã QR | `/chuyen-khoan` | `PaymentInfoPage.jsx` | Cư dân |
| **SC-28** | Danh sách đợt vận động | `/van-dong` | `DonationCampaignsPage.jsx` | BQT, Kế toán, Cư dân |
| **SC-29** | Chi tiết đợt vận động, đóng góp | `/van-dong/:id` | `DonationCampaignDetailPage.jsx` | BQT, Kế toán, Cư dân |
| **SC-30** | Thống kê đợt vận động, biên bản giao nhận | `/van-dong/:id/thong-ke` | `DonationStatisticsPage.jsx` | BQT, Kế toán |
| **SC-31** | Thông báo đã gửi, soạn thông báo chung | `/thong-bao-da-gui` | `NotificationsPage.jsx` | BQT, Kế toán |
| **SC-32** | Chi tiết đợt gửi thông báo | `/thong-bao-da-gui/:id` | `NotificationBatchDetailPage.jsx` | BQT, Kế toán |
| **SC-33** | Thông báo của tôi | `/thong-bao` | `MyNotificationsPage.jsx` | Cư dân |
| **SC-34** | Góp ý & đánh giá | `/gop-y`, `/gop-y/:id` | `FeedbackPage.jsx`, `FeedbackDetailPage.jsx` | Cư dân |
| **SC-35** | Quản lý góp ý & đánh giá | `/quan-ly-gop-y`, `/quan-ly-gop-y/:id` | `FeedbackPage.jsx`, `FeedbackDetailPage.jsx` (`management`) | BQT |
| **SC-36** | Yêu cầu sửa chữa của hộ | `/sua-chua`, `/sua-chua/:id` | `RepairRequestsPage.jsx`, `RepairRequestDetailPage.jsx` | Cư dân |
| **SC-37** | Quản lý yêu cầu sửa chữa | `/quan-ly-sua-chua`, `/quan-ly-sua-chua/:id` | `RepairRequestsPage.jsx`, `RepairRequestDetailPage.jsx` (`management`) | BQT, Kế toán |
| **SC-38** | Gửi xe của hộ | `/gui-xe` | `VehiclesPage.jsx` | Cư dân |
| **SC-39** | Quản lý đăng ký gửi xe | `/quan-ly-gui-xe` | `VehiclesPage.jsx` (`management`) | BQT, Kế toán |
| **SC-40** | Tổng quan thu phí | `/tong-quan-thu-phi` | `FeeDashboardPage.jsx` | BQT, Kế toán |
| **SC-41** | Báo cáo thu phí | `/bao-cao-thu-phi` | `FeeReportPage.jsx` | BQT, Kế toán |
| **SC-42** | Báo cáo dân cư (cư trú, biến động, PCCC) | `/bao-cao-cu-tru` | `ResidenceReportPage.jsx` | CQCN, BQT |

Đường dẫn không khớp route nào được chuyển về `/` (đã đăng nhập) hoặc `/dang-nhap` (chưa đăng nhập).

### 8.2 Quy ước giao diện chung

* **Bố cục (`Layout.jsx`):** sidebar bên trái hiển thị menu theo vai trò, thanh trên và vùng nội dung. Menu lấy từ `components/navigation.js`: mục "Trang chủ" đứng riêng, các mục còn lại chia nhóm có thể thu gọn (trạng thái thu gọn lưu trong `localStorage`); nhóm "CÁ NHÂN" (Hồ sơ cá nhân, Đăng xuất) luôn ở cuối. Tài khoản nhiều vai trò được gộp menu của các vai trò, không lặp mục.

  | Vai trò | Nhóm menu |
  | --- | --- |
  | BQT | Quản lý dân cư · Quản lý tài chính · Tương tác cư dân · Quản trị hệ thống |
  | Kế toán | Tra cứu thông tin · Quản lý khoản thu · Quản lý thanh toán · Công nợ & báo cáo · Tương tác cư dân |
  | Cư dân | Thông tin cư dân · Tài chính & thanh toán · Tương tác & thông tin |
  | Cơ quan chức năng | Tra cứu dân cư · Quản lý cư trú · Báo cáo & thống kê |

* **Điều hướng sau đăng nhập (`homeForRoles`):** tài khoản có ít nhất một trong bốn vai trò được đưa về `/` (trang chủ hiển thị dashboard của vai trò); tài khoản chưa có vai trò về `/ho-so`.
* **Buộc đổi mật khẩu:** khi `mustChangePassword = true`, mọi route đều chuyển về `/ho-so`.
* **Phiên hết hạn:** khi API trả 401 cho token đang dùng, `http.js` phát sự kiện để `AuthContext` đăng xuất và đưa người dùng về trang đăng nhập.
* **Giao diện sáng / tối:** `ThemeToggle`, biến màu trong `theme.css`; lựa chọn lưu trong `localStorage` (`bluemoon_theme`) và được áp dụng sớm bởi `public/theme-init.js`.
* **Phân trang:** danh sách dùng component `Pagination`, dữ liệu phân trang từ backend.
* **Định dạng:** ngày giờ, số và diện tích hiển thị theo `vi-VN` (`utils/format.js`, `utils/finance.js`).
* **Thành phần dùng chung (`UI.jsx`):** `Modal`, `Confirm`, `Alert`, `StatusBadge`, `PillStatus`, `PageHeader`, `EmptyState`, `LoadState`, `PageError`, `Panel`.
* **Xuất tệp:** component `ExportButtons` gọi các endpoint `/export` và tải tệp về máy.

Ảnh chụp màn hình thực tế của các chức năng Sprint 2 (desktop và điện thoại) nằm trong [`ux-ui_design/sprint2/screens/`](ux-ui_design/sprint2/screens/); báo cáo thiết kế và các điểm giao diện cần sửa xem [`ux-ui_design/sprint2/README.md`](ux-ui_design/sprint2/README.md).

### 8.3 Đặc tả các màn hình chức năng chính

#### Nhóm tài khoản và trang chủ (SC-01 – SC-04)

* **Đăng nhập:** nhập tên đăng nhập, mật khẩu; gọi `POST /auth/login`, lưu token vào `sessionStorage`, gọi `GET /me` rồi mở trang chủ. Sai thông tin hoặc tài khoản bị khóa đều hiện cùng một thông báo lỗi.
* **Trang chủ:** mỗi vai trò có một dashboard riêng (`ManagerDashboard`, `AccountantDashboard`, `ResidentDashboard`, `AuthorityDashboard`).

  ![Dashboard Ban quản trị](ux-ui_design/sprint2/screens/bqt__01-dashboard.png)

  *Hình 8.1 – Trang chủ của Ban quản trị. Các vai trò khác: [Kế toán](ux-ui_design/sprint2/screens/ketoan__01-dashboard.png), [Cư dân](ux-ui_design/sprint2/screens/cudan__01-dashboard.png), [Cơ quan chức năng](ux-ui_design/sprint2/screens/coquan__01-dashboard.png)*

* **Hồ sơ cá nhân:** xem và sửa họ tên, email, số điện thoại (`PUT /me`); đổi mật khẩu (`PATCH /me/password`: mật khẩu cũ, mật khẩu mới 8 – 128 ký tự, xác nhận).
* **Tài khoản & phân quyền:** danh sách tài khoản có lọc; tạo tài khoản, đổi vai trò, khóa / mở khóa, đặt lại mật khẩu (hệ thống trả mật khẩu tạm để BQT chuyển cho người dùng).

#### Nhóm cư trú (SC-05 – SC-16)

* **Căn hộ:** danh sách có tìm kiếm; BQT thêm, sửa số căn hộ, tầng, diện tích; Kế toán chỉ xem.
* **Hộ gia đình:** danh sách có lọc trạng thái và tìm kiếm; tạo hộ bằng cách chọn căn hộ từ danh mục và khai báo chủ hộ. Trang chi tiết hiển thị căn hộ, chủ hộ, danh sách nhân khẩu; BQT đổi chủ hộ, ngừng / kích hoạt lại hộ, thêm nhân khẩu.
* **Nhân khẩu:** danh sách toàn chung cư có lọc theo tình trạng cư trú; trang chi tiết hiển thị hồ sơ và lịch sử biến động; BQT sửa, xóa mềm, ghi nhận biến động (`MovementPanel`).
* **Tìm kiếm nhanh:** một ô tìm kiếm cho hộ và nhân khẩu, hỗ trợ gõ không dấu; kết quả dẫn tới trang chi tiết.
* **Hộ của tôi / Đề nghị của tôi:** cư dân xem căn hộ và thành viên của hộ, gửi đề nghị cập nhật hồ sơ, tạm vắng, tạm trú; theo dõi và hủy đề nghị đang chờ.
* **Duyệt đề nghị:** BQT xem hàng đợi (sidebar có số đề nghị đang chờ), đối chiếu dữ liệu trước / sau, duyệt hoặc từ chối kèm lý do.
* **Tra cứu cư trú (cơ quan chức năng):** tra theo CCCD, mã hộ, số căn hộ hoặc họ tên; mở hồ sơ hộ, nhân khẩu ở chế độ chỉ đọc.

  ![Tra cứu cư trú](ux-ui_design/sprint2/screens/coquan__US07-tra-cuu-ket-qua.png)

  *Hình 8.2 – Kết quả tra cứu cư trú. Xem thêm [hồ sơ hộ](ux-ui_design/sprint2/screens/coquan__US07-ho-chi-tiet.png), [hồ sơ nhân khẩu](ux-ui_design/sprint2/screens/coquan__US07-nhan-khau-chi-tiet.png)*

#### Nhóm thu phí và công nợ (SC-17 – SC-27)

* **Danh mục khoản thu:** tạo, sửa, bật / tắt khoản thu; tính thử phí cho một hộ (`FeePreview`).
* **Kỳ thu:** danh sách kỳ, tạo / sửa / xóa kỳ chưa lập danh sách. Trang chi tiết: chạy thử và lập danh sách khoản phải thu, xem các khoản phải thu, gửi thông báo thu phí và nhắc nợ (`PeriodNotifications`); BQT đóng / mở lại kỳ.

  ![Chi tiết kỳ thu](ux-ui_design/sprint2/screens/ketoan__US24-25-ky-thu-chi-tiet.png)

  *Hình 8.3 – Chi tiết kỳ thu với khối thông báo tới cư dân*

* **Thu hộ:** chọn kỳ và dịch vụ, nhập chỉ số / số lượng / số tiền theo hộ, nhập từ tệp Excel, lập phí gửi xe từ xe đang gửi; BQT cấu hình đơn giá. Ảnh: [bảng thu hộ](ux-ui_design/sprint2/screens/bqt__US29-thu-ho.png), [cấu hình đơn giá](ux-ui_design/sprint2/screens/bqt__US29-cau-hinh-thu-ho-modal.png).
* **Thu tiền mặt, phiếu thu:** chọn hộ, chọn khoản còn nợ, nhập số tiền; sau khi lưu mở phiếu thu. Ảnh: [thu tiền mặt](ux-ui_design/sprint2/screens/ketoan__US15-thu-tien-mat.png), [danh sách phiếu thu](ux-ui_design/sprint2/screens/ketoan__US15-phieu-thu.png), [chi tiết phiếu thu](ux-ui_design/sprint2/screens/ketoan__US15-phieu-thu-chi-tiet.png).
* **Theo dõi công nợ:** bảng công nợ theo kỳ, lọc theo trạng thái nộp; xem chi tiết công nợ của một hộ. Ảnh: [công nợ](ux-ui_design/sprint2/screens/bqt__US16-cong-no.png).
* **Tài khoản ngân hàng:** BQT cấu hình ngân hàng, số tài khoản, chủ tài khoản, ảnh QR, mẫu cú pháp; Kế toán chỉ xem. Ảnh: [cấu hình](ux-ui_design/sprint2/screens/bqt__US21-tai-khoan-ngan-hang.png).
* **Công nợ của tôi, Chuyển khoản & mã QR:** cư dân xem khoản phải nộp, lịch sử nộp, thông tin chuyển khoản và mã QR tĩnh kèm cú pháp. Ảnh: [công nợ của tôi](ux-ui_design/sprint2/screens/cudan__US17-cong-no-cua-toi.png), [chuyển khoản QR](ux-ui_design/sprint2/screens/cudan__US21-chuyen-khoan-qr.png).

#### Nhóm đóng góp và gửi xe (SC-28 – SC-30, SC-38, SC-39)

* **Đợt vận động:** BQT tạo, sửa, đóng / mở đợt; BQT và Kế toán ghi nhận đóng góp; cư dân xem đợt vận động và đóng góp của hộ mình. Ảnh: [danh sách](ux-ui_design/sprint2/screens/bqt__US18-van-dong.png), [chi tiết](ux-ui_design/sprint2/screens/bqt__US18-van-dong-chi-tiet.png).
* **Thống kê đợt vận động:** số liệu theo đợt, xuất tệp; BQT lập, hủy biên bản giao nhận. Ảnh: [thống kê](ux-ui_design/sprint2/screens/bqt__US36-thong-ke-van-dong.png).
* **Gửi xe:** cư dân đăng ký xe, xem trạng thái và chỗ để xe, hủy đăng ký; BQT và Kế toán duyệt, từ chối, xếp chỗ.

#### Nhóm thông báo, góp ý, sửa chữa (SC-31 – SC-37)

* **Thông báo đã gửi:** lịch sử các đợt gửi, chi tiết từng hộ nhận, gửi lại phần lỗi; BQT soạn thông báo chung (`BroadcastForm`) tới một hộ, nhóm hộ, theo tầng hoặc toàn bộ. Ảnh: [danh sách](ux-ui_design/sprint2/screens/bqt__US26-thong-bao-da-gui.png), [chi tiết đợt gửi](ux-ui_design/sprint2/screens/bqt__US26-thong-bao-chi-tiet.png).
* **Thông báo của tôi:** cư dân xem thông báo của hộ, lọc, đánh dấu đã đọc (sidebar có số thông báo chưa đọc). Ảnh: [thông báo](ux-ui_design/sprint2/screens/cudan__US27-thong-bao.png).
* **Góp ý & đánh giá:** cư dân gửi góp ý, khiếu nại hoặc đánh giá dịch vụ và xem phản hồi; BQT xem toàn bộ, phản hồi, đổi trạng thái. Ảnh: [cư dân](ux-ui_design/sprint2/screens/cudan__US33-gop-y.png), [BQT](ux-ui_design/sprint2/screens/bqt__US33-quan-ly-gop-y.png).
* **Yêu cầu sửa chữa:** cư dân gửi yêu cầu kèm ảnh và theo dõi tiến độ; BQT và Kế toán tiếp nhận, cập nhật trạng thái.

#### Nhóm báo cáo (SC-40 – SC-42)

* **Tổng quan thu phí:** số đã thu, còn thiếu, tỷ lệ hoàn thành, thống kê theo tháng / năm, các hộ nợ nhiều nhất.

  ![Tổng quan thu phí](ux-ui_design/sprint2/screens/bqt__US34-tong-quan-thu-phi.png)

  *Hình 8.4 – Tổng quan thu phí*

* **Báo cáo thu phí:** chọn loại báo cáo (`FEE_SUMMARY`, `HOUSEHOLD_DETAIL`, `RECEIPT_LIST`, `DEBT_LIST`) và khoảng thời gian; xem kết quả, xuất XLSX / PDF. Ảnh: [điều kiện](ux-ui_design/sprint2/screens/bqt__US35-bao-cao-thu-phi.png), [kết quả](ux-ui_design/sprint2/screens/bqt__US35-bao-cao-thu-phi-ket-qua.png).
* **Báo cáo dân cư:** báo cáo cư trú, biến động, PCCC theo hộ hoặc theo tầng; xuất XLSX / PDF. Mức chi tiết cá nhân yêu cầu nêu mục đích và số văn bản. Ảnh: [BQT](ux-ui_design/sprint2/screens/bqt__US37-bao-cao-dan-cu.png), [cơ quan chức năng](ux-ui_design/sprint2/screens/coquan__US37-bao-cao-dan-cu.png).

---

## 9. ACTIVITY DIAGRAM

Chương này gồm **40 sơ đồ hoạt động** (9.1 – 9.39, trong đó 9.10 tách thành 9.10a và 9.10b), bao quát các luồng nghiệp vụ của cả hai sprint. Nguồn gốc của toàn bộ sơ đồ là tệp [UML/05_Activity/ActivityDiagram_DayDu.md](UML/05_Activity/ActivityDiagram_DayDu.md); ảnh PNG nằm trong [UML/05_Activity/png/](UML/05_Activity/png/).

* Các sơ đồ 9.1 – 9.19 (tài khoản, cư trú, đề nghị, khoản thu, kỳ thu) được nhúng dạng Mermaid ngay trong tài liệu.
* Các sơ đồ 9.20 – 9.39 (căn hộ, thu tiền, công nợ, đóng góp, thu hộ, thông báo, góp ý, báo cáo, tự động lập kỳ thu, sửa chữa, gửi xe) được trình bày bằng mô tả và ảnh PNG; mã Mermaid xem trong tệp nguồn.
* Quy ước màu: xanh dương = người dùng, xanh lá = Frontend, vàng = Backend, đỏ = lỗi hoặc kết thúc bất thường.
* Đường dẫn API trong sơ đồ không ghi tiền tố `/api/v1`.

### Danh mục sơ đồ hoạt động

| Mã | Luồng | Trong tài liệu này | Ảnh PNG |
| --- | --- | --- | --- |
| [9.1](#91-đăng-nhập-và-khởi-tạo-phiên) | Đăng nhập và khởi tạo phiên | Sơ đồ Mermaid | [9.1.png](UML/05_Activity/png/9.1.png) |
| [9.2](#92-xác-thực-jwt-và-phân-quyền-cho-mỗi-request) | Xác thực JWT và phân quyền cho mỗi request | Sơ đồ Mermaid | [9.2.png](UML/05_Activity/png/9.2.png) |
| [9.3](#93-tạo-tài-khoản-người-dùng) | Tạo tài khoản người dùng | Sơ đồ Mermaid | [9.3.png](UML/05_Activity/png/9.3.png) |
| [9.4](#94-quản-trị-tài-khoản-đổi-vai-trò-khóa--mở-khóa-đặt-lại-mật-khẩu) | Quản trị tài khoản: đổi vai trò, khóa / mở khóa, đặt lại mật khẩu | Sơ đồ Mermaid | [9.4.png](UML/05_Activity/png/9.4.png) |
| [9.5](#95-đổi-mật-khẩu) | Đổi mật khẩu | Sơ đồ Mermaid | [9.5.png](UML/05_Activity/png/9.5.png) |
| [9.6](#96-tạo-hộ-gia-đình-kèm-chủ-hộ) | Tạo hộ gia đình kèm chủ hộ | Sơ đồ Mermaid | [9.6.png](UML/05_Activity/png/9.6.png) |
| [9.7](#97-đổi-chủ-hộ) | Đổi chủ hộ | Sơ đồ Mermaid | [9.7.png](UML/05_Activity/png/9.7.png) |
| [9.8](#98-thêm-nhân-khẩu-vào-hộ) | Thêm nhân khẩu vào hộ | Sơ đồ Mermaid | [9.8.png](UML/05_Activity/png/9.8.png) |
| [9.9](#99-xóa-nhân-khẩu-xóa-mềm) | Xóa nhân khẩu (xóa mềm) | Sơ đồ Mermaid | [9.9.png](UML/05_Activity/png/9.9.png) |
| [9.10a](#910a-ghi-nhận-biến-động-nhân-khẩu--phần-1-kiểm-tra-hợp-lệ) | Ghi nhận biến động nhân khẩu — phần 1: kiểm tra hợp lệ | Sơ đồ Mermaid | [9.10a.png](UML/05_Activity/png/9.10a.png) |
| [9.10b](#910b-ghi-nhận-biến-động-nhân-khẩu--phần-2-xử-lý-chủ-hộ-và-ghi-dữ-liệu) | Ghi nhận biến động nhân khẩu — phần 2: xử lý chủ hộ và ghi dữ liệu | Sơ đồ Mermaid | [9.10b.png](UML/05_Activity/png/9.10b.png) |
| [9.11](#911-tìm-kiếm-nhanh-hộ-gia-đình-và-nhân-khẩu) | Tìm kiếm nhanh hộ gia đình và nhân khẩu | Sơ đồ Mermaid | [9.11.png](UML/05_Activity/png/9.11.png) |
| [9.12](#912-cư-dân-gửi-đề-nghị-cập-nhật-hồ-sơ-tạm-vắng-tạm-trú) | Cư dân gửi đề nghị (cập nhật hồ sơ, tạm vắng, tạm trú) | Sơ đồ Mermaid | [9.12.png](UML/05_Activity/png/9.12.png) |
| [9.13](#913-ban-quản-trị-duyệt-đề-nghị) | Ban quản trị duyệt đề nghị | Sơ đồ Mermaid | [9.13.png](UML/05_Activity/png/9.13.png) |
| [9.14](#914-từ-chối-đề-nghị-bqt-và-hủy-đề-nghị-cư-dân) | Từ chối đề nghị (BQT) và hủy đề nghị (cư dân) | Sơ đồ Mermaid | [9.14.png](UML/05_Activity/png/9.14.png) |
| [9.15](#915-tạo-và-cập-nhật-khoản-thu) | Tạo và cập nhật khoản thu | Sơ đồ Mermaid | [9.15.png](UML/05_Activity/png/9.15.png) |
| [9.16](#916-tính-thử-phí-cho-một-hộ) | Tính thử phí cho một hộ | Sơ đồ Mermaid | [9.16.png](UML/05_Activity/png/9.16.png) |
| [9.17](#917-quản-lý-kỳ-thu-tạo-sửa-xóa) | Quản lý kỳ thu: tạo, sửa, xóa | Sơ đồ Mermaid | [9.17.png](UML/05_Activity/png/9.17.png) |
| [9.18](#918-lập-danh-sách-khoản-phải-thu-cho-kỳ-thu) | Lập danh sách khoản phải thu cho kỳ thu | Sơ đồ Mermaid | [9.18.png](UML/05_Activity/png/9.18.png) |
| [9.19](#919-đóng-sổ-và-mở-lại-kỳ-thu) | Đóng sổ và mở lại kỳ thu | Sơ đồ Mermaid | [9.19.png](UML/05_Activity/png/9.19.png) |
| [9.20](#920-quản-lý-danh-mục-căn-hộ-us-38) | Quản lý danh mục căn hộ (US-38) | Mô tả + ảnh | [9.20.png](UML/05_Activity/png/9.20.png) |
| [9.21](#921-thu-tiền-mặt-và-lập-phiếu-thu-us-15) | Thu tiền mặt và lập phiếu thu (US-15) | Mô tả + ảnh | [9.21.png](UML/05_Activity/png/9.21.png) |
| [9.22](#922-theo-dõi-công-nợ-theo-kỳ-thu-us-16) | Theo dõi công nợ theo kỳ thu (US-16) | Mô tả + ảnh | [9.22.png](UML/05_Activity/png/9.22.png) |
| [9.23](#923-cư-dân-xem-công-nợ-và-lịch-sử-thanh-toán-us-17) | Cư dân xem công nợ và lịch sử thanh toán (US-17) | Mô tả + ảnh | [9.23.png](UML/05_Activity/png/9.23.png) |
| [9.24](#924-cấu-hình-tài-khoản-nhận-tiền-và-xem-thông-tin-chuyển-khoản--qr-us-21) | Cấu hình tài khoản nhận tiền và xem thông tin chuyển khoản / QR (US-21) | Mô tả + ảnh | [9.24.png](UML/05_Activity/png/9.24.png) |
| [9.25](#925-đợt-vận-động-và-ghi-nhận-đóng-góp-us-18) | Đợt vận động và ghi nhận đóng góp (US-18) | Mô tả + ảnh | [9.25.png](UML/05_Activity/png/9.25.png) |
| [9.26](#926-thống-kê-đóng-góp-và-lập-biên-bản-bàn-giao-us-36) | Thống kê đóng góp và lập biên bản bàn giao (US-36) | Mô tả + ảnh | [9.26.png](UML/05_Activity/png/9.26.png) |
| [9.27](#927-cấu-hình-đơn-giá-và-nhập-khoản-thu-hộ-điện-nước-internet-us-29) | Cấu hình đơn giá và nhập khoản thu hộ điện, nước, internet (US-29) | Mô tả + ảnh | [9.27.png](UML/05_Activity/png/9.27.png) |
| [9.28](#928-gửi-thông-báo-thu-phí-cho-một-kỳ-us-24) | Gửi thông báo thu phí cho một kỳ (US-24) | Mô tả + ảnh | [9.28.png](UML/05_Activity/png/9.28.png) |
| [9.29](#929-nhắc-nợ-và-gửi-lại-thông-báo-lỗi-us-25) | Nhắc nợ và gửi lại thông báo lỗi (US-25) | Mô tả + ảnh | [9.29.png](UML/05_Activity/png/9.29.png) |
| [9.30](#930-gửi-thông-báo-chung-us-26) | Gửi thông báo chung (US-26) | Mô tả + ảnh | [9.30.png](UML/05_Activity/png/9.30.png) |
| [9.31](#931-cư-dân-xem-thông-báo-us-27) | Cư dân xem thông báo (US-27) | Mô tả + ảnh | [9.31.png](UML/05_Activity/png/9.31.png) |
| [9.32](#932-cư-dân-gửi-góp-ý--phản-ánh-us-33) | Cư dân gửi góp ý / phản ánh (US-33) | Mô tả + ảnh | [9.32.png](UML/05_Activity/png/9.32.png) |
| [9.33](#933-ban-quản-trị-xử-lý-góp-ý) | Ban quản trị xử lý góp ý | Mô tả + ảnh | [9.33.png](UML/05_Activity/png/9.33.png) |
| [9.34](#934-tổng-quan-và-báo-cáo-thu-phí-us-34-us-35) | Tổng quan và báo cáo thu phí (US-34, US-35) | Mô tả + ảnh | [9.34.png](UML/05_Activity/png/9.34.png) |
| [9.35](#935-cơ-quan-chức-năng-tra-cứu-xác-thực-cư-trú-us-07) | Cơ quan chức năng tra cứu xác thực cư trú (US-07) | Mô tả + ảnh | [9.35.png](UML/05_Activity/png/9.35.png) |
| [9.36](#936-báo-cáo-cư-trú-biến-động-và-phòng-cháy-chữa-cháy-us-37) | Báo cáo cư trú, biến động và phòng cháy chữa cháy (US-37) | Mô tả + ảnh | [9.36.png](UML/05_Activity/png/9.36.png) |
| [9.37](#937-tự-động-lập-kỳ-thu-và-danh-sách-phải-thu-hằng-tháng) | Tự động lập kỳ thu và danh sách phải thu hằng tháng | Mô tả + ảnh | [9.37.png](UML/05_Activity/png/9.37.png) |
| [9.38](#938-yêu-cầu-sửa-chữa-us-31-us-32) | Yêu cầu sửa chữa (US-31, US-32) | Mô tả + ảnh | [9.38.png](UML/05_Activity/png/9.38.png) |
| [9.39](#939-đăng-ký-gửi-xe-us-30-us-28) | Đăng ký gửi xe (US-30, US-28) | Mô tả + ảnh | [9.39.png](UML/05_Activity/png/9.39.png) |

### 9.1 Đăng nhập và khởi tạo phiên

*Mã nguồn:* LoginPage.jsx · AuthContext.login() · AuthController.login() · AuthService.login() · JwtService.generateToken() · UserService.getMe()

Ba trường hợp sai (không có user, tài khoản bị khóa, sai mật khẩu) đều trả cùng một lỗi INVALID_CREDENTIALS để không lộ thông tin tài khoản. Token chỉ nằm trong sessionStorage của trình duyệt, backend không lưu phiên (STATELESS).

```mermaid
flowchart TD
    S((" ")):::start --> A1["Người dùng nhập tên đăng nhập, mật khẩu<br/>và bấm Đăng nhập"]:::user
    A1 --> D1{"Đã nhập đủ<br/>cả hai trường?"}
    D1 -- "Thiếu" --> X1("LoginPage báo thiếu thông tin<br/>(không gọi API)"):::err
    D1 -- "Đủ" --> A2["AuthContext.login gọi<br/>POST /auth/login (không kèm token)"]:::fe
    A2 --> D2{"LoginRequest<br/>qua được @Valid?"}
    D2 -- "Không" --> X2("400 VALIDATION_ERROR"):::err
    D2 -- "Có" --> A3["AuthService tìm user theo username<br/>(không phân biệt hoa thường)"]:::be
    A3 --> D3{"Tìm thấy user?"}
    D3 -- "Không" --> X3("401 INVALID_CREDENTIALS<br/>Sai tài khoản hoặc mật khẩu"):::err
    D3 -- "Có" --> D4{"Tài khoản<br/>đang active?"}
    D4 -- "Không" --> X3
    D4 -- "Có" --> D5{"BCrypt khớp<br/>mật khẩu?"}
    D5 -- "Không" --> X3
    D5 -- "Có" --> A4["Ghi lastLoginAt = thời điểm hiện tại"]:::be
    A4 --> A5["JwtService.generateToken:<br/>sub = username, userId, roles, iat, exp = iat + 8 giờ"]:::be
    A5 --> A6["200 LoginResponse:<br/>accessToken, tokenType, expiresIn, expiresAt, user"]:::be
    A6 --> A7["Lưu accessToken và hạn dùng<br/>vào sessionStorage"]:::fe
    A7 --> A8["Gọi GET /me (kèm Bearer token)<br/>để xác minh tài khoản"]:::fe
    A8 --> D6{"Kết quả GET /me?"}
    D6 -- "User hợp lệ, active" --> A9["Lưu user vào sessionStorage,<br/>cập nhật state token + user"]:::fe
    D6 -- "404 NOT_FOUND" --> A9b["Dùng thông tin user<br/>trong LoginResponse"]:::fe
    D6 -- "Lỗi khác" --> X4("signOut: xóa phiên,<br/>LoginPage hiển thị lỗi"):::err
    A9b --> A9
    A9 --> D7{"homeForRoles(roles)"}
    D7 -- "Có vai trò BQT / ACCOUNTANT /<br/>RESIDENT / AUTHORITY" --> P1["Chuyển tới / : HomePage hiển thị<br/>dashboard theo vai trò"]:::fe
    D7 -- "Không có vai trò hợp lệ" --> P3["Chuyển tới /ho-so"]:::fe
    P1 --> E(((" "))):::stop
    P3 --> E
    classDef start fill:#1f2937,stroke:#1f2937,color:#ffffff
    classDef stop fill:#ffffff,stroke:#1f2937,stroke-width:3px
    classDef user fill:#e8f0fe,stroke:#3b6fd4,color:#12284d
    classDef fe fill:#e7f6ee,stroke:#2f8f5b,color:#103b25
    classDef be fill:#fff6dd,stroke:#b7791f,color:#4a3204
    classDef err fill:#fdeceb,stroke:#c0392b,color:#6e1710
```

*Hình 9.1 – Đăng nhập và khởi tạo phiên. Ảnh PNG: [9.1.png](UML/05_Activity/png/9.1.png)*

### 9.2 Xác thực JWT và phân quyền cho mỗi request

*Mã nguồn:* api/http.js request() · JwtAuthenticationFilter.doFilterInternal() · SecurityConfig.securityFilterChain() · GlobalExceptionHandler · AuthContext (sự kiện bluemoon:session-expired)

Đây là luồng dùng chung: mọi sơ đồ còn lại đều giả định request đã đi qua luồng này. Vai trò được đọc lại từ DB ở mỗi request nên việc khóa tài khoản, đổi vai trò hay đổi mật khẩu có hiệu lực ngay, không cần chờ token hết hạn.

```mermaid
flowchart TD
    S((" ")):::start --> A1["api.request: gắn header<br/>Authorization: Bearer token (nếu có token)"]:::fe
    A1 --> D0{"Request có header<br/>Bearer?"}
    D0 -- "Không" --> Z1
    D0 -- "Có" --> D1{"Token đúng chữ ký<br/>và còn hạn?"}
    D1 -- "Không" --> X1["401 TOKEN_INVALID"]:::err
    D1 -- "Có" --> A2["Lấy username và iat từ token,<br/>tìm AppUser trong DB"]:::be
    A2 --> D2{"User tồn tại<br/>và đang active?"}
    D2 -- "Không" --> X1
    D2 -- "Có" --> D3{"iat của token trước<br/>passwordChangedAt?"}
    D3 -- "Có" --> X1
    D3 -- "Không" --> A3["Nạp vai trò mới nhất từ DB thành ROLE_x,<br/>đặt AppUser vào SecurityContext"]:::be
    A3 --> Z1{"SecurityConfig:<br/>endpoint yêu cầu gì?"}
    Z1 -- "permitAll: /auth/login, OPTIONS" --> C1
    Z1 -- "Cần đăng nhập hoặc vai trò" --> D4{"Đã xác thực?"}
    D4 -- "Chưa" --> X2["401 UNAUTHORIZED<br/>(authenticationEntryPoint)"]:::err
    D4 -- "Rồi" --> D5{"Có vai trò<br/>được phép?"}
    D5 -- "Không" --> X3("403 FORBIDDEN (accessDeniedHandler)<br/>FE hiển thị không có quyền"):::err
    D5 -- "Có" --> C1["Controller nhận request,<br/>gọi Service xử lý nghiệp vụ"]:::be
    C1 --> D6{"Service ném<br/>exception?"}
    D6 -- "Có" --> X4("GlobalExceptionHandler trả ApiErrorResponse:<br/>success=false, code, message, errors, details"):::err
    D6 -- "Không" --> R1["Trả ApiResponse:<br/>success=true, message, data"]:::be
    R1 --> R2["api.request trả payload.data<br/>cho trang gọi"]:::fe
    R2 --> E(((" "))):::stop
    X1 --> F1["api.request phát sự kiện<br/>bluemoon:session-expired"]:::fe
    X2 --> F1
    F1 --> F2["AuthContext.signOut: xóa sessionStorage,<br/>Protected chuyển về /dang-nhap"]:::fe
    F2 --> E
    classDef start fill:#1f2937,stroke:#1f2937,color:#ffffff
    classDef stop fill:#ffffff,stroke:#1f2937,stroke-width:3px
    classDef user fill:#e8f0fe,stroke:#3b6fd4,color:#12284d
    classDef fe fill:#e7f6ee,stroke:#2f8f5b,color:#103b25
    classDef be fill:#fff6dd,stroke:#b7791f,color:#4a3204
    classDef err fill:#fdeceb,stroke:#c0392b,color:#6e1710
```

*Hình 9.2 – Xác thực JWT và phân quyền cho mỗi request. Ảnh PNG: [9.2.png](UML/05_Activity/png/9.2.png)*

### 9.3 Tạo tài khoản người dùng

*Mã nguồn:* UserForm.jsx · UserController.createUser() · UserService.createUser() — chỉ vai trò BQT

Tài khoản mới luôn có active = true và mustChangePassword = true. Tài khoản có vai trò RESIDENT bắt buộc gắn với một nhân khẩu đang cư trú và mỗi nhân khẩu chỉ có tối đa một tài khoản.

```mermaid
flowchart TD
    S((" ")):::start --> A1["BQT mở form Tạo tài khoản, nhập thông tin,<br/>chọn vai trò (và nhân khẩu nếu là RESIDENT)"]:::user
    A1 --> D1{"validateUser<br/>ở FE đạt?"}
    D1 -- "Không" --> X1("Hiển thị lỗi từng trường<br/>(không gọi API)"):::err
    D1 -- "Đạt" --> A2["POST /users"]:::fe
    A2 --> D2{"CreateUserRequest<br/>qua được @Valid?"}
    D2 -- "Không" --> X2("400 VALIDATION_ERROR"):::err
    D2 -- "Có" --> D3{"Username<br/>đã tồn tại?"}
    D3 -- "Có" --> X3("409 DUPLICATE (username)"):::err
    D3 -- "Chưa" --> D4{"Có email và email<br/>đã tồn tại?"}
    D4 -- "Có" --> X4("409 DUPLICATE (email)"):::err
    D4 -- "Không" --> D5{"Password trùng<br/>username?"}
    D5 -- "Có" --> X5("400 VALIDATION_ERROR"):::err
    D5 -- "Không" --> D6{"Có vai trò RESIDENT<br/>mà thiếu residentId?"}
    D6 -- "Có" --> X6("422 RESIDENT_LINK_REQUIRED"):::err
    D6 -- "Không" --> D7{"Có residentId?"}
    D7 -- "Không" --> A3
    D7 -- "Có" --> D8{"Nhân khẩu tồn tại<br/>và đang RESIDING?"}
    D8 -- "Không" --> X7("400 VALIDATION_ERROR<br/>Nhân khẩu không tồn tại / phải đang cư trú"):::err
    D8 -- "Có" --> D9{"Nhân khẩu đã có<br/>tài khoản?"}
    D9 -- "Có" --> X8("409 DUPLICATE (residentId)"):::err
    D9 -- "Chưa" --> A3["Tra AppRole theo từng mã vai trò"]:::be
    A3 --> A4["Tạo AppUser: mật khẩu băm BCrypt,<br/>active = true, mustChangePassword = true"]:::be
    A4 --> A5["Lưu app_user và user_role"]:::be
    A5 --> A6["201 UserResponse"]:::be
    A6 --> A7["Đóng form, tải lại danh sách tài khoản"]:::fe
    A7 --> E(((" "))):::stop
    classDef start fill:#1f2937,stroke:#1f2937,color:#ffffff
    classDef stop fill:#ffffff,stroke:#1f2937,stroke-width:3px
    classDef user fill:#e8f0fe,stroke:#3b6fd4,color:#12284d
    classDef fe fill:#e7f6ee,stroke:#2f8f5b,color:#103b25
    classDef be fill:#fff6dd,stroke:#b7791f,color:#4a3204
    classDef err fill:#fdeceb,stroke:#c0392b,color:#6e1710
```

*Hình 9.3 – Tạo tài khoản người dùng. Ảnh PNG: [9.3.png](UML/05_Activity/png/9.3.png)*

### 9.4 Quản trị tài khoản: đổi vai trò, khóa / mở khóa, đặt lại mật khẩu

*Mã nguồn:* UsersPage.jsx · UserController · UserService.updateUserRoles() / updateUserStatus() / resetPassword() — chỉ vai trò BQT

Lưu ý khi đối chiếu với code: trước commit c30a7fb, ba kiểm tra "chính mình" dùng SecurityContext.getAuthentication().getName() trong khi principal do JwtAuthenticationFilter đặt là đối tượng AppUser, nên các nhánh SELF_LOCKOUT và SELF_RESET_NOT_ALLOWED không bao giờ xảy ra. Đã sửa: UserService lấy username từ AppUser (có test đơn vị); phía FE vẫn chặn thêm bằng isSelf() và canAssignRoles().

```mermaid
flowchart TD
    S((" ")):::start --> A1["BQT chọn một tài khoản<br/>trong danh sách"]:::user
    A1 --> D0{"Thao tác?"}
    D0 -- "Đổi vai trò" --> R1["PUT /users/{id}/roles"]:::fe
    D0 -- "Khóa / mở khóa" --> T1["PATCH /users/{id}/status"]:::fe
    D0 -- "Đặt lại mật khẩu" --> P1["POST /users/{id}/password-reset"]:::fe

    R1 --> R2{"Tìm thấy<br/>tài khoản?"}
    R2 -- "Không" --> XN1("404 NOT_FOUND"):::err
    R2 -- "Có" --> R3{"Danh sách vai trò<br/>có phần tử trùng?"}
    R3 -- "Có" --> XR1("400 VALIDATION_ERROR"):::err
    R3 -- "Không" --> R4{"Thêm RESIDENT nhưng tài khoản<br/>chưa gắn nhân khẩu?"}
    R4 -- "Có" --> XR2("422 RESIDENT_LINK_REQUIRED"):::err
    R4 -- "Không" --> R5{"BQT tự gỡ vai trò BQT<br/>của chính mình?"}
    R5 -- "Có" --> XL1("422 SELF_LOCKOUT"):::err
    R5 -- "Không" --> R6["Thay toàn bộ tập vai trò, lưu"]:::be
    R6 --> OK1["200 UserResponse"]:::be

    T1 --> T2{"Tìm thấy<br/>tài khoản?"}
    T2 -- "Không" --> XN2("404 NOT_FOUND"):::err
    T2 -- "Có" --> T3{"Tự khóa<br/>chính mình?"}
    T3 -- "Có" --> XL2("422 SELF_LOCKOUT"):::err
    T3 -- "Không" --> T4["Đặt active theo yêu cầu, lưu"]:::be
    T4 --> OK1

    P1 --> P2{"Tìm thấy<br/>tài khoản?"}
    P2 -- "Không" --> XN3("404 NOT_FOUND"):::err
    P2 -- "Có" --> P3{"Đặt lại mật khẩu<br/>của chính mình?"}
    P3 -- "Có" --> XP1("422 SELF_RESET_NOT_ALLOWED"):::err
    P3 -- "Không" --> P4{"Có gửi<br/>newPassword?"}
    P4 -- "Không" --> P5["Sinh mật khẩu tạm 10 ký tự<br/>bằng SecureRandom"]:::be
    P4 -- "Có" --> P6
    P5 --> P6{"Mật khẩu trùng<br/>username?"}
    P6 -- "Có" --> XP2("400 VALIDATION_ERROR"):::err
    P6 -- "Không" --> P7["Băm BCrypt, mustChangePassword = true,<br/>passwordChangedAt = now (vô hiệu token cũ), lưu"]:::be
    P7 --> P8["200 PasswordResetResponse<br/>kèm mật khẩu tạm"]:::be
    P8 --> P9["Hiển thị mật khẩu tạm một lần<br/>để BQT chuyển cho người dùng"]:::fe

    OK1 --> F1["Tải lại danh sách tài khoản"]:::fe
    F1 --> E(((" "))):::stop
    P9 --> E
    classDef start fill:#1f2937,stroke:#1f2937,color:#ffffff
    classDef stop fill:#ffffff,stroke:#1f2937,stroke-width:3px
    classDef user fill:#e8f0fe,stroke:#3b6fd4,color:#12284d
    classDef fe fill:#e7f6ee,stroke:#2f8f5b,color:#103b25
    classDef be fill:#fff6dd,stroke:#b7791f,color:#4a3204
    classDef err fill:#fdeceb,stroke:#c0392b,color:#6e1710
```

*Hình 9.4 – Quản trị tài khoản: đổi vai trò, khóa / mở khóa, đặt lại mật khẩu. Ảnh PNG: [9.4.png](UML/05_Activity/png/9.4.png)*

### 9.5 Đổi mật khẩu

*Mã nguồn:* ProfilePage.jsx · MeController.changePassword() · MeService.changePassword()

Sau khi đổi, passwordChangedAt được cập nhật nên mọi token phát hành trước đó bị JwtAuthenticationFilter từ chối. FE chủ động đăng xuất để người dùng đăng nhập lại bằng mật khẩu mới.

```mermaid
flowchart TD
    S((" ")):::start --> A1["Người dùng nhập mật khẩu cũ,<br/>mật khẩu mới và xác nhận"]:::user
    A1 --> D1{"validatePassword<br/>ở FE đạt?"}
    D1 -- "Không" --> X1("Hiển thị lỗi từng trường<br/>(không gọi API)"):::err
    D1 -- "Đạt" --> A2["PATCH /me/password"]:::fe
    A2 --> D2{"@Valid: đủ 3 trường,<br/>mật khẩu mới 8–128 ký tự?"}
    D2 -- "Không" --> X2("400 VALIDATION_ERROR"):::err
    D2 -- "Có" --> A3["MeService lấy user hiện tại<br/>từ SecurityContext"]:::be
    A3 --> D3{"Mật khẩu cũ<br/>khớp BCrypt?"}
    D3 -- "Không" --> X3("400 VALIDATION_ERROR<br/>oldPassword: Mật khẩu cũ không đúng"):::err
    D3 -- "Có" --> D4{"Mật khẩu mới trùng<br/>mật khẩu hiện tại?"}
    D4 -- "Có" --> X4("400 VALIDATION_ERROR<br/>newPassword: phải khác mật khẩu cũ"):::err
    D4 -- "Không" --> D5{"Mật khẩu mới<br/>trùng username?"}
    D5 -- "Có" --> X5("400 VALIDATION_ERROR<br/>newPassword: không được trùng username"):::err
    D5 -- "Không" --> D6{"confirmPassword khớp<br/>newPassword?"}
    D6 -- "Không" --> X6("400 VALIDATION_ERROR<br/>confirmPassword: không khớp"):::err
    D6 -- "Có" --> A4["Băm BCrypt mật khẩu mới,<br/>mustChangePassword = false,<br/>passwordChangedAt = now, lưu"]:::be
    A4 --> A5["204 No Content"]:::be
    A5 --> A6["signOut kèm thông báo:<br/>đổi mật khẩu thành công, hãy đăng nhập lại"]:::fe
    A6 --> A7["Chuyển về /dang-nhap"]:::fe
    A7 --> E(((" "))):::stop
    classDef start fill:#1f2937,stroke:#1f2937,color:#ffffff
    classDef stop fill:#ffffff,stroke:#1f2937,stroke-width:3px
    classDef user fill:#e8f0fe,stroke:#3b6fd4,color:#12284d
    classDef fe fill:#e7f6ee,stroke:#2f8f5b,color:#103b25
    classDef be fill:#fff6dd,stroke:#b7791f,color:#4a3204
    classDef err fill:#fdeceb,stroke:#c0392b,color:#6e1710
```

*Hình 9.5 – Đổi mật khẩu. Ảnh PNG: [9.5.png](UML/05_Activity/png/9.5.png)*

### 9.6 Tạo hộ gia đình kèm chủ hộ

*Mã nguồn:* HouseholdForm.jsx · HouseholdController.createHousehold() · HouseholdService.createHousehold() — chỉ vai trò BQT

Ba bản ghi (household, resident chủ hộ, resident_movement MOVE_IN ban đầu) được tạo trong cùng một transaction: lỗi ở bất kỳ bước nào sẽ rollback toàn bộ.

```mermaid
flowchart TD
    S((" ")):::start --> A0["HouseholdForm tải danh mục căn hộ<br/>GET /apartments (xem 9.20)"]:::fe
    A0 --> A1["BQT nhập mã hộ, chọn căn hộ từ danh mục<br/>và nhập thông tin chủ hộ"]:::user
    A1 --> D1{"validateHousehold<br/>ở FE đạt?"}
    D1 -- "Không" --> X1("Hiển thị lỗi từng trường<br/>(không gọi API)"):::err
    D1 -- "Đạt" --> A2["POST /households"]:::fe
    A2 --> D2{"CreateHouseholdRequest<br/>qua được @Valid?"}
    D2 -- "Không" --> X2("400 VALIDATION_ERROR"):::err
    D2 -- "Có" --> A3["Chuẩn hóa: trim + IN HOA mã hộ,<br/>CCCD / SĐT rỗng thành null"]:::be
    A3 --> D3{"Ngày sinh chủ hộ<br/>trước 01/01/1900?"}
    D3 -- "Có" --> X3("400 VALIDATION_ERROR"):::err
    D3 -- "Không" --> D3b{"Căn hộ apartmentId<br/>tồn tại?"}
    D3b -- "Không" --> X3b("404 NOT_FOUND<br/>Không tìm thấy căn hộ"):::err
    D3b -- "Có" --> A4["Kiểm tra trùng và gom lỗi: householdCode,<br/>căn hộ đã có hộ sinh sống, head.identityNumber"]:::be
    A4 --> D4{"Có trường<br/>bị trùng?"}
    D4 -- "Có" --> X4("409 DUPLICATE<br/>kèm errors theo từng trường"):::err
    D4 -- "Không" --> A5["Tạo Household: status = ACTIVE<br/>(saveAndFlush)"]:::be
    A5 --> A6["Tạo Resident chủ hộ: head = true,<br/>status = RESIDING, moveInDate = hôm nay"]:::be
    A6 --> A7["Tạo ResidentMovement MOVE_IN:<br/>isInitial = true, recordedBy = BQT hiện tại"]:::be
    A7 --> A8["201 HouseholdResponse<br/>residentCount = 1, presentCount = 1"]:::be
    A8 --> A9["Chuyển tới trang chi tiết hộ vừa tạo<br/>/ho-gia-dinh/{id}"]:::fe
    A9 --> E(((" "))):::stop
    classDef start fill:#1f2937,stroke:#1f2937,color:#ffffff
    classDef stop fill:#ffffff,stroke:#1f2937,stroke-width:3px
    classDef user fill:#e8f0fe,stroke:#3b6fd4,color:#12284d
    classDef fe fill:#e7f6ee,stroke:#2f8f5b,color:#103b25
    classDef be fill:#fff6dd,stroke:#b7791f,color:#4a3204
    classDef err fill:#fdeceb,stroke:#c0392b,color:#6e1710
```

*Hình 9.6 – Tạo hộ gia đình kèm chủ hộ. Ảnh PNG: [9.6.png](UML/05_Activity/png/9.6.png)*

### 9.7 Đổi chủ hộ

*Mã nguồn:* HouseholdDetailPage.jsx · HouseholdController.changeHouseholdHead() · HouseholdService.changeHouseholdHead() — chỉ vai trò BQT

Chủ hộ cũ được bỏ cờ head và flush trước khi gán chủ hộ mới để không vi phạm ràng buộc "mỗi hộ một chủ hộ" trong DB.

```mermaid
flowchart TD
    S((" ")):::start --> A1["BQT chọn một thành viên trong hộ<br/>làm chủ hộ mới"]:::user
    A1 --> A2["PUT /households/{id}/head<br/>body: residentId"]:::fe
    A2 --> D1{"Tìm thấy hộ<br/>(chưa xóa mềm)?"}
    D1 -- "Không" --> X1("404 NOT_FOUND"):::err
    D1 -- "Có" --> D2{"Hộ đang<br/>ACTIVE?"}
    D2 -- "Không" --> X2("422 HOUSEHOLD_INACTIVE"):::err
    D2 -- "Có" --> D3{"Tìm thấy nhân khẩu<br/>được chọn?"}
    D3 -- "Không" --> X3("422 INVALID_NEW_HEAD<br/>reason: NOT_FOUND"):::err
    D3 -- "Có" --> D4{"Nhân khẩu<br/>thuộc hộ này?"}
    D4 -- "Không" --> X4("422 INVALID_NEW_HEAD<br/>reason: NOT_IN_HOUSEHOLD"):::err
    D4 -- "Có" --> D5{"Trạng thái<br/>RESIDING?"}
    D5 -- "Không" --> X5("422 INVALID_NEW_HEAD<br/>reason: NOT_RESIDING"):::err
    D5 -- "Có" --> D6{"Đã là chủ hộ?"}
    D6 -- "Có" --> X6("422 INVALID_NEW_HEAD<br/>reason: ALREADY_HEAD"):::err
    D6 -- "Chưa" --> D7{"Hộ đang có<br/>chủ hộ?"}
    D7 -- "Có" --> A3["Chủ hộ cũ: head = false<br/>(saveAndFlush)"]:::be
    D7 -- "Không" --> A4
    A3 --> A4["Chủ hộ mới: head = true<br/>(saveAndFlush)"]:::be
    A4 --> A5["200 HouseholdResponse"]:::be
    A5 --> A6["Tải lại chi tiết hộ,<br/>thông báo đổi chủ hộ thành công"]:::fe
    A6 --> E(((" "))):::stop
    classDef start fill:#1f2937,stroke:#1f2937,color:#ffffff
    classDef stop fill:#ffffff,stroke:#1f2937,stroke-width:3px
    classDef user fill:#e8f0fe,stroke:#3b6fd4,color:#12284d
    classDef fe fill:#e7f6ee,stroke:#2f8f5b,color:#103b25
    classDef be fill:#fff6dd,stroke:#b7791f,color:#4a3204
    classDef err fill:#fdeceb,stroke:#c0392b,color:#6e1710
```

*Hình 9.7 – Đổi chủ hộ. Ảnh PNG: [9.7.png](UML/05_Activity/png/9.7.png)*

### 9.8 Thêm nhân khẩu vào hộ

*Mã nguồn:* ResidentForm.jsx · ResidentController.createResident() · ResidentService.createResident() — chỉ vai trò BQT

Endpoint này không bao giờ tạo chủ hộ (head luôn = false). Hình thức EXISTING dùng để nhập người đã ở sẵn nên không sinh bản ghi biến động.

```mermaid
flowchart TD
    S((" ")):::start --> A1["BQT nhập thông tin nhân khẩu,<br/>quan hệ với chủ hộ và hình thức vào hộ"]:::user
    A1 --> D1{"validateResident<br/>ở FE đạt?"}
    D1 -- "Không" --> X1("Hiển thị lỗi từng trường<br/>(không gọi API)"):::err
    D1 -- "Đạt" --> A2["POST /households/{id}/residents"]:::fe
    A2 --> D2{"CreateResidentRequest qua được<br/>@Valid và các @AssertTrue?"}
    D2 -- "Không" --> X2("400 VALIDATION_ERROR"):::err
    D2 -- "Có" --> D3{"Tìm thấy hộ?"}
    D3 -- "Không" --> X3("404 NOT_FOUND"):::err
    D3 -- "Có" --> D4{"Hộ đang<br/>ACTIVE?"}
    D4 -- "Không" --> X4("422 HOUSEHOLD_INACTIVE"):::err
    D4 -- "Có" --> D5{"Có CCCD/CMND và<br/>đã tồn tại?"}
    D5 -- "Có" --> X5("409 DUPLICATE (identityNumber)"):::err
    D5 -- "Không" --> A3["Mặc định: entryType = MOVE_IN,<br/>entryDate = hôm nay (giờ Việt Nam)"]:::be
    A3 --> D6{"entryType là<br/>TEMPORARY_RESIDENCE?"}
    D6 -- "Có" --> A4["status = TEMPORARY_RESIDENCE,<br/>statusUntil = endDate, moveInDate = startDate"]:::be
    D6 -- "Không" --> A5["status = RESIDING,<br/>moveInDate = entryDate"]:::be
    A4 --> A6["Lưu Resident (head = false)"]:::be
    A5 --> A6
    A6 --> D7{"entryType là<br/>EXISTING?"}
    D7 -- "Có" --> A8
    D7 -- "Không" --> A7["Lưu ResidentMovement ban đầu (isInitial = true):<br/>MOVE_IN, BIRTH hoặc TEMPORARY_RESIDENCE"]:::be
    A7 --> A8["201 ResidentResponse"]:::be
    A8 --> A9["Đóng form, tải lại danh sách nhân khẩu"]:::fe
    A9 --> E(((" "))):::stop
    classDef start fill:#1f2937,stroke:#1f2937,color:#ffffff
    classDef stop fill:#ffffff,stroke:#1f2937,stroke-width:3px
    classDef user fill:#e8f0fe,stroke:#3b6fd4,color:#12284d
    classDef fe fill:#e7f6ee,stroke:#2f8f5b,color:#103b25
    classDef be fill:#fff6dd,stroke:#b7791f,color:#4a3204
    classDef err fill:#fdeceb,stroke:#c0392b,color:#6e1710
```

*Hình 9.8 – Thêm nhân khẩu vào hộ. Ảnh PNG: [9.8.png](UML/05_Activity/png/9.8.png)*

### 9.9 Xóa nhân khẩu (xóa mềm)

*Mã nguồn:* ResidentDetailPage.jsx · ResidentController.deleteResident() · ResidentService.deleteResident() — chỉ vai trò BQT

Chỉ xóa được nhân khẩu nhập nhầm: chưa là chủ hộ, chưa có tài khoản và chưa có biến động nào ngoài bản ghi ban đầu. Các trường hợp khác phải ghi nhận biến động (chuyển đi, qua đời).

```mermaid
flowchart TD
    S((" ")):::start --> A1["BQT bấm Xóa và xác nhận<br/>trên trang chi tiết nhân khẩu"]:::user
    A1 --> A2["DELETE /residents/{id}"]:::fe
    A2 --> D1{"Tìm thấy nhân khẩu<br/>(chưa xóa mềm)?"}
    D1 -- "Không" --> X1("404 NOT_FOUND"):::err
    D1 -- "Có" --> D2{"Đang là<br/>chủ hộ?"}
    D2 -- "Có" --> X2("422 INVALID_NEW_HEAD<br/>Hãy đổi chủ hộ trước khi xóa"):::err
    D2 -- "Không" --> D3{"Đang gắn với<br/>tài khoản đăng nhập?"}
    D3 -- "Có" --> X3("409 HAS_ACCOUNT"):::err
    D3 -- "Không" --> D4{"Có biến động khác<br/>bản ghi ban đầu?"}
    D4 -- "Có" --> X4("409 HAS_HISTORY<br/>suggestedAction: RECORD_MOVEMENT"):::err
    D4 -- "Không" --> A3["Đặt deletedAt = now, lưu<br/>(không xóa vật lý)"]:::be
    A3 --> A4["204 No Content"]:::be
    A4 --> A5["Chuyển về trang chi tiết hộ<br/>/ho-gia-dinh/{householdId}"]:::fe
    A5 --> E(((" "))):::stop
    classDef start fill:#1f2937,stroke:#1f2937,color:#ffffff
    classDef stop fill:#ffffff,stroke:#1f2937,stroke-width:3px
    classDef user fill:#e8f0fe,stroke:#3b6fd4,color:#12284d
    classDef fe fill:#e7f6ee,stroke:#2f8f5b,color:#103b25
    classDef be fill:#fff6dd,stroke:#b7791f,color:#4a3204
    classDef err fill:#fdeceb,stroke:#c0392b,color:#6e1710
```

*Hình 9.9 – Xóa nhân khẩu (xóa mềm). Ảnh PNG: [9.9.png](UML/05_Activity/png/9.9.png)*

### 9.10a Ghi nhận biến động nhân khẩu — phần 1: kiểm tra hợp lệ

*Mã nguồn:* MovementPanel.jsx (MovementForm) · utils/supplement.js · ResidentController.recordMovement() · ResidentService.recordMovement() bước 1–7 — chỉ vai trò BQT

Bảng chuyển trạng thái hợp lệ: MOVE_OUT và DEATH từ RESIDING / TEMPORARILY_ABSENT / TEMPORARY_RESIDENCE · TRANSFER từ RESIDING / TEMPORARY_RESIDENCE · MOVE_IN từ MOVED_OUT · TEMPORARY_ABSENCE và TEMPORARY_RESIDENCE từ RESIDING · RETURN từ TEMPORARILY_ABSENT. BIRTH chỉ được ghi khi thêm nhân khẩu.

```mermaid
flowchart TD
    S((" ")):::start --> A1["BQT mở form Ghi nhận biến động, chọn loại<br/>(FE chỉ liệt kê loại hợp với trạng thái hiện tại)"]:::user
    A1 --> D1{"validateMovement<br/>ở FE đạt?"}
    D1 -- "Không" --> X1("Hiển thị lỗi từng trường<br/>(không gọi API)"):::err
    D1 -- "Đạt" --> A2["POST /residents/{id}/movements"]:::fe
    A2 --> A3["Khóa dòng resident<br/>(SELECT ... FOR UPDATE)"]:::be
    A3 --> D2{"Tìm thấy<br/>nhân khẩu?"}
    D2 -- "Không" --> X2("404 NOT_FOUND"):::err
    D2 -- "Có" --> D3{"movementType có giá trị, khác BIRTH<br/>và note không quá 500 ký tự?"}
    D3 -- "Không" --> X3("400 VALIDATION_ERROR"):::err
    D3 -- "Có" --> D4{{"Đủ trường bắt buộc theo loại?<br/>effectiveDate · newHouseholdId + relationshipToHead<br/>· startDate, endDate không trước startDate"}}
    D4 -- "Không" --> X4("400 VALIDATION_ERROR<br/>kèm errors theo từng trường"):::err
    D4 -- "Có" --> D5{"Đang MOVED_OUT hoặc DECEASED<br/>mà loại khác MOVE_IN?"}
    D5 -- "Có" --> X5("422 RESIDENT_NOT_RESIDING"):::err
    D5 -- "Không" --> D6{"Trạng thái hiện tại nằm trong<br/>allowedFrom của loại biến động?"}
    D6 -- "Không" --> X6("422 INVALID_TRANSITION<br/>kèm danh sách allowedFrom"):::err
    D6 -- "Có" --> D7{{"Ngày hiệu lực hợp lệ?<br/>không ở tương lai · không trước ngày sinh<br/>· không trước moveInDate (MOVE_OUT, DEATH)"}}
    D7 -- "Không" --> X7("400 VALIDATION_ERROR"):::err
    D7 -- "Có" --> D8{"Ngày hiệu lực trước ngày<br/>của biến động gần nhất?"}
    D8 -- "Có" --> X8("400 VALIDATION_ERROR"):::err
    D8 -- "Không" --> D9{"Loại là TRANSFER<br/>hoặc MOVE_IN?"}
    D9 -- "Không" --> NEXT["Sang phần 2:<br/>xử lý chủ hộ và ghi dữ liệu"]:::be
    D9 -- "Có" --> D10{"TRANSFER tới chính<br/>hộ hiện tại?"}
    D10 -- "Có" --> X9("400 VALIDATION_ERROR<br/>Hộ đích phải khác hộ hiện tại"):::err
    D10 -- "Không" --> D11{"Tìm thấy<br/>hộ đích?"}
    D11 -- "Không" --> X10("404 NOT_FOUND"):::err
    D11 -- "Có" --> D12{"Hộ đích<br/>đang ACTIVE?"}
    D12 -- "Không" --> X11("422 HOUSEHOLD_INACTIVE"):::err
    D12 -- "Có" --> NEXT
    NEXT --> E(((" "))):::stop
    classDef start fill:#1f2937,stroke:#1f2937,color:#ffffff
    classDef stop fill:#ffffff,stroke:#1f2937,stroke-width:3px
    classDef user fill:#e8f0fe,stroke:#3b6fd4,color:#12284d
    classDef fe fill:#e7f6ee,stroke:#2f8f5b,color:#103b25
    classDef be fill:#fff6dd,stroke:#b7791f,color:#4a3204
    classDef err fill:#fdeceb,stroke:#c0392b,color:#6e1710
```

*Hình 9.10a – Ghi nhận biến động nhân khẩu — phần 1: kiểm tra hợp lệ. Ảnh PNG: [9.10a.png](UML/05_Activity/png/9.10a.png)*

### 9.10b Ghi nhận biến động nhân khẩu — phần 2: xử lý chủ hộ và ghi dữ liệu

*Mã nguồn:* ResidentService.recordMovement() bước 8–11 · MovementPanel.jsx (xử lý HEAD_REQUIRED)

Toàn bộ nằm trong một transaction với dòng resident đã bị khóa. Bản ghi resident_movement chỉ thêm mới (append-only), không sửa hay xóa.

```mermaid
flowchart TD
    S((" ")):::start --> D1{"Nhân khẩu là chủ hộ và loại là<br/>MOVE_OUT, DEATH hoặc TRANSFER?"}
    D1 -- "Không" --> U0
    D1 -- "Có" --> A1["Tìm ứng viên chủ hộ mới: thành viên khác<br/>trong hộ đang RESIDING"]:::be
    A1 --> D2{"Có ứng viên?"}
    D2 -- "Không" --> D3{"Request có gửi<br/>newHeadResidentId?"}
    D3 -- "Có" --> X1("422 INVALID_NEW_HEAD<br/>reason: NOT_FOUND"):::err
    D3 -- "Không" --> A2["Bỏ cờ head của người rời hộ<br/>(hộ tạm thời không có chủ hộ)"]:::be
    A2 --> U0
    D2 -- "Có" --> D4{"Request có gửi<br/>newHeadResidentId?"}
    D4 -- "Không" --> X2["422 HEAD_REQUIRED<br/>kèm danh sách candidates"]:::err
    X2 --> F1["Form hiển thị danh sách ứng viên,<br/>BQT chọn chủ hộ mới và gửi lại"]:::fe
    F1 --> E2(((" "))):::stop
    D4 -- "Có" --> D5{{"Chủ hộ mới hợp lệ?<br/>khác người rời hộ · tồn tại · cùng hộ<br/>· chưa là chủ hộ · đang RESIDING"}}
    D5 -- "Không" --> X3("422 INVALID_NEW_HEAD<br/>reason: SAME_PERSON, NOT_FOUND, NOT_IN_HOUSEHOLD,<br/>ALREADY_HEAD hoặc NOT_RESIDING"):::err
    D5 -- "Có" --> A3["Chủ hộ cũ: head = false (saveAndFlush)<br/>rồi chủ hộ mới: head = true (saveAndFlush)"]:::be
    A3 --> U0{"Loại biến động?"}
    U0 -- "MOVE_OUT" --> U1["status = MOVED_OUT,<br/>moveOutDate = ngày hiệu lực"]:::be
    U0 -- "DEATH" --> U2["status = DECEASED,<br/>moveOutDate = ngày hiệu lực"]:::be
    U0 -- "TRANSFER / MOVE_IN" --> U3["status = RESIDING, household = hộ đích,<br/>moveInDate = ngày hiệu lực, moveOutDate = null,<br/>cập nhật relationshipToHead"]:::be
    U0 -- "TEMPORARY_ABSENCE" --> U4["status = TEMPORARILY_ABSENT,<br/>statusUntil = endDate"]:::be
    U0 -- "TEMPORARY_RESIDENCE" --> U5["status = TEMPORARY_RESIDENCE,<br/>statusUntil = endDate"]:::be
    U0 -- "RETURN" --> U6["status = RESIDING,<br/>statusUntil = null"]:::be
    U1 --> SV["Lưu Resident (saveAndFlush)"]:::be
    U2 --> SV
    U3 --> SV
    U4 --> SV
    U5 --> SV
    U6 --> SV
    SV --> D6{"Loại là MOVE_OUT<br/>hoặc DEATH?"}
    D6 -- "Có" --> A4["Nếu nhân khẩu có tài khoản liên kết:<br/>đặt active = false (khóa đăng nhập)"]:::be
    D6 -- "Không" --> A5
    A4 --> A5["Thêm ResidentMovement: isInitial = false,<br/>oldHousehold / newHousehold theo loại,<br/>recordedBy = BQT hiện tại"]:::be
    A5 --> A6["201 RecordMovementResponse:<br/>movement + resident sau cập nhật"]:::be
    A6 --> A7["Cập nhật thông tin nhân khẩu trên trang,<br/>tải lại lịch sử biến động"]:::fe
    A7 --> E(((" "))):::stop
    classDef start fill:#1f2937,stroke:#1f2937,color:#ffffff
    classDef stop fill:#ffffff,stroke:#1f2937,stroke-width:3px
    classDef user fill:#e8f0fe,stroke:#3b6fd4,color:#12284d
    classDef fe fill:#e7f6ee,stroke:#2f8f5b,color:#103b25
    classDef be fill:#fff6dd,stroke:#b7791f,color:#4a3204
    classDef err fill:#fdeceb,stroke:#c0392b,color:#6e1710
```

*Hình 9.10b – Ghi nhận biến động nhân khẩu — phần 2: xử lý chủ hộ và ghi dữ liệu. Ảnh PNG: [9.10b.png](UML/05_Activity/png/9.10b.png)*

### 9.11 Tìm kiếm nhanh hộ gia đình và nhân khẩu

*Mã nguồn:* SearchPage.jsx · SearchController.search() · SearchService.search() — vai trò BQT, ACCOUNTANT

FE chờ 300 ms sau lần gõ cuối và hủy request cũ bằng AbortController. Mỗi nhóm trả tối đa limit kết quả kèm tổng số để FE biết còn kết quả hay không (hasMore).

```mermaid
flowchart TD
    S((" ")):::start --> A1["Người dùng gõ từ khóa,<br/>chọn loại (ALL / HOUSEHOLD / RESIDENT)"]:::user
    A1 --> D1{"Từ khóa dài<br/>2–100 ký tự?"}
    D1 -- "Không" --> X0("Không gọi API,<br/>chờ người dùng nhập tiếp"):::err
    D1 -- "Có" --> A2["Chờ 300 ms (debounce), hủy request trước đó"]:::fe
    A2 --> A3["GET /search?keyword&type&limit"]:::fe
    A3 --> D2{"keyword 2–100 ký tự, type hợp lệ,<br/>limit trong 1–50?"}
    D2 -- "Không" --> X1("400 VALIDATION_ERROR<br/>kèm errors theo tham số"):::err
    D2 -- "Có" --> A4["Escape ký tự đặc biệt của LIKE:<br/>dấu gạch chéo ngược, %, _"]:::be
    A4 --> D3{"type là ALL<br/>hoặc HOUSEHOLD?"}
    D3 -- "Có" --> A5["quickSearchHouseholds(keyword, limit)<br/>và countQuickSearchHouseholds"]:::be
    D3 -- "Không" --> A6["households = danh sách rỗng"]:::be
    A5 --> D4{"type là ALL<br/>hoặc RESIDENT?"}
    A6 --> D4
    D4 -- "Có" --> A7["quickSearchResidents(keyword, limit)<br/>và countQuickSearchResidents"]:::be
    D4 -- "Không" --> A8["residents = danh sách rỗng"]:::be
    A7 --> A9["Tính statusExpired cho người tạm vắng / tạm trú<br/>có statusUntil trước hôm nay"]:::be
    A9 --> A10["Tổng hợp: empty, totals, hasMore"]:::be
    A8 --> A10
    A10 --> A11["200 SearchResponse"]:::be
    A11 --> A12["Hiển thị hai nhóm kết quả,<br/>hoặc trạng thái không tìm thấy"]:::fe
    A12 --> E(((" "))):::stop
    classDef start fill:#1f2937,stroke:#1f2937,color:#ffffff
    classDef stop fill:#ffffff,stroke:#1f2937,stroke-width:3px
    classDef user fill:#e8f0fe,stroke:#3b6fd4,color:#12284d
    classDef fe fill:#e7f6ee,stroke:#2f8f5b,color:#103b25
    classDef be fill:#fff6dd,stroke:#b7791f,color:#4a3204
    classDef err fill:#fdeceb,stroke:#c0392b,color:#6e1710
```

*Hình 9.11 – Tìm kiếm nhanh hộ gia đình và nhân khẩu. Ảnh PNG: [9.11.png](UML/05_Activity/png/9.11.png)*

### 9.12 Cư dân gửi đề nghị (cập nhật hồ sơ, tạm vắng, tạm trú)

*Mã nguồn:* MyHouseholdPage.jsx · ResidentRequestForm.jsx · ResidentRequestController.submitRequest() · ResidentRequestService.submit() — chỉ vai trò RESIDENT

Gửi đề nghị không làm thay đổi dữ liệu nhân khẩu: chỉ tạo bản ghi resident_request ở trạng thái PENDING. Với PROFILE_UPDATE, hệ thống chụp lại giá trị hiện tại (beforeValues) để phát hiện dữ liệu đã đổi khi BQT duyệt.

```mermaid
flowchart TD
    S((" ")):::start --> A0["Cư dân mở Hộ của tôi (GET /me/household),<br/>chọn loại đề nghị và điền form"]:::user
    A0 --> D0{"validateRequest<br/>ở FE đạt?"}
    D0 -- "Không" --> X0("Hiển thị lỗi từng trường<br/>(không gọi API)"):::err
    D0 -- "Đạt" --> A1["POST /me/resident-requests"]:::fe
    A1 --> D1{"Tài khoản gắn với<br/>nhân khẩu còn tồn tại?"}
    D1 -- "Không" --> X1("422 RESIDENT_LINK_REQUIRED"):::err
    D1 -- "Có" --> D2{"Body có type?"}
    D2 -- "Không" --> X2("400 VALIDATION_ERROR"):::err
    D2 -- "Có" --> D3{"Hộ của người gửi<br/>đang ACTIVE?"}
    D3 -- "Không" --> X3("422 HOUSEHOLD_INACTIVE"):::err
    D3 -- "Có" --> T{"Loại đề nghị?"}

    T -- "PROFILE_UPDATE" --> P1{"residentId thuộc<br/>hộ của người gửi?"}
    P1 -- "Không" --> XP1("403 RESIDENT_NOT_IN_HOUSEHOLD<br/>(thiếu residentId: 400)"):::err
    P1 -- "Có" --> P2{"Trường hồ sơ và note<br/>hợp lệ?"}
    P2 -- "Không" --> XP2("400 VALIDATION_ERROR"):::err
    P2 -- "Có" --> P3{"Nhân khẩu MOVED_OUT<br/>hoặc DECEASED?"}
    P3 -- "Có" --> XP3("422 RESIDENT_NOT_RESIDING"):::err
    P3 -- "Không" --> P4{"Có khác biệt so với<br/>dữ liệu hiện tại?"}
    P4 -- "Không" --> XP4("422 NO_CHANGES"):::err
    P4 -- "Có" --> P5{"CCCD mới trùng<br/>người khác?"}
    P5 -- "Có" --> XP5("409 DUPLICATE"):::err
    P5 -- "Không" --> P6{"Đã có PROFILE_UPDATE đang<br/>PENDING cho nhân khẩu này?"}
    P6 -- "Có" --> XP6("409 PENDING_REQUEST_EXISTS"):::err
    P6 -- "Không" --> P7["proposed = hồ sơ đề nghị,<br/>beforeValues = hồ sơ hiện tại"]:::be

    T -- "TEMPORARY_ABSENCE" --> B1{"residentId thuộc<br/>hộ của người gửi?"}
    B1 -- "Không" --> XB1("403 RESIDENT_NOT_IN_HOUSEHOLD<br/>(thiếu residentId: 400)"):::err
    B1 -- "Có" --> B2{{"startDate, endDate, note hợp lệ?<br/>(không ở tương lai, không trước ngày sinh<br/>và biến động gần nhất)"}}
    B2 -- "Không" --> XB2("400 VALIDATION_ERROR"):::err
    B2 -- "Có" --> B3{"Nhân khẩu đang<br/>RESIDING?"}
    B3 -- "Không" --> XB3("422 RESIDENT_NOT_RESIDING<br/>hoặc INVALID_TRANSITION"):::err
    B3 -- "Có" --> B4{"Đã có TEMPORARY_ABSENCE đang<br/>PENDING cho nhân khẩu này?"}
    B4 -- "Có" --> XB4("409 PENDING_REQUEST_EXISTS"):::err
    B4 -- "Không" --> B5["proposed = startDate, endDate"]:::be

    T -- "TEMPORARY_RESIDENCE" --> G1{"Ngày, thông tin khách<br/>và note hợp lệ?"}
    G1 -- "Không" --> XG1("400 VALIDATION_ERROR"):::err
    G1 -- "Có" --> G2{"CCCD của khách đã có<br/>trong bảng resident?"}
    G2 -- "Có" --> XG2("409 DUPLICATE"):::err
    G2 -- "Không" --> G3{"Đã có đề nghị tạm trú PENDING<br/>cùng CCCD?"}
    G3 -- "Có" --> XG3("409 PENDING_REQUEST_EXISTS"):::err
    G3 -- "Không" --> G4["proposed = startDate, endDate, person"]:::be

    P7 --> SV["Lưu ResidentRequest: status = PENDING,<br/>submittedBy, submittedAt (saveAndFlush)"]:::be
    B5 --> SV
    G4 --> SV
    SV --> D9{"DB báo vi phạm ràng buộc<br/>(hai request gửi đồng thời)?"}
    D9 -- "Có" --> X9("409 PENDING_REQUEST_EXISTS"):::err
    D9 -- "Không" --> OK["201 ResidentRequestResponse"]:::be
    OK --> F1["Chuyển tới /de-nghi/{id}, thông báo<br/>đã gửi và đang chờ Ban quản trị duyệt"]:::fe
    F1 --> E(((" "))):::stop
    classDef start fill:#1f2937,stroke:#1f2937,color:#ffffff
    classDef stop fill:#ffffff,stroke:#1f2937,stroke-width:3px
    classDef user fill:#e8f0fe,stroke:#3b6fd4,color:#12284d
    classDef fe fill:#e7f6ee,stroke:#2f8f5b,color:#103b25
    classDef be fill:#fff6dd,stroke:#b7791f,color:#4a3204
    classDef err fill:#fdeceb,stroke:#c0392b,color:#6e1710
```

*Hình 9.12 – Cư dân gửi đề nghị (cập nhật hồ sơ, tạm vắng, tạm trú). Ảnh PNG: [9.12.png](UML/05_Activity/png/9.12.png)*

### 9.13 Ban quản trị duyệt đề nghị

*Mã nguồn:* ResidentRequestDetailPage.jsx · ResidentRequestController.approveRequest() · ResidentRequestService.approve() · ResidentService.recordMovement() / createResident() — chỉ vai trò BQT

Việc duyệt và việc áp dụng thay đổi chạy trong cùng một transaction: nếu ghi nhận tạm vắng hoặc tạo nhân khẩu tạm trú thất bại thì đề nghị vẫn giữ trạng thái PENDING.

```mermaid
flowchart TD
    S((" ")):::start --> A1["BQT mở chi tiết đề nghị, nhập ghi chú<br/>(không bắt buộc) và xác nhận Duyệt"]:::user
    A1 --> A2["POST /resident-requests/{id}/approve"]:::fe
    A2 --> A3["Khóa dòng đề nghị<br/>(SELECT ... FOR UPDATE)"]:::be
    A3 --> D1{"Tìm thấy<br/>đề nghị?"}
    D1 -- "Không" --> X1("404 NOT_FOUND"):::err
    D1 -- "Có" --> D2{"Trạng thái<br/>là PENDING?"}
    D2 -- "Không" --> X2("409 REQUEST_NOT_PENDING<br/>FE tải lại trạng thái mới nhất"):::err
    D2 -- "Có" --> D3{"Hộ của đề nghị<br/>đang ACTIVE?"}
    D3 -- "Không" --> X3("422 HOUSEHOLD_INACTIVE"):::err
    D3 -- "Có" --> T{"Loại đề nghị?"}

    T -- "PROFILE_UPDATE" --> P1["Khóa dòng resident<br/>(SELECT ... FOR UPDATE)"]:::be
    P1 --> P2{"Nhân khẩu<br/>còn tồn tại?"}
    P2 -- "Không" --> XP1("409 REQUEST_OUTDATED"):::err
    P2 -- "Có" --> P3{"Các trường đề nghị đổi còn giống<br/>beforeValues lúc gửi?"}
    P3 -- "Không" --> XP2("409 REQUEST_OUTDATED<br/>kèm danh sách trường đã đổi"):::err
    P3 -- "Có" --> P4{"Đổi CCCD và CCCD mới<br/>trùng người khác?"}
    P4 -- "Có" --> XP3("409 DUPLICATE"):::err
    P4 -- "Không" --> P5["Áp các trường thay đổi vào Resident, lưu<br/>resultResidentId = id nhân khẩu"]:::be

    T -- "TEMPORARY_ABSENCE" --> B1["Dựng CreateMovementRequest TEMPORARY_ABSENCE<br/>note: Theo khai báo số {id}"]:::be
    B1 --> B2["Gọi ResidentService.recordMovement<br/>(toàn bộ kiểm tra của luồng biến động)"]:::be
    B2 --> B3{"Ghi nhận<br/>thành công?"}
    B3 -- "Không" --> XB1("Lỗi của luồng biến động: 400 / 422<br/>đề nghị vẫn PENDING"):::err
    B3 -- "Có" --> B4["resultMovementId = id biến động,<br/>resultResidentId = id nhân khẩu"]:::be

    T -- "TEMPORARY_RESIDENCE" --> G1{"CCCD của khách đã có<br/>trong bảng resident?"}
    G1 -- "Có" --> XG1("409 DUPLICATE"):::err
    G1 -- "Không" --> G2["Gọi ResidentService.createResident<br/>entryType = TEMPORARY_RESIDENCE"]:::be
    G2 --> G3["resultResidentId = id nhân khẩu vừa tạo"]:::be

    P5 --> F["Cập nhật đề nghị: status = APPROVED, decidedBy,<br/>decidedAt, decisionNote, kết quả; lưu"]:::be
    B4 --> F
    G3 --> F
    F --> OK["200 ResidentRequestResponse"]:::be
    OK --> U["Hiển thị trạng thái Đã duyệt,<br/>cập nhật số đề nghị chờ xử lý"]:::fe
    U --> E(((" "))):::stop
    classDef start fill:#1f2937,stroke:#1f2937,color:#ffffff
    classDef stop fill:#ffffff,stroke:#1f2937,stroke-width:3px
    classDef user fill:#e8f0fe,stroke:#3b6fd4,color:#12284d
    classDef fe fill:#e7f6ee,stroke:#2f8f5b,color:#103b25
    classDef be fill:#fff6dd,stroke:#b7791f,color:#4a3204
    classDef err fill:#fdeceb,stroke:#c0392b,color:#6e1710
```

*Hình 9.13 – Ban quản trị duyệt đề nghị. Ảnh PNG: [9.13.png](UML/05_Activity/png/9.13.png)*

### 9.14 Từ chối đề nghị (BQT) và hủy đề nghị (cư dân)

*Mã nguồn:* ResidentRequestDetailPage.jsx · ResidentRequestService.reject() / cancel()

Cả hai thao tác đều khóa dòng đề nghị trước khi kiểm tra trạng thái, nên khi BQT duyệt và cư dân hủy cùng lúc thì chỉ một bên thành công, bên còn lại nhận REQUEST_NOT_PENDING. Cư dân truy cập đề nghị của người khác nhận 404 thay vì 403 để không lộ sự tồn tại của đề nghị.

```mermaid
flowchart TD
    S((" ")):::start --> D0{"Ai thao tác?"}
    D0 -- "BQT từ chối" --> R1["BQT nhập lý do từ chối và xác nhận"]:::user
    R1 --> R2["POST /resident-requests/{id}/reject"]:::fe
    R2 --> R3{"reason không rỗng,<br/>tối đa 500 ký tự?"}
    R3 -- "Không" --> XR1("400 VALIDATION_ERROR"):::err
    R3 -- "Có" --> R4["Khóa dòng đề nghị (FOR UPDATE)"]:::be
    R4 --> R5{"Tìm thấy<br/>đề nghị?"}
    R5 -- "Không" --> XR2("404 NOT_FOUND"):::err
    R5 -- "Có" --> R6{"Trạng thái<br/>là PENDING?"}
    R6 -- "Không" --> XR3("409 REQUEST_NOT_PENDING"):::err
    R6 -- "Có" --> R7["status = REJECTED, decidedBy = BQT,<br/>decidedAt = now, decisionReason; lưu"]:::be

    D0 -- "Cư dân hủy" --> C1["Cư dân bấm Hủy đề nghị và xác nhận"]:::user
    C1 --> C2["POST /me/resident-requests/{id}/cancel"]:::fe
    C2 --> C3["Khóa dòng đề nghị (FOR UPDATE)"]:::be
    C3 --> C4{"Tìm thấy và do chính<br/>người này gửi?"}
    C4 -- "Không" --> XC1("404 NOT_FOUND"):::err
    C4 -- "Có" --> C5{"Trạng thái<br/>là PENDING?"}
    C5 -- "Không" --> XC2("409 REQUEST_NOT_PENDING"):::err
    C5 -- "Có" --> C6["status = CANCELLED, decidedBy = người gửi,<br/>decidedAt = now; lưu"]:::be

    R7 --> OK["200 ResidentRequestResponse"]:::be
    C6 --> OK
    OK --> U["Hiển thị trạng thái mới của đề nghị"]:::fe
    U --> E(((" "))):::stop
    classDef start fill:#1f2937,stroke:#1f2937,color:#ffffff
    classDef stop fill:#ffffff,stroke:#1f2937,stroke-width:3px
    classDef user fill:#e8f0fe,stroke:#3b6fd4,color:#12284d
    classDef fe fill:#e7f6ee,stroke:#2f8f5b,color:#103b25
    classDef be fill:#fff6dd,stroke:#b7791f,color:#4a3204
    classDef err fill:#fdeceb,stroke:#c0392b,color:#6e1710
```

*Hình 9.14 – Từ chối đề nghị (BQT) và hủy đề nghị (cư dân). Ảnh PNG: [9.14.png](UML/05_Activity/png/9.14.png)*

### 9.15 Tạo và cập nhật khoản thu

*Mã nguồn:* FeeForm.jsx · FeeCategoryController.create() / update() · FeeCategoryService.create() / update() — vai trò ACCOUNTANT, BQT

Khoản bắt buộc (MANDATORY) chỉ tính theo diện tích (PER_AREA) hoặc cố định (FIXED) và phải có đơn giá, chu kỳ, hạn nộp. Khoản tự nguyện (VOLUNTARY) luôn là MANUAL, hệ thống tự đặt đơn giá = 0, chu kỳ ONE_TIME, không có hạn nộp. Khi tạo mới, kiểm tra trùng mã chạy ngay sau bước kiểm tra định dạng mã, trước khi trả các lỗi validation khác.

```mermaid
flowchart TD
    S((" ")):::start --> A1["Kế toán / BQT nhập mã, tên, loại khoản thu,<br/>cách tính, đơn giá, chu kỳ, hạn nộp"]:::user
    A1 --> D1{"validateFee<br/>ở FE đạt?"}
    D1 -- "Không" --> X1("Hiển thị lỗi từng trường<br/>(không gọi API)"):::err
    D1 -- "Đạt" --> D2{"Tạo mới hay<br/>cập nhật?"}
    D2 -- "Tạo mới" --> C1["POST /fee-categories"]:::fe
    D2 -- "Cập nhật" --> U1["PUT /fee-categories/{id}"]:::fe

    C1 --> C2{"Mã (đã trim + IN HOA)<br/>đã tồn tại?"}
    C2 -- "Có" --> XC1("409 DUPLICATE"):::err
    C2 -- "Chưa" --> V

    U1 --> U2{"Tìm thấy<br/>khoản thu?"}
    U2 -- "Không" --> XU1("404 NOT_FOUND"):::err
    U2 -- "Có" --> V

    V{{"Kiểm tra chung đạt?<br/>tên không rỗng · mô tả tối đa 1000 ký tự<br/>· mã khớp [A-Z0-9_]{2,30} · có feeKind và calculationMethod"}}
    V -- "Không" --> XV("400 VALIDATION_ERROR<br/>kèm errors theo từng trường"):::err
    V -- "Có" --> K{"feeKind?"}
    K -- "MANDATORY" --> M1{{"Cách tính PER_AREA hoặc FIXED,<br/>0 < đơn giá ≤ 1 tỷ (tối đa 2 số lẻ),<br/>có chu kỳ, hạn nộp 1–28?"}}
    M1 -- "Không" --> XV
    K -- "VOLUNTARY" --> M2{"Cách tính<br/>là MANUAL?"}
    M2 -- "Không" --> XV
    M2 -- "Có" --> M3["Chuẩn hóa: unitPrice = 0,<br/>billingCycle = ONE_TIME, dueDay = null"]:::be
    M1 -- "Có" --> W{"Tạo mới hay<br/>cập nhật?"}
    M3 --> W

    W -- "Tạo mới" --> C3["Lưu FeeCategory, active = true"]:::be
    C3 --> C4["201 FeeCategoryResponse"]:::be

    W -- "Cập nhật" --> U3{"Mã trùng với<br/>khoản thu khác?"}
    U3 -- "Có" --> XU2("409 DUPLICATE"):::err
    U3 -- "Không" --> U4{"Khoản thu đã phát sinh công nợ và<br/>đổi mã, loại, cách tính hoặc chu kỳ?"}
    U4 -- "Có" --> XU3("409 HAS_TRANSACTIONS<br/>suggestedAction: CREATE_NEW"):::err
    U4 -- "Không" --> U5["Cập nhật các trường, lưu"]:::be
    U5 --> U6["200 FeeCategoryResponse"]:::be

    C4 --> F["Đóng form, tải lại danh mục khoản thu"]:::fe
    U6 --> F
    F --> E(((" "))):::stop
    classDef start fill:#1f2937,stroke:#1f2937,color:#ffffff
    classDef stop fill:#ffffff,stroke:#1f2937,stroke-width:3px
    classDef user fill:#e8f0fe,stroke:#3b6fd4,color:#12284d
    classDef fe fill:#e7f6ee,stroke:#2f8f5b,color:#103b25
    classDef be fill:#fff6dd,stroke:#b7791f,color:#4a3204
    classDef err fill:#fdeceb,stroke:#c0392b,color:#6e1710
```

*Hình 9.15 – Tạo và cập nhật khoản thu. Ảnh PNG: [9.15.png](UML/05_Activity/png/9.15.png)*

### 9.16 Tính thử phí cho một hộ

*Mã nguồn:* FeePreview.jsx · FeeCalculationController.preview() · FeeCalculationService.preview() — vai trò ACCOUNTANT, BQT

Chỉ tính và trả kết quả để xem trước, không ghi gì vào DB (transaction readOnly). Số tiền làm tròn tới đồng theo HALF_UP.

```mermaid
flowchart TD
    S((" ")):::start --> A1["Người dùng mở Tính thử trên một khoản thu<br/>và chọn hộ gia đình"]:::user
    A1 --> D1{"Đã chọn hộ?"}
    D1 -- "Chưa" --> X1("Báo: Chọn hộ cần tính phí<br/>(không gọi API)"):::err
    D1 -- "Rồi" --> A2["POST /fee-calculation/preview<br/>body: householdId, feeCategoryId"]:::fe
    A2 --> D2{"Hai id có giá trị<br/>và lớn hơn 0?"}
    D2 -- "Không" --> X2("400 VALIDATION_ERROR"):::err
    D2 -- "Có" --> D3{"Tìm thấy hộ?"}
    D3 -- "Không" --> X3("404 NOT_FOUND"):::err
    D3 -- "Có" --> D4{"Hộ đang<br/>ACTIVE?"}
    D4 -- "Không" --> X4("422 HOUSEHOLD_INACTIVE"):::err
    D4 -- "Có" --> D5{"Tìm thấy<br/>khoản thu?"}
    D5 -- "Không" --> X5("404 NOT_FOUND"):::err
    D5 -- "Có" --> D6{"Khoản thu<br/>đang active?"}
    D6 -- "Không" --> X6("422 FEE_INACTIVE"):::err
    D6 -- "Có" --> D7{"Là khoản<br/>VOLUNTARY?"}
    D7 -- "Có" --> X7("422 FEE_NOT_BILLABLE"):::err
    D7 -- "Không" --> D8{"Cách tính?"}
    D8 -- "PER_AREA" --> D9{"Hộ có<br/>diện tích?"}
    D9 -- "Không" --> X8("422 MISSING_AREA"):::err
    D9 -- "Có" --> A3["amount = làm tròn(area × unitPrice)<br/>formula = area x unitPrice"]:::be
    D8 -- "FIXED" --> A4["amount = làm tròn(unitPrice)<br/>formula = unitPrice"]:::be
    D8 -- "MANUAL" --> X9("422 FEE_NOT_BILLABLE"):::err
    A3 --> A5["200 FeeCalculationPreviewResponse:<br/>hộ, khoản thu, area, unitPrice, amount, formula"]:::be
    A4 --> A5
    A5 --> A6["Hiển thị công thức và số tiền tính thử"]:::fe
    A6 --> E(((" "))):::stop
    classDef start fill:#1f2937,stroke:#1f2937,color:#ffffff
    classDef stop fill:#ffffff,stroke:#1f2937,stroke-width:3px
    classDef user fill:#e8f0fe,stroke:#3b6fd4,color:#12284d
    classDef fe fill:#e7f6ee,stroke:#2f8f5b,color:#103b25
    classDef be fill:#fff6dd,stroke:#b7791f,color:#4a3204
    classDef err fill:#fdeceb,stroke:#c0392b,color:#6e1710
```

*Hình 9.16 – Tính thử phí cho một hộ. Ảnh PNG: [9.16.png](UML/05_Activity/png/9.16.png)*

### 9.17 Quản lý kỳ thu: tạo, sửa, xóa

*Mã nguồn:* PeriodForm.jsx · PeriodDetailPage.jsx · BillingPeriodController · BillingPeriodService.create() / update() / delete() — vai trò ACCOUNTANT, BQT

Kỳ thu mới luôn ở trạng thái OPEN và chưa lập danh sách. Sau khi đã lập danh sách khoản phải thu (generatedAt khác null) thì không được sửa hay xóa kỳ nữa.

```mermaid
flowchart TD
    S((" ")):::start --> D0{"Thao tác?"}
    D0 -- "Tạo" --> C0["Nhập mã, tên, ngày bắt đầu, ngày kết thúc"]:::user
    C0 --> C1["POST /billing-periods"]:::fe
    C1 --> C2{"@Valid đạt và endDate<br/>không trước startDate?"}
    C2 -- "Không" --> XC1("400 VALIDATION_ERROR"):::err
    C2 -- "Có" --> C3{"Mã kỳ thu<br/>đã tồn tại?"}
    C3 -- "Có" --> XC2("409 DUPLICATE (code)"):::err
    C3 -- "Chưa" --> C4{"Khoảng ngày chồng lấn<br/>kỳ thu khác?"}
    C4 -- "Có" --> XC3("422 PERIOD_OVERLAP<br/>kèm id và mã kỳ bị chồng"):::err
    C4 -- "Không" --> C5["Lưu BillingPeriod: status = OPEN,<br/>generatedAt = null, closedAt = null"]:::be
    C5 --> C6["201 BillingPeriodResponse"]:::be
    C6 --> C7["Chuyển tới /ky-thu/{id}"]:::fe

    D0 -- "Sửa" --> U0["Sửa mã, tên hoặc khoảng ngày"]:::user
    U0 --> U1["PUT /billing-periods/{id}"]:::fe
    U1 --> U2["Khóa dòng kỳ thu (FOR UPDATE)"]:::be
    U2 --> U3{"Tìm thấy<br/>kỳ thu?"}
    U3 -- "Không" --> XU1("404 NOT_FOUND"):::err
    U3 -- "Có" --> U4{"Kỳ đã lập<br/>danh sách?"}
    U4 -- "Có" --> XU2("409 ALREADY_GENERATED"):::err
    U4 -- "Chưa" --> U5{"Khoảng ngày hợp lệ, mã không trùng,<br/>không chồng lấn kỳ khác?"}
    U5 -- "Không" --> XU3("400 VALIDATION_ERROR, 409 DUPLICATE<br/>hoặc 422 PERIOD_OVERLAP"):::err
    U5 -- "Có" --> U6["Cập nhật code, name, startDate, endDate<br/>(giữ nguyên status và các mốc lập / đóng)"]:::be
    U6 --> U7["200 BillingPeriodResponse"]:::be
    U7 --> U8["Tải lại chi tiết kỳ thu"]:::fe

    D0 -- "Xóa" --> R0["Bấm Xóa kỳ thu và xác nhận"]:::user
    R0 --> R1["DELETE /billing-periods/{id}"]:::fe
    R1 --> R2["Khóa dòng kỳ thu (FOR UPDATE)"]:::be
    R2 --> R3{"Tìm thấy<br/>kỳ thu?"}
    R3 -- "Không" --> XR1("404 NOT_FOUND"):::err
    R3 -- "Có" --> R4{"Kỳ đã lập<br/>danh sách?"}
    R4 -- "Có" --> XR2("409 ALREADY_GENERATED"):::err
    R4 -- "Chưa" --> R5["Xóa bản ghi kỳ thu"]:::be
    R5 --> R6["204 No Content"]:::be
    R6 --> R7["Chuyển về /ky-thu"]:::fe

    C7 --> E(((" "))):::stop
    U8 --> E
    R7 --> E
    classDef start fill:#1f2937,stroke:#1f2937,color:#ffffff
    classDef stop fill:#ffffff,stroke:#1f2937,stroke-width:3px
    classDef user fill:#e8f0fe,stroke:#3b6fd4,color:#12284d
    classDef fe fill:#e7f6ee,stroke:#2f8f5b,color:#103b25
    classDef be fill:#fff6dd,stroke:#b7791f,color:#4a3204
    classDef err fill:#fdeceb,stroke:#c0392b,color:#6e1710
```

*Hình 9.17 – Quản lý kỳ thu: tạo, sửa, xóa. Ảnh PNG: [9.17.png](UML/05_Activity/png/9.17.png)*

### 9.18 Lập danh sách khoản phải thu cho kỳ thu

*Mã nguồn:* PeriodDetailPage.jsx perform() · BillingGenerationController.generate() · BillingGenerationService.generate() · ReceivableRepository — vai trò ACCOUNTANT, BQT

Khoản thu đủ điều kiện: MANDATORY, đang active, chu kỳ MONTHLY hoặc ONE_TIME chưa từng phát sinh công nợ. Mỗi hộ ACTIVE nhận một khoản phải thu cho mỗi khoản thu đủ điều kiện; khoản PER_AREA bị bỏ qua với hộ chưa có diện tích (MISSING_AREA). Xem trước (dryRun) và lập thật dùng chung một đường xử lý, chỉ khác ở bước ghi.

```mermaid
flowchart TD
    S((" ")):::start --> A1["Người dùng bấm Xem trước<br/>trên trang chi tiết kỳ thu"]:::user
    A1 --> A2["POST /billing-periods/{id}/generate?dryRun=true"]:::fe
    A2 --> B0
    B0["BillingGenerationService.generate:<br/>khóa dòng kỳ thu (FOR UPDATE)"]:::be --> D1{"Tìm thấy<br/>kỳ thu?"}
    D1 -- "Không" --> X1("404 NOT_FOUND"):::err
    D1 -- "Có" --> D2{"Kỳ đã<br/>CLOSED?"}
    D2 -- "Có" --> X2("422 PERIOD_CLOSED"):::err
    D2 -- "Không" --> D3{"Kỳ đã lập<br/>danh sách?"}
    D3 -- "Có" --> X3("409 ALREADY_GENERATED"):::err
    D3 -- "Chưa" --> B1["Khóa các khoản thu MANDATORY đang active<br/>(FOR UPDATE)"]:::be
    B1 --> D4{"Có khoản thu<br/>đủ điều kiện?"}
    D4 -- "Không" --> X4("422 NO_ACTIVE_FEE"):::err
    D4 -- "Có" --> B2["Tính theo từng khoản thu: số khoản phải thu, tổng tiền<br/>và danh sách bị bỏ qua vì thiếu diện tích"]:::be
    B2 --> D5{"Số khoản phải thu<br/>sinh được = 0?"}
    D5 -- "Có" --> X5("422 NOTHING_TO_GENERATE<br/>kèm danh sách skipped"):::err
    D5 -- "Không" --> B3["Đếm số hộ được lập, số hộ INACTIVE,<br/>cộng tổng tiền"]:::be
    B3 --> D6{"dryRun?"}
    D6 -- "false" --> B4["INSERT ... SELECT hàng loạt vào receivable:<br/>amount_due, due_date = ngày due_day của tháng bắt đầu kỳ"]:::be
    B4 --> D7{"Số dòng INSERT khớp<br/>số đã tính?"}
    D7 -- "Không" --> X6("500 IllegalStateException<br/>rollback toàn bộ"):::err
    D7 -- "Có" --> B5["Đánh dấu kỳ: generatedAt = now,<br/>generatedBy = người dùng; lưu"]:::be
    D6 -- "true" --> P1["200 BillingGenerationResponse (dryRun = true)<br/>không ghi dữ liệu"]:::be
    P1 --> P2["Hiển thị bản xem trước: số khoản, số hộ, tổng tiền,<br/>theo từng khoản thu, các hộ bị bỏ qua"]:::fe
    P2 --> D8{"Người dùng<br/>xác nhận lập?"}
    D8 -- "Hủy" --> E(((" "))):::stop
    D8 -- "Xác nhận" --> P3["POST /billing-periods/{id}/generate"]:::fe
    P3 -. "chạy lại toàn bộ kiểm tra" .-> B0
    B5 --> G1["200 BillingGenerationResponse (dryRun = false)"]:::be
    G1 --> G2["Thông báo đã lập danh sách,<br/>GET /billing-periods/{id} để tải lại tổng hợp"]:::fe
    G2 --> E
    classDef start fill:#1f2937,stroke:#1f2937,color:#ffffff
    classDef stop fill:#ffffff,stroke:#1f2937,stroke-width:3px
    classDef user fill:#e8f0fe,stroke:#3b6fd4,color:#12284d
    classDef fe fill:#e7f6ee,stroke:#2f8f5b,color:#103b25
    classDef be fill:#fff6dd,stroke:#b7791f,color:#4a3204
    classDef err fill:#fdeceb,stroke:#c0392b,color:#6e1710
```

*Hình 9.18 – Lập danh sách khoản phải thu cho kỳ thu. Ảnh PNG: [9.18.png](UML/05_Activity/png/9.18.png)*

### 9.19 Đóng sổ và mở lại kỳ thu

*Mã nguồn:* PeriodDetailPage.jsx · BillingPeriodController.updateStatus() · BillingPeriodService.updateStatus() — chỉ vai trò BQT

Thao tác có tính idempotent: gửi lại trạng thái đang có sẽ trả 200 mà không thay đổi gì. Kỳ đã CLOSED thì không lập danh sách được nữa (PERIOD_CLOSED).

```mermaid
flowchart TD
    S((" ")):::start --> A1["BQT bấm Đóng sổ hoặc Mở lại<br/>và xác nhận"]:::user
    A1 --> A2["PATCH /billing-periods/{id}/status<br/>body: status = CLOSED hoặc OPEN"]:::fe
    A2 --> A3["Khóa dòng kỳ thu (FOR UPDATE)"]:::be
    A3 --> D1{"Tìm thấy<br/>kỳ thu?"}
    D1 -- "Không" --> X1("404 NOT_FOUND"):::err
    D1 -- "Có" --> D2{"Trạng thái yêu cầu trùng<br/>trạng thái hiện tại?"}
    D2 -- "Có" --> OK
    D2 -- "Không" --> D3{"Trạng thái<br/>yêu cầu?"}
    D3 -- "CLOSED" --> D4{"Kỳ đã lập<br/>danh sách?"}
    D4 -- "Chưa" --> X2("422 PERIOD_NOT_GENERATED"):::err
    D4 -- "Rồi" --> A4["status = CLOSED, closedAt = now,<br/>closedBy = BQT hiện tại"]:::be
    D3 -- "OPEN" --> A5["status = OPEN,<br/>closedAt = null, closedBy = null"]:::be
    A4 --> OK["200 BillingPeriodResponse"]:::be
    A5 --> OK
    OK --> A6["GET /billing-periods/{id},<br/>hiển thị trạng thái mới"]:::fe
    A6 --> E(((" "))):::stop
    classDef start fill:#1f2937,stroke:#1f2937,color:#ffffff
    classDef stop fill:#ffffff,stroke:#1f2937,stroke-width:3px
    classDef user fill:#e8f0fe,stroke:#3b6fd4,color:#12284d
    classDef fe fill:#e7f6ee,stroke:#2f8f5b,color:#103b25
    classDef be fill:#fff6dd,stroke:#b7791f,color:#4a3204
    classDef err fill:#fdeceb,stroke:#c0392b,color:#6e1710
```

*Hình 9.19 – Đóng sổ và mở lại kỳ thu. Ảnh PNG: [9.19.png](UML/05_Activity/png/9.19.png)*

### 9.20 Quản lý danh mục căn hộ (US-38)

*Mã nguồn:* ApartmentsPage.jsx · ApartmentForm.jsx · ApartmentController · ApartmentService — BQT ghi, BQT/ACCOUNTANT xem

Căn hộ là danh mục độc lập. Hộ gia đình chọn căn hộ từ danh mục này khi được tạo (xem 9.6), nên mỗi số căn hộ chỉ tồn tại một lần.

![Sơ đồ hoạt động 9.20 – Quản lý danh mục căn hộ (US-38)](UML/05_Activity/png/9.20.png)

*Hình 9.20 – Quản lý danh mục căn hộ (US-38). Mã nguồn sơ đồ (Mermaid): [ActivityDiagram_DayDu.md](UML/05_Activity/ActivityDiagram_DayDu.md), mục 9.20*

### 9.21 Thu tiền mặt và lập phiếu thu (US-15)

*Mã nguồn:* CashPaymentPage.jsx · PaymentController.payCash() · PaymentService.payCash() — ACCOUNTANT, BQT

Các khoản phải thu được khóa theo thứ tự id tăng dần (SELECT … FOR UPDATE) để hai người thu không thu trùng cùng một khoản. Mỗi khoản gửi kèm expectedVersion để phát hiện dữ liệu đã bị người khác thay đổi. Màn hình liệt kê mọi khoản còn nợ của hộ ở tất cả các kỳ, không chọn kỳ riêng.

![Sơ đồ hoạt động 9.21 – Thu tiền mặt và lập phiếu thu (US-15)](UML/05_Activity/png/9.21.png)

*Hình 9.21 – Thu tiền mặt và lập phiếu thu (US-15). Mã nguồn sơ đồ (Mermaid): [ActivityDiagram_DayDu.md](UML/05_Activity/ActivityDiagram_DayDu.md), mục 9.21*

### 9.22 Theo dõi công nợ theo kỳ thu (US-16)

*Mã nguồn:* DebtTrackingPage.jsx · DebtTrackingController · DebtTrackingService — ACCOUNTANT, BQT

![Sơ đồ hoạt động 9.22 – Theo dõi công nợ theo kỳ thu (US-16)](UML/05_Activity/png/9.22.png)

*Hình 9.22 – Theo dõi công nợ theo kỳ thu (US-16). Mã nguồn sơ đồ (Mermaid): [ActivityDiagram_DayDu.md](UML/05_Activity/ActivityDiagram_DayDu.md), mục 9.22*

### 9.23 Cư dân xem công nợ và lịch sử thanh toán (US-17)

*Mã nguồn:* MyFinancePage.jsx · MeController (/me/receivables, /me/receivables/summary, /me/payments) · MeFinanceService (resolveLinkedHousehold) — RESIDENT

Hộ luôn được xác định từ tài khoản đăng nhập (residentId → household), không nhận householdId từ client.

![Sơ đồ hoạt động 9.23 – Cư dân xem công nợ và lịch sử thanh toán (US-17)](UML/05_Activity/png/9.23.png)

*Hình 9.23 – Cư dân xem công nợ và lịch sử thanh toán (US-17). Mã nguồn sơ đồ (Mermaid): [ActivityDiagram_DayDu.md](UML/05_Activity/ActivityDiagram_DayDu.md), mục 9.23*

### 9.24 Cấu hình tài khoản nhận tiền và xem thông tin chuyển khoản / QR (US-21)

*Mã nguồn:* BankConfigPage.jsx · PaymentInfoPage.jsx · PaymentConfigController · MePaymentController · PaymentInfoService

Hệ thống chỉ hiển thị thông tin để cư dân tự chuyển khoản. Việc xác nhận một giao dịch chuyển khoản (US-22) chưa được làm, kế toán vẫn ghi nhận bằng phiếu thu.

![Sơ đồ hoạt động 9.24 – Cấu hình tài khoản nhận tiền và xem thông tin chuyển khoản / QR (US-21)](UML/05_Activity/png/9.24.png)

*Hình 9.24 – Cấu hình tài khoản nhận tiền và xem thông tin chuyển khoản / QR (US-21). Mã nguồn sơ đồ (Mermaid): [ActivityDiagram_DayDu.md](UML/05_Activity/ActivityDiagram_DayDu.md), mục 9.24*

### 9.25 Đợt vận động và ghi nhận đóng góp (US-18)

*Mã nguồn:* DonationCampaignsPage.jsx · DonationCampaignDetailPage.jsx · DonationForm.jsx · DonationCampaignController · DonationCampaignService — BQT, ACCOUNTANT

![Sơ đồ hoạt động 9.25 – Đợt vận động và ghi nhận đóng góp (US-18)](UML/05_Activity/png/9.25.png)

*Hình 9.25 – Đợt vận động và ghi nhận đóng góp (US-18). Mã nguồn sơ đồ (Mermaid): [ActivityDiagram_DayDu.md](UML/05_Activity/ActivityDiagram_DayDu.md), mục 9.25*

### 9.26 Thống kê đóng góp và lập biên bản bàn giao (US-36)

*Mã nguồn:* DonationStatisticsPage.jsx · DonationStatisticsController · DonationHandoverController · DonationHandoverService

![Sơ đồ hoạt động 9.26 – Thống kê đóng góp và lập biên bản bàn giao (US-36)](UML/05_Activity/png/9.26.png)

*Hình 9.26 – Thống kê đóng góp và lập biên bản bàn giao (US-36). Mã nguồn sơ đồ (Mermaid): [ActivityDiagram_DayDu.md](UML/05_Activity/ActivityDiagram_DayDu.md), mục 9.26*

### 9.27 Cấu hình đơn giá và nhập khoản thu hộ điện, nước, internet (US-29)

*Mã nguồn:* UtilityChargesPage.jsx · UtilityRateController · UtilityChargeController · UtilityChargeService · UtilityImportService — ACCOUNTANT, BQT (chỉ BQT cấu hình đơn giá)

Nhập tay (PUT, cả lô một transaction) và nhập Excel (POST .../import) xử lý lỗi khác nhau: nhập tay gặp lỗi ở bất kỳ dòng nào thì cả lô thất bại; nhập Excel ghi lỗi theo từng dòng, các dòng hợp lệ vẫn được lưu.

![Sơ đồ hoạt động 9.27 – Cấu hình đơn giá và nhập khoản thu hộ điện, nước, internet (US-29)](UML/05_Activity/png/9.27.png)

*Hình 9.27 – Cấu hình đơn giá và nhập khoản thu hộ điện, nước, internet (US-29). Mã nguồn sơ đồ (Mermaid): [ActivityDiagram_DayDu.md](UML/05_Activity/ActivityDiagram_DayDu.md), mục 9.27*

### 9.28 Gửi thông báo thu phí cho một kỳ (US-24)

*Mã nguồn:* PeriodNotifications.jsx · BillingNotificationController.sendFeeNotices() · NotificationService (dispatch, attemptDelivery) · NotificationChannel (InAppNotificationChannel)

Thông báo được ghi vào hệ thống qua kênh trong ứng dụng (InAppNotificationChannel). Một hộ được coi là không liên lạc được khi không có tài khoản cư dân đang hoạt động và chủ hộ không có số điện thoại. Đối tượng nhận là các hộ ACTIVE có tổng phải thu bắt buộc của kỳ > 0 (kể cả hộ đã nộp đủ).

![Sơ đồ hoạt động 9.28 – Gửi thông báo thu phí cho một kỳ (US-24)](UML/05_Activity/png/9.28.png)

*Hình 9.28 – Gửi thông báo thu phí cho một kỳ (US-24). Mã nguồn sơ đồ (Mermaid): [ActivityDiagram_DayDu.md](UML/05_Activity/ActivityDiagram_DayDu.md), mục 9.28*

### 9.29 Nhắc nợ và gửi lại thông báo lỗi (US-25)

*Mã nguồn:* PeriodNotifications.jsx · NotificationBatchDetailPage.jsx · BillingNotificationController.sendDebtReminders() · NotificationController.retry()

![Sơ đồ hoạt động 9.29 – Nhắc nợ và gửi lại thông báo lỗi (US-25)](UML/05_Activity/png/9.29.png)

*Hình 9.29 – Nhắc nợ và gửi lại thông báo lỗi (US-25). Mã nguồn sơ đồ (Mermaid): [ActivityDiagram_DayDu.md](UML/05_Activity/ActivityDiagram_DayDu.md), mục 9.29*

### 9.30 Gửi thông báo chung (US-26)

*Mã nguồn:* NotificationsPage.jsx · BroadcastForm.jsx · NotificationController.broadcast() — BQT

![Sơ đồ hoạt động 9.30 – Gửi thông báo chung (US-26)](UML/05_Activity/png/9.30.png)

*Hình 9.30 – Gửi thông báo chung (US-26). Mã nguồn sơ đồ (Mermaid): [ActivityDiagram_DayDu.md](UML/05_Activity/ActivityDiagram_DayDu.md), mục 9.30*

### 9.31 Cư dân xem thông báo (US-27)

*Mã nguồn:* MyNotificationsPage.jsx · MeNotificationController · ResidentNotificationService — RESIDENT

![Sơ đồ hoạt động 9.31 – Cư dân xem thông báo (US-27)](UML/05_Activity/png/9.31.png)

*Hình 9.31 – Cư dân xem thông báo (US-27). Mã nguồn sơ đồ (Mermaid): [ActivityDiagram_DayDu.md](UML/05_Activity/ActivityDiagram_DayDu.md), mục 9.31*

### 9.32 Cư dân gửi góp ý / phản ánh (US-33)

*Mã nguồn:* FeedbackPage.jsx · MeFeedbackController · FeedbackService.create() · CurrentHouseholdResolver — RESIDENT

Service có hỗ trợ người gửi là BQT/ACCOUNTANT nhưng SecurityConfig chỉ mở /me/feedbacks cho RESIDENT, nên hiện chỉ cư dân gửi được.

![Sơ đồ hoạt động 9.32 – Cư dân gửi góp ý / phản ánh (US-33)](UML/05_Activity/png/9.32.png)

*Hình 9.32 – Cư dân gửi góp ý / phản ánh (US-33). Mã nguồn sơ đồ (Mermaid): [ActivityDiagram_DayDu.md](UML/05_Activity/ActivityDiagram_DayDu.md), mục 9.32*

### 9.33 Ban quản trị xử lý góp ý

*Mã nguồn:* FeedbackDetailPage.jsx · FeedbackController · FeedbackService.respond() / updateStatus() — chỉ BQT

![Sơ đồ hoạt động 9.33 – Ban quản trị xử lý góp ý](UML/05_Activity/png/9.33.png)

*Hình 9.33 – Ban quản trị xử lý góp ý. Mã nguồn sơ đồ (Mermaid): [ActivityDiagram_DayDu.md](UML/05_Activity/ActivityDiagram_DayDu.md), mục 9.33*

### 9.34 Tổng quan và báo cáo thu phí (US-34, US-35)

*Mã nguồn:* FeeDashboardPage.jsx · FeeReportPage.jsx · DashboardController · FeeReportController · FeeStatisticsService · FeeReportService

![Sơ đồ hoạt động 9.34 – Tổng quan và báo cáo thu phí (US-34, US-35)](UML/05_Activity/png/9.34.png)

*Hình 9.34 – Tổng quan và báo cáo thu phí (US-34, US-35). Mã nguồn sơ đồ (Mermaid): [ActivityDiagram_DayDu.md](UML/05_Activity/ActivityDiagram_DayDu.md), mục 9.34*

### 9.35 Cơ quan chức năng tra cứu xác thực cư trú (US-07)

*Mã nguồn:* AuthorityLookupPage.jsx · AuthorityHouseholdPage.jsx · AuthorityResidentPage.jsx · AuthorityController · AuthorityService · ReportAccessLogService — AUTHORITY

Mỗi lượt tra cứu hoặc xem chi tiết thành công đều ghi một dòng report_access_log (US-07 AC4) trước khi trả dữ liệu, kể cả khi tra cứu không có kết quả; ghi nhật ký lỗi thì yêu cầu thất bại.

![Sơ đồ hoạt động 9.35 – Cơ quan chức năng tra cứu xác thực cư trú (US-07)](UML/05_Activity/png/9.35.png)

*Hình 9.35 – Cơ quan chức năng tra cứu xác thực cư trú (US-07). Mã nguồn sơ đồ (Mermaid): [ActivityDiagram_DayDu.md](UML/05_Activity/ActivityDiagram_DayDu.md), mục 9.35*

### 9.36 Báo cáo cư trú, biến động và phòng cháy chữa cháy (US-37)

*Mã nguồn:* ResidenceReportPage.jsx · AuthorityReportController · AuthorityReportService · ReportAccessLogService — AUTHORITY, BQT

![Sơ đồ hoạt động 9.36 – Báo cáo cư trú, biến động và phòng cháy chữa cháy (US-37)](UML/05_Activity/png/9.36.png)

*Hình 9.36 – Báo cáo cư trú, biến động và phòng cháy chữa cháy (US-37). Mã nguồn sơ đồ (Mermaid): [ActivityDiagram_DayDu.md](UML/05_Activity/ActivityDiagram_DayDu.md), mục 9.36*

### 9.37 Tự động lập kỳ thu và danh sách phải thu hằng tháng

*Mã nguồn:* MonthlyAutoBillingScheduler (cron 0 0 0 1 * *, Asia/Ho_Chi_Minh) · MonthlyAutoBillingService · ParkingBillingService.generateLenient() · NotificationService.sendFeeNotices()

Phí gửi xe (US-28) được lập ngay sau khi lập khoản phải thu và trước khi gửi thông báo thu phí, cùng transaction với việc lập kỳ thu, nên số tiền trong thông báo đã gồm phí gửi xe (bản sửa sau commit b638120). Bước này chỉ chạy khi lượt chạy này vừa lập được khoản phải thu; lỗi nghiệp vụ của một hộ chỉ ghi log và đếm vào failedCount.

![Sơ đồ hoạt động 9.37 – Tự động lập kỳ thu và danh sách phải thu hằng tháng](UML/05_Activity/png/9.37.png)

*Hình 9.37 – Tự động lập kỳ thu và danh sách phải thu hằng tháng. Mã nguồn sơ đồ (Mermaid): [ActivityDiagram_DayDu.md](UML/05_Activity/ActivityDiagram_DayDu.md), mục 9.37*

### 9.38 Yêu cầu sửa chữa (US-31, US-32)

*Mã nguồn:* RepairRequestsPage.jsx · RepairRequestDetailPage.jsx · ServiceBits.jsx (RepairForm, RepairAttachment) · MeRepairRequestController · RepairRequestController · RepairRequestService · CurrentHouseholdResolver · NotificationService.notifyHousehold() — RESIDENT gửi và theo dõi; BQT, ACCOUNTANT xử lý

Hộ và người gửi lấy từ tài khoản đăng nhập. Nội dung yêu cầu chỉ ghi một lần lúc tạo; mỗi lần đổi trạng thái thêm một dòng vào repair_request_history. DONE và REJECTED là trạng thái kết thúc. Ảnh sự cố được tải lên trước (bảng repair_attachment), tối đa 5 ảnh cho một yêu cầu; mọi tài khoản cư dân cùng hộ xem được yêu cầu và ảnh của hộ.

![Sơ đồ hoạt động 9.38 – Yêu cầu sửa chữa (US-31, US-32)](UML/05_Activity/png/9.38.png)

*Hình 9.38 – Yêu cầu sửa chữa (US-31, US-32). Mã nguồn sơ đồ (Mermaid): [ActivityDiagram_DayDu.md](UML/05_Activity/ActivityDiagram_DayDu.md), mục 9.38*

### 9.39 Đăng ký gửi xe (US-30, US-28)

*Mã nguồn:* VehiclesPage.jsx · ServiceBits.jsx (VehicleForm, VehicleReviewModal) · UtilityChargesPage.jsx · MeVehicleController · VehicleController · VehicleService · UtilityChargeController · ParkingBillingService · CurrentHouseholdResolver · NotificationService.notifyHousehold() — RESIDENT đăng ký và hủy; BQT, ACCOUNTANT duyệt, đổi chỗ để xe, lập phí gửi xe

Mức phí tháng của từng loại xe đọc từ utility_rate (PARKING_MOTORBIKE, PARKING_CAR, PARKING_BICYCLE đang bật, đã cộng VAT); tổng phí tháng của hộ chỉ tính xe ACTIVE. Cư dân tự hủy thì không gửi thông báo và không ghi đè người duyệt. Phí gửi xe của kỳ được lập từ các xe ACTIVE (US-28) khi BQT / Kế toán bấm “Lấy từ đăng ký gửi xe” ở /thu-ho; tác vụ đầu tháng (9.37) cũng chạy bước này.

![Sơ đồ hoạt động 9.39 – Đăng ký gửi xe (US-30, US-28)](UML/05_Activity/png/9.39.png)

*Hình 9.39 – Đăng ký gửi xe (US-30, US-28). Mã nguồn sơ đồ (Mermaid): [ActivityDiagram_DayDu.md](UML/05_Activity/ActivityDiagram_DayDu.md), mục 9.39*

---

## 10. SEQUENCE DIAGRAM

Chương này gồm **40 sơ đồ tuần tự** (10.1 – 10.40) mô tả tương tác giữa trình duyệt, các lớp backend và CSDL. Nguồn gốc của toàn bộ sơ đồ là tệp [UML/06_Sequence/SequenceDiagram_DayDu.md](UML/06_Sequence/SequenceDiagram_DayDu.md); ảnh PNG nằm trong [UML/06_Sequence/png/](UML/06_Sequence/png/).

* Các sơ đồ 10.1 – 10.19 được nhúng dạng Mermaid; các sơ đồ 10.20 – 10.40 được trình bày bằng mô tả và ảnh PNG.
* Sơ đồ 10.2 là luồng xác thực JWT dùng chung; các sơ đồ khác không vẽ lại bước này.
* Số thứ tự 10.1 – 10.37 tương ứng với sơ đồ hoạt động 9.1 – 9.37 (10.10 ứng với 9.10a và 9.10b); 10.38 ứng với phần tổng quan của 9.34; 10.39 và 10.40 ứng với 9.38 và 9.39.

### Danh mục sơ đồ tuần tự

| Mã | Luồng | Trong tài liệu này | Ảnh PNG |
| --- | --- | --- | --- |
| [10.1](#101-đăng-nhập-và-khởi-tạo-phiên) | Đăng nhập và khởi tạo phiên | Sơ đồ Mermaid | [10.1.png](UML/06_Sequence/png/10.1.png) |
| [10.2](#102-xác-thực-jwt-và-phân-quyền-cho-mỗi-request) | Xác thực JWT và phân quyền cho mỗi request | Sơ đồ Mermaid | [10.2.png](UML/06_Sequence/png/10.2.png) |
| [10.3](#103-tạo-tài-khoản-người-dùng) | Tạo tài khoản người dùng | Sơ đồ Mermaid | [10.3.png](UML/06_Sequence/png/10.3.png) |
| [10.4](#104-quản-trị-tài-khoản-đổi-vai-trò-khóa--mở-khóa-đặt-lại-mật-khẩu) | Quản trị tài khoản: đổi vai trò, khóa / mở khóa, đặt lại mật khẩu | Sơ đồ Mermaid | [10.4.png](UML/06_Sequence/png/10.4.png) |
| [10.5](#105-đổi-mật-khẩu) | Đổi mật khẩu | Sơ đồ Mermaid | [10.5.png](UML/06_Sequence/png/10.5.png) |
| [10.6](#106-tạo-hộ-gia-đình-kèm-chủ-hộ) | Tạo hộ gia đình kèm chủ hộ | Sơ đồ Mermaid | [10.6.png](UML/06_Sequence/png/10.6.png) |
| [10.7](#107-đổi-chủ-hộ) | Đổi chủ hộ | Sơ đồ Mermaid | [10.7.png](UML/06_Sequence/png/10.7.png) |
| [10.8](#108-thêm-nhân-khẩu-vào-hộ) | Thêm nhân khẩu vào hộ | Sơ đồ Mermaid | [10.8.png](UML/06_Sequence/png/10.8.png) |
| [10.9](#109-xóa-nhân-khẩu-xóa-mềm) | Xóa nhân khẩu (xóa mềm) | Sơ đồ Mermaid | [10.9.png](UML/06_Sequence/png/10.9.png) |
| [10.10](#1010-ghi-nhận-biến-động-nhân-khẩu) | Ghi nhận biến động nhân khẩu | Sơ đồ Mermaid | [10.10.png](UML/06_Sequence/png/10.10.png) |
| [10.11](#1011-tìm-kiếm-nhanh-hộ-gia-đình-và-nhân-khẩu) | Tìm kiếm nhanh hộ gia đình và nhân khẩu | Sơ đồ Mermaid | [10.11.png](UML/06_Sequence/png/10.11.png) |
| [10.12](#1012-cư-dân-gửi-đề-nghị-cập-nhật-hồ-sơ-tạm-vắng-tạm-trú) | Cư dân gửi đề nghị (cập nhật hồ sơ, tạm vắng, tạm trú) | Sơ đồ Mermaid | [10.12.png](UML/06_Sequence/png/10.12.png) |
| [10.13](#1013-ban-quản-trị-duyệt-đề-nghị) | Ban quản trị duyệt đề nghị | Sơ đồ Mermaid | [10.13.png](UML/06_Sequence/png/10.13.png) |
| [10.14](#1014-từ-chối-đề-nghị-bqt-và-hủy-đề-nghị-cư-dân) | Từ chối đề nghị (BQT) và hủy đề nghị (cư dân) | Sơ đồ Mermaid | [10.14.png](UML/06_Sequence/png/10.14.png) |
| [10.15](#1015-tạo-và-cập-nhật-khoản-thu) | Tạo và cập nhật khoản thu | Sơ đồ Mermaid | [10.15.png](UML/06_Sequence/png/10.15.png) |
| [10.16](#1016-tính-thử-phí-cho-một-hộ) | Tính thử phí cho một hộ | Sơ đồ Mermaid | [10.16.png](UML/06_Sequence/png/10.16.png) |
| [10.17](#1017-quản-lý-kỳ-thu-tạo-sửa-xóa) | Quản lý kỳ thu: tạo, sửa, xóa | Sơ đồ Mermaid | [10.17.png](UML/06_Sequence/png/10.17.png) |
| [10.18](#1018-lập-danh-sách-khoản-phải-thu-cho-kỳ-thu) | Lập danh sách khoản phải thu cho kỳ thu | Sơ đồ Mermaid | [10.18.png](UML/06_Sequence/png/10.18.png) |
| [10.19](#1019-đóng-sổ-và-mở-lại-kỳ-thu) | Đóng sổ và mở lại kỳ thu | Sơ đồ Mermaid | [10.19.png](UML/06_Sequence/png/10.19.png) |
| [10.20](#1020-quản-lý-danh-mục-căn-hộ-us-38) | Quản lý danh mục căn hộ (US-38) | Mô tả + ảnh | [10.20.png](UML/06_Sequence/png/10.20.png) |
| [10.21](#1021-thu-tiền-mặt-và-lập-phiếu-thu-us-15) | Thu tiền mặt và lập phiếu thu (US-15) | Mô tả + ảnh | [10.21.png](UML/06_Sequence/png/10.21.png) |
| [10.22](#1022-theo-dõi-công-nợ-theo-kỳ-thu-us-16) | Theo dõi công nợ theo kỳ thu (US-16) | Mô tả + ảnh | [10.22.png](UML/06_Sequence/png/10.22.png) |
| [10.23](#1023-cư-dân-xem-công-nợ-và-lịch-sử-thanh-toán-us-17) | Cư dân xem công nợ và lịch sử thanh toán (US-17) | Mô tả + ảnh | [10.23.png](UML/06_Sequence/png/10.23.png) |
| [10.24](#1024-xem-thông-tin-chuyển-khoản--qr-us-21) | Xem thông tin chuyển khoản / QR (US-21) | Mô tả + ảnh | [10.24.png](UML/06_Sequence/png/10.24.png) |
| [10.25](#1025-ghi-nhận-đóng-góp-cho-đợt-vận-động-us-18) | Ghi nhận đóng góp cho đợt vận động (US-18) | Mô tả + ảnh | [10.25.png](UML/06_Sequence/png/10.25.png) |
| [10.26](#1026-lập-biên-bản-bàn-giao-tiền-đóng-góp-us-36) | Lập biên bản bàn giao tiền đóng góp (US-36) | Mô tả + ảnh | [10.26.png](UML/06_Sequence/png/10.26.png) |
| [10.27](#1027-nhập-khoản-thu-hộ-bằng-file-excel-us-29) | Nhập khoản thu hộ bằng file Excel (US-29) | Mô tả + ảnh | [10.27.png](UML/06_Sequence/png/10.27.png) |
| [10.28](#1028-gửi-thông-báo-thu-phí-us-24) | Gửi thông báo thu phí (US-24) | Mô tả + ảnh | [10.28.png](UML/06_Sequence/png/10.28.png) |
| [10.29](#1029-nhắc-nợ-và-gửi-lại-us-25) | Nhắc nợ và gửi lại (US-25) | Mô tả + ảnh | [10.29.png](UML/06_Sequence/png/10.29.png) |
| [10.30](#1030-gửi-thông-báo-chung-us-26) | Gửi thông báo chung (US-26) | Mô tả + ảnh | [10.30.png](UML/06_Sequence/png/10.30.png) |
| [10.31](#1031-cư-dân-xem-và-đánh-dấu-đã-đọc-thông-báo-us-27) | Cư dân xem và đánh dấu đã đọc thông báo (US-27) | Mô tả + ảnh | [10.31.png](UML/06_Sequence/png/10.31.png) |
| [10.32](#1032-cư-dân-gửi-góp-ý-us-33) | Cư dân gửi góp ý (US-33) | Mô tả + ảnh | [10.32.png](UML/06_Sequence/png/10.32.png) |
| [10.33](#1033-ban-quản-trị-phản-hồi-và-đổi-trạng-thái-góp-ý) | Ban quản trị phản hồi và đổi trạng thái góp ý | Mô tả + ảnh | [10.33.png](UML/06_Sequence/png/10.33.png) |
| [10.34](#1034-xuất-báo-cáo-thu-phí-us-35) | Xuất báo cáo thu phí (US-35) | Mô tả + ảnh | [10.34.png](UML/06_Sequence/png/10.34.png) |
| [10.35](#1035-cơ-quan-chức-năng-tra-cứu-xác-thực-cư-trú-us-07) | Cơ quan chức năng tra cứu xác thực cư trú (US-07) | Mô tả + ảnh | [10.35.png](UML/06_Sequence/png/10.35.png) |
| [10.36](#1036-báo-cáo-cư-trú-biến-động-pccc-us-37) | Báo cáo cư trú, biến động, PCCC (US-37) | Mô tả + ảnh | [10.36.png](UML/06_Sequence/png/10.36.png) |
| [10.37](#1037-tự-động-lập-kỳ-thu-hằng-tháng) | Tự động lập kỳ thu hằng tháng | Mô tả + ảnh | [10.37.png](UML/06_Sequence/png/10.37.png) |
| [10.38](#1038-tổng-quan-thu-phí-us-34) | Tổng quan thu phí (US-34) | Mô tả + ảnh | [10.38.png](UML/06_Sequence/png/10.38.png) |
| [10.39](#1039-yêu-cầu-sửa-chữa-us-31-us-32) | Yêu cầu sửa chữa (US-31, US-32) | Mô tả + ảnh | [10.39.png](UML/06_Sequence/png/10.39.png) |
| [10.40](#1040-đăng-ký-gửi-xe-us-30-us-28) | Đăng ký gửi xe (US-30, US-28) | Mô tả + ảnh | [10.40.png](UML/06_Sequence/png/10.40.png) |

### 10.1 Đăng nhập và khởi tạo phiên

*Mã nguồn:* LoginPage.jsx · AuthContext.login() · AuthController.login() · AuthService.login() · JwtService.generateToken() · MeController.getMe() · UserService.getMe()

POST /auth/login là endpoint nghiệp vụ duy nhất permitAll (ngoài GET /health và các request OPTIONS). Sau khi nhận token, FE gọi thêm GET /me để lấy hồ sơ đầy đủ (kèm householdId) trước khi coi là đăng nhập thành công.

```mermaid
sequenceDiagram
    autonumber
    actor U as Người dùng
    box rgb(231,246,238) Frontend · React
        participant LP as LoginPage
        participant AC as AuthContext
    end
    box rgb(255,246,221) Backend · Spring Boot
        participant C as AuthController
        participant S as AuthService
        participant PE as PasswordEncoder<br/>(BCrypt)
        participant J as JwtService
        participant GEH as Global<br/>ExceptionHandler
        participant MC as MeController
        participant US as UserService
    end
    box rgb(241,245,249) Spring Data JPA / PostgreSQL
        participant UR as AppUserRepository
    end

    U->>LP: Nhập username, password và bấm Đăng nhập
    LP->>LP: Kiểm tra đã nhập đủ hai trường
    LP->>+AC: login(credentials)
    AC->>+C: POST /auth/login (skipAuth, không gửi token)
    Note over C: @Valid LoginRequest, sai thì 400 VALIDATION_ERROR
    C->>+S: login(request)
    S->>UR: findByUsernameIgnoreCase(username)
    UR-->>S: Optional AppUser
    break Không có user hoặc user.active = false
        S--xGEH: throw InvalidCredentialsException
        GEH-->>AC: 401 INVALID_CREDENTIALS
        AC-->>LP: throw ApiError
        LP-->>U: Sai tài khoản hoặc mật khẩu
    end
    S->>PE: matches(password, user.passwordHash)
    PE-->>S: true / false
    break Mật khẩu không khớp
        S--xGEH: throw InvalidCredentialsException
        GEH-->>AC: 401 INVALID_CREDENTIALS
        AC-->>LP: throw ApiError
        LP-->>U: Sai tài khoản hoặc mật khẩu
    end
    S->>S: user.setLastLoginAt(now)
    S->>J: generateToken(user)
    J-->>S: JWT (sub = username, userId, roles, iat, exp = iat + 28800 s)
    S-->>-C: LoginResponse(accessToken, Bearer, expiresIn, expiresAt, user)
    Note over S,UR: Kết thúc @Transactional: UPDATE app_user SET last_login_at
    C-->>-AC: 200 ApiResponse(data = LoginResponse)
    AC->>AC: sessionStorage: bluemoon_access_token, bluemoon_expires_at
    AC->>+MC: GET /me (Authorization: Bearer token)
    Note over AC,MC: Đi qua JwtAuthenticationFilter (xem SD-02)
    MC->>+US: getMe()
    US->>UR: findByUsernameIgnoreCase(principal.username)
    UR-->>US: AppUser
    US-->>-MC: UserResponse (kèm roles, residentId, householdId)
    MC-->>-AC: 200 ApiResponse(data = UserResponse)
    AC->>AC: Kiểm tra id, roles, active rồi lưu bluemoon_user, setUser, setToken
    AC-->>-LP: user
    LP->>LP: navigate(homeForRoles(user.roles))
    Note over LP: Có vai trò BQT / ACCOUNTANT / RESIDENT / AUTHORITY → "/" (HomePage hiển thị dashboard theo vai trò), còn lại → "/ho-so"
    LP-->>U: Dashboard theo vai trò
```

*Hình 10.1 – Đăng nhập và khởi tạo phiên. Ảnh PNG: [10.1.png](UML/06_Sequence/png/10.1.png)*

### 10.2 Xác thực JWT và phân quyền cho mỗi request

*Mã nguồn:* api/http.js request() · JwtAuthenticationFilter · JwtService · SecurityConfig · GlobalExceptionHandler · AuthContext

Sơ đồ dùng chung cho mọi API cần đăng nhập. Các sơ đồ sau chỉ ghi chú "xem SD-02" thay vì vẽ lại đoạn này.

```mermaid
sequenceDiagram
    autonumber
    box rgb(231,246,238) Frontend · React
        participant P as Trang / Component
        participant H as api/http.js
        participant AC as AuthContext
    end
    box rgb(255,246,221) Backend · Spring Boot
        participant F as JwtAuthentication<br/>Filter
        participant J as JwtService
        participant SC as SecurityFilterChain<br/>(SecurityConfig)
        participant C as Controller
        participant S as Service
        participant GEH as Global<br/>ExceptionHandler
    end
    box rgb(241,245,249) Spring Data JPA / PostgreSQL
        participant UR as AppUserRepository
    end

    P->>+H: api.get / post / put / patch / delete(path, body)
    H->>H: Đọc token từ sessionStorage, gắn Authorization: Bearer
    H->>F: HTTP request (timeout 15 s)
    alt Không có header Bearer
        F->>SC: filterChain.doFilter (chưa xác thực)
    else Có Bearer token
        F->>J: isTokenValid(token)
        J-->>F: true / false (chữ ký HMAC, hạn dùng)
        break Token sai chữ ký hoặc hết hạn
            F-->>H: 401 TOKEN_INVALID
        end
        F->>J: extractUsername(token), extractIssuedAt(token)
        J-->>F: username, iat
        F->>UR: findByUsernameIgnoreCase(username)
        UR-->>F: AppUser kèm roles (EAGER)
        break Không có user, user bị khóa, hoặc iat trước passwordChangedAt
            F-->>H: 401 TOKEN_INVALID
        end
        F->>F: SecurityContext.setAuthentication(principal = AppUser, ROLE_x)
        F->>SC: filterChain.doFilter (đã xác thực)
    end
    SC->>SC: Đối chiếu authorizeHttpRequests theo method + path
    break Endpoint cần đăng nhập nhưng chưa xác thực
        SC-->>H: 401 UNAUTHORIZED (authenticationEntryPoint)
    end
    break Không có vai trò được phép
        SC-->>H: 403 FORBIDDEN (accessDeniedHandler)
    end
    SC->>C: Gọi handler (@Valid body, @AuthenticationPrincipal AppUser)
    C->>S: Gọi nghiệp vụ (@Transactional)
    alt Xử lý thành công
        S-->>C: DTO kết quả
        C-->>H: 2xx ApiResponse(success = true, message, data)
        H-->>P: payload.data
    else Service ném exception
        S--xGEH: exception nghiệp vụ / validation
        GEH-->>H: 4xx ApiErrorResponse(code, message, errors, details)
        H-->>P: throw ApiError(code, status, fields, details)
    end
    opt Phản hồi 401 và token gửi đi vẫn là token hiện tại
        H->>AC: dispatchEvent(bluemoon:session-expired)
        AC->>AC: signOut: xóa token, hạn dùng, user khỏi sessionStorage
        AC-->>P: Protected chuyển hướng về /dang-nhap
    end
    deactivate H
```

*Hình 10.2 – Xác thực JWT và phân quyền cho mỗi request. Ảnh PNG: [10.2.png](UML/06_Sequence/png/10.2.png)*

### 10.3 Tạo tài khoản người dùng

*Mã nguồn:* UserForm.jsx · UserController.createUser() · UserService.createUser() — chỉ vai trò BQT

```mermaid
sequenceDiagram
    autonumber
    actor U as Ban quản trị
    box rgb(231,246,238) Frontend · React
        participant FE as UserForm<br/>(UsersPage)
    end
    box rgb(255,246,221) Backend · Spring Boot
        participant RC as ResidentController
        participant C as UserController
        participant S as UserService
        participant PE as PasswordEncoder
        participant GEH as Global<br/>ExceptionHandler
    end
    box rgb(241,245,249) Spring Data JPA / PostgreSQL
        participant UR as AppUserRepository
        participant RR as ResidentRepository
        participant RoR as AppRoleRepository
    end

    U->>FE: Nhập username, mật khẩu, họ tên, chọn vai trò
    opt Có chọn vai trò RESIDENT
        U->>FE: Gõ tên nhân khẩu cần liên kết
        FE->>RC: GET /residents?keyword&status=RESIDING&size=10 (debounce 300 ms)
        RC-->>FE: Danh sách nhân khẩu đang cư trú
        U->>FE: Chọn nhân khẩu (residentId)
    end
    U->>FE: Bấm Lưu
    FE->>FE: validateUser(form)
    FE->>+C: POST /users
    Note over FE,C: Bearer JWT, hasRole(BQT) — xem SD-02. @Valid CreateUserRequest, sai thì 400
    C->>+S: createUser(request)
    S->>UR: existsByUsernameIgnoreCase(username)
    UR-->>S: boolean
    break Username đã tồn tại
        S--xGEH: throw DuplicateException(username)
        GEH-->>FE: 409 DUPLICATE
    end
    opt Có email
        S->>UR: existsByEmailIgnoreCase(email)
        UR-->>S: boolean
    end
    break Email đã tồn tại
        S--xGEH: throw DuplicateException(email)
        GEH-->>FE: 409 DUPLICATE
    end
    break Password trùng username
        S--xGEH: throw IllegalArgumentException
        GEH-->>FE: 400 VALIDATION_ERROR
    end
    break Có vai trò RESIDENT nhưng residentId = null
        S--xGEH: throw ResidentLinkRequiredException
        GEH-->>FE: 422 RESIDENT_LINK_REQUIRED
    end
    opt Có residentId
        S->>RR: findById(residentId)
        RR-->>S: Optional Resident
        break Không tồn tại hoặc status khác RESIDING
            S--xGEH: throw IllegalArgumentException
            GEH-->>FE: 400 VALIDATION_ERROR
        end
        S->>UR: existsByResidentId(residentId)
        UR-->>S: boolean
        break Nhân khẩu đã có tài khoản
            S--xGEH: throw DuplicateException(residentId)
            GEH-->>FE: 409 DUPLICATE
        end
    end
    loop Với mỗi mã vai trò
        S->>RoR: findByCode(roleCode)
        RoR-->>S: AppRole
    end
    S->>PE: encode(password)
    PE-->>S: passwordHash
    S->>UR: save(AppUser: active = true, mustChangePassword = true)
    UR-->>S: AppUser đã có id
    S-->>-C: UserResponse
    C-->>-FE: 201 ApiResponse (Tạo tài khoản thành công)
    FE-->>U: Đóng form, tải lại danh sách tài khoản
```

*Hình 10.3 – Tạo tài khoản người dùng. Ảnh PNG: [10.3.png](UML/06_Sequence/png/10.3.png)*

### 10.4 Quản trị tài khoản: đổi vai trò, khóa / mở khóa, đặt lại mật khẩu

*Mã nguồn:* UsersPage.jsx · UserController · UserService.updateUserRoles() / updateUserStatus() / resetPassword() — chỉ vai trò BQT

Cả ba thao tác đều bắt đầu bằng findById (không có thì 404 NOT_FOUND). Tài khoản bị khóa hoặc bị đặt lại mật khẩu sẽ bị từ chối ngay ở request kế tiếp nhờ kiểm tra trong JwtAuthenticationFilter.

```mermaid
sequenceDiagram
    autonumber
    actor U as Ban quản trị
    box rgb(231,246,238) Frontend · React
        participant FE as UsersPage
    end
    box rgb(255,246,221) Backend · Spring Boot
        participant C as UserController
        participant S as UserService
        participant PE as PasswordEncoder
        participant GEH as Global<br/>ExceptionHandler
    end
    box rgb(241,245,249) Spring Data JPA / PostgreSQL
        participant UR as AppUserRepository
        participant RoR as AppRoleRepository
    end

    Note over FE,C: Bearer JWT, hasRole(BQT) — xem SD-02
    alt Đổi vai trò
        U->>FE: Chọn lại vai trò và lưu
        FE->>FE: canAssignRoles(current, target, roles)
        FE->>+C: PUT /users/{id}/roles
        C->>+S: updateUserRoles(id, request)
        S->>UR: findById(id)
        UR-->>S: AppUser
        break Vai trò bị lặp trong danh sách
            S--xGEH: throw IllegalArgumentException
            GEH-->>FE: 400 VALIDATION_ERROR
        end
        break Có RESIDENT nhưng user.residentId = null
            S--xGEH: throw ResidentLinkRequiredException
            GEH-->>FE: 422 RESIDENT_LINK_REQUIRED
        end
        break BQT tự gỡ vai trò BQT của chính mình
            S--xGEH: throw SelfLockoutException
            GEH-->>FE: 422 SELF_LOCKOUT
        end
        loop Với mỗi mã vai trò
            S->>RoR: findByCode(roleCode)
            RoR-->>S: AppRole
        end
        S->>UR: save(user với tập vai trò mới)
        S-->>-C: UserResponse
        C-->>-FE: 200 ApiResponse (Cập nhật vai trò thành công)
    else Khóa / mở khóa
        U->>FE: Bấm Khóa hoặc Mở khóa và xác nhận
        FE->>+C: PATCH /users/{id}/status (active)
        C->>+S: updateUserStatus(id, request)
        S->>UR: findById(id)
        UR-->>S: AppUser
        break Tự khóa chính mình
            S--xGEH: throw SelfLockoutException
            GEH-->>FE: 422 SELF_LOCKOUT
        end
        S->>UR: save(user.active = request.active)
        S-->>-C: UserResponse
        C-->>-FE: 200 ApiResponse (Cập nhật trạng thái tài khoản thành công)
    else Đặt lại mật khẩu
        U->>FE: Bấm Đặt lại mật khẩu và xác nhận
        FE->>+C: POST /users/{id}/password-reset (body rỗng)
        C->>+S: resetPassword(id, request)
        S->>UR: findById(id)
        UR-->>S: AppUser
        break Đặt lại mật khẩu của chính mình
            S--xGEH: throw SelfResetNotAllowedException
            GEH-->>FE: 422 SELF_RESET_NOT_ALLOWED
        end
        opt newPassword = null
            S->>S: generateTemporaryPassword(): 10 ký tự, SecureRandom
        end
        break Mật khẩu trùng username
            S--xGEH: throw IllegalArgumentException
            GEH-->>FE: 400 VALIDATION_ERROR
        end
        S->>PE: encode(newPassword)
        PE-->>S: passwordHash
        S->>UR: save(passwordHash, mustChangePassword = true, passwordChangedAt = now)
        S-->>-C: PasswordResetResponse(id, username, mật khẩu tạm)
        C-->>-FE: 200 ApiResponse (Đã đặt lại mật khẩu)
        FE-->>U: Hiển thị mật khẩu tạm một lần
    end
    FE-->>U: Tải lại danh sách, thông báo kết quả
```

*Hình 10.4 – Quản trị tài khoản: đổi vai trò, khóa / mở khóa, đặt lại mật khẩu. Ảnh PNG: [10.4.png](UML/06_Sequence/png/10.4.png)*

### 10.5 Đổi mật khẩu

*Mã nguồn:* ProfilePage.jsx · MeController.changePassword() · MeService.changePassword()

```mermaid
sequenceDiagram
    autonumber
    actor U as Người dùng
    box rgb(231,246,238) Frontend · React
        participant FE as ProfilePage
        participant AC as AuthContext
    end
    box rgb(255,246,221) Backend · Spring Boot
        participant C as MeController
        participant S as MeService
        participant PE as PasswordEncoder
        participant GEH as Global<br/>ExceptionHandler
    end
    box rgb(241,245,249) Spring Data JPA / PostgreSQL
        participant UR as AppUserRepository
    end

    U->>FE: Nhập mật khẩu cũ, mật khẩu mới, xác nhận
    FE->>FE: validatePassword(form, username)
    FE->>+C: PATCH /me/password
    Note over FE,C: Bearer JWT, authenticated — xem SD-02. @Valid: newPassword 8–128 ký tự, sai thì 400
    C->>+S: changePassword(request)
    S->>UR: findByUsernameIgnoreCase(username từ SecurityContext)
    UR-->>S: AppUser
    S->>PE: matches(oldPassword, passwordHash)
    PE-->>S: true / false
    break Mật khẩu cũ không đúng
        S--xGEH: throw PasswordValidationException(oldPassword)
        GEH-->>FE: 400 VALIDATION_ERROR (errors.oldPassword)
    end
    S->>PE: matches(newPassword, passwordHash)
    PE-->>S: true / false
    break Mật khẩu mới trùng mật khẩu hiện tại
        S--xGEH: throw PasswordValidationException(newPassword)
        GEH-->>FE: 400 VALIDATION_ERROR (errors.newPassword)
    end
    break Mật khẩu mới trùng username
        S--xGEH: throw PasswordValidationException(newPassword)
        GEH-->>FE: 400 VALIDATION_ERROR (errors.newPassword)
    end
    break confirmPassword khác newPassword
        S--xGEH: throw PasswordValidationException(confirmPassword)
        GEH-->>FE: 400 VALIDATION_ERROR (errors.confirmPassword)
    end
    S->>PE: encode(newPassword)
    PE-->>S: passwordHash mới
    S->>UR: save(passwordHash, mustChangePassword = false, passwordChangedAt = now)
    S-->>-C: void
    C-->>-FE: 204 No Content
    FE->>AC: signOut(Đổi mật khẩu thành công, vui lòng đăng nhập lại)
    AC->>AC: Xóa token và user khỏi sessionStorage
    AC-->>U: Chuyển về /dang-nhap kèm thông báo
    Note over AC,UR: Token cũ có iat trước passwordChangedAt nên không còn dùng được
```

*Hình 10.5 – Đổi mật khẩu. Ảnh PNG: [10.5.png](UML/06_Sequence/png/10.5.png)*

### 10.6 Tạo hộ gia đình kèm chủ hộ

*Mã nguồn:* HouseholdForm.jsx · HouseholdController.createHousehold() · HouseholdService.createHousehold() — chỉ vai trò BQT

```mermaid
sequenceDiagram
    autonumber
    actor U as Ban quản trị
    box rgb(231,246,238) Frontend · React
        participant FE as HouseholdForm<br/>(HouseholdsPage)
    end
    box rgb(255,246,221) Backend · Spring Boot
        participant C as HouseholdController
        participant S as HouseholdService
        participant GEH as Global<br/>ExceptionHandler
    end
    box rgb(241,245,249) Spring Data JPA / PostgreSQL
        participant AR as ApartmentRepository
        participant HR as HouseholdRepository
        participant RR as ResidentRepository
        participant MR as ResidentMovement<br/>Repository
    end

    Note over FE: Tải danh mục căn hộ để chọn: GET /apartments<br/>(ApartmentController, xem SD 10.20)
    U->>FE: Nhập mã hộ, chọn căn hộ, nhập thông tin chủ hộ, bấm Lưu
    FE->>FE: validateHousehold(form, creating = true)
    FE->>+C: POST /households
    Note over FE,C: Bearer JWT, hasRole(BQT) — xem SD-02. @Valid CreateHouseholdRequest, sai thì 400
    C->>+S: createHousehold(request, currentUser)
    S->>S: Chuẩn hóa: trim + IN HOA householdCode
    break Ngày sinh chủ hộ trước 01/01/1900
        S--xGEH: throw IllegalArgumentException
        GEH-->>FE: 400 VALIDATION_ERROR
    end
    S->>AR: findById(apartmentId)
    break Không có căn hộ
        S--xGEH: throw ResourceNotFoundException
        GEH-->>FE: 404 NOT_FOUND (Không tìm thấy căn hộ)
    end
    S->>HR: existsByHouseholdCode(code)
    HR-->>S: boolean
    S->>HR: existsByApartment_Id(apartmentId)
    HR-->>S: boolean (trùng → "Căn hộ này đã có hộ gia đình sinh sống")
    opt Chủ hộ có CCCD/CMND
        S->>RR: existsByIdentityNumberAndDeletedAtIsNull(identityNumber)
        RR-->>S: boolean
    end
    break Có ít nhất một trường bị trùng
        S--xGEH: throw HouseholdDuplicateException(errors)
        GEH-->>FE: 409 DUPLICATE (errors theo từng trường)
        FE-->>U: Đánh dấu lỗi tại các trường bị trùng
    end
    rect rgb(248,250,252)
        Note over S,MR: Cùng một @Transactional — lỗi ở bước nào cũng rollback cả ba bản ghi
        S->>HR: saveAndFlush(Household: status = ACTIVE)
        HR-->>S: Household đã có id
        S->>RR: saveAndFlush(Resident: head = true, RESIDING, moveInDate = hôm nay)
        RR-->>S: Resident đã có id
        S->>MR: save(ResidentMovement: MOVE_IN, isInitial = true, recordedBy = currentUser)
        MR-->>S: ResidentMovement
    end
    S-->>-C: HouseholdResponse(head, residentCount = 1, presentCount = 1)
    C-->>-FE: 201 ApiResponse (Tạo hộ gia đình thành công)
    FE-->>U: Chuyển tới /ho-gia-dinh/{id}
```

*Hình 10.6 – Tạo hộ gia đình kèm chủ hộ. Ảnh PNG: [10.6.png](UML/06_Sequence/png/10.6.png)*

### 10.7 Đổi chủ hộ

*Mã nguồn:* HouseholdDetailPage.jsx · HouseholdController.changeHouseholdHead() · HouseholdService.changeHouseholdHead() — chỉ vai trò BQT

```mermaid
sequenceDiagram
    autonumber
    actor U as Ban quản trị
    box rgb(231,246,238) Frontend · React
        participant FE as HouseholdDetailPage
    end
    box rgb(255,246,221) Backend · Spring Boot
        participant C as HouseholdController
        participant S as HouseholdService
        participant GEH as Global<br/>ExceptionHandler
    end
    box rgb(241,245,249) Spring Data JPA / PostgreSQL
        participant HR as HouseholdRepository
        participant RR as ResidentRepository
    end

    U->>FE: Chọn thành viên làm chủ hộ mới, bấm Đổi chủ hộ
    FE->>+C: PUT /households/{id}/head (residentId)
    Note over FE,C: Bearer JWT, hasRole(BQT) — xem SD-02
    C->>+S: changeHouseholdHead(householdId, residentId)
    S->>HR: findByIdAndDeletedAtIsNull(householdId)
    HR-->>S: Optional Household
    break Không tìm thấy hộ
        S--xGEH: throw ResourceNotFoundException
        GEH-->>FE: 404 NOT_FOUND
    end
    break Hộ không ở trạng thái ACTIVE
        S--xGEH: throw HouseholdInactiveException
        GEH-->>FE: 422 HOUSEHOLD_INACTIVE
    end
    S->>RR: findByIdAndDeletedAtIsNull(residentId)
    RR-->>S: Optional Resident (chủ hộ mới)
    break Không tồn tại, khác hộ, không RESIDING, hoặc đã là chủ hộ
        S--xGEH: throw InvalidNewHeadException(reason)
        GEH-->>FE: 422 INVALID_NEW_HEAD (NOT_FOUND, NOT_IN_HOUSEHOLD, NOT_RESIDING, ALREADY_HEAD)
    end
    S->>RR: findByHouseholdIdAndHeadTrueAndDeletedAtIsNull(householdId)
    RR-->>S: Optional Resident (chủ hộ hiện tại)
    opt Hộ đang có chủ hộ
        S->>RR: saveAndFlush(currentHead.head = false)
    end
    S->>RR: saveAndFlush(newHead.head = true)
    S-->>-C: HouseholdResponse (head mới, residentCount, presentCount)
    C-->>-FE: 200 ApiResponse (Thay đổi chủ hộ thành công)
    FE->>C: GET /households/{id} và GET /households/{id}/residents
    C-->>FE: Chi tiết hộ và danh sách nhân khẩu
    FE-->>U: Đã đổi chủ hộ thành công
```

*Hình 10.7 – Đổi chủ hộ. Ảnh PNG: [10.7.png](UML/06_Sequence/png/10.7.png)*

### 10.8 Thêm nhân khẩu vào hộ

*Mã nguồn:* ResidentForm.jsx · ResidentController.createResident() · ResidentService.createResident() — chỉ vai trò BQT

Cũng chính phương thức createResident này được ResidentRequestService.approve gọi lại khi BQT duyệt đề nghị tạm trú (xem SD-13).

```mermaid
sequenceDiagram
    autonumber
    actor U as Ban quản trị
    box rgb(231,246,238) Frontend · React
        participant FE as ResidentForm<br/>(HouseholdDetailPage)
    end
    box rgb(255,246,221) Backend · Spring Boot
        participant C as ResidentController
        participant S as ResidentService
        participant GEH as Global<br/>ExceptionHandler
    end
    box rgb(241,245,249) Spring Data JPA / PostgreSQL
        participant HR as HouseholdRepository
        participant RR as ResidentRepository
        participant MR as ResidentMovement<br/>Repository
    end

    U->>FE: Nhập thông tin nhân khẩu, hình thức vào hộ, bấm Lưu
    FE->>FE: validateResident(form, creating = true)
    FE->>+C: POST /households/{id}/residents
    Note over FE,C: Bearer JWT, hasRole(BQT) — xem SD-02. @Valid + @AssertTrue của CreateResidentRequest, sai thì 400
    C->>+S: createResident(householdId, request, currentUser)
    S->>HR: findByIdAndDeletedAtIsNull(householdId)
    HR-->>S: Optional Household
    break Không tìm thấy hộ
        S--xGEH: throw ResourceNotFoundException
        GEH-->>FE: 404 NOT_FOUND
    end
    break Hộ không ở trạng thái ACTIVE
        S--xGEH: throw HouseholdInactiveException
        GEH-->>FE: 422 HOUSEHOLD_INACTIVE
    end
    opt Có CCCD/CMND
        S->>RR: existsByIdentityNumberAndDeletedAtIsNull(identityNumber)
        RR-->>S: boolean
    end
    break CCCD/CMND đã tồn tại
        S--xGEH: throw DuplicateException(identityNumber)
        GEH-->>FE: 409 DUPLICATE
    end
    S->>S: Mặc định entryType = MOVE_IN, entryDate = hôm nay
    alt entryType = TEMPORARY_RESIDENCE
        S->>S: status = TEMPORARY_RESIDENCE, statusUntil = endDate, moveInDate = startDate
    else MOVE_IN, BIRTH, EXISTING
        S->>S: status = RESIDING, moveInDate = entryDate
    end
    S->>RR: save(Resident: head = false)
    RR-->>S: Resident đã có id
    opt entryType khác EXISTING
        S->>MR: save(ResidentMovement: loại theo entryType, isInitial = true, recordedBy)
        MR-->>S: ResidentMovement
    end
    S-->>-C: ResidentResponse
    C-->>-FE: 201 ApiResponse (Thêm nhân khẩu thành công)
    FE-->>U: Đóng form, tải lại danh sách nhân khẩu
```

*Hình 10.8 – Thêm nhân khẩu vào hộ. Ảnh PNG: [10.8.png](UML/06_Sequence/png/10.8.png)*

### 10.9 Xóa nhân khẩu (xóa mềm)

*Mã nguồn:* ResidentDetailPage.jsx · ResidentController.deleteResident() · ResidentService.deleteResident() — chỉ vai trò BQT

```mermaid
sequenceDiagram
    autonumber
    actor U as Ban quản trị
    box rgb(231,246,238) Frontend · React
        participant FE as ResidentDetailPage
    end
    box rgb(255,246,221) Backend · Spring Boot
        participant C as ResidentController
        participant S as ResidentService
        participant GEH as Global<br/>ExceptionHandler
    end
    box rgb(241,245,249) Spring Data JPA / PostgreSQL
        participant RR as ResidentRepository
        participant UR as AppUserRepository
        participant MR as ResidentMovement<br/>Repository
    end

    U->>FE: Bấm Xóa nhân khẩu và xác nhận
    FE->>+C: DELETE /residents/{id}
    Note over FE,C: Bearer JWT, hasRole(BQT) — xem SD-02
    C->>+S: deleteResident(id)
    S->>RR: findByIdAndDeletedAtIsNull(id)
    RR-->>S: Optional Resident
    break Không tìm thấy nhân khẩu
        S--xGEH: throw ResourceNotFoundException
        GEH-->>FE: 404 NOT_FOUND
    end
    break Nhân khẩu đang là chủ hộ
        S--xGEH: throw ResidentDeleteException(INVALID_NEW_HEAD)
        GEH-->>FE: 422 INVALID_NEW_HEAD (hãy đổi chủ hộ trước khi xóa)
    end
    S->>UR: existsByResidentId(id)
    UR-->>S: boolean
    break Nhân khẩu đang gắn với tài khoản đăng nhập
        S--xGEH: throw ResidentDeleteException(HAS_ACCOUNT)
        GEH-->>FE: 409 HAS_ACCOUNT
    end
    S->>MR: countByResident_IdAndIsInitialFalse(id)
    MR-->>S: movementCount
    break movementCount lớn hơn 0
        S--xGEH: throw ResidentDeleteException(HAS_HISTORY)
        GEH-->>FE: 409 HAS_HISTORY (suggestedAction = RECORD_MOVEMENT)
        FE-->>U: Gợi ý ghi nhận biến động thay vì xóa
    end
    S->>RR: save(resident.deletedAt = now)
    S-->>-C: void
    C-->>-FE: 204 No Content
    FE-->>U: Chuyển về /ho-gia-dinh/{householdId}
```

*Hình 10.9 – Xóa nhân khẩu (xóa mềm). Ảnh PNG: [10.9.png](UML/06_Sequence/png/10.9.png)*

### 10.10 Ghi nhận biến động nhân khẩu

*Mã nguồn:* MovementPanel.jsx (MovementForm) · ResidentController.recordMovement() · ResidentService.recordMovement() — chỉ vai trò BQT

Dòng resident bị khóa bằng SELECT ... FOR UPDATE suốt transaction nên hai biến động đồng thời trên cùng một người sẽ được xử lý tuần tự. Khi chủ hộ rời hộ mà chưa chọn người thay, API trả HEAD_REQUIRED kèm danh sách ứng viên để form hiển thị và gửi lại.

```mermaid
sequenceDiagram
    autonumber
    actor U as Ban quản trị
    box rgb(231,246,238) Frontend · React
        participant FE as MovementForm<br/>(MovementPanel)
    end
    box rgb(255,246,221) Backend · Spring Boot
        participant C as ResidentController
        participant S as ResidentService
        participant GEH as Global<br/>ExceptionHandler
    end
    box rgb(241,245,249) Spring Data JPA / PostgreSQL
        participant RR as ResidentRepository
        participant MR as ResidentMovement<br/>Repository
        participant HR as HouseholdRepository
        participant UR as AppUserRepository
    end

    U->>FE: Chọn loại biến động, nhập ngày và thông tin liên quan
    FE->>FE: validateMovement(form, resident, history)
    FE->>+C: POST /residents/{id}/movements
    Note over FE,C: Bearer JWT, hasRole(BQT) — xem SD-02
    C->>+S: recordMovement(id, request, currentUser)
    S->>RR: findByIdForUpdate(id) — SELECT ... FOR UPDATE
    RR-->>S: Optional Resident (đã khóa dòng)
    break Không tìm thấy nhân khẩu
        S--xGEH: throw ResourceNotFoundException
        GEH-->>FE: 404 NOT_FOUND
    end
    break Thiếu loại, loại là BIRTH, note quá 500 ký tự, hoặc thiếu trường bắt buộc theo loại
        S--xGEH: throw AppValidationException(errors)
        GEH-->>FE: 400 VALIDATION_ERROR (errors theo từng trường)
    end
    break Đang MOVED_OUT hoặc DECEASED mà loại khác MOVE_IN
        S--xGEH: throw ResidentNotResidingException
        GEH-->>FE: 422 RESIDENT_NOT_RESIDING
    end
    break Trạng thái hiện tại không thuộc allowedFrom của loại biến động
        S--xGEH: throw InvalidTransitionException(allowedFrom)
        GEH-->>FE: 422 INVALID_TRANSITION
        FE->>C: GET /residents/{id} để lấy trạng thái mới nhất
    end
    break Ngày ở tương lai, trước ngày sinh, hoặc trước moveInDate
        S--xGEH: throw AppValidationException(errors)
        GEH-->>FE: 400 VALIDATION_ERROR
    end
    S->>MR: findFirstByResident_IdOrderByEffectiveDateDesc...(id)
    MR-->>S: Optional ResidentMovement (biến động gần nhất)
    break Ngày hiệu lực trước ngày của biến động gần nhất
        S--xGEH: throw AppValidationException
        GEH-->>FE: 400 VALIDATION_ERROR
    end
    opt Loại là TRANSFER hoặc MOVE_IN
        break TRANSFER tới chính hộ hiện tại
            S--xGEH: throw AppValidationException(newHouseholdId)
            GEH-->>FE: 400 VALIDATION_ERROR
        end
        S->>HR: findByIdAndDeletedAtIsNull(newHouseholdId)
        HR-->>S: Optional Household (hộ đích)
        break Không tìm thấy hộ đích hoặc hộ đích không ACTIVE
            S--xGEH: throw ResourceNotFoundException / HouseholdInactiveException
            GEH-->>FE: 404 NOT_FOUND / 422 HOUSEHOLD_INACTIVE
        end
    end
    opt Nhân khẩu là chủ hộ và loại là MOVE_OUT, DEATH hoặc TRANSFER
        S->>RR: findCandidatesForNewHead(householdId, residentId)
        RR-->>S: Danh sách thành viên khác đang RESIDING
        alt Có ứng viên
            break Request chưa có newHeadResidentId
                S--xGEH: throw HeadRequiredException(candidates)
                GEH-->>FE: 422 HEAD_REQUIRED (details.candidates)
                FE-->>U: Hiển thị danh sách ứng viên để chọn chủ hộ mới và gửi lại
            end
            S->>RR: findByIdAndDeletedAtIsNull(newHeadResidentId)
            RR-->>S: Optional Resident (chủ hộ mới)
            break Trùng người rời hộ, không tồn tại, khác hộ, đã là chủ hộ, hoặc không RESIDING
                S--xGEH: throw InvalidNewHeadException(reason)
                GEH-->>FE: 422 INVALID_NEW_HEAD
            end
            S->>RR: saveAndFlush(resident.head = false)
            S->>RR: saveAndFlush(newHead.head = true)
        else Không có ứng viên
            break Request vẫn gửi newHeadResidentId
                S--xGEH: throw InvalidNewHeadException(NOT_FOUND)
                GEH-->>FE: 422 INVALID_NEW_HEAD
            end
            S->>RR: saveAndFlush(resident.head = false)
        end
    end
    S->>S: Cập nhật resident theo loại: status, household, statusUntil, moveInDate, moveOutDate
    S->>RR: saveAndFlush(resident)
    RR-->>S: Resident sau cập nhật
    opt Loại là MOVE_OUT hoặc DEATH
        S->>UR: findByResidentId(residentId)
        UR-->>S: Optional AppUser
        opt Có tài khoản liên kết
            S->>UR: save(user.active = false)
        end
    end
    S->>MR: save(ResidentMovement: loại, effectiveDate, old/newHousehold, isInitial = false, recordedBy)
    MR-->>S: ResidentMovement
    S-->>-C: RecordMovementResponse(movement, resident)
    C-->>-FE: 201 ApiResponse (Ghi nhận biến động thành công)
    FE-->>U: Cập nhật trạng thái nhân khẩu và lịch sử biến động
```

*Hình 10.10 – Ghi nhận biến động nhân khẩu. Ảnh PNG: [10.10.png](UML/06_Sequence/png/10.10.png)*

### 10.11 Tìm kiếm nhanh hộ gia đình và nhân khẩu

*Mã nguồn:* SearchPage.jsx · SearchController.search() · SearchService.search() — vai trò BQT, ACCOUNTANT

```mermaid
sequenceDiagram
    autonumber
    actor U as BQT / Kế toán
    box rgb(231,246,238) Frontend · React
        participant FE as SearchPage
    end
    box rgb(255,246,221) Backend · Spring Boot
        participant C as SearchController
        participant S as SearchService
        participant GEH as Global<br/>ExceptionHandler
    end
    box rgb(241,245,249) Spring Data JPA / PostgreSQL
        participant HR as HouseholdRepository
        participant RR as ResidentRepository
    end

    U->>FE: Gõ từ khóa, chọn loại tìm kiếm
    FE->>FE: Bỏ qua nếu từ khóa ngắn hơn 2 hoặc dài hơn 100 ký tự
    FE->>FE: Debounce 300 ms, abort request trước đó
    FE->>+C: GET /search?keyword&type&limit
    Note over FE,C: Bearer JWT, hasAnyRole(BQT, ACCOUNTANT) — xem SD-02
    C->>+S: search(keyword, type, limit)
    break keyword không dài 2–100 ký tự, type không hợp lệ, hoặc limit ngoài 1–50
        S--xGEH: throw AppValidationException(errors)
        GEH-->>FE: 400 VALIDATION_ERROR
    end
    S->>S: escapeSqlLike(keyword)
    opt type = ALL hoặc HOUSEHOLD
        S->>HR: quickSearchHouseholds(keyword, limit)
        HR-->>S: Danh sách hộ (mã hộ, căn hộ, tầng, trạng thái, tên chủ hộ)
        S->>HR: countQuickSearchHouseholds(keyword)
        HR-->>S: totalHouseholds
    end
    opt type = ALL hoặc RESIDENT
        S->>RR: quickSearchResidents(keyword, limit)
        RR-->>S: Danh sách nhân khẩu kèm thông tin hộ
        S->>RR: countQuickSearchResidents(keyword)
        RR-->>S: totalResidents
        S->>S: Tính statusExpired theo statusUntil và ngày hôm nay
    end
    S->>S: Tổng hợp empty, totals, hasMore
    S-->>-C: SearchResponse(empty, households, residents, totals, hasMore)
    C-->>-FE: 200 ApiResponse(data = SearchResponse)
    FE-->>U: Hiển thị hai nhóm kết quả hoặc thông báo không tìm thấy
```

*Hình 10.11 – Tìm kiếm nhanh hộ gia đình và nhân khẩu. Ảnh PNG: [10.11.png](UML/06_Sequence/png/10.11.png)*

### 10.12 Cư dân gửi đề nghị (cập nhật hồ sơ, tạm vắng, tạm trú)

*Mã nguồn:* MyHouseholdPage.jsx · ResidentRequestForm.jsx · MeController.getMyHousehold() · ResidentRequestController.submitRequest() · ResidentRequestService.getMyHousehold() / submit() — chỉ vai trò RESIDENT

```mermaid
sequenceDiagram
    autonumber
    actor U as Cư dân
    box rgb(231,246,238) Frontend · React
        participant MP as MyHouseholdPage
        participant FE as ResidentRequestForm
    end
    box rgb(255,246,221) Backend · Spring Boot
        participant MC as MeController
        participant C as ResidentRequest<br/>Controller
        participant S as ResidentRequest<br/>Service
        participant GEH as Global<br/>ExceptionHandler
    end
    box rgb(241,245,249) Spring Data JPA / PostgreSQL
        participant RR as ResidentRepository
        participant MR as ResidentMovement<br/>Repository
        participant QR as ResidentRequest<br/>Repository
    end

    U->>MP: Mở trang Hộ của tôi
    MP->>MC: GET /me/household
    Note over MP,MC: Bearer JWT, hasRole(RESIDENT) — xem SD-02
    MC->>S: getMyHousehold(currentUser)
    S->>RR: findByIdAndDeletedAtIsNull(currentUser.residentId)
    RR-->>S: Resident và Household của người dùng
    S->>RR: findByHousehold_IdAndDeletedAtIsNullAndStatusIn(3 trạng thái còn ở hộ)
    RR-->>S: Danh sách thành viên
    S->>QR: findByHousehold_IdAndStatus(householdId, PENDING)
    QR-->>S: Các đề nghị đang chờ
    S-->>MC: MyHouseholdResponse
    MC-->>MP: 200 household, myResidentId, residents, pendingRequests
    U->>MP: Chọn loại đề nghị (và nhân khẩu nếu cần)
    MP->>FE: Mở form theo loại
    U->>FE: Điền thông tin và bấm Gửi
    FE->>FE: validateRequest(body, resident)
    FE->>+C: POST /me/resident-requests
    C->>+S: submit(currentUser, request)
    S->>RR: findByIdAndDeletedAtIsNull(currentUser.residentId)
    RR-->>S: Optional Resident (người gửi)
    break Tài khoản chưa gắn nhân khẩu
        S--xGEH: throw ResidentLinkRequiredException
        GEH-->>FE: 422 RESIDENT_LINK_REQUIRED
    end
    break Body thiếu type
        S--xGEH: throw AppValidationException
        GEH-->>FE: 400 VALIDATION_ERROR
    end
    break Hộ của người gửi không ACTIVE
        S--xGEH: throw HouseholdInactiveException
        GEH-->>FE: 422 HOUSEHOLD_INACTIVE
    end
    alt type = PROFILE_UPDATE
        S->>RR: findByIdAndDeletedAtIsNull(residentId)
        RR-->>S: Optional Resident (đối tượng)
        break Nhân khẩu không thuộc hộ của người gửi
            S--xGEH: throw ResidentNotInHouseholdException
            GEH-->>FE: 403 RESIDENT_NOT_IN_HOUSEHOLD
        end
        S->>S: validateProfileFields (Validator + ngày sinh), sai thì 400
        break Nhân khẩu MOVED_OUT / DECEASED, hoặc không có thay đổi
            S--xGEH: throw ResidentNotResidingException / NoChangesException
            GEH-->>FE: 422 RESIDENT_NOT_RESIDING / NO_CHANGES
        end
        opt Có đổi CCCD/CMND
            S->>RR: existsByIdentityNumberAndDeletedAtIsNullAndIdNot(CCCD mới, id)
            RR-->>S: boolean
            break CCCD mới trùng người khác
                S--xGEH: throw DuplicateException
                GEH-->>FE: 409 DUPLICATE
            end
        end
        S->>QR: findFirstByResident_IdAndTypeAndStatus(id, PROFILE_UPDATE, PENDING)
        QR-->>S: Optional ResidentRequest
        S->>S: proposed = hồ sơ đề nghị, beforeValues = hồ sơ hiện tại
    else type = TEMPORARY_ABSENCE
        S->>RR: findByIdAndDeletedAtIsNull(residentId)
        RR-->>S: Optional Resident (đối tượng)
        break Nhân khẩu không thuộc hộ của người gửi
            S--xGEH: throw ResidentNotInHouseholdException
            GEH-->>FE: 403 RESIDENT_NOT_IN_HOUSEHOLD
        end
        S->>MR: findFirstByResident_IdOrderByEffectiveDateDesc...(id)
        MR-->>S: Biến động gần nhất (để kiểm tra startDate)
        S->>S: validateAbsenceDates, sai thì 400
        break Nhân khẩu không ở trạng thái RESIDING
            S--xGEH: throw ResidentNotResidingException / InvalidTransitionException
            GEH-->>FE: 422 RESIDENT_NOT_RESIDING / INVALID_TRANSITION
        end
        S->>QR: findFirstByResident_IdAndTypeAndStatus(id, TEMPORARY_ABSENCE, PENDING)
        QR-->>S: Optional ResidentRequest
        S->>S: proposed = startDate, endDate
    else type = TEMPORARY_RESIDENCE
        S->>S: validateResidenceFields (ngày + thông tin khách), sai thì 400
        S->>RR: existsByIdentityNumberAndDeletedAtIsNull(CCCD của khách)
        RR-->>S: boolean
        break CCCD của khách đã có trong hệ thống
            S--xGEH: throw DuplicateException
            GEH-->>FE: 409 DUPLICATE
        end
        S->>QR: findPendingTemporaryResidenceIdByIdentityNumber(CCCD)
        QR-->>S: Optional id
        S->>S: proposed = startDate, endDate, person
    end
    break Đã có đề nghị cùng loại đang PENDING
        S--xGEH: throw PendingRequestExistsException(requestId)
        GEH-->>FE: 409 PENDING_REQUEST_EXISTS
        FE-->>U: Đưa liên kết tới đề nghị đang chờ
    end
    S->>QR: saveAndFlush(ResidentRequest: PENDING, submittedBy, submittedAt, proposed, beforeValues)
    QR-->>S: ResidentRequest đã có id
    Note over S,QR: Nếu DB báo DataIntegrityViolation (gửi đồng thời) thì cũng trả 409 PENDING_REQUEST_EXISTS
    S-->>-C: ResidentRequestResponse
    C-->>-FE: 201 ApiResponse (Đã gửi đề nghị, đang chờ Ban quản trị duyệt)
    FE-->>U: Chuyển tới /de-nghi/{id}
```

*Hình 10.12 – Cư dân gửi đề nghị (cập nhật hồ sơ, tạm vắng, tạm trú). Ảnh PNG: [10.12.png](UML/06_Sequence/png/10.12.png)*

### 10.13 Ban quản trị duyệt đề nghị

*Mã nguồn:* ResidentRequestDetailPage.jsx · ResidentRequestController.approveRequest() · ResidentRequestService.approve() · ResidentService.recordMovement() / createResident() — chỉ vai trò BQT

ResidentRequestService gọi lại ResidentService trong cùng transaction, nên việc duyệt tái sử dụng toàn bộ kiểm tra của luồng ghi nhận biến động (SD-10) và thêm nhân khẩu (SD-08).

```mermaid
sequenceDiagram
    autonumber
    actor U as Ban quản trị
    box rgb(231,246,238) Frontend · React
        participant FE as ResidentRequest<br/>DetailPage
    end
    box rgb(255,246,221) Backend · Spring Boot
        participant C as ResidentRequest<br/>Controller
        participant S as ResidentRequest<br/>Service
        participant RS as ResidentService
        participant GEH as Global<br/>ExceptionHandler
    end
    box rgb(241,245,249) Spring Data JPA / PostgreSQL
        participant QR as ResidentRequest<br/>Repository
        participant RR as ResidentRepository
    end

    U->>FE: Mở chi tiết đề nghị
    FE->>C: GET /resident-requests/{id}
    C-->>FE: 200 ResidentRequestResponse (proposed, before, changes)
    U->>FE: Nhập ghi chú (tùy chọn) và xác nhận Duyệt
    FE->>+C: POST /resident-requests/{id}/approve (note)
    Note over FE,C: Bearer JWT, hasRole(BQT) — xem SD-02
    C->>+S: approve(id, approveRequest, bqtUser)
    S->>QR: findByIdForUpdate(id) — SELECT ... FOR UPDATE
    QR-->>S: Optional ResidentRequest (đã khóa dòng)
    break Không tìm thấy đề nghị
        S--xGEH: throw ResourceNotFoundException
        GEH-->>FE: 404 NOT_FOUND
    end
    break Trạng thái khác PENDING
        S--xGEH: throw RequestNotPendingException(status)
        GEH-->>FE: 409 REQUEST_NOT_PENDING
        FE->>C: GET /resident-requests/{id} để tải trạng thái mới nhất
    end
    break Hộ của đề nghị không ACTIVE
        S--xGEH: throw HouseholdInactiveException
        GEH-->>FE: 422 HOUSEHOLD_INACTIVE
    end
    alt type = PROFILE_UPDATE
        S->>RR: findByIdForUpdate(residentId) — SELECT ... FOR UPDATE
        RR-->>S: Optional Resident (đã khóa dòng)
        S->>S: calculateChanges(before, proposed), findOutdatedFields(resident, before, changes)
        break Nhân khẩu không còn, hoặc trường cần đổi đã khác beforeValues
            S--xGEH: throw RequestOutdatedException(outdatedFields)
            GEH-->>FE: 409 REQUEST_OUTDATED
            FE-->>U: Báo dữ liệu đã thay đổi, khóa nút Duyệt
        end
        opt Có đổi CCCD/CMND
            S->>RR: existsByIdentityNumberAndDeletedAtIsNullAndIdNot(CCCD mới, id)
            RR-->>S: boolean
            break CCCD mới trùng người khác
                S--xGEH: throw DuplicateException
                GEH-->>FE: 409 DUPLICATE
            end
        end
        S->>S: applyProfileChanges(resident, proposed, changes)
        S->>RR: save(resident)
    else type = TEMPORARY_ABSENCE
        S->>S: Dựng CreateMovementRequest(TEMPORARY_ABSENCE, startDate, endDate, note)
        S->>+RS: recordMovement(residentId, movementRequest, bqtUser)
        Note over RS,RR: Chạy toàn bộ luồng SD-10: khóa resident, kiểm tra chuyển trạng thái và ngày, lưu biến động
        break recordMovement ném lỗi 400 / 422
            RS--xGEH: exception của luồng biến động
            GEH-->>FE: Lỗi tương ứng, đề nghị vẫn PENDING (rollback)
        end
        RS-->>-S: RecordMovementResponse (movement.id)
    else type = TEMPORARY_RESIDENCE
        S->>RR: existsByIdentityNumberAndDeletedAtIsNull(CCCD của khách)
        RR-->>S: boolean
        break CCCD của khách đã có trong hệ thống
            S--xGEH: throw DuplicateException
            GEH-->>FE: 409 DUPLICATE
        end
        S->>+RS: createResident(householdId, CreateResidentRequest(TEMPORARY_RESIDENCE), bqtUser)
        Note over RS,RR: Chạy luồng SD-08: tạo Resident TEMPORARY_RESIDENCE và biến động ban đầu
        RS-->>-S: ResidentResponse (id nhân khẩu mới)
    end
    S->>QR: save(status = APPROVED, decidedBy, decidedAt, decisionNote, resultResidentId, resultMovementId)
    QR-->>S: ResidentRequest
    S-->>-C: ResidentRequestResponse (decision, result)
    C-->>-FE: 200 ApiResponse (Đã duyệt đề nghị)
    FE-->>U: Hiển thị trạng thái Đã duyệt
```

*Hình 10.13 – Ban quản trị duyệt đề nghị. Ảnh PNG: [10.13.png](UML/06_Sequence/png/10.13.png)*

### 10.14 Từ chối đề nghị (BQT) và hủy đề nghị (cư dân)

*Mã nguồn:* ResidentRequestDetailPage.jsx · ResidentRequestController.rejectRequest() / cancelMyRequest() · ResidentRequestService.reject() / cancel()

```mermaid
sequenceDiagram
    autonumber
    actor U as BQT / Cư dân
    box rgb(231,246,238) Frontend · React
        participant FE as ResidentRequest<br/>DetailPage
    end
    box rgb(255,246,221) Backend · Spring Boot
        participant C as ResidentRequest<br/>Controller
        participant S as ResidentRequest<br/>Service
        participant GEH as Global<br/>ExceptionHandler
    end
    box rgb(241,245,249) Spring Data JPA / PostgreSQL
        participant QR as ResidentRequest<br/>Repository
    end

    alt BQT từ chối
        U->>FE: Nhập lý do từ chối và xác nhận
        FE->>+C: POST /resident-requests/{id}/reject (reason)
        Note over FE,C: hasRole(BQT) — xem SD-02. @Valid RejectRequest: reason bắt buộc, tối đa 500 ký tự
        C->>+S: reject(id, rejectRequest, bqtUser)
        S->>QR: findByIdForUpdate(id) — SELECT ... FOR UPDATE
        QR-->>S: Optional ResidentRequest
        break Không tìm thấy đề nghị
            S--xGEH: throw ResourceNotFoundException
            GEH-->>FE: 404 NOT_FOUND
        end
        break Trạng thái khác PENDING
            S--xGEH: throw RequestNotPendingException(status)
            GEH-->>FE: 409 REQUEST_NOT_PENDING
        end
        S->>QR: save(status = REJECTED, decidedBy = bqtUser, decidedAt, decisionReason)
        S-->>-C: ResidentRequestResponse
        C-->>-FE: 200 ApiResponse (Đã từ chối đề nghị)
    else Cư dân hủy
        U->>FE: Bấm Hủy đề nghị và xác nhận
        FE->>+C: POST /me/resident-requests/{id}/cancel
        Note over FE,C: hasRole(RESIDENT) — xem SD-02
        C->>+S: cancel(id, currentUser)
        S->>QR: findByIdForUpdate(id) — SELECT ... FOR UPDATE
        QR-->>S: Optional ResidentRequest
        break Không tìm thấy, hoặc không phải do người này gửi
            S--xGEH: throw ResourceNotFoundException
            GEH-->>FE: 404 NOT_FOUND
        end
        break Trạng thái khác PENDING
            S--xGEH: throw RequestNotPendingException(status)
            GEH-->>FE: 409 REQUEST_NOT_PENDING
        end
        S->>QR: save(status = CANCELLED, decidedBy = currentUser, decidedAt)
        S-->>-C: ResidentRequestResponse
        C-->>-FE: 200 ApiResponse (Đã hủy đề nghị)
    end
    FE-->>U: Hiển thị trạng thái mới của đề nghị
    opt Nhận 409 REQUEST_NOT_PENDING
        FE->>C: GET lại chi tiết đề nghị
        C-->>FE: Trạng thái do bên kia vừa quyết định
    end
```

*Hình 10.14 – Từ chối đề nghị (BQT) và hủy đề nghị (cư dân). Ảnh PNG: [10.14.png](UML/06_Sequence/png/10.14.png)*

### 10.15 Tạo và cập nhật khoản thu

*Mã nguồn:* FeeForm.jsx · FeeCategoryController.create() / update() · FeeCategoryService.create() / update() — vai trò ACCOUNTANT, BQT

```mermaid
sequenceDiagram
    autonumber
    actor U as Kế toán / BQT
    box rgb(231,246,238) Frontend · React
        participant FE as FeeForm<br/>(FeesPage)
    end
    box rgb(255,246,221) Backend · Spring Boot
        participant C as FeeCategory<br/>Controller
        participant S as FeeCategory<br/>Service
        participant GEH as Global<br/>ExceptionHandler
    end
    box rgb(241,245,249) Spring Data JPA / PostgreSQL
        participant FR as FeeCategory<br/>Repository
        participant VR as ReceivableRepository
    end

    U->>FE: Nhập thông tin khoản thu và bấm Lưu
    FE->>FE: validateFee(form)
    Note over FE,C: Bearer JWT, hasAnyRole(ACCOUNTANT, BQT) — xem SD-02
    alt Tạo mới
        FE->>+C: POST /fee-categories
        C->>+S: create(request)
        S->>S: Chuẩn hóa: code trim + IN HOA, name trim
        S->>FR: existsByCode(code)
        FR-->>S: boolean
        break Mã khoản thu đã tồn tại
            S--xGEH: throw FeeCategoryDuplicateException
            GEH-->>FE: 409 DUPLICATE
        end
        S->>S: Kiểm tra theo feeKind (MANDATORY: PER_AREA/FIXED, đơn giá, chu kỳ, hạn nộp 1–28. VOLUNTARY: MANUAL)
        break Có lỗi trong map errors
            S--xGEH: throw FeeCategoryValidationException(errors)
            GEH-->>FE: 400 VALIDATION_ERROR (errors theo từng trường)
        end
        S->>FR: save(FeeCategory: active = true)
        FR-->>S: FeeCategory đã có id
        S-->>-C: FeeCategoryResponse(inUse = false)
        C-->>-FE: 201 ApiResponse (Tạo danh mục khoản thu thành công)
    else Cập nhật
        FE->>+C: PUT /fee-categories/{id}
        C->>+S: update(id, request)
        S->>FR: findById(id)
        FR-->>S: Optional FeeCategory
        break Không tìm thấy khoản thu
            S--xGEH: throw ResourceNotFoundException
            GEH-->>FE: 404 NOT_FOUND
        end
        S->>S: Chuẩn hóa và kiểm tra như khi tạo
        break Có lỗi trong map errors
            S--xGEH: throw FeeCategoryValidationException(errors)
            GEH-->>FE: 400 VALIDATION_ERROR
        end
        S->>FR: existsByCodeIgnoreCaseAndIdNot(code, id)
        FR-->>S: boolean
        break Mã trùng với khoản thu khác
            S--xGEH: throw FeeCategoryDuplicateException
            GEH-->>FE: 409 DUPLICATE
        end
        S->>VR: existsByFeeCategory_Id(id)
        VR-->>S: inUse
        break inUse và có đổi code, feeKind, calculationMethod hoặc billingCycle
            S--xGEH: throw HasTransactionsException(errors)
            GEH-->>FE: 409 HAS_TRANSACTIONS (suggestedAction = CREATE_NEW)
        end
        S->>FR: save(category với các trường mới)
        FR-->>S: FeeCategory
        S-->>-C: FeeCategoryResponse(inUse)
        C-->>-FE: 200 ApiResponse (Cập nhật khoản thu thành công)
    end
    FE-->>U: Đóng form, tải lại danh mục khoản thu
```

*Hình 10.15 – Tạo và cập nhật khoản thu. Ảnh PNG: [10.15.png](UML/06_Sequence/png/10.15.png)*

### 10.16 Tính thử phí cho một hộ

*Mã nguồn:* FeePreview.jsx · FeeCalculationController.preview() · FeeCalculationService.preview() — vai trò ACCOUNTANT, BQT

```mermaid
sequenceDiagram
    autonumber
    actor U as Kế toán / BQT
    box rgb(231,246,238) Frontend · React
        participant FE as FeePreview<br/>(FeesPage)
    end
    box rgb(255,246,221) Backend · Spring Boot
        participant C as FeeCalculation<br/>Controller
        participant S as FeeCalculation<br/>Service
        participant GEH as Global<br/>ExceptionHandler
    end
    box rgb(241,245,249) Spring Data JPA / PostgreSQL
        participant HR as HouseholdRepository
        participant FR as FeeCategory<br/>Repository
    end

    U->>FE: Mở Tính thử trên một khoản thu, chọn hộ
    FE->>+C: POST /fee-calculation/preview (householdId, feeCategoryId)
    Note over FE,C: Bearer JWT, hasAnyRole(ACCOUNTANT, BQT) — xem SD-02. @Valid: hai id bắt buộc và lớn hơn 0
    C->>+S: preview(request)
    S->>HR: findByIdAndDeletedAtIsNull(householdId)
    HR-->>S: Optional Household
    break Không tìm thấy hộ
        S--xGEH: throw ResourceNotFoundException
        GEH-->>FE: 404 NOT_FOUND
    end
    break Hộ không ACTIVE
        S--xGEH: throw HouseholdInactiveException
        GEH-->>FE: 422 HOUSEHOLD_INACTIVE
    end
    S->>FR: findById(feeCategoryId)
    FR-->>S: Optional FeeCategory
    break Không tìm thấy khoản thu
        S--xGEH: throw ResourceNotFoundException
        GEH-->>FE: 404 NOT_FOUND
    end
    break Khoản thu đã ngừng sử dụng
        S--xGEH: throw FeeInactiveException
        GEH-->>FE: 422 FEE_INACTIVE
    end
    break Khoản VOLUNTARY hoặc cách tính MANUAL
        S--xGEH: throw FeeNotBillableException
        GEH-->>FE: 422 FEE_NOT_BILLABLE
    end
    alt calculationMethod = PER_AREA
        break Hộ chưa có diện tích
            S--xGEH: throw MissingAreaException(householdId)
            GEH-->>FE: 422 MISSING_AREA
        end
        S->>S: amount = round(area × unitPrice, 0, HALF_UP)
    else calculationMethod = FIXED
        S->>S: amount = round(unitPrice, 0, HALF_UP)
    end
    S-->>-C: FeeCalculationPreviewResponse(area, unitPrice, amount, formula)
    C-->>-FE: 200 ApiResponse(data = preview)
    Note over S,FR: Transaction readOnly, không ghi dữ liệu
    FE-->>U: Hiển thị công thức và số tiền
```

*Hình 10.16 – Tính thử phí cho một hộ. Ảnh PNG: [10.16.png](UML/06_Sequence/png/10.16.png)*

### 10.17 Quản lý kỳ thu: tạo, sửa, xóa

*Mã nguồn:* PeriodForm.jsx · PeriodDetailPage.jsx · BillingPeriodController · BillingPeriodService.create() / update() / delete() — vai trò ACCOUNTANT, BQT

```mermaid
sequenceDiagram
    autonumber
    actor U as Kế toán / BQT
    box rgb(231,246,238) Frontend · React
        participant FE as PeriodForm /<br/>PeriodDetailPage
    end
    box rgb(255,246,221) Backend · Spring Boot
        participant C as BillingPeriod<br/>Controller
        participant S as BillingPeriod<br/>Service
        participant GEH as Global<br/>ExceptionHandler
    end
    box rgb(241,245,249) Spring Data JPA / PostgreSQL
        participant PR as BillingPeriod<br/>Repository
    end

    Note over FE,C: Bearer JWT, hasAnyRole(ACCOUNTANT, BQT) — xem SD-02
    alt Tạo kỳ thu
        U->>FE: Nhập mã, tên, ngày bắt đầu, ngày kết thúc
        FE->>FE: validatePeriod(form)
        FE->>+C: POST /billing-periods
        C->>+S: create(request)
        break endDate trước startDate
            S--xGEH: throw InvalidBillingPeriodDateRangeException
            GEH-->>FE: 400 VALIDATION_ERROR
        end
        S->>PR: existsByCode(code)
        PR-->>S: boolean
        break Mã kỳ thu đã tồn tại
            S--xGEH: throw DuplicateException(code)
            GEH-->>FE: 409 DUPLICATE
        end
        S->>PR: findFirstByStartDateLessThanEqualAndEndDateGreaterThanEqual(endDate, startDate)
        PR-->>S: Optional BillingPeriod (kỳ bị chồng lấn)
        break Khoảng ngày chồng lấn kỳ khác
            S--xGEH: throw BillingPeriodOverlapException(id, code)
            GEH-->>FE: 422 PERIOD_OVERLAP
        end
        S->>PR: save(BillingPeriod: status = OPEN, generatedAt = null)
        PR-->>S: BillingPeriod đã có id
        S-->>-C: BillingPeriodResponse
        C-->>-FE: 201 ApiResponse (Tạo kỳ thu thành công)
        FE-->>U: Chuyển tới /ky-thu/{id}
    else Sửa kỳ thu
        U->>FE: Sửa mã, tên hoặc khoảng ngày
        FE->>+C: PUT /billing-periods/{id}
        C->>+S: update(id, request)
        S->>PR: findByIdForUpdate(id) — SELECT ... FOR UPDATE
        PR-->>S: Optional BillingPeriod
        break Không tìm thấy kỳ thu
            S--xGEH: throw ResourceNotFoundException
            GEH-->>FE: 404 NOT_FOUND
        end
        break Kỳ đã lập danh sách (generatedAt khác null)
            S--xGEH: throw BillingPeriodAlreadyGeneratedException
            GEH-->>FE: 409 ALREADY_GENERATED
        end
        break endDate trước startDate
            S--xGEH: throw InvalidBillingPeriodDateRangeException
            GEH-->>FE: 400 VALIDATION_ERROR
        end
        S->>PR: existsByCodeAndIdNot(code, id)
        PR-->>S: boolean
        break Mã trùng với kỳ thu khác
            S--xGEH: throw DuplicateException(code)
            GEH-->>FE: 409 DUPLICATE
        end
        S->>PR: findOverlappingPeriod(id, startDate, endDate)
        PR-->>S: Optional BillingPeriod
        break Khoảng ngày chồng lấn kỳ khác
            S--xGEH: throw BillingPeriodOverlapException(id, code)
            GEH-->>FE: 422 PERIOD_OVERLAP
        end
        S->>S: Gán code, name, startDate, endDate (entity managed, tự UPDATE khi commit)
        S-->>-C: BillingPeriodResponse
        C-->>-FE: 200 ApiResponse (Cập nhật kỳ thu thành công)
    else Xóa kỳ thu
        U->>FE: Bấm Xóa và xác nhận
        FE->>+C: DELETE /billing-periods/{id}
        C->>+S: delete(id)
        S->>PR: findByIdForUpdate(id) — SELECT ... FOR UPDATE
        PR-->>S: Optional BillingPeriod
        break Không tìm thấy kỳ thu
            S--xGEH: throw ResourceNotFoundException
            GEH-->>FE: 404 NOT_FOUND
        end
        break Kỳ đã lập danh sách
            S--xGEH: throw BillingPeriodAlreadyGeneratedException
            GEH-->>FE: 409 ALREADY_GENERATED
        end
        S->>PR: delete(period)
        S-->>-C: void
        C-->>-FE: 204 No Content
        FE-->>U: Chuyển về /ky-thu
    end
```

*Hình 10.17 – Quản lý kỳ thu: tạo, sửa, xóa. Ảnh PNG: [10.17.png](UML/06_Sequence/png/10.17.png)*

### 10.18 Lập danh sách khoản phải thu cho kỳ thu

*Mã nguồn:* PeriodDetailPage.jsx perform() · BillingGenerationController.generate() · BillingGenerationService.generate() · ReceivableRepository — vai trò ACCOUNTANT, BQT

Hai lần gọi (xem trước và lập thật) đi qua cùng một phương thức generate. Khóa trên kỳ thu và trên các khoản thu MANDATORY bảo đảm hai người bấm cùng lúc không sinh trùng khoản phải thu và khoản ONE_TIME chỉ được tính một lần.

```mermaid
sequenceDiagram
    autonumber
    actor U as Kế toán / BQT
    box rgb(231,246,238) Frontend · React
        participant FE as PeriodDetailPage
    end
    box rgb(255,246,221) Backend · Spring Boot
        participant C as BillingGeneration<br/>Controller
        participant S as BillingGeneration<br/>Service
        participant GEH as Global<br/>ExceptionHandler
    end
    box rgb(241,245,249) Spring Data JPA / PostgreSQL
        participant PR as BillingPeriod<br/>Repository
        participant VR as ReceivableRepository
    end

    Note over FE,C: Bearer JWT, hasAnyRole(ACCOUNTANT, BQT) — xem SD-02
    U->>FE: Bấm Xem trước
    FE->>+C: POST /billing-periods/{id}/generate?dryRun=true
    C->>+S: generate(id, dryRun = true, currentUser)
    Note over S,VR: Chạy các bước kiểm tra và tính toán như lần lập thật bên dưới, không INSERT
    S-->>-C: BillingGenerationResponse(dryRun = true)
    C-->>-FE: 200 generatedCount, householdCount, totalAmount, byFee, skipped, inactiveHouseholdCount
    FE-->>U: Hiển thị bản xem trước và nút Xác nhận lập
    U->>FE: Xác nhận lập danh sách
    FE->>+C: POST /billing-periods/{id}/generate
    C->>+S: generate(id, dryRun = false, currentUser)
    S->>PR: findByIdForUpdate(id) — SELECT ... FOR UPDATE
    PR-->>S: Optional BillingPeriod (đã khóa dòng)
    break Không tìm thấy kỳ thu
        S--xGEH: throw ResourceNotFoundException
        GEH-->>FE: 404 NOT_FOUND
    end
    break Kỳ đã CLOSED
        S--xGEH: throw BillingPeriodClosedException
        GEH-->>FE: 422 PERIOD_CLOSED
    end
    break Kỳ đã lập danh sách
        S--xGEH: throw BillingPeriodAlreadyGeneratedException
        GEH-->>FE: 409 ALREADY_GENERATED
        FE->>C: GET /billing-periods/{id} để đồng bộ trạng thái
    end
    S->>VR: lockActiveMandatoryFeeCategories() — SELECT ... FOR UPDATE
    VR-->>S: Danh sách id khoản thu đã khóa
    S->>VR: countEligibleFees()
    VR-->>S: Số khoản thu đủ điều kiện
    break Không có khoản thu đủ điều kiện
        S--xGEH: throw NoActiveFeeException
        GEH-->>FE: 422 NO_ACTIVE_FEE
    end
    S->>VR: getGenerationAggregates()
    VR-->>S: Theo từng khoản thu: receivableCount, totalAmount
    S->>VR: getSkippedReceivables()
    VR-->>S: Các cặp hộ – khoản thu PER_AREA thiếu diện tích
    break Tổng receivableCount = 0
        S--xGEH: throw NothingToGenerateException(skipped)
        GEH-->>FE: 422 NOTHING_TO_GENERATE (details.skipped)
    end
    S->>VR: countHouseholdsToGenerate(), countInactiveHouseholds()
    VR-->>S: householdCount, inactiveHouseholdCount
    S->>VR: generateReceivables(periodId, userId) — INSERT ... SELECT hộ ACTIVE × khoản thu đủ điều kiện
    VR-->>S: insertedCount
    break insertedCount khác generatedCount
        S--xC: throw IllegalStateException (không có handler riêng)
        C-->>FE: 500 Internal Server Error, rollback toàn bộ
    end
    S->>PR: save(period.generatedAt = now, generatedBy = currentUser)
    S-->>-C: BillingGenerationResponse(dryRun = false)
    C-->>-FE: 200 ApiResponse (Lập danh sách khoản thu thành công)
    FE->>C: GET /billing-periods/{id}
    C-->>FE: BillingPeriodDetailResponse (kèm summary)
    FE-->>U: Đã lập danh sách khoản phải thu
    opt Lỗi TIMEOUT, NETWORK_ERROR hoặc 5xx ở lần lập thật
        FE->>C: GET /billing-periods/{id} (reconcile)
        C-->>FE: generated = true / false
        FE-->>U: Báo đúng tình trạng kỳ trước khi cho lập lại
    end
```

*Hình 10.18 – Lập danh sách khoản phải thu cho kỳ thu. Ảnh PNG: [10.18.png](UML/06_Sequence/png/10.18.png)*

### 10.19 Đóng sổ và mở lại kỳ thu

*Mã nguồn:* PeriodDetailPage.jsx · BillingPeriodController.updateStatus() · BillingPeriodService.updateStatus() — chỉ vai trò BQT

```mermaid
sequenceDiagram
    autonumber
    actor U as Ban quản trị
    box rgb(231,246,238) Frontend · React
        participant FE as PeriodDetailPage
    end
    box rgb(255,246,221) Backend · Spring Boot
        participant C as BillingPeriod<br/>Controller
        participant S as BillingPeriod<br/>Service
        participant GEH as Global<br/>ExceptionHandler
    end
    box rgb(241,245,249) Spring Data JPA / PostgreSQL
        participant PR as BillingPeriod<br/>Repository
    end

    U->>FE: Bấm Đóng sổ hoặc Mở lại và xác nhận
    FE->>+C: PATCH /billing-periods/{id}/status (status)
    Note over FE,C: Bearer JWT, hasRole(BQT) — xem SD-02
    C->>+S: updateStatus(id, request, currentUser)
    S->>PR: findByIdForUpdate(id) — SELECT ... FOR UPDATE
    PR-->>S: Optional BillingPeriod (đã khóa dòng)
    break Không tìm thấy kỳ thu
        S--xGEH: throw ResourceNotFoundException
        GEH-->>FE: 404 NOT_FOUND
    end
    alt Trạng thái yêu cầu trùng trạng thái hiện tại
        S->>S: Không thay đổi gì
    else Yêu cầu CLOSED
        break Kỳ chưa lập danh sách (generatedAt = null)
            S--xGEH: throw PeriodNotGeneratedException
            GEH-->>FE: 422 PERIOD_NOT_GENERATED
        end
        S->>S: status = CLOSED, closedAt = now, closedBy = currentUser
    else Yêu cầu OPEN
        S->>S: status = OPEN, closedAt = null, closedBy = null
    end
    Note over S,PR: Entity đang managed nên UPDATE billing_period tự chạy khi commit
    S-->>-C: BillingPeriodResponse
    C-->>-FE: 200 ApiResponse (Cập nhật trạng thái kỳ thu thành công)
    FE->>C: GET /billing-periods/{id}
    C-->>FE: BillingPeriodDetailResponse
    FE-->>U: Hiển thị trạng thái mới của kỳ thu
```

*Hình 10.19 – Đóng sổ và mở lại kỳ thu. Ảnh PNG: [10.19.png](UML/06_Sequence/png/10.19.png)*

### 10.20 Quản lý danh mục căn hộ (US-38)

*Mã nguồn:* ApartmentsPage.jsx · ApartmentController · ApartmentService — BQT

![Sơ đồ tuần tự 10.20 – Quản lý danh mục căn hộ (US-38)](UML/06_Sequence/png/10.20.png)

*Hình 10.20 – Quản lý danh mục căn hộ (US-38). Mã nguồn sơ đồ (Mermaid): [SequenceDiagram_DayDu.md](UML/06_Sequence/SequenceDiagram_DayDu.md), mục 10.20*

### 10.21 Thu tiền mặt và lập phiếu thu (US-15)

*Mã nguồn:* CashPaymentPage.jsx · PaymentController.payCash() · PaymentService.payCash() — ACCOUNTANT, BQT

![Sơ đồ tuần tự 10.21 – Thu tiền mặt và lập phiếu thu (US-15)](UML/06_Sequence/png/10.21.png)

*Hình 10.21 – Thu tiền mặt và lập phiếu thu (US-15). Mã nguồn sơ đồ (Mermaid): [SequenceDiagram_DayDu.md](UML/06_Sequence/SequenceDiagram_DayDu.md), mục 10.21*

### 10.22 Theo dõi công nợ theo kỳ thu (US-16)

*Mã nguồn:* DebtTrackingPage.jsx · DebtTrackingController · DebtTrackingService — ACCOUNTANT, BQT

![Sơ đồ tuần tự 10.22 – Theo dõi công nợ theo kỳ thu (US-16)](UML/06_Sequence/png/10.22.png)

*Hình 10.22 – Theo dõi công nợ theo kỳ thu (US-16). Mã nguồn sơ đồ (Mermaid): [SequenceDiagram_DayDu.md](UML/06_Sequence/SequenceDiagram_DayDu.md), mục 10.22*

### 10.23 Cư dân xem công nợ và lịch sử thanh toán (US-17)

*Mã nguồn:* MyFinancePage.jsx · MeController · MeFinanceService (resolveLinkedHousehold) — RESIDENT

![Sơ đồ tuần tự 10.23 – Cư dân xem công nợ và lịch sử thanh toán (US-17)](UML/06_Sequence/png/10.23.png)

*Hình 10.23 – Cư dân xem công nợ và lịch sử thanh toán (US-17). Mã nguồn sơ đồ (Mermaid): [SequenceDiagram_DayDu.md](UML/06_Sequence/SequenceDiagram_DayDu.md), mục 10.23*

### 10.24 Xem thông tin chuyển khoản / QR (US-21)

*Mã nguồn:* PaymentInfoPage.jsx · MePaymentController · PaymentInfoService · HouseholdDueService — RESIDENT

![Sơ đồ tuần tự 10.24 – Xem thông tin chuyển khoản / QR (US-21)](UML/06_Sequence/png/10.24.png)

*Hình 10.24 – Xem thông tin chuyển khoản / QR (US-21). Mã nguồn sơ đồ (Mermaid): [SequenceDiagram_DayDu.md](UML/06_Sequence/SequenceDiagram_DayDu.md), mục 10.24*

### 10.25 Ghi nhận đóng góp cho đợt vận động (US-18)

*Mã nguồn:* DonationForm.jsx · DonationCampaignController.recordDonation() · DonationCampaignService — BQT, ACCOUNTANT

![Sơ đồ tuần tự 10.25 – Ghi nhận đóng góp cho đợt vận động (US-18)](UML/06_Sequence/png/10.25.png)

*Hình 10.25 – Ghi nhận đóng góp cho đợt vận động (US-18). Mã nguồn sơ đồ (Mermaid): [SequenceDiagram_DayDu.md](UML/06_Sequence/SequenceDiagram_DayDu.md), mục 10.25*

### 10.26 Lập biên bản bàn giao tiền đóng góp (US-36)

*Mã nguồn:* DonationStatisticsPage.jsx · DonationStatisticsController.createHandover() · DonationHandoverController.export() · DonationHandoverService · ExportService (POI / OpenPDF)

![Sơ đồ tuần tự 10.26 – Lập biên bản bàn giao tiền đóng góp (US-36)](UML/06_Sequence/png/10.26.png)

*Hình 10.26 – Lập biên bản bàn giao tiền đóng góp (US-36). Mã nguồn sơ đồ (Mermaid): [SequenceDiagram_DayDu.md](UML/06_Sequence/SequenceDiagram_DayDu.md), mục 10.26*

### 10.27 Nhập khoản thu hộ bằng file Excel (US-29)

*Mã nguồn:* UtilityChargesPage.jsx · UtilityChargeController.importFile() · UtilityImportService · UtilityChargeService

![Sơ đồ tuần tự 10.27 – Nhập khoản thu hộ bằng file Excel (US-29)](UML/06_Sequence/png/10.27.png)

*Hình 10.27 – Nhập khoản thu hộ bằng file Excel (US-29). Mã nguồn sơ đồ (Mermaid): [SequenceDiagram_DayDu.md](UML/06_Sequence/SequenceDiagram_DayDu.md), mục 10.27*

### 10.28 Gửi thông báo thu phí (US-24)

*Mã nguồn:* PeriodNotifications.jsx · BillingNotificationController · NotificationService · NotificationChannel (InAppNotificationChannel)

![Sơ đồ tuần tự 10.28 – Gửi thông báo thu phí (US-24)](UML/06_Sequence/png/10.28.png)

*Hình 10.28 – Gửi thông báo thu phí (US-24). Mã nguồn sơ đồ (Mermaid): [SequenceDiagram_DayDu.md](UML/06_Sequence/SequenceDiagram_DayDu.md), mục 10.28*

### 10.29 Nhắc nợ và gửi lại (US-25)

*Mã nguồn:* PeriodNotifications.jsx · NotificationBatchDetailPage.jsx · BillingNotificationController.sendDebtReminders() · NotificationController.retry() · NotificationService

![Sơ đồ tuần tự 10.29 – Nhắc nợ và gửi lại (US-25)](UML/06_Sequence/png/10.29.png)

*Hình 10.29 – Nhắc nợ và gửi lại (US-25). Mã nguồn sơ đồ (Mermaid): [SequenceDiagram_DayDu.md](UML/06_Sequence/SequenceDiagram_DayDu.md), mục 10.29*

### 10.30 Gửi thông báo chung (US-26)

*Mã nguồn:* BroadcastForm.jsx · NotificationController.broadcast() · NotificationService — BQT

![Sơ đồ tuần tự 10.30 – Gửi thông báo chung (US-26)](UML/06_Sequence/png/10.30.png)

*Hình 10.30 – Gửi thông báo chung (US-26). Mã nguồn sơ đồ (Mermaid): [SequenceDiagram_DayDu.md](UML/06_Sequence/SequenceDiagram_DayDu.md), mục 10.30*

### 10.31 Cư dân xem và đánh dấu đã đọc thông báo (US-27)

*Mã nguồn:* MyNotificationsPage.jsx · MeNotificationController · ResidentNotificationService — RESIDENT

![Sơ đồ tuần tự 10.31 – Cư dân xem và đánh dấu đã đọc thông báo (US-27)](UML/06_Sequence/png/10.31.png)

*Hình 10.31 – Cư dân xem và đánh dấu đã đọc thông báo (US-27). Mã nguồn sơ đồ (Mermaid): [SequenceDiagram_DayDu.md](UML/06_Sequence/SequenceDiagram_DayDu.md), mục 10.31*

### 10.32 Cư dân gửi góp ý (US-33)

*Mã nguồn:* FeedbackPage.jsx · MeFeedbackController · FeedbackService — RESIDENT

![Sơ đồ tuần tự 10.32 – Cư dân gửi góp ý (US-33)](UML/06_Sequence/png/10.32.png)

*Hình 10.32 – Cư dân gửi góp ý (US-33). Mã nguồn sơ đồ (Mermaid): [SequenceDiagram_DayDu.md](UML/06_Sequence/SequenceDiagram_DayDu.md), mục 10.32*

### 10.33 Ban quản trị phản hồi và đổi trạng thái góp ý

*Mã nguồn:* FeedbackDetailPage.jsx · FeedbackController · FeedbackService · NotificationService.notifyHousehold()

![Sơ đồ tuần tự 10.33 – Ban quản trị phản hồi và đổi trạng thái góp ý](UML/06_Sequence/png/10.33.png)

*Hình 10.33 – Ban quản trị phản hồi và đổi trạng thái góp ý. Mã nguồn sơ đồ (Mermaid): [SequenceDiagram_DayDu.md](UML/06_Sequence/SequenceDiagram_DayDu.md), mục 10.33*

### 10.34 Xuất báo cáo thu phí (US-35)

*Mã nguồn:* FeeReportPage.jsx · ExportButtons.jsx · FeeReportController · FeeReportService · ReportAccessLogService

![Sơ đồ tuần tự 10.34 – Xuất báo cáo thu phí (US-35)](UML/06_Sequence/png/10.34.png)

*Hình 10.34 – Xuất báo cáo thu phí (US-35). Mã nguồn sơ đồ (Mermaid): [SequenceDiagram_DayDu.md](UML/06_Sequence/SequenceDiagram_DayDu.md), mục 10.34*

### 10.35 Cơ quan chức năng tra cứu xác thực cư trú (US-07)

*Mã nguồn:* AuthorityLookupPage.jsx · AuthorityController · AuthorityService · ReportAccessLogService — AUTHORITY

![Sơ đồ tuần tự 10.35 – Cơ quan chức năng tra cứu xác thực cư trú (US-07)](UML/06_Sequence/png/10.35.png)

*Hình 10.35 – Cơ quan chức năng tra cứu xác thực cư trú (US-07). Mã nguồn sơ đồ (Mermaid): [SequenceDiagram_DayDu.md](UML/06_Sequence/SequenceDiagram_DayDu.md), mục 10.35*

### 10.36 Báo cáo cư trú, biến động, PCCC (US-37)

*Mã nguồn:* ResidenceReportPage.jsx · AuthorityReportController · AuthorityReportService · ReportAccessLogService — AUTHORITY, BQT

![Sơ đồ tuần tự 10.36 – Báo cáo cư trú, biến động, PCCC (US-37)](UML/06_Sequence/png/10.36.png)

*Hình 10.36 – Báo cáo cư trú, biến động, PCCC (US-37). Mã nguồn sơ đồ (Mermaid): [SequenceDiagram_DayDu.md](UML/06_Sequence/SequenceDiagram_DayDu.md), mục 10.36*

### 10.37 Tự động lập kỳ thu hằng tháng

*Mã nguồn:* MonthlyAutoBillingScheduler.runMonthlyBilling() · MonthlyAutoBillingService · ReceivableRepository · NotificationService · ParkingBillingService

![Sơ đồ tuần tự 10.37 – Tự động lập kỳ thu hằng tháng](UML/06_Sequence/png/10.37.png)

*Hình 10.37 – Tự động lập kỳ thu hằng tháng. Mã nguồn sơ đồ (Mermaid): [SequenceDiagram_DayDu.md](UML/06_Sequence/SequenceDiagram_DayDu.md), mục 10.37*

### 10.38 Tổng quan thu phí (US-34)

*Mã nguồn:* FeeDashboardPage.jsx · DashboardController · FeeStatisticsService — BQT, ACCOUNTANT

![Sơ đồ tuần tự 10.38 – Tổng quan thu phí (US-34)](UML/06_Sequence/png/10.38.png)

*Hình 10.38 – Tổng quan thu phí (US-34). Mã nguồn sơ đồ (Mermaid): [SequenceDiagram_DayDu.md](UML/06_Sequence/SequenceDiagram_DayDu.md), mục 10.38*

### 10.39 Yêu cầu sửa chữa (US-31, US-32)

*Mã nguồn:* RepairRequestsPage.jsx · RepairRequestDetailPage.jsx · MeRepairRequestController · RepairRequestController · RepairRequestService · NotificationService.notifyHousehold() — RESIDENT gửi và theo dõi; BQT, ACCOUNTANT xử lý

![Sơ đồ tuần tự 10.39 – Yêu cầu sửa chữa (US-31, US-32)](UML/06_Sequence/png/10.39.png)

*Hình 10.39 – Yêu cầu sửa chữa (US-31, US-32). Mã nguồn sơ đồ (Mermaid): [SequenceDiagram_DayDu.md](UML/06_Sequence/SequenceDiagram_DayDu.md), mục 10.39*

### 10.40 Đăng ký gửi xe (US-30, US-28)

*Mã nguồn:* VehiclesPage.jsx · UtilityChargesPage.jsx · MeVehicleController · VehicleController · VehicleService · UtilityChargeController · ParkingBillingService · NotificationService.notifyHousehold() — RESIDENT đăng ký và hủy; BQT, ACCOUNTANT duyệt, đổi chỗ để xe, lập phí gửi xe

![Sơ đồ tuần tự 10.40 – Đăng ký gửi xe (US-30, US-28)](UML/06_Sequence/png/10.40.png)

*Hình 10.40 – Đăng ký gửi xe (US-30, US-28). Mã nguồn sơ đồ (Mermaid): [SequenceDiagram_DayDu.md](UML/06_Sequence/SequenceDiagram_DayDu.md), mục 10.40*

---

## 11. THIẾT KẾ BẢO MẬT

### 11.1 Tổng quan kiến trúc bảo mật

Bảo mật của BlueMoon dựa trên Spring Security (phiên bản do Spring Boot 4.1.2 quản lý) và thư viện JJWT 0.12.6. Mã nguồn nằm trong `backend/src/main/java/com/example/bluemoon/security/` và `config/PasswordConfig.java`.

* **Mật khẩu:** băm bằng `BCryptPasswordEncoder` với độ mạnh mặc định của Spring Security. CSDL chỉ lưu `password_hash`; không DTO phản hồi nào chứa trường này.
* **Xác thực không trạng thái:** `SessionCreationPolicy.STATELESS`. Sau khi đăng nhập, client gửi JWT trong header `Authorization: Bearer <token>`.
* **JWT (`JwtService`):** claim `sub` = tên đăng nhập, `userId`, `roles`, `iat`, `exp`. Khóa ký HMAC lấy từ `jwt.secret` (biến môi trường `JWT_SECRET`); thời hạn lấy từ `jwt.expiration-seconds` (`JWT_EXPIRATION_SECONDS`), mặc định 28.800 giây (8 giờ). Không có refresh token.
* **Kiểm tra lại ở mỗi request (`JwtAuthenticationFilter`):** ngoài chữ ký và hạn dùng, bộ lọc đọc lại tài khoản từ CSDL và từ chối khi tài khoản không còn tồn tại, đã bị khóa, hoặc token được cấp trước lần đổi mật khẩu gần nhất (`iat < passwordChangedAt`). Vai trò được nạp lại từ CSDL chứ không lấy từ claim, nên việc đổi vai trò có hiệu lực ngay ở request kế tiếp.
* **Phân quyền theo vai trò:** toàn bộ quy tắc nằm trong `SecurityConfig` theo mẫu URL và phương thức HTTP. Mã nguồn **không dùng** `@PreAuthorize`.
* **Cô lập dữ liệu cư dân:** các endpoint `/me/**` không nhận mã hộ từ client. `CurrentHouseholdResolver` xác định hộ từ tài khoản đang đăng nhập (`app_user.resident_id` → nhân khẩu → hộ); tài khoản chưa gắn nhân khẩu hoặc nhân khẩu đã rời hộ bị từ chối.
* **Đăng xuất:** `POST /auth/logout` yêu cầu đã đăng nhập và trả 204; backend không lưu danh sách token thu hồi, frontend xóa token khỏi `sessionStorage`.

### 11.2 Sơ đồ luồng xác thực và phân quyền JWT

```mermaid
sequenceDiagram
    autonumber
    participant C as Trình duyệt (React)
    participant F as JwtAuthenticationFilter
    participant J as JwtService
    participant DB as PostgreSQL
    participant S as Quy tắc SecurityConfig
    participant K as Controller

    C->>F: HTTP request (Authorization: Bearer token)
    alt Không có header Bearer
        F->>S: Chuyển tiếp, chưa xác thực
        alt Endpoint công khai (OPTIONS, /auth/login, GET /health)
            S->>K: Cho qua
        else Endpoint cần đăng nhập
            S-->>C: 401 UNAUTHORIZED
        end
    else Có token
        F->>J: Kiểm tra chữ ký, hạn dùng, đọc username
        alt Token sai hoặc hết hạn
            F-->>C: 401 TOKEN_INVALID
        else Token hợp lệ
            F->>DB: Tìm tài khoản kèm vai trò
            alt Không có tài khoản, bị khóa, hoặc iat < passwordChangedAt
                F-->>C: 401 TOKEN_INVALID
            else Tài khoản hợp lệ
                F->>S: Đặt Authentication (ROLE_* từ CSDL)
                alt Vai trò không khớp quy tắc của URL
                    S-->>C: 403 FORBIDDEN
                else Được phép
                    S->>K: Gọi controller
                    K-->>C: Phản hồi nghiệp vụ
                end
            end
        end
    end
```

*Hình 11.1 – Luồng xác thực và phân quyền cho mỗi request. Bản chi tiết: mục [10.2](#102-xác-thực-jwt-và-phân-quyền-cho-mỗi-request).*

Phản hồi lỗi bảo mật dùng cùng khuôn `{ "success": false, "code": …, "message": … }`:

| Tình huống | HTTP | `code` |
| --- | :---: | --- |
| Sai tên đăng nhập, sai mật khẩu hoặc tài khoản bị khóa khi đăng nhập | 401 | `INVALID_CREDENTIALS` |
| Không gửi token tới endpoint cần đăng nhập | 401 | `UNAUTHORIZED` |
| Token sai, hết hạn, tài khoản bị khóa, token cấp trước lần đổi mật khẩu | 401 | `TOKEN_INVALID` |
| Đã đăng nhập nhưng vai trò không được phép | 403 | `FORBIDDEN` |

### 11.3 Chính sách mật khẩu

| Thao tác | Endpoint | Quy tắc (theo DTO và service) |
| --- | --- | --- |
| BQT tạo tài khoản | `POST /users` | Mật khẩu ban đầu 6 – 128 ký tự; tài khoản mới có `mustChangePassword = true` |
| Người dùng đổi mật khẩu | `PATCH /me/password` | Phải nhập đúng mật khẩu hiện tại; mật khẩu mới 8 – 128 ký tự, không trùng tên đăng nhập, phải khớp ô xác nhận; cập nhật `passwordChangedAt` nên các token cũ mất hiệu lực |
| BQT đặt lại mật khẩu | `POST /users/{id}/password-reset` | Mật khẩu tạm 8 – 128 ký tự; nếu không nhập, hệ thống sinh ngẫu nhiên 10 ký tự bằng `SecureRandom`; đặt `mustChangePassword = true`, cập nhật `passwordChangedAt` |

* Không có quy tắc bắt buộc chữ hoa, chữ số hay ký tự đặc biệt.
* `mustChangePassword` được trả trong thông tin người dùng; việc buộc đổi mật khẩu trước khi dùng chức năng khác do frontend thực hiện (`Protected` trong `App.jsx` chuyển mọi route về `/ho-so`). Backend không chặn các API khác khi cờ này còn bật.
* BQT không thể tự khóa tài khoản, tự bỏ vai trò BQT hay tự đặt lại mật khẩu của chính mình qua chức năng quản trị (`SelfLockoutException`, `SelfResetNotAllowedException` trong `UserService`).

### 11.4 Ma trận bảo vệ endpoint

Các quy tắc được Spring Security xét theo thứ tự khai báo; quy tắc khớp đầu tiên quyết định. Bảng dưới gom theo mẫu URL của `SecurityConfig` (đường dẫn không gồm tiền tố `/api/v1` do reverse proxy cắt bỏ).

| Mẫu URL | Phương thức | Vai trò được phép |
| --- | --- | --- |
| `/**` | OPTIONS | Công khai |
| `/auth/login` | Mọi phương thức | Công khai |
| `/health` (chỉ có ở profile `docker`) | GET | Công khai |
| `/auth/logout`, `/me`, `/me/password` và các URL không có quy tắc riêng | Mọi phương thức | Mọi tài khoản đã đăng nhập |
| `/users/**`, `/roles/**` | Mọi phương thức | BQT |
| `/apartments/**` | GET | BQT, Kế toán |
| | POST, PUT | BQT |
| `/households/**` | GET | BQT, Kế toán |
| | Phương thức khác | BQT |
| `/residents/**` | GET | BQT, Kế toán |
| | POST, PUT, DELETE | BQT |
| `/search` | GET | BQT, Kế toán |
| `/me/household`, `/me/resident-requests/**` | — | Cư dân |
| `/resident-requests/**` | Mọi phương thức | BQT |
| `/authority/reports/**` | GET | Cơ quan chức năng, BQT |
| `/authority/**` (còn lại) | GET | Cơ quan chức năng |
| `/fee-categories/**`, `/fee-calculation/preview` | GET, POST, PUT, PATCH | BQT, Kế toán |
| `/billing-periods/**` | GET, POST, PUT, DELETE | BQT, Kế toán |
| `/billing-periods/{id}/status` | PATCH | BQT |
| `/billing-periods/{id}/utility-charges/**` | Mọi phương thức | BQT, Kế toán |
| `/billing-periods/{id}/notifications/fee-notices`, `…/debt-reminders` | POST | BQT, Kế toán |
| `/utility-rates` | GET | BQT, Kế toán |
| `/utility-rates/{serviceType}` | PUT | BQT |
| `/payments/cash` | POST | BQT, Kế toán |
| `/payments/receipts/**` | GET | BQT, Kế toán |
| `/payment-settings/bank-transfer` | GET | BQT, Kế toán |
| | PUT | BQT |
| `/me/receivables/**`, `/me/payments/**`, `/me/payment-info`, `/me/donations` | GET | Cư dân |
| `/donation-campaigns`, `/donation-campaigns/{id}` | GET | BQT, Kế toán, Cư dân |
| | POST, PUT; PATCH `…/status` | BQT |
| `/donation-campaigns/{id}/donations` | GET, POST | BQT, Kế toán |
| `/donation-campaigns/{id}/statistics`, `…/statistics/export`, `…/handovers` | GET | BQT, Kế toán |
| `/donation-campaigns/{id}/handovers` | POST | BQT |
| `/donation-campaigns/{id}/handover-draft/export` | GET | BQT |
| `/donation-handovers/{id}`, `…/export` | GET | BQT, Kế toán |
| `/donation-handovers/{id}/cancel` | PATCH | BQT |
| `/notifications/broadcast` | POST | BQT |
| `/notifications/batches/**` | GET; POST `…/retry` | BQT, Kế toán |
| `/me/notifications/**` | Mọi phương thức | Cư dân |
| `/me/feedbacks/**` | Mọi phương thức | Cư dân |
| `/feedbacks/**` | Mọi phương thức | BQT |
| `/me/repair-requests/**` | Mọi phương thức | Cư dân |
| `/repair-requests/**` | Mọi phương thức | BQT, Kế toán |
| `/me/vehicles/**` | Mọi phương thức | Cư dân |
| `/vehicles/**` | Mọi phương thức | BQT, Kế toán |
| `/dashboard/**`, `/reports/**` | GET | BQT, Kế toán |

Các nhóm `/utility-rates/**`, `/dashboard/**`, `/reports/**`, `/donation-handovers/**`, `/payment-settings/**`, `/notifications/**`, `/authority/reports/**` có thêm quy tắc `denyAll()` cho mọi phương thức và đường dẫn ngoài những dòng nêu trên.

Phía frontend, `App.jsx` bọc từng route bằng `Protected` với danh sách vai trò tương ứng (`auth/permissions.js`) và menu chỉ hiện mục phù hợp vai trò. Đây là lớp hỗ trợ trải nghiệm; quyền thực sự do backend quyết định.

### 11.5 Các cơ chế bảo vệ khác

* **Kiểm tra dữ liệu đầu vào:** DTO dùng Bean Validation (`@Valid`); `GlobalExceptionHandler` chuyển các ngoại lệ nghiệp vụ đã định nghĩa về một khuôn phản hồi có mã lỗi.
* **Truy vấn có tham số:** JPA / JPQL và SQL với tham số đặt tên qua `NamedParameterJdbcTemplate` (lớp `Db`); không ghép giá trị người dùng vào câu SQL.
* **Tải tệp:** giới hạn 5 MB mỗi tệp, 6 MB mỗi request (`spring.servlet.multipart.*`); ảnh sự cố chỉ nhận JPEG, PNG, WebP và tối đa 5 ảnh cho một yêu cầu; ảnh được trả qua API có kiểm tra quyền theo hộ.
* **Giới hạn tần suất góp ý:** mặc định 10 góp ý mỗi tài khoản mỗi ngày (`429 FEEDBACK_LIMIT_EXCEEDED`).
* **Nhật ký truy cập dữ liệu dân cư:** `ReportAccessLogService` ghi vào `report_access_log` các lượt tra cứu của cơ quan chức năng, lượt xem báo cáo mức cá nhân và lượt xuất báo cáo dân cư (ai, lúc nào, loại báo cáo, bộ lọc, mục đích, số văn bản).
* **CSRF:** tắt, vì API không dùng cookie phiên mà dùng Bearer token.
* **CORS:** `allowedOriginPatterns("*")`, cho phép credentials, công khai các header `Content-Disposition`, `X-Export-Id`, `X-Document-Status`. Khi chạy bằng Docker Compose, trình duyệt gọi API cùng origin qua Nginx nên không cần CORS.
* **Triển khai:** container backend chạy bằng người dùng không phải root; cổng web chỉ gắn vào `127.0.0.1`; trong `compose.yaml` backend và PostgreSQL không mở cổng ra máy chủ; bí mật (`JWT_SECRET`, mật khẩu CSDL) truyền qua biến môi trường trong tệp `.env`.

### 11.6 Hạn chế bảo mật đã biết

1. Hệ thống không có chức năng khóa tạm hay giới hạn tần suất khi đăng nhập sai nhiều lần; yêu cầu NFR-07 đã loại khỏi phạm vi.
2. Việc buộc đổi mật khẩu lần đầu chỉ được thực thi ở frontend.
3. Không có refresh token và không thu hồi được từng token riêng lẻ; token chỉ mất hiệu lực khi hết hạn, khi đổi / đặt lại mật khẩu hoặc khi tài khoản bị khóa.
4. Token lưu trong `sessionStorage`, nên có thể bị đọc nếu ứng dụng dính lỗi XSS.
5. CORS đang cho phép mọi origin kèm credentials; cần thu hẹp khi triển khai thật.
6. Chưa có bảng audit chung cho các thao tác thêm, sửa, xóa dữ liệu nghiệp vụ; mới có nhật ký cho tra cứu và báo cáo dân cư.
7. HTTPS chưa được cấu hình trong kho mã; `nginx.conf` chỉ lắng nghe HTTP, việc kết thúc TLS thuộc về hạ tầng triển khai.

---

## 12. KẾT LUẬN

### 12.1 Tóm tắt thiết kế hệ thống

Tài liệu mô tả thiết kế của hệ thống BlueMoon ở trạng thái mã nguồn nhánh `sprint_2`:

* **Kiến trúc:** ứng dụng web ba tầng. Frontend React 18 + Vite 6 (SPA, phục vụ bằng Nginx); backend Spring Boot 4.1.2 trên Java 25 theo lớp Controller – Service – Repository; CSDL PostgreSQL 17; đóng gói bằng Docker Compose.
* **Backend:** 36 controller với 141 endpoint REST, 36 lớp service nghiệp vụ cùng các lớp xuất tệp và thông báo, 17 entity JPA và 17 repository; 11 bảng còn lại truy cập bằng SQL qua lớp `Db`.
* **Cơ sở dữ liệu:** 29 bảng, tạo bằng migration Flyway `V1__initial_database_setup.sql`, bổ sung chỉ mục và trigger bằng các lớp khởi tạo trong `config/`.
* **Frontend:** 41 trang, 48 route, menu và dashboard theo bốn vai trò, hỗ trợ giao diện sáng / tối.
* **Bảo mật:** JWT không trạng thái, BCrypt, phân quyền theo vai trò tại `SecurityConfig`, cô lập dữ liệu theo hộ cho cư dân.
* **Tài liệu thiết kế đi kèm:** 7 sơ đồ use case, 11 sơ đồ lớp, sơ đồ thành phần, sơ đồ triển khai, 40 sơ đồ hoạt động và 40 sơ đồ tuần tự (chương 4 – 6, 9, 10).

### 12.2 Mức độ đáp ứng yêu cầu

Đánh giá dưới đây dựa trên việc đối chiếu mã nguồn với SRS, **không** dựa trên số liệu đo hiệu năng hay kết quả nghiệm thu. Kết quả kiểm thử xem [testing/TEST_REPORT.md](testing/TEST_REPORT.md).

| Nhóm yêu cầu | User story | Trạng thái trong mã nguồn |
| --- | --- | --- |
| Tài khoản, phân quyền | US-08, US-09, US-10 | Đã có đủ API và màn hình |
| Căn hộ, hộ, nhân khẩu, biến động, tìm kiếm | US-38, US-01, US-02, US-03, US-04 | Đã có đủ API và màn hình |
| Đề nghị của cư dân, tra cứu của cơ quan chức năng | US-05, US-06, US-07 | Đã có đủ API và màn hình |
| Khoản thu, tính phí, kỳ thu | US-12, US-13, US-14 | Đã có; thêm tác vụ tự động lập kỳ thu đầu tháng |
| Thu tiền, công nợ, chuyển khoản QR | US-15, US-16, US-17, US-21 | Đã có. Chỉ ghi nhận thu tiền mặt; chuyển khoản mới dừng ở hiển thị thông tin và QR tĩnh, chưa đối soát |
| Đóng góp tự nguyện | US-18, US-36 | Đã có đủ API và màn hình |
| Thu hộ, gửi xe | US-29, US-28, US-30 | Đã có đủ API và màn hình |
| Thông báo | US-24, US-25, US-26, US-27 | Đã có; kênh gửi là thông báo trong ứng dụng |
| Sửa chữa, góp ý | US-31, US-32, US-33 | Đã có đủ API và màn hình |
| Thống kê, báo cáo | US-34, US-35, US-37 | Đã có; xuất XLSX / PDF |

Mức đáp ứng yêu cầu phi chức năng xem bảng ở mục [3.4](#34-yêu-cầu-phi-chức-năng-non-functional-requirements). Các yêu cầu về hiệu năng (NFR-01 … NFR-04) có biện pháp thiết kế tương ứng nhưng chưa có số đo.

### 12.3 Hạn chế đã biết và hướng phát triển

**Hạn chế của phiên bản hiện tại**

1. **Khởi tạo CSDL:** V1 gộp chung lược đồ và dữ liệu mẫu; hàm `f_unaccent` mà V1 cần được tạo riêng bởi callback `beforeMigrate.sql` (đã chạy thử trên PostgreSQL 17.2 trống ngày 22/12/2026).
2. **Ràng buộc ở CSDL còn thiếu:** chưa có `UNIQUE` cho `household.household_code`, `apartment.apartment_no`; lịch sử biến động chưa được bảo vệ bằng trigger; bảng `household` còn cột cũ `area`, `floor`; ràng buộc `CHECK` giới tính cho phép `OTHER` trong khi enum `Gender` chỉ có `MALE`, `FEMALE`.
3. **Thanh toán:** chưa ghi nhận và đối soát thanh toán chuyển khoản (`PaymentMethod.TRANSFER` đã khai báo nhưng chưa có luồng sử dụng); chưa có chức năng hủy phiếu thu.
4. **Thông báo:** chưa gửi qua email, SMS hay ứng dụng nhắn tin.
5. **Bảo mật:** các điểm ở mục [11.6](#116-hạn-chế-bảo-mật-đã-biết).
6. **Vận hành:** chưa có kịch bản sao lưu CSDL định kỳ, chưa có cấu hình HTTPS và giám sát.

**Hướng phát triển**

* Tách migration lược đồ khỏi dữ liệu mẫu, bổ sung các ràng buộc `UNIQUE` còn thiếu vào migration; dùng `ddl-auto=validate` cho mọi môi trường.
* Thực thi `mustChangePassword` ở backend, thu hẹp CORS.
* Ghi nhận thanh toán chuyển khoản và đối soát; hủy phiếu thu có kiểm soát.
* Thêm kênh gửi thông báo ngoài ứng dụng.
* Bảng audit chung cho thao tác nghiệp vụ; sao lưu và giám sát khi triển khai.

---

**HẾT TÀI LIỆU**
