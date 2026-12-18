# API Contract: US-21, US-24, US-25, US-26, US-27

> **Dự án**: BlueMoon – Hệ thống Quản lý Chung cư & Khu Dân cư  
> **Phạm vi**:
> - **US-21 (EP-05)**: Cung cấp thông tin tài khoản ngân hàng và mã QR tĩnh cho cư dân (Cư dân)
> - **US-24 (EP-06)**: Tự động phát thông báo số tiền cần đóng hàng tháng (Kế toán)
> - **US-25 (EP-06)**: Gửi thông báo nhắc nợ các hộ còn tồn đọng phí (Kế toán)
> - **US-26 (EP-06)**: Gửi thông báo chung của tòa nhà đến cư dân (Ban quản trị)
> - **US-27 (EP-06)**: Cư dân xem danh sách thông báo trên ứng dụng (Cư dân)
>
> **Nguyên tắc đồng bộ**: Tuân thủ 100% cấu trúc `ApiResponse`, `ApiErrorResponse`, `PageResponse`, `GlobalExceptionHandler` và `SecurityConfig` hiện có trong `backend/`, cũng như `http.js` và `services.js` trong `frontend2/`.

---

## 1. Quy ước dùng chung

### 1.1 Xác thực & Phân quyền
- **Header bắt buộc**: `Authorization: Bearer <accessToken>` cho toàn bộ các endpoint trong tài liệu này.
- **Vai trò (`RoleCode`)**:
  - `BQT`: Ban quản trị.
  - `ACCOUNTANT`: Kế toán.
  - `RESIDENT`: Cư dân (bắt buộc tài khoản phải liên kết với `resident_id` và `household_id` hợp lệ; nếu chưa liên kết sẽ trả `422 RESIDENT_LINK_REQUIRED`).
  - `AUTHORITY`: Cơ quan chức năng (không có quyền thao tác các endpoint trong nhóm US-21, 24, 25, 26, 27).

### 1.2 Khuôn dạng Response thành công (`ApiResponse<T>`)
Đồng bộ với `com.example.bluemoon.response.ApiResponse`:
```json
{
  "success": true,
  "message": "Thông báo kết quả thao tác",
  "data": { }
}
```
*Ghi chú: HTTP `204 No Content` không có response body.*

### 1.3 Khuôn dạng Phân trang (`PageResponse<T>`)
```json
{
  "success": true,
  "message": "Lấy danh sách thành công",
  "data": {
    "content": [],
    "page": 1,
    "size": 20,
    "totalElements": 0,
    "totalPages": 0
  }
}
```
- `page` bắt đầu từ `1` (1-based index).
- `size` mặc định `20`, tối đa `100`.

### 1.4 Khuôn dạng Response lỗi (`ApiErrorResponse`)
Đồng bộ với `com.example.bluemoon.response.ApiErrorResponse` (`@JsonInclude(JsonInclude.Include.NON_NULL)`) và `ApiError` trong `frontend2/src/api/http.js`:
```json
{
  "success": false,
  "code": "ERROR_CODE",
  "message": "Thông báo lỗi tiếng Việt hiển thị cho người dùng",
  "errors": {
    "fieldName": "Thông báo lỗi cụ thể của trường input"
  },
  "details": {
    "key": "Thông tin nghiệp vụ bổ sung"
  }
}
```

### 1.5 Quy ước Thời gian & Số liệu
- **Ngày (`LocalDate`)**: `yyyy-MM-dd` (múi giờ nghiệp vụ `Asia/Ho_Chi_Minh`).
- **Thời điểm (`Instant`)**: ISO-8601 UTC (ví dụ: `2026-12-03T05:30:00Z`).
- **Tiền tệ (VND)**: Số nguyên hoặc `BigDecimal` làm tròn `HALF_UP` về VND.

---

## 2. Enum & Schema dữ liệu dùng chung

### 2.1 Enum mới bổ sung

