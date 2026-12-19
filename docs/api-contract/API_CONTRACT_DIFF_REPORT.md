# BÁO CÁO ĐỐI CHIẾU API: CODE ↔ TÀI LIỆU – BLUEMOON (IT3180 – SE_07)

| Mục | Nội dung |
| --- | --- |
| Ngày lập | 18/12/2026 (cập nhật 19/12/2026 theo commit `b638120`) |
| Code đối chiếu | nhánh `sprint_1`, commit `b638120` (36 controller, **141 endpoint**) |
| Tài liệu đối chiếu | `docs/API_CONTRACT.md` (sprint 1, 49 endpoint), `docs/API_CONTRACT_US21_24_25_26_27.md` (14 endpoint), `Software_Design_Description.md` mục 5.6, `frontend2/src/api/services.js`, Google Drive: `SE_07-W02-UserStory` (User Story + Acceptance Criteria), `W05/.../sprint1_review.md` |
| Kết quả mới | `API_CONTRACT_FULL.md` (thay thế 2 file contract cũ, không xóa chúng) |

Mức độ: **Cao** = gọi API theo tài liệu cũ sẽ lỗi; **TB** = sai mô tả nhưng ít ảnh hưởng; **Thấp** = ghi chú/không nhất quán nhỏ.

## 1. Tóm tắt

| Hạng mục | Số lượng |
| --- | --- |
| Endpoint trong code | 141 (126 ở commit `48cf62c` + 11 thêm ở commit `355c6ef` + 4 thêm ở commit `b638120`) |
| Đã có trong 2 file contract cũ | 63 (49 + 14) |
| **Chưa từng được tài liệu hóa** | **78** |
| Endpoint frontend gọi nhưng backend không có | 0 |
| Endpoint backend có nhưng frontend không gọi | 2 (`POST /auth/logout`, `GET /health`) |
| Điểm lệch nội dung (contract cũ ↔ code) | 10 (mục 3; D-08 đã rút lại) |
| Điểm không nhất quán bên trong code | 7 (mục 4) |
| Lệch với User Story / AC trong Drive | 6 (mục 5; R-02, R-03 đã cài đặt xong ở commit `355c6ef` và `b638120`) |

Trong Google Drive **không có** tài liệu API riêng; Drive chỉ dùng để đối chiếu phạm vi (User Story, Acceptance Criteria) và các vấn đề đã nêu trong `sprint1_review.md`.

## 2. Endpoint chưa được tài liệu hóa (78)

Toàn bộ đã được đặc tả trong `API_CONTRACT_FULL.md`.

| Module | US | Endpoint |
| --- | --- | --- |
| Căn hộ | US-01 | `POST /apartments`, `GET /apartments`, `GET /apartments/{id}`, `PUT /apartments/{id}` |
| Tra cứu cơ quan chức năng | US-07 | `GET /authority/residence/verify`, `GET /authority/households/{id}`, `GET /authority/residents/{id}` |
| Kỳ thu | US-14 | `GET /billing-periods/{id}/receivables` |
| Thu tiền mặt | US-15 | `POST /payments/cash`, `GET /payments/receipts`, `GET /payments/receipts/{id}` |
| Công nợ | US-16 | `GET /billing-periods/{id}/household-debts`, `GET /billing-periods/{id}/debt-summary`, `GET /households/{id}/debt-details` |
| Tài chính cư dân | US-17 | `GET /me/receivables`, `GET /me/receivables/summary`, `GET /me/payments`, `GET /me/payments/{id}` |
| Đợt vận động | US-18 | `POST/GET /donation-campaigns`, `GET/PUT /donation-campaigns/{id}`, `PATCH /donation-campaigns/{id}/status`, `POST/GET /donation-campaigns/{id}/donations`, `GET /me/donations` |
| Thu hộ | US-29 | `GET /utility-rates`, `PUT /utility-rates/{serviceType}`, `GET/PUT /billing-periods/{id}/utility-charges`, `DELETE /billing-periods/{id}/utility-charges/{chargeId}`, `GET .../import-template`, `POST .../import`, `GET .../summary` |
| Góp ý | US-33 | `POST/GET /me/feedbacks`, `GET /me/feedbacks/{id}`, `GET /feedbacks`, `GET /feedbacks/statistics`, `GET /feedbacks/{id}`, `POST /feedbacks/{id}/responses`, `PATCH /feedbacks/{id}/status` |
| Tổng quan thu phí | US-34 | `GET /dashboard/fee-overview`, `GET /dashboard/fee-statistics`, `GET /dashboard/top-debtors` |
| Báo cáo thu phí | US-35 | `GET /reports/fee-collection`, `GET /reports/fee-collection/export` |
| Thống kê đóng góp, biên bản | US-36 | `GET /donation-campaigns/{id}/statistics`, `.../statistics/export`, `.../handover-draft/export`, `POST/GET /donation-campaigns/{id}/handovers`, `GET /donation-handovers/{id}`, `PATCH /donation-handovers/{id}/cancel`, `GET /donation-handovers/{id}/export` |
| Báo cáo dân cư | US-37 | `GET /authority/reports/dashboard`, `.../residence`, `.../residence/export`, `.../movements`, `.../movements/export`, `.../fire-safety`, `.../fire-safety/export` |
| Hạ tầng | – | `GET /health` |
| Yêu cầu sửa chữa (commit `355c6ef`) | US-31, US-32 | `POST/GET /me/repair-requests`, `GET /me/repair-requests/{id}`, `GET /repair-requests`, `GET /repair-requests/{id}`, `PATCH /repair-requests/{id}/status` |
| Đăng ký gửi xe (commit `355c6ef`) | US-28, US-30 | `GET/POST /me/vehicles`, `POST /me/vehicles/{id}/cancel`, `GET /vehicles`, `PATCH /vehicles/{id}/status` |
| Lập phí gửi xe từ xe đang gửi (commit `b638120`) | US-28 | `POST /billing-periods/{id}/utility-charges/parking/generate` |
| Ảnh đính kèm yêu cầu sửa chữa (commit `b638120`) | US-31, US-32 | `POST /me/repair-requests/attachments`, `GET /me/repair-requests/attachments/{attachmentId}`, `GET /repair-requests/attachments/{attachmentId}` |

