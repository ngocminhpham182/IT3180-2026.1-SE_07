# Kiểm thử API – BlueMoon

> BlueMoon · nhánh sprint_2 · commit 9513525 kèm bản sửa lỗi ngày 22/12/2026 · chạy ngày 22/12/2026. Đặc tả API: [API_CONTRACT.md](../API_CONTRACT.md) (141 endpoint). Test case chức năng: [TEST_CASES.md](TEST_CASES.md). Kết quả chung: [TEST_REPORT.md](TEST_REPORT.md).

## 1. Phạm vi và cách làm

Kiểm thử API của BlueMoon gồm ba phần:

1. **Test tích hợp tự động** (mục 3): `ReportingApiIntegrationTest` gọi API qua MockMvc, đi qua `SecurityConfig`, controller, service và SQL thật trên H2 ở chế độ PostgreSQL. 23 test, bao phủ US-07, 28, 29, 30, 31, 32, 33, 34, 35, 36, 37.
2. **Bộ ca kiểm thử API thủ công** (mục 4): 48 ca chạy bằng curl hoặc Postman trên backend thật, tập trung vào mã lỗi và quy tắc nghiệp vụ của các user story chưa có test tích hợp (US-01 đến US-27).
3. **Ma trận phân quyền** (mục 5): kết quả mong đợi của từng endpoint với từng vai trò, lấy từ `SecurityConfig.java`.

Trạng thái ngày 22/12/2026: phần 1 đã chạy, 23/23 đạt. Phần 2 và 3 **chưa thực thi** đầy đủ; ngày 22/12/2026 mới có một lượt kiểm tra nhanh 38 lời gọi trên backend nối PostgreSQL 17.2 (đăng nhập 11 tài khoản mẫu, 5 trường hợp 403, 1 trường hợp 401, tìm kiếm không dấu, tạo khoản thu và tạo trùng mã), tất cả đúng mong đợi.

## 2. Chuẩn bị

### 2.1 Chạy backend

Làm theo [DEVELOPMENT_SETUP.md](../DEVELOPMENT_SETUP.md). Backend chạy ở `http://localhost:8080`, không có context path. Flyway tạo schema và nạp dữ liệu mẫu ở lần khởi động đầu.

### 2.2 Lấy token

```bash
BASE=http://localhost:8080
TOKEN=$(curl -s -X POST "$BASE/auth/login" \
  -H "Content-Type: application/json" \
  -d '{"username":"haian","password":"<mật khẩu trong docs/database/account.json>"}' \
  | python -c "import sys,json; print(json.load(sys.stdin)['data']['accessToken'])")

curl -s "$BASE/me" -H "Authorization: Bearer $TOKEN"
```

Tài khoản dùng cho từng vai trò: `haian` (BQT), `mailan` (ACCOUNTANT), `vanan` (RESIDENT, hộ 2_207), `vanthang` (AUTHORITY). Token hết hạn sau 8 giờ.

### 2.3 Những gì cần kiểm ở mỗi phản hồi

| Tình huống | Kiểm |
|---|---|
| Thành công | HTTP 200 (đọc, cập nhật), 201 (tạo), 204 (xóa, đổi mật khẩu, đăng xuất); body `{ "success": true, "message": "...", "data": ... }` |
| Lỗi | HTTP theo bảng mã lỗi; body `{ "success": false, "code": "...", "message": "...", "errors": {...}, "details": {...} }`; `errors` là map tên trường → thông điệp |
| Phân trang | `data` có `content`, `page` (bắt đầu từ 1), `size`, `totalElements`, `totalPages` |
| Xuất file | `Content-Type` đúng định dạng, có `Content-Disposition` với `filename*`, `Cache-Control: no-store` |
| Không token | 401 `UNAUTHORIZED` |
| Sai vai trò | 403 `FORBIDDEN` |

Bảng mã lỗi đầy đủ: [API_CONTRACT.md mục 3](../API_CONTRACT.md).

## 3. Test tích hợp tự động

Chạy:

```bash
cd backend
./mvnw test -Dtest=ReportingApiIntegrationTest
```

Lớp test tự tắt Flyway vì script V1 dùng cú pháp riêng của PostgreSQL, không chạy được trên H2. Kết quả ngày 22/12/2026: 23/23 đạt.