| Enum | Giá trị hợp lệ | Ý nghĩa |
| :--- | :--- | :--- |
| `NotificationType` | `FEE_NOTICE`, `DEBT_REMINDER`, `MAINTENANCE`, `UTILITY`, `SECURITY`, `GENERAL` | Loại thông báo (`FEE_NOTICE`: Thông báo phí hàng tháng, `DEBT_REMINDER`: Nhắc nợ, `MAINTENANCE`: Bảo trì, `UTILITY`: Điện/Nước, `SECURITY`: Trật tự an ninh, `GENERAL`: Thông báo chung) |
| `NotificationPriority` | `IMPORTANT`, `NORMAL` | Mức độ quan trọng (US-27 AC4: thông báo phí, nhắc nợ, cắt điện/nước, bảo trì thuộc nhóm `IMPORTANT`) |
| `NotificationTargetType` | `SINGLE_HOUSEHOLD`, `HOUSEHOLD_GROUP`, `BY_FLOOR`, `ALL_HOUSEHOLDS` | Phạm vi đối tượng nhận thông báo (US-26) |
| `NotificationDeliveryStatus` | `SENT`, `FAILED`, `SKIPPED` | Trạng thái gửi đến từng hộ (`SKIPPED` khi hộ thiếu thông tin liên hệ/tài khoản) |
| `NotificationBatchStatus` | `COMPLETED`, `PARTIAL_FAILURE`, `FAILED` | Trạng thái tổng thể của một đợt gửi thông báo |

### 2.2 Bảng mã lỗi (`GlobalExceptionHandler` & `http.js`)

| HTTP | `code` | Khi nào xảy ra | Cấu trúc payload bổ sung |
| :---: | :--- | :--- | :--- |
| **400** | `VALIDATION_ERROR` | Thiếu trường bắt buộc, nội dung rỗng, danh sách hộ rỗng khi chọn `HOUSEHOLD_GROUP`, sai tham số query | `errors: { field: "message" }` |
| **401** | `UNAUTHORIZED` | Thiếu header `Authorization: Bearer ...` | Chỉ `success`, `code`, `message` |
| **401** | `TOKEN_INVALID` | JWT hết hạn, không hợp lệ, tài khoản bị khóa hoặc vừa đổi mật khẩu | Chỉ `success`, `code`, `message` |
| **403** | `FORBIDDEN` | Không đủ quyền (ví dụ: Cư dân gọi API gửi thông báo chung, hoặc xem thông báo/công nợ/QR của hộ khác) | Chỉ `success`, `code`, `message` |
| **404** | `NOT_FOUND` | Không tìm thấy kỳ thu, đợt gửi thông báo, thông báo hoặc cấu hình tài khoản ngân hàng | Chỉ `success`, `code`, `message` |
| **409** | `ALREADY_NOTIFIED` | **US-24 AC4**: Kỳ thu đã được phát thông báo thu phí hàng tháng trước đó (tránh gửi trùng) | `details: { billingPeriodId, batchId, sentAt }` |
| **422** | `PERIOD_NOT_GENERATED` | **US-24 AC3**: Kỳ thu chưa lập danh sách khoản phải thu nên chưa thể phát thông báo | `details: { billingPeriodId }` |
| **422** | `NO_OVERDUE_HOUSEHOLDS` | **US-25 AC3**: Không có hộ nào còn nợ / quá hạn khoản bắt buộc để nhắc nợ | `details: { billingPeriodId }` |
| **422** | `RESIDENT_LINK_REQUIRED` | Tài khoản `RESIDENT` chưa gắn với nhân khẩu / hộ gia đình | Chỉ `success`, `code`, `message` |
| **422** | `HOUSEHOLD_INACTIVE` | Hộ gia đình đã ngừng hoạt động | `details: { householdId }` |
| **422** | `NO_TARGET_HOUSEHOLDS` | Không tìm thấy hộ gia đình hợp lệ nào theo bộ lọc đối tượng gửi | Chỉ `success`, `code`, `message` |

---

## 3. Đề xuất bổ sung Database Schema (PostgreSQL)

Để triển khai US-21, 24, 25, 26, 27 đồng bộ với `docs/Script_create_database.md`:

