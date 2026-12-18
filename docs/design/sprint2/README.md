# BlueMoon · Báo cáo thiết kế giao diện Sprint 2

Ngày: 18/12/2026 · Phạm vi: phần "Làm nốt Figma cho Sprint 2"

## 1. Kết quả

| Sản phẩm | Ở đâu |
|---|---|
| Bảng thiết kế Sprint 2 (canvas, 7 trang, 54 artboard) | Bản canvas riêng trên claude.ai của người làm thiết kế, chưa chia sẻ cho nhóm nên thành viên khác không mở được. Nội dung tương đương là ảnh trong `screens/` và `proposed/` |
| 47 màn hình Sprint 2, PNG @2x (1440 px desktop, 390 px mobile) | `docs/design/sprint2/screens/` |
| 6 màn đề xuất sửa cho 3 màn đang vỡ giao diện | `docs/design/sprint2/proposed/` |
| CSS đề xuất để sửa 3 màn đó (dùng token có sẵn trong theme.css) | `docs/design/sprint2/proposed/sprint2-ui-fixes.css` |
| Toàn bộ ảnh để kéo thả vào Figma | thư mục `screens/` và `proposed/` |
| Script tạo dữ liệu mẫu và script chụp màn (cách chạy trong `tools/README.md`) | `docs/design/sprint2/tools/` |

Tên file ảnh theo mẫu `<vai trò>__<US>-<tên màn>.png`, ví dụ `ketoan__US15-thu-tien-mat.png`.
Vai trò: `bqt` Ban quản trị, `ketoan` Kế toán, `cudan` Cư dân, `cudan-mobile` Cư dân trên điện thoại, `coquan` Cơ quan chức năng.

## 2. Phạm vi Sprint 2 (theo SE_07-W02-Product backlog trên Drive)

| US | Chức năng | Màn đã thiết kế |
|---|---|---|
| US-07 | Tra cứu, xác thực cư trú (cơ quan chức năng) | Tra cứu, kết quả, hồ sơ hộ, hồ sơ nhân khẩu |
| US-15 | Thu tiền mặt tại quầy | Chọn hộ, chọn khoản thu, danh sách phiếu thu, phiếu thu in được |
| US-16 | Theo dõi công nợ | Bảng công nợ theo kỳ, lọc theo trạng thái |
| US-17 | Cư dân tra cứu công nợ | Desktop và mobile |
| US-18 | Đợt vận động đóng góp | Danh sách, chi tiết, tạo đợt, ghi nhận đóng góp, góc nhìn cư dân |
| US-21 | Tài khoản ngân hàng và QR | BQT cấu hình, cư dân xem QR (desktop, mobile) |
| US-24 | Phát thông báo thu phí | Chi tiết kỳ thu với khối Thông báo tới cư dân |
| US-25 | Nhắc nợ | Hộp xác nhận gửi nhắc nợ |
| US-26 | Thông báo chung | Danh sách đợt gửi, chi tiết đợt, soạn thông báo |
| US-27 | Cư dân xem thông báo | Desktop, mobile, kèm bản đề xuất sửa |
| US-29 | Thu hộ điện, nước, internet, gửi xe | Bảng nhập chỉ số, cấu hình dịch vụ (bậc thang giá điện) |
| US-33 | Góp ý, đánh giá dịch vụ | Cư dân gửi, cư dân xem, BQT quản lý, BQT phản hồi |
| US-34 | Tổng quan thu phí | Dashboard thu phí |
| US-35 | Báo cáo thu phí | Điều kiện lập báo cáo và kết quả |
| US-36 | Thống kê đợt đóng góp, biên bản bàn giao | Thống kê và biên bản, kèm bản đề xuất sửa |
| US-37 | Báo cáo dân cư cho công an, PCCC | Góc nhìn BQT và cơ quan chức năng |

Thêm 5 trang chủ theo vai trò.

## 3. Cách làm

