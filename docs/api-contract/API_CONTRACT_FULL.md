# API CONTRACT TỔNG HỢP – HỆ THỐNG BLUEMOON (IT3180 – SE_07)

| Mục | Nội dung |
| --- | --- |
| Phiên bản | 2.0 (thay thế và hợp nhất `docs/API_CONTRACT.md` và `docs/API_CONTRACT_US21_24_25_26_27.md`) |
| Ngày lập | 18/12/2026 (cập nhật 19/12/2026 theo commit `b638120`) |
| Nguồn sự thật | Mã nguồn backend nhánh `sprint_1`, commit `b638120` (`backend/src/main/java/com/example/bluemoon`) |
| Phạm vi | **141 endpoint** thuộc 36 controller, phủ các US-01…US-37 đã cài đặt (trừ US-11, 19, 20, 22, 23 chưa có API) |
| Tài liệu đối chiếu | 2 file API contract cũ trong `docs/`, `Software_Design_Description.md`, `frontend2/src/api/services.js`, Google Drive: `SE_07-W02-UserStory` (User Story + Acceptance Criteria), `sprint1_review.md` |
| Điểm lệch | Xem file đi kèm `API_CONTRACT_DIFF_REPORT.md` |

> Quy ước đọc tài liệu: các tên trường, mã lỗi, thông điệp được chép nguyên văn từ code. Khi tài liệu cũ và code khác nhau, tài liệu này theo **code**.

## MỤC LỤC

1. Quy ước chung
2. Enum dùng chung
3. Bảng mã lỗi
4. Bảng tổng hợp 141 endpoint và phân quyền
5. Đặc tả chi tiết theo module
   - 5.1 Xác thực và hồ sơ cá nhân (US-08, US-10)
   - 5.2 Tài khoản và vai trò (US-09)
   - 5.3 Căn hộ (hạ tầng cho US-01)
   - 5.4 Hộ gia đình (US-01)
   - 5.5 Nhân khẩu và biến động (US-02, US-03)
   - 5.6 Tìm kiếm nhanh (US-04)
   - 5.7 Cổng cư dân và đề nghị cư trú (US-05, US-06)
   - 5.8 Tra cứu của cơ quan chức năng (US-07)
   - 5.9 Danh mục khoản thu và tính thử phí (US-12, US-13)
   - 5.10 Kỳ thu và lập danh sách khoản phải thu (US-14)
   - 5.11 Thu tiền mặt và phiếu thu (US-15)
   - 5.12 Theo dõi công nợ (US-16)
   - 5.13 Tài chính của cư dân (US-17)
   - 5.14 Đợt vận động đóng góp (US-18)
   - 5.15 Thông tin chuyển khoản và QR (US-21)
   - 5.16 Thông báo (US-24, US-25, US-26, US-27)
   - 5.17 Thu hộ điện, nước, internet, gửi xe (US-29)
   - 5.18 Góp ý và đánh giá dịch vụ (US-33)
   - 5.19 Tổng quan và thống kê thu phí (US-34)
   - 5.20 Báo cáo thu phí (US-35)
   - 5.21 Thống kê đóng góp và biên bản giao nhận (US-36)
   - 5.22 Báo cáo dân cư cho cơ quan chức năng (US-37)
   - 5.23 Health check
   - 5.24 Yêu cầu sửa chữa (US-31, US-32)
   - 5.25 Đăng ký gửi xe (US-28, US-30)
6. Schema dữ liệu tham chiếu (DTO)

---

## 1. Quy ước chung

### 1.1 Địa chỉ gọi API

| Môi trường | Base URL | Ghi chú |
| --- | --- | --- |
| Backend chạy trực tiếp | `http://localhost:8080` | Không có context path. Endpoint viết như trong tài liệu, ví dụ `http://localhost:8080/households`. |
| Qua frontend (Vite dev, port 5173) | `http://localhost:5173/api/v1` | `vite.config.js` bỏ tiền tố `/api/v1` (hoặc `/api`) rồi chuyển về backend 8080. |
| Docker Compose (nginx) | `http://<host>/api/v1` | `frontend2/nginx.conf` bỏ tiền tố `/api/v1/` rồi chuyển về `backend:8080`. |

Frontend dùng biến `VITE_API_BASE_URL`, mặc định `/api/v1` (`frontend2/src/api/http.js`). **Mọi đường dẫn trong tài liệu này là đường dẫn phía backend**, không kèm tiền tố proxy.

### 1.2 Xác thực

- Cơ chế: JWT không trạng thái (stateless). Gửi header `Authorization: Bearer <accessToken>` cho mọi endpoint, trừ `POST /auth/login`, `GET /health` và `OPTIONS`.
- Thời hạn token: `jwt.expiration-seconds`, mặc định `28800` giây (8 giờ).
- Mỗi request, `JwtAuthenticationFilter` đọc lại người dùng từ CSDL: tài khoản không tồn tại hoặc bị khóa, hoặc token được cấp trước thời điểm đổi/đặt lại mật khẩu (`passwordChangedAt`) đều bị từ chối `401 TOKEN_INVALID`. Vai trò cũng được nạp lại từ CSDL ở mỗi request (không đọc từ token), nên khi vai trò thay đổi token vẫn dùng được nhưng quyền mới có hiệu lực ngay: gọi endpoint không còn quyền sẽ nhận `403 FORBIDDEN`.
- `POST /auth/logout` không thu hồi token phía máy chủ; frontend tự xóa token.
- Thiếu header `Authorization` ở endpoint cần đăng nhập: `401 UNAUTHORIZED` (`"Chưa đăng nhập hoặc phiên làm việc đã hết hạn"`).
- Token sai chữ ký, hỏng hoặc hết hạn: `401 TOKEN_INVALID` (`"Token không hợp lệ hoặc đã hết hạn"` / `"Token không hợp lệ"`), do `JwtAuthenticationFilter` trả trực tiếp. Tài khoản không tồn tại hoặc bị khóa: `401 TOKEN_INVALID` (`"Tài khoản không tồn tại hoặc đã bị khóa"`); token cấp trước lần đổi/đặt lại mật khẩu: `401 TOKEN_INVALID` (`"Token không còn hợp lệ"`).
- Đủ đăng nhập nhưng sai vai trò: `403 FORBIDDEN`. Thông điệp riêng cho `/dashboard/**` (`"Bạn không có quyền xem tổng quan thu phí toàn chung cư"`), `/reports/**` (`"Bạn không có quyền lập báo cáo thu phí"`), `/authority/reports/**` (`"Bạn không có quyền xem báo cáo dân cư"`); còn lại `"Bạn không có quyền thực hiện thao tác này"`.

Vai trò (`RoleCode`): `BQT` (Ban quản trị), `ACCOUNTANT` (Kế toán), `RESIDENT` (Cư dân), `AUTHORITY` (Cơ quan chức năng). Một tài khoản có thể có nhiều vai trò.

### 1.3 Khuôn response thành công – `ApiResponse<T>`

```json
{
  "success": true,
  "message": "Lấy danh sách hộ gia đình thành công",
  "data": { }
}
```

- `201 Created` cho thao tác tạo mới; `200 OK` cho đọc/cập nhật; `204 No Content` (không có body) cho `DELETE`, `PATCH /me/password`, `POST /auth/logout`.
- Ngoại lệ không bọc `ApiResponse`: `GET /health` trả `{ "status": "UP" }`; các endpoint xuất file trả nhị phân (mục 1.6).

### 1.4 Khuôn phân trang – `PageResponse<T>`

```json
{
  "content": [ ],
  "page": 1,
  "size": 20,
  "totalElements": 135,
  "totalPages": 7
}
```

- `page` bắt đầu từ **1**. `size` mặc định **20**.
- Giới hạn `size`: tối đa **100** ở hầu hết endpoint. Ở các endpoint dùng `Integer page/size` không bắt buộc (US-28, 29, 30, 31, 32, 33, 35, 37), giá trị sai được tự chuẩn hóa (`page < 1` thành 1, `size < 1` thành 20, `size > 100` thành 100) thay vì báo lỗi. Ở các endpoint có `@Min/@Max`, giá trị sai trả `400 VALIDATION_ERROR`. Ngoại lệ: `GET /users`, `GET /households`, `GET /apartments` **không** giới hạn `size` tối đa (xem `API_CONTRACT_DIFF_REPORT.md` C-04); `GET /users` không kiểm tra `page/size`, gửi `page < 1` hoặc `size < 1` trả `400 VALIDATION_ERROR` với thông điệp tiếng Anh của Spring Data.
- Ngoại lệ: `GET /billing-periods/{id}/receivables` trả `ReceivablePageResponse` (thêm trường `summary`).

### 1.5 Khuôn response lỗi – `ApiErrorResponse`

```json
{
  "success": false,
  "code": "VALIDATION_ERROR",
  "message": "Dữ liệu không hợp lệ",
  "errors": { "fullName": "Họ tên không được để trống" },
  "details": { }
}
```

- `errors` (map `tên trường` → `thông điệp`) và `details` (object tùy loại lỗi) chỉ xuất hiện khi có giá trị (`@JsonInclude(NON_NULL)`).
- Tên trường lồng nhau dùng dấu chấm và chỉ số mảng, ví dụ `head.identityNumber`, `items[0].amount`, `profile.identityNumber`.
- Một số lỗi đặt `errors` ở **cả** top-level và `details.errors` để tương thích ngược: `FeeCategoryValidationException`, `FeeCategoryDuplicateException`, `HasTransactionsException`. `InvalidBillingPeriodDateRangeException` đặt ở `errors.endDate` và `details.endDate`.
- Lỗi `401`/`403` do Spring Security trả chỉ có `success`, `code`, `message`.

### 1.6 Endpoint xuất file

Các endpoint `.../export` và `.../import-template` trả nhị phân, không bọc `ApiResponse`:

| Header | Giá trị |
| --- | --- |
| `Content-Type` | `XLSX`: `application/vnd.openxmlformats-officedocument.spreadsheetml.sheet`; `PDF`: `application/pdf`; `DOCX`: `application/vnd.openxmlformats-officedocument.wordprocessingml.document` |
| `Content-Disposition` | `attachment; filename="<tên ASCII>"; filename*=UTF-8''<tên UTF-8 đã mã hóa>` |
| `Cache-Control` | `no-store` |
| `X-Export-Id` | id bản ghi nhật ký truy cập báo cáo (`report_access_log`) nếu có |
| `X-Document-Status` | `OFFICIAL` hoặc `DRAFT` (chỉ biên bản giao nhận US-36) |

Các header trên được expose qua CORS. Nếu có lỗi, endpoint xuất file vẫn trả JSON `ApiErrorResponse`. Số dòng chi tiết tối đa mỗi file: `bluemoon.report.max-export-rows` (mặc định 20000); vượt quá trả `422 REPORT_TOO_LARGE` (`details: { rowCount, maxRows }`).

Hai endpoint lấy ảnh đính kèm yêu cầu sửa chữa (5.24.8, 5.24.9) cũng trả nhị phân, không bọc `ApiResponse`, nhưng dùng header riêng: `Content-Type` là loại ảnh (`image/jpeg`, `image/png`, `image/webp`), `Cache-Control: private, max-age=3600`, `X-Content-Type-Options: nosniff`; không có `Content-Disposition`. Khi lỗi vẫn trả JSON `ApiErrorResponse`.

### 1.7 Kiểu dữ liệu

| Kiểu | Định dạng | Ví dụ |
| --- | --- | --- |
| Ngày (`LocalDate`) | `yyyy-MM-dd` | `"2026-12-18"` |
| Thời điểm (`Instant`) | ISO-8601 UTC | `"2026-12-18T02:30:00Z"` |
| Tiền (`BigDecimal`) | số JSON, VND, thường làm tròn `HALF_UP` về số nguyên | `850000` |
| Diện tích (`BigDecimal`) | tối đa 2 chữ số thập phân | `75.5` |
| Tỷ lệ | số thực, phần trăm (0–100) | `87.5` |

- Múi giờ nghiệp vụ ("hôm nay", "đầu ngày"): `Asia/Ho_Chi_Minh` (`TimeConfig.BUSINESS_ZONE`).
- Enum truyền dạng chuỗi in hoa đúng tên (ví dụ `"MALE"`). Sai giá trị enum ở query trả `400 VALIDATION_ERROR` (`"Tham số không hợp lệ"`), ở body trả `400 VALIDATION_ERROR` (`"Giá trị không hợp lệ"`).
- CORS: cho phép mọi origin (`allowedOriginPatterns = *`), các method `GET, POST, PUT, PATCH, DELETE, OPTIONS`, có credentials.

---

## 2. Enum dùng chung

| Enum | Giá trị | Ghi chú |
| --- | --- | --- |
| `RoleCode` | `BQT`, `ACCOUNTANT`, `RESIDENT`, `AUTHORITY` | |
| `Gender` | `MALE`, `FEMALE` | |
| `HouseholdStatus` | `ACTIVE`, `INACTIVE`, `ALL` | `ALL` chỉ dùng làm bộ lọc |
| `ResidencyStatus` | `RESIDING`, `TEMPORARILY_ABSENT`, `TEMPORARY_RESIDENCE`, `MOVED_OUT`, `DECEASED` | |
| `ResidentEntryType` | `MOVE_IN`, `BIRTH`, `TEMPORARY_RESIDENCE`, `EXISTING` | |
| `MovementType` | `MOVE_IN`, `MOVE_OUT`, `TRANSFER`, `BIRTH`, `DEATH`, `TEMPORARY_ABSENCE`, `TEMPORARY_RESIDENCE`, `RETURN` | `BIRTH` chỉ sinh ra khi thêm nhân khẩu |
| `SearchType` | `ALL`, `HOUSEHOLD`, `RESIDENT` | US-04 |
| `AuthoritySearchType` | `IDENTITY_NUMBER`, `HOUSEHOLD_CODE`, `APARTMENT_NO`, `FULL_NAME` | US-07 |
| `ResidentRequestType` | `PROFILE_UPDATE`, `TEMPORARY_ABSENCE`, `TEMPORARY_RESIDENCE` | |
| `ResidentRequestStatus` | `PENDING`, `APPROVED`, `REJECTED`, `CANCELLED` | |
| `FeeKind` | `MANDATORY`, `VOLUNTARY` | |
| `CalculationMethod` | `PER_AREA`, `FIXED`, `MANUAL` | |
| `BillingCycle` | `MONTHLY`, `ONE_TIME` | |
| `BillingPeriodStatus` | `OPEN`, `CLOSED` | |
| `PaymentStatus` | `UNPAID`, `PARTIALLY_PAID`, `PAID` | Bộ lọc công nợ còn nhận `ALL`, `OVERDUE` |
| `PaymentMethod` | `CASH`, `TRANSFER` | |
| `DonationCampaignStatus` | `OPEN`, `CLOSED` | |
| `NotificationType` | `FEE_NOTICE`, `DEBT_REMINDER`, `MAINTENANCE`, `UTILITY`, `SECURITY`, `GENERAL` | 2 loại đầu chỉ phát từ kỳ thu |
| `NotificationPriority` | `IMPORTANT`, `NORMAL` | |
| `NotificationTargetType` | `SINGLE_HOUSEHOLD`, `HOUSEHOLD_GROUP`, `BY_FLOOR`, `ALL_HOUSEHOLDS` | |
| `NotificationDeliveryStatus` | `SENT`, `FAILED`, `SKIPPED` | |
| `NotificationBatchStatus` | `COMPLETED`, `PARTIAL_FAILURE`, `FAILED` | |
| `UtilityServiceType` | `ELECTRICITY`, `WATER`, `INTERNET`, `PARKING_CAR`, `PARKING_MOTORBIKE`, `PARKING_BICYCLE` | US-29 |
| `UtilityInputMode` | `FIXED_AMOUNT`, `METER_READING`, `QUANTITY` | |
| `PricingModel` | `FLAT`, `TIERED` | |
| `FeedbackType` | `SUGGESTION`, `COMPLAINT`, `SERVICE_RATING` | US-33 |
| `FeedbackStatus` | `NEW`, `IN_PROGRESS`, `RESOLVED`, `REJECTED` | |
| `ServiceCategory` | `SECURITY`, `CLEANING`, `ELEVATOR`, `PARKING`, `ELECTRICITY_WATER`, `TECHNICAL`, `RECEPTION`, `FEE_BILLING`, `OTHER` | |
| `RepairCategory` | `ELECTRICITY`, `WATER`, `ELEVATOR`, `STRUCTURE`, `EQUIPMENT`, `OTHER` | US-31 |
| `RepairStatus` | `NEW`, `IN_PROGRESS`, `DONE`, `REJECTED` | US-31, US-32; `DONE` và `REJECTED` là trạng thái kết thúc |
| `VehicleType` | `MOTORBIKE`, `CAR`, `BICYCLE` | US-30; ứng với biểu phí `PARKING_<loại>` của `UtilityServiceType` |
| `VehicleStatus` | `PENDING`, `ACTIVE`, `REJECTED`, `CANCELLED` | US-30; chỉ xe `ACTIVE` được cộng vào tổng phí tháng |
| `StatisticGranularity` | `MONTH`, `YEAR` | US-34 |
| `FeeReportType` | `FEE_SUMMARY`, `HOUSEHOLD_DETAIL`, `RECEIPT_LIST`, `DEBT_LIST` | US-35 |
| `ExportFormat` | `XLSX`, `PDF`, `DOCX` | Mỗi endpoint chỉ nhận 2 trong 3 định dạng |
| `ReportDetailLevel` | `SUMMARY`, `PERSONAL` | US-37 |
| `ResidenceGroupBy` | `HOUSEHOLD`, `FLOOR` | US-37 |

---

## 3. Bảng mã lỗi

| HTTP | `code` | Khi nào | `errors` / `details` |
| :-: | --- | --- | --- |
| 400 | `VALIDATION_ERROR` | Sai dữ liệu đầu vào (Bean Validation, kiểm tra nghiệp vụ, JSON hỏng, sai kiểu, thiếu tham số, sai enum, sai `page/size` ở US-02, file upload sai) | `errors: { field: message }` (xem 1.5) |
| 401 | `UNAUTHORIZED` | Thiếu token ở endpoint cần đăng nhập | – |
| 401 | `TOKEN_INVALID` | Token sai/hết hạn; tài khoản bị khóa; token cấp trước lần đổi mật khẩu | – |
| 401 | `INVALID_CREDENTIALS` | Đăng nhập sai username/mật khẩu hoặc tài khoản bị vô hiệu hóa (`"Sai tài khoản hoặc mật khẩu"`) | – |
| 403 | `FORBIDDEN` | Sai vai trò; hoặc truy cập dữ liệu của hộ/người khác (thông báo, góp ý, thông tin thanh toán, phiếu thu, yêu cầu sửa chữa và ảnh đính kèm, phương tiện) | – |
| 403 | `RESIDENT_NOT_IN_HOUSEHOLD` | Cư dân gửi đề nghị cho nhân khẩu không thuộc hộ mình | – |
| 404 | `NOT_FOUND` | Không tìm thấy tài nguyên | – |
| 409 | `DUPLICATE` | Trùng dữ liệu duy nhất | `errors: { field: message }` |
| 409 | `HAS_ACCOUNT` | Xóa nhân khẩu đang gắn tài khoản | `details: { residentId }` |
| 409 | `HAS_HISTORY` | Xóa nhân khẩu đã có biến động không phải ban đầu | `details: { movementCount, suggestedAction }` |
| 409 | `HAS_TRANSACTIONS` | Sửa trường định danh của khoản thu đã phát sinh công nợ | `errors`, `details: { errors, suggestedAction: "CREATE_NEW" }` |
| 409 | `ALREADY_GENERATED` | Sửa/xóa/lập lại kỳ thu đã lập danh sách | `details: { generatedAt }` |
| 409 | `PENDING_REQUEST_EXISTS` | Đã có đề nghị cùng loại đang chờ duyệt | `details: { requestId }` |
| 409 | `REQUEST_NOT_PENDING` | Duyệt/từ chối/hủy đề nghị không còn `PENDING` | `details: { status }` |
| 409 | `REQUEST_OUTDATED` | Dữ liệu nhân khẩu đã đổi từ lúc gửi đề nghị | `details: { fields }` |
| 409 | `ALREADY_NOTIFIED` | Kỳ thu đã phát thông báo thu phí | `details: { billingPeriodId, batchId, sentAt }` |
| 409 | `VERSION_CONFLICT` | Khóa lạc quan: dữ liệu đã bị người khác sửa (thu tiền mặt, thu hộ) | `details` gồm id và phiên bản hiện tại/mong đợi |
| 409 | `RECEIVABLE_ALREADY_PAID` | Thu tiền cho khoản đã nộp đủ | `details` của khoản thu |
| 409 | `UTILITY_CHARGE_LOCKED` | Sửa/xóa khoản thu hộ đã có thanh toán | `details: { chargeId, receivableId, paidAmount }` |
| 422 | `SELF_LOCKOUT` | BQT tự khóa hoặc tự bỏ vai trò `BQT` | – |
| 422 | `SELF_RESET_NOT_ALLOWED` | BQT tự đặt lại mật khẩu của mình | – |
| 422 | `RESIDENT_LINK_REQUIRED` | Tài khoản `RESIDENT` chưa gắn nhân khẩu | – |
| 422 | `HOUSEHOLD_INACTIVE` | Thao tác trên hộ `INACTIVE` | `details: { householdId }` khi có |
| 422 | `INVALID_NEW_HEAD` | Chủ hộ mới không hợp lệ; xóa nhân khẩu đang là chủ hộ | `details: { reason }` = `NOT_FOUND`, `NOT_IN_HOUSEHOLD`, `NOT_RESIDING`, `ALREADY_HEAD`, `SAME_PERSON` |
| 422 | `HEAD_REQUIRED` | Chủ hộ rời hộ mà chưa chọn chủ hộ mới | `details: { candidates: [{ id, fullName, relationshipToHead }] }` |
| 422 | `RESIDENT_NOT_RESIDING` | Nhân khẩu đã `MOVED_OUT`/`DECEASED` | `details: { residencyStatus }` |
| 422 | `INVALID_TRANSITION` | Loại biến động không hợp lệ với trạng thái hiện tại | `details: { currentStatus, allowedFrom }` |
| 422 | `NO_CHANGES` | Đề nghị sửa hồ sơ không có thay đổi | – |
| 422 | `MISSING_AREA` | Khoản `PER_AREA` nhưng hộ/căn hộ chưa có diện tích | `details: { householdId }` |
| 422 | `FEE_INACTIVE` | Khoản thu đã ngừng sử dụng | – |
| 422 | `FEE_NOT_BILLABLE` | Khoản tự nguyện/nhập tay không tính tự động | – |
| 422 | `PERIOD_OVERLAP` | Khoảng ngày kỳ thu chồng lấn kỳ khác | `details: { overlapping: { id, code } }` |
| 422 | `PERIOD_CLOSED` | Kỳ thu đã đóng | Chỉ US-29 có `details` (gồm `closedAt`); các module khác không có `details` |
| 422 | `PERIOD_NOT_OPEN` | Kỳ thu chưa mở (US-29) | `details` |
| 422 | `PERIOD_NOT_GENERATED` | Kỳ thu chưa lập danh sách khoản phải thu | `details: { billingPeriodId }` khi có |
| 422 | `NO_ACTIVE_FEE` | Không có khoản bắt buộc đang hiệu lực | – |
| 422 | `NOTHING_TO_GENERATE` | Không lập được khoản phải thu nào | `details: { skipped }` |
| 422 | `INVALID_PAYMENT_AMOUNT` | Số tiền thu vượt dư nợ còn lại | `details` |
| 422 | `CAMPAIGN_CLOSED` | Ghi nhận đóng góp vào đợt đã đóng | `details: { campaignId, status, endDate }` |
| 422 | `NO_OVERDUE_HOUSEHOLDS` | Không có hộ cần nhắc nợ | `details: { billingPeriodId }` |
| 422 | `NO_TARGET_HOUSEHOLDS` | Không có hộ hợp lệ để gửi/gửi lại thông báo | – |
| 422 | `UTILITY_RATE_NOT_CONFIGURED` | Chưa cấu hình dịch vụ thu hộ | `details: { serviceType }` |
| 422 | `INVALID_STATUS_TRANSITION` | Chuyển trạng thái góp ý/biên bản/yêu cầu sửa chữa/đăng ký gửi xe không hợp lệ | `details: { from, to }` |
| 422 | `CAMPAIGN_NOT_ENDED` | Lập biên bản khi đợt vận động chưa kết thúc | `details` |
| 422 | `NO_DONATIONS` | Đợt vận động chưa có khoản đóng góp | `details: { campaignId, totalCollected }` |
| 422 | `HANDOVER_AMOUNT_EXCEEDED` | Số tiền giao nhận vượt số còn lại | `details` |
| 422 | `REPORT_TOO_LARGE` | Báo cáo xuất vượt số dòng tối đa | `details: { rowCount, maxRows }` |
| 429 | `FEEDBACK_LIMIT_EXCEEDED` | Gửi quá số góp ý trong ngày | `details: { limitPerDay }` |
| 500 | `REPORT_RECONCILIATION_FAILED` | Số liệu báo cáo thu phí không khớp giao dịch gốc (lỗi hệ thống) | – |

---

## 4. Bảng tổng hợp 141 endpoint và phân quyền

Ký hiệu vai trò: **B** = `BQT`, **K** = `ACCOUNTANT`, **C** = `RESIDENT`, **A** = `AUTHORITY`, **Auth** = mọi người đã đăng nhập, **Public** = không cần đăng nhập. Quyền lấy từ `SecurityConfig.java`.