```sql
-- 1. Cấu hình tài khoản ngân hàng & mã QR tĩnh của Ban quản trị (US-21)
CREATE TABLE bank_payment_config (
    id              BIGINT GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    bank_code       VARCHAR(30)  NOT NULL,
    bank_name       VARCHAR(150) NOT NULL,
    account_number  VARCHAR(50)  NOT NULL,
    account_holder  VARCHAR(150) NOT NULL,
    qr_image_url    TEXT         NOT NULL,
    syntax_template VARCHAR(100) NOT NULL DEFAULT '{APARTMENT_NO} {PERIOD_CODE}',
    is_active       BOOLEAN      NOT NULL DEFAULT TRUE,
    updated_by      BIGINT       REFERENCES app_user (id) ON DELETE RESTRICT,
    updated_at      TIMESTAMPTZ  NOT NULL DEFAULT CURRENT_TIMESTAMP
);

-- 2. Đợt phát hành thông báo (lưu lịch sử gửi của BQT/Kế toán - US-24, 25, 26)
CREATE TABLE notification_batch (
    id                BIGINT GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    type              VARCHAR(30)  NOT NULL
                      CHECK (type IN ('FEE_NOTICE', 'DEBT_REMINDER', 'MAINTENANCE', 'UTILITY', 'SECURITY', 'GENERAL')),
    priority          VARCHAR(20)  NOT NULL DEFAULT 'IMPORTANT'
                      CHECK (priority IN ('IMPORTANT', 'NORMAL')),
    title             VARCHAR(200) NOT NULL,
    content           TEXT         NOT NULL,
    target_type       VARCHAR(30)  NOT NULL
                      CHECK (target_type IN ('SINGLE_HOUSEHOLD', 'HOUSEHOLD_GROUP', 'BY_FLOOR', 'ALL_HOUSEHOLDS')),
    billing_period_id BIGINT       REFERENCES billing_period (id) ON DELETE RESTRICT,
    status            VARCHAR(20)  NOT NULL DEFAULT 'COMPLETED'
                      CHECK (status IN ('COMPLETED', 'PARTIAL_FAILURE', 'FAILED')),
    total_targets     INTEGER      NOT NULL DEFAULT 0,
    sent_count        INTEGER      NOT NULL DEFAULT 0,
    failed_count      INTEGER      NOT NULL DEFAULT 0,
    skipped_count     INTEGER      NOT NULL DEFAULT 0,
    created_by        BIGINT       NOT NULL REFERENCES app_user (id) ON DELETE RESTRICT,
    created_at        TIMESTAMPTZ  NOT NULL DEFAULT CURRENT_TIMESTAMP
);

-- Tránh gửi trùng thông báo thu phí hàng tháng cho cùng 1 kỳ (US-24 AC4)
CREATE UNIQUE INDEX uq_notif_batch_fee_period
    ON notification_batch (billing_period_id)
    WHERE type = 'FEE_NOTICE' AND billing_period_id IS NOT NULL;

-- 3. Chi tiết thông báo gửi tới từng hộ gia đình (US-24, 25, 26, 27)
CREATE TABLE household_notification (
    id                BIGINT GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    batch_id          BIGINT       NOT NULL REFERENCES notification_batch (id) ON DELETE CASCADE,
    household_id      BIGINT       NOT NULL REFERENCES household (id) ON DELETE RESTRICT,
    type              VARCHAR(30)  NOT NULL,
    priority          VARCHAR(20)  NOT NULL DEFAULT 'IMPORTANT',
    title             VARCHAR(200) NOT NULL,
    content           TEXT         NOT NULL,
    amount_due        NUMERIC(14, 2),
    due_date          DATE,
    delivery_status   VARCHAR(20)  NOT NULL DEFAULT 'SENT'
                      CHECK (delivery_status IN ('SENT', 'FAILED', 'SKIPPED')),
    failure_reason    VARCHAR(255),
    is_read           BOOLEAN      NOT NULL DEFAULT FALSE,
    read_at           TIMESTAMPTZ,
    sent_at           TIMESTAMPTZ,
    created_at        TIMESTAMPTZ  NOT NULL DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT uq_batch_household UNIQUE (batch_id, household_id)
);

CREATE INDEX idx_hn_household_created ON household_notification (household_id, created_at DESC);
CREATE INDEX idx_hn_household_unread  ON household_notification (household_id, is_read) WHERE delivery_status = 'SENT';
```

---

## 4. Ma trận phân quyền (`SecurityConfig.java`)

