# Báo cáo công việc: API Contract tổng hợp – BlueMoon

Ngày: 18/12/2026 · Phạm vi: phần API contract trong yêu cầu của Panh (SRS, sơ đồ, Figma do các luồng khác thực hiện).

## 1. Đã làm gì

| # | Việc | Kết quả |
| --- | --- | --- |
| 1 | Đọc toàn bộ backend nhánh `sprint_1` (commit `48cf62c`): 32 controller, 100 DTO, 33 enum, `SecurityConfig`, `GlobalExceptionHandler`, các service | Xác định đủ **126 endpoint** |
| 2 | Đối chiếu với 2 file contract cũ trong `docs/`, `Software_Design_Description.md`, `frontend2/src/api/services.js` | 63 endpoint đã có tài liệu, **63 endpoint chưa từng có**; frontend và backend khớp 100% đường dẫn |
| 3 | Đối chiếu với Google Drive (`SE_07-W02-UserStory`, `sprint1_review.md`) | Drive không có tài liệu API riêng; tìm được 6 điểm lệch với User Story/AC |
| 4 | Viết API contract tổng hợp từ đầu đến cuối | Quy ước chung, 33 enum, 49 mã lỗi, bảng phân quyền 126 endpoint, đặc tả chi tiết **từng** endpoint (quyền, tham số, body, response, ví dụ JSON, lỗi), schema 52 DTO |
| 5 | Lập báo cáo điểm lệch code ↔ tài liệu | 10 lệch nội dung, 7 điểm không nhất quán trong code, 6 lệch với User Story/AC |

Đã kiểm tra bằng script: 126 mục đặc tả trong tài liệu khớp đúng 1–1 với 126 endpoint trong code.

## 2. File ở đâu

| File | Nội dung | Vị trí |
| --- | --- | --- |
| `API_CONTRACT_FULL.md` | API contract tổng hợp (tài liệu chính, ~2.400 dòng) | `docs/api-contract/` |
| `API_CONTRACT_DIFF_REPORT.md` | Báo cáo đối chiếu code ↔ tài liệu cũ ↔ Drive | `docs/api-contract/` |
| `BAO_CAO_API_CONTRACT.md` | Báo cáo này | `docs/api-contract/` |

Cả 3 file đã được commit trên nhánh `sprint_1`. File gốc của nhóm **không bị sửa hay xóa** (`docs/API_CONTRACT.md`, `docs/API_CONTRACT_US21_24_25_26_27.md`, file trên Drive).

## 3. Điểm cần chú ý nhất

1. **Hộ gia đình đã đổi cấu trúc** (D-01..D-03): tạo/sửa hộ giờ dùng `apartmentId`, không còn `apartmentNo/floor/area`. Tài liệu cũ sai ở điểm này.
2. **US-33**: Ban quản trị chưa gửi được góp ý dù User Story yêu cầu (R-04), chỉ cần mở quyền trong `SecurityConfig`.
3. **Chưa có API** cho US-22 (xác nhận chuyển khoản), US-28/30 (phương tiện), US-31/32 (sự cố).
4. Lỗi nhỏ nên sửa: `PATCH /households/{id}/status` nhận cả `"ALL"` (C-01); mật khẩu tối thiểu 6 ký tự khi tạo tài khoản nhưng 8 khi đổi (C-02).
5. **`GET /billing-periods/{id}/receivables` luôn trả `paidAmount = 0`** (C-07): khoản đã nộp vẫn hiện như chưa nộp. Trong lúc chưa sửa, xem số đã nộp/còn nợ qua API công nợ (`household-debts`, `debt-details`).

## 4. Giả định đã tự quyết

- Viết bằng tiếng Việt, cùng phong cách 2 file contract cũ.
- Lấy **code làm chuẩn** khi tài liệu và code khác nhau.
- Đường dẫn trong tài liệu là đường dẫn phía backend (không có tiền tố `/api/v1` của proxy frontend).
- Module US-29, 33–37 trả dữ liệu dạng map; tên trường được lấy trực tiếp từ câu SQL và code dựng response.