| # | US | Method | Endpoint | Quyền | Mục |
| --: | --- | --- | --- | --- | --- |
| 1 | US-08 | POST | `/auth/login` | Public | 5.1 |
| 2 | US-08 | POST | `/auth/logout` | Auth | 5.1 |
| 3 | US-10 | GET | `/me` | Auth | 5.1 |
| 4 | US-10 | PUT | `/me` | Auth | 5.1 |
| 5 | US-10 | PATCH | `/me/password` | Auth | 5.1 |
| 6 | US-09 | GET | `/roles` | B | 5.2 |
| 7 | US-09 | POST | `/users` | B | 5.2 |
| 8 | US-09 | GET | `/users` | B | 5.2 |
| 9 | US-09 | GET | `/users/{id}` | B | 5.2 |
| 10 | US-09 | PUT | `/users/{id}/roles` | B | 5.2 |
| 11 | US-09 | PATCH | `/users/{id}/status` | B | 5.2 |
| 12 | US-09 | POST | `/users/{id}/password-reset` | B | 5.2 |
| 13 | US-01 | POST | `/apartments` | B | 5.3 |
| 14 | US-01 | GET | `/apartments` | B, K | 5.3 |
| 15 | US-01 | GET | `/apartments/{id}` | B, K | 5.3 |
| 16 | US-01 | PUT | `/apartments/{id}` | B | 5.3 |
| 17 | US-01 | POST | `/households` | B | 5.4 |
| 18 | US-01 | GET | `/households` | B, K | 5.4 |
| 19 | US-01 | GET | `/households/{id}` | B, K | 5.4 |
| 20 | US-01 | PUT | `/households/{id}` | B | 5.4 |
| 21 | US-01 | PUT | `/households/{id}/head` | B | 5.4 |
| 22 | US-01 | PATCH | `/households/{id}/status` | B | 5.4 |
| 23 | US-02 | POST | `/households/{id}/residents` | B | 5.5 |
| 24 | US-02 | GET | `/households/{id}/residents` | B, K | 5.5 |
| 25 | US-02 | GET | `/residents` | B, K | 5.5 |
| 26 | US-02 | GET | `/residents/{id}` | B, K | 5.5 |
| 27 | US-02 | PUT | `/residents/{id}` | B | 5.5 |
| 28 | US-02 | DELETE | `/residents/{id}` | B | 5.5 |
| 29 | US-03 | POST | `/residents/{id}/movements` | B | 5.5 |
| 30 | US-03 | GET | `/residents/{id}/movements` | B, K | 5.5 |
| 31 | US-04 | GET | `/search` | B, K | 5.6 |
| 32 | US-05 | GET | `/me/household` | C | 5.7 |
| 33 | US-05,06 | POST | `/me/resident-requests` | C | 5.7 |
| 34 | US-05,06 | GET | `/me/resident-requests` | C | 5.7 |
| 35 | US-05,06 | GET | `/me/resident-requests/{id}` | C | 5.7 |
| 36 | US-05,06 | POST | `/me/resident-requests/{id}/cancel` | C | 5.7 |
| 37 | US-05,06 | GET | `/resident-requests` | B | 5.7 |
| 38 | US-05,06 | GET | `/resident-requests/{id}` | B | 5.7 |
| 39 | US-05,06 | POST | `/resident-requests/{id}/approve` | B | 5.7 |
| 40 | US-05,06 | POST | `/resident-requests/{id}/reject` | B | 5.7 |
| 41 | US-07 | GET | `/authority/residence/verify` | A | 5.8 |
| 42 | US-07 | GET | `/authority/households/{id}` | A | 5.8 |
| 43 | US-07 | GET | `/authority/residents/{id}` | A | 5.8 |
| 44 | US-12 | POST | `/fee-categories` | B, K | 5.9 |
| 45 | US-12 | GET | `/fee-categories` | B, K | 5.9 |
| 46 | US-12 | GET | `/fee-categories/{id}` | B, K | 5.9 |
| 47 | US-12 | PUT | `/fee-categories/{id}` | B, K | 5.9 |
| 48 | US-12 | PATCH | `/fee-categories/{id}/status` | B, K | 5.9 |
| 49 | US-13 | POST | `/fee-calculation/preview` | B, K | 5.9 |
| 50 | US-14 | POST | `/billing-periods` | B, K | 5.10 |
| 51 | US-14 | GET | `/billing-periods` | B, K | 5.10 |
| 52 | US-14 | GET | `/billing-periods/{id}` | B, K | 5.10 |
| 53 | US-14 | PUT | `/billing-periods/{id}` | B, K | 5.10 |
| 54 | US-14 | DELETE | `/billing-periods/{id}` | B, K | 5.10 |
| 55 | US-14 | PATCH | `/billing-periods/{id}/status` | B | 5.10 |
| 56 | US-14 | GET | `/billing-periods/{id}/receivables` | B, K | 5.10 |
| 57 | US-14 | POST | `/billing-periods/{id}/generate` | B, K | 5.10 |
| 58 | US-15 | POST | `/payments/cash` | B, K | 5.11 |
| 59 | US-15 | GET | `/payments/receipts` | B, K | 5.11 |
| 60 | US-15 | GET | `/payments/receipts/{id}` | B, K | 5.11 |
| 61 | US-16 | GET | `/billing-periods/{id}/household-debts` | B, K | 5.12 |
| 62 | US-16 | GET | `/billing-periods/{id}/debt-summary` | B, K | 5.12 |
| 63 | US-16 | GET | `/households/{id}/debt-details` | B, K | 5.12 |
| 64 | US-17 | GET | `/me/receivables` | C | 5.13 |
| 65 | US-17 | GET | `/me/receivables/summary` | C | 5.13 |
| 66 | US-17 | GET | `/me/payments` | C | 5.13 |
| 67 | US-17 | GET | `/me/payments/{id}` | C | 5.13 |
| 68 | US-18 | POST | `/donation-campaigns` | B | 5.14 |
| 69 | US-18 | GET | `/donation-campaigns` | B, K, C | 5.14 |
| 70 | US-18 | GET | `/donation-campaigns/{id}` | B, K, C | 5.14 |
| 71 | US-18 | PUT | `/donation-campaigns/{id}` | B | 5.14 |
| 72 | US-18 | PATCH | `/donation-campaigns/{id}/status` | B | 5.14 |
| 73 | US-18 | POST | `/donation-campaigns/{id}/donations` | B, K | 5.14 |
| 74 | US-18 | GET | `/donation-campaigns/{id}/donations` | B, K | 5.14 |
| 75 | US-18 | GET | `/me/donations` | C | 5.14 |
| 76 | US-21 | GET | `/me/payment-info` | C | 5.15 |
| 77 | US-21 | GET | `/payment-settings/bank-transfer` | B, K | 5.15 |
| 78 | US-21 | PUT | `/payment-settings/bank-transfer` | B | 5.15 |
| 79 | US-24 | POST | `/billing-periods/{id}/notifications/fee-notices` | B, K | 5.16 |
| 80 | US-25 | POST | `/billing-periods/{id}/notifications/debt-reminders` | B, K | 5.16 |
| 81 | US-26 | POST | `/notifications/broadcast` | B | 5.16 |
| 82 | US-24,25,26 | GET | `/notifications/batches` | B, K | 5.16 |
| 83 | US-24,25,26 | GET | `/notifications/batches/{batchId}` | B, K | 5.16 |
| 84 | US-24,25,26 | GET | `/notifications/batches/{batchId}/deliveries` | B, K | 5.16 |
| 85 | US-24,25,26 | POST | `/notifications/batches/{batchId}/retry` | B, K | 5.16 |
| 86 | US-27 | GET | `/me/notifications` | C | 5.16 |
| 87 | US-27 | GET | `/me/notifications/{id}` | C | 5.16 |
| 88 | US-27 | PATCH | `/me/notifications/{id}/read` | C | 5.16 |
| 89 | US-27 | PATCH | `/me/notifications/read-all` | C | 5.16 |
| 90 | US-29 | GET | `/utility-rates` | B, K | 5.17 |
| 91 | US-29 | PUT | `/utility-rates/{serviceType}` | B | 5.17 |
| 92 | US-29 | GET | `/billing-periods/{id}/utility-charges` | B, K | 5.17 |
| 93 | US-29 | PUT | `/billing-periods/{id}/utility-charges` | B, K | 5.17 |
| 94 | US-29 | DELETE | `/billing-periods/{id}/utility-charges/{chargeId}` | B, K | 5.17 |
| 95 | US-29 | GET | `/billing-periods/{id}/utility-charges/import-template` | B, K | 5.17 |
| 96 | US-29 | POST | `/billing-periods/{id}/utility-charges/import` | B, K | 5.17 |
| 97 | US-29 | GET | `/billing-periods/{id}/utility-charges/summary` | B, K | 5.17 |
| 98 | US-33 | POST | `/me/feedbacks` | C | 5.18 |
| 99 | US-33 | GET | `/me/feedbacks` | C | 5.18 |
| 100 | US-33 | GET | `/me/feedbacks/{id}` | C | 5.18 |
| 101 | US-33 | GET | `/feedbacks` | B | 5.18 |
| 102 | US-33 | GET | `/feedbacks/statistics` | B | 5.18 |
| 103 | US-33 | GET | `/feedbacks/{id}` | B | 5.18 |
| 104 | US-33 | POST | `/feedbacks/{id}/responses` | B | 5.18 |
| 105 | US-33 | PATCH | `/feedbacks/{id}/status` | B | 5.18 |
| 106 | US-34 | GET | `/dashboard/fee-overview` | B, K | 5.19 |
| 107 | US-34 | GET | `/dashboard/fee-statistics` | B, K | 5.19 |
| 108 | US-34 | GET | `/dashboard/top-debtors` | B, K | 5.19 |
| 109 | US-35 | GET | `/reports/fee-collection` | B, K | 5.20 |
| 110 | US-35 | GET | `/reports/fee-collection/export` | B, K | 5.20 |
| 111 | US-36 | GET | `/donation-campaigns/{id}/statistics` | B, K | 5.21 |
| 112 | US-36 | GET | `/donation-campaigns/{id}/statistics/export` | B, K | 5.21 |
| 113 | US-36 | GET | `/donation-campaigns/{id}/handover-draft/export` | B | 5.21 |
| 114 | US-36 | POST | `/donation-campaigns/{id}/handovers` | B | 5.21 |
| 115 | US-36 | GET | `/donation-campaigns/{id}/handovers` | B, K | 5.21 |
| 116 | US-36 | GET | `/donation-handovers/{handoverId}` | B, K | 5.21 |
| 117 | US-36 | PATCH | `/donation-handovers/{handoverId}/cancel` | B | 5.21 |
| 118 | US-36 | GET | `/donation-handovers/{handoverId}/export` | B, K | 5.21 |
| 119 | US-37 | GET | `/authority/reports/dashboard` | A, B | 5.22 |
| 120 | US-37 | GET | `/authority/reports/residence` | A, B | 5.22 |
| 121 | US-37 | GET | `/authority/reports/residence/export` | A, B | 5.22 |
| 122 | US-37 | GET | `/authority/reports/movements` | A, B | 5.22 |
| 123 | US-37 | GET | `/authority/reports/movements/export` | A, B | 5.22 |
| 124 | US-37 | GET | `/authority/reports/fire-safety` | A, B | 5.22 |
| 125 | US-37 | GET | `/authority/reports/fire-safety/export` | A, B | 5.22 |
| 126 | – | GET | `/health` | Public (chỉ profile `docker`) | 5.23 |
| 127 | US-31 | POST | `/me/repair-requests` | C | 5.24 |
| 128 | US-31 | GET | `/me/repair-requests` | C | 5.24 |
| 129 | US-31 | GET | `/me/repair-requests/{id}` | C | 5.24 |
| 130 | US-32 | GET | `/repair-requests` | B, K | 5.24 |
| 131 | US-32 | GET | `/repair-requests/{id}` | B, K | 5.24 |
| 132 | US-32 | PATCH | `/repair-requests/{id}/status` | B, K | 5.24 |
| 133 | US-30 | GET | `/me/vehicles` | C | 5.25 |
| 134 | US-30 | POST | `/me/vehicles` | C | 5.25 |
| 135 | US-30 | POST | `/me/vehicles/{id}/cancel` | C | 5.25 |
| 136 | US-28,30 | GET | `/vehicles` | B, K | 5.25 |
| 137 | US-28,30 | PATCH | `/vehicles/{id}/status` | B, K | 5.25 |
| 138 | US-28 | POST | `/billing-periods/{id}/utility-charges/parking/generate` | B, K | 5.17 |
| 139 | US-31 | POST | `/me/repair-requests/attachments` | C | 5.24 |
| 140 | US-31 | GET | `/me/repair-requests/attachments/{attachmentId}` | C | 5.24 |
| 141 | US-32 | GET | `/repair-requests/attachments/{attachmentId}` | B, K | 5.24 |

Số endpoint mỗi vai trò dùng được (không tính 2 endpoint công khai `/auth/login`, `/health`; đã gồm 4 endpoint "Auth"): `BQT` 110, `ACCOUNTANT` 67, `RESIDENT` 32, `AUTHORITY` 14. Các dòng 127–137 được thêm ở commit `355c6ef` nên xếp sau `/health`; các dòng 138–141 được thêm ở commit `b638120` nên xếp cuối bảng.

---

## 5. Đặc tả chi tiết theo module

Mỗi endpoint gồm: mục đích, quyền, tham số, body, response thành công, lỗi riêng. Lỗi chung không nhắc lại ở từng endpoint: `401 UNAUTHORIZED`/`TOKEN_INVALID` (khi cần đăng nhập), `403 FORBIDDEN` (sai vai trò), `400 VALIDATION_ERROR` (sai kiểu/thiếu tham số/JSON hỏng).

### 5.1 Xác thực và hồ sơ cá nhân (US-08, US-10)

Controller: `AuthController`, `MeController`.

#### 5.1.1 `POST /auth/login`
- **Mục đích**: đăng nhập bằng tài khoản được cấp, nhận JWT.
- **Quyền**: công khai.
- **Body** (`LoginRequest`):

| Trường | Kiểu | Bắt buộc | Ràng buộc |
| --- | --- | :-: | --- |
| `username` | string | có | không rỗng, tối đa 100; không phân biệt hoa thường |
| `password` | string | có | không rỗng, tối đa 128 |

- **200 OK** – `data: LoginResponse`:

```json
{
  "success": true,
  "message": "OK",
  "data": {
    "accessToken": "eyJhbGciOiJIUzI1NiJ9...",
    "tokenType": "Bearer",
    "expiresIn": 28800,
    "expiresAt": "2026-12-18T10:30:00Z",
    "user": {
      "id": 1,
      "username": "bqt01",
      "fullName": "Nguyễn Văn Quản Trị",
      "roles": ["BQT"],
      "mustChangePassword": false
    }
  }
}
```

- Cập nhật `lastLoginAt`. Khi `mustChangePassword = true`, frontend buộc người dùng đổi mật khẩu (`PATCH /me/password`).
- **Lỗi**: `400 VALIDATION_ERROR`; `401 INVALID_CREDENTIALS` (sai username, sai mật khẩu, hoặc tài khoản bị khóa – cùng một thông điệp để không lộ thông tin).

#### 5.1.2 `POST /auth/logout`
- **Quyền**: Auth. Không body.
- **204 No Content**. Máy chủ không thu hồi token (JWT stateless); client xóa token.

#### 5.1.3 `GET /me`
- **Mục đích**: lấy hồ sơ của người đang đăng nhập.
- **Quyền**: Auth.
- **200 OK** – `data: UserResponse` (mục 6).
- **Lỗi**: `404 NOT_FOUND` (`"Không tìm thấy tài khoản"`).

#### 5.1.4 `PUT /me`
- **Mục đích**: sửa thông tin cá nhân của chính mình.
- **Quyền**: Auth.
- **Body** (`UpdateProfileRequest`):

| Trường | Kiểu | Bắt buộc | Ràng buộc |
| --- | --- | :-: | --- |
| `fullName` | string | có | 2–150 ký tự |
| `email` | string | không | đúng định dạng email; duy nhất |
| `phone` | string | không | `0xxxxxxxxx` hoặc `+84xxxxxxxxx` |

- **200 OK** – message `"Cập nhật hồ sơ thành công"`, `data: UserResponse`.
- **Lỗi**: `409 DUPLICATE` (`errors.email = "Email đã tồn tại"`).

#### 5.1.5 `PATCH /me/password`
- **Mục đích**: tự đổi mật khẩu.
- **Quyền**: Auth.
- **Body** (`ChangePasswordRequest`):

| Trường | Kiểu | Bắt buộc | Ràng buộc |
| --- | --- | :-: | --- |
| `oldPassword` | string | có | phải đúng mật khẩu hiện tại |
| `newPassword` | string | có | 8–128 ký tự; khác mật khẩu cũ; khác username |
| `confirmPassword` | string | có | trùng `newPassword` |

- **204 No Content**. Đặt `mustChangePassword = false`, cập nhật `passwordChangedAt` (mọi token cũ bị vô hiệu).
- **Lỗi**: `400 VALIDATION_ERROR` với `errors.oldPassword = "Mật khẩu cũ không đúng"`, `errors.newPassword = "Mật khẩu mới phải khác mật khẩu cũ"` hoặc `"Mật khẩu mới không được trùng với username"`, `errors.confirmPassword = "Mật khẩu xác nhận không khớp"`.

### 5.2 Tài khoản và vai trò (US-09)

Controller: `UserController`, `RoleController`. Quyền: chỉ `BQT`.

#### 5.2.1 `GET /roles`
- **200 OK** – `data: RoleResponse[]` = `[{ "code": "BQT", "name": "Ban quản trị" }, ...]` (4 vai trò).

#### 5.2.2 `POST /users`
- **Mục đích**: cấp tài khoản mới và gán vai trò.
- **Body** (`CreateUserRequest`):

| Trường | Kiểu | Bắt buộc | Ràng buộc |
| --- | --- | :-: | --- |
| `username` | string | có | tối đa 100; duy nhất |
| `password` | string | có | 6–128; khác username |
| `fullName` | string | có | tối đa 150 |
| `email` | string | không | tối đa 255; duy nhất |
| `phone` | string | không | tối đa 20 |
| `residentId` | long | khi có vai trò `RESIDENT` | nhân khẩu tồn tại, đang `RESIDING`, chưa có tài khoản |
| `roles` | `RoleCode[]` | có | không rỗng |

```json
{
  "username": "cudan_a101",
  "password": "Matkhau@123",
  "fullName": "Nguyễn Văn An",
  "email": "an@example.com",
  "phone": "0901234567",
  "residentId": 5,
  "roles": ["RESIDENT"]
}
```

- **201 Created** – message `"Tạo tài khoản thành công"`, `data: UserResponse` (`active = true`, `mustChangePassword = true`). Mật khẩu được băm BCrypt.
- **Lỗi**: `409 DUPLICATE` (`errors.username` `"Username đã tồn tại"`, `errors.email` `"Email đã tồn tại"`, `errors.residentId` `"Nhân khẩu này đã có tài khoản"`); `400 VALIDATION_ERROR` (`"Password không được trùng với username"`, `"Nhân khẩu không tồn tại"`, `"Nhân khẩu phải đang cư trú"`, `"Role không tồn tại: ..."`); `422 RESIDENT_LINK_REQUIRED`.

#### 5.2.3 `GET /users`
- **Query**: `keyword` (username hoặc họ tên), `role` (chuỗi mã vai trò, so khớp đúng chữ hoa/thường; giá trị không tồn tại trả trang rỗng, không báo lỗi), `active` (boolean), `page` (mặc định 1), `size` (mặc định 20, không giới hạn tối đa).
- **200 OK** – message `"OK"`, `data: PageResponse<UserResponse>`, sắp xếp theo `username` tăng dần.
- **Lỗi**: `400 VALIDATION_ERROR` khi `page < 1` hoặc `size < 1` (thông điệp tiếng Anh của Spring Data), hoặc `active` sai kiểu.

#### 5.2.4 `GET /users/{id}`
- **200 OK** – `data: UserResponse`. **Lỗi**: `404 NOT_FOUND` (`"Không tìm thấy tài khoản"`).

#### 5.2.5 `PUT /users/{id}/roles`
- **Body** (`UpdateUserRolesRequest`): `{ "roles": ["ACCOUNTANT"] }` – không rỗng, không trùng.
- **200 OK** – message `"Cập nhật vai trò thành công"`, `data: UserResponse`.
- **Lỗi**: `404`; `400 VALIDATION_ERROR` (`"Roles không được trùng nhau"`); `422 RESIDENT_LINK_REQUIRED` (thêm `RESIDENT` cho tài khoản chưa gắn nhân khẩu); `422 SELF_LOCKOUT` (tự bỏ vai trò `BQT`).

#### 5.2.6 `PATCH /users/{id}/status`
- **Body** (`UpdateUserStatusRequest`): `{ "active": false }` (bắt buộc).
- **200 OK** – message `"Cập nhật trạng thái tài khoản thành công"`, `data: UserResponse`. Tài khoản bị khóa không đăng nhập được và token hiện có bị từ chối.
- **Lỗi**: `404`; `422 SELF_LOCKOUT` (tự khóa mình).

#### 5.2.7 `POST /users/{id}/password-reset`
- **Body** (`ResetPasswordRequest`, bắt buộc có body, có thể là `{}`): `newPassword` (8–128, khác username). Chỉ khi **không gửi** `newPassword` (hoặc gửi `null`) hệ thống mới tự sinh mật khẩu tạm 10 ký tự; gửi chuỗi rỗng `""` trả `400` (`"Mật khẩu phải có từ 8 đến 128 ký tự"`). Không gửi body trả `400 VALIDATION_ERROR` (`"Dữ liệu gửi lên không hợp lệ"`).
- **200 OK** – message `"Đã đặt lại mật khẩu"`, `data: PasswordResetResponse { userId, username, temporaryPassword, mustChangePassword: true }`.
- **Lỗi**: `404`; `422 SELF_RESET_NOT_ALLOWED`; `400 VALIDATION_ERROR` (`"Mật khẩu không được trùng với username"`).

### 5.3 Căn hộ (hạ tầng cho US-01)

Controller: `ApartmentController`. Từ sprint 2, hộ gia đình tham chiếu căn hộ qua `apartmentId` thay vì tự lưu số căn hộ, tầng, diện tích.

#### 5.3.1 `POST /apartments`
- **Quyền**: B.
- **Body** (`CreateApartmentRequest`):

| Trường | Kiểu | Bắt buộc | Ràng buộc |
| --- | --- | :-: | --- |
| `apartmentNo` | string | có | tối đa 20, `^[a-zA-Z0-9._-]+$`, duy nhất |
| `floor` | short | không | 1–60 |
| `area` | decimal | có | > 0, ≤ 1000, tối đa 2 chữ số thập phân |

- **201 Created** – message `"Tạo căn hộ thành công"`, `data: ApartmentResponse { id, apartmentNo, floor, area, occupied, householdId, householdCode, createdAt, updatedAt }`.
- **Lỗi**: `409 DUPLICATE` (`errors.apartmentNo = "Số căn hộ đã tồn tại"`).

#### 5.3.2 `GET /apartments`
- **Quyền**: B, K.
- **Query**: `keyword` (số căn hộ), `availableOnly` (boolean, mặc định `false`: chỉ lấy căn hộ chưa có hộ ở), `excludeHouseholdId` (khi sửa hộ: vẫn hiện căn hộ đang gắn với hộ này), `page` (≥1, mặc định 1), `size` (≥1, mặc định 20, không giới hạn tối đa).
- **200 OK** – message `"Lấy danh sách căn hộ thành công"`, `data: PageResponse<ApartmentResponse>`.
- **Lỗi**: `400 VALIDATION_ERROR` (`page`/`size` < 1: `errors.page`/`errors.size`; tham số sai kiểu: `"Tham số không hợp lệ"`).

#### 5.3.3 `GET /apartments/{id}`
- **Quyền**: B, K. **200 OK** – message `"Lấy thông tin căn hộ thành công"`, `data: ApartmentResponse`. **Lỗi**: `404` (`"Không tìm thấy căn hộ"`).

#### 5.3.4 `PUT /apartments/{id}`
- **Quyền**: B. **Body** (`UpdateApartmentRequest`): như 5.3.1 (riêng `area` tối đa 4 chữ số phần nguyên).
- **200 OK** – message `"Cập nhật căn hộ thành công"`, `data: ApartmentResponse`. **Lỗi**: `404`, `400 VALIDATION_ERROR`, `409 DUPLICATE`.

### 5.4 Hộ gia đình (US-01)

Controller: `HouseholdController`.

#### 5.4.1 `POST /households`
- **Mục đích**: tạo hộ mới kèm chủ hộ.
- **Quyền**: B.
- **Body** (`CreateHouseholdRequest`):

| Trường | Kiểu | Bắt buộc | Ràng buộc |
| --- | --- | :-: | --- |
| `householdCode` | string | có | tối đa 30, `^[a-zA-Z0-9._-]+$`, duy nhất |
| `apartmentId` | long | có | căn hộ tồn tại và chưa có hộ ở |
| `head.fullName` | string | có | 2–150 |
| `head.dateOfBirth` | date | có | từ 1900-01-01 đến hôm nay |
| `head.gender` | `Gender` | không | |
| `head.identityNumber` | string | không | 9 hoặc 12 chữ số; duy nhất |
| `head.phone` | string | không | `0xxxxxxxxx` hoặc `+84xxxxxxxxx` |

```json
{
  "householdCode": "H001",
  "apartmentId": 3,
  "head": {
    "fullName": "Nguyễn Văn An",
    "dateOfBirth": "1980-01-01",
    "gender": "MALE",
    "identityNumber": "012345678901",
    "phone": "0901234567"
  }
}
```

- Trong cùng giao dịch: tạo hộ `ACTIVE`, chủ hộ `RESIDING` (`isHead = true`), biến động `MOVE_IN` ban đầu (`isInitial = true`).
- **201 Created** – message `"Tạo hộ gia đình thành công"`, `data: HouseholdResponse` (`residentCount = 1`, `presentCount = 1`).
- **Lỗi**: `404` (`"Không tìm thấy căn hộ"`); `400 VALIDATION_ERROR` (`"Ngày sinh không được trước 1900-01-01"`); `409 DUPLICATE` với `errors.householdCode` `"Mã hộ đã tồn tại"`, `errors.apartmentId` `"Căn hộ này đã có hộ gia đình sinh sống"`, `errors["head.identityNumber"]` `"Số CCCD/CMND đã tồn tại"`.

#### 5.4.2 `GET /households`
- **Quyền**: B, K.
- **Query**: `keyword` (mã hộ hoặc số căn hộ), `status` (`ALL` mặc định, `ACTIVE`, `INACTIVE`), `page` (≥1, mặc định 1), `size` (≥1, mặc định 20, không giới hạn tối đa).
- **200 OK** – message `"Lấy danh sách hộ gia đình thành công"`, `data: PageResponse<HouseholdListItem>` với mỗi phần tử `{ id, householdCode, apartmentId, apartmentNo, floor, area, status, headName }`, sắp xếp theo `householdCode`.
- **Lỗi**: `400 VALIDATION_ERROR` (`status` sai giá trị: `"Tham số không hợp lệ"`, `errors.status`; `page`/`size` < 1: `errors.page`/`errors.size`).

#### 5.4.3 `GET /households/{id}`
- **Quyền**: B, K.
- **200 OK** – `data: HouseholdDetailResponse { id, householdCode, apartmentId, apartmentNo, floor, area, status, createdAt, updatedAt, residents: ResidentInHouseholdResponse[] }` (nhân khẩu chưa xóa mềm).
- **Lỗi**: `404` (`"Không tìm thấy hộ gia đình"`).

#### 5.4.4 `PUT /households/{id}`
- **Quyền**: B.
- **Body** (`UpdateHouseholdRequest`): `{ "householdCode": "H001", "apartmentId": 3 }` (ràng buộc như 5.4.1).
- **200 OK** – message `"Cập nhật hộ gia đình thành công"`, `data: HouseholdResponse`.
- **Lỗi**: `404` (hộ hoặc căn hộ); `409 DUPLICATE` (`householdCode`, `apartmentId`).

#### 5.4.5 `PUT /households/{id}/head`
- **Mục đích**: đổi chủ hộ.
- **Quyền**: B. **Body**: `{ "residentId": 7 }` (bắt buộc).
- Điều kiện: hộ `ACTIVE`; người mới thuộc hộ, đang `RESIDING`, chưa là chủ hộ.
- **200 OK** – message `"Thay đổi chủ hộ thành công"`, `data: HouseholdResponse`.
- **Lỗi**: `404`; `422 HOUSEHOLD_INACTIVE`; `422 INVALID_NEW_HEAD` (`details.reason` = `NOT_FOUND`, `NOT_IN_HOUSEHOLD`, `NOT_RESIDING`, `ALREADY_HEAD`).