| US | Method | Endpoint | Công khai | `BQT` | `ACCOUNTANT` | `RESIDENT` | `AUTHORITY` |
| :---: | :---: | :--- | :---: | :---: | :---: | :---: | :---: |
| US-21 | GET | `/me/payment-info` | ❌ | ❌ | ❌ | ✅ | ❌ |
| US-21 | GET | `/payment-settings/bank-transfer` | ❌ | ✅ | ✅ | ❌ | ❌ |
| US-21 | PUT | `/payment-settings/bank-transfer` | ❌ | ✅ | ❌ | ❌ | ❌ |
| US-24 | POST | `/billing-periods/{id}/notifications/fee-notices` | ❌ | ✅ | ✅ | ❌ | ❌ |
| US-25 | POST | `/billing-periods/{id}/notifications/debt-reminders` | ❌ | ✅ | ✅ | ❌ | ❌ |
| US-26 | POST | `/notifications/broadcast` | ❌ | ✅ | ❌ | ❌ | ❌ |
| US-24,25,26 | GET | `/notifications/batches` | ❌ | ✅ | ✅ | ❌ | ❌ |
| US-24,25,26 | GET | `/notifications/batches/{batchId}` | ❌ | ✅ | ✅ | ❌ | ❌ |
| US-24,25,26 | GET | `/notifications/batches/{batchId}/deliveries` | ❌ | ✅ | ✅ | ❌ | ❌ |
| US-25 | POST | `/notifications/batches/{batchId}/retry` | ❌ | ✅ | ✅ | ❌ | ❌ |
| US-27 | GET | `/me/notifications` | ❌ | ❌ | ❌ | ✅ | ❌ |
| US-27 | GET | `/me/notifications/{id}` | ❌ | ❌ | ❌ | ✅ | ❌ |
| US-27 | PATCH | `/me/notifications/{id}/read` | ❌ | ❌ | ❌ | ✅ | ❌ |
| US-27 | PATCH | `/me/notifications/read-all` | ❌ | ❌ | ❌ | ✅ | ❌ |

---

## 5. Đặc tả chi tiết Endpoint theo User Story

### 5.1 US-21: Thông tin tài khoản ngân hàng & Mã QR tĩnh (`MePaymentController`, `PaymentConfigController`)

#### 1. `GET /me/payment-info` (`RESIDENT`)
Lấy thông tin chuyển khoản ngân hàng, ảnh mã QR tĩnh của Ban quản trị và cú pháp chuyển khoản chuẩn hóa cho căn hộ của cư dân đang đăng nhập.

- **Query Parameters**:
  - `billingPeriodId` (*optional, Long*): Nếu không truyền, mặc định lấy kỳ thu mở gần nhất có khoản phải thu hoặc tổng dư nợ hiện tại của hộ.
  - `householdId` (*optional, Long*): Nếu cư dân cố tình truyền `householdId` khác với hộ của mình $\rightarrow$ trả `403 FORBIDDEN` (**AC3**).
- **Xử lý nghiệp vụ**:
  - Tự động xác định `householdId` từ `currentUser` (**AC3**).
  - Tính tổng số tiền còn nợ trong kỳ (`outstandingAmount`).
  - Nếu `outstandingAmount == 0` (**AC2**): Trả `200 OK` với `allPaid: true`, `message: "Căn hộ đã hoàn thành đóng phí kỳ này, không còn khoản nợ cần thanh toán"`, `qrImageUrl: null`, `transferSyntax: null`.
  - Nếu `outstandingAmount > 0` (**AC1, AC4**): Sinh cú pháp chuẩn hóa theo định dạng `[Mã Căn Hộ] [Kỳ thu]`, ví dụ: `A101 KY_2026_11`.
- **Response `200 OK` (Khi còn nợ phí - AC1, AC4)**:
```json
{
  "success": true,
  "message": "Lấy thông tin chuyển khoản thành công",
  "data": {
    "householdId": 1,
    "householdCode": "H001",
    "apartmentNo": "A101",
    "billingPeriodId": 5,
    "billingPeriodCode": "KY_2026_11",
    "billingPeriodName": "Kỳ thu tháng 11/2026",
    "allPaid": false,
    "outstandingAmount": 850000,
    "bankInfo": {
      "bankCode": "VCB",
      "bankName": "Ngân hàng TMCP Ngoại Thương Việt Nam (Vietcombank)",
      "accountNumber": "1029384756",
      "accountHolder": "BAN QUAN TRI CHUNG CU BLUEMOON",
      "qrImageUrl": "https://cdn.bluemoon.local/qr/bqt-static-qr.png"
    },
    "transferSyntax": "A101 KY_2026_11",
    "note": "Vui lòng giữ nguyên cú pháp chuyển khoản để Ban quản trị đối soát chính xác."
  }
}
```
- **Response `200 OK` (Khi đã hoàn thành đóng phí - AC2)**:
```json
{
  "success": true,
  "message": "Căn hộ đã hoàn thành đóng phí kỳ này, không còn khoản nợ cần thanh toán",
  "data": {
    "householdId": 1,
    "householdCode": "H001",
    "apartmentNo": "A101",
    "billingPeriodId": 5,
    "billingPeriodCode": "KY_2026_11",
    "billingPeriodName": "Kỳ thu tháng 11/2026",
    "allPaid": true,
    "outstandingAmount": 0,
    "bankInfo": null,
    "transferSyntax": null,
    "note": "Căn hộ đã hoàn thành đóng phí kỳ này, không còn khoản nợ cần thanh toán."
  }
}
```
- **Lỗi**: `401 UNAUTHORIZED`, `403 FORBIDDEN` (truy cập hộ khác), `404 NOT_FOUND` (chưa cấu hình tài khoản ngân hàng hoặc kỳ thu không tồn tại), `422 RESIDENT_LINK_REQUIRED`.

