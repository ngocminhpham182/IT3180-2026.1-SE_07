# Yêu cầu phi chức năng (NFR)

> Bản rà soát ngày 18/12/2026, đối chiếu mã nguồn nhánh `sprint_1` (commit 48cf62c). File gốc trong Drive giữ nguyên. Bảng tính tương ứng: `SE_07_Requirements_DaRaSoat.xlsx`. Cập nhật 19/12/2026 theo commit 355c6ef (yêu cầu sửa chữa, đăng ký gửi xe, nhật ký tra cứu cư trú).

| ID | Loại | Yêu cầu | Trạng thái |
|---|---|---|---|
| NFR-01 | Hiệu năng | Danh sách hộ, nhân khẩu hiển thị và thao tác trong ≤ 3 giây với 10.000 hồ sơ (có phân trang). | Đáp ứng thiết kế (phân trang, chỉ mục) |
| NFR-02 | Hiệu năng | Tìm kiếm hộ, nhân khẩu, khoản thu phản hồi ≤ 3 giây. | Đáp ứng thiết kế |
| NFR-03 | Hiệu năng | Lập danh sách khoản thu cho toàn bộ hộ và xuất báo cáo thống kê ≤ 10 giây. | Đáp ứng thiết kế (INSERT…SELECT hàng loạt) |
| NFR-04 | Khả năng mở rộng | Giữ hiệu năng khi số hộ, cư dân tăng gấp đôi. | Chưa đo |
| NFR-05 | Bảo mật | Mật khẩu băm BCrypt, không lưu văn bản thô. | Đáp ứng |
| NFR-06 | Bảo mật | Chỉ người đã đăng nhập mới dùng được chức năng; mỗi vai trò chỉ thấy và thao tác đúng quyền (RBAC); cư dân chỉ xem dữ liệu hộ mình; cơ quan chức năng chỉ xem. | Đáp ứng |
| NFR-07 | Bảo mật | Đã loại khỏi phạm vi (22/12/2026): hệ thống không có chức năng khóa tài khoản tạm thời khi đăng nhập sai nhiều lần. | Không áp dụng |
| NFR-08 | Truy vết | Ghi log mọi lần cơ quan chức năng truy cập, xuất dữ liệu cư dân (ai, lúc nào, xem gì). | Đáp ứng (tra cứu US-07, báo cáo mức PERSONAL và mọi lượt xuất file đều ghi report_access_log; lượt xem báo cáo mức tổng hợp không ghi) |
| NFR-09 | Truy vết | Ghi log thao tác thêm, sửa, xóa dữ liệu quan trọng (hộ, nhân khẩu, khoản thu, phiếu thu). | Một phần (lưu người tạo/thời điểm; chưa có bảng audit chung) |
| NFR-10 | Pháp lý | Tuân thủ Nghị định 13/2023/NĐ-CP về bảo vệ dữ liệu cá nhân; dữ liệu cư dân chỉ cung cấp cho cơ quan có thẩm quyền. | Đáp ứng một phần (RBAC + log báo cáo và tra cứu) |
| NFR-11 | Quyền riêng tư | Báo cáo gửi bên ngoài mặc định không chứa thông tin cá nhân chi tiết; mức chi tiết cá nhân phải nêu mục đích và số văn bản yêu cầu. | Đáp ứng |
| NFR-12 | Toàn vẹn dữ liệu | Thay đổi do cư dân đề nghị chỉ có hiệu lực sau khi BQT duyệt. | Đáp ứng |
| NFR-13 | Toàn vẹn dữ liệu | Không sửa, xóa khoản thu đã phát sinh giao dịch; kỳ đã đóng không ghi thêm. | Đáp ứng |
| NFR-14 | Độ chính xác | Tiền lưu NUMERIC/BigDecimal; làm tròn đến 1 đồng (HALF_UP). | Đáp ứng |
| NFR-15 | Toàn vẹn dữ liệu | Thống kê, báo cáo lấy trực tiếp từ dữ liệu giao dịch gốc. | Đáp ứng |
| NFR-16 | Cấu hình | Đơn giá phí dịch vụ, quản lý, gửi xe, điện, nước cấu hình được, không hardcode. | Đáp ứng |
| NFR-17 | Lưu trữ | Hồ sơ cư dân, lịch sử thu phí, chứng từ lưu ít nhất 5 năm. | Đáp ứng thiết kế (không xóa cứng) |
| NFR-18 | Độ tin cậy | Dữ liệu lưu tập trung trên PostgreSQL 17; volume Docker bền vững; sao lưu định kỳ (đề xuất hằng ngày bằng pg_dump). | Một phần (chưa có script sao lưu) |
| NFR-19 | Khả dụng | Sẵn sàng trong giờ làm việc; lỗi một chức năng không dừng toàn hệ thống; container tự khởi động lại, có health check. | Đáp ứng |
| NFR-20 | Ràng buộc công nghệ | Ứng dụng web: backend Java 25 + Spring Boot 4.1 (REST, JWT), frontend React 18 + Vite 6, CSDL PostgreSQL 17, đóng gói Docker Compose. (Sửa: bản gốc ghi “Java desktop + MySQL/JDBC”.) | Đáp ứng |
| NFR-21 | Đồng thời | Nhiều người dùng đồng thời không xung đột dữ liệu (khóa bi quan + version). | Đáp ứng |
| NFR-22 | Khả năng sử dụng | Giao diện tiếng Việt; thao tác thường dùng ≤ 3 bước; hỗ trợ giao diện tối. | Đáp ứng |
| NFR-23 | Tương thích | Tiếng Việt có dấu (UTF-8) cho dữ liệu, báo cáo, biên lai. | Đáp ứng |
| NFR-24 | Tương thích | Xuất báo cáo Excel (XLSX), PDF; biên bản giao nhận PDF/DOCX. | Đáp ứng |
| NFR-25 | Độ chính xác | Mã QR là QR tĩnh của tài khoản BQT kèm cú pháp chuẩn [Mã căn hộ] [Kỳ thu]. | Đáp ứng |
| NFR-26 | Khả năng sử dụng | Thông báo được phân mức quan trọng; cư dân lọc được thông báo quan trọng. | Đáp ứng |
| NFR-27 | Bảo trì | Mã nguồn chia lớp Controller – Service – Repository; frontend chia pages/components/api. | Đáp ứng |