#### 5.4.6 `PATCH /households/{id}/status`
- **Mục đích**: đánh dấu hộ ngừng hoạt động hoặc hoạt động lại (thay cho xóa hộ – US-01 AC3).
- **Quyền**: B. **Body**: `{ "status": "INACTIVE" }` (`ACTIVE` hoặc `INACTIVE`). Lưu ý: code hiện vẫn nhận giá trị `ALL` của enum `HouseholdStatus` và lưu vào CSDL (xem `API_CONTRACT_DIFF_REPORT.md` C-01); client không được gửi `ALL`.
- **200 OK** – message `"Cập nhật trạng thái hộ gia đình thành công"`, `data: HouseholdResponse`.
- **Lỗi**: `404`.

### 5.5 Nhân khẩu và biến động (US-02, US-03)

Controller: `ResidentController`.

#### 5.5.1 `POST /households/{id}/residents`
- **Mục đích**: thêm nhân khẩu vào hộ.
- **Quyền**: B.
- **Body** (`CreateResidentRequest`):

| Trường | Kiểu | Bắt buộc | Ràng buộc |
| --- | --- | :-: | --- |
| `fullName` | string | có | 2–150 |
| `dateOfBirth` | date | có | 1900-01-01 đến hôm nay |
| `gender` | `Gender` | không | |
| `identityNumber` | string | không | 9 hoặc 12 chữ số; duy nhất |
| `phone` | string | không | `0xxxxxxxxx` / `+84xxxxxxxxx` |
| `relationshipToHead` | string | có | 1–50 |
| `entryType` | `ResidentEntryType` | không | mặc định `MOVE_IN` |
| `startDate` | date | khi `entryType = TEMPORARY_RESIDENCE` | ngày bắt đầu tạm trú, lưu làm ngày chuyển đến |
| `endDate` | date | không | `endDate ≥ startDate`; bỏ trống thì `statusUntil = null` |
| `entryDate` | date | không | không ở tương lai; mặc định hôm nay; **bị bỏ qua** khi `entryType = TEMPORARY_RESIDENCE` |

- Tự ghi biến động ban đầu `isInitial = true` (trừ `EXISTING`).
- `startDate`/`endDate` chỉ có ý nghĩa với `TEMPORARY_RESIDENCE`; với loại khác server không dùng hai trường này. DTO có khai báo ràng buộc "chỉ dùng cho tạm trú" (`areTemporaryDatesValid()`), nhưng chưa xác nhận được ràng buộc này có thực sự được kiểm tra hay không (tên method không theo dạng getter `is/get/has`), nên client **không gửi** hai trường này với loại khác.
- **201 Created** – message `"Thêm nhân khẩu thành công"`, `data: ResidentResponse`.
- **Lỗi**: `404` (hộ); `422 HOUSEHOLD_INACTIVE`; `409 DUPLICATE` (`errors.identityNumber = "Số CCCD/CMND đã tồn tại"`); `400 VALIDATION_ERROR` (lỗi ngày được gom về `errors.dateOfBirth`, `errors.startDate`, `errors.endDate`).

#### 5.5.2 `GET /households/{id}/residents`
- **Quyền**: B, K.
- **Query**: `status` – mặc định chỉ người đang ở (`RESIDING`, `TEMPORARILY_ABSENT`, `TEMPORARY_RESIDENCE`); `ALL` lấy tất cả; hoặc danh sách cách nhau dấu phẩy.
- **200 OK** – message `"Lấy danh sách nhân khẩu thành công"`, `data: ResidentInHouseholdResponse[]` (chủ hộ trước, rồi theo ngày sinh).
- **Lỗi**: `404`; `400 VALIDATION_ERROR` (message `INVALID_RESIDENCY_STATUS`).

#### 5.5.3 `GET /residents`
- **Quyền**: B, K.
- **Query**: `keyword` (họ tên, không phân biệt dấu), `householdId`, `status` (như 5.5.2), `statusExpired` (`true`: tạm vắng/tạm trú đã quá hạn), `page` (1), `size` (20, tối đa 100).
- **200 OK** – `data: PageResponse<ResidentResponse>`.
- **Lỗi**: `400 VALIDATION_ERROR` (message `INVALID_PAGE_PARAMETERS` hoặc `INVALID_RESIDENCY_STATUS`).

#### 5.5.4 `GET /residents/{id}`
- **Quyền**: B, K. **200 OK** – message `"Lấy thông tin nhân khẩu thành công"`, `data: ResidentResponse`. **Lỗi**: `404` (`"Không tìm thấy nhân khẩu"`).

#### 5.5.5 `PUT /residents/{id}`
- **Quyền**: B.
- **Body** (`UpdateResidentRequest`): `fullName`, `dateOfBirth`, `gender`, `identityNumber`, `phone`, `relationshipToHead` (ràng buộc như 5.5.1). Trạng thái cư trú chỉ đổi qua biến động.
- **200 OK** – message `"Cập nhật thông tin nhân khẩu thành công"`, `data: ResidentResponse`.
- **Lỗi**: `404`; `409 DUPLICATE` (`errors.identityNumber = "Số CCCD/CMND đã được sử dụng"`).

#### 5.5.6 `DELETE /residents/{id}`
- **Mục đích**: xóa mềm nhân khẩu nhập nhầm.
- **Quyền**: B. **204 No Content**.
- **Lỗi**: `404`; `422 INVALID_NEW_HEAD` (`details.reason = "ALREADY_HEAD"`, đang là chủ hộ); `409 HAS_ACCOUNT` (`details.residentId`); `409 HAS_HISTORY` (`details: { movementCount, suggestedAction: "RECORD_MOVEMENT" }`).

#### 5.5.7 `POST /residents/{id}/movements`
- **Mục đích**: ghi nhận biến động cư trú (chuyển đến, chuyển đi, chuyển hộ, qua đời, tạm vắng, tạm trú, trở về).
- **Quyền**: B.
- **Body** (`CreateMovementRequest`):

| Trường | Kiểu | Bắt buộc | Ghi chú |
| --- | --- | :-: | --- |
| `movementType` | `MovementType` | có | không nhận `BIRTH` |
| `effectiveDate` | date | với `MOVE_IN`, `MOVE_OUT`, `TRANSFER`, `DEATH`, `RETURN` | bị bỏ qua với `TEMPORARY_ABSENCE`/`TEMPORARY_RESIDENCE` (khi đó `startDate` là ngày hiệu lực) |
| `startDate` | date | với `TEMPORARY_ABSENCE`, `TEMPORARY_RESIDENCE` | |
| `endDate` | date | không | `endDate ≥ startDate`; bỏ trống thì `statusUntil = null` |
| `newHouseholdId` | long | với `TRANSFER` và `MOVE_IN` | hộ đích (với `MOVE_IN` là hộ nhân khẩu chuyển vào); với `TRANSFER` phải khác hộ hiện tại; hộ đích `ACTIVE` |
| `relationshipToHead` | string | với `TRANSFER` và `MOVE_IN` | tối đa 50 |
| `newHeadResidentId` | long | khi chủ hộ rời hộ | người thay làm chủ hộ |
| `note` | string | không | tối đa 500 |

- Ngày hiệu lực (`effectiveDate`, hoặc `startDate` với tạm vắng/tạm trú): không ở tương lai; không trước ngày sinh; không trước ngày hiệu lực của biến động gần nhất của nhân khẩu. Riêng `MOVE_OUT`/`DEATH`: không trước ngày chuyển đến (`moveInDate`).
- `MOVE_IN` chỉ dùng cho nhân khẩu đang `MOVED_OUT` (chuyển đến lại); `RETURN` chỉ từ `TEMPORARILY_ABSENT`; `TEMPORARY_ABSENCE`/`TEMPORARY_RESIDENCE` chỉ từ `RESIDING`.
- Khóa dòng nhân khẩu (`PESSIMISTIC_WRITE`). Kiểm tra cặp (loại biến động, trạng thái hiện tại). Khi chủ hộ `MOVE_OUT`/`TRANSFER`/`DEATH` mà hộ còn người đang ở thì bắt buộc `newHeadResidentId`. `MOVE_OUT`/`DEATH` tự khóa tài khoản đăng nhập gắn với nhân khẩu. Lịch sử biến động chỉ thêm, không sửa/xóa.
- **201 Created** – message `"Ghi nhận biến động thành công"`, `data: RecordMovementResponse { movement: MovementResponse, resident: ResidentResponse }`.
- **Lỗi**: `404` (nhân khẩu/hộ đích); `400 VALIDATION_ERROR` (`movementType`, `effectiveDate`, `startDate`, `endDate`, `newHouseholdId`, `relationshipToHead`, `note`); `422 RESIDENT_NOT_RESIDING`; `422 INVALID_TRANSITION`; `422 HOUSEHOLD_INACTIVE`; `422 HEAD_REQUIRED` (kèm `candidates`); `422 INVALID_NEW_HEAD` (`SAME_PERSON`, `NOT_FOUND`, `NOT_IN_HOUSEHOLD`, `ALREADY_HEAD`, `NOT_RESIDING`).

#### 5.5.8 `GET /residents/{id}/movements`
- **Quyền**: B, K.
- **200 OK** – message `"Lấy lịch sử biến động thành công"`, `data: MovementResponse[]` sắp xếp `effectiveDate` giảm dần, rồi `recordedAt`, `id` giảm dần.
- **Lỗi**: `404`.

### 5.6 Tìm kiếm nhanh (US-04)

#### 5.6.1 `GET /search`
- **Quyền**: B, K.
- **Query**: `keyword` (bắt buộc, 2–100 ký tự sau trim), `type` (`ALL` mặc định, `HOUSEHOLD`, `RESIDENT`), `limit` (1–50, mặc định 20, áp dụng cho mỗi nhóm).
- Tìm hộ theo mã hộ/số căn hộ (cả `ACTIVE` và `INACTIVE`); tìm nhân khẩu theo họ tên không dấu (`f_unaccent`), mọi trạng thái cư trú; bỏ bản ghi đã xóa mềm.
- **200 OK** – `data: SearchResponse`:

```json
{
  "empty": false,
  "households": [{ "id": 1, "householdCode": "H001", "apartmentNo": "A101", "floor": 1, "status": "ACTIVE", "headName": "Nguyễn Văn An" }],
  "residents": [{ "id": 5, "fullName": "Nguyễn Văn A", "dateOfBirth": "2000-01-01", "householdId": 1, "householdCode": "H001", "apartmentNo": "A101", "isHead": false, "residencyStatus": "RESIDING", "statusUntil": null, "statusExpired": false }],
  "totals": { "households": 1, "residents": 1 },
  "hasMore": { "households": false, "residents": false }
}
```

- `empty = true` để frontend hiện "Không tìm thấy" (AC2).
- **Lỗi**: `400 VALIDATION_ERROR` (`errors.keyword` `"Nhập ít nhất 2 ký tự"` / `"Từ khóa tìm kiếm không được quá 100 ký tự"`, `errors.type`, `errors.limit`).

### 5.7 Cổng cư dân và đề nghị cư trú (US-05, US-06)

Controller: `MeController`, `ResidentRequestController`.

#### 5.7.1 `GET /me/household`
- **Quyền**: C.
- **200 OK** – message `"OK"`, `data: MyHouseholdResponse { household: { id, householdCode, apartmentNo, floor, area, status }, myResidentId, residents: ResidentInHouseholdResponse[], pendingRequests: [{ id, type, residentId }] }`.
- `residents` chỉ gồm người đang ở hộ (`RESIDING`, `TEMPORARILY_ABSENT`, `TEMPORARY_RESIDENCE`), chủ hộ trước rồi theo ngày sinh; khác với `GET /households/{id}` (trả mọi nhân khẩu chưa xóa mềm).
- **Lỗi**: `404` (`"Tài khoản chưa gắn với hộ gia đình"`).

#### 5.7.2 `POST /me/resident-requests`
- **Mục đích**: cư dân gửi đề nghị sửa hồ sơ (US-05), khai báo tạm vắng hoặc tạm trú (US-06).
- **Quyền**: C.
- **Body** (`SubmitResidentRequest`):

| Trường | Kiểu | Bắt buộc | Ghi chú |
| --- | --- | :-: | --- |
| `type` | `ResidentRequestType` | có | |
| `residentId` | long | với `PROFILE_UPDATE`, `TEMPORARY_ABSENCE` | nhân khẩu thuộc hộ của cư dân |
| `profile` | `ResidentInfo` | với `PROFILE_UPDATE` | dữ liệu mới đề xuất |
| `person` | `ResidentInfo` | với `TEMPORARY_RESIDENCE` | thông tin khách tạm trú |
| `startDate`, `endDate` | date | với tạm vắng/tạm trú | `startDate` không ở tương lai, không trước ngày sinh; với `TEMPORARY_ABSENCE` còn không được trước ngày biến động gần nhất của nhân khẩu (`"Ngày bắt đầu không được trước ngày biến động gần nhất"`); `endDate ≥ startDate` |
| `note` | string | không | tối đa 500 |

`ResidentInfo`: `fullName` (2–150, bắt buộc), `dateOfBirth` (bắt buộc; không ở tương lai, không trước 01/01/1900), `gender`, `identityNumber` (9/12 số), `phone`, `relationshipToHead` (1–50, bắt buộc). Lỗi trả theo đường dẫn, ví dụ `errors["profile.dateOfBirth"]`.

```json
{
  "type": "TEMPORARY_ABSENCE",
  "residentId": 5,
  "startDate": "2026-12-10",
  "endDate": "2027-01-10",
  "note": "Đi công tác"
}
```

- Hệ thống chụp dữ liệu hiện tại vào `before`; đề nghị ở trạng thái `PENDING`, dữ liệu gốc chưa đổi (AC1). Trong response, `before` và `changes` chỉ có giá trị với `PROFILE_UPDATE` (loại khác là `null`).
- **201 Created** – message `"Đã gửi đề nghị, đang chờ Ban quản trị duyệt"`, `data: ResidentRequestResponse`.
- **Lỗi**: `400 VALIDATION_ERROR`; `403 RESIDENT_NOT_IN_HOUSEHOLD`; `409 DUPLICATE` (`profile.identityNumber`, `person.identityNumber`); `409 PENDING_REQUEST_EXISTS` (`details.requestId`); `422 RESIDENT_LINK_REQUIRED`; `422 HOUSEHOLD_INACTIVE`; `422 RESIDENT_NOT_RESIDING`; `422 INVALID_TRANSITION`; `422 NO_CHANGES`.

#### 5.7.3 `GET /me/resident-requests`
- **Quyền**: C. **Query**: `status` (`ALL` mặc định, hoặc danh sách trạng thái), `type`, `page` (1), `size` (20, tối đa 100).
- **200 OK** – message `"OK"`, `data: PageResponse<ResidentRequestResponse>`, chỉ đề nghị do chính mình gửi, mới nhất trước.
- **Lỗi**: `400 VALIDATION_ERROR` (`errors.status` `"Trạng thái đề nghị không hợp lệ"`, `errors.type` `"Loại đề nghị không hợp lệ"`, `errors.page` `"Số trang phải lớn hơn hoặc bằng 1"`, `errors.size` `"Kích thước trang phải từ 1 đến 100"`).

#### 5.7.4 `GET /me/resident-requests/{id}`
- **Quyền**: C. **200 OK** – message `"OK"`, `data: ResidentRequestResponse`. Không phải của mình cũng trả `404` để không lộ dữ liệu.

#### 5.7.5 `POST /me/resident-requests/{id}/cancel`
- **Quyền**: C. Không body. Chuyển `CANCELLED`.
- **200 OK** – message `"Đã hủy đề nghị"`, `data: ResidentRequestResponse` (`status = CANCELLED`, `decision` có `decidedBy` là chính cư dân và `decidedAt`). **Lỗi**: `404` (`"Không tìm thấy đề nghị"`, kể cả đề nghị của người khác); `409 REQUEST_NOT_PENDING`.

#### 5.7.6 `GET /resident-requests`
- **Quyền**: B.
- **Query**: `status` (mặc định `PENDING`), `type`, `householdId`, `keyword` (mã hộ/số căn hộ), `page` (1), `size` (20, tối đa 100).
- **200 OK** – message `"OK"`, `data: PageResponse<ResidentRequestResponse>`. Lọc riêng `PENDING` thì cũ nhất trước (hàng đợi), còn lại mới nhất trước.
- **Lỗi**: `400 VALIDATION_ERROR` (`errors.status`, `errors.type`, `errors.page`, `errors.size` – như 5.7.3).

#### 5.7.7 `GET /resident-requests/{id}`
- **Quyền**: B. **200 OK** – message `"OK"`, `data: ResidentRequestResponse`. **Lỗi**: `404`.

#### 5.7.8 `POST /resident-requests/{id}/approve`
- **Quyền**: B. **Body** (tùy chọn): `{ "note": "..." }` (tối đa 500).
- Xử lý theo loại: `PROFILE_UPDATE` đối chiếu `before` với dữ liệu hiện tại rồi cập nhật các trường trong `changes`; `TEMPORARY_ABSENCE` ghi biến động tạm vắng (US-06 AC4); `TEMPORARY_RESIDENCE` tạo nhân khẩu tạm trú mới. Kết quả lưu ở `result { residentId, movementId }`.
- **200 OK** – message `"Đã duyệt đề nghị"`, `data: ResidentRequestResponse` (`APPROVED`).
- **Lỗi**: `404`; `409 REQUEST_NOT_PENDING`; `409 REQUEST_OUTDATED` (`details.fields`); `409 DUPLICATE`; `422 HOUSEHOLD_INACTIVE`; cộng các lỗi của 5.5.1/5.5.7.

#### 5.7.9 `POST /resident-requests/{id}/reject`
- **Quyền**: B. **Body**: `{ "reason": "Thiếu giấy tờ" }` (bắt buộc, tối đa 500).
- **200 OK** – message `"Đã từ chối đề nghị"`, `data: ResidentRequestResponse` (`REJECTED`).
- **Lỗi**: `400`; `404`; `409 REQUEST_NOT_PENDING`.

### 5.8 Tra cứu của cơ quan chức năng (US-07)

Controller: `AuthorityController`. Quyền: chỉ `AUTHORITY`, chỉ đọc.

Nhật ký tra cứu (US-07 AC4, từ commit `355c6ef`): mỗi lượt gọi **thành công** một trong ba endpoint dưới đây ghi một dòng vào bảng `report_access_log` với `action = VIEW`, `detail_level = PERSONAL`, người xem (`accessed_by`), thời điểm, tham số và số dòng trả về. Lượt gọi bị lỗi (`400`, `403`, `404`) không ghi nhật ký. Nhật ký được ghi trước khi trả response; nếu ghi nhật ký lỗi thì request thất bại và dữ liệu không được trả về. Request và response của ba endpoint không đổi.

| Endpoint | `report_code` | `params` ghi lại | `row_count` |
| --- | --- | --- | --- |
| `GET /authority/residence/verify` | `AUTHORITY_RESIDENCE_VERIFY` | `keyword` (đã trim), `searchType` (`AUTO` khi bỏ trống) | `totalMatches` |
| `GET /authority/households/{id}` | `AUTHORITY_HOUSEHOLD_DETAIL` | `householdId` | 1 |
| `GET /authority/residents/{id}` | `AUTHORITY_RESIDENT_DETAIL` | `residentId` | 1 |

#### 5.8.1 `GET /authority/residence/verify`
- **Query**: `keyword` (bắt buộc, 2–100 ký tự), `searchType` (`IDENTITY_NUMBER`, `HOUSEHOLD_CODE`, `APARTMENT_NO`, `FULL_NAME`; bỏ trống thì tìm mọi kiểu).
- **200 OK** – message `"Tra cứu thông tin cư trú thành công"`, `data: AuthorityVerifyResponse { totalMatches, residents: ResidentMatch[], households: HouseholdMatch[] }` (xem mục 6).
- **Lỗi**: `400 VALIDATION_ERROR` (`errors.keyword = "Từ khóa tra cứu phải từ 2 đến 100 ký tự"`).

#### 5.8.2 `GET /authority/households/{id}`
- **200 OK** – message `"Lấy chi tiết xác thực hộ gia đình thành công"`, `data: AuthorityHouseholdResponse { id, householdCode, apartmentNo, floor, area, status, head, residents[] }`.
- **Lỗi**: `404` (`"Hộ gia đình không tồn tại"`).

#### 5.8.3 `GET /authority/residents/{id}`
- **200 OK** – message `"Lấy hồ sơ nhân khẩu thành công"`, `data: AuthorityResidentResponse { id, fullName, dateOfBirth, gender, identityNumber, phone, relationshipToHead, isHead, residencyStatus, statusUntil, household: { id, householdCode, apartmentNo }, movements[] }`.
- **Lỗi**: `404` (`"Nhân khẩu không tồn tại"`).

### 5.9 Danh mục khoản thu và tính thử phí (US-12, US-13)

Controller: `FeeCategoryController`, `FeeCalculationController`. Quyền: B, K.

#### 5.9.1 `POST /fee-categories`
- **Mục đích**: tạo khoản thu bắt buộc hoặc tự nguyện.
- **Body** (`CreateFeeCategoryRequest`):

| Trường | Kiểu | Khoản `MANDATORY` | Khoản `VOLUNTARY` |
| --- | --- | --- | --- |
| `code` | string | bắt buộc, 2–30, chữ cái/số/`_`, duy nhất; server tự chuyển thành **chữ in hoa** trước khi kiểm tra và lưu | như bên trái |
| `name` | string | bắt buộc, tối đa 150 | như bên trái |
| `description` | string | tối đa 1000 | tối đa 1000 |
| `feeKind` | `FeeKind` | bắt buộc | bắt buộc |
| `calculationMethod` | `CalculationMethod` | `PER_AREA` hoặc `FIXED` | phải là `MANUAL` |
| `unitPrice` | decimal | > 0, ≤ 1.000.000.000, tối đa 2 số thập phân | bỏ qua (lưu 0) |
| `billingCycle` | `BillingCycle` | bắt buộc (`MONTHLY`/`ONE_TIME`) | `ONE_TIME` |
| `dueDay` | int | bắt buộc, 1–28 | `null` |

```json
{
  "code": "MANAGEMENT",
  "name": "Phí quản lý",
  "description": "Thu hằng tháng theo diện tích",
  "feeKind": "MANDATORY",
  "calculationMethod": "PER_AREA",
  "unitPrice": 7000,
  "billingCycle": "MONTHLY",
  "dueDay": 10
}
```

- **201 Created** – message `"Tạo danh mục khoản thu thành công"`, `data: FeeCategoryResponse`.
- **Lỗi**: `400 VALIDATION_ERROR` – hai dạng: (1) thiếu/sai định dạng trường (`@NotBlank`, `@Size`, `@Pattern`, `@NotNull` trên `code`, `name`, `description`, `feeKind`, `calculationMethod`): message `"Dữ liệu không hợp lệ"`, lỗi chỉ ở `errors`, không có `details`; (2) kiểm tra nghiệp vụ trong service (đơn giá, chu kỳ, hạn nộp, tổ hợp loại/cách tính...): message `"Dữ liệu khoản thu không hợp lệ"`, lỗi ở cả `errors` và `details.errors`. `409 DUPLICATE` (`errors.code = "Mã khoản thu đã tồn tại"`).

#### 5.9.2 `GET /fee-categories`
- **Query**: `kind` (`FeeKind`), `active` (boolean), `keyword` (mã/tên).
- **200 OK** – message `"OK"`, `data: FeeCategoryResponse[]` (không phân trang; `MANDATORY` trước, rồi theo `code`).
- **Lỗi**: `400 VALIDATION_ERROR` (`kind`/`active` sai giá trị: `"Tham số không hợp lệ"`).

#### 5.9.3 `GET /fee-categories/{id}`
- **200 OK** – message `"Lấy thông tin khoản thu thành công"`, `data: FeeCategoryResponse` (có `inUse` = đã phát sinh công nợ). **Lỗi**: `404` (`"Không tìm thấy khoản thu"`).

#### 5.9.4 `PUT /fee-categories/{id}`
- **Body**: như 5.9.1.
- Khi `inUse = true`, không được đổi `code`, `feeKind`, `calculationMethod`, `billingCycle`.
- **200 OK** – message `"Cập nhật khoản thu thành công"`, `data: FeeCategoryResponse`.
- **Lỗi**: `404`; `400` (hai dạng như 5.9.1); `409 DUPLICATE`; `409 HAS_TRANSACTIONS` (`details.suggestedAction = "CREATE_NEW"`). Khoản thu không có khóa lạc quan nên endpoint này không trả `VERSION_CONFLICT`.

#### 5.9.5 `PATCH /fee-categories/{id}/status`
- **Body**: `{ "active": false }` (bắt buộc). Ngừng sử dụng khoản thu thay cho xóa.
- **200 OK** – message `"Cập nhật trạng thái khoản thu thành công"`, `data: FeeCategoryResponse`. **Lỗi**: `404`; `400 VALIDATION_ERROR` (`errors.active = "Trạng thái active không được để trống"`).

#### 5.9.6 `POST /fee-calculation/preview`
- **Mục đích**: tính thử số tiền một khoản thu cho một hộ (US-13).
- **Body**: `{ "householdId": 1, "feeCategoryId": 2 }` (cả hai bắt buộc, > 0).
- **200 OK** – `data: FeeCalculationPreviewResponse`:

```json
{
  "householdId": 1, "householdCode": "H001", "apartmentNo": "A101",
  "feeCategoryId": 2, "feeCode": "MANAGEMENT", "feeName": "Phí quản lý",
  "calculationMethod": "PER_AREA", "area": 75.5, "unitPrice": 7000,
  "amount": 528500, "formula": "75.5 x 7000"
}
```

- `PER_AREA`: `amount = area × unitPrice`, `formula = "<area> x <unitPrice>"` (làm tròn HALF_UP về đồng); `FIXED`: `amount = unitPrice`, `formula = "<unitPrice>"`.
- **Lỗi**: `404` (hộ/khoản thu); `422 HOUSEHOLD_INACTIVE`; `422 FEE_INACTIVE`; `422 FEE_NOT_BILLABLE`; `422 MISSING_AREA`.

### 5.10 Kỳ thu và lập danh sách khoản phải thu (US-14)

Controller: `BillingPeriodController`, `BillingGenerationController`.

#### 5.10.1 `POST /billing-periods`
- **Quyền**: B, K.
- **Body** (`BillingPeriodRequest`): `code` (bắt buộc, tối đa 30, `^[A-Za-z0-9._-]+$`, duy nhất), `name` (bắt buộc, tối đa 100), `startDate`, `endDate` (bắt buộc, `endDate ≥ startDate`, không chồng lấn kỳ khác).

```json
{ "code": "KY_2026_12", "name": "Kỳ thu tháng 12/2026", "startDate": "2026-12-01", "endDate": "2026-12-31" }
```

- **201 Created** – message `"Tạo kỳ thu thành công"`, `data: BillingPeriodResponse` (`status = OPEN`).
- **Lỗi**: `400` (`errors.endDate = "Ngày kết thúc không được sớm hơn ngày bắt đầu"`); `409 DUPLICATE` (`errors.code`); `422 PERIOD_OVERLAP`.