#### 2. `GET /payment-settings/bank-transfer` (`BQT`, `ACCOUNTANT`) & `PUT /payment-settings/bank-transfer` (`BQT`)
Xem và cập nhật thông tin tài khoản nhận tiền + URL ảnh mã QR tĩnh của Ban quản trị.
- **Request Body (`PUT`)**:
```json
{
  "bankCode": "VCB",
  "bankName": "Vietcombank",
  "accountNumber": "1029384756",
  "accountHolder": "BAN QUAN TRI CHUNG CU BLUEMOON",
  "qrImageUrl": "https://cdn.bluemoon.local/qr/bqt-static-qr.png"
}
```
- **Validation**: Tất cả các trường `@NotBlank`.
- **Response `200 OK`**: Trả về `BankPaymentConfigResponse`.

---

### 5.2 US-24: Phát thông báo số tiền cần đóng hàng tháng (`BillingNotificationController`)

#### 1. `POST /billing-periods/{id}/notifications/fee-notices` (`ACCOUNTANT`, `BQT`)
Tự động tạo và gửi thông báo số tiền cần đóng hàng tháng cho toàn bộ các hộ có khoản phải thu bắt buộc trong kỳ.

- **Path Parameter**: `id` (`Long`, ID của `billing_period`).
- **Request Body** (*optional*):
```json
{
  "customMessage": "Kính mời Quý cư dân thanh toán đúng hạn trước ngày 25 hàng tháng."
}
```
- **Xử lý nghiệp vụ**:
  1. Kiểm tra `billingPeriod`: Nếu không tồn tại $\rightarrow$ `404 NOT_FOUND`.
  2. Kiểm tra đã lập danh sách thu chưa (`generatedAt != null`): Nếu chưa $\rightarrow$ `422 PERIOD_NOT_GENERATED` (**AC3**).
  3. Kiểm tra đã phát thông báo `FEE_NOTICE` cho kỳ này chưa: Nếu đã gửi $\rightarrow$ `409 ALREADY_NOTIFIED` (**AC4** - chống gửi trùng).
  4. Tổng hợp số tiền phải đóng (`totalAmountDue`) và hạn nộp (`dueDate`) của từng hộ `ACTIVE` trong kỳ (**AC1**).
  5. Kiểm tra thông tin liên hệ của hộ (tài khoản `RESIDENT` đang `active` gắn với hộ, hoặc `email`/`phone` của chủ hộ/tài khoản). Hộ thiếu thông tin liên hệ được ghi nhận vào `skippedHouseholds` với trạng thái `SKIPPED` (**AC2**).
  6. Lưu `notification_batch` và `household_notification` cho từng hộ.
- **Response `201 Created`**:
```json
{
  "success": true,
  "message": "Đã phát thông báo thu phí kỳ KY_2026_11",
  "data": {
    "batchId": 12,
    "type": "FEE_NOTICE",
    "priority": "IMPORTANT",
    "billingPeriodId": 5,
    "billingPeriodCode": "KY_2026_11",
    "status": "PARTIAL_FAILURE",
    "totalTargets": 120,
    "sentCount": 118,
    "failedCount": 0,
    "skippedCount": 2,
    "skippedHouseholds": [
      {
        "householdId": 45,
        "householdCode": "H045",
        "apartmentNo": "B204",
        "reason": "MISSING_CONTACT",
        "detail": "Hộ chưa có tài khoản cư dân hoặc thông tin liên hệ"
      }
    ],
    "createdAt": "2026-12-03T06:00:00Z"
  }
}
```
- **Lỗi**: `403 FORBIDDEN`, `404 NOT_FOUND`, `409 ALREADY_NOTIFIED`, `422 PERIOD_NOT_GENERATED`.

---

### 5.3 US-25: Gửi thông báo nhắc nợ các hộ còn tồn đọng phí (`BillingNotificationController`)

#### 1. `POST /billing-periods/{id}/notifications/debt-reminders` (`ACCOUNTANT`, `BQT`)
Gửi thông báo nhắc nợ đến các hộ chưa hoàn thành đóng các khoản **bắt buộc** (sắp đến hạn hoặc đã quá hạn).