## 3. Điểm lệch nội dung giữa contract cũ và code

| Mã | Mức | Endpoint | Tài liệu cũ ghi | Code thực tế | Đề xuất |
| --- | --- | --- | --- | --- | --- |
| D-01 | **Cao** | `POST /households` | Body có `apartmentNo`, `floor`, `area` | Body là `{ householdCode, apartmentId, head }`; số căn hộ, tầng, diện tích chuyển sang bảng `apartment` (API `/apartments`) | Dùng contract mới; frontend đã cập nhật (`HouseholdForm.jsx` gửi `apartmentId`) |
| D-02 | **Cao** | `PUT /households/{id}` | `{ householdCode, apartmentNo, floor, area }` | `{ householdCode, apartmentId }` | Như D-01 |
| D-03 | **Cao** | `POST /households` – lỗi trùng | `409 DUPLICATE` các trường `householdCode`, `apartmentNo`, `head.identityNumber` | Trường thứ hai là `apartmentId` (`"Căn hộ này đã có hộ gia đình sinh sống"`) | Frontend bắt lỗi theo `errors.apartmentId` |
| D-04 | TB | Mọi lỗi của `FeeCategory` | Lỗi chỉ nằm ở `details.errors` (khác chuẩn) | Lỗi do service kiểm tra (`"Dữ liệu khoản thu không hợp lệ"`) có ở **cả** `errors` (top-level) và `details.errors`; riêng lỗi Bean Validation của body (`"Dữ liệu không hợp lệ"`) **chỉ** có ở `errors`, không có `details` | Frontend chỉ cần đọc `errors` |
| D-05 | TB | `POST/PUT /billing-periods` – `endDate < startDate` | Lỗi ở `details.endDate` | Có ở cả `errors.endDate` và `details.endDate` | Như D-04 |
| D-06 | TB | `GET /residents`, `GET /households/{id}/residents` – sai tham số | `400` không có `code`, khuôn `ApiResponse(false, ...)` | `400` có `code: "VALIDATION_ERROR"`, message `INVALID_PAGE_PARAMETERS`/`INVALID_RESIDENCY_STATUS` (khuôn `ApiErrorResponse`) | Cập nhật theo code |
| D-07 | TB | `HouseholdResponse`, `HouseholdDetailResponse`, danh sách hộ | Không có `apartmentId` | Có thêm `apartmentId`; danh sách hộ trả `{ id, householdCode, apartmentId, apartmentNo, floor, area, status, headName }` | Cập nhật theo code |
| ~~D-08~~ | – | `ResidentInHouseholdResponse` | – | **Đã rút lại**: kiểm tra lại thấy DTO có `isStatusExpired()` nên JSON có trường `statusExpired` (frontend dùng ở `HouseholdDetailPage`, `MyHouseholdPage`); tài liệu cũ đúng | Không cần sửa |
| D-09 | Thấp | `FeeCategoryResponse` | Không có `inUse` | Có `inUse` (đã phát sinh công nợ) | Cập nhật |
| D-10 | TB | `POST /notifications/broadcast` (contract US-21..27) | `SINGLE_HOUSEHOLD` chỉ cần `householdIds` không rỗng | `SINGLE_HOUSEHOLD` phải có **đúng 1** hộ (`"Vui lòng chọn đúng một hộ gia đình"`); `priority` chỉ có tác dụng với `GENERAL` | Cập nhật |
| D-11 | Thấp | `PUT /payment-settings/bank-transfer` (contract US-21..27) | `qrImageUrl` là URL | Nhận URL `http(s)` **hoặc** ảnh base64 `data:image/...` (≤ 1.000.000 ký tự); response có thêm `syntaxTemplate`, `updatedByName`; tên DTO chi tiết đợt gửi là `NotificationBatchResponse` (tài liệu cũ gọi `NotificationBatchDetailResponse`) | Cập nhật |