#### 5.10.2 `GET /billing-periods`
- **Quyền**: B, K. **Query**: `year`, `status` (`OPEN`/`CLOSED`), `generated` (boolean), `page` (≥1), `size` (1–100).
- **200 OK** – message `"Lấy danh sách kỳ thu thành công"`, `data: PageResponse<BillingPeriodResponse>`, mới nhất trước (`startDate` giảm dần).
- **Lỗi**: `400 VALIDATION_ERROR` (`errors.page` `"page phải lớn hơn hoặc bằng 1"`, `errors.size` `"size phải lớn hơn 0"` / `"size không được vượt quá 100"`; `status`/`generated`/`year` sai kiểu: `"Tham số không hợp lệ"`).

#### 5.10.3 `GET /billing-periods/{id}`
- **Quyền**: B, K. **200 OK** – message `"Lấy chi tiết kỳ thu thành công"`, `data: BillingPeriodDetailResponse` (thêm `generated`, `generatedBy`, `closedBy`, `summary { receivableCount, householdCount, totalDue }`). **Lỗi**: `404` (`"Không tìm thấy kỳ thu"`).

#### 5.10.4 `PUT /billing-periods/{id}`
- **Quyền**: B, K. **Body**: như 5.10.1. Chỉ sửa khi kỳ chưa lập danh sách.
- **200 OK** – message `"Cập nhật kỳ thu thành công"`, `data: BillingPeriodResponse`. **Lỗi**: `404`, `400`, `409 ALREADY_GENERATED`, `409 DUPLICATE`, `422 PERIOD_OVERLAP`.

#### 5.10.5 `DELETE /billing-periods/{id}`
- **Quyền**: B, K. Chỉ xóa khi chưa lập danh sách. **204 No Content**. **Lỗi**: `404`, `409 ALREADY_GENERATED`.

#### 5.10.6 `PATCH /billing-periods/{id}/status`
- **Quyền**: chỉ B. **Body**: `{ "status": "CLOSED" }`. Đóng kỳ yêu cầu đã lập danh sách.
- **200 OK** – message `"Cập nhật trạng thái kỳ thu thành công"`, `data: BillingPeriodResponse`. **Lỗi**: `404`, `422 PERIOD_NOT_GENERATED`.

#### 5.10.7 `GET /billing-periods/{id}/receivables`
- **Quyền**: B, K.
- **Query**: `keyword` (mã hộ/số căn hộ), `householdId`, `feeCategoryId`, `page` (≥1), `size` (1–100).
- **200 OK** – message `"Lấy danh sách khoản thu thành công"`, `data: ReceivablePageResponse`:

```json
{
  "content": [{
    "id": 101, "periodId": 5, "householdId": 1, "householdCode": "H001", "apartmentNo": "A101",
    "feeCategoryId": 2, "feeCode": "MANAGEMENT", "feeName": "Phí quản lý",
    "quantity": 75.5, "unitPriceApplied": 7000, "amountDue": 528500,
    "dueDate": "2026-12-10", "paidAmount": 0, "outstanding": 528500
  }],
  "summary": { "totalDue": 52850000 },
  "page": 1, "size": 20, "totalElements": 100, "totalPages": 5
}
```

- Sắp xếp: mã hộ, mã khoản thu, id. **Lỗi**: `404`; `400 VALIDATION_ERROR` (`errors.page`, `errors.size`).
- **Lưu ý**: `paidAmount` là số đã thu thực tế của khoản phải thu, `outstanding = amountDue − paidAmount` (không âm). Trước commit `c30a7fb` hai trường này luôn trả `0` và `amountDue` (xem `API_CONTRACT_DIFF_REPORT.md` C-07).

#### 5.10.8 `POST /billing-periods/{id}/generate`
- **Mục đích**: lập danh sách khoản phải thu cho mọi hộ đang hoạt động.
- **Quyền**: B, K. **Query**: `dryRun` (boolean, mặc định `false`; `true` chỉ tính thử, không ghi CSDL). Không body.
- Lấy các khoản `MANDATORY` đang hiệu lực (khoản `ONE_TIME` chỉ lập nếu chưa từng lập); bỏ qua hộ thiếu diện tích với khoản `PER_AREA` (đưa vào `skipped`). Hạn nộp = ngày `dueDay` của tháng `startDate`.
- **200 OK** – message `"Lập danh sách khoản thu thành công"`, `data: BillingGenerationResponse`:

```json
{
  "billingPeriodId": 5, "dryRun": false,
  "generatedReceivables": 200, "householdCount": 100, "totalAmount": 85000000,
  "byFee": [{ "feeCategoryId": 2, "feeCode": "MANAGEMENT", "feeName": "Phí quản lý", "receivableCount": 100, "totalAmount": 52850000 }],
  "skipped": [{ "householdId": 9, "householdCode": "H009", "apartmentNo": "B201", "feeCategoryId": 2, "feeCode": "MANAGEMENT", "reason": "MISSING_AREA" }],
  "inactiveHouseholdCount": 3
}
```

- **Lỗi**: `404`; `422 PERIOD_CLOSED`; `409 ALREADY_GENERATED`; `422 NO_ACTIVE_FEE`; `422 NOTHING_TO_GENERATE`.
- Ghi chú: `MonthlyAutoBillingService` còn tự động tạo kỳ thu và phát thông báo vào 00:00 ngày 1 hằng tháng (`bluemoon.auto-billing.cron`), không qua API. Từ commit `b638120`, khi lần chạy đó có sinh khoản phải thu, tác vụ lập luôn phí gửi xe của kỳ (cùng xử lý với 5.17.9). Từ bản sửa sau commit `b638120`, bước này do chính `MonthlyAutoBillingService` gọi (`ParkingBillingService.generateLenient`) ngay sau khi lập khoản phải thu và **trước** khi phát thông báo thu phí, nên số tiền trong thông báo đã gồm phí gửi xe; bước này chạy cùng transaction và cùng người thực hiện với việc lập kỳ thu (tài khoản `BQT` đang hoạt động đầu tiên, không có thì lấy `ACCOUNTANT`; không có cả hai thì cả tác vụ bỏ qua). Lỗi nghiệp vụ của một hộ (ví dụ khoản phải thu đã có tiền nộp) chỉ ghi log và đếm vào `failedCount`, không làm hỏng kỳ thu vừa lập. Kỳ đã lập danh sách phải thu từ trước (ví dụ lập tay bằng 5.10) không được tác vụ lập phí gửi xe; khi đó gọi 5.17.9.

### 5.11 Thu tiền mặt và phiếu thu (US-15)

Controller: `PaymentController`. Quyền: B, K.

#### 5.11.1 `POST /payments/cash`
- **Mục đích**: ghi nhận khoản thu tiền mặt tại quầy, cập nhật công nợ, sinh phiếu thu.
- **Body** (`CashPaymentRequest`):

| Trường | Kiểu | Bắt buộc | Ràng buộc |
| --- | --- | :-: | --- |
| `householdId` | long | có | > 0; hộ `ACTIVE` |
| `paymentDate` | date | có | không ở tương lai |
| `note` | string | không | tối đa 500 |
| `items` | array | có | không rỗng; không trùng `receivableId` |
| `items[].receivableId` | long | có | thuộc hộ đã chọn, kỳ chưa đóng |
| `items[].amount` | decimal | có | ≥ 1, không vượt dư nợ còn lại |
| `items[].expectedVersion` | long | có | phiên bản khoản phải thu lúc tải (khóa lạc quan) |

```json
{
  "householdId": 1,
  "paymentDate": "2026-12-18",
  "note": "Nộp tại quầy",
  "items": [{ "receivableId": 101, "amount": 528500, "expectedVersion": 0 }]
}
```

- **201 Created** – message `"Ghi nhận thu tiền mặt thành công"`, `data: CashPaymentResponse { receiptId, receiptCode, householdId, householdCode, apartmentNo, totalAmount, paymentDate, paymentMethod: "CASH", recordedBy { id, fullName }, createdAt, items: [{ receivableId, feeName, amountDue, paidAmount, outstandingAmount, status, newVersion }] }`.
- **Lỗi**: `400 VALIDATION_ERROR` (`paymentDate` tương lai, `items` trùng hoặc không thuộc hộ); `404` (hộ/khoản phải thu); `422 HOUSEHOLD_INACTIVE`; `422 PERIOD_CLOSED`; `409 VERSION_CONFLICT` (`details: { receivableId, currentVersion, expectedVersion }`); `409 RECEIVABLE_ALREADY_PAID` (`details: { receivableId, paidAmount, outstandingAmount }`); `422 INVALID_PAYMENT_AMOUNT` (`details: { outstandingAmount, requestedAmount }`).

#### 5.11.2 `GET /payments/receipts`
- **Query**: `keyword` (mã phiếu/mã hộ/số căn hộ), `fromDate`, `toDate` (`yyyy-MM-dd`), `page` (≥1), `size` (1–100).
- **200 OK** – message `"Lấy danh sách phiếu thu thành công"`, `data: PageResponse<PaymentReceiptListItemResponse>` (`{ id, receiptId, receiptCode, household { id, householdCode, apartmentNo, headFullName }, totalAmount, paymentMethod, paymentDate, note, createdByName, collectorName, createdAt }`).

#### 5.11.3 `GET /payments/receipts/{id}`
- **200 OK** – message `"Lấy chi tiết phiếu thu thành công"`, `data: PaymentReceiptDetailResponse` (thêm `details: [{ receivableId, feeName, billingPeriodName, amountPaid }]`). **Lỗi**: `404` (`"Không tìm thấy phiếu thu"`).

### 5.12 Theo dõi công nợ (US-16)

Controller: `DebtTrackingController`. Quyền: B, K.

#### 5.12.1 `GET /billing-periods/{id}/household-debts`
- **Query**: `status` (`ALL` mặc định, `PAID`, `PARTIALLY_PAID`, `UNPAID`, `OVERDUE`), `keyword` (mã hộ/số căn hộ/tên chủ hộ), `page` (≥1), `size` (1–100).
- **200 OK** – message `"Lấy danh sách công nợ hộ gia đình thành công"`, `data: PageResponse<HouseholdDebtItemResponse>` (`{ householdId, householdCode, apartmentNo, headFullName, phone, totalDue, totalPaid, outstandingAmount, status, receivablesCount, earliestDueDate, isOverdue }`).
- **Lỗi**: `404`; `422 PERIOD_NOT_GENERATED`; `400` (`errors.status`).

#### 5.12.2 `GET /billing-periods/{id}/debt-summary`
- **200 OK** – message `"Lấy tổng quan tình hình thu phí thành công"`, `data: PeriodDebtSummaryResponse` (`{ billingPeriodId, billingPeriodCode, billingPeriodName, totalHouseholds, paidHouseholdsCount, partiallyPaidHouseholdsCount, unpaidHouseholdsCount, overdueHouseholdsCount, totalAmountDue, totalAmountPaid, totalOutstandingAmount, completionRate }`).
- **Lỗi**: `404`; `422 PERIOD_NOT_GENERATED`.

#### 5.12.3 `GET /households/{id}/debt-details`
- **Query**: `billingPeriodId` (tùy chọn), `status` (như 5.12.1).
- **200 OK** – message `"Lấy chi tiết công nợ hộ gia đình thành công"`, `data: HouseholdDebtDetailResponse { householdId, householdCode, apartmentNo, headFullName, totalOutstanding, items: [{ receivableId, billingPeriodCode, billingPeriodName, feeCategoryName, amountDue, paidAmount, outstandingAmount, dueDate, status, isOverdue, version }] }`. Trường `version` dùng làm `expectedVersion` khi thu tiền (5.11.1).
- **Lỗi**: `404`; `400` (`errors.status`).

### 5.13 Tài chính của cư dân (US-17)

Controller: `MeController`. Quyền: C. Hộ luôn được xác định từ tài khoản đăng nhập.

#### 5.13.1 `GET /me/receivables`
- **Query**: `status` (như 5.12.1), `billingPeriodId`, `page` (≥1), `size` (1–100).
- **200 OK** – message `"Lấy danh sách khoản thu của hộ thành công"`, `data: PageResponse<MyReceivableItemResponse>` (`{ receivableId, billingPeriodId, billingPeriodName, feeName, feeKind, calculationMethod, quantity, unitPriceApplied, amountDue, paidAmount, outstandingAmount, dueDate, status, isOverdue }`).
- **Lỗi**: `422 RESIDENT_LINK_REQUIRED`; `400` (`errors.status`).

#### 5.13.2 `GET /me/receivables/summary`
- **200 OK** – message `"Lấy thông tin tóm tắt công nợ thành công"`, `data: MyReceivableSummaryResponse { householdCode, apartmentNo, totalCurrentPeriodDue, totalCurrentPeriodPaid, currentPeriodOutstanding, totalOverdueDebt, totalPayableAmount }`.
- **Lỗi**: `422 RESIDENT_LINK_REQUIRED` (`"Tài khoản cư dân phải được liên kết với nhân khẩu"`).

#### 5.13.3 `GET /me/payments`
- **Query**: `year`, `page` (≥1), `size` (1–100).
- **200 OK** – message `"Lấy lịch sử thanh toán thành công"`, `data: PageResponse<MyPaymentItemResponse>` (`{ receiptId, receiptCode, paymentDate, totalAmount, paymentMethod, note, collectorName, details: [{ feeName, amountPaid }] }`).
- **Lỗi**: `422 RESIDENT_LINK_REQUIRED`; `400` (`errors.page`, `errors.size`).

#### 5.13.4 `GET /me/payments/{id}`
- **200 OK** – message `"Lấy chi tiết phiếu thu thành công"`, `data: PaymentReceiptDetailResponse`.
- **Lỗi**: `404` (`"Không tìm thấy phiếu thu"`); `422 RESIDENT_LINK_REQUIRED`; `403 FORBIDDEN` khi phiếu thu thuộc hộ khác. Service ném `AccessDeniedException` của Spring Security với nội dung `"Bạn không có quyền xem phiếu thu của hộ khác"`, nhưng `GlobalExceptionHandler` không bắt lỗi này nên response 403 do `SecurityConfig` trả, với thông điệp chung `"Bạn không có quyền thực hiện thao tác này"` (suy ra từ cấu hình, chưa chạy thử). Client chỉ nên dựa vào `code = FORBIDDEN`.

### 5.14 Đợt vận động đóng góp (US-18)

Controller: `DonationCampaignController`, `MeController`.

#### 5.14.1 `POST /donation-campaigns`
- **Quyền**: B.
- **Body** (`CreateDonationCampaignRequest`): `code` (bắt buộc, 2–30, `^[A-Za-z0-9_]+$`, duy nhất; server tự chuyển thành chữ in hoa trước khi kiểm tra trùng và lưu), `title` (bắt buộc, 3–200), `description` (tối đa 2000), `targetAmount` (≥ 0, tùy chọn), `startDate`, `endDate` (bắt buộc, `endDate ≥ startDate`).
- **201 Created** – message `"Tạo đợt vận động thành công"`, `data: DonationCampaignResponse { id, code, title, description, targetAmount, totalCollected, donorCount, startDate, endDate, status, createdAt }`.
- **Lỗi**: `409 DUPLICATE` (`errors.code = "Mã đợt vận động đã tồn tại"`); `400` (`errors.endDate`).

#### 5.14.2 `GET /donation-campaigns`
- **Quyền**: B, K, C. **Query**: `status` (`OPEN`, `CLOSED`, `ALL`), `keyword`, `page` (≥1), `size` (1–100).
- **200 OK** – message `"Lấy danh sách đợt vận động thành công"`, `data: PageResponse<DonationCampaignResponse>`.
- **Lỗi**: `400 VALIDATION_ERROR` (`status` sai: message `"Trạng thái lọc không hợp lệ"`, `errors.status = "Trạng thái phải là OPEN, CLOSED hoặc ALL"`; `errors.page`, `errors.size`).

#### 5.14.3 `GET /donation-campaigns/{id}`
- **Quyền**: B, K, C. **200 OK** – message `"Lấy chi tiết đợt vận động thành công"`, `data: DonationCampaignDetailResponse` (thêm `completionRate`, `createdByName`). **Lỗi**: `404`.

#### 5.14.4 `PUT /donation-campaigns/{id}`
- **Quyền**: B. **Body** (`UpdateDonationCampaignRequest`): `title`, `description`, `targetAmount`, `startDate`, `endDate` (không đổi được `code`).
- **200 OK** – message `"Cập nhật đợt vận động thành công"`, `data: DonationCampaignResponse`. **Lỗi**: `404`, `400`.

#### 5.14.5 `PATCH /donation-campaigns/{id}/status`
- **Quyền**: B. **Body**: `{ "status": "CLOSED" }` (bắt buộc, `OPEN` hoặc `CLOSED`).
- **200 OK** – message `"Cập nhật trạng thái đợt vận động thành công"`, `data: DonationCampaignResponse`. **Lỗi**: `404`; `400` (`errors.status = "Trạng thái không được để trống"`).

#### 5.14.6 `POST /donation-campaigns/{id}/donations`
- **Mục đích**: ghi nhận một khoản đóng góp tự nguyện (tách biệt khỏi công nợ bắt buộc).
- **Quyền**: B, K.
- **Body** (`RecordDonationRequest`): `householdId` (tùy chọn; bỏ trống = người ngoài), `residentId` (tùy chọn; chỉ được kiểm tra thuộc hộ khi có gửi kèm `householdId` – gửi `residentId` mà không có `householdId` thì bản ghi được lưu với `household = null`), `donorName` (bắt buộc, tối đa 150), `amount` (bắt buộc, ≥ 1), `donationDate` (bắt buộc, không ở tương lai), `note` (tối đa 500).
- **201 Created** – message `"Ghi nhận đóng góp tự nguyện thành công"`, `data: DonationRecordResponse`.
- **Lỗi**: `404` (đợt/hộ/nhân khẩu); `422 CAMPAIGN_CLOSED` (đợt `CLOSED` hoặc đã qua `endDate`; `details: { campaignId, status, endDate }`, trong đó `details.status` luôn là `"CLOSED"` kể cả khi đợt còn `OPEN` nhưng đã quá `endDate`); `400` (`donationDate`, `residentId` `"Nhân khẩu không thuộc hộ gia đình đã chọn"`, `amount`).

#### 5.14.7 `GET /donation-campaigns/{id}/donations`
- **Quyền**: B, K. **Query**: `householdId`, `keyword`, `page`, `size` (1–100).
- **200 OK** – message `"Lấy danh sách các khoản đóng góp thành công"`, `data: PageResponse<DonationListItemResponse>`. **Lỗi**: `404`.

#### 5.14.8 `GET /me/donations`
- **Quyền**: C. **Query**: `page`, `size` (1–100).
- **200 OK** – message `"Lấy lịch sử đóng góp của hộ thành công"`, `data: PageResponse<MyDonationItemResponse>` (`{ id, campaignId, campaignTitle, amount, donationDate, note }`).
- **Lỗi**: `422 RESIDENT_LINK_REQUIRED`; `400` (`errors.page`, `errors.size`).

### 5.15 Thông tin chuyển khoản và QR (US-21)

Controller: `MePaymentController`, `PaymentConfigController`.

#### 5.15.1 `GET /me/payment-info`
- **Quyền**: C.
- **Query**: `billingPeriodId` (tùy chọn, > 0; mặc định kỳ `OPEN` gần nhất có khoản phải thu của hộ, nếu không có thì kỳ gần nhất); `householdId` (tùy chọn; khác hộ của mình thì `403`).
- **200 OK** khi còn nợ – message `"Lấy thông tin chuyển khoản thành công"`:

```json
{
  "householdId": 1, "householdCode": "H001", "apartmentNo": "A101",
  "billingPeriodId": 5, "billingPeriodCode": "KY_2026_12", "billingPeriodName": "Kỳ thu tháng 12/2026",
  "allPaid": false, "outstandingAmount": 850000,
  "bankInfo": { "bankCode": "VCB", "bankName": "Vietcombank", "accountNumber": "1029384756", "accountHolder": "BAN QUAN TRI CHUNG CU BLUEMOON", "qrImageUrl": "https://.../qr.png" },
  "transferSyntax": "A101 KY_2026_12",
  "note": "Vui lòng giữ nguyên cú pháp chuyển khoản ..."
}
```

- **200 OK** khi đã đóng đủ – message `"Căn hộ đã hoàn thành đóng phí kỳ này, không còn khoản nợ cần thanh toán"`, `allPaid = true`, `outstandingAmount = 0`, `bankInfo = null`, `transferSyntax = null`.
- Khi hộ chưa có kỳ thu nào (không truyền `billingPeriodId` và chưa phát sinh kỳ): cũng trả dạng "đã đóng đủ" ở trên, với `billingPeriodId`, `billingPeriodCode`, `billingPeriodName` = `null`.
- Cú pháp chuyển khoản sinh từ `syntaxTemplate` với các biến `{APARTMENT_NO}`, `{HOUSEHOLD_CODE}`, `{PERIOD_CODE}`.
- **Lỗi**: `403 FORBIDDEN`; `404` (kỳ thu không tồn tại; `"Ban quản trị chưa cấu hình tài khoản ngân hàng nhận chuyển khoản"`); `422 RESIDENT_LINK_REQUIRED`.

#### 5.15.2 `GET /payment-settings/bank-transfer`
- **Quyền**: B, K.
- **200 OK** – message `"Lấy cấu hình tài khoản ngân hàng thành công"`, `data: BankPaymentConfigResponse { id, bankCode, bankName, accountNumber, accountHolder, qrImageUrl, syntaxTemplate, updatedAt, updatedByName }`.
- **Lỗi**: `404` (`"Chưa cấu hình tài khoản ngân hàng nhận chuyển khoản"`).

#### 5.15.3 `PUT /payment-settings/bank-transfer`
- **Quyền**: B.
- **Body** (`UpdateBankPaymentConfigRequest`): `bankCode` (bắt buộc, tối đa 30, lưu in hoa), `bankName` (bắt buộc, tối đa 150), `accountNumber` (bắt buộc, tối đa 50, chỉ chữ/số không dấu), `accountHolder` (bắt buộc, tối đa 150), `qrImageUrl` (bắt buộc; URL `http(s)` hoặc ảnh `data:image/(png|jpeg|webp|gif);base64,...`, tối đa 1.000.000 ký tự).
- Tạo mới nếu chưa có, ngược lại cập nhật cấu hình đang hiệu lực.
- **200 OK** – message `"Cập nhật tài khoản ngân hàng thành công"`, `data: BankPaymentConfigResponse`.
- **Lỗi**: `400 VALIDATION_ERROR` (thiếu/sai định dạng trường, `errors` theo tên trường; ví dụ `errors.qrImageUrl = "Ảnh mã QR quá lớn"`). Không có lỗi nghiệp vụ khác.

### 5.16 Thông báo (US-24, US-25, US-26, US-27)

Controller: `BillingNotificationController`, `NotificationController`, `MeNotificationController`. Kênh gửi hiện tại: thông báo trong ứng dụng (`InAppNotificationChannel`). Hộ "liên lạc được" là hộ có tài khoản cư dân đang hoạt động hoặc chủ hộ có số điện thoại; hộ khác bị ghi `SKIPPED` với lý do `MISSING_CONTACT`. Lỗi kênh gửi ghi `FAILED` với lý do `DELIVERY_CHANNEL_ERROR`.

#### 5.16.1 `POST /billing-periods/{id}/notifications/fee-notices`
- **Mục đích**: phát thông báo số tiền cần đóng của kỳ cho từng hộ (US-24).
- **Quyền**: B, K. **Body** (tùy chọn): `{ "customMessage": "..." }` (tối đa 1000).
- Chỉ gửi một lần mỗi kỳ; ưu tiên luôn `IMPORTANT`.
- **201 Created** – message `"Đã phát thông báo thu phí kỳ <mã kỳ>"`, `data: NotificationBatchResponse` (mục 6).
- **Lỗi**: `404`; `422 PERIOD_NOT_GENERATED`; `409 ALREADY_NOTIFIED` (`details: { billingPeriodId, batchId, sentAt }`); `422 NO_TARGET_HOUSEHOLDS`.

#### 5.16.2 `POST /billing-periods/{id}/notifications/debt-reminders`
- **Mục đích**: nhắc nợ các hộ chưa đóng đủ (US-25).
- **Quyền**: B, K. **Body** (tùy chọn): `{ "overdueOnly": true, "customMessage": "..." }`. `overdueOnly` mặc định `true` (chỉ hộ đã quá hạn); `false` gửi mọi hộ còn nợ.
- **201 Created** – message `"Đã gửi thông báo nhắc nợ"`, `data: NotificationBatchResponse`.
- **Lỗi**: `404`; `422 PERIOD_NOT_GENERATED`; `422 NO_OVERDUE_HOUSEHOLDS`.

#### 5.16.3 `POST /notifications/broadcast`
- **Mục đích**: gửi thông báo chung (bảo trì, cắt điện/nước, an ninh...) (US-26).
- **Quyền**: chỉ B.
- **Body** (`BroadcastNotificationRequest`):

| Trường | Kiểu | Bắt buộc | Ràng buộc |
| --- | --- | :-: | --- |
| `type` | `NotificationType` | có | chỉ `MAINTENANCE`, `UTILITY`, `SECURITY`, `GENERAL` |
| `priority` | `NotificationPriority` | không | chỉ có tác dụng với `GENERAL` (mặc định `NORMAL`); loại khác luôn `IMPORTANT` |
| `title` | string | có | tối đa 200 |
| `content` | string | có | tối đa 5000 |
| `targetType` | `NotificationTargetType` | có | |
| `householdIds` | long[] | với `SINGLE_HOUSEHOLD` (đúng 1) và `HOUSEHOLD_GROUP` (≥ 1) | hộ phải tồn tại (id không tồn tại: `400`, `errors.householdIds = "Không tìm thấy hộ gia đình có ID: [...]"`). `SINGLE_HOUSEHOLD`: hộ `INACTIVE` trả `422 HOUSEHOLD_INACTIVE`. `HOUSEHOLD_GROUP`: hộ `INACTIVE` bị **bỏ qua không báo lỗi**; chỉ khi không còn hộ nào mới trả `422 NO_TARGET_HOUSEHOLDS` |
| `floors` | int[] | với `BY_FLOOR` (≥ 1) | |

```json
{
  "type": "MAINTENANCE",
  "title": "Bảo trì thang máy tòa A",
  "content": "Thang máy số 2 tạm dừng từ 8h đến 11h ngày 20/12.",
  "targetType": "BY_FLOOR",
  "floors": [1, 2, 3]
}
```

- **201 Created** – message `"Đã gửi thông báo"`, `data: NotificationBatchResponse`.
- **Lỗi**: `400 VALIDATION_ERROR` (`type`, `householdIds`, `floors`); `422 HOUSEHOLD_INACTIVE` (chỉ `SINGLE_HOUSEHOLD`); `422 NO_TARGET_HOUSEHOLDS`.

#### 5.16.4 `GET /notifications/batches`
- **Quyền**: B, K. **Query**: `type`, `billingPeriodId`, `status` (`NotificationBatchStatus`), `page` (≥1, mặc định 1), `size` (1–100, mặc định 20).
- **200 OK** – message `"Lấy danh sách thành công"`, `data: PageResponse<NotificationBatchSummaryResponse>`, mới nhất trước (`createdAt` giảm dần, rồi `id` giảm dần).
- **Lỗi**: `400 VALIDATION_ERROR` (`errors.page`, `errors.size`; `type`/`status` sai giá trị: `"Tham số không hợp lệ"`).