- **Path Parameter**: `id` (`Long`, ID của `billing_period`).
- **Request Body** (*optional*):
```json
{
  "overdueOnly": true,
  "customMessage": "Quý hộ vui lòng hoàn tất thanh toán các khoản phí còn tồn đọng."
}
```
  - `overdueOnly` (*Boolean, mặc định `true`*): `true` chỉ nhắc các hộ đã quá hạn (`dueDate < today` và `outstandingAmount > 0`); `false` nhắc toàn bộ hộ còn dư nợ bắt buộc trong kỳ.
- **Xử lý nghiệp vụ**:
  1. Kiểm tra `billingPeriod` tồn tại và đã lập danh sách (`generatedAt != null` $\rightarrow$ không thì `422 PERIOD_NOT_GENERATED`).
  2. Lọc các hộ có tổng dư nợ bắt buộc $> 0$ (tuyệt đối **không gửi cho hộ đã nộp đủ** - **AC4**, và **không tính khoản tự nguyện `VOLUNTARY`**).
  3. Nếu danh sách hộ cần nhắc rỗng $\rightarrow$ trả `422 NO_OVERDUE_HOUSEHOLDS` ("Không có hộ nào quá hạn hoặc còn nợ phí cần nhắc") (**AC3**).
  4. Thực hiện gửi và ghi nhận kết quả từng hộ (`SENT`, `FAILED`, `SKIPPED`) (**AC1, AC2**).
- **Response `201 Created`**:
```json
{
  "success": true,
  "message": "Đã gửi thông báo nhắc nợ",
  "data": {
    "batchId": 15,
    "type": "DEBT_REMINDER",
    "priority": "IMPORTANT",
    "billingPeriodId": 5,
    "billingPeriodCode": "KY_2026_11",
    "status": "PARTIAL_FAILURE",
    "totalTargets": 25,
    "sentCount": 23,
    "failedCount": 1,
    "skippedCount": 1,
    "failedHouseholds": [
      {
        "householdId": 18,
        "householdCode": "H018",
        "apartmentNo": "A205",
        "reason": "DELIVERY_CHANNEL_ERROR",
        "detail": "Lỗi kết nối kênh gửi thông báo"
      }
    ],
    "skippedHouseholds": [
      {
        "householdId": 45,
        "householdCode": "H045",
        "apartmentNo": "B204",
        "reason": "MISSING_CONTACT",
        "detail": "Hộ chưa có thông tin liên hệ"
      }
    ],
    "createdAt": "2026-12-03T06:15:00Z"
  }
}
```

#### 2. `POST /notifications/batches/{batchId}/retry` (`ACCOUNTANT`, `BQT`)
Gửi lại cho các hộ có `deliveryStatus == 'FAILED'` trong một đợt gửi thông báo (**US-25 AC2**).
- **Response `200 OK`**: Trả về `NotificationBatchResponse` với số lượng `sentCount` và `failedCount` được cập nhật.
- **Lỗi**: `404 NOT_FOUND`, `422 NO_TARGET_HOUSEHOLDS` (nếu đợt đó không còn hộ nào ở trạng thái `FAILED`).

---

### 5.4 US-26: Gửi thông báo chung của tòa nhà & Xem lịch sử gửi (`NotificationController`)

#### 1. `POST /notifications/broadcast` (`BQT` — chỉ Ban quản trị, `RESIDENT`/`ACCOUNTANT` bị chặn `403 FORBIDDEN`)
Ban quản trị soạn và gửi thông báo chung (bảo trì thang máy, cắt điện/nước, trật tự an ninh, thông báo chung) tới 1 hộ, nhóm hộ, theo tầng, hoặc toàn bộ tòa nhà.