1. Tìm thiết kế cũ: Drive không có file Figma. File Figma Sprint 1 được ghi trong `docs/PROTOTYPE_WIREFRAME_REPORT.md` (file `Om3u1MbUXlSfRC6l8iN4px`). Phiên làm việc này chưa có kết nối Figma nên không mở hay sửa được file đó.
2. Xác định Sprint 2: 16 user story có cột "Sprint dự kiến = Sprint 2" trong Product backlog.
3. Nhánh `sprint_1` đã có đủ code cho cả 16 US. Vì vậy thiết kế Sprint 2 được dựng từ chính giao diện thật, để bản thiết kế khớp với sản phẩm và không lệch như Sprint 1.
4. Chạy backend (Spring Boot, PostgreSQL) và frontend (Vite) cục bộ, khôi phục `backend/bluemoon.backup` (23 hộ, 64 nhân khẩu, 12 tài khoản), rồi tạo thêm dữ liệu Sprint 2 qua API: 3 kỳ thu (10, 11, 12/2026), thu hộ điện, nước, xe, internet, 47 phiếu thu, 3 đợt vận động và 1 biên bản bàn giao, 7 đợt thông báo, 8 góp ý có phản hồi, cấu hình ngân hàng kèm mã QR.
5. Chụp từng màn theo từng vai trò bằng tài khoản thật, cả trạng thái mở hộp thoại và kết quả.
6. Gom vào bảng thiết kế theo trang vai trò, đặt tên artboard theo mã US.

## 4. Phát hiện cần nhóm xử lý

| Mức | Màn | Vấn đề | Đề xuất |
|---|---|---|---|
| Lỗi giao diện | US-27 Thông báo (cư dân) | Danh sách hiện như nút trình duyệt thô, chữ căn giữa, có dấu chấm đầu dòng. `styles.css` không có CSS cho `.notice-list`, `.notice-item`. | Thêm CSS trong `proposed/sprint2-ui-fixes.css` |
| Lỗi giao diện | US-33 Chi tiết góp ý | Danh sách phản hồi dùng chung class trên nên cũng không có kiểu, tên người và giờ dính liền. | Cùng file CSS |
| Lỗi giao diện | US-36 Thống kê đợt đóng góp | `.two-col` dùng `1fr 1fr`, hai bảng tràn khỏi thẻ, cột Số tiền bị cắt. | `minmax(0,1fr)` và xếp chồng hai bảng |
| Lỗi nghiệp vụ | US-29 Thu hộ | API tạo khoản thu từ chối khoản bắt buộc kiểu MANUAL, nhưng `UtilityRateService` chỉ nhận khoản bắt buộc kiểu MANUAL. Người dùng không cấu hình thu hộ được trên giao diện. Khi dựng dữ liệu mẫu phải chèn thẳng vào cơ sở dữ liệu. | Cho phép MANDATORY + MANUAL ở `FeeCategoryService`, hoặc cho cấu hình thu hộ tự tạo danh mục |
| Màu sắc | Toàn bộ | Figma Sprint 1 dùng teal `#117784`, thanh điều hướng `#123D48`. Code hiện tại dùng navy `#284E72`, sidebar `#1B262C`. | Bộ Sprint 2 theo code. Nên cập nhật trang Components của Figma Sprint 1 cho khớp |
| Gợi ý | Trang chủ BQT | Khối Thông báo mới nhất bị lấp bởi thông báo tự động phản hồi góp ý. | Lọc riêng thông báo chung |

Ba lỗi giao diện chưa được sửa trong code. Phần này chỉ làm thiết kế, nên CSS đề xuất để riêng cho nhóm áp dụng.

## 5. Đưa vào Figma

Phiên này chưa nối được Figma, nên các frame chưa nằm trong file Figma của nhóm. Hai cách:

- Nhanh: mở file Figma Sprint 1, tạo trang `04 · Sprint 2`, kéo cả thư mục `screens` và `proposed` vào trang. Figma tạo mỗi ảnh thành một frame đúng kích thước (ảnh @2x, đặt về 50% hoặc đổi tên theo tên file).
- Nếu muốn frame chỉnh sửa được từng lớp: chạy app cục bộ (`DOCKER.md`), dùng plugin html.to.design trên từng đường dẫn trong `tools/plan.json`.

Khi bật kết nối Figma cho dự án, có thể làm tiếp phần đối chiếu với file Sprint 1.

## 6. Giới hạn

- Dữ liệu trong ảnh là dữ liệu mẫu, không phải dữ liệu thật của chung cư.
- Ảnh chụp chế độ sáng. Chế độ tối có trong app nhưng chưa chụp.
- Chưa kiểm thử với người dùng thật.