#### 5.16.5 `GET /notifications/batches/{batchId}`
- **Quyền**: B, K. **200 OK** – message `"Lấy chi tiết đợt gửi thành công"`, `data: NotificationBatchResponse`. **Lỗi**: `404` (`"Không tìm thấy đợt gửi thông báo"`).

#### 5.16.6 `GET /notifications/batches/{batchId}/deliveries`
- **Quyền**: B, K. **Query**: `deliveryStatus` (`SENT`/`FAILED`/`SKIPPED`), `keyword` (tìm theo mã hộ hoặc số căn hộ, không phân biệt hoa thường), `page`, `size` (1–100).
- **200 OK** – message `"Lấy danh sách thành công"`, `data: PageResponse<NotificationDeliveryItemResponse>` (`{ id, householdId, householdCode, apartmentNo, deliveryStatus, failureReason, failureDetail, isRead, readAt, sentAt }`), sắp theo `id` tăng dần (tương đương theo mã hộ). **Lỗi**: `404` (`"Không tìm thấy đợt gửi thông báo"`); `400` (`errors.page`, `errors.size`).

#### 5.16.7 `POST /notifications/batches/{batchId}/retry`
- **Quyền**: B, K. Không body. Gửi lại cho các hộ `FAILED` của đợt.
- **200 OK** – message `"Đã gửi lại thông báo cho các hộ gửi lỗi"`, `data: NotificationBatchResponse`.
- **Lỗi**: `404`; `422 NO_TARGET_HOUSEHOLDS` (`"Đợt gửi không còn hộ nào ở trạng thái gửi lỗi"`).

#### 5.16.8 `GET /me/notifications`
- **Quyền**: C.
- **Query**: `importantOnly` (mặc định `true`: chỉ `IMPORTANT`, đáp ứng US-27 "lọc bỏ thông báo không liên quan"), `type`, `unreadOnly` (mặc định `false`), `page`, `size` (1–100).
- **200 OK** – message `"Lấy danh sách thông báo thành công"` (hoặc `"Chưa có thông báo"` khi rỗng), `data: PageResponse<ResidentNotificationResponse>` (`{ id, type, priority, title, content, amountDue, dueDate, isRead, readAt, sentAt }`), mới nhất trước.
- **Lỗi**: `422 RESIDENT_LINK_REQUIRED`.

#### 5.16.9 `GET /me/notifications/{id}`
- **Quyền**: C. **200 OK** – message `"Lấy chi tiết thông báo thành công"`, `data: ResidentNotificationResponse`. **Lỗi**: `404` (`"Không tìm thấy thông báo"`; cũng trả `404` với thông báo của hộ mình nhưng ở trạng thái `FAILED`/`SKIPPED`); `403 FORBIDDEN` (`"Bạn không có quyền xem thông báo của hộ gia đình khác"`); `422 RESIDENT_LINK_REQUIRED`.

#### 5.16.10 `PATCH /me/notifications/{id}/read`
- **Quyền**: C. **200 OK** – message `"Đã đánh dấu thông báo là đã đọc"`, `data: ResidentNotificationResponse`. **Lỗi**: như 5.16.9 (`404`, `403`, `422 RESIDENT_LINK_REQUIRED`).

#### 5.16.11 `PATCH /me/notifications/read-all`
- **Quyền**: C. **200 OK** – message `"Đã đánh dấu tất cả thông báo là đã đọc"`, `data: { "updatedCount": 4 }`.
- **Lỗi**: `422 RESIDENT_LINK_REQUIRED`.

### 5.17 Thu hộ điện, nước, internet, gửi xe (US-29)

Controller: `UtilityRateController`, `UtilityChargeController`. Service lập phí gửi xe tự động: `ParkingBillingService` (5.17.9). Các response ở module này là object động (map), tên trường được liệt kê đầy đủ dưới đây.

Phí gửi xe có hai cách đưa vào kỳ thu: nhập tay số lượng xe theo từng `PARKING_*` (5.17.4, 5.17.7), hoặc lập tự động từ số xe `ACTIVE` trong danh mục phương tiện ở mục 5.25 (5.17.9, US-28, thêm ở commit `b638120`). Hai cách dùng chung bảng `utility_charge`, cách tính tiền và cách lập khoản phải thu. Mỗi dịch vụ thu hộ phải gắn một danh mục phí riêng (5.17.2).

Quy tắc cách nhập theo dịch vụ:

| `serviceType` | `inputMode` được phép |
| --- | --- |
| `ELECTRICITY`, `WATER` | `FIXED_AMOUNT`, `METER_READING` |
| `INTERNET` | `FIXED_AMOUNT` |
| `PARKING_CAR`, `PARKING_MOTORBIKE`, `PARKING_BICYCLE` | `QUANTITY` |

#### 5.17.1 `GET /utility-rates`
- **Quyền**: B, K.
- **200 OK** – message `"Lấy cấu hình thu hộ thành công"`, `data` là mảng:

```json
[{
  "serviceType": "ELECTRICITY", "inputMode": "METER_READING",
  "feeCategoryId": 7, "feeCategoryName": "Tiền điện",
  "providerName": "EVN Hà Nội", "pricingModel": "TIERED",
  "unitPrice": null, "unitLabel": "kWh", "vatRate": 8, "isActive": true,
  "updatedAt": "2026-12-01T02:00:00Z",
  "tiers": [{ "fromUnit": 0, "toUnit": 50, "unitPrice": 1806 }, { "fromUnit": 50, "toUnit": null, "unitPrice": 2167 }]
}]
```

- **Lỗi**: chỉ các lỗi chung `401`/`403` (không có lỗi nghiệp vụ riêng).

#### 5.17.2 `PUT /utility-rates/{serviceType}`
- **Mục đích**: tạo hoặc sửa cấu hình một dịch vụ thu hộ.
- **Quyền**: chỉ B.
- **Body** (`UtilityRateRequest`):

| Trường | Kiểu | Bắt buộc | Ràng buộc |
| --- | --- | :-: | --- |
| `feeCategoryId` | long | có | khoản `MANDATORY`, cách tính `MANUAL`; chưa gắn cho dịch vụ thu hộ (`serviceType`) khác |
| `providerName` | string | không | tối đa 150 |
| `inputMode` | `UtilityInputMode` | có | theo bảng trên |
| `pricingModel` | `PricingModel` | khi `inputMode ≠ FIXED_AMOUNT` | `TIERED` chỉ với `METER_READING` |
| `unitPrice` | decimal | khi `pricingModel = FLAT` | ≥ 0 |
| `unitLabel` | string | không | tối đa 20 |
| `vatRate` | decimal | không | 0–100 (%); mặc định `0` |
| `tiers[]` | `{ fromUnit, toUnit, unitPrice }` | khi `TIERED` | ít nhất một bậc; bậc đầu `fromUnit = 0`; mỗi bậc sau bắt đầu đúng bằng `toUnit` của bậc trước; `toUnit > fromUnit` với mọi bậc trừ bậc cuối; bậc cuối `toUnit = null`; `unitPrice ≥ 0` |
| `isActive` | boolean | không | mặc định `true` |

- **200 OK** – message `"Đã lưu cấu hình thu hộ"`, `data`: cấu hình như 5.17.1.
- **Lỗi**: `404` (`"Không tìm thấy danh mục phí"`); `400` (`feeCategoryId`, `inputMode`, `pricingModel`, `unitPrice`, `tiers`; lỗi bậc giá theo khóa `tiers[i].fromUnit` (`"Bậc đầu tiên phải bắt đầu từ 0"`, `"Các bậc phải liên tục: bậc này phải bắt đầu từ <n>"`), `tiers[i].toUnit` (`"Giới hạn trên phải lớn hơn giới hạn dưới"`, `"Bậc cuối cùng không có giới hạn trên"`), `tiers[i].unitPrice` (`"Đơn giá bậc không hợp lệ"`)).
- Từ bản sửa sau commit `b638120`: danh mục phí đã gắn cho một `serviceType` khác thì bị từ chối với `400 VALIDATION_ERROR`, `errors.feeCategoryId` = `"Danh mục này đã dùng cho dịch vụ thu hộ khác, hãy chọn danh mục riêng cho từng dịch vụ"` (lưu lại chính dịch vụ đang giữ danh mục đó thì không lỗi). Lý do: khoản phải thu là duy nhất theo (hộ, danh mục phí, kỳ), hai dịch vụ chung một danh mục thì khoản lưu sau ghi đè số tiền của khoản lưu trước. Cấu hình đã lưu trước bản sửa không được kiểm tra lại hay tự chuyển đổi.

#### 5.17.3 `GET /billing-periods/{id}/utility-charges`
- **Quyền**: B, K.
- **Query**: `serviceType` (bắt buộc), `entryStatus` (`ALL` mặc định, `ENTERED`, `NOT_ENTERED`), `floor`, `keyword` (mã hộ/số căn hộ/chủ hộ), `page`, `size`.
- **200 OK** – message `"Lấy danh sách khoản thu hộ thành công"`:

```json
{
  "billingPeriodId": 5, "billingPeriodCode": "KY_2026_12", "billingPeriodStatus": "OPEN",
  "editable": true, "serviceType": "ELECTRICITY", "inputMode": "METER_READING",
  "charges": {
    "content": [{
      "chargeId": 31, "householdId": 1, "householdCode": "H001", "apartmentNo": "A101", "floor": 1,
      "headFullName": "Nguyễn Văn An", "entryStatus": "ENTERED",
      "previousIndex": 1200, "currentIndex": 1350, "suggestedPreviousIndex": 1200,
      "quantity": 150, "amount": 312000, "providerReference": "EVN-12-0001",
      "receivableId": 501, "paidAmount": 0, "locked": false, "note": null,
      "version": 0, "updatedAt": "2026-12-05T03:00:00Z"
    }],
    "page": 1, "size": 20, "totalElements": 100, "totalPages": 5
  }
}
```

- `locked = true` khi khoản thu hộ đã có thanh toán (không sửa/xóa được). `suggestedPreviousIndex` = chỉ số mới của kỳ trước.
- **Lỗi**: `404`; `400` (`serviceType`, `entryStatus`); `422 UTILITY_RATE_NOT_CONFIGURED`.

#### 5.17.4 `PUT /billing-periods/{id}/utility-charges`
- **Mục đích**: lưu hàng loạt số liệu thu hộ (tạo mới hoặc cập nhật), đồng thời tạo/cập nhật khoản phải thu tương ứng.
- **Quyền**: B, K.
- **Body** (`UtilityChargeBatchRequest`):

| Trường | Kiểu | Bắt buộc | Ghi chú |
| --- | --- | :-: | --- |
| `serviceType` | `UtilityServiceType` | có | |
| `items` | array | có | 1–500 phần tử, không trùng hộ |
| `items[].householdId` | long | có | hộ tồn tại, đang hoạt động |
| `items[].amount` | number | với `FIXED_AMOUNT` | số tiền |
| `items[].currentIndex` | number | với `METER_READING` | `currentIndex ≥ previousIndex` |
| `items[].previousIndex` | number | với `METER_READING` khi hộ nhập lần đầu | bỏ trống thì server lấy chỉ số mới của kỳ trước (`suggestedPreviousIndex`); hộ chưa có kỳ trước mà bỏ trống: `"Hộ nhập chỉ số lần đầu, vui lòng nhập chỉ số cũ"` |
| `items[].quantity` | integer | với `QUANTITY` | số xe |
| `items[].providerReference` | string | không | tối đa 100 (số thông báo của nhà cung cấp) |
| `items[].note` | string | **bắt buộc** khi `previousIndex` gửi lên khác `suggestedPreviousIndex`; còn lại không | tối đa 500; thiếu thì lỗi `errors["items[i].note"] = "Chỉ số cũ khác chỉ số kỳ trước (<n>), vui lòng ghi chú lý do"` |
| `items[].expectedVersion` | long | khi sửa bản ghi đã có | khóa lạc quan; thiếu thì `errors["items[i].expectedVersion"]` |

- Thành tiền: `FIXED_AMOUNT` = `amount` (làm tròn về đồng), **không cộng VAT** (`vatAmount = 0`); `METER_READING` và `QUANTITY` = tiền trước thuế (đơn giá phẳng hoặc bậc thang) + VAT theo `vatRate`.
- **200 OK** – message `"Đã lưu <n> khoản thu hộ và cập nhật phần thu của hộ trong kỳ <billingPeriodCode>"`, `data: { billingPeriodId, billingPeriodCode, serviceType, savedCount, items: [{ chargeId, householdId, householdCode, amount, receivableId, receivableAction, version }] }`.
- **Lỗi**: `400 VALIDATION_ERROR` (lỗi theo từng dòng, ví dụ `errors["items[0].currentIndex"]`); `404`; `422 HOUSEHOLD_INACTIVE`; `422 PERIOD_NOT_OPEN`; `422 PERIOD_CLOSED`; `422 UTILITY_RATE_NOT_CONFIGURED`; `409 VERSION_CONFLICT` (`details: { chargeId, currentVersion, expectedVersion }`); `409 UTILITY_CHARGE_LOCKED`.

#### 5.17.5 `DELETE /billing-periods/{id}/utility-charges/{chargeId}`
- **Quyền**: B, K. Xóa khoản thu hộ chưa có thanh toán (kèm khoản phải thu liên quan).
- **204 No Content**. **Lỗi**: `404` (`"Không tìm thấy khoản thu hộ"`); `409 UTILITY_CHARGE_LOCKED`; `422 PERIOD_CLOSED`/`PERIOD_NOT_OPEN`.

#### 5.17.6 `GET /billing-periods/{id}/utility-charges/import-template`
- **Quyền**: B, K. **Query**: `serviceType` (bắt buộc).
- **200 OK** – file XLSX `MauNhap_<serviceType>_<mã kỳ>.xlsx`, cột: `householdCode`, `apartmentNo`, `headFullName`, cột nhập liệu (`amount` | `previousIndex`, `currentIndex` | `quantity`), `providerReference`, `note`; điền sẵn danh sách hộ.
- **Lỗi**: `404` (`"Không tìm thấy kỳ thu"`); `400` (`errors.serviceType`); `422 UTILITY_RATE_NOT_CONFIGURED`.

#### 5.17.7 `POST /billing-periods/{id}/utility-charges/import`
- **Quyền**: B, K. **Content-Type**: `multipart/form-data`.
- **Tham số**: part `file` (bắt buộc, `.xlsx`, tối đa 5 MB); query `serviceType` (bắt buộc), `dryRun` (mặc định `false`: `true` chỉ kiểm tra).
- Dòng hợp lệ được lưu, dòng lỗi được báo lại (không phải "tất cả hoặc không").
- Import **không** kiểm tra khóa lạc quan (`expectedVersion`): dòng của hộ đã có số liệu sẽ ghi đè bản ghi hiện có (nếu khoản phải thu tương ứng đã có thanh toán và số tiền mới khác số cũ thì dòng đó được đưa vào `errors` của kết quả với thông điệp của lỗi khóa thu hộ và `field = null`; khi `dryRun = true` bước này không chạy nên không phát hiện).
- **200 OK** – message `"Import hoàn tất: <x> dòng thành công, <y> dòng lỗi"` (hoặc `"Kiểm tra file hoàn tất: ..."`), `data: { dryRun, serviceType, totalRows, successCount, failedCount, errors: [{ rowNumber, householdCode, field, message }] }`. Với lỗi nghiệp vụ của dòng (ví dụ khoản đã có thanh toán), `field = null`.
- **Lỗi**: `404` (`"Không tìm thấy kỳ thu"`); `400 VALIDATION_ERROR` với `errors.file` (`"Vui lòng chọn file Excel (.xlsx)"`, `"Chỉ hỗ trợ file Excel định dạng .xlsx"`, `"File không có dòng tiêu đề"`, `"File thiếu cột ..."`, `"Không đọc được file Excel, vui lòng dùng file mẫu của hệ thống"`); file vượt `spring.servlet.multipart.max-file-size` (5MB) bị Spring chặn trước khi vào service: message `"File tải lên vượt quá dung lượng cho phép"`, `errors.file = "Dung lượng file tối đa 5MB"` (thông điệp `"Dung lượng file tối đa 5 MB"` trong service thực tế khó xảy ra); `422 UTILITY_RATE_NOT_CONFIGURED`; `422 PERIOD_NOT_OPEN`/`PERIOD_CLOSED`.

#### 5.17.8 `GET /billing-periods/{id}/utility-charges/summary`
- **Quyền**: B, K.
- **200 OK** – message `"Lấy tổng hợp thu hộ thành công"`, `data: { billingPeriodId, billingPeriodCode, billingPeriodStatus, totalActiveHouseholds, services: [{ serviceType, providerName, enteredCount, notEnteredCount, totalAmount, totalPaid, totalOutstanding }] }`. `services` chỉ gồm dịch vụ đang bật (`isActive = true`); số liệu chỉ tính hộ `ACTIVE`.
- **Lỗi**: `404` (`"Không tìm thấy kỳ thu"`).

#### 5.17.9 `POST /billing-periods/{id}/utility-charges/parking/generate`
- **Mục đích** (US-28, thêm ở commit `b638120`): lập khoản thu hộ gửi xe của kỳ từ danh sách xe đang gửi (`ACTIVE`, mục 5.25), không phải nhập tay số lượng xe.
- **Quyền**: B, K. Không có body, không có query.
- Với từng loại xe (`MOTORBIKE`, `CAR`, `BICYCLE`), server lấy cấu hình dịch vụ `PARKING_<vehicleType>`. Dịch vụ chưa cấu hình, đang tắt, không ở cách nhập `QUANTITY` hoặc chưa có đơn giá thì bị bỏ qua và ghi vào `skippedServiceTypes`. Với dịch vụ còn lại, server đếm số xe `ACTIVE` của từng hộ `ACTIVE` rồi lưu một khoản thu hộ có `quantity` = số xe và `note = "Tự động từ danh sách xe đăng ký gửi"`; thành tiền và khoản phải thu được tính như dòng `QUANTITY` ở 5.17.4 (đơn giá × số xe + VAT).
- Gọi lại nhiều lần cho cùng một kỳ không sinh trùng. Với mỗi cặp (hộ, loại xe):

| Tình trạng khoản thu hộ của kỳ | Xử lý | Đếm vào |
| --- | --- | --- |
| Chưa có | Tạo mới | `createdCount` |
| Đã có, `quantity` bằng số xe `ACTIVE` | Giữ nguyên | `unchangedCount` |
| Đã có, `quantity` khác số xe, khoản phải thu đã có tiền nộp | Không sửa | `skippedPaidCount` |
| Đã có, `quantity` khác số xe, chưa có tiền nộp | Cập nhật theo số xe (không kiểm tra `expectedVersion`, ghi đè cả số đã nhập tay) | `updatedCount` |

- Chỉ xét các hộ đang có xe `ACTIVE` của loại đó. Hộ không còn xe `ACTIVE` nào của một loại thì khoản thu hộ đã lập trước đó **không** bị xóa hay đưa về 0; muốn bỏ phải xóa bằng 5.17.5.
- Khoản phải thu là duy nhất theo (hộ, danh mục phí, kỳ) và nhận đúng số tiền của khoản thu hộ vừa lưu, nên mỗi dịch vụ `PARKING_*` phải gắn một danh mục phí riêng. Từ bản sửa sau commit `b638120`, 5.17.2 từ chối danh mục phí đã gắn cho dịch vụ thu hộ khác nên không còn cấu hình được hai loại xe chung một danh mục; riêng cấu hình chung danh mục đã lưu trước bản sửa (nếu có) vẫn còn hiệu lực, khi đó khoản phải thu chỉ giữ số tiền của loại được lưu sau, cần sửa lại ở 5.17.2.
- Toàn bộ chạy trong một transaction: có lỗi thì không khoản nào được lưu.
- **200 OK** – message `"Đã lập phí gửi xe kỳ <billingPeriodCode>: thêm <a>, cập nhật <b>, giữ nguyên <c>, bỏ qua <d> khoản đã có tiền nộp"`:

```json
{
  "billingPeriodId": 5, "billingPeriodCode": "KY_2026_12",
  "createdCount": 1, "updatedCount": 0, "unchangedCount": 0, "skippedPaidCount": 0,
  "failedCount": 0,
  "skippedServiceTypes": ["PARKING_CAR", "PARKING_BICYCLE"],
  "totalAmount": 70000
}
```

- `failedCount` (thêm ở bản sửa sau commit `b638120`): số dòng bị bỏ qua vì lỗi nghiệp vụ. Endpoint này luôn trả `0` vì gặp lỗi là trả lỗi và không lưu gì; chỉ lượt chạy của tác vụ đầu tháng (5.10) mới có thể khác 0, và giá trị đó chỉ ghi ra log. Message không nêu `failedCount`.
- `totalAmount` = tổng `amount` của các khoản vừa tạo và vừa cập nhật trong lần gọi này (không gồm khoản giữ nguyên và khoản bỏ qua). Khi không loại xe nào có đơn giá hoặc không hộ nào có xe `ACTIVE`, endpoint vẫn trả `200` với các số đếm bằng 0.
- **Lỗi**: `404` (`"Không tìm thấy kỳ thu"`); `422 PERIOD_NOT_OPEN`/`PERIOD_CLOSED` (kiểm tra trước, kể cả khi chưa loại xe nào có đơn giá; `details` như các endpoint khác của module); `409 UTILITY_CHARGE_LOCKED` (hiếm: hộ chưa có khoản thu hộ của loại xe nhưng khoản phải thu cùng danh mục phí trong kỳ đã có tiền nộp với số tiền khác).

### 5.18 Góp ý và đánh giá dịch vụ (US-33)

Controller: `MeFeedbackController` (người gửi), `FeedbackController` (Ban quản trị). Vòng đời trạng thái:

| Từ | Được chuyển sang |
| --- | --- |
| `NEW` | `IN_PROGRESS`, `RESOLVED`, `REJECTED` |
| `IN_PROGRESS` | `RESOLVED`, `REJECTED` |
| `RESOLVED` | `IN_PROGRESS` (mở lại) |
| `REJECTED` | `IN_PROGRESS` (mở lại) |

Đối tượng `FeedbackDetail` (response của các endpoint xem/sửa một góp ý):

```json
{
  "id": 12, "code": "GY-202612-0012", "feedbackType": "COMPLAINT", "category": "ELEVATOR",
  "rating": null, "title": "Thang máy kêu to", "content": "Thang máy số 2 phát tiếng ồn...",
  "attachmentUrls": ["https://.../anh1.jpg"],
  "sender": { "userId": 9, "fullName": "Nguyễn Văn An", "role": "RESIDENT",
              "household": { "id": 1, "householdCode": "H001", "apartmentNo": "A101" } },
  "status": "IN_PROGRESS",
  "responses": [{ "id": 3, "content": "Đã báo đơn vị bảo trì", "responderName": "Ban quản trị", "createdAt": "2026-12-10T03:00:00Z" }],
  "resolvedAt": null, "createdAt": "2026-12-09T02:00:00Z"
}
```

Phía cư dân chỉ thấy phản hồi công khai và tên người phản hồi luôn là `"Ban quản trị"`; phía Ban quản trị thấy thêm ghi chú nội bộ (`isInternal`).

#### 5.18.1 `POST /me/feedbacks`
- **Quyền**: C (Ban quản trị chưa gửi được; xem R-04 trong `API_CONTRACT_DIFF_REPORT.md`).
- **Body** (`CreateFeedbackRequest`):

| Trường | Kiểu | Bắt buộc | Ràng buộc |
| --- | --- | :-: | --- |
| `feedbackType` | `FeedbackType` | có | |
| `category` | `ServiceCategory` | có | |
| `rating` | int | khi `SERVICE_RATING` | 1–5 |
| `title` | string | không | tối đa 200; bỏ trống thì server lấy 80 ký tự đầu của `content` (đã trim) làm tiêu đề |
| `content` | string | có | tối đa 5000 |
| `attachmentUrls` | string[] | không | tối đa 5 URL `http(s)`, mỗi URL ≤ 500 ký tự |

- Người gửi, hộ, vai trò lấy từ tài khoản đăng nhập. Tối đa `bluemoon.feedback.limit-per-day` (mặc định 10) góp ý/ngày/tài khoản.
- **201 Created** – message `"Gửi góp ý thành công"`, `data: FeedbackDetail`.
- **Lỗi**: `400` (`rating`, `attachmentUrls`); `429 FEEDBACK_LIMIT_EXCEEDED` (`details.limitPerDay`); `422 RESIDENT_LINK_REQUIRED`.

#### 5.18.2 `GET /me/feedbacks`
- **Quyền**: C. **Query**: `status`, `feedbackType`, `category`, `page`, `size`.
- **200 OK** – message `"Lấy danh sách góp ý của bạn thành công"`, `data: PageResponse` mỗi phần tử `{ id, code, feedbackType, category, rating, title, status, responseCount, hasUnreadResponse, createdAt }`, mới nhất trước. `page/size` sai được tự chuẩn hóa (mục 1.4).
- **Lỗi**: `400 VALIDATION_ERROR` (`status`/`feedbackType`/`category` sai giá trị: `"Tham số không hợp lệ"`).

#### 5.18.3 `GET /me/feedbacks/{id}`
- **Quyền**: C. Mở góp ý của mình, đồng thời đánh dấu đã đọc các phản hồi.
- **200 OK** – message `"Lấy chi tiết góp ý thành công"`, `data: FeedbackDetail`. **Lỗi**: `404`; `403 FORBIDDEN` (`"Bạn không có quyền xem góp ý này"`).

#### 5.18.4 `GET /feedbacks`
- **Quyền**: B.
- **Query**: `status`, `feedbackType`, `category`, `senderRole` (`RESIDENT`/`BQT`/`ACCOUNTANT`), `rating` (đúng bằng), `maxRating` (≤), `fromDate`, `toDate`, `keyword` (mã, tiêu đề, nội dung, người gửi, mã hộ, số căn hộ), `page`, `size`.
- **200 OK** – message `"Lấy danh sách góp ý thành công"`, `data: PageResponse` mỗi phần tử `{ id, code, feedbackType, category, rating, title, contentPreview, sender, status, responseCount, createdAt }`; `contentPreview` = 120 ký tự đầu của nội dung, nội dung dài hơn thì thêm `"..."` (tối đa 123 ký tự).
- **Lỗi**: `400` (`errors.fromDate = "Ngày bắt đầu phải nhỏ hơn hoặc bằng ngày kết thúc"`).

#### 5.18.5 `GET /feedbacks/statistics`
- **Quyền**: B. **Query**: `fromDate`, `toDate` (khoảng tối đa 366 ngày). Mặc định `toDate` = hôm nay, `fromDate` = `toDate` − 29 ngày (30 ngày gần nhất).
- **200 OK** – message `"Lấy thống kê góp ý thành công"`, `data: { fromDate, toDate, totalFeedbacks, ratedCount, averageRating, ratingDistribution: { "1": n, ..., "5": n }, byStatus: { NEW: n, ... }, byType: { SUGGESTION: n, ... }, byCategory: [{ category, count, ratedCount, averageRating }], averageResolutionHours }`.
- **Lỗi**: `400` (`errors.fromDate = "Ngày bắt đầu phải nhỏ hơn hoặc bằng ngày kết thúc"`; `errors.toDate = "Khoảng thời gian tối đa 366 ngày"`).