- **Request Body (`BroadcastNotificationRequest`)**:
```json
{
  "type": "UTILITY",
  "priority": "IMPORTANT",
  "title": "Thông báo lịch cắt nước bảo trì bể ngầm",
  "content": "Ban quản trị thông báo tạm ngưng cấp nước từ 09:00 đến 14:00 ngày 05/12/2026 để vệ sinh bể nước.",
  "targetType": "HOUSEHOLD_GROUP",
  "householdIds": [1, 2, 3],
  "floors": null
}
```
- **Validation Rules (AC1, AC2, AC3)**:
  - `type`: `@NotNull`, thuộc `MAINTENANCE | UTILITY | SECURITY | GENERAL` (không dùng `FEE_NOTICE`/`DEBT_REMINDER` ở endpoint này).
  - `priority`: optional, mặc định `IMPORTANT` cho `MAINTENANCE`, `UTILITY`, `SECURITY`; `NORMAL` hoặc `IMPORTANT` cho `GENERAL`.
  - `title`: `@NotBlank`, tối đa 200 ký tự.
  - `content`: `@NotBlank`, tối đa 5000 ký tự (**AC3**).
  - `targetType`: `@NotNull` (`SINGLE_HOUSEHOLD`, `HOUSEHOLD_GROUP`, `BY_FLOOR`, `ALL_HOUSEHOLDS`).
  - Ràng buộc đối tượng nhận (**AC3, AC5**):
    - Nếu `targetType == SINGLE_HOUSEHOLD` hoặc `HOUSEHOLD_GROUP`: bắt buộc `householdIds` không rỗng (`errors.householdIds`).
    - Nếu `targetType == BY_FLOOR`: bắt buộc `floors` không rỗng (`errors.floors`).
- **Response `201 Created`**: Trả về `NotificationBatchResponse` (gồm `batchId`, `type`, `priority`, `title`, `targetType`, `totalTargets`, `sentCount`, `failedCount`, `skippedCount`, `createdAt`).
- **Lỗi**: `400 VALIDATION_ERROR`, `403 FORBIDDEN` (AC4), `422 NO_TARGET_HOUSEHOLDS`.

#### 2. `GET /notifications/batches` (`BQT`, `ACCOUNTANT`)
Xem lịch sử các đợt thông báo đã phát hành (hỗ trợ US-24 AC4, US-25, US-26 AC1).
- **Query Parameters**: `type`, `billingPeriodId`, `status`, `page` (1), `size` (20). Sắp xếp `createdAt` DESC.
- **Response `200 OK`**: `PageResponse<NotificationBatchSummaryResponse>`.

#### 3. `GET /notifications/batches/{batchId}` & `GET /notifications/batches/{batchId}/deliveries` (`BQT`, `ACCOUNTANT`)
Xem chi tiết đợt gửi và danh sách trạng thái gửi tới từng hộ (`SENT` / `FAILED` / `SKIPPED`, lý do lỗi, thời điểm đọc).
- **Query Parameters cho `/deliveries`**: `deliveryStatus`, `keyword` (`householdCode`/`apartmentNo`), `page` (1), `size` (20).
- **Response `200 OK`**: `NotificationBatchDetailResponse` / `PageResponse<NotificationDeliveryItemResponse>`.

---

### 5.5 US-27: Cư dân xem danh sách thông báo (`MeNotificationController`)

#### 1. `GET /me/notifications` (`RESIDENT`)
Cư dân xem danh sách thông báo gửi đến hộ gia đình của mình, mặc định sắp xếp mới nhất trước (`createdAt DESC`).

- **Query Parameters**:
  - `importantOnly` (*optional, Boolean*, mặc định `true`): **AC4** — Mặc định chỉ trả các thông báo loại quan trọng (`priority = IMPORTANT`, bao gồm phí, nhắc nợ, cắt điện/nước, bảo trì, an ninh); truyền `false` nếu muốn xem cả thông báo `NORMAL`.
  - `type` (*optional, `NotificationType`*): Lọc theo loại thông báo.
  - `unreadOnly` (*optional, Boolean*, mặc định `false`): Chỉ lấy thông báo chưa đọc.
  - `page` (*optional, Integer*, mặc định `1`).
  - `size` (*optional, Integer*, mặc định `20`, tối đa `100`).
- **Xử lý nghiệp vụ**:
  - Chỉ trả các bản ghi `household_notification` thuộc `householdId` của cư dân đang đăng nhập và có `deliveryStatus = 'SENT'`.
  - Nếu không có thông báo nào (**AC2**): Trả `200 OK` với `content: []`, `totalElements: 0`, `message: "Chưa có thông báo"`.
- **Response `200 OK`**:
```json
{
  "success": true,
  "message": "Lấy danh sách thông báo thành công",
  "data": {
    "content": [
      {
        "id": 301,
        "type": "FEE_NOTICE",
        "priority": "IMPORTANT",
        "title": "Thông báo thu phí kỳ tháng 11/2026",
        "content": "Tổng số tiền cần đóng kỳ 11/2026 của căn hộ A101 là 850.000 VND. Hạn nộp: 2026-11-25.",
        "amountDue": 850000,
        "dueDate": "2026-11-25",
        "isRead": false,
        "readAt": null,
        "sentAt": "2026-12-03T06:00:00Z"
      }
    ],
    "page": 1,
    "size": 20,
    "totalElements": 1,
    "totalPages": 1
  }
}
```

