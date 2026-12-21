# Visionary Scenarios – Quy trình tương lai

> Bản rà soát ngày 18/12/2026, đối chiếu mã nguồn nhánh `sprint_1` (commit 48cf62c). File gốc trong Drive giữ nguyên. Bảng tính tương ứng: `SE_07_Requirements_DaRaSoat.xlsx`. Cập nhật 19/12/2026 theo commit 355c6ef (yêu cầu sửa chữa, đăng ký gửi xe, nhật ký tra cứu cư trú). Cập nhật tiếp 19/12/2026 theo commit b638120 (tự động tính phí gửi xe, ảnh đính kèm yêu cầu sửa chữa, đổi chỗ để xe).

| Bước | Quy trình tương lai | Ai thực hiện | Hệ thống hỗ trợ | Lợi ích | Phiên bản | US | Trạng thái |
|---|---|---|---|---|---|---|---|
| 1 | Đăng nhập và quản lý quyền truy cập | Mọi người dùng; Ban quản trị cấp tài khoản | Đăng nhập an toàn (JWT), quản lý tài khoản, gán vai trò (BQT, Kế toán, Cư dân, Cơ quan chức năng), khóa/mở khóa, đặt lại mật khẩu. | Bảo vệ dữ liệu cư dân, ngăn truy cập trái phép. | v1.0 | US-08, US-09, US-10 | Hoàn thành |
| 2 | Quản lý căn hộ, hộ gia đình, nhân khẩu và biến động | Ban quản trị | Lưu căn hộ, hộ khẩu, nhân khẩu, tình trạng cư trú; ghi biến động và lưu lịch sử; tìm nhanh theo tên, căn hộ, số hộ khẩu. | Thay sổ sách giấy, dữ liệu tập trung, sẵn sàng cung cấp cho cơ quan chức năng. | v1.0 | US-01..04, US-38 | Hoàn thành |
| 3 | Cư dân đề nghị cập nhật thông tin, khai báo tạm vắng/tạm trú | Cư dân, Ban quản trị | Cư dân xem hộ mình, gửi đề nghị; BQT duyệt hoặc từ chối trước khi ghi vào CSDL. | Cư dân chủ động mà dữ liệu vẫn được kiểm duyệt. | v1.0 | US-05, US-06 | Hoàn thành |
| 4 | Tạo khoản thu, tính phí và lập danh sách thu | Kế toán, Ban quản trị | Khoản thu bắt buộc/tự nguyện với phương thức tính, đơn giá, chu kỳ, hạn nộp; tự tính theo diện tích; lập danh sách đầu kỳ (thủ công hoặc tự động ngày 1 hằng tháng). | Không tính tay, không nhầm khoản bắt buộc với tự nguyện. | v1.0 | US-12, US-13, US-14 | Hoàn thành |
| 5 | Gửi thông báo thu phí và nhắc nợ | Kế toán, Ban quản trị | Tự tạo và gửi thông báo số tiền cần đóng; nhắc nợ hộ còn nợ/quá hạn; gửi lại phần lỗi. | Tiết kiệm in ấn, giảm nợ đọng. | v1.0 | US-24, US-25 | Hoàn thành |
| 6 | Ghi nhận nộp phí tại quầy | Kế toán, Ban quản trị | Ghi tiền mặt theo từng khoản, lập phiếu thu, gạch nợ tức thì, chống ghi trùng khi nhiều người thao tác. | Số liệu chính xác, có chứng từ đối chiếu. | v1.0 | US-15 | Hoàn thành |
| 7 | Theo dõi công nợ | Ban quản trị, Kế toán, Cư dân | Danh sách hộ đã nộp/nộp một phần/chưa nộp/quá hạn; cư dân xem công nợ, lịch sử nộp, phiếu thu của hộ mình. | Đôn đốc đúng đối tượng; cư dân chủ động nộp. | v1.0 | US-16, US-17 | Hoàn thành |
| 8 | Gửi thông báo chung đến cư dân | Ban quản trị | Soạn thông báo (bảo trì, điện nước, an ninh, chung) gửi một hộ, nhóm hộ, theo tầng hoặc tất cả; phân mức quan trọng. | Cư dân nhận tin kịp thời, không bị làm phiền. | v1.0 | US-26, US-27 | Hoàn thành |
| 9 | Quản lý đợt đóng góp, thống kê và biên bản giao nhận | Ban quản trị, Kế toán | Tạo đợt, ghi đóng góp; thống kê theo đợt; lập và xuất biên bản giao nhận (PDF/DOCX). | Minh bạch quỹ tự nguyện. | v1.0 | US-18, US-36 | Hoàn thành |
| 10 | Thống kê và báo cáo thu phí | Ban quản trị, Kế toán | Bảng tổng quan đã thu, còn thiếu, tỷ lệ; thống kê tháng/năm; báo cáo xuất Excel/PDF. | Nắm nhanh tình hình tài chính. | v1.0 | US-34, US-35 | Hoàn thành |
| 11 | Cung cấp thông tin cho cơ quan chức năng | Cơ quan chức năng, Ban quản trị | Tra cứu, xác thực cư trú (chỉ xem); báo cáo cư trú, biến động, PCCC; ghi log truy cập dữ liệu cá nhân. | Đáp ứng nhanh, đúng quy định, bảo vệ dữ liệu cá nhân. | v1.0 | US-07, US-37 | Hoàn thành |
| 12 | Thu hộ dịch vụ tòa nhà (điện, nước, internet, gửi xe) | Kế toán, Ban quản trị | Cấu hình đơn giá/bậc thang/VAT; nhập tay hoặc Excel; cộng vào công nợ của hộ trong kỳ. | Thu hộ gọn trong một lần thu. | v1.0 (sớm từ v2.0) | US-29 | Hoàn thành |
| 13 | Thanh toán qua QR tĩnh | Cư dân, Ban quản trị | Hiển thị tài khoản, QR tĩnh, cú pháp [Mã căn hộ] [Kỳ thu]; BQT cấu hình tài khoản. Đối soát và xác nhận chuyển khoản thủ công trên hệ thống: chưa làm. | Cư dân chuyển tiền tiện, hạn chế sai sót. | v1.0 (QR) / v2.0 (đối soát) | US-21, US-22 | Hoàn thành một phần |
| 14 | Góp ý, đánh giá dịch vụ | Cư dân, Ban quản trị | Cư dân gửi góp ý/khiếu nại/đánh giá kèm ảnh; BQT phản hồi, đổi trạng thái; cư dân nhận thông báo. | Lắng nghe cư dân, nâng chất lượng dịch vụ. | v1.0 (sớm từ v3.0) | US-33 | Hoàn thành một phần |
| 15 | Đăng ký phương tiện, báo cáo sự cố | Cư dân, Ban quản trị, Kế toán | Cư dân đăng ký xe, xem chỗ để xe và mức phí; BQT / Kế toán duyệt, xếp chỗ. Cư dân gửi yêu cầu sửa chữa (báo sự cố), theo dõi tiến độ; BQT / Kế toán cập nhật trạng thái, hệ thống lưu lịch sử và thông báo cho hộ. Từ commit b638120: phí gửi xe hằng tháng của các xe đang gửi được tự động đưa vào kỳ thu (nút ở trang thu hộ và tác vụ đầu tháng); yêu cầu sửa chữa đính kèm được tối đa 5 ảnh sự cố. | Dịch vụ tòa nhà trọn gói. | v1.1 (sớm từ v2.0 / v3.0) | US-28, US-30, US-31, US-32 | Hoàn thành |

## Ngoài phạm vi

- Quản lý khoản chi và công khai thu chi quỹ (Trang tính3 bước 13; góp ý của nhóm SE_04).
- Tính thuế, kê khai và thông báo thuế tới hộ (Trang tính3 bước 14; RAW-041, 045, 049, 052).
- Cổng thanh toán tự động, ví điện tử, hóa đơn điện tử (RAW-036, 064).
- Đăng nhập VNeID, nhóm chat Zalo/Facebook, camera, đăng ký khách, mượn dụng cụ (RAW-059, 060, 062, 065, 066, 069).
- Ứng dụng di động gốc; tích hợp IoT (theo Product Vision).