Các vấn đề trong `sprint1_review.md` (Drive) **đã được khắc phục** trong code hiện tại: đã có `GET /billing-periods/{id}/receivables`; frontend không còn gọi `DELETE /households/{id}` (thay bằng `PATCH /households/{id}/status`); khuôn lỗi đã thống nhất (D-04, D-05, D-06).

## 4. Điểm không nhất quán bên trong code (nên sửa ở backend)

| Mã | Mức | Vị trí | Mô tả | Đề xuất |
| --- | --- | --- | --- | --- |
| C-01 | TB | `PATCH /households/{id}/status` | Body dùng enum `HouseholdStatus` gồm cả `ALL`; gửi `"ALL"` sẽ lưu trạng thái `ALL` vào CSDL | Chặn `ALL` trong `UpdateHouseholdStatusRequest` |
| C-02 | Thấp | `POST /users` và `POST /users/{id}/password-reset` | Mật khẩu khi tạo tài khoản tối thiểu **6** ký tự, khi đặt lại/đổi mật khẩu tối thiểu **8** | Thống nhất 8 ký tự |
| C-03 | Thấp | `CreateApartmentRequest` và `UpdateApartmentRequest` | `area` `@Digits(integer = 8)` khi tạo, `integer = 4` khi sửa (cùng giới hạn ≤ 1000 nên không ảnh hưởng) | Thống nhất `integer = 4` |
| C-04 | Thấp | Phân trang | Có 2 kiểu: endpoint dùng `@Min/@Max` báo lỗi `400`; endpoint US-28/29/30/31/32/33/35/37 tự chuẩn hóa `page/size` sai. `GET /households`, `/apartments`, `/users` không giới hạn `size` tối đa | Thống nhất một cách xử lý, giới hạn `size ≤ 100` |
| C-05 | Thấp | `POST /auth/logout` | Không thu hồi token (JWT stateless); frontend cũng không gọi endpoint này | Giữ nguyên và ghi rõ, hoặc thêm danh sách token bị thu hồi |
| C-06 | Thấp | Response dạng map | Các module US-28/30, 29, 31/32, 33, 34, 35, 36, 37 trả `Map<String, Object>` thay vì DTO, nên cấu trúc không hiện trong Swagger/IDE | Chuyển sang `record` DTO khi có thời gian |
| C-07 | TB | `GET /billing-periods/{id}/receivables` – `dto/ReceivableResponse.java` (`from()`) | Trước commit `c30a7fb`, `ReceivableResponse.from()` luôn gán `paidAmount = 0` và `outstanding = amountDue`, nên mọi khoản đã nộp vẫn hiện như chưa nộp | **Đã sửa** ở commit `c30a7fb`: dùng `r.getPaidAmount()`, `outstanding = amountDue − paidAmount` (không âm), có test |

## 5. Lệch giữa code và User Story / Acceptance Criteria (Drive: `SE_07-W02-UserStory`)