#### 5.18.6 `GET /feedbacks/{id}`
- **Quyền**: B. **200 OK** – message `"Lấy chi tiết góp ý thành công"`, `data: FeedbackDetail` (có ghi chú nội bộ). **Lỗi**: `404`.

#### 5.18.7 `POST /feedbacks/{id}/responses`
- **Quyền**: B.
- **Body** (`FeedbackRespondRequest`): `content` (bắt buộc, tối đa 5000), `isInternal` (mặc định `false`; `true` = ghi chú nội bộ), `newStatus` (tùy chọn, đổi trạng thái cùng lúc).
- Phản hồi công khai hoặc đổi trạng thái sẽ gửi thông báo trong ứng dụng cho người gửi.
- **201 Created** – message `"Đã gửi phản hồi"`, `data: FeedbackDetail`.
- **Lỗi**: `404`; `422 INVALID_STATUS_TRANSITION` (`details: { from, to }`).

#### 5.18.8 `PATCH /feedbacks/{id}/status`
- **Quyền**: B. **Body** (`FeedbackStatusRequest`): `status` (bắt buộc), `reason` (bắt buộc khi `REJECTED`, tối đa 5000; được lưu thành phản hồi công khai).
- **200 OK** – message `"Đã cập nhật trạng thái góp ý"`, `data: FeedbackDetail`.
- **Lỗi**: `404`; `400` (`errors.reason = "Vui lòng nhập lý do từ chối"`); `422 INVALID_STATUS_TRANSITION`.

### 5.19 Tổng quan và thống kê thu phí (US-34)

Controller: `DashboardController`. Quyền: B, K.

#### 5.19.1 `GET /dashboard/fee-overview`
- **Query** (chọn một trong hai cách): `billingPeriodId`, hoặc `year` (+ `month` 1–12). Không truyền gì: kỳ thu gần nhất đã bắt đầu.
- **200 OK** – message `"Lấy tổng quan tình hình thu phí thành công"` (hoặc `"Chưa có dữ liệu thu trong phạm vi đã chọn"` khi `hasData = false`):

```json
{
  "asOfDate": "2026-12-18",
  "scope": { "type": "PERIOD", "label": "Kỳ thu tháng 12/2026", "fromDate": "2026-12-01", "toDate": "2026-12-31", "billingPeriods": [{ "id": 5, "code": "KY_2026_12", "name": "Kỳ thu tháng 12/2026", "dueDate": "2026-12-10", "status": "OPEN" }] },
  "hasData": true,
  "kpi": { "totalHouseholds": 100, "paidHouseholdsCount": 60, "partiallyPaidHouseholdsCount": 10, "unpaidHouseholdsCount": 30, "overdueHouseholdsCount": 25, "totalAmountDue": 85000000, "totalAmountPaid": 60000000, "totalOutstandingAmount": 25000000, "completionRate": 70.59, "householdCompletionRate": 60.0 },
  "comparisonWithPrevious": { "label": "Kỳ thu tháng 11/2026", "completionRate": 80.0, "completionRateChange": -9.41 },
  "byFeeCategory": [{ "feeCategoryId": 2, "feeCategoryName": "Phí quản lý", "isCollectionOnBehalf": false, "totalDue": 52850000, "totalPaid": 40000000, "outstanding": 12850000, "completionRate": 75.69 }],
  "collectionsThisMonth": { "month": "2026-12", "totalCollected": 60000000, "receiptCount": 70, "byPaymentMethod": [{ "paymentMethod": "CASH", "amount": 60000000, "receiptCount": 70 }] },
  "debtAging": { "totalOutstanding": 25000000, "buckets": [{ "bucket": "NOT_DUE", "amount": 0, "householdCount": 0 }, { "bucket": "DAYS_1_30", "amount": 25000000, "householdCount": 25 }] }
}
```

- `scope.type` = `PERIOD`, `MONTH` hoặc `YEAR`. `debtAging.buckets` luôn có đủ 5 nhóm: `NOT_DUE`, `DAYS_1_30`, `DAYS_31_60`, `DAYS_61_90`, `OVER_90`.
- `kpi` **không** có `receivableCount` (server dùng nội bộ để tính `hasData` rồi bỏ đi).
- `comparisonWithPrevious` là `null` khi `hasData = false`, khi không có phạm vi liền trước, hoặc phạm vi liền trước không có khoản phải thu.
- **Lỗi**: `400` (`"Phạm vi thống kê không hợp lệ"`: `errors.year` `"Chỉ chọn một trong hai: kỳ thu hoặc tháng/năm"`, `"Vui lòng chọn năm khi thống kê theo tháng"`, `"Năm không hợp lệ"` (2000–2100); `errors.month`); `404` (kỳ thu).

#### 5.19.2 `GET /dashboard/fee-statistics`
- **Query**: `granularity` (bắt buộc, `MONTH` hoặc `YEAR`; thiếu → `400` với `errors.granularity` = `"Vui lòng chọn thống kê theo tháng hoặc năm"`), `year` (khi `MONTH`, mặc định năm hiện tại), `fromYear`, `toYear` (khi `YEAR`, tối đa 10 năm; mặc định `toYear` = năm hiện tại, `fromYear` = `toYear` − 4, tức 5 năm gần nhất).
- **200 OK** – message `"Lấy thống kê thu phí theo tháng thành công"` / `"... theo năm thành công"`, `data: { granularity, asOfDate, items: [{ label, year, month, periodCount, totalAmountDue, totalAmountPaid, totalOutstandingAmount, completionRate }], totals: { totalAmountDue, totalAmountPaid, totalOutstandingAmount, completionRate } }` (`month` chỉ có khi `MONTH`). Theo tháng luôn trả đủ 12 điểm (tháng không có dữ liệu = 0).
- **Lỗi**: `400` (`granularity`; `year` `"Năm không hợp lệ"` (2000–2100); khi `YEAR`: message `"Khoảng năm không hợp lệ"`, `errors.fromYear` `"Năm bắt đầu phải nhỏ hơn hoặc bằng năm kết thúc"` / `"Năm không hợp lệ"`, `errors.toYear` `"Khoảng thống kê tối đa 10 năm"`).

#### 5.19.3 `GET /dashboard/top-debtors`
- **Query**: `limit` (1–50, mặc định 10).
- **200 OK** – message `"Lấy danh sách hộ nợ nhiều nhất thành công"`, `data: [{ householdId, householdCode, apartmentNo, headFullName, phone, totalOutstanding, overduePeriodsCount, oldestDueDate, maxOverdueDays }]` (`maxOverdueDays` = số ngày từ `oldestDueDate` đến hôm nay, tối thiểu 0), nợ nhiều nhất trước.
- **Lỗi**: `400` (`errors.limit = "Số lượng phải từ 1 đến 50"`).

### 5.20 Báo cáo thu phí (US-35)

Controller: `FeeReportController`. Quyền: B, K.

Tham số chung:

| Tham số | Kiểu | Ghi chú |
| --- | --- | --- |
| `reportType` | `FeeReportType` | mặc định `FEE_SUMMARY` |
| `fromDate`, `toDate` | date | bắt buộc trừ `DEBT_LIST`; `fromDate ≤ toDate`; khoảng ≤ 366 ngày |
| `asOfDate` | date | chỉ `DEBT_LIST`; mặc định hôm nay; không ở tương lai |
| `feeCategoryId` | long | lọc khoản thu |
| `paymentStatus` | string | `ALL` (mặc định), `PAID`, `PARTIALLY_PAID`, `UNPAID`, `OVERDUE` |
| `paymentMethod` | string | `CASH`, `TRANSFER` |
| `floor` | int | lọc theo tầng |

| `reportType` | Nội dung `rows` | `summary` chính |
| --- | --- | --- |
| `FEE_SUMMARY` | mỗi khoản thu: `feeCategoryId, feeCategoryName, feeKind, householdCount, totalDue, totalPaid, outstanding, completionRate` (khoản `VOLUNTARY` chỉ có `totalPaid`; `totalDue`, `outstanding`, `completionRate` = `null` và không cộng vào tổng) | `billingPeriods[{ id, code, name }]`, `totalHouseholds`, tổng phải thu/đã thu (`byMonth` nằm ở `data.byMonth`, **không** trong `summary`) |
| `HOUSEHOLD_DETAIL` | mỗi hộ: `householdId, householdCode, apartmentNo, floor, headFullName, phone, totalDue, totalPaid, outstanding, status, isOverdue, lastPaymentDate, items[]` | số hộ đã nộp/nộp một phần/chưa nộp |
| `RECEIPT_LIST` | mỗi phiếu thu: `receiptId, receiptCode, paymentDate, householdCode, apartmentNo, payerHeadName, totalAmount, paymentMethod, collectorName, note` | `totalCollected`, `receiptCount`, `byPaymentMethod` |
| `DEBT_LIST` | mỗi hộ nợ: `householdId, householdCode, apartmentNo, floor, headFullName, phone, totalOutstanding, overduePeriodsCount, oldestDueDate, maxOverdueDays, periods[{ billingPeriodCode, outstanding }]` | `asOfDate`, `debtorHouseholdsCount`, `totalOutstanding`, `buckets` |

#### 5.20.1 `GET /reports/fee-collection`
- **Query**: tham số chung + `page`, `size` (phân trang `rows`).
- **200 OK** – message `"Lập báo cáo thu phí thành công"` (hoặc `"Không có dữ liệu thu phí trong khoảng thời gian đã chọn"`), `data: { reportType, title, generatedAt, generatedBy, filters, summary, byMonth, reconciliation: { ..., matched: true }, empty, rows: PageResponse }` (`byMonth: [{ label: "12/2026", totalAmountDue, totalAmountPaid, ... }]` chỉ có với `FEE_SUMMARY`; `empty = true` khi không có dòng nào).
- Mỗi báo cáo tự đối soát với giao dịch gốc (`reconciliation`); lệch số liệu trả `500 REPORT_RECONCILIATION_FAILED`.
- **Lỗi**: `400 VALIDATION_ERROR` (`"Vui lòng chọn khoảng thời gian báo cáo"`, `"Khoảng thời gian không hợp lệ, vui lòng chọn lại"`; `errors.fromDate`, `toDate`, `asOfDate`, `paymentStatus`, `paymentMethod`); `500 REPORT_RECONCILIATION_FAILED`.

#### 5.20.2 `GET /reports/fee-collection/export`
- **Query**: tham số chung + `format` (bắt buộc, `XLSX` hoặc `PDF`).
- **200 OK** – file (mục 1.6) kèm `X-Export-Id`.
- **Lỗi**: như 5.20.1; `400` (`errors.format = "Định dạng xuất phải là XLSX hoặc PDF"`); `422 REPORT_TOO_LARGE`.

### 5.21 Thống kê đóng góp và biên bản giao nhận (US-36)

Controller: `DonationStatisticsController`, `DonationHandoverController`. Một đợt "đã kết thúc" khi `status = CLOSED` hoặc hôm nay đã qua `endDate`.

#### 5.21.1 `GET /donation-campaigns/{id}/statistics`
- **Quyền**: B, K. **Query**: `topLimit` (1–50, mặc định 10).
- **200 OK** – message `"Lấy thống kê đợt vận động thành công"`, `data` (một object phẳng):

```json
{
  "campaignId": 3, "code": "UNG_HO_LU_2026", "title": "Ủng hộ đồng bào lũ lụt", "status": "CLOSED", "ended": true,
  "startDate": "2026-10-01", "endDate": "2026-10-31", "targetAmount": 100000000, "totalCollected": 85000000,
  "completionRate": 85.0, "donationCount": 120, "householdDonorCount": 90, "externalDonationCount": 5,
  "totalActiveHouseholds": 100, "householdParticipationRate": 90.0, "averageAmountPerDonation": 708333,
  "maxDonation": 5000000, "minDonation": 50000, "totalHandedOver": 0, "availableToHandover": 85000000,
  "canExportHandover": true, "canExportDraft": true, "warning": null,
  "byFloor": [{ "floor": 1, "totalHouseholds": 10, "donatedHouseholds": 9, "amount": 9000000 }],
  "byDate": [{ "date": "2026-10-05", "donationCount": 12, "amount": 6000000 }],
  "topDonors": [{ "donorName": "Nguyễn Văn An", "householdCode": "H001", "apartmentNo": "A101", "totalAmount": 5000000, "donationCount": 2 }]
}
```

- `warning` có nội dung khi đợt đã có tiền nhưng chưa kết thúc; `canExportHandover = ended && totalCollected > 0`.
- Khoản của người đóng góp bên ngoài (không gắn hộ) được gom vào một dòng `byFloor` riêng có `floor: null` (`totalHouseholds = 0`, `donatedHouseholds = 0`), để tổng `byFloor[].amount` bằng `totalCollected`. Khi đó `topDonors[].householdCode`/`apartmentNo` cũng là `null`.
- **Lỗi**: `404`; `400` (`errors.topLimit`).

#### 5.21.2 `GET /donation-campaigns/{id}/statistics/export`
- **Quyền**: B, K. **Query**: `format` (bắt buộc, `XLSX` hoặc `PDF`).
- **200 OK** – file thống kê. **Lỗi**: `404`; `400` (`errors.format`); `422 REPORT_TOO_LARGE`.

#### 5.21.3 `GET /donation-campaigns/{id}/handover-draft/export`
- **Quyền**: chỉ B. **Query**: `format` (bắt buộc, `PDF` hoặc `DOCX`).
- **200 OK** – file biên bản **nháp**, header `X-Document-Status: DRAFT` (dùng được cả khi đợt chưa kết thúc).
- **Lỗi**: `404`; `400` (`errors.format`); `422 NO_DONATIONS`; `422 REPORT_TOO_LARGE` (phụ lục liệt kê từng khoản đóng góp, vượt giới hạn dòng xuất file).

#### 5.21.4 `POST /donation-campaigns/{id}/handovers`
- **Mục đích**: lập biên bản giao nhận tiền ủng hộ chính thức.
- **Quyền**: chỉ B.
- **Body** (`CreateDonationHandoverRequest`):

| Trường | Kiểu | Bắt buộc | Ràng buộc |
| --- | --- | :-: | --- |
| `handoverDate` | date | có | không ở tương lai, không trước ngày bắt đầu đợt |
| `amount` | decimal | có | > 0, ≤ số tiền còn lại chưa giao |
| `location` | string | có | tối đa 255 |
| `delivererRepresentative`, `delivererPosition` | string | có | tối đa 150 / 100 |
| `receiverOrganization` | string | có | tối đa 255 |
| `receiverRepresentative`, `receiverPosition` | string | có | tối đa 150 / 100 |
| `receiverPhone` | string | không | tối đa 20 |
| `witnesses[]` | `{ fullName, position }` | không | tối đa 5 người; mỗi người: `fullName` bắt buộc, tối đa 150 (`"Vui lòng nhập họ tên người chứng kiến"`), `position` bắt buộc, tối đa 100 (`"Vui lòng nhập chức vụ người chứng kiến"`); lỗi trả theo khóa dạng `witnesses[0].fullName` |
| `note` | string | không | tối đa 500 |

- **201 Created** – message `"Lập biên bản giao nhận thành công"`, `data: Handover` (xem 5.21.6).
- **Lỗi**: `404`; `400` (`handoverDate`, `amount`); `422 CAMPAIGN_NOT_ENDED` (`details: { campaignId, status, endDate, draftAvailable: true }`); `422 NO_DONATIONS`; `422 HANDOVER_AMOUNT_EXCEEDED` (`details: { totalCollected, totalHandedOver, availableAmount, requestedAmount }`).

#### 5.21.5 `GET /donation-campaigns/{id}/handovers`
- **Quyền**: B, K. **Query**: `status` (`ALL` mặc định, `ACTIVE`, `CANCELLED`).
- **200 OK** – message `"Lấy danh sách biên bản giao nhận thành công"`, `data: [{ id, code, handoverDate, amount, receiverOrganization, status, createdByName, createdAt }]`.
- **Lỗi**: `404`; `400` (`errors.status`).

#### 5.21.6 `GET /donation-handovers/{handoverId}`
- **Quyền**: B, K.
- **200 OK** – message `"Lấy chi tiết biên bản giao nhận thành công"`, `data`: `{ id, code, campaignId, campaignCode, campaignTitle, handoverDate, amount, amountInWords, location, deliverer: { representative, position }, receiver: { organization, representative, position, phone }, witnesses[], statsSnapshot: { totalCollected, donationCount, householdDonorCount, totalHandedOverBefore, remainingAfterHandover }, note, status, createdByName, createdAt, cancelReason, cancelledByName, cancelledAt }` (3 trường hủy chỉ có khi `CANCELLED`).
- **Lỗi**: `404` (`"Không tìm thấy biên bản giao nhận"`).

#### 5.21.7 `PATCH /donation-handovers/{handoverId}/cancel`
- **Quyền**: chỉ B. **Body**: `{ "reason": "Lập nhầm số tiền" }` (bắt buộc, tối đa 500).
- **200 OK** – message `"Đã hủy biên bản giao nhận"`, `data: Handover`.
- **Lỗi**: `404`; `422 INVALID_STATUS_TRANSITION` (`"Chỉ có thể hủy biên bản đang có hiệu lực"`).

#### 5.21.8 `GET /donation-handovers/{handoverId}/export`
- **Quyền**: B, K. **Query**: `format` (bắt buộc, `PDF` hoặc `DOCX`).
- **200 OK** – file biên bản, header `X-Document-Status: OFFICIAL`; biên bản đã hủy có watermark "ĐÃ HỦY".
- **Lỗi**: `404`; `400` (`errors.format`); `422 REPORT_TOO_LARGE`.

### 5.22 Báo cáo dân cư cho cơ quan chức năng (US-37)

Controller: `AuthorityReportController`. Quyền: `AUTHORITY`, `BQT` (chỉ đọc).

Tham số phạm vi dùng chung (residence, movements, fire-safety và bản export):

| Tham số | Kiểu | Ghi chú |
| --- | --- | --- |
| `asOfDate` | date | mặc định hôm nay; không ở tương lai (không dùng cho movements) |
| `householdId` | long | lọc một hộ |
| `floor` | int | lọc một tầng |
| `detailLevel` | `ReportDetailLevel` | `SUMMARY` (mặc định, chỉ số liệu tổng hợp) hoặc `PERSONAL` (kèm thông tin cá nhân) |
| `purpose` | string | bắt buộc khi `PERSONAL`, 5–255 ký tự |
| `requestReference` | string | số văn bản yêu cầu; bắt buộc khi `PERSONAL` nếu người gọi **không** có vai trò `AUTHORITY`; tối đa 100 |

Mọi lần xem/xuất ở mức `PERSONAL` đều được ghi nhật ký (`report_access_log`); id trả về ở `accessLogId` hoặc header `X-Export-Id`.

Khuôn response xem báo cáo: `data: { reportTitle, asOfDate, detailLevel, ..., summary: {...}, accessLogId, rows: PageResponse }`.

#### 5.22.1 `GET /authority/reports/dashboard`
- **Query**: `granularity` (`MONTH` mặc định hoặc `QUARTER`).
- **200 OK** – message `"Lấy tổng quan cư trú thành công"`, `data: { generatedAt, asOfDate, totalResidents, totalHouseholds, byResidencyStatus: { RESIDING: n, ... }, granularity, trend: [{ label, fromDate, toDate, newResidents, movedOut, statusChanges }], recentMovements: [{ movementId, movementType, effectiveDate, recordedAt, residentId, fullName, householdId, householdCode, apartmentNo }] }` (8 biến động gần nhất).
- **Lỗi**: `400` (`errors.granularity = "Chỉ hỗ trợ thống kê theo tháng hoặc quý"`).

#### 5.22.2 `GET /authority/reports/residence`
- **Mục đích**: số người cư trú và tình trạng cư trú theo hộ hoặc theo tầng.
- **Query**: phạm vi chung + `groupBy` (`HOUSEHOLD` mặc định, `FLOOR`), `residencyStatus` (lọc trạng thái, không phân biệt hoa thường: `RESIDING`, `TEMPORARY_RESIDENCE`, `TEMPORARILY_ABSENT`, `ALL` hoặc bỏ trống = tất cả; chấp nhận thêm bí danh `TEMPORARY_RESIDENT` = `TEMPORARY_RESIDENCE`; giá trị khác → `400` với `errors.residencyStatus = "Tình trạng cư trú không hợp lệ"`), `page`, `size`.
- **200 OK** – message `"Lấy báo cáo cư trú thành công"` (hoặc `"Không có dữ liệu cư trú"`), `data: { reportTitle, asOfDate, groupBy, detailLevel, summary: { totalHouseholds, totalResidents, byResidencyStatus }, accessLogId, rows }`. Dạng dòng:
  - `SUMMARY` + `HOUSEHOLD`: `{ householdId, householdCode, apartmentNo, floor, totalResidents, residingCount, temporaryResidentCount, temporarilyAbsentCount }`.
  - `SUMMARY` + `FLOOR`: `{ floor, householdCount, totalResidents, residingCount, temporaryResidentCount, temporarilyAbsentCount }`.
  - `PERSONAL`: mỗi người một dòng `{ residentId, householdCode, apartmentNo, floor, fullName, dateOfBirth, gender, identityNumber, relationshipToHead, isHead, residencyStatus, statusFrom, statusUntil, moveInDate }`.
- **Lỗi**: `400` (`asOfDate` `"Ngày báo cáo không được ở tương lai"`; `purpose` `"Vui lòng nhập mục đích sử dụng dữ liệu"` / `"Mục đích sử dụng dữ liệu phải từ 5 đến 255 ký tự"`; `requestReference` `"Vui lòng nhập số văn bản yêu cầu của cơ quan có thẩm quyền"` / `"Số văn bản yêu cầu tối đa 100 ký tự"`; `residencyStatus`); `404` (`"Không có dữ liệu cư trú cho hộ/tầng đã chọn"` khi `householdId` không tồn tại hoặc `floor` không có hộ nào).

#### 5.22.3 `GET /authority/reports/residence/export`
- **Query**: như 5.22.2 (không có `page/size`) + `format` (bắt buộc, `XLSX` hoặc `PDF`). **200 OK** – file. **Lỗi**: như 5.22.2; `400` (`errors.format = "Định dạng xuất phải là XLSX hoặc PDF"`); `422 REPORT_TOO_LARGE`.

#### 5.22.4 `GET /authority/reports/movements`
- **Query**: `fromDate`, `toDate` (bắt buộc, ≤ 366 ngày), `movementType`, `householdId`, `floor`, `detailLevel`, `purpose`, `requestReference`, `page`, `size`.
- **200 OK** – message `"Lấy báo cáo biến động nhân khẩu thành công"` (hoặc `"Không có biến động nhân khẩu trong khoảng thời gian đã chọn"`), `data: { reportTitle, fromDate, toDate, detailLevel, summary: { totalMovements, byMovementType }, accessLogId, rows }`. Dạng dòng:
  - `SUMMARY`: gom theo tháng và tầng `{ month: "12/2026", floor, moveInCount, moveOutCount, temporaryResidenceCount, temporaryAbsenceCount, otherCount }`.
  - `PERSONAL`: mỗi biến động `{ movementId, movementType, effectiveDate, startDate, endDate, resident: { id, fullName, dateOfBirth, gender, identityNumber }, household: { householdCode, apartmentNo, floor }, note, recordedAt }`.
- **Lỗi**: `400` (`fromDate` `"Vui lòng chọn ngày bắt đầu"` / `"Ngày bắt đầu phải nhỏ hơn hoặc bằng ngày kết thúc"`; `toDate` `"Vui lòng chọn ngày kết thúc"` / `"Khoảng thời gian tối đa 366 ngày"`; `movementType` `"Loại biến động không hợp lệ"`; `purpose`, `requestReference` như 5.22.2); `404` (`"Không có dữ liệu cư trú cho hộ/tầng đã chọn"` khi `householdId` không tồn tại hoặc `floor` không có hộ nào).

#### 5.22.5 `GET /authority/reports/movements/export`
- **Query**: như 5.22.4 (không có `page/size`) + `format` (bắt buộc, `XLSX`/`PDF`). **200 OK** – file. **Lỗi**: như 5.22.4; `400` (`errors.format = "Định dạng xuất phải là XLSX hoặc PDF"`); `422 REPORT_TOO_LARGE`.

#### 5.22.6 `GET /authority/reports/fire-safety`
- **Mục đích**: báo cáo phục vụ PCCC theo tầng (số người thực tế, người cao tuổi, trẻ em).
- **Query**: phạm vi chung + `elderlyAgeFrom` (1–150, mặc định 60), `childAgeUnder` (1–18, mặc định 6), `page`, `size`.
- **200 OK** – message `"Lấy báo cáo phục vụ PCCC thành công"` (hoặc `"Không có dữ liệu cư trú"`), `data: { reportTitle, asOfDate, detailLevel, summary: { totalFloors, occupiedApartments, totalRegistered, totalPresent, elderlyCount, childrenCount, byFloor: [{ floor, occupiedApartments, presentCount, elderlyCount, childrenCount }] }, accessLogId, rows }`. Mỗi dòng là một căn hộ `{ floor, apartmentNo, householdCode, registeredCount, presentCount, temporarilyAbsentCount, elderlyCount, childrenCount }`; khi `PERSONAL` thêm `headFullName`, `contactPhone`.
- **Lỗi**: `400` (`elderlyAgeFrom` `"Tuổi người cao tuổi phải từ 1 đến 150"`, `childAgeUnder` `"Tuổi trẻ em phải từ 1 đến 18"`, `asOfDate`, `purpose`, `requestReference` như 5.22.2); `404` (`"Không có dữ liệu cư trú cho hộ/tầng đã chọn"` khi `householdId` không tồn tại hoặc `floor` không có hộ nào).

#### 5.22.7 `GET /authority/reports/fire-safety/export`
- **Query**: như 5.22.6 (không có `page/size`) + `format` (bắt buộc, `XLSX`/`PDF`). **200 OK** – file. **Lỗi**: như 5.22.6; `400` (`errors.format = "Định dạng xuất phải là XLSX hoặc PDF"`); `422 REPORT_TOO_LARGE`.

### 5.23 Health check

#### 5.23.1 `GET /health`
- **Quyền**: công khai. Chỉ tồn tại khi chạy profile `docker` (Docker Compose dùng để kiểm tra sẵn sàng).
- **200 OK** – `{ "status": "UP" }` khi ứng dụng đã khởi động và truy vấn `SELECT 1` thành công; ngược lại **503** – `{ "status": "DOWN" }`. Không bọc `ApiResponse`.

### 5.24 Yêu cầu sửa chữa (US-31, US-32)

Controller: `MeRepairRequestController` (cư dân gửi và theo dõi), `RepairRequestController` (Ban quản trị, Kế toán xử lý). Service: `RepairRequestService`. Bảng: `repair_request`, `repair_request_history`, `repair_attachment` (ảnh đính kèm, lưu nội dung ảnh trong CSDL). Thêm ở commit `355c6ef`; tải ảnh đính kèm (5.24.7–5.24.9) và xem yêu cầu theo hộ thêm ở commit `b638120`. Response là object động (map), tên trường được liệt kê đầy đủ dưới đây. Vòng đời trạng thái:

| Từ | Được chuyển sang |
| --- | --- |
| `NEW` | `IN_PROGRESS`, `DONE`, `REJECTED` |
| `IN_PROGRESS` | `DONE`, `REJECTED` |
| `DONE` | – (kết thúc, không mở lại) |
| `REJECTED` | – (kết thúc, không mở lại) |

Đối tượng `RepairDetail` (response của các endpoint tạo/xem/đổi trạng thái một yêu cầu):

```json
{
  "id": 7, "code": "SC-202612-0007", "category": "WATER", "title": "Rò nước trần nhà",
  "location": "Nhà tắm căn A101", "occurredAt": "2026-12-15T01:30:00Z", "status": "DONE",
  "sender": { "userId": 9, "fullName": "Nguyễn Văn An",
              "household": { "id": 1, "householdCode": "H001", "apartmentNo": "A101" } },
  "resolvedAt": "2026-12-16T03:00:00Z", "createdAt": "2026-12-15T02:00:00Z", "updatedAt": "2026-12-16T03:00:00Z",
  "description": "Trần nhà tắm bị thấm, nhỏ nước",
  "attachmentUrls": [],
  "attachments": [ { "id": 3, "fileName": "ro-nuoc.png", "contentType": "image/png", "sizeBytes": 20480 } ],
  "history": [
    { "id": 11, "fromStatus": null, "toStatus": "NEW", "note": null, "changedByName": "Nguyễn Văn An", "changedAt": "2026-12-15T02:00:00Z" },
    { "id": 12, "fromStatus": "NEW", "toStatus": "IN_PROGRESS", "note": null, "changedByName": "Trần Thị Kế Toán", "changedAt": "2026-12-15T04:00:00Z" },
    { "id": 13, "fromStatus": "IN_PROGRESS", "toStatus": "DONE", "note": "Đã thay ống nước", "changedByName": "Lê Văn Quản", "changedAt": "2026-12-16T03:00:00Z" }
  ]
}
```

- `code` có dạng `SC-<yyyyMM>-<id 4 chữ số>`, sinh từ id của bản ghi.
- `history` xếp theo thời gian tăng dần; dòng đầu là lúc tạo (`fromStatus = null`, `toStatus = NEW`). `changedByName` là họ tên thật của tài khoản thao tác (không ẩn danh như phản hồi góp ý ở 5.18); cư dân thấy cùng nội dung `history` và `note` như Ban quản trị.
- `resolvedAt` được gán khi chuyển sang `DONE` hoặc `REJECTED`.
- `attachments` (từ commit `b638120`): các ảnh đã tải lên và gắn với yêu cầu, xếp theo `id`; mảng rỗng khi không có ảnh. Chỉ có trong `RepairDetail`, không có trong phần tử danh sách (5.24.2, 5.24.4). Nội dung ảnh lấy qua 5.24.8 (cư dân) hoặc 5.24.9 (B, K). `attachmentUrls` là các đường dẫn ngoài, vẫn được giữ.
- Nội dung yêu cầu chỉ ghi một lần lúc tạo; không có endpoint sửa hoặc xóa yêu cầu.

#### 5.24.1 `POST /me/repair-requests`
- **Quyền**: C.
- **Body** (`CreateRepairRequest`):

| Trường | Kiểu | Bắt buộc | Ràng buộc |
| --- | --- | :-: | --- |
| `category` | `RepairCategory` | có | `"Vui lòng chọn hạng mục"` |
| `title` | string | không | tối đa 200; bỏ trống thì server lấy 80 ký tự đầu của `description` (đã trim) làm tiêu đề |
| `description` | string | có | không rỗng, tối đa 5000 (`"Mô tả sự cố không được để trống"`) |
| `location` | string | có | không rỗng, tối đa 200 (`"Vị trí xảy ra sự cố không được để trống"`) |
| `occurredAt` | datetime | không | `yyyy-MM-ddTHH:mm:ss` **không kèm múi giờ**, hiểu theo giờ `Asia/Ho_Chi_Minh`; không được ở tương lai (cho phép lệch tối đa 5 phút) |
| `attachmentUrls` | string[] | không | tối đa 5 URL `http(s)`, mỗi URL ≤ 500 ký tự |
| `attachmentIds` | long[] | không | tối đa 5 phần tử; mỗi phần tử là `id` của ảnh do **chính tài khoản đang gọi** tải lên qua 5.24.7 và chưa gắn với yêu cầu nào; mã trùng nhau được gộp lại; tổng số `attachmentUrls` và `attachmentIds` không quá 5 |

- Người gửi và hộ lấy từ tài khoản đăng nhập, client không truyền được. Trạng thái ban đầu `NEW`. Không giới hạn số yêu cầu mỗi ngày.
- Ảnh sự cố được tải lên trước bằng 5.24.7, sau đó gửi mã ảnh qua `attachmentIds`. Khi tạo yêu cầu thành công, ảnh được gắn vào yêu cầu và không dùng lại được cho yêu cầu khác. `attachmentUrls` chỉ nhận đường dẫn đã có sẵn; giao diện `frontend2` dùng `attachmentIds` và luôn gửi `attachmentUrls` là mảng rỗng.
- **201 Created** – message `"Gửi yêu cầu sửa chữa thành công"`, `data: RepairDetail` (`occurredAt` trả về dạng `Instant` UTC).
- **Lỗi**: `400 VALIDATION_ERROR` (`errors.category`, `errors.description`, `errors.location`, `errors.title`; `errors.attachmentUrls = "Tối đa 5 tệp đính kèm"` hoặc `"Tệp đính kèm phải là đường dẫn http(s) hợp lệ"`; `errors.attachmentIds = "Tối đa 5 ảnh đính kèm"`, `"Tối đa 5 tệp đính kèm cho một yêu cầu"` (tổng URL và ảnh vượt 5) hoặc `"Ảnh đính kèm không hợp lệ hoặc đã được dùng cho yêu cầu khác"` (mã không tồn tại, ảnh của tài khoản khác, ảnh đã gắn); `errors.occurredAt = "Thời điểm xảy ra không được ở tương lai"`); `422 RESIDENT_LINK_REQUIRED`.

#### 5.24.2 `GET /me/repair-requests`
- **Quyền**: C. **Query**: `status` (`RepairStatus`), `category` (`RepairCategory`), `page`, `size`.
- Trả mọi yêu cầu của **hộ** mà tài khoản đang đăng nhập thuộc về, kể cả yêu cầu do tài khoản cư dân khác trong hộ gửi (từ commit `b638120`; trước đó chỉ trả yêu cầu do chính tài khoản gửi). `sender` cho biết ai gửi.
- **200 OK** – message `"Lấy danh sách yêu cầu sửa chữa của bạn thành công"`, `data: PageResponse` mỗi phần tử `{ id, code, category, title, location, occurredAt, status, sender, resolvedAt, createdAt, updatedAt, descriptionPreview }`, mới nhất trước; `descriptionPreview` = 120 ký tự đầu của mô tả, mô tả dài hơn thì thêm `"..."` (tối đa 123 ký tự). `page/size` sai được tự chuẩn hóa (mục 1.4).
- **Lỗi**: `400 VALIDATION_ERROR` (`status`/`category` sai giá trị: `"Tham số không hợp lệ"`); `422 RESIDENT_LINK_REQUIRED`.

#### 5.24.3 `GET /me/repair-requests/{id}`
- **Quyền**: C. Mọi tài khoản cư dân thuộc hộ đã gửi yêu cầu đều xem được (từ commit `b638120`; trước đó chỉ người gửi); hộ khác bị từ chối.
- **200 OK** – message `"Lấy chi tiết yêu cầu sửa chữa thành công"`, `data: RepairDetail`. **Lỗi**: `404` (`"Không tìm thấy yêu cầu sửa chữa"`); `403 FORBIDDEN` (`"Bạn không có quyền xem yêu cầu sửa chữa này"`, khi yêu cầu thuộc hộ khác); `422 RESIDENT_LINK_REQUIRED`.

#### 5.24.4 `GET /repair-requests`
- **Quyền**: B, K.
- **Query**: `status`, `category`, `keyword` (tìm không phân biệt hoa thường trong mã, tiêu đề, mô tả, vị trí, họ tên người gửi, mã hộ, số căn hộ), `page`, `size`.
- **200 OK** – message `"Lấy danh sách yêu cầu sửa chữa thành công"`, `data: PageResponse` cùng cấu trúc phần tử như 5.24.2, mới nhất trước.
- **Lỗi**: `400 VALIDATION_ERROR` (`status`/`category` sai giá trị).

#### 5.24.5 `GET /repair-requests/{id}`
- **Quyền**: B, K. **200 OK** – message `"Lấy chi tiết yêu cầu sửa chữa thành công"`, `data: RepairDetail`. **Lỗi**: `404` (`"Không tìm thấy yêu cầu sửa chữa"`).

#### 5.24.6 `PATCH /repair-requests/{id}/status`
- **Quyền**: B, K.
- **Body** (`RepairStatusRequest`): `status` (bắt buộc, `RepairStatus`; `"Vui lòng chọn trạng thái"`), `note` (tối đa 1000; bắt buộc khi `REJECTED`).
- Mỗi lần đổi trạng thái thêm một dòng vào `history` và gửi thông báo trong ứng dụng cho **hộ** của người gửi (loại `GENERAL`, mức `IMPORTANT`, tiêu đề `"Cập nhật yêu cầu sửa chữa <code>"`, nội dung kèm `note` nếu có).
- **200 OK** – message `"Đã cập nhật trạng thái yêu cầu sửa chữa"`, `data: RepairDetail`.
- **Lỗi**: `404`; `400 VALIDATION_ERROR` (`errors.status`; `errors.note = "Vui lòng nhập lý do từ chối"` hoặc `"Ghi chú tối đa 1000 ký tự"`); `422 INVALID_STATUS_TRANSITION` (`"Không thể chuyển sang trạng thái này"`, `details: { from, to }`; gồm cả trường hợp gửi lại đúng trạng thái hiện tại). Chuyển trạng thái được kiểm tra trước, nên từ chối một yêu cầu đã kết thúc mà thiếu `note` trả `422` chứ không phải `400`.