#### 2. `GET /me/notifications/{id}` (`RESIDENT`)
Xem chi tiết một thông báo gửi đến hộ mình.
- **Bảo mật (AC3)**: Nếu thông báo thuộc về hộ khác $\rightarrow$ trả `403 FORBIDDEN` ("Bạn không có quyền xem thông báo của hộ gia đình khác"). Nếu ID không tồn tại $\rightarrow$ `404 NOT_FOUND`.
- **Response `200 OK`**: Trả về chi tiết `ResidentNotificationResponse`.

#### 3. `PATCH /me/notifications/{id}/read` & `PATCH /me/notifications/read-all` (`RESIDENT`)
Đánh dấu 1 thông báo (hoặc tất cả thông báo của hộ mình) là đã đọc.
- **Response `200 OK`**: Trả về `ResidentNotificationResponse` (hoặc `{ "updatedCount": 5 }` với `read-all`).
- **Lỗi**: `403 FORBIDDEN` (nếu mở thông báo của hộ khác), `404 NOT_FOUND`.

---

## 6. Hướng dẫn đồng bộ code cho Backend & Frontend

### 6.1 Dành cho Backend (`backend/`)
1. **Controllers**:
   - Tạo `PaymentConfigController` (`/payment-settings/bank-transfer`) và thêm `GET /me/payment-info` vào `MeController` (hoặc `MePaymentController`).
   - Tạo `BillingNotificationController` (`/billing-periods/{id}/notifications/...`).
   - Tạo `NotificationController` (`/notifications/...`).
   - Tạo `MeNotificationController` (`/me/notifications/...`).
2. **Exceptions (`com.example.bluemoon.exception`)**:
   - Tái sử dụng `PeriodNotGeneratedException` (`422 PERIOD_NOT_GENERATED`), `HouseholdInactiveException`, `ResidentLinkRequiredException`, `ResourceNotFoundException`.
   - Bổ sung `AlreadyNotifiedException` (`409 ALREADY_NOTIFIED`), `NoOverdueHouseholdsException` (`422 NO_OVERDUE_HOUSEHOLDS`), `NoTargetHouseholdsException` (`422 NO_TARGET_HOUSEHOLDS`) vào `GlobalExceptionHandler`.
3. **Security (`SecurityConfig.java`)**:
   - Khai báo `requestMatchers` theo đúng bảng phân quyền tại Mục 4.

### 6.2 Dành cho Frontend (`frontend2/src/api/`)
1. **Cập nhật từ điển thông báo lỗi trong `http.js`**:
```javascript
ALREADY_NOTIFIED: "Kỳ thu này đã được phát thông báo trước đó.",
NO_OVERDUE_HOUSEHOLDS: "Không có hộ nào quá hạn hoặc còn nợ phí cần nhắc.",
NO_TARGET_HOUSEHOLDS: "Không có hộ gia đình hợp lệ nào thuộc đối tượng đã chọn.",
```
2. **Bổ sung API services trong `services.js`**:
```javascript
export const paymentConfigApi = {
  getBankTransfer: () => api.get("/payment-settings/bank-transfer"),
  updateBankTransfer: (data) => api.put("/payment-settings/bank-transfer", data),
};

export const mePaymentApi = {
  getPaymentInfo: (params, opts) => api.get("/me/payment-info", params, opts),
};

export const notificationApi = {
  sendFeeNotices: (periodId, data) =>
    api.post(`/billing-periods/${periodId}/notifications/fee-notices`, data || {}),
  sendDebtReminders: (periodId, data) =>
    api.post(`/billing-periods/${periodId}/notifications/debt-reminders`, data || {}),
  broadcast: (data) => api.post("/notifications/broadcast", data),
  listBatches: (params, opts) => api.get("/notifications/batches", params, opts),
  getBatch: (batchId, opts) => api.get(`/notifications/batches/${batchId}`, undefined, opts),
  getBatchDeliveries: (batchId, params, opts) =>
    api.get(`/notifications/batches/${batchId}/deliveries`, params, opts),
  retryBatch: (batchId) => api.post(`/notifications/batches/${batchId}/retry`),
};

export const meNotificationApi = {
  list: (params, opts) => api.get("/me/notifications", params, opts),
  get: (id, opts) => api.get(`/me/notifications/${id}`, undefined, opts),
  markRead: (id) => api.patch(`/me/notifications/${id}/read`),
  markAllRead: () => api.patch("/me/notifications/read-all"),
};
```