| Mã | US / AC | Yêu cầu | Hiện trạng code | Ghi chú |
| --- | --- | --- | --- | --- |
| R-01 | US-22 | BQT kiểm tra sao kê và xác nhận nộp tiền chuyển khoản cho từng hộ | **Chưa có API.** Enum `PaymentMethod.TRANSFER` có nhưng chỉ có `POST /payments/cash` | Cần thêm endpoint xác nhận chuyển khoản |
| R-02 | US-28, US-30 | Quản lý phương tiện, tự tính phí gửi xe; cư dân đăng ký xe | **Đã cài đặt.** Commit `355c6ef`: đăng ký, duyệt, ngừng gửi và danh mục phương tiện, `/me/vehicles`, `/vehicles` (5 endpoint, mục 5.25 của `API_CONTRACT_FULL.md`). Commit `b638120`: lập khoản thu hộ gửi xe của kỳ từ số xe `ACTIVE` bằng `POST /billing-periods/{id}/utility-charges/parking/generate` (mục 5.17.9), tác vụ đầu tháng tự lập sau khi lập khoản phải thu của kỳ và, từ bản sửa sau commit `b638120`, trước khi phát thông báo thu phí; đổi được chỗ để xe sau khi duyệt (`PATCH /vehicles/{id}/status` với `ACTIVE`) | Vẫn nhập tay được qua thu hộ US-29. Lưu ý: hộ không còn xe `ACTIVE` thì khoản thu hộ gửi xe đã lập trong kỳ không tự xóa; mỗi dịch vụ thu hộ phải có danh mục phí riêng, từ bản sửa sau commit `b638120` `PUT /utility-rates/{serviceType}` từ chối danh mục đã dùng cho dịch vụ khác (xem 5.17.2, 5.17.9) |
| R-03 | US-31, US-32 | Phản ánh sự cố kèm ảnh, theo dõi tiến độ xử lý | **Đã cài đặt.** Commit `355c6ef`: `/me/repair-requests`, `/repair-requests` (6 endpoint, mục 5.24 của `API_CONTRACT_FULL.md`), có lịch sử trạng thái và thông báo cho hộ. Commit `b638120`: tải ảnh sự cố (JPG, PNG, WEBP, tối đa 5 MB mỗi ảnh, tối đa 5 ảnh mỗi yêu cầu) và xem ảnh (3 endpoint, mục 5.24.7–5.24.9); mọi tài khoản cư dân trong hộ xem được yêu cầu của hộ, không chỉ người gửi | Ảnh đã tải lên nhưng không gửi kèm yêu cầu nào chưa có API xóa hay tác vụ dọn (giới hạn 20 ảnh chưa gắn mỗi tài khoản) |
| R-04 | US-33 | "Cư dân **hoặc ban quản trị**" gửi góp ý | `SecurityConfig` chỉ cho `RESIDENT` gọi `/me/feedbacks/**`, dù `FeedbackService` đã hỗ trợ người gửi `BQT`/`ACCOUNTANT` | Mở quyền cho `BQT` (và `ACCOUNTANT` nếu muốn) ở `/me/feedbacks` |
| R-05 | US-08 AC3 | Báo "tài khoản bị khóa tạm thời" | Tài khoản bị khóa trả chung thông điệp `"Sai tài khoản hoặc mật khẩu"`; không có khóa tạm sau nhiều lần sai | Quyết định của nhóm: giữ (an toàn hơn) hoặc sửa AC |
| R-06 | US-09 AC4 | "Ghi log việc cấp tài khoản" | `UserService.createUser` không ghi nhật ký kiểm toán | Thêm log/bảng audit nếu giữ AC |

US-11, US-19, US-20, US-23 không có trong sheet User Story nên không đối chiếu.

US-07 AC4 (ghi nhật ký tra cứu của cơ quan chức năng): đã cài đặt ở commit `355c6ef`. Ba endpoint `GET /authority/residence/verify`, `/authority/households/{id}`, `/authority/residents/{id}` ghi một dòng `report_access_log` cho mỗi lượt xem thành công (mục 5.8 của `API_CONTRACT_FULL.md`); request và response không đổi.

## 6. Việc cần nhóm quyết định

1. Có thay 2 file contract cũ trong `docs/` bằng `API_CONTRACT_FULL.md` không (đề xuất: giữ file cũ, thêm dòng "Đã thay thế bởi API_CONTRACT_FULL.md" ở đầu).
2. Có sửa backend cho C-01, C-02, R-04 trong sprint tới không (đều là sửa nhỏ). C-07 đã sửa ở commit `c30a7fb`.
3. Phạm vi US-22 (R-01) có làm tiếp hay đưa ra khỏi backlog. US-30, 31, 32 và phần danh mục phương tiện của US-28 đã cài đặt ở commit `355c6ef`; phần tự tính phí gửi xe của US-28 (R-02) và tải ảnh cho yêu cầu sửa chữa (R-03) đã cài đặt ở commit `b638120`.