| Mã | US | API | Nội dung kiểm | Kết quả |
|---|---|---|---|---|
| INT-01 | US-34 | GET /dashboard/fee-overview | Tổng quan kỳ trả đúng đã thu, còn thiếu và tỷ lệ hoàn thành. | ĐẠT |
| INT-02 | US-34 | GET /dashboard/fee-overview | Kỳ không có giao dịch trả 200 với số liệu bằng 0. | ĐẠT |
| INT-03 | US-34 | GET /dashboard/** | Cư dân và cơ quan chức năng nhận 403; không token nhận 401. | ĐẠT |
| INT-04 | US-34 | GET /dashboard/fee-statistics | Thống kê theo tháng và năm bằng tổng dữ liệu gốc. | ĐẠT |
| INT-05 | US-35 | GET /reports/fee-collection | Báo cáo tổng hợp khớp tổng phiếu thu. | ĐẠT |
| INT-06 | US-35 | GET /reports/fee-collection?type=… | Ba loại báo cáo còn lại khớp số liệu. | ĐẠT |
| INT-07 | US-35 | GET /reports/fee-collection | Khoảng ngày sai trả 400 VALIDATION_ERROR; vai trò không được phép trả 403. | ĐẠT |
| INT-08 | US-35 | GET /reports/fee-collection/export | Xuất XLSX và PDF đúng Content-Type, có X-Export-Id và ghi report_access_log. | ĐẠT |
| INT-09 | US-36 | GET /donation-campaigns/{id}/statistics | Tổng tiền đợt bằng tổng các khoản đã ghi. | ĐẠT |
| INT-10 | US-36 | POST /donation-campaigns/{id}/handovers | Đợt chưa có đóng góp trả NO_DONATIONS; đợt còn mở trả CAMPAIGN_NOT_ENDED. | ĐẠT |
| INT-11 | US-36 | POST …/handovers, GET /donation-handovers/{id}/export, PATCH …/cancel | Lập biên bản chính thức, xuất PDF, hủy có lý do. | ĐẠT |
| INT-12 | US-37 | GET /authority/reports/residence | Tổng hợp cư trú theo hộ và theo tầng. | ĐẠT |
| INT-13 | US-37 | GET /authority/reports/residence | Hộ/tầng không tồn tại, vai trò sai, ngày tương lai đều bị từ chối đúng mã. | ĐẠT |
| INT-14 | US-37 | GET /authority/reports/residence?detailLevel=PERSONAL | Xem chi tiết cá nhân phải có mục đích và được ghi nhật ký. | ĐẠT |
| INT-15 | US-37 | GET /authority/reports/movements, /fire-safety | Báo cáo biến động và PCCC trả dữ liệu đúng. | ĐẠT |
| INT-16 | US-37 | GET /authority/reports/dashboard | Thẻ cư trú đếm đúng trạng thái và biến động gần đây. | ĐẠT |
| INT-17 | US-33 | POST /me/feedbacks, GET /feedbacks, POST /feedbacks/{id}/responses, PATCH /feedbacks/{id}/status | Vòng đời góp ý từ gửi tới phản hồi; kiểm tra 403 cho vai trò sai. | ĐẠT |
| INT-18 | US-29 | PUT /utility-rates/{type}, PUT /billing-periods/{id}/utility-charges, GET …/import-template | Cấu hình đơn giá, nhập khoản thu hộ, lỗi dữ liệu, kỳ đóng, tải file mẫu. | ĐẠT |
| INT-19 | US-31, US-32 | POST /me/repair-requests, PATCH /repair-requests/{id}/status | NEW → IN_PROGRESS → DONE, lịch sử 3 dòng, chuyển sai trả INVALID_STATUS_TRANSITION, 403 cho vai trò sai. | ĐẠT |
| INT-20 | US-30 | POST /me/vehicles, PATCH /vehicles/{id}/status | Đăng ký chờ duyệt, trùng biển số trả 409, hộ khác và vai trò sai trả 403, duyệt và ngừng gửi. | ĐẠT |
| INT-21 | US-07 | GET /authority/residence/verify | Tra cứu theo CCCD và ghi report_access_log. | ĐẠT |
| INT-22 | US-28 | POST /billing-periods/{id}/utility-charges/parking/generate, PATCH /vehicles/{id}/status | Lập phí gửi xe từ xe ACTIVE, chạy lại không sinh trùng, đổi chỗ để xe. | ĐẠT |
| INT-23 | US-31 | POST /me/repair-requests/attachments, GET …/attachments/{id} | Tải ảnh, giới hạn ảnh, tài khoản cùng hộ xem được, hộ khác bị 403. | ĐẠT |

## 4. Ca kiểm thử API thủ công

Mỗi ca nêu request, vai trò gọi, dữ liệu và phản hồi mong đợi. Mã lỗi lấy từ API_CONTRACT.md. Các ca dưới đây chưa được thực thi từng ca một.

| Mã | Nhóm | Request | Vai trò | Dữ liệu | Phản hồi mong đợi | Kết quả |
|---|---|---|---|---|---|---|
| API-01 | Xác thực | `POST /auth/login` | Công khai | {"username":"haian","password":"<mật khẩu>"} | 200; `data.accessToken` khác rỗng, `tokenType = Bearer`, `expiresIn = 28800`, `data.user.roles` chứa `BQT`. | Chưa thực thi |
| API-02 | Xác thực | `POST /auth/login` | Công khai | Sai mật khẩu | 401 `INVALID_CREDENTIALS`, message 'Sai tài khoản hoặc mật khẩu'. | Chưa thực thi |
| API-03 | Xác thực | `POST /auth/login` | Công khai | username `khongco`; username `quochung` (đã khóa) | 401 `INVALID_CREDENTIALS` với cùng thông điệp như API-02, không lộ tài khoản có tồn tại hay bị khóa. | Chưa thực thi |
| API-04 | Xác thực | `POST /auth/login` | Công khai | Thiếu `password` | 400 `VALIDATION_ERROR`, có `errors.password`. | Chưa thực thi |
| API-05 | Xác thực | `GET /me` | Không token | – | 401 `UNAUTHORIZED`. | Chưa thực thi |
| API-06 | Xác thực | `GET /me` | Token sai chữ ký hoặc hết hạn | Sửa một ký tự cuối của token | 401 `TOKEN_INVALID`. | Chưa thực thi |
| API-07 | Hồ sơ | `PATCH /me/password` | Mọi vai trò | `oldPassword` sai | 400 `VALIDATION_ERROR`, `errors.oldPassword = 'Mật khẩu cũ không đúng'`. | Chưa thực thi |
| API-08 | Hồ sơ | `PATCH /me/password rồi GET /me bằng token cũ` | Mọi vai trò | Mật khẩu mới 8–128 ký tự, khác mật khẩu cũ và username | 204; token cấp trước khi đổi mật khẩu bị từ chối 401 `TOKEN_INVALID`; đăng nhập lại bằng mật khẩu mới thành công. | Chưa thực thi |
| API-09 | Tài khoản | `POST /users` | BQT | username `mailan` (đã có) | 409 `DUPLICATE`, `errors.username`. | Chưa thực thi |
| API-10 | Tài khoản | `PATCH /users/{id}/status` | BQT | id của chính mình, khóa tài khoản | 422 `SELF_LOCKOUT`. | Chưa thực thi |
| API-11 | Tài khoản | `POST /users/{id}/password-reset` | BQT | id của chính mình | 422 `SELF_RESET_NOT_ALLOWED`. | Chưa thực thi |
| API-12 | Căn hộ | `POST /apartments` | BQT | {"apartmentNo":"T1201","floor":12,"area":75.5} | 201; căn hộ mới xuất hiện ở GET /apartments. | Chưa thực thi |
| API-13 | Căn hộ | `POST /apartments` | BQT | apartmentNo `101`; floor 61; area 0 | 409 `DUPLICATE`; 400 `VALIDATION_ERROR` với `errors.floor`; 400 với `errors.area`. | Chưa thực thi |
| API-14 | Căn hộ | `POST /apartments` | ACCOUNTANT | Dữ liệu hợp lệ | 403 `FORBIDDEN` (kế toán chỉ được xem). | Chưa thực thi |
| API-15 | Hộ gia đình | `POST /households` | BQT | `householdCode` mới, `apartmentId` của căn chưa có hộ, `head` hợp lệ | 201; hộ ở trạng thái `ACTIVE`. | Chưa thực thi |
| API-16 | Hộ gia đình | `POST /households` | BQT | householdCode `1_101`; apartmentId của căn 101 | 409 `DUPLICATE` với `errors.householdCode` hoặc `errors.apartmentId`. | Chưa thực thi |
| API-17 | Hộ gia đình | `DELETE /households/{id}` | BQT | – | Không có endpoint xóa hộ nên request không thành công (không phải 2xx); chỉ đổi trạng thái qua PATCH /households/{id}/status. | Chưa thực thi |
| API-18 | Nhân khẩu | `POST /households/{id}/residents` | BQT | Hộ `INACTIVE` | 422 `HOUSEHOLD_INACTIVE`. | Chưa thực thi |
| API-19 | Nhân khẩu | `POST /residents/{id}/movements` | BQT | `TEMPORARY_ABSENCE`, ngày kết thúc trước ngày bắt đầu | Bị từ chối với lỗi dữ liệu ngày (mã 4xx), không lưu biến động. | Chưa thực thi |
| API-20 | Nhân khẩu | `POST /residents/{id}/movements` | BQT | Nhân khẩu `MOVED_OUT`, loại `TEMPORARY_ABSENCE` | 422 `RESIDENT_NOT_RESIDING`. | Chưa thực thi |
| API-21 | Nhân khẩu | `POST /residents/{id}/movements` | BQT | Chủ hộ `MOVE_OUT`, không gửi chủ hộ mới | 422 `HEAD_REQUIRED`, `details.candidates` liệt kê người có thể làm chủ hộ. | Chưa thực thi |
| API-22 | Tìm kiếm | `GET /search?keyword=do thi mai` | BQT, ACCOUNTANT | Không dấu | 200; kết quả có nhân khẩu 'Đỗ Thị Mai'. | Chưa thực thi |
| API-23 | Tìm kiếm | `GET /search?keyword=a` | BQT | 1 ký tự | 400 `VALIDATION_ERROR`. | Chưa thực thi |
| API-24 | Đề nghị cư dân | `POST /me/resident-requests` | RESIDENT | `residentId` của hộ khác | 403 `RESIDENT_NOT_IN_HOUSEHOLD`. | Chưa thực thi |
| API-25 | Đề nghị cư dân | `POST /me/resident-requests (hai lần cùng loại)` | RESIDENT | Đề nghị thứ hai khi đề nghị đầu còn `PENDING` | 409 `PENDING_REQUEST_EXISTS`, `details.requestId`. | Chưa thực thi |
| API-26 | Đề nghị cư dân | `POST /resident-requests/{id}/approve (hai lần)` | BQT | Duyệt lại đề nghị đã duyệt | 409 `REQUEST_NOT_PENDING`. | Chưa thực thi |
| API-27 | Khoản thu | `POST /fee-categories` | ACCOUNTANT | `PER_AREA`, `unitPrice = 0`; `dueDay = 31` | 400 `VALIDATION_ERROR` với `errors.unitPrice` / `errors.dueDay`. | Chưa thực thi |
| API-28 | Khoản thu | `PUT /fee-categories/{id}` | ACCOUNTANT | Đổi `calculationMethod` của FEE-QL (đã phát sinh công nợ) | 409 `HAS_TRANSACTIONS`, `details.suggestedAction = CREATE_NEW`. | Chưa thực thi |
| API-29 | Tính phí | `POST /fee-calculation/preview` | ACCOUNTANT | FEE-QL, hộ 1_101 | 200; số tiền 644000 (92 m² × 7000). | Chưa thực thi |
| API-30 | Kỳ thu | `POST /billing-periods` | ACCOUNTANT | Khoảng ngày trùng PERIOD-202612 | 422 `PERIOD_OVERLAP`. | Chưa thực thi |
| API-31 | Kỳ thu | `POST /billing-periods/{id}/generate` | ACCOUNTANT | PERIOD-202612 (đã lập) | 409 `ALREADY_GENERATED`. | Chưa thực thi |
| API-32 | Kỳ thu | `PATCH /billing-periods/{id}/status` | ACCOUNTANT | Đóng kỳ | 403 `FORBIDDEN` (chỉ BQT đóng/mở kỳ). | Chưa thực thi |
| API-33 | Thu tiền | `POST /payments/cash` | ACCOUNTANT | `amount` nhỏ hơn số còn thiếu, `expectedVersion` đúng | 201; khoản phải thu `PARTIALLY_PAID`; số còn thiếu giảm đúng số tiền. | Chưa thực thi |
| API-34 | Thu tiền | `POST /payments/cash` | ACCOUNTANT | `amount` lớn hơn số còn thiếu | 422 `INVALID_PAYMENT_AMOUNT`. | Chưa thực thi |
| API-35 | Thu tiền | `POST /payments/cash (gửi lại request cũ)` | ACCOUNTANT | `expectedVersion` cũ | 409 `VERSION_CONFLICT`; không sinh phiếu thu thứ hai. | Chưa thực thi |
| API-36 | Thu tiền | `POST /payments/cash` | ACCOUNTANT | Khoản thuộc kỳ `CLOSED` | 422 `PERIOD_CLOSED`. | Chưa thực thi |
| API-37 | Công nợ | `GET /billing-periods/{id}/household-debts` | ACCOUNTANT | Kỳ chưa lập danh sách | 422 `PERIOD_NOT_GENERATED`. | Chưa thực thi |
| API-38 | Tài chính cư dân | `GET /me/payments/{id}` | RESIDENT | id phiếu thu của hộ khác | 403 `FORBIDDEN`. | Chưa thực thi |
| API-39 | Đóng góp | `POST /donation-campaigns/{id}/donations` | ACCOUNTANT | Đợt đã đóng | 422 `CAMPAIGN_CLOSED`. | Chưa thực thi |
| API-40 | Thông báo | `POST /billing-periods/{id}/notifications/fee-notices (hai lần)` | ACCOUNTANT | Kỳ đã phát thông báo | 409 `ALREADY_NOTIFIED`. | Chưa thực thi |
| API-41 | Thông báo | `POST /billing-periods/{id}/notifications/debt-reminders` | ACCOUNTANT | Không có hộ quá hạn | 422 `NO_OVERDUE_HOUSEHOLDS`. | Chưa thực thi |
| API-42 | Thông báo | `POST /notifications/broadcast` | ACCOUNTANT | Dữ liệu hợp lệ | 403 `FORBIDDEN` (chỉ BQT gửi thông báo chung). | Chưa thực thi |
| API-43 | Thông báo | `GET /me/notifications/{id}` | RESIDENT | id thông báo của hộ khác | 403 `FORBIDDEN`. | Chưa thực thi |
| API-44 | Thu hộ | `PUT /billing-periods/{id}/utility-charges` | ACCOUNTANT | Sửa khoản thu hộ đã có tiền nộp | 409 `UTILITY_CHARGE_LOCKED`. | Chưa thực thi |
| API-45 | Góp ý | `POST /me/feedbacks (lần thứ 11 trong ngày)` | RESIDENT | Nội dung hợp lệ | 429 `FEEDBACK_LIMIT_EXCEEDED`, `details.limitPerDay = 10`. | Chưa thực thi |
| API-46 | Sửa chữa | `PATCH /repair-requests/{id}/status` | BQT | Yêu cầu `DONE` chuyển về `NEW` | 422 `INVALID_STATUS_TRANSITION`. | Chưa thực thi |
| API-47 | Báo cáo | `GET /reports/fee-collection/export?format=PDF` | ACCOUNTANT | Khoảng 01/12/2026–31/12/2026 | 200; `Content-Type: application/pdf`; có `Content-Disposition` và `X-Export-Id`. | Chưa thực thi |
| API-48 | Tra cứu CQCN | `GET /authority/residence/verify?keyword=001188056789` | AUTHORITY | CCCD của Đỗ Thị Mai | 200; trả đúng nhân khẩu; bảng `report_access_log` có thêm một dòng. | Chưa thực thi |

## 5. Ma trận phân quyền

Gọi từng endpoint bằng token của bốn vai trò và không có token. `2xx` nghĩa là được phép (mã cụ thể tùy thao tác và dữ liệu), `403` là bị từ chối vì sai vai trò, `401` là thiếu token. Với endpoint có tham số, dùng id tồn tại để tránh nhầm 404 với 403. `/health` chỉ có ở profile `docker`.

Các test tích hợp ở mục 3 đã kiểm 403 cho: `/dashboard/**`, `/reports/**`, `/authority/reports/**`, `/feedbacks/**`, `/me/feedbacks/**`, `/utility-rates`, `/billing-periods/*/utility-charges`, `/repair-requests/**`, `/vehicles/**`; và 401 cho `/dashboard/fee-overview`.

| # | US | Endpoint | BQT | ACCOUNTANT | RESIDENT | AUTHORITY | Không token |
|---|---|---|---|---|---|---|---|
| 1 | US-08 | `POST /auth/login` | 200 | 200 | 200 | 200 | 200 |
| 2 | US-08 | `POST /auth/logout` | 2xx | 2xx | 2xx | 2xx | 401 |
| 3 | US-10 | `GET /me` | 2xx | 2xx | 2xx | 2xx | 401 |
| 4 | US-10 | `PUT /me` | 2xx | 2xx | 2xx | 2xx | 401 |
| 5 | US-10 | `PATCH /me/password` | 2xx | 2xx | 2xx | 2xx | 401 |
| 6 | US-09 | `GET /roles` | 2xx | 403 | 403 | 403 | 401 |
| 7 | US-09 | `POST /users` | 2xx | 403 | 403 | 403 | 401 |
| 8 | US-09 | `GET /users` | 2xx | 403 | 403 | 403 | 401 |
| 9 | US-09 | `GET /users/{id}` | 2xx | 403 | 403 | 403 | 401 |
| 10 | US-09 | `PUT /users/{id}/roles` | 2xx | 403 | 403 | 403 | 401 |
| 11 | US-09 | `PATCH /users/{id}/status` | 2xx | 403 | 403 | 403 | 401 |
| 12 | US-09 | `POST /users/{id}/password-reset` | 2xx | 403 | 403 | 403 | 401 |
| 13 | US-01 | `POST /apartments` | 2xx | 403 | 403 | 403 | 401 |
| 14 | US-01 | `GET /apartments` | 2xx | 2xx | 403 | 403 | 401 |
| 15 | US-01 | `GET /apartments/{id}` | 2xx | 2xx | 403 | 403 | 401 |
| 16 | US-01 | `PUT /apartments/{id}` | 2xx | 403 | 403 | 403 | 401 |
| 17 | US-01 | `POST /households` | 2xx | 403 | 403 | 403 | 401 |
| 18 | US-01 | `GET /households` | 2xx | 2xx | 403 | 403 | 401 |
| 19 | US-01 | `GET /households/{id}` | 2xx | 2xx | 403 | 403 | 401 |
| 20 | US-01 | `PUT /households/{id}` | 2xx | 403 | 403 | 403 | 401 |
| 21 | US-01 | `PUT /households/{id}/head` | 2xx | 403 | 403 | 403 | 401 |
| 22 | US-01 | `PATCH /households/{id}/status` | 2xx | 403 | 403 | 403 | 401 |
| 23 | US-02 | `POST /households/{id}/residents` | 2xx | 403 | 403 | 403 | 401 |
| 24 | US-02 | `GET /households/{id}/residents` | 2xx | 2xx | 403 | 403 | 401 |
| 25 | US-02 | `GET /residents` | 2xx | 2xx | 403 | 403 | 401 |
| 26 | US-02 | `GET /residents/{id}` | 2xx | 2xx | 403 | 403 | 401 |
| 27 | US-02 | `PUT /residents/{id}` | 2xx | 403 | 403 | 403 | 401 |
| 28 | US-02 | `DELETE /residents/{id}` | 2xx | 403 | 403 | 403 | 401 |
| 29 | US-03 | `POST /residents/{id}/movements` | 2xx | 403 | 403 | 403 | 401 |
| 30 | US-03 | `GET /residents/{id}/movements` | 2xx | 2xx | 403 | 403 | 401 |
| 31 | US-04 | `GET /search` | 2xx | 2xx | 403 | 403 | 401 |
| 32 | US-05 | `GET /me/household` | 403 | 403 | 2xx | 403 | 401 |
| 33 | US-05,06 | `POST /me/resident-requests` | 403 | 403 | 2xx | 403 | 401 |
| 34 | US-05,06 | `GET /me/resident-requests` | 403 | 403 | 2xx | 403 | 401 |
| 35 | US-05,06 | `GET /me/resident-requests/{id}` | 403 | 403 | 2xx | 403 | 401 |
| 36 | US-05,06 | `POST /me/resident-requests/{id}/cancel` | 403 | 403 | 2xx | 403 | 401 |
| 37 | US-05,06 | `GET /resident-requests` | 2xx | 403 | 403 | 403 | 401 |
| 38 | US-05,06 | `GET /resident-requests/{id}` | 2xx | 403 | 403 | 403 | 401 |
| 39 | US-05,06 | `POST /resident-requests/{id}/approve` | 2xx | 403 | 403 | 403 | 401 |
| 40 | US-05,06 | `POST /resident-requests/{id}/reject` | 2xx | 403 | 403 | 403 | 401 |
| 41 | US-07 | `GET /authority/residence/verify` | 403 | 403 | 403 | 2xx | 401 |
| 42 | US-07 | `GET /authority/households/{id}` | 403 | 403 | 403 | 2xx | 401 |
| 43 | US-07 | `GET /authority/residents/{id}` | 403 | 403 | 403 | 2xx | 401 |
| 44 | US-12 | `POST /fee-categories` | 2xx | 2xx | 403 | 403 | 401 |
| 45 | US-12 | `GET /fee-categories` | 2xx | 2xx | 403 | 403 | 401 |
| 46 | US-12 | `GET /fee-categories/{id}` | 2xx | 2xx | 403 | 403 | 401 |
| 47 | US-12 | `PUT /fee-categories/{id}` | 2xx | 2xx | 403 | 403 | 401 |
| 48 | US-12 | `PATCH /fee-categories/{id}/status` | 2xx | 2xx | 403 | 403 | 401 |
| 49 | US-13 | `POST /fee-calculation/preview` | 2xx | 2xx | 403 | 403 | 401 |
| 50 | US-14 | `POST /billing-periods` | 2xx | 2xx | 403 | 403 | 401 |
| 51 | US-14 | `GET /billing-periods` | 2xx | 2xx | 403 | 403 | 401 |
| 52 | US-14 | `GET /billing-periods/{id}` | 2xx | 2xx | 403 | 403 | 401 |
| 53 | US-14 | `PUT /billing-periods/{id}` | 2xx | 2xx | 403 | 403 | 401 |
| 54 | US-14 | `DELETE /billing-periods/{id}` | 2xx | 2xx | 403 | 403 | 401 |
| 55 | US-14 | `PATCH /billing-periods/{id}/status` | 2xx | 403 | 403 | 403 | 401 |
| 56 | US-14 | `GET /billing-periods/{id}/receivables` | 2xx | 2xx | 403 | 403 | 401 |
| 57 | US-14 | `POST /billing-periods/{id}/generate` | 2xx | 2xx | 403 | 403 | 401 |
| 58 | US-15 | `POST /payments/cash` | 2xx | 2xx | 403 | 403 | 401 |
| 59 | US-15 | `GET /payments/receipts` | 2xx | 2xx | 403 | 403 | 401 |
| 60 | US-15 | `GET /payments/receipts/{id}` | 2xx | 2xx | 403 | 403 | 401 |
| 61 | US-16 | `GET /billing-periods/{id}/household-debts` | 2xx | 2xx | 403 | 403 | 401 |
| 62 | US-16 | `GET /billing-periods/{id}/debt-summary` | 2xx | 2xx | 403 | 403 | 401 |
| 63 | US-16 | `GET /households/{id}/debt-details` | 2xx | 2xx | 403 | 403 | 401 |
| 64 | US-17 | `GET /me/receivables` | 403 | 403 | 2xx | 403 | 401 |
| 65 | US-17 | `GET /me/receivables/summary` | 403 | 403 | 2xx | 403 | 401 |
| 66 | US-17 | `GET /me/payments` | 403 | 403 | 2xx | 403 | 401 |
| 67 | US-17 | `GET /me/payments/{id}` | 403 | 403 | 2xx | 403 | 401 |
| 68 | US-18 | `POST /donation-campaigns` | 2xx | 403 | 403 | 403 | 401 |
| 69 | US-18 | `GET /donation-campaigns` | 2xx | 2xx | 2xx | 403 | 401 |
| 70 | US-18 | `GET /donation-campaigns/{id}` | 2xx | 2xx | 2xx | 403 | 401 |
| 71 | US-18 | `PUT /donation-campaigns/{id}` | 2xx | 403 | 403 | 403 | 401 |
| 72 | US-18 | `PATCH /donation-campaigns/{id}/status` | 2xx | 403 | 403 | 403 | 401 |
| 73 | US-18 | `POST /donation-campaigns/{id}/donations` | 2xx | 2xx | 403 | 403 | 401 |
| 74 | US-18 | `GET /donation-campaigns/{id}/donations` | 2xx | 2xx | 403 | 403 | 401 |
| 75 | US-18 | `GET /me/donations` | 403 | 403 | 2xx | 403 | 401 |
| 76 | US-21 | `GET /me/payment-info` | 403 | 403 | 2xx | 403 | 401 |
| 77 | US-21 | `GET /payment-settings/bank-transfer` | 2xx | 2xx | 403 | 403 | 401 |
| 78 | US-21 | `PUT /payment-settings/bank-transfer` | 2xx | 403 | 403 | 403 | 401 |
| 79 | US-24 | `POST /billing-periods/{id}/notifications/fee-notices` | 2xx | 2xx | 403 | 403 | 401 |
| 80 | US-25 | `POST /billing-periods/{id}/notifications/debt-reminders` | 2xx | 2xx | 403 | 403 | 401 |
| 81 | US-26 | `POST /notifications/broadcast` | 2xx | 403 | 403 | 403 | 401 |
| 82 | US-24,25,26 | `GET /notifications/batches` | 2xx | 2xx | 403 | 403 | 401 |
| 83 | US-24,25,26 | `GET /notifications/batches/{batchId}` | 2xx | 2xx | 403 | 403 | 401 |
| 84 | US-24,25,26 | `GET /notifications/batches/{batchId}/deliveries` | 2xx | 2xx | 403 | 403 | 401 |
| 85 | US-24,25,26 | `POST /notifications/batches/{batchId}/retry` | 2xx | 2xx | 403 | 403 | 401 |
| 86 | US-27 | `GET /me/notifications` | 403 | 403 | 2xx | 403 | 401 |
| 87 | US-27 | `GET /me/notifications/{id}` | 403 | 403 | 2xx | 403 | 401 |
| 88 | US-27 | `PATCH /me/notifications/{id}/read` | 403 | 403 | 2xx | 403 | 401 |
| 89 | US-27 | `PATCH /me/notifications/read-all` | 403 | 403 | 2xx | 403 | 401 |
| 90 | US-29 | `GET /utility-rates` | 2xx | 2xx | 403 | 403 | 401 |
| 91 | US-29 | `PUT /utility-rates/{serviceType}` | 2xx | 403 | 403 | 403 | 401 |
| 92 | US-29 | `GET /billing-periods/{id}/utility-charges` | 2xx | 2xx | 403 | 403 | 401 |
| 93 | US-29 | `PUT /billing-periods/{id}/utility-charges` | 2xx | 2xx | 403 | 403 | 401 |
| 94 | US-29 | `DELETE /billing-periods/{id}/utility-charges/{chargeId}` | 2xx | 2xx | 403 | 403 | 401 |
| 95 | US-29 | `GET /billing-periods/{id}/utility-charges/import-template` | 2xx | 2xx | 403 | 403 | 401 |
| 96 | US-29 | `POST /billing-periods/{id}/utility-charges/import` | 2xx | 2xx | 403 | 403 | 401 |
| 97 | US-29 | `GET /billing-periods/{id}/utility-charges/summary` | 2xx | 2xx | 403 | 403 | 401 |
| 98 | US-33 | `POST /me/feedbacks` | 403 | 403 | 2xx | 403 | 401 |
| 99 | US-33 | `GET /me/feedbacks` | 403 | 403 | 2xx | 403 | 401 |
| 100 | US-33 | `GET /me/feedbacks/{id}` | 403 | 403 | 2xx | 403 | 401 |
| 101 | US-33 | `GET /feedbacks` | 2xx | 403 | 403 | 403 | 401 |
| 102 | US-33 | `GET /feedbacks/statistics` | 2xx | 403 | 403 | 403 | 401 |
| 103 | US-33 | `GET /feedbacks/{id}` | 2xx | 403 | 403 | 403 | 401 |
| 104 | US-33 | `POST /feedbacks/{id}/responses` | 2xx | 403 | 403 | 403 | 401 |
| 105 | US-33 | `PATCH /feedbacks/{id}/status` | 2xx | 403 | 403 | 403 | 401 |
| 106 | US-34 | `GET /dashboard/fee-overview` | 2xx | 2xx | 403 | 403 | 401 |
| 107 | US-34 | `GET /dashboard/fee-statistics` | 2xx | 2xx | 403 | 403 | 401 |
| 108 | US-34 | `GET /dashboard/top-debtors` | 2xx | 2xx | 403 | 403 | 401 |
| 109 | US-35 | `GET /reports/fee-collection` | 2xx | 2xx | 403 | 403 | 401 |
| 110 | US-35 | `GET /reports/fee-collection/export` | 2xx | 2xx | 403 | 403 | 401 |
| 111 | US-36 | `GET /donation-campaigns/{id}/statistics` | 2xx | 2xx | 403 | 403 | 401 |
| 112 | US-36 | `GET /donation-campaigns/{id}/statistics/export` | 2xx | 2xx | 403 | 403 | 401 |
| 113 | US-36 | `GET /donation-campaigns/{id}/handover-draft/export` | 2xx | 403 | 403 | 403 | 401 |
| 114 | US-36 | `POST /donation-campaigns/{id}/handovers` | 2xx | 403 | 403 | 403 | 401 |
| 115 | US-36 | `GET /donation-campaigns/{id}/handovers` | 2xx | 2xx | 403 | 403 | 401 |
| 116 | US-36 | `GET /donation-handovers/{handoverId}` | 2xx | 2xx | 403 | 403 | 401 |
| 117 | US-36 | `PATCH /donation-handovers/{handoverId}/cancel` | 2xx | 403 | 403 | 403 | 401 |
| 118 | US-36 | `GET /donation-handovers/{handoverId}/export` | 2xx | 2xx | 403 | 403 | 401 |
| 119 | US-37 | `GET /authority/reports/dashboard` | 2xx | 403 | 403 | 2xx | 401 |
| 120 | US-37 | `GET /authority/reports/residence` | 2xx | 403 | 403 | 2xx | 401 |
| 121 | US-37 | `GET /authority/reports/residence/export` | 2xx | 403 | 403 | 2xx | 401 |
| 122 | US-37 | `GET /authority/reports/movements` | 2xx | 403 | 403 | 2xx | 401 |
| 123 | US-37 | `GET /authority/reports/movements/export` | 2xx | 403 | 403 | 2xx | 401 |
| 124 | US-37 | `GET /authority/reports/fire-safety` | 2xx | 403 | 403 | 2xx | 401 |
| 125 | US-37 | `GET /authority/reports/fire-safety/export` | 2xx | 403 | 403 | 2xx | 401 |
| 126 | – | `GET /health` | 200 | 200 | 200 | 200 | 200 |
| 127 | US-31 | `POST /me/repair-requests` | 403 | 403 | 2xx | 403 | 401 |
| 128 | US-31 | `GET /me/repair-requests` | 403 | 403 | 2xx | 403 | 401 |
| 129 | US-31 | `GET /me/repair-requests/{id}` | 403 | 403 | 2xx | 403 | 401 |
| 130 | US-32 | `GET /repair-requests` | 2xx | 2xx | 403 | 403 | 401 |
| 131 | US-32 | `GET /repair-requests/{id}` | 2xx | 2xx | 403 | 403 | 401 |
| 132 | US-32 | `PATCH /repair-requests/{id}/status` | 2xx | 2xx | 403 | 403 | 401 |
| 133 | US-30 | `GET /me/vehicles` | 403 | 403 | 2xx | 403 | 401 |
| 134 | US-30 | `POST /me/vehicles` | 403 | 403 | 2xx | 403 | 401 |
| 135 | US-30 | `POST /me/vehicles/{id}/cancel` | 403 | 403 | 2xx | 403 | 401 |
| 136 | US-28,30 | `GET /vehicles` | 2xx | 2xx | 403 | 403 | 401 |
| 137 | US-28,30 | `PATCH /vehicles/{id}/status` | 2xx | 2xx | 403 | 403 | 401 |
| 138 | US-28 | `POST /billing-periods/{id}/utility-charges/parking/generate` | 2xx | 2xx | 403 | 403 | 401 |
| 139 | US-31 | `POST /me/repair-requests/attachments` | 403 | 403 | 2xx | 403 | 401 |
| 140 | US-31 | `GET /me/repair-requests/attachments/{attachmentId}` | 403 | 403 | 2xx | 403 | 401 |
| 141 | US-32 | `GET /repair-requests/attachments/{attachmentId}` | 2xx | 2xx | 403 | 403 | 401 |

## 6. Ghi nhận kết quả

Khi chạy thủ công, ghi kết quả vào tệp Test Execution Report trên Google Drive của nhóm, kèm mã ca (`API-xx` hoặc số thứ tự endpoint), HTTP status, `code` nhận được và ảnh chụp hoặc log phản hồi nếu không đạt. Lỗi mới ghi vào tệp Bug Report theo mẫu có sẵn.
