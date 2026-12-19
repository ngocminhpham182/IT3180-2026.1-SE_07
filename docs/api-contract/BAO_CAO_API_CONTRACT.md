# Báo cáo công việc: API Contract tổng hợp – BlueMoon

Ngày: 18/12/2026 (cập nhật 19/12/2026 theo commit `b638120`) · Phạm vi: phần API contract trong yêu cầu của Panh (SRS, sơ đồ, Figma do các luồng khác thực hiện).

## 1. Đã làm gì

| # | Việc | Kết quả |
| --- | --- | --- |
| 1 | Đọc toàn bộ backend nhánh `sprint_1` (commit `b638120`): 36 controller, 104 DTO, 37 enum, `SecurityConfig`, `GlobalExceptionHandler`, các service | Xác định đủ **141 endpoint** (126 ở commit `48cf62c` + 11 endpoint yêu cầu sửa chữa và đăng ký gửi xe thêm ở commit `355c6ef` + 4 endpoint lập phí gửi xe và ảnh đính kèm yêu cầu sửa chữa thêm ở commit `b638120`) |
| 2 | Đối chiếu với 2 file contract cũ trong `docs/`, `Software_Design_Description.md`, `frontend2/src/api/services.js` | 63 endpoint đã có tài liệu, **78 endpoint chưa từng có**; frontend và backend khớp 100% đường dẫn |
| 3 | Đối chiếu với Google Drive (`SE_07-W02-UserStory`, `sprint1_review.md`) | Drive không có tài liệu API riêng; tìm được 6 điểm lệch với User Story/AC |
| 4 | Viết API contract tổng hợp từ đầu đến cuối | Quy ước chung, 37 enum, 49 mã lỗi, bảng phân quyền 141 endpoint, đặc tả chi tiết **từng** endpoint (quyền, tham số, body, response, ví dụ JSON, lỗi), schema 56 DTO (52 response + 4 request của module mới) |
| 5 | Lập báo cáo điểm lệch code ↔ tài liệu | 10 lệch nội dung, 7 điểm không nhất quán trong code, 6 lệch với User Story/AC |

Đã kiểm tra bằng script: 141 mục đặc tả trong tài liệu khớp đúng 1–1 với 141 endpoint trong code.

## 2. File ở đâu

| File | Nội dung | Vị trí |
| --- | --- | --- |
| `API_CONTRACT_FULL.md` | API contract tổng hợp (tài liệu chính, ~2.700 dòng) | `docs/api-contract/` |
| `API_CONTRACT_DIFF_REPORT.md` | Báo cáo đối chiếu code ↔ tài liệu cũ ↔ Drive | `docs/api-contract/` |
| `BAO_CAO_API_CONTRACT.md` | Báo cáo này | `docs/api-contract/` |

Cả 3 file đã được commit trên nhánh `sprint_1`. File gốc của nhóm **không bị sửa hay xóa** (`docs/API_CONTRACT.md`, `docs/API_CONTRACT_US21_24_25_26_27.md`, file trên Drive).

## 3. Điểm cần chú ý nhất

1. **Hộ gia đình đã đổi cấu trúc** (D-01..D-03): tạo/sửa hộ giờ dùng `apartmentId`, không còn `apartmentNo/floor/area`. Tài liệu cũ sai ở điểm này.
2. **US-33**: Ban quản trị chưa gửi được góp ý dù User Story yêu cầu (R-04), chỉ cần mở quyền trong `SecurityConfig`.
3. **Chưa có API** cho US-22 (xác nhận chuyển khoản). US-30 (đăng ký gửi xe), US-31/32 (yêu cầu sửa chữa) và phần danh mục phương tiện của US-28 đã cài đặt ở commit `355c6ef`; tự tính phí gửi xe hằng tháng (US-28) và tải ảnh cho yêu cầu sửa chữa đã cài đặt ở commit `b638120`. US-07 AC4 (nhật ký tra cứu của cơ quan chức năng) cũng đã cài đặt ở commit `355c6ef`.
4. Lỗi nhỏ nên sửa: `PATCH /households/{id}/status` nhận cả `"ALL"` (C-01); mật khẩu tối thiểu 6 ký tự khi tạo tài khoản nhưng 8 khi đổi (C-02).
5. **`GET /billing-periods/{id}/receivables` từng luôn trả `paidAmount = 0`** (C-07): đã sửa ở commit `c30a7fb`, API giờ trả số đã nộp và còn nợ thực tế.

## 4. Giả định đã tự quyết

- Viết bằng tiếng Việt, cùng phong cách 2 file contract cũ.
- Lấy **code làm chuẩn** khi tài liệu và code khác nhau.
- Đường dẫn trong tài liệu là đường dẫn phía backend (không có tiền tố `/api/v1` của proxy frontend).
- Module US-28/30, 29, 31/32, 33–37 trả dữ liệu dạng map; tên trường được lấy trực tiếp từ câu SQL và code dựng response.