#### 5.24.7 `POST /me/repair-requests/attachments`
- **Mục đích** (US-31, thêm ở commit `b638120`): tải một ảnh sự cố lên trước khi gửi yêu cầu; nội dung ảnh lưu trong CSDL (bảng `repair_attachment`).
- **Quyền**: C. **Content-Type**: `multipart/form-data`.
- **Tham số**: part `file` (bắt buộc, một ảnh JPG, PNG hoặc WEBP, tối đa 5 MB). Loại ảnh được xác định theo nội dung tệp (các byte đầu tệp), không theo `Content-Type` hay đuôi tên tệp do client gửi.
- Ảnh vừa tải lên chưa gắn với yêu cầu nào; gửi `id` nhận được qua `attachmentIds` ở 5.24.1 để gắn. Mỗi tài khoản có tối đa 20 ảnh chưa gắn; hiện không có API xóa ảnh chưa gắn và không có tác vụ dọn tự động.
- `fileName` là tên tệp gốc sau khi đổi các ký tự `/`, `\` và ký tự điều khiển thành `_`; dài quá 200 ký tự thì giữ 200 ký tự cuối; không có tên thì là `"anh-su-co"`.
- **201 Created** – message `"Tải ảnh lên thành công"`, `data`:

```json
{ "id": 3, "fileName": "ro-nuoc.png", "contentType": "image/png", "sizeBytes": 20480 }
```

- `contentType` là một trong `image/jpeg`, `image/png`, `image/webp`.
- **Lỗi**: `400 VALIDATION_ERROR` với `errors.file` (`"Vui lòng chọn ảnh"`, `"Chỉ nhận ảnh JPG, PNG hoặc WEBP"`, `"Bạn đang có quá nhiều ảnh chưa gửi kèm yêu cầu nào"`, `"Không đọc được tệp tải lên"`); thiếu part `file`: message `"Vui lòng chọn file để tải lên"`, `errors.file = "Vui lòng chọn file"`; file vượt `spring.servlet.multipart.max-file-size` (5MB) bị Spring chặn trước khi vào service: message `"File tải lên vượt quá dung lượng cho phép"`, `errors.file = "Dung lượng file tối đa 5MB"` (thông điệp `"Ảnh tối đa 5 MB"` trong service thực tế khó xảy ra); `422 RESIDENT_LINK_REQUIRED`.

#### 5.24.8 `GET /me/repair-requests/attachments/{attachmentId}`
- **Quyền**: C. Lấy nội dung một ảnh đính kèm (thêm ở commit `b638120`). Ảnh đã gắn với yêu cầu: mọi tài khoản cư dân cùng hộ xem được. Ảnh chưa gắn: chỉ tài khoản đã tải lên xem được.
- **200 OK** – thân response là dữ liệu ảnh (nhị phân), **không** bọc `ApiResponse`. Header: `Content-Type` = loại ảnh đã lưu, `Cache-Control: private, max-age=3600`, `X-Content-Type-Options: nosniff`. Vì phải gửi header `Authorization`, client không dùng thẳng đường dẫn này làm `src` của thẻ `<img>` (`frontend2` tải về dạng blob rồi hiển thị).
- **Lỗi** (JSON `ApiErrorResponse`): `404` (`"Không tìm thấy ảnh đính kèm"`); `403 FORBIDDEN` (`"Bạn không có quyền xem ảnh đính kèm này"`: ảnh của hộ khác, hoặc ảnh chưa gắn do tài khoản khác tải lên); `422 RESIDENT_LINK_REQUIRED`.

#### 5.24.9 `GET /repair-requests/attachments/{attachmentId}`
- **Quyền**: B, K. Lấy nội dung ảnh đã gắn với một yêu cầu sửa chữa của bất kỳ hộ nào (thêm ở commit `b638120`).
- **200 OK** – dữ liệu ảnh và header như 5.24.8.
- **Lỗi** (JSON `ApiErrorResponse`): `404` (`"Không tìm thấy ảnh đính kèm"`; gồm cả ảnh đã tải lên nhưng chưa gắn với yêu cầu nào).

### 5.25 Đăng ký gửi xe (US-28, US-30)

Controller: `MeVehicleController` (cư dân), `VehicleController` (Ban quản trị, Kế toán). Service: `VehicleService`. Bảng: `vehicle`. Thêm ở commit `355c6ef`; đổi chỗ để xe sau khi duyệt (5.25.5) thêm ở commit `b638120`. Response là object động (map).

Phạm vi: danh mục phương tiện của từng hộ, quy trình đăng ký – duyệt – đổi chỗ – ngừng gửi và mức phí tháng tham khảo (US-30, US-28). Từ commit `b638120`, phí gửi xe hằng tháng được lập từ số xe `ACTIVE` bằng endpoint 5.17.9 (Ban quản trị, Kế toán gọi, hoặc tác vụ đầu tháng tự chạy, xem 5.10); vẫn có thể nhập tay qua thu hộ US-29 (mục 5.17).

Vòng đời trạng thái:

| Từ | Được chuyển sang | Ai thực hiện |
| --- | --- | --- |
| `PENDING` | `ACTIVE`, `REJECTED` | B, K (5.25.5) |
| `PENDING` | `CANCELLED` | cư dân của hộ (5.25.3) hoặc B, K (5.25.5) |
| `ACTIVE` | `CANCELLED` | cư dân của hộ (5.25.3) hoặc B, K (5.25.5) |
| `ACTIVE` | `ACTIVE` (giữ trạng thái, chỉ đổi hoặc bỏ chỗ để xe) | B, K (5.25.5) |
| `REJECTED`, `CANCELLED` | – (kết thúc) | |

Đối tượng `VehicleItem` (dùng ở mọi endpoint của module):

```json
{
  "id": 4, "vehicleType": "MOTORBIKE", "licensePlate": "29A1-123.45", "brand": "Honda", "color": null,
  "note": null, "parkingSlot": "B1-012", "status": "ACTIVE", "reviewNote": null, "monthlyFee": 70000,
  "household": { "id": 1, "householdCode": "H001", "apartmentNo": "A101" },
  "requestedByName": "Nguyễn Văn An", "reviewedByName": "Trần Thị Kế Toán",
  "reviewedAt": "2026-12-16T03:00:00Z", "createdAt": "2026-12-15T02:00:00Z", "updatedAt": "2026-12-16T03:00:00Z"
}
```

- `licensePlate` lưu và trả về ở dạng chuẩn hóa: bỏ mọi khoảng trắng, in hoa (`"29a1 - 123.45"` thành `"29A1-123.45"`); `null` với xe đạp không khai biển số.
- `monthlyFee` = đơn giá của dịch vụ `PARKING_<vehicleType>` trong cấu hình thu hộ (5.17) cộng VAT (`unitPrice × (1 + vatRate/100)`), làm tròn về đồng; `null` nếu dịch vụ chưa cấu hình, đang tắt hoặc chưa có đơn giá. Giá trị này tính theo cấu hình hiện tại, không lưu theo từng xe.
- `reviewNote`: lý do do người duyệt nhập (`reason` ở 5.25.5). `reviewedByName`/`reviewedAt` là người và thời điểm Ban quản trị hoặc Kế toán đổi trạng thái gần nhất (duyệt, từ chối, ngừng gửi). Từ commit `b638120`, cư dân tự hủy (5.25.3) và đổi chỗ để xe (5.25.5) **không** ghi đè ba trường này; xe bị cư dân hủy khi còn `PENDING` có cả ba trường `null`.
- `parkingSlot` chỉ có giá trị khi xe `ACTIVE` và được xếp chỗ; chuyển sang `REJECTED`/`CANCELLED` thì bị xóa (trả chỗ).

#### 5.25.1 `GET /me/vehicles`
- **Quyền**: C. Trả mọi phương tiện của **hộ** mà tài khoản đang đăng nhập thuộc về (mọi trạng thái), không phân trang, mới nhất trước.
- **200 OK** – message `"Lấy thông tin gửi xe của hộ thành công"`, `data`:

```json
{
  "householdId": 1, "householdCode": "H001",
  "vehicles": [ { "id": 4, "vehicleType": "MOTORBIKE", "status": "ACTIVE", "monthlyFee": 70000 } ],
  "rates": { "MOTORBIKE": 70000, "CAR": null, "BICYCLE": null },
  "monthlyFeeTotal": 70000
}
```

- `vehicles[]` là `VehicleItem` đầy đủ (ví dụ trên rút gọn). `rates` có đủ 3 khóa `VehicleType`, giá trị `null` khi loại xe chưa có biểu phí. `monthlyFeeTotal` = tổng `monthlyFee` của các xe `ACTIVE` (xe `PENDING` chưa tính).
- **Lỗi**: `422 RESIDENT_LINK_REQUIRED`.

#### 5.25.2 `POST /me/vehicles`
- **Quyền**: C.
- **Body** (`CreateVehicleRequest`):

| Trường | Kiểu | Bắt buộc | Ràng buộc |
| --- | --- | :-: | --- |
| `vehicleType` | `VehicleType` | có | `"Vui lòng chọn loại xe"` |
| `licensePlate` | string | khi không phải `BICYCLE` | tối đa 20 ký tự; sau chuẩn hóa chỉ gồm chữ `A–Z`, `Đ`, số, dấu chấm, gạch nối, dài 4–20 |
| `brand` | string | không | tối đa 100 |
| `color` | string | không | tối đa 50 |
| `note` | string | không | tối đa 500 |

- Xe được đăng ký cho hộ của tài khoản đang đăng nhập, trạng thái ban đầu `PENDING`. Biển số đang `PENDING` hoặc `ACTIVE` ở bất kỳ hộ nào thì không đăng ký lại được; biển số của xe đã `REJECTED`/`CANCELLED` đăng ký lại được.
- **201 Created** – message `"Đã gửi đăng ký gửi xe, chờ Ban quản trị xác nhận"`, `data: VehicleItem`.
- **Lỗi**: `400 VALIDATION_ERROR` (`errors.vehicleType`; `errors.licensePlate = "Vui lòng nhập biển số xe"`, `"Biển số chỉ gồm chữ, số, dấu chấm và gạch nối (4 đến 20 ký tự)"` hoặc `"Biển số tối đa 20 ký tự"`; `errors.brand`, `errors.color`, `errors.note`); `409 DUPLICATE` (`errors.licensePlate = "Biển số này đã được đăng ký gửi xe"`); `422 RESIDENT_LINK_REQUIRED`.

#### 5.25.3 `POST /me/vehicles/{id}/cancel`
- **Quyền**: C. Không có body. Cư dân hủy đăng ký đang `PENDING` hoặc ngừng gửi xe đang `ACTIVE` của hộ mình; chỗ để xe được trả lại. Không gửi thông báo.
- **200 OK** – message `"Đã hủy đăng ký gửi xe"`, `data: VehicleItem` (`status = CANCELLED`, `parkingSlot = null`; `reviewNote`, `reviewedByName`, `reviewedAt` giữ nguyên giá trị trước đó).
- **Lỗi**: `404` (`"Không tìm thấy phương tiện"`); `403 FORBIDDEN` (`"Bạn không có quyền thao tác trên phương tiện của hộ khác"`); `422 INVALID_STATUS_TRANSITION` (xe đã `REJECTED`/`CANCELLED`; `details: { from, to }`); `422 RESIDENT_LINK_REQUIRED`.

#### 5.25.4 `GET /vehicles`
- **Quyền**: B, K.
- **Query**: `status` (`VehicleStatus`), `vehicleType` (`VehicleType`), `householdId`, `keyword` (tìm không phân biệt hoa thường trong biển số, mã hộ, số căn hộ, chỗ để xe, nhãn hiệu), `page`, `size`.
- **200 OK** – message `"Lấy danh sách phương tiện thành công"`, `data: PageResponse<VehicleItem>`, mới nhất trước. `page/size` sai được tự chuẩn hóa (mục 1.4).
- **Lỗi**: `400 VALIDATION_ERROR` (`status`/`vehicleType`/`householdId` sai giá trị: `"Tham số không hợp lệ"`).

#### 5.25.5 `PATCH /vehicles/{id}/status`
- **Quyền**: B, K. Duyệt (xếp chỗ), từ chối hoặc ngừng một đăng ký gửi xe; đổi chỗ để xe của xe đang gửi.
- **Body** (`VehicleReviewRequest`):

| Trường | Kiểu | Bắt buộc | Ràng buộc |
| --- | --- | :-: | --- |
| `status` | `VehicleStatus` | có | `"Vui lòng chọn trạng thái"`; chỉ `ACTIVE`, `REJECTED`, `CANCELLED` là hợp lệ theo vòng đời |
| `parkingSlot` | string | không | tối đa 30; chỉ được lưu khi `status = ACTIVE`, các trạng thái khác bị bỏ qua |
| `reason` | string | khi `REJECTED` | tối đa 500; lưu vào `reviewNote` (không lưu khi chỉ đổi chỗ để xe) |

- Khi duyệt, `parkingSlot` có thể bỏ trống. Một chỗ để xe không được xếp cho hai xe `ACTIVE` (so sánh không phân biệt hoa thường). Ngoài bước kiểm tra trong service, trên PostgreSQL còn có chỉ mục duy nhất `uq_vehicle_slot_active` chặn hai thao tác xếp cùng một chỗ diễn ra đồng thời; cả hai trường hợp đều trả `409 DUPLICATE`.
- Đổi chỗ để xe (từ commit `b638120`): gửi `status = ACTIVE` cho xe đang `ACTIVE` thì không còn bị `422`; chỉ `parkingSlot` được cập nhật theo giá trị gửi lên (bỏ trống nghĩa là bỏ xếp chỗ), `reviewNote`/`reviewedByName`/`reviewedAt` giữ nguyên. Hộ nhận thông báo loại `GENERAL`, mức `NORMAL`, tiêu đề `"Đổi chỗ để xe"` (kể cả khi chỗ gửi lên trùng chỗ hiện tại).
- Mỗi lần đổi trạng thái gửi thông báo trong ứng dụng cho hộ có xe (loại `GENERAL`, mức `IMPORTANT`, tiêu đề `"Cập nhật đăng ký gửi xe"`).
- **200 OK** – message `"Đã cập nhật đăng ký gửi xe"`, `data: VehicleItem`.
- **Lỗi**: `404` (`"Không tìm thấy phương tiện"`); `400 VALIDATION_ERROR` (`errors.status`; `errors.reason = "Vui lòng nhập lý do từ chối"` hoặc `"Lý do tối đa 500 ký tự"`; `errors.parkingSlot = "Chỗ để xe tối đa 30 ký tự"`); `409 DUPLICATE` (`errors.parkingSlot = "Chỗ để xe này đã xếp cho xe khác"`); `422 INVALID_STATUS_TRANSITION` (`"Không thể chuyển sang trạng thái này"`, `details: { from, to }`; ví dụ gửi `PENDING`, hoặc thao tác trên xe đã `REJECTED`/`CANCELLED`).

---

## 6. Schema dữ liệu tham chiếu (DTO)

Sinh trực tiếp từ các `record`/class trong `backend/src/main/java/com/example/bluemoon/dto`. Kiểu Java: `Long`/`long`/`int`/`Short` là số nguyên, `BigDecimal` là số, `Instant` là thời điểm ISO-8601, `LocalDate` là ngày `yyyy-MM-dd`, `List<X>` là mảng. Tên trường JSON trùng tên trường Java.

Các schema từ `UserResponse` đến `MarkAllReadResponse` là DTO response. Bốn schema cuối (`CreateRepairRequest`, `RepairStatusRequest`, `CreateVehicleRequest`, `VehicleReviewRequest`) là DTO **request** của mục 5.24 và 5.25, thêm ở commit `355c6ef` (`CreateRepairRequest` có thêm `attachmentIds` từ commit `b638120`); response của hai module này là map (`RepairDetail`, `VehicleItem`) nên không có DTO, cấu trúc xem tại mục 5.24 và 5.25.

### `UserResponse`

| Trường | Kiểu |
| --- | --- |
| `id` | `Long` |
| `username` | `String` |
| `fullName` | `String` |
| `email` | `String` |
| `phone` | `String` |
| `residentId` | `Long` |
| `householdId` | `Long` |
| `active` | `boolean` |
| `roles` | `List<String>` |
| `mustChangePassword` | `boolean` |

### `UserLoginResponse`

| Trường | Kiểu |
| --- | --- |
| `id` | `Long` |
| `username` | `String` |
| `fullName` | `String` |
| `roles` | `List<String>` |
| `mustChangePassword` | `boolean` |

### `LoginResponse`

| Trường | Kiểu |
| --- | --- |
| `accessToken` | `String` |
| `tokenType` | `String` |
| `expiresIn` | `long` |
| `expiresAt` | `Instant` |
| `user` | `UserLoginResponse` |

### `RoleResponse`

| Trường | Kiểu |
| --- | --- |
| `code` | `String` |
| `name` | `String` |

### `PasswordResetResponse`

| Trường | Kiểu |
| --- | --- |
| `userId` | `Long` |
| `username` | `String` |
| `temporaryPassword` | `String` |
| `mustChangePassword` | `boolean` |

### `ApartmentResponse`

| Trường | Kiểu |
| --- | --- |
| `id` | `Long` |
| `apartmentNo` | `String` |
| `floor` | `Short` |
| `area` | `BigDecimal` |
| `occupied` | `boolean` |
| `householdId` | `Long` |
| `householdCode` | `String` |
| `createdAt` | `Instant` |
| `updatedAt` | `Instant` |

### `HouseholdResponse`

| Trường | Kiểu |
| --- | --- |
| `id` | `Long` |
| `householdCode` | `String` |
| `apartmentId` | `Long` |
| `apartmentNo` | `String` |
| `floor` | `Short` |
| `area` | `BigDecimal` |
| `status` | `String` |
| `createdAt` | `Instant` |
| `updatedAt` | `Instant` |
| `head` | `HeadResponse` |
| `residentCount` | `int` |
| `presentCount` | `int` |

`HouseholdResponse.HeadResponse`: `id` (Long), `fullName` (String), `dateOfBirth` (LocalDate), `gender` (Gender), `identityNumber` (String), `phone` (String), `isHead` (boolean), `residencyStatus` (ResidencyStatus)

### `HouseholdDetailResponse`

| Trường | Kiểu |
| --- | --- |
| `id` | `Long` |
| `householdCode` | `String` |
| `apartmentId` | `Long` |
| `apartmentNo` | `String` |
| `floor` | `Short` |
| `area` | `BigDecimal` |
| `status` | `String` |
| `createdAt` | `Instant` |
| `updatedAt` | `Instant` |
| `residents` | `List<ResidentInHouseholdResponse>` |

### `ResidentInHouseholdResponse`

| Trường | Kiểu |
| --- | --- |
| `id` | `Long` |
| `fullName` | `String` |
| `dateOfBirth` | `LocalDate` |
| `gender` | `Gender` |
| `identityNumber` | `String` |
| `phone` | `String` |
| `relationshipToHead` | `String` |
| `isHead` | `boolean` |
| `residencyStatus` | `ResidencyStatus` |
| `statusUntil` | `LocalDate` |
| `statusExpired` | `boolean` |
| `moveInDate` | `LocalDate` |
| `moveOutDate` | `LocalDate` |
| `createdAt` | `Instant` |
| `updatedAt` | `Instant` |

Lưu ý (chưa kiểm chứng khi chạy): class dùng `@JsonProperty("isHead")` trên field kèm getter `isHead()`, nên Jackson **có thể** sinh thêm khóa `head` trùng giá trị bên cạnh `isHead`. Client chỉ nên đọc `isHead`.

### `ResidentResponse`

| Trường | Kiểu |
| --- | --- |
| `id` | `Long` |
| `householdId` | `Long` |
| `householdCode` | `String` |
| `apartmentNo` | `String` |
| `fullName` | `String` |
| `dateOfBirth` | `LocalDate` |
| `gender` | `Gender` |
| `identityNumber` | `String` |
| `phone` | `String` |
| `relationshipToHead` | `String` |
| `isHead` | `boolean` |
| `residencyStatus` | `ResidencyStatus` |
| `statusUntil` | `LocalDate` |
| `statusExpired` | `boolean` |
| `moveInDate` | `LocalDate` |
| `moveOutDate` | `LocalDate` |
| `createdAt` | `Instant` |
| `updatedAt` | `Instant` |

### `MovementResponse`

| Trường | Kiểu |
| --- | --- |
| `id` | `Long` |
| `residentId` | `Long` |
| `movementType` | `MovementType` |
| `effectiveDate` | `LocalDate` |
| `startDate` | `LocalDate` |
| `endDate` | `LocalDate` |
| `oldHousehold` | `HouseholdRef` |
| `newHousehold` | `HouseholdRef` |
| `note` | `String` |
| `isInitial` | `boolean` |
| `recordedBy` | `UserRef` |
| `recordedAt` | `Instant` |

`MovementResponse.HouseholdRef`: `id` (Long), `householdCode` (String), `apartmentNo` (String)

`MovementResponse.UserRef`: `id` (Long), `fullName` (String)

### `RecordMovementResponse`

| Trường | Kiểu |
| --- | --- |
| `movement` | `MovementResponse` |
| `resident` | `ResidentResponse` |

### `SearchResponse`

| Trường | Kiểu |
| --- | --- |
| `empty` | `boolean` |
| `households` | `List<SearchHouseholdItem>` |
| `residents` | `List<SearchResidentItem>` |
| `totals` | `SearchTotals` |
| `hasMore` | `SearchHasMore` |

`SearchResponse.SearchHouseholdItem`: `id` (Long), `householdCode` (String), `apartmentNo` (String), `floor` (Short), `status` (String), `headName` (String)

`SearchResponse.SearchResidentItem`: `id` (Long), `fullName` (String), `dateOfBirth` (LocalDate), `householdId` (Long), `householdCode` (String), `apartmentNo` (String), `isHead` (boolean), `residencyStatus` (ResidencyStatus), `statusUntil` (LocalDate), `statusExpired` (boolean)

`SearchResponse.SearchTotals`: `households` (long), `residents` (long)

`SearchResponse.SearchHasMore`: `households` (boolean), `residents` (boolean)

### `MyHouseholdResponse`

| Trường | Kiểu |
| --- | --- |
| `household` | `HouseholdInfo` |
| `myResidentId` | `Long` |
| `residents` | `List<ResidentInHouseholdResponse>` |
| `pendingRequests` | `List<PendingRequestItem>` |

`MyHouseholdResponse.HouseholdInfo`: `id` (Long), `householdCode` (String), `apartmentNo` (String), `floor` (Short), `area` (BigDecimal), `status` (String)

`MyHouseholdResponse.PendingRequestItem`: `id` (Long), `type` (ResidentRequestType), `residentId` (Long)

### `ResidentRequestResponse`

| Trường | Kiểu |
| --- | --- |
| `id` | `Long` |
| `type` | `ResidentRequestType` |
| `status` | `ResidentRequestStatus` |
| `household` | `HouseholdRef` |
| `resident` | `ResidentRef` |
| `submittedBy` | `UserRef` |
| `submittedAt` | `Instant` |
| `note` | `String` |
| `proposed` | `Map<String, Object>` |
| `before` | `Map<String, Object>` |
| `changes` | `List<String>` |
| `decision` | `DecisionRef` |
| `result` | `ResultRef` |

`ResidentRequestResponse.HouseholdRef`: `id` (Long), `householdCode` (String), `apartmentNo` (String)

`ResidentRequestResponse.ResidentRef`: `id` (Long), `fullName` (String)

`ResidentRequestResponse.UserRef`: `id` (Long), `fullName` (String)

`ResidentRequestResponse.DecisionRef`: `outcome` (ResidentRequestStatus), `decidedBy` (UserRef), `decidedAt` (Instant), `reason` (String), `note` (String)

`ResidentRequestResponse.ResultRef`: `residentId` (Long), `movementId` (Long)

### `AuthorityVerifyResponse`

| Trường | Kiểu |
| --- | --- |
| `totalMatches` | `int` |
| `residents` | `List<ResidentMatch>` |
| `households` | `List<HouseholdMatch>` |

`AuthorityVerifyResponse.ResidentMatch`: `id` (Long), `fullName` (String), `dateOfBirth` (LocalDate), `gender` (Gender), `identityNumber` (String), `phone` (String), `residencyStatus` (ResidencyStatus), `isHead` (boolean), `relationshipToHead` (String), `statusUntil` (LocalDate), `household` (HouseholdInfo), `moveInDate` (LocalDate), `historyMovementsCount` (long)

`AuthorityVerifyResponse.HouseholdInfo`: `id` (Long), `householdCode` (String), `apartmentNo` (String), `floor` (Short), `status` (String), `headFullName` (String)

`AuthorityVerifyResponse.HouseholdMatch`: `id` (Long), `householdCode` (String), `apartmentNo` (String), `floor` (Short), `status` (String), `head` (HeadBrief), `residentCount` (int), `presentCount` (int)

`AuthorityVerifyResponse.HeadBrief`: `id` (Long), `fullName` (String), `identityNumber` (String), `phone` (String)

### `AuthorityHouseholdResponse`

| Trường | Kiểu |
| --- | --- |
| `id` | `Long` |
| `householdCode` | `String` |
| `apartmentNo` | `String` |
| `floor` | `Short` |
| `area` | `BigDecimal` |
| `status` | `String` |
| `head` | `HeadDetail` |
| `residents` | `List<ResidentItem>` |

`AuthorityHouseholdResponse.HeadDetail`: `id` (Long), `fullName` (String), `dateOfBirth` (LocalDate), `gender` (Gender), `identityNumber` (String), `phone` (String), `residencyStatus` (ResidencyStatus)

`AuthorityHouseholdResponse.ResidentItem`: `id` (Long), `fullName` (String), `dateOfBirth` (LocalDate), `gender` (Gender), `identityNumber` (String), `relationshipToHead` (String), `isHead` (boolean), `residencyStatus` (ResidencyStatus), `statusUntil` (LocalDate)

### `AuthorityResidentResponse`

| Trường | Kiểu |
| --- | --- |
| `id` | `Long` |
| `fullName` | `String` |
| `dateOfBirth` | `LocalDate` |
| `gender` | `Gender` |
| `identityNumber` | `String` |
| `phone` | `String` |
| `relationshipToHead` | `String` |
| `isHead` | `boolean` |
| `residencyStatus` | `ResidencyStatus` |
| `statusUntil` | `LocalDate` |
| `household` | `HouseholdBrief` |
| `movements` | `List<MovementItem>` |

`AuthorityResidentResponse.HouseholdBrief`: `id` (Long), `householdCode` (String), `apartmentNo` (String)

`AuthorityResidentResponse.MovementItem`: `id` (Long), `movementType` (MovementType), `effectiveDate` (LocalDate), `startDate` (LocalDate), `endDate` (LocalDate), `note` (String), `recordedAt` (Instant)

### `FeeCategoryResponse`

| Trường | Kiểu |
| --- | --- |
| `id` | `Long` |
| `code` | `String` |
| `name` | `String` |
| `description` | `String` |
| `feeKind` | `FeeKind` |
| `calculationMethod` | `CalculationMethod` |
| `unitPrice` | `BigDecimal` |
| `billingCycle` | `BillingCycle` |
| `dueDay` | `Integer` |
| `active` | `boolean` |
| `inUse` | `boolean` |
| `createdAt` | `Instant` |
| `updatedAt` | `Instant` |

### `FeeCalculationPreviewResponse`

| Trường | Kiểu |
| --- | --- |
| `householdId` | `Long` |
| `householdCode` | `String` |
| `apartmentNo` | `String` |
| `feeCategoryId` | `Long` |
| `feeCode` | `String` |
| `feeName` | `String` |
| `calculationMethod` | `CalculationMethod` |
| `area` | `BigDecimal` |
| `unitPrice` | `BigDecimal` |
| `amount` | `BigDecimal` |
| `formula` | `String` |

### `BillingPeriodResponse`

| Trường | Kiểu |
| --- | --- |
| `id` | `Long` |
| `code` | `String` |
| `name` | `String` |
| `startDate` | `LocalDate` |
| `endDate` | `LocalDate` |
| `status` | `BillingPeriodStatus` |
| `generatedAt` | `Instant` |
| `closedAt` | `Instant` |

### `BillingPeriodDetailResponse`

| Trường | Kiểu |
| --- | --- |
| `id` | `Long` |
| `code` | `String` |
| `name` | `String` |
| `startDate` | `LocalDate` |
| `endDate` | `LocalDate` |
| `status` | `BillingPeriodStatus` |
| `generated` | `boolean` |
| `generatedAt` | `Instant` |
| `generatedBy` | `UserBriefResponse` |
| `closedAt` | `Instant` |
| `closedBy` | `UserBriefResponse` |
| `summary` | `BillingPeriodSummaryResponse` |

### `UserBriefResponse`

| Trường | Kiểu |
| --- | --- |
| `id` | `Long` |
| `fullName` | `String` |

### `BillingPeriodSummaryResponse`

| Trường | Kiểu |
| --- | --- |
| `receivableCount` | `long` |
| `householdCount` | `long` |
| `totalDue` | `BigDecimal` |

### `ReceivablePageResponse`

| Trường | Kiểu |
| --- | --- |
| `content` | `List<ReceivableResponse>` |
| `summary` | `ReceivableSummaryResponse` |
| `page` | `int` |
| `size` | `int` |
| `totalElements` | `long` |
| `totalPages` | `int` |

### `ReceivableSummaryResponse`

| Trường | Kiểu |
| --- | --- |
| `totalDue` | `BigDecimal` |

`totalDue` là tổng `amountDue` của **toàn bộ** khoản phải thu khớp bộ lọc (không chỉ trang hiện tại).

### `ReceivableResponse`

| Trường | Kiểu |
| --- | --- |
| `id` | `Long` |
| `periodId` | `Long` |
| `householdId` | `Long` |
| `householdCode` | `String` |
| `apartmentNo` | `String` |
| `feeCategoryId` | `Long` |
| `feeCode` | `String` |
| `feeName` | `String` |
| `quantity` | `BigDecimal` |
| `unitPriceApplied` | `BigDecimal` |
| `amountDue` | `BigDecimal` |
| `dueDate` | `LocalDate` |
| `paidAmount` | `BigDecimal` |
| `outstanding` | `BigDecimal` |

Lưu ý: `paidAmount` là số đã thu thực tế, `outstanding = amountDue − paidAmount`; trước commit `c30a7fb` code luôn trả `paidAmount = 0` (xem 5.10.7 và `API_CONTRACT_DIFF_REPORT.md` C-07).

### `BillingGenerationResponse`

| Trường | Kiểu |
| --- | --- |
| `billingPeriodId` | `Long` |
| `dryRun` | `boolean` |
| `generatedReceivables` | `long` |
| `householdCount` | `long` |
| `totalAmount` | `BigDecimal` |
| `byFee` | `List<FeeGenerationSummary>` |
| `skipped` | `List<SkippedReceivable>` |
| `inactiveHouseholdCount` | `long` |

### `FeeGenerationSummary`

| Trường | Kiểu |
| --- | --- |
| `feeCategoryId` | `Long` |
| `feeCode` | `String` |
| `feeName` | `String` |
| `receivableCount` | `long` |
| `totalAmount` | `BigDecimal` |

### `SkippedReceivable`

| Trường | Kiểu |
| --- | --- |
| `householdId` | `Long` |
| `householdCode` | `String` |
| `apartmentNo` | `String` |
| `feeCategoryId` | `Long` |
| `feeCode` | `String` |
| `reason` | `String` |

### `CashPaymentResponse`

| Trường | Kiểu |
| --- | --- |
| `receiptId` | `Long` |
| `receiptCode` | `String` |
| `householdId` | `Long` |
| `householdCode` | `String` |
| `apartmentNo` | `String` |
| `totalAmount` | `BigDecimal` |
| `paymentDate` | `LocalDate` |
| `paymentMethod` | `PaymentMethod` |
| `recordedBy` | `RecordedBy` |
| `createdAt` | `Instant` |
| `items` | `List<ItemResult>` |

`CashPaymentResponse.RecordedBy`: `id` (Long), `fullName` (String)

`CashPaymentResponse.ItemResult`: `receivableId` (Long), `feeName` (String), `amountDue` (BigDecimal), `paidAmount` (BigDecimal), `outstandingAmount` (BigDecimal), `status` (PaymentStatus), `newVersion` (Long)

### `PaymentReceiptListItemResponse`

| Trường | Kiểu |
| --- | --- |
| `id` | `Long` |
| `receiptId` | `Long` |
| `receiptCode` | `String` |
| `household` | `HouseholdSummary` |
| `totalAmount` | `BigDecimal` |
| `paymentMethod` | `PaymentMethod` |
| `paymentDate` | `LocalDate` |
| `note` | `String` |
| `createdByName` | `String` |
| `collectorName` | `String` |
| `createdAt` | `Instant` |

`PaymentReceiptListItemResponse.HouseholdSummary`: `id` (Long), `householdCode` (String), `apartmentNo` (String), `headFullName` (String)

### `PaymentReceiptDetailResponse`

| Trường | Kiểu |
| --- | --- |
| `id` | `Long` |
| `receiptCode` | `String` |
| `household` | `HouseholdSummary` |
| `totalAmount` | `BigDecimal` |
| `paymentMethod` | `PaymentMethod` |
| `paymentDate` | `LocalDate` |
| `note` | `String` |
| `createdByName` | `String` |
| `createdAt` | `Instant` |
| `details` | `List<DetailItem>` |

`PaymentReceiptDetailResponse.HouseholdSummary`: `id` (Long), `householdCode` (String), `apartmentNo` (String), `headFullName` (String)

`PaymentReceiptDetailResponse.DetailItem`: `receivableId` (Long), `feeName` (String), `billingPeriodName` (String), `amountPaid` (BigDecimal)

### `HouseholdDebtItemResponse`

| Trường | Kiểu |
| --- | --- |
| `householdId` | `Long` |
| `householdCode` | `String` |
| `apartmentNo` | `String` |
| `headFullName` | `String` |
| `phone` | `String` |
| `totalDue` | `BigDecimal` |
| `totalPaid` | `BigDecimal` |
| `outstandingAmount` | `BigDecimal` |
| `status` | `PaymentStatus` |
| `receivablesCount` | `int` |
| `earliestDueDate` | `LocalDate` |
| `isOverdue` | `boolean` |

### `PeriodDebtSummaryResponse`

| Trường | Kiểu |
| --- | --- |
| `billingPeriodId` | `Long` |
| `billingPeriodCode` | `String` |
| `billingPeriodName` | `String` |
| `totalHouseholds` | `int` |
| `paidHouseholdsCount` | `int` |
| `partiallyPaidHouseholdsCount` | `int` |
| `unpaidHouseholdsCount` | `int` |
| `overdueHouseholdsCount` | `int` |
| `totalAmountDue` | `BigDecimal` |
| `totalAmountPaid` | `BigDecimal` |
| `totalOutstandingAmount` | `BigDecimal` |
| `completionRate` | `double` |

### `HouseholdDebtDetailResponse`

| Trường | Kiểu |
| --- | --- |
| `householdId` | `Long` |
| `householdCode` | `String` |
| `apartmentNo` | `String` |
| `headFullName` | `String` |
| `totalOutstanding` | `BigDecimal` |
| `items` | `List<Item>` |

`HouseholdDebtDetailResponse.Item`: `receivableId` (Long), `billingPeriodCode` (String), `billingPeriodName` (String), `feeCategoryName` (String), `amountDue` (BigDecimal), `paidAmount` (BigDecimal), `outstandingAmount` (BigDecimal), `dueDate` (LocalDate), `status` (PaymentStatus), `isOverdue` (boolean), `version` (Long)

### `MyReceivableItemResponse`

| Trường | Kiểu |
| --- | --- |
| `receivableId` | `Long` |
| `billingPeriodId` | `Long` |
| `billingPeriodName` | `String` |
| `feeName` | `String` |
| `feeKind` | `FeeKind` |
| `calculationMethod` | `CalculationMethod` |
| `quantity` | `BigDecimal` |
| `unitPriceApplied` | `BigDecimal` |
| `amountDue` | `BigDecimal` |
| `paidAmount` | `BigDecimal` |
| `outstandingAmount` | `BigDecimal` |
| `dueDate` | `LocalDate` |
| `status` | `PaymentStatus` |
| `isOverdue` | `boolean` |

### `MyReceivableSummaryResponse`

| Trường | Kiểu |
| --- | --- |
| `householdCode` | `String` |
| `apartmentNo` | `String` |
| `totalCurrentPeriodDue` | `BigDecimal` |
| `totalCurrentPeriodPaid` | `BigDecimal` |
| `currentPeriodOutstanding` | `BigDecimal` |
| `totalOverdueDebt` | `BigDecimal` |
| `totalPayableAmount` | `BigDecimal` |

### `MyPaymentItemResponse`

| Trường | Kiểu |
| --- | --- |
| `receiptId` | `Long` |
| `receiptCode` | `String` |
| `paymentDate` | `LocalDate` |
| `totalAmount` | `BigDecimal` |
| `paymentMethod` | `PaymentMethod` |
| `note` | `String` |
| `collectorName` | `String` |
| `details` | `List<DetailItem>` |

`MyPaymentItemResponse.DetailItem`: `feeName` (String), `amountPaid` (BigDecimal)

### `DonationCampaignResponse`

| Trường | Kiểu |
| --- | --- |
| `id` | `Long` |
| `code` | `String` |
| `title` | `String` |
| `description` | `String` |
| `targetAmount` | `BigDecimal` |
| `totalCollected` | `BigDecimal` |
| `donorCount` | `long` |
| `startDate` | `LocalDate` |
| `endDate` | `LocalDate` |
| `status` | `DonationCampaignStatus` |
| `createdAt` | `Instant` |

### `DonationCampaignDetailResponse`

| Trường | Kiểu |
| --- | --- |
| `id` | `Long` |
| `code` | `String` |
| `title` | `String` |
| `description` | `String` |
| `targetAmount` | `BigDecimal` |
| `totalCollected` | `BigDecimal` |
| `donorCount` | `long` |
| `completionRate` | `double` |
| `startDate` | `LocalDate` |
| `endDate` | `LocalDate` |
| `status` | `DonationCampaignStatus` |
| `createdByName` | `String` |
| `createdAt` | `Instant` |

### `DonationRecordResponse`

| Trường | Kiểu |
| --- | --- |
| `id` | `Long` |
| `campaignId` | `Long` |
| `campaignTitle` | `String` |
| `householdId` | `Long` |
| `householdCode` | `String` |
| `apartmentNo` | `String` |
| `donorName` | `String` |
| `amount` | `BigDecimal` |
| `donationDate` | `LocalDate` |
| `note` | `String` |
| `recordedBy` | `RecordedBy` |
| `recordedAt` | `Instant` |

`DonationRecordResponse.RecordedBy`: `id` (Long), `fullName` (String)

### `DonationListItemResponse`

| Trường | Kiểu |
| --- | --- |
| `id` | `Long` |
| `donorName` | `String` |
| `householdCode` | `String` |
| `apartmentNo` | `String` |
| `amount` | `BigDecimal` |
| `donationDate` | `LocalDate` |
| `note` | `String` |
| `recordedByName` | `String` |

### `MyDonationItemResponse`

| Trường | Kiểu |
| --- | --- |
| `id` | `Long` |
| `campaignId` | `Long` |
| `campaignTitle` | `String` |
| `amount` | `BigDecimal` |
| `donationDate` | `LocalDate` |
| `note` | `String` |

### `PaymentInfoResponse`

| Trường | Kiểu |
| --- | --- |
| `householdId` | `Long` |
| `householdCode` | `String` |
| `apartmentNo` | `String` |
| `billingPeriodId` | `Long` |
| `billingPeriodCode` | `String` |
| `billingPeriodName` | `String` |
| `allPaid` | `boolean` |
| `outstandingAmount` | `BigDecimal` |
| `bankInfo` | `BankInfo` |
| `transferSyntax` | `String` |
| `note` | `String` |

`PaymentInfoResponse.BankInfo`: `bankCode` (String), `bankName` (String), `accountNumber` (String), `accountHolder` (String), `qrImageUrl` (String)

### `BankPaymentConfigResponse`

| Trường | Kiểu |
| --- | --- |
| `id` | `Long` |
| `bankCode` | `String` |
| `bankName` | `String` |
| `accountNumber` | `String` |
| `accountHolder` | `String` |
| `qrImageUrl` | `String` |
| `syntaxTemplate` | `String` |
| `updatedAt` | `Instant` |
| `updatedByName` | `String` |

### `NotificationBatchResponse`

| Trường | Kiểu |
| --- | --- |
| `batchId` | `Long` |
| `type` | `NotificationType` |
| `priority` | `NotificationPriority` |
| `title` | `String` |
| `content` | `String` |
| `targetType` | `NotificationTargetType` |
| `billingPeriodId` | `Long` |
| `billingPeriodCode` | `String` |
| `status` | `NotificationBatchStatus` |
| `totalTargets` | `int` |
| `sentCount` | `int` |
| `failedCount` | `int` |
| `skippedCount` | `int` |
| `readCount` | `long` |
| `failedHouseholds` | `List<HouseholdDeliveryIssue>` |
| `skippedHouseholds` | `List<HouseholdDeliveryIssue>` |
| `createdByName` | `String` |
| `createdAt` | `Instant` |

### `NotificationBatchSummaryResponse`

| Trường | Kiểu |
| --- | --- |
| `batchId` | `Long` |
| `type` | `NotificationType` |
| `priority` | `NotificationPriority` |
| `title` | `String` |
| `targetType` | `NotificationTargetType` |
| `billingPeriodId` | `Long` |
| `billingPeriodCode` | `String` |
| `status` | `NotificationBatchStatus` |
| `totalTargets` | `int` |
| `sentCount` | `int` |
| `failedCount` | `int` |
| `skippedCount` | `int` |
| `createdByName` | `String` |
| `createdAt` | `Instant` |

### `HouseholdDeliveryIssue`

| Trường | Kiểu |
| --- | --- |
| `householdId` | `Long` |
| `householdCode` | `String` |
| `apartmentNo` | `String` |
| `reason` | `String` |
| `detail` | `String` |

### `NotificationDeliveryItemResponse`

| Trường | Kiểu |
| --- | --- |
| `id` | `Long` |
| `householdId` | `Long` |
| `householdCode` | `String` |
| `apartmentNo` | `String` |
| `deliveryStatus` | `NotificationDeliveryStatus` |
| `failureReason` | `String` |
| `failureDetail` | `String` |
| `isRead` | `boolean` |
| `readAt` | `Instant` |
| `sentAt` | `Instant` |

### `ResidentNotificationResponse`

| Trường | Kiểu |
| --- | --- |
| `id` | `Long` |
| `type` | `NotificationType` |
| `priority` | `NotificationPriority` |
| `title` | `String` |
| `content` | `String` |
| `amountDue` | `BigDecimal` |
| `dueDate` | `LocalDate` |
| `isRead` | `boolean` |
| `readAt` | `Instant` |
| `sentAt` | `Instant` |

### `MarkAllReadResponse`

| Trường | Kiểu |
| --- | --- |
| `updatedCount` | `int` |

### `CreateRepairRequest`

| Trường | Kiểu |
| --- | --- |
| `category` | `RepairCategory` |
| `title` | `String` |
| `description` | `String` |
| `location` | `String` |
| `occurredAt` | `LocalDateTime` |
| `attachmentUrls` | `List<String>` |
| `attachmentIds` | `List<Long>` |

### `RepairStatusRequest`

| Trường | Kiểu |
| --- | --- |
| `status` | `RepairStatus` |
| `note` | `String` |

### `CreateVehicleRequest`

| Trường | Kiểu |
| --- | --- |
| `vehicleType` | `VehicleType` |
| `licensePlate` | `String` |
| `brand` | `String` |
| `color` | `String` |
| `note` | `String` |

### `VehicleReviewRequest`

| Trường | Kiểu |
| --- | --- |
| `status` | `VehicleStatus` |
| `parkingSlot` | `String` |
| `reason` | `String` |

