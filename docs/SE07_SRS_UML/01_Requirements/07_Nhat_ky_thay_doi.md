# Nhật ký rà soát và thay đổi

> Bản rà soát ngày 18/12/2026, đối chiếu mã nguồn nhánh `sprint_1` (commit 48cf62c). File gốc trong Drive giữ nguyên. Bảng tính tương ứng: `SE_07_Requirements_DaRaSoat.xlsx`.

| Tài liệu | Thay đổi |
|---|---|
| Wishlist | Hợp nhất 3 sheet (Client wish list, Needs to validate, RAW) thành 1 bảng CW01–CW24; 3 nhu cầu “Need validation” của cư dân đã được xác nhận (đã có trong hệ thống) nên chuyển thành CW16–CW18; thêm CW19–CW24 từ RAW đã được đưa vào phạm vi. |
| Wishlist / Raw log | Sửa ánh xạ sai: RAW-050, RAW-056 trỏ tới US-11 (không tồn tại); RAW-021, RAW-022 làm nguồn cho US-04 (sai, đây là nhu cầu thu phí); RAW-011, RAW-068 trỏ US-22 nhưng US-22 không có trong backlog và chưa làm. Đồng bộ hai chiều RAW ↔ US: RAW-006 thêm US-28, RAW-027 thêm US-38, RAW-058 gộp vào US-33 như RAW-017; nguồn của US-07 (thêm RAW-033), US-09 (thêm RAW-050, bỏ RAW-016), US-13 (thêm RAW-039), US-33 (thêm RAW-007, RAW-061, RAW-072), US-37 (thêm RAW-056). |
| As-Is | Hợp nhất Sheet1 (4 bước) và Sheet2 (11 bước) thành 12 bước; tách vai trò Kế toán khỏi “Ban quản trị (kế toán)”; thêm bước 12 tiếp nhận góp ý; thêm cột US giải quyết. |
| Visionary | Hợp nhất Trang tính3 và Trang tính4; sửa người thực hiện theo phân quyền thực tế (Kế toán và BQT đều thu tiền, gửi thông báo); cập nhật phiên bản cho các mục đã đưa sớm vào v1.0 (thu hộ, QR, góp ý); chuyển quản lý khoản chi và thuế sang Ngoài phạm vi; thêm cột trạng thái. |
| User story | Thống nhất mức ưu tiên giữa sheet User Story và Product backlog (US-05, 06, 15, 16, 18, 21, 34, 36 bị ghi khác nhau); sửa mô tả cho khớp mã nguồn (căn hộ tách khỏi hộ, thêm vai trò kế toán, đối tượng theo tầng…); thêm US-38 Quản lý căn hộ. |
| Acceptance criteria | Kiểm chứng 137 AC gốc với mã nguồn; sửa 17 AC (gồm US-08 AC3: cùng một thông báo cho tài khoản không tồn tại / bị khóa / sai mật khẩu); thêm 9 AC mới; xóa ghi chú “chưa làm” đã lỗi thời ở US-01 AC3, US-14 AC4; đánh dấu 15 AC chưa đáp ứng (US-07 AC4 và toàn bộ 14 AC của US-30, US-31, US-32 vì các chức năng này chưa làm) và 2 AC đáp ứng một phần (US-09 AC4, US-33 AC1). US-22, US-28 chưa có AC, sẽ viết khi được xếp vào sprint. |
| Product backlog | Bổ sung US-22, 28, 30, 31, 32 (có trong User Story nhưng thiếu trong backlog) với mức Could/Won't; thêm US-38; cập nhật trạng thái từ “Chưa bắt đầu” sang trạng thái thực tế; thêm 8 hạng mục kỹ thuật BL-01..08 cho Sprint 3. |
| NFR | Sửa NFR-18/NFR-20 (bản gốc ghi MySQL và ứng dụng desktop) thành PostgreSQL + ứng dụng web Spring Boot/React; thêm cột trạng thái đáp ứng. |
| Epic | Sheet Epic cũ dùng bộ epic khác (EP-02 Tài sản, EP-04 Thông báo…). Lấy bộ Epic/Feature của sheet Features làm chuẩn (EP-01..03, 05..09). |

Thống kê AC: 17 AC được sửa, 9 AC thêm mới, tổng 146 AC (127 đáp ứng, 2 đáp ứng sau khi sửa AC, 2 đáp ứng một phần, 15 chưa đáp ứng).
