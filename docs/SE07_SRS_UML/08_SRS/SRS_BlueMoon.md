---
title: "ĐẶC TẢ YÊU CẦU PHẦN MỀM (SRS) – HỆ THỐNG QUẢN LÝ CHUNG CƯ BLUEMOON"
subtitle: "IT3180 – Nhóm SE_07 · Phiên bản 1.2 (sau Sprint 2, cập nhật theo commit b638120) · 19/12/2026"
lang: vi
toc: true
toc-title: "Mục lục"
---

# Lịch sử phiên bản

| Phiên bản | Ngày | Nội dung |
|---|---|---|
| 1.0 | 18/12/2026 | Bản SRS đầu tiên, tổng hợp từ tài liệu trên Drive (As-Is, Visionary, Client wishlist, User story, AC, Product backlog, NFR) đã rà soát và đối chiếu với mã nguồn nhánh `sprint_1` (commit 48cf62c). |
| 1.1 | 19/12/2026 | Cập nhật theo commit 355c6ef: yêu cầu sửa chữa (US-31, US-32), đăng ký gửi xe (US-30 và phần danh mục phương tiện của US-28), ghi nhật ký tra cứu cư trú (US-07 AC4). Thêm UC42–UC45, sửa UC15; thêm AD 9.38, 9.39, SD 10.39, 10.40, sơ đồ lớp CL10; mô hình dữ liệu 28 bảng; cập nhật màn hình, ma trận truy vết và mục 9. |
| 1.2 | 19/12/2026 | Cập nhật theo commit b638120: tự động lập khoản thu hộ gửi xe từ các xe đang gửi (US-28), tải ảnh đính kèm yêu cầu sửa chữa (US-31), yêu cầu sửa chữa xem theo hộ, đổi chỗ để xe sau khi duyệt, cư dân tự ngừng gửi không ghi đè người duyệt. US-28, US-31 chuyển sang Hoàn thành; sửa UC42–UC45, UC29, UC30; sửa AD 9.37–9.39, SD 10.37, 10.39, 10.40, sơ đồ UC04, UC05, CL00, CL10, CP01; mô hình dữ liệu 29 bảng (thêm repair_attachment); 141 endpoint; cập nhật ma trận truy vết và mục 9. Bổ sung cùng ngày theo bản sửa sau commit b638120: tác vụ đầu tháng lập phí gửi xe trước khi gửi thông báo thu phí; cấu hình đơn giá thu hộ từ chối danh mục phí đã dùng cho dịch vụ khác; sửa UC29, UC45, AD 9.37, SD 10.37, 10.40, CL10, mục 9. |

# 1. Giới thiệu

## 1.1 Mục đích

Tài liệu này đặc tả đầy đủ yêu cầu chức năng và phi chức năng của hệ thống quản lý chung cư BlueMoon, làm căn cứ chung cho nhóm phát triển, người kiểm thử, Ban quản trị chung cư (khách hàng) và giảng viên đánh giá. Nội dung phản ánh đúng hệ thống đã xây dựng sau Sprint 2; những gì chưa làm được ghi rõ ở mục 9.

## 1.2 Phạm vi sản phẩm

BlueMoon là ứng dụng web giúp Ban quản trị và kế toán chung cư BlueMoon thay sổ giấy và Excel trong các việc: quản lý căn hộ, hộ gia đình, nhân khẩu và biến động cư trú; lập và thu các khoản phí bắt buộc, khoản đóng góp tự nguyện, khoản thu hộ điện, nước, internet, gửi xe; theo dõi công nợ; gửi thông báo; tiếp nhận góp ý và yêu cầu sửa chữa; duyệt đăng ký gửi xe; lập báo cáo cho Ban quản trị và cơ quan chức năng. Cư dân dùng hệ thống để xem hộ của mình, công nợ, thông tin chuyển khoản, thông báo, gửi đề nghị, góp ý, yêu cầu sửa chữa và đăng ký gửi xe.

Ngoài phạm vi phiên bản 1.0:


- Quản lý khoản chi và công khai thu chi quỹ (Trang tính3 bước 13; góp ý của nhóm SE_04).
- Tính thuế, kê khai và thông báo thuế tới hộ (Trang tính3 bước 14; RAW-041, 045, 049, 052).
- Cổng thanh toán tự động, ví điện tử, hóa đơn điện tử (RAW-036, 064).
- Đăng nhập VNeID, nhóm chat Zalo/Facebook, camera, đăng ký khách, mượn dụng cụ (RAW-059, 060, 062, 065, 066, 069).
- Ứng dụng di động gốc; tích hợp IoT (theo Product Vision).

## 1.3 Định nghĩa, từ viết tắt

| Thuật ngữ | Ý nghĩa |
|---|---|
| BQT | Ban quản trị chung cư (vai trò `BQT`) |
| Kế toán | Vai trò `ACCOUNTANT` |
| Cư dân | Vai trò `RESIDENT`, tài khoản gắn với một nhân khẩu |
| Cơ quan chức năng | Vai trò `AUTHORITY` (công an khu vực, tổ dân phố...) |
| Hộ gia đình | Đơn vị cư trú gắn với một căn hộ, có một chủ hộ |
| Nhân khẩu | Một người thuộc hộ gia đình |
| Biến động | Chuyển đến, chuyển đi, chuyển hộ, sinh, mất, tạm vắng, tạm trú, trở về |
| Khoản thu | Loại phí: bắt buộc (MANDATORY) hoặc tự nguyện (VOLUNTARY) |
| Kỳ thu | Khoảng thời gian thu phí (thường là một tháng) |
| Khoản phải thu (receivable) | Số tiền một hộ phải nộp cho một khoản thu trong một kỳ |
| Thu hộ | Khoản BQT thu thay nhà cung cấp: điện, nước, internet, gửi xe |
| US, AC | User story, Acceptance criteria |
| UC, AD, SD | Use case, Activity diagram, Sequence diagram |
| JWT | JSON Web Token dùng để xác thực |

## 1.4 Tài liệu tham khảo

- Thư mục dự án trên Google Drive (As-Is, Visionary, Client wishlist, UserStory, Epic, Features, Traceability, NFR, Product backlog, RawLog, ProductVision, sprint1_review).
- `Software_Design_Description.md` và `docs/UML/*` trong repo (bản Sprint 1).
- Mã nguồn nhánh `sprint_1`: `backend/` (Spring Boot), `frontend2/` (React), `docker-compose.yml`.
- Các tài liệu kèm theo bộ này: `01_Requirements` đến `07_UseCase_Spec`.

## 1.5 Cấu trúc tài liệu

Mục 2 mô tả tổng quan; mục 3 đặc tả yêu cầu chức năng theo phân hệ (user story, acceptance criteria, use case); mục 4 giao diện ngoài; mục 5 yêu cầu phi chức năng; mục 6 mô hình dữ liệu; mục 7 kiến trúc; mục 8 ma trận truy vết; mục 9 khoảng trống và vấn đề mở. Phụ lục liệt kê activity và sequence diagram.

# 2. Mô tả tổng quan

## 2.1 Bối cảnh sản phẩm

Hiện tại chung cư quản lý bằng sổ hộ khẩu giấy, Excel và thông báo giấy. Bảng dưới tóm tắt quy trình hiện tại (As-Is) và các user story giải quyết điểm đau. Chi tiết: `01_Requirements/01_AsIs_Scenarios.md`.


| Bước | Quy trình hiện tại | Điểm đau | US giải quyết |
|--------|-----------------|------------------------|-----------|
| 1 | Quản lý thông tin hộ gia đình, nhân khẩu | Phải lục sổ giấy mới biết hộ nào có ai sinh sống; dữ liệu phân tán, dễ cũ, khó tìm theo tên, căn hộ, số hộ khẩu. | US-01, US-02, US-04, US-38 |
| 2 | Cập nhật biến động nhân khẩu (chuyển đến/đi, sinh, mất, tạm vắng, tạm trú) | Cư dân phải đến trực tiếp; cập nhật chậm; không lưu lịch sử biến động nên khó truy xuất khi cơ quan chức năng hỏi. | US-03, US-05, US-06 |
| 3 | Lập danh sách khoản phải thu hằng tháng | Tính tay từng hộ mỗi tháng, dễ sai khi nhân số liệu; đơn giá thay đổi theo thời điểm nên phải sửa công thức thủ công. | US-12, US-13, US-14 |
| 4 | Thông báo thu tiền đến từng hộ | Tốn công soạn, in và phát giấy; không biết hộ đã nhận hay chưa. | US-24 |
| 5 | Thu tiền và ghi nhận khoản nộp | Ghi chép thủ công dễ sót hoặc nhầm số tiền; chữ viết tay khó tra cứu; tiền chuyển khoản phải tự đối soát sao kê bằng mắt. | US-15, US-21, US-22 |
| 6 | Theo dõi công nợ và nhắc nợ | Khó biết ngay hộ nào đã đóng, hộ nào còn nợ; nhắc nợ thủ công, dễ bỏ sót hoặc nhắc nhầm. | US-16, US-25 |
| 7 | Thu các khoản đóng góp tự nguyện theo đợt (quỹ vì người nghèo, biển đảo, từ thiện…) | Mỗi đợt một tờ riêng, dễ lẫn với khoản bắt buộc; dễ mất, khó tổng hợp, khó chứng minh minh bạch. | US-18, US-36 |
| 8 | Thu hộ phí gửi xe, điện, nước, internet | Tính phí gửi xe bằng tay theo loại xe (xe máy 70.000 đ, ô tô 1.200.000 đ/xe/tháng); nhập số điện, nước từng hộ thủ công, dễ nhầm hộ. | US-29, US-28 |
| 9 | Thống kê, báo cáo thu phí cho BQT, chính quyền, tổ dân phố | Tổng hợp tốn thời gian, dễ sai; khó biết nhanh đã thu bao nhiêu, còn thiếu bao nhiêu. | US-34, US-35, US-36 |
| 10 | Cung cấp thông tin hộ, nhân khẩu cho cơ quan chức năng | Mất công tìm lại trong sổ; không có lịch sử biến động nên đáp ứng chậm, dễ thiếu sót; không kiểm soát được ai đã xem dữ liệu. | US-07, US-37 |
| 11 | Cư dân tra cứu thông tin phí, công nợ, thông báo | Cư dân không tự tra cứu được tình trạng đóng phí, công nợ; BQT mất thời gian giải đáp riêng từng người. | US-17, US-27 |
| 12 | Tiếp nhận góp ý, phản ánh của cư dân | Không có nơi lưu tập trung; cư dân không biết ý kiến đã được xử lý đến đâu. | US-33 |

Quy trình mục tiêu (Visionary) sau khi có hệ thống: `01_Requirements/02_Visionary_Scenarios.md`.


| Bước | Quy trình mục tiêu | Ai thực hiện | US | Trạng thái |
|--------|----------------|--------------|-----------|-----------|
| 1 | Đăng nhập và quản lý quyền truy cập | Mọi người dùng; Ban quản trị cấp tài khoản | US-08, US-09, US-10 | Hoàn thành |
| 2 | Quản lý căn hộ, hộ gia đình, nhân khẩu và biến động | Ban quản trị | US-01..04, US-38 | Hoàn thành |
| 3 | Cư dân đề nghị cập nhật thông tin, khai báo tạm vắng/tạm trú | Cư dân, Ban quản trị | US-05, US-06 | Hoàn thành |
| 4 | Tạo khoản thu, tính phí và lập danh sách thu | Kế toán, Ban quản trị | US-12, US-13, US-14 | Hoàn thành |
| 5 | Gửi thông báo thu phí và nhắc nợ | Kế toán, Ban quản trị | US-24, US-25 | Hoàn thành |
| 6 | Ghi nhận nộp phí tại quầy | Kế toán, Ban quản trị | US-15 | Hoàn thành |
| 7 | Theo dõi công nợ | Ban quản trị, Kế toán, Cư dân | US-16, US-17 | Hoàn thành |
| 8 | Gửi thông báo chung đến cư dân | Ban quản trị | US-26, US-27 | Hoàn thành |
| 9 | Quản lý đợt đóng góp, thống kê và biên bản giao nhận | Ban quản trị, Kế toán | US-18, US-36 | Hoàn thành |
| 10 | Thống kê và báo cáo thu phí | Ban quản trị, Kế toán | US-34, US-35 | Hoàn thành |
| 11 | Cung cấp thông tin cho cơ quan chức năng | Cơ quan chức năng, Ban quản trị | US-07, US-37 | Hoàn thành |
| 12 | Thu hộ dịch vụ tòa nhà (điện, nước, internet, gửi xe) | Kế toán, Ban quản trị | US-29 | Hoàn thành |
| 13 | Thanh toán qua QR tĩnh | Cư dân, Ban quản trị | US-21, US-22 | Hoàn thành một phần |
| 14 | Góp ý, đánh giá dịch vụ | Cư dân, Ban quản trị | US-33 | Hoàn thành một phần |
| 15 | Đăng ký phương tiện, báo cáo sự cố | Cư dân, Ban quản trị, Kế toán | US-28, US-30, US-31, US-32 | Hoàn thành |


## 2.2 Chức năng chính


| Epic | Tên | Mô tả |
|------------|--------------------|----------------------------|
| EP-01 | Quản lý hộ gia đình và nhân khẩu | Quản lý căn hộ, hộ khẩu, nhân khẩu, biến động và lịch sử cư trú |
| EP-02 | Tài khoản và phân quyền | Đăng nhập, quản lý tài khoản, đổi mật khẩu và phân quyền |
| EP-03 | Quản lý khoản thu và thu phí | Tạo khoản thu, tính phí, lập danh sách thu, ghi nhận nộp tiền, công nợ, đóng góp |
| EP-05 | Thanh toán qua QR tĩnh và đối soát thủ công | Hiển thị QR tĩnh, thông tin chuyển khoản; đối soát thủ công |
| EP-06 | Thông báo | Thông báo thu phí, nhắc nợ, thông báo chung, hộp thư cư dân |
| EP-07 | Dịch vụ tòa nhà (thu hộ) | Thu hộ điện, nước, internet, gửi xe theo kỳ; đăng ký phương tiện |
| EP-08 | Phản hồi và báo cáo sự cố | Góp ý, đánh giá dịch vụ; báo cáo sự cố |
| EP-09 | Thống kê và báo cáo | Tổng quan thu phí, báo cáo thu phí, thống kê đóng góp, báo cáo cư trú |


![Tổng quan use case](../02_UseCase/UC00_TongQuan.png)

## 2.3 Người dùng và đặc điểm

| Tác nhân | Đặc điểm | Quyền chính |
|---|---|---|
| Ban quản trị (BQT) | Vài người, dùng máy tính văn phòng, quen Excel | Toàn quyền quản lý cư trú, tài khoản, khoản thu, kỳ thu, đóng sổ, thông báo chung, góp ý, đợt vận động, biên bản; xử lý yêu cầu sửa chữa, duyệt đăng ký gửi xe |
| Kế toán | 1–2 người, thao tác nhiều với số liệu | Khoản thu, kỳ thu, lập danh sách phải thu, thu tiền, công nợ, thu hộ, thông báo thu phí / nhắc nợ, báo cáo; xử lý yêu cầu sửa chữa, duyệt đăng ký gửi xe; xem dữ liệu cư trú |
| Cư dân | Nhiều người, đủ lứa tuổi, chủ yếu dùng điện thoại | Xem hộ, công nợ, QR chuyển khoản, thông báo, đóng góp; gửi đề nghị, góp ý, yêu cầu sửa chữa; đăng ký gửi xe |
| Cơ quan chức năng | Cán bộ được BQT cấp tài khoản | Tra cứu xác thực cư trú, báo cáo cư trú / biến động / PCCC (chỉ đọc) |
| Bộ lập lịch (hệ thống) | Tác nhân thời gian | Tự tạo kỳ thu và danh sách phải thu ngày 1 hằng tháng |

## 2.4 Môi trường vận hành

- Máy chủ chạy Docker Compose: PostgreSQL 17, backend Spring Boot 4.1 (Java 25), frontend React 18 + Vite 6 phục vụ qua nginx (cổng 3000), nginx chuyển `/api/v1/` sang backend (cổng 8080).
- Người dùng dùng trình duyệt hiện đại (Chrome, Edge, Firefox, Safari) trên máy tính hoặc điện thoại; giao diện co giãn theo màn hình.

## 2.5 Ràng buộc thiết kế và triển khai

- Ngôn ngữ giao diện, dữ liệu, thông báo lỗi: tiếng Việt; tiền tệ VND làm tròn đến đồng; múi giờ nghiệp vụ Asia/Ho_Chi_Minh.
- Kiến trúc client–server, REST API JSON tại tiền tố `/api/v1`, xác thực JWT không trạng thái.
- Cơ sở dữ liệu quan hệ PostgreSQL; không xóa cứng dữ liệu nghiệp vụ (hộ chỉ ngừng hoạt động, nhân khẩu xóa mềm).
- Mã nguồn quản lý trên GitHub, làm theo Scrum (sprint 2 tuần).

## 2.6 Giả định và phụ thuộc

- Mỗi căn hộ có tối đa một hộ gia đình đang sinh sống.
- Thông báo được gửi trong hệ thống (kênh IN_APP); chưa tích hợp SMS / email / Zalo.
- Thanh toán chuyển khoản do cư dân tự thực hiện qua app ngân hàng; hệ thống chưa nhận dữ liệu từ ngân hàng.
- Đơn giá điện, nước, internet do BQT cấu hình theo thông báo của nhà cung cấp.

# 3. Yêu cầu chức năng

Mỗi yêu cầu chức năng tương ứng một user story (US). Bảng tổng hợp dưới đây cho thấy độ ưu tiên (MoSCoW), sprint và trạng thái thực tế trong mã nguồn. Acceptance criteria đầy đủ (dạng Given / When / Then, đã rà soát) nằm ngay dưới mỗi phân hệ; đặc tả use case chi tiết ở mục 3.8.


| US | Nội dung | Ưu tiên | Sprint | Trạng thái |
|-------|---------------------------|--------|---------|---------|
| US-01 | As a ban quản trị, I want to thêm mới, cập nhật và ngừng/kích hoạt lại hộ gia đình (mã hộ khẩu, căn hộ, chủ hộ), so that theo dõi chính xác danh sách hộ và lấy diện tích căn hộ làm căn cứ tính phí. | Must | Sprint 1 | Hoàn thành |
| US-02 | As a ban quản trị, I want to quản lý danh sách nhân khẩu trong từng hộ (thêm, sửa, xóa mềm, đổi chủ hộ), so that nắm bắt số lượng người thực tế đang cư trú thay vì tra cứu sổ sách thủ công. | Must | Sprint 1 | Hoàn thành |
| US-03 | As a ban quản trị, I want to ghi nhận các biến động cư trú (chuyển đến, chuyển đi, chuyển hộ, sinh, mất, tạm vắng, tạm trú, trở về) và lưu lại lịch sử, so that dữ liệu cư dân luôn chuẩn xác và sẵn sàng cung cấp cho công an/chính quyền. | Must | Sprint 1 | Hoàn thành |
| US-04 | As a ban quản trị hoặc kế toán, I want to tìm kiếm nhanh hộ gia đình và nhân khẩu theo họ tên (gõ không dấu vẫn tìm được), số căn hộ hoặc mã hộ khẩu, so that xử lý công việc và tra cứu thông tin tức thì. | Must | Sprint 1 | Hoàn thành |
| US-05 | As a cư dân, I want to xem thông tin hộ của mình và gửi đề nghị chỉnh sửa thông tin cá nhân, nhân khẩu, so that dữ liệu luôn chuẩn xác mà không cần đến gặp trực tiếp Ban quản trị. | Must | Sprint 1 | Hoàn thành |
| US-06 | As a cư dân, I want to gửi tờ khai tạm vắng, tạm trú trực tuyến cho Ban quản trị phê duyệt, so that tiết kiệm thời gian đi lại làm thủ tục. | Must | Sprint 1 | Hoàn thành |
| US-07 | As a cơ quan chức năng, I want to tra cứu và xác thực thông tin cư trú của cư dân ở chế độ chỉ xem khi được cấp quyền, so that phục vụ quản lý nhân khẩu và đảm bảo an ninh trật tự. | Should | Sprint 2 | Hoàn thành |
| US-08 | As a người dùng, I want to đăng nhập bằng tài khoản và mật khẩu được cấp, so that bảo vệ thông tin và chỉ người có thẩm quyền mới truy cập được hệ thống. | Must | Sprint 1 | Hoàn thành |
| US-09 | As a ban quản trị, I want to cấp tài khoản, gán vai trò, khóa/mở khóa và đặt lại mật khẩu, so that mỗi cá nhân chỉ thao tác trong phạm vi trách nhiệm được giao. | Must | Sprint 1 | Hoàn thành |
| US-10 | As a người dùng, I want to xem, sửa thông tin cá nhân và chủ động đổi mật khẩu, so that nâng cao tính bảo mật cho tài khoản cá nhân. | Must | Sprint 1 | Hoàn thành |
| US-12 | As a kế toán hoặc ban quản trị, I want to tạo khoản thu bắt buộc hoặc tự nguyện kèm phương thức tính, đơn giá, chu kỳ và hạn nộp, so that thu đúng kỳ, đúng đối tượng và thuận tiện khi theo dõi. | Must | Sprint 1 | Hoàn thành |
| US-13 | As a kế toán, I want hệ thống tự động tính phí dịch vụ và phí quản lý theo diện tích từng căn hộ, so that loại bỏ công đoạn tính toán thủ công và tránh nhầm lẫn số liệu. | Must | Sprint 1 | Hoàn thành |
| US-14 | As a kế toán, I want to tự động lập danh sách các khoản phải thu hằng tháng cho toàn bộ căn hộ, so that sẵn sàng số liệu thu phí đầu kỳ nhanh chóng. | Must | Sprint 1 | Hoàn thành |
| US-15 | As a kế toán hoặc ban quản trị, I want to ghi nhận tiền mặt nộp tại quầy (số tiền từng khoản, ngày thu), lập phiếu thu và cập nhật công nợ ngay, so that số liệu luôn chuẩn xác và có chứng từ đối chiếu. | Must | Sprint 2 | Hoàn thành |
| US-16 | As a ban quản trị hoặc kế toán, I want to theo dõi danh sách hộ đã nộp, nộp một phần, chưa nộp và quá hạn trong kỳ, so that đôn đốc và nhắc nhở đúng đối tượng. | Must | Sprint 2 | Hoàn thành |
| US-17 | As a cư dân, I want to xem chi tiết công nợ và lịch sử các khoản đã nộp/chưa nộp của hộ mình, so that chủ động nắm bắt nghĩa vụ tài chính và nộp phí đúng hạn. | Should | Sprint 2 | Hoàn thành |
| US-18 | As a ban quản trị, I want to tạo và quản lý các đợt vận động đóng góp tự nguyện, ghi nhận từng khoản đóng góp theo đợt, so that quản lý minh bạch từng nguồn quỹ từ thiện, xã hội. | Must | Sprint 2 | Hoàn thành |
| US-21 | As a cư dân, I want to xem thông tin tài khoản ngân hàng và mã QR tĩnh của Ban quản trị kèm cú pháp nộp tiền, so that tôi có thể chuyển khoản thanh toán thuận tiện và chính xác. | Should | Sprint 2 | Hoàn thành |
| US-22 | As a ban quản trị, I want to kiểm tra sao kê ngân hàng và xác nhận nộp tiền chuyển khoản thủ công cho từng hộ, so that ghi nhận chính xác trạng thái đóng phí và giảm trừ công nợ. | Could | Chưa xếp | Chưa làm |
| US-24 | As a kế toán hoặc ban quản trị, I want hệ thống gửi thông báo số tiền cần đóng của kỳ cho từng hộ, so that tiết kiệm thời gian soạn thư và phát giấy báo thủ công. | Should | Sprint 2 | Hoàn thành |
| US-25 | As a kế toán hoặc ban quản trị, I want to gửi thông báo nhắc nợ đến các hộ còn nợ hoặc quá hạn, so that thu hồi công nợ đầy đủ và đúng thời hạn. | Should | Sprint 2 | Hoàn thành |
| US-26 | As a ban quản trị, I want to gửi các thông báo chung (bảo trì, điện/nước, an ninh, thông tin chung) đến một hộ, nhóm hộ, theo tầng hoặc toàn bộ, so that mọi người nắm bắt kịp thời các sự kiện trong chung cư. | Should | Sprint 2 | Hoàn thành |
| US-27 | As a cư dân, I want to xem các thông báo gửi đến hộ mình, lọc thông báo quan trọng/chưa đọc, so that không bỏ lỡ tin quan trọng và không bị làm phiền. | Should | Sprint 2 | Hoàn thành |
| US-28 | As a ban quản trị, I want to quản lý phương tiện đăng ký của từng hộ và tự động tính phí gửi xe hằng tháng, so that tính đúng biểu phí cho xe máy và ô tô. | Could | Sprint 3 | Hoàn thành |
| US-29 | As a kế toán hoặc ban quản trị, I want to nhập số tiền/chỉ số điện, nước, internet, gửi xe của từng hộ theo kỳ (nhập tay hoặc file Excel), so that thu hộ đầy đủ và tập trung vào một lần thu. | Should | Sprint 2 | Hoàn thành |
| US-30 | As a cư dân, I want to đăng ký phương tiện gửi xe và kiểm tra chỗ để xe của căn hộ mình, so that nắm rõ chi phí và thông tin dịch vụ tòa nhà. | Won't (v1.0) | Sprint 3 | Hoàn thành |
| US-31 | As a cư dân, I want to gửi phản ánh sự cố kỹ thuật kèm hình ảnh và theo dõi trạng thái xử lý, so that Ban quản trị kịp thời tiếp nhận và khắc phục. | Won't (v1.0) | Sprint 3 | Hoàn thành |
| US-32 | As a ban quản trị, I want to tiếp nhận và cập nhật tiến độ xử lý sự cố, so that cư dân nắm được tình hình và nâng cao hiệu quả vận hành. | Won't (v1.0) | Sprint 3 | Hoàn thành |
| US-33 | As a cư dân, I want to gửi góp ý, khiếu nại hoặc đánh giá dịch vụ vận hành (kèm ảnh) và nhận phản hồi; ban quản trị tiếp nhận, phản hồi và cập nhật trạng thái xử lý, so that Ban quản trị lắng nghe và nâng cao chất lượng phục vụ. | Could | Sprint 2 | Hoàn thành một phần |
| US-34 | As a ban quản trị hoặc kế toán, I want to xem tổng quan số tiền đã thu, còn thiếu, tỷ lệ hoàn thành, top hộ nợ và thống kê theo tháng, năm, so that nắm bắt tình hình tài chính của khu dân cư. | Must | Sprint 2 | Hoàn thành |
| US-35 | As a kế toán, I want to lập báo cáo thu phí (tổng hợp, chi tiết theo hộ, danh sách phiếu thu, danh sách nợ) theo khoảng thời gian và xuất file Excel/PDF, so that báo cáo tình hình nộp phí cho Ban quản trị. | Should | Sprint 2 | Hoàn thành |
| US-36 | As a ban quản trị, I want to thống kê khoản đóng góp theo đợt và lập, xuất biên bản giao nhận tiền ủng hộ, so that báo cáo minh bạch với chính quyền, tổ dân phố. | Must | Sprint 2 | Hoàn thành |
| US-37 | As a cơ quan chức năng hoặc ban quản trị, I want to xem và xuất báo cáo cư trú, biến động và PCCC theo hộ, tầng, so that phục vụ quản lý cư trú, PCCC. | Should | Sprint 2 | Hoàn thành |
| US-38 | As a ban quản trị, I want to quản lý danh mục căn hộ (số căn hộ, tầng, diện tích), so that hộ gia đình được gắn đúng căn hộ và phí theo m² tính đúng diện tích. | Must | Sprint 2 | Hoàn thành |


## 3.1 Tài khoản và phân quyền

![Use case Tài khoản và phân quyền](../02_UseCase/UC01_TaiKhoan.png)

### US-08 – Hoàn thành

As a người dùng, I want to đăng nhập bằng tài khoản và mật khẩu được cấp, so that bảo vệ thông tin và chỉ người có thẩm quyền mới truy cập được hệ thống.

- Ưu tiên: Must · Sprint: Sprint 1 · Use case: UC01, UC02
- Hiện thực: POST /auth/login · AuthService, JwtService
- Ghi chú rà soát: Sửa AC3 cho khớp mã nguồn: tài khoản không tồn tại, bị khóa hay sai mật khẩu đều nhận cùng một thông báo; chưa có khóa tạm thời sau nhiều lần sai (NFR-07, BL-04).

| AC | Tên | Given | When | Then | Kiểm chứng |
|-----|----------|-----------|------------|---------------|-------|
| AC1 | Đăng nhập thành công | Người dùng có tài khoản hợp lệ, không bị khóa. | Nhập đúng tài khoản, mật khẩu và nhấn “Đăng nhập”. | Hệ thống cho phép đăng nhập và chuyển vào giao diện đúng vai trò. | Đáp ứng |
| AC2 | Đăng nhập thất bại | Tài khoản tồn tại. | Nhập sai mật khẩu. | Hệ thống từ chối và báo “Sai tài khoản hoặc mật khẩu”. | Đáp ứng |
| AC3 | Không xác thực được người dùng | Tài khoản không tồn tại hoặc bị khóa. | Người dùng đăng nhập. | Hệ thống từ chối với cùng thông báo “Sai tài khoản hoặc mật khẩu”, không tiết lộ tài khoản có tồn tại hay đang bị khóa. | Đáp ứng |
| AC4 | Nhận diện đúng người dùng | Hệ thống nhận yêu cầu đăng nhập bằng mật khẩu. | Đối chiếu mật khẩu với thông tin xác thực (mật khẩu đã băm) của tài khoản. | Hệ thống xác định đúng tài khoản liên kết và chỉ xác thực thành công khi kết quả đối chiếu khớp. | Đáp ứng |

### US-09 – Hoàn thành

As a ban quản trị, I want to cấp tài khoản, gán vai trò, khóa/mở khóa và đặt lại mật khẩu, so that mỗi cá nhân chỉ thao tác trong phạm vi trách nhiệm được giao.

- Ưu tiên: Must · Sprint: Sprint 1 · Use case: UC05
- Hiện thực: /users, /roles · UserService
- Ghi chú rà soát: Bổ sung khóa/mở khóa và đặt lại mật khẩu (có trong UserController). Đồng bộ nguồn với Client wishlist: thêm RAW-050, bỏ RAW-016 (nhu cầu tự sửa hồ sơ thuộc US-10).

| AC | Tên | Given | When | Then | Kiểm chứng |
|------|---------|----------|--------------|--------------|--------|
| AC1 | Cấp tài khoản | Ban quản trị đã đăng nhập. | Nhập thông tin người dùng, chọn vai trò (ban quản trị, kế toán, cư dân, cơ quan chức năng) và lưu. | Tài khoản được tạo với đúng quyền của vai trò. | Đáp ứng |
| AC2 | Trùng tên đăng nhập | Tên đăng nhập đã tồn tại. | Ban quản trị tạo tài khoản mới cùng tên. | Hệ thống từ chối và yêu cầu đổi tên. | Đáp ứng |
| AC3 | Phân quyền hiệu lực | Cư dân đăng nhập. | Mở các chức năng nghiệp vụ (tạo khoản thu, sửa hộ). | Hệ thống ẩn hoặc từ chối chức năng ngoài quyền. | Đáp ứng |
| AC4 | Lưu tài khoản an toàn | Tài khoản mới được tạo. | Lưu tài khoản. | Mật khẩu được lưu dạng băm, không lưu thô, và hệ thống ghi log việc cấp tài khoản. | Đáp ứng một phần |

### US-10 – Hoàn thành

As a người dùng, I want to xem, sửa thông tin cá nhân và chủ động đổi mật khẩu, so that nâng cao tính bảo mật cho tài khoản cá nhân.

- Ưu tiên: Must · Sprint: Sprint 1 · Use case: UC03, UC04
- Hiện thực: GET/PUT /me, PATCH /me/password · MeService
- Ghi chú rà soát: Giữ nguyên ý; thêm RAW-016.

| AC | Tên | Given | When | Then | Kiểm chứng |
|------|----------|-----------|------------|-------------|--------|
| AC1 | Sửa thông tin cá nhân | Người dùng đã đăng nhập. | Sửa thông tin của chính mình và lưu. | Hệ thống cập nhật và hiển thị thông tin mới. | Đáp ứng |
| AC2 | Đổi mật khẩu thành công | Người dùng nhập đúng mật khẩu cũ. | Nhập mật khẩu mới hợp lệ và xác nhận. | Hệ thống lưu mật khẩu mới dạng băm, lần đăng nhập sau dùng mật khẩu mới. | Đáp ứng |
| AC3 | Sai mật khẩu cũ | Người dùng nhập sai mật khẩu cũ. | Nhấn “Đổi mật khẩu”. | Hệ thống từ chối, mật khẩu không đổi. | Đáp ứng |
| AC4 | Không sửa thông tin người khác | Người dùng đã đăng nhập. | Cố sửa thông tin hoặc mật khẩu của tài khoản khác. | Hệ thống từ chối. | Đáp ứng |
| AC5 | Mật khẩu mới có hiệu lực | Người dùng vừa đổi mật khẩu thành công. | Đăng nhập lại bằng mật khẩu cũ. | Hệ thống từ chối, chỉ chấp nhận mật khẩu mới. | Đáp ứng |


## 3.2 Quản lý cư trú

![Use case Quản lý cư trú](../02_UseCase/UC02_CuTru.png)

### US-38 – Hoàn thành

As a ban quản trị, I want to quản lý danh mục căn hộ (số căn hộ, tầng, diện tích), so that hộ gia đình được gắn đúng căn hộ và phí theo m² tính đúng diện tích.

- Ưu tiên: Must · Sprint: Sprint 2 · Use case: UC06
- Ghi chú rà soát: MỚI: chức năng đã có trong mã nguồn (ApartmentController, trang /can-ho) nhưng chưa có user story.

| AC | Tên | Given | When | Then | Kiểm chứng |
|------|----------|-----------|------------|-------------|--------|
| AC1 | Thêm căn hộ | Ban quản trị đã đăng nhập. | Nhập số căn hộ, tầng (1–60), diện tích (>0, ≤1000 m²) và lưu. | Căn hộ được tạo và có thể chọn khi tạo hộ gia đình. | Đáp ứng |
| AC2 | Trùng số căn hộ | Số căn hộ đã tồn tại. | Lưu căn hộ. | Hệ thống từ chối và báo trùng số căn hộ. | Đáp ứng |
| AC3 | Không có quyền sửa | Người dùng là kế toán. | Thêm/sửa căn hộ. | Hệ thống từ chối (kế toán chỉ được xem). | Đáp ứng |
| AC4 | Diện tích dùng để tính phí | Căn hộ đã có diện tích. | Lập danh sách thu khoản tính theo m². | Số tiền = diện tích căn hộ × đơn giá. | Đáp ứng |

### US-01 – Hoàn thành

As a ban quản trị, I want to thêm mới, cập nhật và ngừng/kích hoạt lại hộ gia đình (mã hộ khẩu, căn hộ, chủ hộ), so that theo dõi chính xác danh sách hộ và lấy diện tích căn hộ làm căn cứ tính phí.

- Ưu tiên: Must · Sprint: Sprint 1 · Use case: UC07
- Hiện thực: POST /households, PUT /households/{id}, PATCH /households/{id}/status · HouseholdService
- Ghi chú rà soát: Sửa mô tả: hộ gắn với Căn hộ (số căn hộ, tầng, diện tích nằm ở Căn hộ, không nằm ở hộ); không có xóa cứng, chỉ ngừng hoạt động.

| AC | Tên | Given | When | Then | Kiểm chứng |
|-----|--------|-------------|------------|--------------|-------|
| AC1 | Thêm hộ thành công | Ban quản trị đã đăng nhập, mã hộ khẩu và số căn hộ chưa tồn tại. | Nhập mã hộ khẩu, chọn căn hộ đã có trong danh mục, nhập thông tin chủ hộ rồi nhấn “Lưu”. | Hệ thống lưu hộ mới và hiển thị trong danh sách hộ. | Đáp ứng |
| AC2 | Trùng dữ liệu | Mã hộ khẩu đã tồn tại hoặc căn hộ đã có hộ đang hoạt động. | Ban quản trị nhấn “Lưu”. | Hệ thống từ chối và báo rõ trường bị trùng. | Đáp ứng |
| AC3 | Không xóa cứng hộ | Hộ đã có nhân khẩu hoặc khoản thu. | Ban quản trị muốn loại hộ khỏi danh sách. | Hệ thống không có thao tác xóa; chỉ cho đổi trạng thái sang “Ngừng hoạt động” (có thể kích hoạt lại). | Đáp ứng |
| AC4 | Lưu dữ liệu  | Ban quản trị thêm, sửa hoặc đổi trạng thái hộ thành công. | Thao tác hoàn tất. | Hệ thống lưu đúng dữ liệu vào CSDL  | Đáp ứng |

### US-02 – Hoàn thành

As a ban quản trị, I want to quản lý danh sách nhân khẩu trong từng hộ (thêm, sửa, xóa mềm, đổi chủ hộ), so that nắm bắt số lượng người thực tế đang cư trú thay vì tra cứu sổ sách thủ công.

- Ưu tiên: Must · Sprint: Sprint 1 · Use case: UC08, UC09
- Hiện thực: POST/GET /households/{id}/residents, PUT/DELETE /residents/{id}, PUT /households/{id}/head · ResidentService
- Ghi chú rà soát: Bổ sung phạm vi xóa mềm và đổi chủ hộ đúng như mã nguồn.

| AC | Tên | Given | When | Then | Kiểm chứng |
|------|----------|-----------|-----------|--------------|--------|
| AC1 | Thêm nhân khẩu | Hộ đã tồn tại trong hệ thống. | Ban quản trị nhập họ tên, ngày sinh, quan hệ với chủ hộ và lưu. | Nhân khẩu xuất hiện trong danh sách thành viên của hộ. | Đáp ứng |
| AC2 | Xem thành viên của hộ | Hộ có nhiều nhân khẩu. | Ban quản trị mở chi tiết hộ. | Hệ thống hiển thị đủ danh sách người đang sinh sống. | Đáp ứng |
| AC3 | Thiếu thông tin bắt buộc | Ban quản trị để trống họ tên hoặc ngày sinh. | Nhấn “Lưu”. | Hệ thống không lưu và báo trường còn thiếu. | Đáp ứng |
| AC4 | Hộ không còn hoạt động | Hộ đã bị đánh dấu ngừng hoạt động. | Ban quản trị thêm nhân khẩu vào hộ này. | Hệ thống từ chối và báo hộ không còn hoạt động. | Đáp ứng |
| AC5 | Cập nhật danh sách thành viên | Hộ có nhân khẩu được thêm hoặc xóa. | Thao tác lưu xong. | Hệ thống cập nhật đúng danh sách và số nhân khẩu của hộ, không ảnh hưởng hộ khác. | Đáp ứng |

### US-03 – Hoàn thành

As a ban quản trị, I want to ghi nhận các biến động cư trú (chuyển đến, chuyển đi, chuyển hộ, sinh, mất, tạm vắng, tạm trú, trở về) và lưu lại lịch sử, so that dữ liệu cư dân luôn chuẩn xác và sẵn sàng cung cấp cho công an/chính quyền.

- Ưu tiên: Must · Sprint: Sprint 1 · Use case: UC10
- Hiện thực: POST/GET /residents/{id}/movements · ResidentService.recordMovement
- Ghi chú rà soát: Bổ sung loại biến động chuyển hộ và trở về (có trong MovementType).

| AC | Tên | Given | When | Then | Kiểm chứng |
|-----|---------|-----------|-------------|-------------|-------|
| AC1 | Ghi nhận biến động | Nhân khẩu đang thuộc một hộ. | Ban quản trị chọn loại biến động (chuyển đi, sinh, mất, tạm vắng, tạm trú) và nhập ngày hiệu lực. | Tình trạng cư trú được cập nhật và bản ghi biến động được lưu. | Đáp ứng |
| AC2 | Ngày không hợp lệ | Ban quản trị khai báo tạm vắng. | Ngày kết thúc trước ngày bắt đầu. | Hệ thống từ chối và báo lỗi ngày. | Đáp ứng |
| AC3 | Nhân khẩu không còn cư trú | Nhân khẩu đã được ghi nhận chuyển đi hoặc mất. | Ban quản trị ghi nhận tạm vắng cho nhân khẩu này. | Hệ thống từ chối và báo nhân khẩu không còn cư trú. | Đáp ứng |
| AC4 | Xem lịch sử | Nhân khẩu có nhiều lần biến động. | Ban quản trị mở lịch sử biến động. | Hệ thống hiển thị đầy đủ theo thời gian và không cho xóa bản ghi cũ. | Đáp ứng |

### US-04 – Hoàn thành

As a ban quản trị hoặc kế toán, I want to tìm kiếm nhanh hộ gia đình và nhân khẩu theo họ tên (gõ không dấu vẫn tìm được), số căn hộ hoặc mã hộ khẩu, so that xử lý công việc và tra cứu thông tin tức thì.

- Ưu tiên: Must · Sprint: Sprint 1 · Use case: UC11
- Hiện thực: GET /search · SearchService
- Ghi chú rà soát: Bổ sung vai trò kế toán (được phép theo SecurityConfig) và tìm không dấu; sửa nguồn RAW (RAW-021/022 là nhu cầu thu phí, nguồn đúng là RAW-030).

| AC | Tên | Given | When | Then | Kiểm chứng |
|-----|---------|-------------|-----------|---------------|-------|
| AC1 | Tìm thấy kết quả | Hệ thống có dữ liệu hộ, nhân khẩu. | Ban quản trị nhập một phần tên, số căn hộ hoặc số hộ khẩu. | Hệ thống trả danh sách khớp trong ≤ 3 giây. | Đáp ứng |
| AC2 | Không có kết quả | Từ khóa không khớp dữ liệu nào. | Ban quản trị tìm kiếm. | Hệ thống hiển thị thông báo “Không tìm thấy” thay vì danh sách trống không giải thích. | Đáp ứng |
| AC3 | Không có quyền tìm kiếm | Người dùng chưa đăng nhập hoặc vai trò không được phép tra cứu toàn bộ hộ. | Thực hiện tìm kiếm. | Hệ thống từ chối hoặc chỉ trả dữ liệu thuộc quyền của người dùng. | Đáp ứng |
| AC4 | Kết quả đúng và đầy đủ | Có hộ đã bị xóa mềm và nhân khẩu đã chuyển đi. | Ban quản trị tìm theo tên. | Hệ thống trả đúng bản ghi khớp kèm tình trạng cư trú hiện tại, không trả bản ghi đã xóa. | Đáp ứng |

### US-05 – Hoàn thành

As a cư dân, I want to xem thông tin hộ của mình và gửi đề nghị chỉnh sửa thông tin cá nhân, nhân khẩu, so that dữ liệu luôn chuẩn xác mà không cần đến gặp trực tiếp Ban quản trị.

- Ưu tiên: Must · Sprint: Sprint 1 · Use case: UC12, UC13, UC14
- Hiện thực: GET /me/household, POST /me/resident-requests, POST /resident-requests/{id}/approve|reject · ResidentRequestService
- Ghi chú rà soát: Thống nhất ưu tiên Must (sheet User Story ghi Should, backlog ghi Must; đã làm ở Sprint 1).

| AC | Tên | Given | When | Then | Kiểm chứng |
|-----|---------|-----------|--------------|--------------|--------|
| AC1 | Gửi đề nghị sửa | Cư dân đã đăng nhập và đang xem hộ của mình. | Cư dân sửa thông tin (tên, ngày sinh, thành viên...) và nhấn “Gửi đề nghị”. | Đề nghị ở trạng thái “Chờ duyệt”, dữ liệu gốc chưa thay đổi. | Đáp ứng |
| AC2 | Dữ liệu không hợp lệ | Cư dân đang soạn đề nghị sửa. | Nhập ngày sinh ở tương lai hoặc để trống họ tên rồi gửi. | Hệ thống từ chối và báo trường không hợp lệ. | Đáp ứng |
| AC3 | Giới hạn quyền xem | Cư dân đăng nhập. | Cư dân cố truy cập hộ khác. | Hệ thống từ chối truy cập. | Đáp ứng |
| AC4 | Ban quản trị duyệt | Có đề nghị chờ duyệt. | Ban quản trị chọn “Duyệt” (hoặc “Từ chối” kèm lý do). | Duyệt thì dữ liệu được cập nhật, từ chối thì dữ liệu giữ nguyên; cư dân thấy kết quả. | Đáp ứng |

### US-06 – Hoàn thành

As a cư dân, I want to gửi tờ khai tạm vắng, tạm trú trực tuyến cho Ban quản trị phê duyệt, so that tiết kiệm thời gian đi lại làm thủ tục.

- Ưu tiên: Must · Sprint: Sprint 1 · Use case: UC13, UC14
- Hiện thực: POST /me/resident-requests (TEMPORARY_ABSENCE/RESIDENCE) · ResidentRequestService
- Ghi chú rà soát: Thống nhất ưu tiên Must như backlog.

| AC | Tên | Given | When | Then | Kiểm chứng |
|------|----------|-----------|-------------|-------------|--------|
| AC1 | Khai báo hợp lệ | Cư dân đã đăng nhập. | Nhập loại khai báo (tạm vắng/tạm trú), thời gian, người liên quan và gửi. | Khai báo ở trạng thái “Chờ duyệt”. | Đáp ứng |
| AC2 | Thiếu thông tin | Cư dân bỏ trống thời gian. | Nhấn gửi. | Hệ thống không gửi và báo trường còn thiếu. | Đáp ứng |
| AC3 | Nhân khẩu không thuộc hộ | Cư dân đã đăng nhập. | Khai báo tạm vắng cho người không thuộc hộ mình. | Hệ thống từ chối khai báo. | Đáp ứng |
| AC4 | Duyệt khai báo | Khai báo đang chờ duyệt. | Ban quản trị duyệt. | Hệ thống ghi vào lịch sử biến động nhân khẩu (liên kết US-03). | Đáp ứng |

### US-07 – Hoàn thành

As a cơ quan chức năng, I want to tra cứu và xác thực thông tin cư trú của cư dân ở chế độ chỉ xem khi được cấp quyền, so that phục vụ quản lý nhân khẩu và đảm bảo an ninh trật tự.

- Ưu tiên: Should · Sprint: Sprint 2 · Use case: UC15
- Hiện thực: GET /authority/residence/verify, /authority/households/{id}, /authority/residents/{id} · AuthorityController, AuthorityService, ReportAccessLogService
- Ghi chú rà soát: AC4 đã được hiện thực ở commit 355c6ef (BL-01): AuthorityController ghi một dòng report_access_log (người xem, thời điểm, từ khóa / mã hộ / mã nhân khẩu đã xem, số kết quả) cho mỗi lượt tra cứu và mỗi lượt xem chi tiết hộ, nhân khẩu thành công; ghi log lỗi thì không trả dữ liệu. Tra cứu được theo số CCCD, mã hộ, số căn hộ, họ tên. Đồng bộ nguồn với Client wishlist: thêm RAW-033.

| AC | Tên | Given | When | Then | Kiểm chứng |
|------|---------|-------------|-----------|--------------|--------|
| AC1 | Xem và xác thực | Cơ quan chức năng có tài khoản được cấp quyền. | Tìm hộ hoặc nhân khẩu cần rà soát. | Hệ thống hiển thị thông tin cư trú ở chế độ chỉ xem. | Đáp ứng |
| AC2 | Không tìm thấy hộ | Cơ quan chức năng đã đăng nhập. | Tìm mã hộ khẩu không tồn tại. | Hệ thống báo không tìm thấy, không hiển thị dữ liệu của hộ khác. | Đáp ứng |
| AC3 | Không có quyền | Người dùng không thuộc vai trò cơ quan chức năng. | Truy cập chức năng này. | Hệ thống từ chối. | Đáp ứng |
| AC4 | Ghi log | Cơ quan chức năng vừa xem thông tin. | Phiên xem kết thúc. | Hệ thống ghi log gồm người xem, thời điểm, dữ liệu đã xem. | Đáp ứng |


## 3.3 Thu phí và công nợ

![Use case Thu phí và công nợ](../02_UseCase/UC03_ThuPhi.png)

### US-12 – Hoàn thành

As a kế toán hoặc ban quản trị, I want to tạo khoản thu bắt buộc hoặc tự nguyện kèm phương thức tính, đơn giá, chu kỳ và hạn nộp, so that thu đúng kỳ, đúng đối tượng và thuận tiện khi theo dõi.

- Ưu tiên: Must · Sprint: Sprint 1 · Use case: UC16
- Hiện thực: /fee-categories · FeeCategoryService
- Ghi chú rà soát: Bổ sung vai trò BQT, phương thức tính (theo m², cố định, nhập tay) và chu kỳ (hằng tháng, một lần).

| AC | Tên | Given | When | Then | Kiểm chứng |
|-----|---------|-----------|-------------|--------------|-------|
| AC1 | Tạo khoản thu bắt buộc | Kế toán đã đăng nhập. | Nhập mã, tên, loại “bắt buộc”, phương thức tính (theo m²/cố định/nhập tay), đơn giá, chu kỳ, ngày hạn nộp và lưu. | Khoản thu được tạo ở trạng thái đang áp dụng và được dùng khi lập danh sách thu cho toàn bộ hộ. | Đáp ứng |
| AC2 | Thông tin khoản thu không hợp lệ | Kế toán đang tạo khoản thu. | Nhập đơn giá ≤ 0 (với khoản theo m²/cố định) hoặc ngày hạn nộp ngoài 1–28 rồi lưu. | Hệ thống từ chối và báo trường không hợp lệ. | Đáp ứng |
| AC3 | Khoản đã phát sinh công nợ | Khoản thu đã có hộ nộp tiền. | Kế toán muốn xóa hoặc đổi phương thức tính/chu kỳ. | Hệ thống không cung cấp thao tác xóa; chỉ cho ngừng áp dụng; từ chối đổi phương thức tính/chu kỳ. | Đáp ứng |
| AC4 | Khoản tự nguyện | Kế toán tạo khoản thu loại “tự nguyện”. | Một hộ không đóng. | Hộ đó không bị tính nợ. | Đáp ứng |
| AC5 | Đổi đơn giá | Khoản thu đã có hóa đơn kỳ trước. | Kế toán đổi đơn giá. | Đơn giá mới chỉ áp dụng cho kỳ sau, kỳ cũ giữ nguyên. | Đáp ứng |

### US-13 – Hoàn thành

As a kế toán, I want hệ thống tự động tính phí dịch vụ và phí quản lý theo diện tích từng căn hộ, so that loại bỏ công đoạn tính toán thủ công và tránh nhầm lẫn số liệu.

- Ưu tiên: Must · Sprint: Sprint 1 · Use case: UC17
- Hiện thực: POST /fee-calculation/preview · FeeCalculationService
- Ghi chú rà soát: Sửa nguồn RAW cho đúng RawLog. Đồng bộ nguồn với Client wishlist: thêm RAW-039.

| AC | Tên | Given | When | Then | Kiểm chứng |
|------|----------|-------------|----------|-------------|--------|
| AC1 | Tính đúng theo diện tích | Đơn giá phí quản lý 7.000 đồng/m², căn hộ 60 m². | Hệ thống tính phí tháng. | Số tiền là 420.000 đồng, không làm tròn sai lệch. | Đáp ứng |
| AC2 | Thiếu diện tích | Hộ chưa có diện tích. | Hệ thống tính phí. | Hệ thống bỏ qua hộ đó và báo danh sách hộ thiếu dữ liệu. | Đáp ứng |
| AC3 | Không có quyền đổi đơn giá | Người dùng không phải kế toán hoặc Ban quản trị. | Cố đổi đơn giá. | Hệ thống từ chối. | Đáp ứng |
| AC4 | Đơn giá thay đổi được | Kế toán cập nhật đơn giá phí dịch vụ trong khoảng 2.500 đến 16.500 đồng/m². | Hệ thống tính kỳ tiếp theo. | Phí được tính theo đơn giá mới mà không cần sửa mã nguồn. | Đáp ứng |

### US-14 – Hoàn thành

As a kế toán, I want to tự động lập danh sách các khoản phải thu hằng tháng cho toàn bộ căn hộ, so that sẵn sàng số liệu thu phí đầu kỳ nhanh chóng.

- Ưu tiên: Must · Sprint: Sprint 1 · Use case: UC18, UC19
- Hiện thực: POST /billing-periods/{id}/generate · BillingGenerationService; MonthlyAutoBillingService
- Ghi chú rà soát: Bổ sung AC5: hệ thống tự lập kỳ và phát thông báo vào 00:00 ngày 1 hằng tháng (MonthlyAutoBillingScheduler).

| AC | Tên | Given | When | Then | Kiểm chứng |
|-----|---------|-------------|-----------|---------------|-------|
| AC1 | Lập danh sách tháng | Đã có khoản thu bắt buộc đang hiệu lực. | Kế toán chọn kỳ thu và nhấn “Lập danh sách”. | Hệ thống sinh khoản cần thu cho tất cả hộ trong ≤ 10 giây. | Đáp ứng |
| AC2 | Không tạo trùng | Kỳ thu đó đã được lập danh sách. | Kế toán lập lại. | Hệ thống cảnh báo và không tạo bản ghi trùng. | Đáp ứng |
| AC3 | Chưa có khoản thu hiệu lực | Chưa có khoản thu bắt buộc nào đang hiệu lực. | Kế toán nhấn “Lập danh sách”. | Hệ thống không lập và báo cần tạo khoản thu trước. | Đáp ứng |
| AC4 | Tính đúng từng hộ | Danh sách tháng đã lập. | Kế toán mở chi tiết một hộ. | Số tiền của hộ đúng theo diện tích và đơn giá của kỳ, đơn giá áp dụng được lưu kèm. | Đáp ứng |
| AC5 | Tự lập kỳ hằng tháng | Đã có khoản thu “Phí quản lý chung cư”/“Phí dịch vụ chung cư” đang áp dụng, chu kỳ hằng tháng. | Đến 00:00 ngày 1 hằng tháng (giờ Việt Nam). | Hệ thống tự tạo kỳ PERIOD-yyyyMM (nếu chưa có), lập khoản phải thu cho hai khoản phí này và phát thông báo thu phí một lần. | Đáp ứng |

### US-15 – Hoàn thành

As a kế toán hoặc ban quản trị, I want to ghi nhận tiền mặt nộp tại quầy (số tiền từng khoản, ngày thu), lập phiếu thu và cập nhật công nợ ngay, so that số liệu luôn chuẩn xác và có chứng từ đối chiếu.

- Ưu tiên: Must · Sprint: Sprint 2 · Use case: UC20, UC21
- Hiện thực: POST /payments/cash · PaymentService.payCash
- Ghi chú rà soát: Thống nhất ưu tiên Must (đề bài gốc CW11). AC4 sửa: chỉ từ chối, phần “điều chỉnh có ghi log” chuyển thành hạng mục backlog BL-02.

| AC | Tên | Given | When | Then | Kiểm chứng |
|------|---------|------------|-----------|--------------|--------|
| AC1 | Nộp đủ | Hộ còn khoản cần thu. | Kế toán nhập số tiền bằng số cần đóng, ngày nộp và lưu. | Khoản được đánh dấu “Đã nộp”, còn thiếu bằng 0. | Đáp ứng |
| AC2 | Nộp một phần | Hộ cần đóng 420.000 đồng. | Kế toán ghi nhận 200.000 đồng. | Hệ thống ghi số tiền, ngày và hiển thị còn thiếu 220.000 đồng. | Đáp ứng |
| AC3 | Số tiền không hợp lệ | Kế toán nhập số tiền ≤ 0 hoặc không phải số. | Nhấn “Lưu”. | Hệ thống từ chối và báo lỗi. | Đáp ứng |
| AC4 | Kỳ thu đã khóa | Kỳ thu đã đóng sổ. | Kế toán ghi nhận khoản nộp cho kỳ đó. | Hệ thống từ chối ghi nhận và báo kỳ thu đã đóng (muốn ghi phải mở lại kỳ). | Đáp ứng (đã sửa AC) |
| AC5 | Ghi đồng thời | Hai người ghi nhận cùng khoản nộp một lúc. | Cả hai lưu. | Hệ thống chỉ ghi một lần, người sau nhận cảnh báo trùng. | Đáp ứng |

### US-16 – Hoàn thành

As a ban quản trị hoặc kế toán, I want to theo dõi danh sách hộ đã nộp, nộp một phần, chưa nộp và quá hạn trong kỳ, so that đôn đốc và nhắc nhở đúng đối tượng.

- Ưu tiên: Must · Sprint: Sprint 2 · Use case: UC22
- Hiện thực: GET /billing-periods/{id}/household-debts, /debt-summary · DebtTrackingService
- Ghi chú rà soát: Thống nhất Must (CW12); bổ sung trạng thái quá hạn và vai trò kế toán.

| AC | Tên | Given | When | Then | Kiểm chứng |
|------|----------|-----------|------------|--------------|--------|
| AC1 | Xem trạng thái tháng | Kỳ thu đã được lập danh sách. | Ban quản trị chọn kỳ cần xem. | Hệ thống hiển thị từng hộ với trạng thái đã nộp, nộp một phần, chưa nộp hoặc quá hạn. | Đáp ứng |
| AC2 | Lọc | Danh sách đã hiển thị. | Ban quản trị lọc “Chưa đóng”. | Chỉ các hộ chưa đóng khoản bắt buộc được hiển thị. | Đáp ứng |
| AC3 | Kỳ chưa lập danh sách | Kỳ thu chưa lập danh sách. | Ban quản trị chọn kỳ đó. | Hệ thống báo chưa có dữ liệu. | Đáp ứng |
| AC4 | Không có quyền xem toàn bộ | Người dùng là cư dân. | Mở danh sách công nợ toàn bộ hộ. | Hệ thống từ chối. | Đáp ứng |
| AC5 | Khoản tự nguyện | Hộ không đóng khoản tự nguyện. | Ban quản trị xem danh sách nợ. | Hộ không bị liệt kê là còn nợ vì khoản này. | Đáp ứng |

### US-17 – Hoàn thành

As a cư dân, I want to xem chi tiết công nợ và lịch sử các khoản đã nộp/chưa nộp của hộ mình, so that chủ động nắm bắt nghĩa vụ tài chính và nộp phí đúng hạn.

- Ưu tiên: Should · Sprint: Sprint 2 · Use case: UC23
- Hiện thực: GET /me/receivables, /me/receivables/summary, /me/payments · MeFinanceService
- Ghi chú rà soát: Thêm RAW-014.

| AC | Tên | Given | When | Then | Kiểm chứng |
|------|----------|-----------|----------|--------------|--------|
| AC1 | Xem công nợ | Cư dân đã đăng nhập. | Mở mục công nợ. | Hệ thống hiển thị các khoản phải đóng, đã đóng, còn nợ của hộ mình. | Đáp ứng |
| AC2 | Lọc đã nộp, chưa nộp | Hộ có nhiều khoản phí. | Cư dân lọc theo trạng thái. | Hệ thống chỉ hiển thị khoản theo trạng thái chọn. | Đáp ứng |
| AC3 | Bộ lọc không có kết quả | Hộ không có khoản nào ở trạng thái đã chọn. | Cư dân lọc theo trạng thái. | Hệ thống báo không có khoản nào. | Đáp ứng |
| AC4 | Giới hạn dữ liệu | Cư dân đăng nhập. | Mở công nợ. | Hệ thống không hiển thị dữ liệu của hộ khác. | Đáp ứng |
| AC5 | Công nợ khớp dữ liệu nộp | Hộ có khoản nộp một phần. | Cư dân xem công nợ. | Số còn thiếu khớp dữ liệu ghi nhận nộp. | Đáp ứng |

### US-21 – Hoàn thành

As a cư dân, I want to xem thông tin tài khoản ngân hàng và mã QR tĩnh của Ban quản trị kèm cú pháp nộp tiền, so that tôi có thể chuyển khoản thanh toán thuận tiện và chính xác.

- Ưu tiên: Should · Sprint: Sprint 2 · Use case: UC24, UC25
- Hiện thực: GET /me/payment-info, PUT /payment-settings/bank-transfer · PaymentInfoService
- Ghi chú rà soát: Thống nhất ưu tiên Should như backlog; bổ sung AC5: BQT cấu hình tài khoản nhận tiền.

| AC | Tên | Given | When | Then | Kiểm chứng |
|-----|----------|-----------|------------|----------------|-------|
| AC1 | Hiển thị mã QR tĩnh và thông tin chuyển khoản | Cư dân đã đăng nhập và mở mục chi tiết khoản phí cần nộp. | Chọn hình thức chuyển khoản ngân hàng. | Hệ thống hiển thị ảnh mã QR tĩnh của Ban quản trị, số tài khoản, ngân hàng thụ hưởng, tên chủ tài khoản và cú pháp chuyển tiền mẫu chứa mã căn hộ. | Đáp ứng |
| AC2 | Đã hoàn thành đóng phí | Căn hộ đã nộp đủ toàn bộ các khoản phí trong kỳ. | Cư dân mở xem hình thức thanh toán. | Hệ thống hiển thị thông báo căn hộ đã hoàn thành đóng phí kỳ này, không còn khoản nợ cần thanh toán. | Đáp ứng |
| AC3 | Xem thông tin căn hộ khác | Người dùng đăng nhập tài khoản với vai trò cư dân. | Cố ý tìm kiếm hoặc xem thông tin nợ phí của căn hộ khác. | Hệ thống từ chối truy cập và cảnh báo không có quyền xem thông tin của hộ khác. | Đáp ứng |
| AC4 | Cú pháp nội dung chuẩn hóa | Màn hình mã QR tĩnh hiển thị. | Cư dân xem nội dung hướng dẫn. | Cú pháp gợi ý hiển thị đúng định dạng chuẩn: [Mã Căn Hộ] [Kỳ thu] (hỗ trợ nút sao chép nội dung nhanh). | Đáp ứng |
| AC5 | Cấu hình tài khoản nhận tiền | Ban quản trị đã đăng nhập. | Nhập mã/tên ngân hàng, số tài khoản, chủ tài khoản, ảnh QR, mẫu cú pháp và lưu. | Cư dân thấy thông tin mới ở màn hình chuyển khoản; kế toán chỉ được xem. | Đáp ứng |

### US-22 – Chưa làm

As a ban quản trị, I want to kiểm tra sao kê ngân hàng và xác nhận nộp tiền chuyển khoản thủ công cho từng hộ, so that ghi nhận chính xác trạng thái đóng phí và giảm trừ công nợ.

- Ưu tiên: Could · Sprint: Chưa xếp · Use case: —
- Ghi chú rà soát: Có trong sheet User Story nhưng thiếu trong backlog; mã nguồn mới có PaymentMethod.TRANSFER, chưa có API xác nhận. Đưa vào backlog v2.0.
- Acceptance criteria: chưa viết; sẽ bổ sung khi US được xếp vào sprint.


## 3.4 Đóng góp tự nguyện và thu hộ

![Use case Đóng góp tự nguyện và thu hộ](../02_UseCase/UC04_DongGop_ThuHo.png)

### US-18 – Hoàn thành

As a ban quản trị, I want to tạo và quản lý các đợt vận động đóng góp tự nguyện, ghi nhận từng khoản đóng góp theo đợt, so that quản lý minh bạch từng nguồn quỹ từ thiện, xã hội.

- Ưu tiên: Must · Sprint: Sprint 2 · Use case: UC26, UC27, UC28
- Hiện thực: /donation-campaigns, POST /donation-campaigns/{id}/donations · DonationCampaignService
- Ghi chú rà soát: Thống nhất Must (đề bài CW08); kế toán cũng được ghi nhận đóng góp.

| AC | Tên | Given | When | Then | Kiểm chứng |
|------|----------|-----------|-------------|------------|--------|
| AC1 | Tạo đợt đóng góp | Ban quản trị đã đăng nhập. | Tạo đợt (tên quỹ, thời gian thu) loại “tự nguyện”. | Đợt được lưu và tách riêng khỏi khoản bắt buộc. | Đáp ứng |
| AC2 | Ghi nhận đóng góp | Đợt đang mở. | Ban quản trị ghi nhận hộ đóng góp kèm số tiền, ngày. | Khoản được gắn đúng đợt; đợt khác không bị ảnh hưởng. | Đáp ứng |
| AC3 | Thông tin đợt không hợp lệ | Ban quản trị đang tạo đợt. | Để trống tên quỹ hoặc chọn ngày kết thúc trước ngày bắt đầu. | Hệ thống từ chối và báo lỗi. | Đáp ứng |
| AC4 | Đợt đã đóng | Đợt đóng góp đã kết thúc. | Ghi nhận thêm đóng góp. | Hệ thống từ chối. | Đáp ứng |
| AC5 | Hộ không đóng | Hộ không tham gia đợt. | Xem danh sách đợt. | Hộ không bị tính nợ. | Đáp ứng |

### US-28 – Hoàn thành

As a ban quản trị, I want to quản lý phương tiện đăng ký của từng hộ và tự động tính phí gửi xe hằng tháng, so that tính đúng biểu phí cho xe máy và ô tô.

- Ưu tiên: Could · Sprint: Sprint 3 · Use case: UC45
- Hiện thực: GET /vehicles, PATCH /vehicles/{id}/status · VehicleService; POST /billing-periods/{id}/utility-charges/parking/generate · ParkingBillingService
- Ghi chú rà soát: Có trong sheet User Story nhưng thiếu trong backlog. Commit 355c6ef làm phần danh mục phương tiện: Ban quản trị và Kế toán xem, lọc phương tiện đăng ký của mọi hộ, duyệt / từ chối đăng ký, xếp chỗ để xe, ngừng gửi xe (GET /vehicles, PATCH /vehicles/{id}/status); mức phí tháng của từng xe lấy từ biểu phí gửi xe ở cấu hình thu hộ (US-29). Commit b638120 làm phần tự động tính phí: ParkingBillingService đếm số xe ACTIVE của từng hộ đang hoạt động theo từng loại xe có đơn giá gửi xe đang bật (nhập theo số lượng), lưu thành khoản thu hộ và khoản phải thu của kỳ (POST /billing-periods/{id}/utility-charges/parking/generate, BQT và Kế toán; nút “Lấy từ đăng ký gửi xe” ở /thu-ho); tác vụ đầu tháng tự chạy bước này sau khi lập danh sách phải thu của kỳ và, từ bản sửa sau commit b638120, trước khi gửi thông báo thu phí nên số tiền trong thông báo đã gồm phí gửi xe; chạy lại không sinh trùng, khoản đã có tiền nộp không bị sửa. Cũng ở commit này: đổi được chỗ để xe của xe đang gửi, hộ nhận thông báo. Xếp Hoàn thành vì cả hai phần của mô tả US (quản lý phương tiện đăng ký, tự động tính phí gửi xe hằng tháng) đã có trong mã nguồn. Hạn chế còn lại: BQT / Kế toán không đăng ký xe thay hộ, chỉ cư dân đăng ký (US-30); hộ không còn xe đang gửi thì khoản thu hộ gửi xe đã lập trong kỳ không tự xóa; tác vụ đầu tháng chỉ lập phí gửi xe khi chính lượt chạy đó lập danh sách phải thu (kỳ đã lập tay từ trước thì bấm nút ở /thu-ho).
- Acceptance criteria: chưa viết nên chưa nghiệm thu theo AC; phần đã làm được kiểm chứng qua AC của US-30 và test us30_vehicleRegistrationLifecycle, us28_parkingBillingAndSlotChange (chạy trên H2 chế độ PostgreSQL).

### US-29 – Hoàn thành

As a kế toán hoặc ban quản trị, I want to nhập số tiền/chỉ số điện, nước, internet, gửi xe của từng hộ theo kỳ (nhập tay hoặc file Excel), so that thu hộ đầy đủ và tập trung vào một lần thu.

- Ưu tiên: Should · Sprint: Sprint 2 · Use case: UC29, UC30
- Hiện thực: /billing-periods/{id}/utility-charges, /utility-rates · UtilityChargeService, UtilityImportService
- Ghi chú rà soát: Bổ sung nhập file Excel, cấu hình đơn giá/bậc thang/VAT (BQT) và gửi xe theo số lượng.

| AC | Tên | Given | When | Then | Kiểm chứng |
|------|----------|------------|------------|-------------|--------|
| AC1 | Nhập điện, nước, internet | Kế toán đã đăng nhập, kỳ thu đã mở. | Nhập số tiền điện, nước, internet của hộ theo thông báo công ty cung cấp. | Hệ thống lưu và cộng vào phần thu của hộ trong kỳ. | Đáp ứng |
| AC2 | Số tiền không hợp lệ | Kế toán nhập số âm hoặc ký tự. | Nhấn “Lưu”. | Hệ thống từ chối và báo lỗi. | Đáp ứng |
| AC3 | Kỳ thu chưa mở | Kỳ thu chưa mở hoặc đã đóng. | Kế toán nhập tiền điện, nước, internet. | Hệ thống từ chối và báo trạng thái kỳ. | Đáp ứng |
| AC4 | Cộng đúng vào hóa đơn | Đã nhập điện, nước, internet cho hai hộ. | Kế toán xem hóa đơn từng hộ. | Mỗi khoản được cộng đúng vào hóa đơn của hộ tương ứng. | Đáp ứng |
| AC5 | Nhập từ file Excel | Kỳ thu đang mở, dịch vụ đã cấu hình đơn giá. | Kế toán tải file mẫu, điền số liệu và tải lên. | Hệ thống kiểm tra từng dòng, lưu các dòng hợp lệ và trả danh sách dòng lỗi kèm lý do. | Đáp ứng |
| AC6 | Khoản thu hộ đã được thanh toán | Khoản thu hộ của hộ đã có tiền nộp. | Kế toán sửa hoặc xóa khoản đó. | Hệ thống từ chối (UTILITY_CHARGE_LOCKED). | Đáp ứng |

### US-30 – Hoàn thành

As a cư dân, I want to đăng ký phương tiện gửi xe và kiểm tra chỗ để xe của căn hộ mình, so that nắm rõ chi phí và thông tin dịch vụ tòa nhà.

- Ưu tiên: Won't (v1.0) · Sprint: Sprint 3 · Use case: UC44, UC45
- Hiện thực: GET/POST /me/vehicles, POST /me/vehicles/{id}/cancel, PATCH /vehicles/{id}/status · VehicleService
- Ghi chú rà soát: Thiếu trong backlog. Đã hiện thực ở commit 355c6ef (/me/vehicles, /vehicles · VehicleService, trang /gui-xe và /quan-ly-gui-xe): loại xe MOTORBIKE / CAR / BICYCLE, biển số bắt buộc trừ xe đạp; trạng thái PENDING → ACTIVE / REJECTED / CANCELLED, ACTIVE → CANCELLED; xe ACTIVE còn đổi được chỗ để xe (commit b638120). Khác với AC4: người xác nhận là Ban quản trị hoặc Kế toán (quyết định của product owner). “Tính phí” ở đây là mức phí tháng hiển thị cho hộ (chỉ cộng xe ACTIVE); việc đưa phí vào kỳ thu làm ở US-28 (lập khoản thu hộ gửi xe từ các xe ACTIVE, commit b638120).

| AC | Tên | Given | When | Then | Kiểm chứng |
|------|----------|-----------|-----------|-------------|--------|
| AC1 | Xem dịch vụ | Cư dân đã đăng nhập. | Mở mục dịch vụ. | Hệ thống hiển thị phương tiện, chỗ để xe, mức phí của hộ mình. | Đáp ứng |
| AC2 | Đăng ký không hợp lệ | Cư dân đang đăng ký xe. | Nhập biển số trùng hoặc thiếu loại xe. | Hệ thống từ chối và báo lỗi. | Đáp ứng |
| AC3 | Phương tiện hộ khác | Cư dân đã đăng nhập. | Cố xem phương tiện của hộ khác. | Hệ thống từ chối. | Đáp ứng |
| AC4 | Đăng ký dịch vụ | Cư dân muốn đăng ký thêm xe. | Gửi yêu cầu đăng ký. | Yêu cầu chờ Ban quản trị xác nhận trước khi tính phí. | Đáp ứng |


## 3.5 Thông báo và góp ý

![Use case Thông báo và góp ý](../02_UseCase/UC05_ThongBao_GopY.png)

### US-24 – Hoàn thành

As a kế toán hoặc ban quản trị, I want hệ thống gửi thông báo số tiền cần đóng của kỳ cho từng hộ, so that tiết kiệm thời gian soạn thư và phát giấy báo thủ công.

- Ưu tiên: Should · Sprint: Sprint 2 · Use case: UC31, UC34
- Hiện thực: POST /billing-periods/{id}/notifications/fee-notices · NotificationService
- Ghi chú rà soát: Bổ sung vai trò BQT; thông báo cũng được phát tự động khi lập kỳ hằng tháng.

| AC | Tên | Given | When | Then | Kiểm chứng |
|------|----------|-----------|-----------|---------------|--------|
| AC1 | Gửi thông báo thu phí | Đã lập danh sách thu của tháng. | Kế toán chọn “Gửi thông báo”. | Mỗi hộ nhận thông báo với đúng số tiền và hạn nộp, không phải soạn từng thư. | Đáp ứng |
| AC2 | Thiếu liên hệ | Hộ chưa có thông tin liên hệ. | Hệ thống gửi thông báo. | Hệ thống báo danh sách hộ gửi không được. | Đáp ứng |
| AC3 | Chưa lập danh sách thu | Tháng chưa lập danh sách thu. | Kế toán chọn “Gửi thông báo”. | Hệ thống không gửi và báo cần lập danh sách trước. | Đáp ứng |
| AC4 | Lưu lịch sử gửi | Thông báo được gửi. | Kế toán xem lịch sử. | Hệ thống lưu hộ nhận, thời điểm, trạng thái và không gửi trùng. | Đáp ứng |

### US-25 – Hoàn thành

As a kế toán hoặc ban quản trị, I want to gửi thông báo nhắc nợ đến các hộ còn nợ hoặc quá hạn, so that thu hồi công nợ đầy đủ và đúng thời hạn.

- Ưu tiên: Should · Sprint: Sprint 2 · Use case: UC32, UC34
- Hiện thực: POST /billing-periods/{id}/notifications/debt-reminders, POST /notifications/batches/{id}/retry
- Ghi chú rà soát: Bổ sung lựa chọn chỉ nhắc hộ quá hạn (overdueOnly).

| AC | Tên | Given | When | Then | Kiểm chứng |
|------|---------|-----------|-----------|-------------|---------|
| AC1 | Nhắc nợ | Có hộ chưa đóng khoản bắt buộc quá hạn. | Kế toán chọn “Nhắc nợ”. | Chỉ các hộ quá hạn nhận thông báo nhắc. | Đáp ứng |
| AC2 | Gửi nhắc nợ lỗi | Kênh gửi gặp lỗi. | Hệ thống gửi nhắc nợ. | Hệ thống ghi nhận gửi lỗi và cho phép gửi lại. | Đáp ứng |
| AC3 | Không có hộ quá hạn | Không hộ nào quá hạn. | Kế toán chọn “Nhắc nợ”. | Hệ thống báo không có hộ cần nhắc. | Đáp ứng |
| AC4 | Hộ đã đóng | Hộ đã nộp đủ. | Kế toán nhắc nợ. | Hộ đó không nhận thông báo. | Đáp ứng |

### US-26 – Hoàn thành

As a ban quản trị, I want to gửi các thông báo chung (bảo trì, điện/nước, an ninh, thông tin chung) đến một hộ, nhóm hộ, theo tầng hoặc toàn bộ, so that mọi người nắm bắt kịp thời các sự kiện trong chung cư.

- Ưu tiên: Should · Sprint: Sprint 2 · Use case: UC33, UC34
- Hiện thực: POST /notifications/broadcast · NotificationService.broadcast
- Ghi chú rà soát: Bổ sung đối tượng nhận theo tầng (BY_FLOOR).

| AC | Tên | Given | When | Then | Kiểm chứng |
|------|----------|------------|------------|------------|--------|
| AC1 | Gửi thông báo chung | Ban quản trị đã đăng nhập. | Soạn thông báo (loại, nội dung), chọn một hộ, nhóm hộ hoặc tất cả rồi gửi. | Đúng đối tượng nhận thông báo; hệ thống lưu lịch sử đã gửi. | Đáp ứng |
| AC2 | Thông báo điện, nước | Có lịch cắt điện hoặc thông báo thu phí nước từ công ty cung cấp. | Ban quản trị nhập và gửi. | Cư dân nhận thông báo với loại “Điện/Nước”. | Đáp ứng |
| AC3 | Thiếu nội dung hoặc người nhận | Ban quản trị đang soạn thông báo. | Bỏ trống nội dung hoặc không chọn người nhận rồi gửi. | Hệ thống từ chối và báo lỗi. | Đáp ứng |
| AC4 | Không có quyền gửi | Người dùng là cư dân. | Gửi thông báo chung. | Hệ thống từ chối. | Đáp ứng |
| AC5 | Gửi đúng đối tượng | Thông báo gửi cho một nhóm hộ. | Hoàn tất gửi. | Chỉ nhóm hộ đã chọn nhận thông báo. | Đáp ứng |

### US-27 – Hoàn thành

As a cư dân, I want to xem các thông báo gửi đến hộ mình, lọc thông báo quan trọng/chưa đọc, so that không bỏ lỡ tin quan trọng và không bị làm phiền.

- Ưu tiên: Should · Sprint: Sprint 2 · Use case: UC35
- Hiện thực: GET /me/notifications, PATCH /me/notifications/{id}/read · ResidentNotificationService
- Ghi chú rà soát: AC4 sửa cho khớp thiết kế: mọi thông báo có mức ưu tiên, loại khác GENERAL luôn là Quan trọng; cư dân lọc “Chỉ quan trọng”.

| AC | Tên | Given | When | Then | Kiểm chứng |
|------|---------|-------------|-----------|--------------|--------|
| AC1 | Xem thông báo | Cư dân đã đăng nhập. | Mở danh sách thông báo. | Hệ thống hiển thị thông báo gửi đến hộ mình, mới nhất trước. | Đáp ứng |
| AC2 | Chưa có thông báo | Hộ chưa có thông báo. | Cư dân mở danh sách thông báo. | Hệ thống hiển thị “Chưa có thông báo”. | Đáp ứng |
| AC3 | Thông báo của hộ khác | Cư dân đã đăng nhập. | Cố mở thông báo gửi cho hộ khác. | Hệ thống từ chối. | Đáp ứng |
| AC4 | Phân loại mức quan trọng | Thông báo được gắn mức Quan trọng/Bình thường (phí, nợ, bảo trì, điện nước, an ninh luôn là Quan trọng). | Cư dân bật bộ lọc “Chỉ quan trọng”. | Chỉ thông báo mức Quan trọng được hiển thị; thông báo gửi lỗi/bỏ qua không hiển thị. | Đáp ứng (đã sửa AC) |

### US-31 – Hoàn thành

As a cư dân, I want to gửi phản ánh sự cố kỹ thuật kèm hình ảnh và theo dõi trạng thái xử lý, so that Ban quản trị kịp thời tiếp nhận và khắc phục.

- Ưu tiên: Won't (v1.0) · Sprint: Sprint 3 · Use case: UC42
- Hiện thực: POST/GET /me/repair-requests, GET /me/repair-requests/{id}, POST /me/repair-requests/attachments, GET /me/repair-requests/attachments/{id} · RepairRequestService
- Ghi chú rà soát: Thiếu trong backlog. Đã hiện thực ở commit 355c6ef dưới tên “yêu cầu sửa chữa” (/me/repair-requests · RepairRequestService, trang /sua-chua): cả 5 AC đáp ứng; mã yêu cầu dạng SC-yyyyMM-xxxx; thời gian xảy ra không bắt buộc. Commit b638120 bổ sung tải ảnh sự cố như mô tả US: POST /me/repair-requests/attachments nhận ảnh JPG / PNG / WEBP (xác định theo nội dung tệp), mỗi ảnh tối đa 5 MB, tối đa 5 ảnh cho một yêu cầu, lưu trong bảng repair_attachment; ảnh hiển thị ở trang chi tiết của cư dân và của BQT / Kế toán. Cũng từ commit này mọi tài khoản cư dân cùng hộ xem được yêu cầu và ảnh của hộ (trước đó chỉ người gửi); hộ khác vẫn bị từ chối (403). Khác với AC4: AC ghi “sự cố do người khác gửi”, mã nguồn từ chối theo hộ chứ không theo người gửi, vì thông báo tiến độ gửi cho cả hộ. Kiểm chứng: test us31_us32_repairRequestLifecycle, us31_attachmentsAndHouseholdVisibility (chạy trên H2 chế độ PostgreSQL).

| AC | Tên | Given | When | Then | Kiểm chứng |
|------|----------|----------|------------|-------------|--------|
| AC1 | Gửi báo cáo sự cố | Cư dân đã đăng nhập. | Nhập mô tả, vị trí, thời gian và gửi. | Sự cố được ghi nhận ở trạng thái “Mới”. | Đáp ứng |
| AC2 | Theo dõi trạng thái | Sự cố đã gửi. | Cư dân mở danh sách sự cố của mình. | Hệ thống hiển thị trạng thái hiện tại. | Đáp ứng |
| AC3 | Thiếu mô tả | Cư dân đang báo sự cố. | Bỏ trống mô tả rồi gửi. | Hệ thống từ chối và báo lỗi. | Đáp ứng |
| AC4 | Sự cố của người khác | Cư dân đã đăng nhập. | Cố xem trạng thái sự cố do người khác gửi. | Hệ thống từ chối. | Đáp ứng |
| AC5 | Lưu sự cố | Sự cố được gửi. | Hoàn tất gửi. | Hệ thống lưu mã sự cố duy nhất, người gửi và thời điểm. | Đáp ứng |

### US-32 – Hoàn thành

As a ban quản trị, I want to tiếp nhận và cập nhật tiến độ xử lý sự cố, so that cư dân nắm được tình hình và nâng cao hiệu quả vận hành.

- Ưu tiên: Won't (v1.0) · Sprint: Sprint 3 · Use case: UC43
- Hiện thực: GET /repair-requests, GET /repair-requests/{id}, PATCH /repair-requests/{id}/status · RepairRequestService
- Ghi chú rà soát: Thiếu trong backlog. Đã hiện thực ở commit 355c6ef (/repair-requests · RepairRequestService, trang /quan-ly-sua-chua): trạng thái NEW (Mới) → IN_PROGRESS (Đang xử lý) → DONE (Đã xong) / REJECTED (Từ chối, bắt buộc ghi chú); DONE và REJECTED là trạng thái kết thúc; mỗi lần đổi ghi repair_request_history và gửi thông báo trong ứng dụng cho hộ của người gửi. Khác với mô tả US: Kế toán cũng được tiếp nhận và đổi trạng thái như Ban quản trị (quyết định của product owner).

| AC | Tên | Given | When | Then | Kiểm chứng |
|------|----------|----------|------------|-------------|--------|
| AC1 | Tiếp nhận sự cố | Có sự cố mới. | Ban quản trị mở danh sách sự cố. | Hệ thống hiển thị đầy đủ thông tin do cư dân gửi. | Đáp ứng |
| AC2 | Cập nhật trạng thái | Sự cố đang xử lý. | Ban quản trị đổi trạng thái (đang xử lý, đã xong). | Hệ thống lưu và cư dân thấy trạng thái mới. | Đáp ứng |
| AC3 | Chuyển trạng thái sai | Sự cố đã ở trạng thái “Đã xong”. | Ban quản trị chuyển về “Mới”. | Hệ thống từ chối chuyển trạng thái. | Đáp ứng |
| AC4 | Không có quyền cập nhật | Người dùng là cư dân. | Đổi trạng thái sự cố. | Hệ thống từ chối. | Đáp ứng |
| AC5 | Lưu lịch sử trạng thái | Sự cố đổi trạng thái. | Mở lịch sử sự cố. | Hệ thống lưu từng lần đổi gồm người thực hiện và thời điểm. | Đáp ứng |

### US-33 – Hoàn thành một phần

As a cư dân, I want to gửi góp ý, khiếu nại hoặc đánh giá dịch vụ vận hành (kèm ảnh) và nhận phản hồi; ban quản trị tiếp nhận, phản hồi và cập nhật trạng thái xử lý, so that Ban quản trị lắng nghe và nâng cao chất lượng phục vụ.

- Ưu tiên: Could · Sprint: Sprint 2 · Use case: UC36, UC37
- Hiện thực: /me/feedbacks, /feedbacks · FeedbackService
- Ghi chú rà soát: Bản gốc ghi “cư dân hoặc ban quản trị” gửi góp ý; API /me/feedbacks chỉ mở cho RESIDENT nên BQT/Kế toán chưa gửi được. Bổ sung phần BQT xử lý (đã làm). Đồng bộ nguồn với Client wishlist: thêm RAW-007, RAW-061 (đáp ứng tạm phần khiếu nại, theo dõi xử lý) và RAW-072.

| AC | Tên | Given | When | Then | Kiểm chứng |
|------|---------|----------|------------|---------------|--------|
| AC1 | Gửi góp ý | Người dùng đã đăng nhập. | Chọn loại (góp ý/khiếu nại/đánh giá), hạng mục dịch vụ, nhập nội dung (và điểm 1–5 nếu là đánh giá) rồi gửi. | Hệ thống lưu góp ý kèm người gửi và thời gian. | Đáp ứng một phần |
| AC2 | Xem góp ý | Có góp ý đã gửi. | Ban quản trị mở danh sách góp ý. | Hệ thống hiển thị danh sách góp ý, lọc theo trạng thái/loại/hạng mục; BQT phản hồi và đổi trạng thái (Mới → Đang xử lý → Đã giải quyết/Từ chối). | Đáp ứng |
| AC3 | Nội dung rỗng | Người dùng đang gửi góp ý. | Bỏ trống nội dung rồi gửi. | Hệ thống từ chối và báo lỗi. | Đáp ứng |
| AC4 | Chưa đăng nhập | Người dùng chưa đăng nhập. | Gửi góp ý. | Hệ thống yêu cầu đăng nhập. | Đáp ứng |
| AC5 | Lưu góp ý nguyên vẹn | Góp ý đã gửi. | Mở lại góp ý. | Nội dung, người gửi và thời gian được lưu nguyên vẹn, không sửa được. | Đáp ứng |
| AC6 | Giới hạn số góp ý mỗi ngày | Cư dân đã gửi 10 góp ý trong ngày. | Gửi thêm góp ý. | Hệ thống từ chối và báo vượt giới hạn. | Đáp ứng |


## 3.6 Báo cáo, thống kê

![Use case Báo cáo, thống kê](../02_UseCase/UC06_BaoCao.png)

### US-34 – Hoàn thành

As a ban quản trị hoặc kế toán, I want to xem tổng quan số tiền đã thu, còn thiếu, tỷ lệ hoàn thành, top hộ nợ và thống kê theo tháng, năm, so that nắm bắt tình hình tài chính của khu dân cư.

- Ưu tiên: Must · Sprint: Sprint 2 · Use case: UC38
- Hiện thực: GET /dashboard/fee-overview, /fee-statistics, /top-debtors · FeeStatisticsService
- Ghi chú rà soát: Thống nhất Must (CW14).

| AC | Tên | Given | When | Then | Kiểm chứng |
|------|----------|-----------|------------|--------------|--------|
| AC1 | Tổng quan thu | Đã có dữ liệu thu của kỳ. | Ban quản trị mở màn hình tổng quan. | Hệ thống hiển thị đã thu, còn thiếu, tỷ lệ đóng. | Đáp ứng |
| AC2 | Không có dữ liệu | Kỳ chọn chưa có giao dịch. | Ban quản trị thống kê. | Hệ thống hiển thị số liệu bằng 0, không báo lỗi. | Đáp ứng |
| AC3 | Không có quyền xem tổng quan | Người dùng là cư dân. | Mở tổng quan toàn chung cư. | Hệ thống từ chối. | Đáp ứng |
| AC4 | Thống kê theo kỳ | Có dữ liệu nhiều tháng. | Chọn thống kê theo tháng hoặc năm. | Số liệu khớp với dữ liệu thu gốc và hiển thị trong ≤ 3 giây. | Đáp ứng |

### US-35 – Hoàn thành

As a kế toán, I want to lập báo cáo thu phí (tổng hợp, chi tiết theo hộ, danh sách phiếu thu, danh sách nợ) theo khoảng thời gian và xuất file Excel/PDF, so that báo cáo tình hình nộp phí cho Ban quản trị.

- Ưu tiên: Should · Sprint: Sprint 2 · Use case: UC39
- Hiện thực: GET /reports/fee-collection, /export · FeeReportService
- Ghi chú rà soát: Bổ sung 4 loại báo cáo có trong FeeReportType.

| AC | Tên | Given | When | Then | Kiểm chứng |
|-----|----------|-----------|------------|---------------|-------|
| AC1 | Lập báo cáo thu phí | Có dữ liệu các khoản thu trong kỳ báo cáo. | Kế toán chọn khoảng thời gian và nhấn “Lập báo cáo”. | Hệ thống hiển thị bảng tổng hợp gồm tổng số phải thu, tổng đã thu, tổng còn nợ và chi tiết theo từng loại phí. | Đáp ứng |
| AC2 | Xuất file báo cáo | Báo cáo thu phí đã được lập trên màn hình. | Kế toán bấm xuất file Excel hoặc PDF. | Hệ thống tải về file báo cáo đúng định dạng, hiển thị chuẩn tiếng Việt Unicode có dấu. | Đáp ứng |
| AC3 | Khoảng thời gian không hợp lệ | Kế toán đang chọn thời gian báo cáo. | Chọn ngày bắt đầu lớn hơn ngày kết thúc. | Hệ thống cảnh báo khoảng thời gian không hợp lệ và yêu cầu chọn lại. | Đáp ứng |
| AC4 | Không có quyền lập báo cáo | Người dùng đăng nhập với vai trò cư dân. | Cố gắng truy cập chức năng lập báo cáo thu phí. | Hệ thống từ chối truy cập. | Đáp ứng |
| AC5 | Số liệu khớp dữ liệu gốc | Báo cáo thu phí được tạo. | Hệ thống tổng hợp số liệu. | Các chỉ số tổng thu và dư nợ khớp chính xác 100% với dữ liệu các giao dịch thu phí gốc. | Đáp ứng |

### US-36 – Hoàn thành

As a ban quản trị, I want to thống kê khoản đóng góp theo đợt và lập, xuất biên bản giao nhận tiền ủng hộ, so that báo cáo minh bạch với chính quyền, tổ dân phố.

- Ưu tiên: Must · Sprint: Sprint 2 · Use case: UC40
- Hiện thực: /donation-campaigns/{id}/statistics, /handovers, /donation-handovers/{id} · DonationHandoverService
- Ghi chú rà soát: Thống nhất Must (CW14 + đề bài).

| AC | Tên | Given | When | Then | Kiểm chứng |
|------|----------|-----------|------------|--------------|--------|
| AC1 | Thống kê theo đợt | Có nhiều đợt đóng góp. | Ban quản trị chọn một đợt. | Hệ thống hiển thị tổng số tiền, số hộ tham gia của đợt đó. | Đáp ứng |
| AC2 | Biên bản giao nhận | Đợt đóng góp đã kết thúc. | Ban quản trị xuất biên bản giao nhận tiền ủng hộ. | Biên bản có tên quỹ, tổng tiền, ngày và xuất được ra PDF. | Đáp ứng |
| AC3 | Đợt chưa có đóng góp | Đợt chưa có khoản đóng góp. | Ban quản trị xuất biên bản. | Hệ thống hiển thị 0 và không xuất biên bản. | Đáp ứng |
| AC4 | Đợt chưa kết thúc | Đợt còn đang mở. | Ban quản trị xuất biên bản giao nhận. | Hệ thống cảnh báo và chỉ cho xuất bản nháp. | Đáp ứng |
| AC5 | Tổng khớp khoản đã ghi | Đợt có nhiều khoản đóng góp. | Xem thống kê. | Tổng tiền đợt bằng tổng các khoản đã ghi nhận. | Đáp ứng |

### US-37 – Hoàn thành

As a cơ quan chức năng hoặc ban quản trị, I want to xem và xuất báo cáo cư trú, biến động và PCCC theo hộ, tầng, so that phục vụ quản lý cư trú, PCCC.

- Ưu tiên: Should · Sprint: Sprint 2 · Use case: UC41
- Hiện thực: GET /authority/reports/residence|movements|fire-safety (+/export) · AuthorityReportService
- Ghi chú rà soát: Bổ sung báo cáo biến động và PCCC; BQT cũng được xem (SecurityConfig). Đồng bộ nguồn với Client wishlist: thêm RAW-056.

| AC | Tên | Given | When | Then | Kiểm chứng |
|------|---------|-------------|-----------|--------------|--------|
| AC1 | Báo cáo cư trú | Cơ quan chức năng có quyền xem báo cáo. | Chọn báo cáo cư trú theo hộ hoặc tầng. | Hệ thống hiển thị số người cư trú và tình trạng cư trú. | Đáp ứng |
| AC2 | Không có dữ liệu | Hộ hoặc tầng chọn không tồn tại. | Chọn báo cáo cư trú. | Hệ thống báo không có dữ liệu. | Đáp ứng |
| AC3 | Không có quyền | Người dùng không phải cơ quan chức năng hoặc Ban quản trị. | Mở báo cáo cư trú. | Hệ thống từ chối. | Đáp ứng |
| AC4 | Ẩn thông tin cá nhân | Báo cáo gửi cho bên ngoài. | Xuất báo cáo tổng hợp. | Báo cáo không chứa thông tin cá nhân chi tiết, trừ khi cơ quan có thẩm quyền yêu cầu và được ghi log. | Đáp ứng |


## 3.7 Tác vụ tự động

- Ngày 1 hằng tháng lúc 00:00 (giờ Việt Nam), hệ thống tự tạo kỳ thu `PERIOD-yyyyMM` nếu chưa có, lập khoản phải thu cho các khoản bắt buộc, hằng tháng, đang áp dụng có tên "Phí quản lý chung cư" / "Phí dịch vụ chung cư" (hoặc mã FEE-QL*, FEE-DV*), rồi gửi thông báo thu phí một lần (US-14 AC5, AD 9.37, SD 10.37).

## 3.8 Đặc tả use case

Bản đầy đủ có trong `07_UseCase_Spec/DacTa_UseCase.md` (và .docx); nội dung được chép lại dưới đây.



> Bản 18/12/2026, viết theo mã nguồn nhánh `sprint_1` (commit 48cf62c); cập nhật 19/12/2026 theo commit 355c6ef (thêm UC42–UC45, sửa UC15) và commit b638120 (sửa UC42–UC45, UC29, UC30). AD = activity diagram (`05_Activity`), SD = sequence diagram (`06_Sequence`). Mã lỗi là trường `code` trong ApiErrorResponse kèm HTTP status.

### Danh mục use case

| Mã | Use case | Tác nhân chính | US | Trạng thái |
|------|--------------------|------------------|----------|---------|
| UC01 | Đăng nhập | Người dùng (mọi vai trò) | US-08 | Đã làm |
| UC02 | Đăng xuất | Người dùng | US-08 | Đã làm |
| UC03 | Xem, sửa hồ sơ cá nhân | Người dùng | US-10 | Đã làm |
| UC04 | Đổi mật khẩu | Người dùng | US-10 | Đã làm |
| UC05 | Quản lý tài khoản người dùng | Ban quản trị | US-09 | Đã làm |
| UC06 | Quản lý danh mục căn hộ | Ban quản trị | US-38 | Đã làm |
| UC07 | Quản lý hộ gia đình | Ban quản trị | US-01 | Đã làm |
| UC08 | Đổi chủ hộ | Ban quản trị | US-02 | Đã làm |
| UC09 | Quản lý nhân khẩu | Ban quản trị | US-02 | Đã làm |
| UC10 | Ghi nhận biến động nhân khẩu | Ban quản trị | US-03 | Đã làm |
| UC11 | Tra cứu hộ gia đình, nhân khẩu | Ban quản trị, Kế toán | US-04 | Đã làm |
| UC12 | Xem hộ của tôi | Cư dân | US-05 | Đã làm |
| UC13 | Gửi, theo dõi, hủy đề nghị | Cư dân | US-05, US-06 | Đã làm |
| UC14 | Duyệt, từ chối đề nghị | Ban quản trị | US-05, US-06 | Đã làm |
| UC15 | Tra cứu xác thực cư trú | Cơ quan chức năng | US-07 | Đã làm |
| UC16 | Quản lý khoản thu | Kế toán, Ban quản trị | US-12 | Đã làm |
| UC17 | Tính thử phí cho một hộ | Kế toán, Ban quản trị | US-13 | Đã làm |
| UC18 | Quản lý kỳ thu | Kế toán, Ban quản trị | US-14 | Đã làm |
| UC19 | Lập danh sách khoản phải thu | Kế toán, Ban quản trị | US-14 | Đã làm |
| UC20 | Thu tiền mặt | Kế toán, Ban quản trị | US-15 | Đã làm |
| UC21 | Xem phiếu thu | Kế toán, Ban quản trị | US-15 | Đã làm |
| UC22 | Theo dõi công nợ | Kế toán, Ban quản trị | US-16 | Đã làm |
| UC23 | Xem công nợ của hộ | Cư dân | US-17 | Đã làm |
| UC24 | Cấu hình tài khoản nhận tiền | Ban quản trị | US-21 | Đã làm |
| UC25 | Xem thông tin chuyển khoản, QR | Cư dân | US-21 | Đã làm |
| UC26 | Quản lý đợt vận động | Ban quản trị | US-18 | Đã làm |
| UC27 | Ghi nhận đóng góp | Kế toán, Ban quản trị | US-18 | Đã làm |
| UC28 | Xem đóng góp của hộ | Cư dân | US-18 | Đã làm |
| UC29 | Cấu hình đơn giá thu hộ | Ban quản trị | US-29 | Đã làm |
| UC30 | Nhập khoản thu hộ | Kế toán, Ban quản trị | US-29 | Đã làm |
| UC31 | Gửi thông báo thu phí | Kế toán, Ban quản trị | US-24 | Đã làm |
| UC32 | Nhắc nợ | Kế toán, Ban quản trị | US-25 | Đã làm |
| UC33 | Gửi thông báo chung | Ban quản trị | US-26 | Đã làm |
| UC34 | Theo dõi đợt gửi, gửi lại | Kế toán, Ban quản trị | US-24, US-25, US-26 | Đã làm |
| UC35 | Xem thông báo | Cư dân | US-27 | Đã làm |
| UC36 | Gửi, theo dõi góp ý | Cư dân | US-33 | Một phần |
| UC37 | Xử lý góp ý | Ban quản trị | US-33 | Đã làm |
| UC38 | Xem tổng quan thu phí | Ban quản trị, Kế toán | US-34 | Đã làm |
| UC39 | Lập, xuất báo cáo thu phí | Kế toán, Ban quản trị | US-35 | Đã làm |
| UC40 | Thống kê đóng góp, biên bản giao nhận | Ban quản trị | US-36 | Đã làm |
| UC41 | Báo cáo cư trú, biến động, PCCC | Cơ quan chức năng, Ban quản trị | US-37 | Đã làm |
| UC42 | Gửi, theo dõi yêu cầu sửa chữa | Cư dân | US-31 | Đã làm |
| UC43 | Xử lý yêu cầu sửa chữa | Ban quản trị, Kế toán | US-32 | Đã làm |
| UC44 | Đăng ký gửi xe, xem phương tiện của hộ | Cư dân | US-30 | Đã làm |
| UC45 | Duyệt, quản lý đăng ký gửi xe | Ban quản trị, Kế toán | US-28, US-30 | Đã làm |

### 1. Tài khoản và phân quyền

![Sơ đồ use case 1. Tài khoản và phân quyền](../02_UseCase/UC01_TaiKhoan.png)

#### UC01 – Đăng nhập

| Mục | Nội dung |
|------------|--------------------------------------------------|
| Mã, tên | UC01 – Đăng nhập |
| Tác nhân chính | Người dùng (mọi vai trò) |
| Tác nhân phụ | — |
| User story | US-08 |
| Mô tả | Người dùng đăng nhập bằng tên đăng nhập và mật khẩu được cấp để nhận JWT và vào dashboard theo vai trò. |
| Tiền điều kiện | Tài khoản đã được BQT cấp (UC05). |
| Hậu điều kiện | Phiên được tạo: JWT (hạn 8 giờ) lưu trong sessionStorage, lastLoginAt được cập nhật.<br>Người dùng ở trang / (dashboard theo vai trò) hoặc /ho-so. |
| Sơ đồ liên quan | AD 9.1, 9.2 · SD 10.1, 10.2 |
| Trạng thái triển khai | Đã làm |

**Luồng sự kiện chính**

1. Người dùng mở /dang-nhap, nhập tên đăng nhập và mật khẩu, bấm Đăng nhập.
2. Hệ thống kiểm tra đã nhập đủ hai trường.
3. Hệ thống tìm tài khoản theo tên đăng nhập (không phân biệt hoa thường), kiểm tra tài khoản active và mật khẩu BCrypt.
4. Hệ thống ghi lastLoginAt, sinh JWT chứa userId, roles, hạn 8 giờ.
5. Frontend lưu token, gọi GET /me để lấy hồ sơ.
6. Hệ thống chuyển người dùng tới dashboard theo vai trò.

**Luồng thay thế / ngoại lệ**

- 2a. Thiếu trường: báo lỗi tại form, không gọi API.
- 3a. Sai tên đăng nhập, sai mật khẩu hoặc tài khoản bị khóa: 401 INVALID_CREDENTIALS, cùng một thông điệp để không lộ tài khoản tồn tại.
- 5a. GET /me lỗi (khác 404): xóa phiên, báo lỗi.
- 6a. Tài khoản có mustChangePassword = true (tài khoản mới, vừa được đặt lại mật khẩu): API trả cờ này trong kết quả đăng nhập và GET /me; frontend chuyển người dùng về /ho-so, mở sẵn tab Đổi mật khẩu và không cho vào chức năng khác cho tới khi đổi xong (UC04). API không chặn request khi cờ còn bật.

**Quy tắc nghiệp vụ, ghi chú**

- Backend không lưu phiên (STATELESS). Vai trò được đọc lại từ DB ở mỗi request nên khóa / đổi vai trò có hiệu lực ngay.
- Chưa có khóa tài khoản sau nhiều lần sai (NFR-07, xem mục khoảng trống).

#### UC02 – Đăng xuất

| Mục | Nội dung |
|------------|--------------------------------------------------|
| Mã, tên | UC02 – Đăng xuất |
| Tác nhân chính | Người dùng |
| Tác nhân phụ | — |
| User story | US-08 |
| Mô tả | Người dùng kết thúc phiên làm việc. |
| Tiền điều kiện | Đã đăng nhập. |
| Hậu điều kiện | Token và hồ sơ bị xóa khỏi sessionStorage, quay về /dang-nhap. |
| Sơ đồ liên quan | AD 9.2 · SD 10.2 |
| Trạng thái triển khai | Đã làm |

**Luồng sự kiện chính**

1. Người dùng bấm Đăng xuất.
2. Frontend gọi POST /auth/logout (không bắt buộc thành công).
3. Frontend xóa token, hồ sơ và chuyển về /dang-nhap.

**Luồng thay thế / ngoại lệ**

- *a. Token hết hạn hoặc bị vô hiệu ở bất kỳ request nào (401): frontend phát sự kiện session-expired và tự đăng xuất.

**Quy tắc nghiệp vụ, ghi chú**

- JWT không bị thu hồi phía server; token cũ vô hiệu khi đổi mật khẩu (iat < passwordChangedAt) hoặc khi tài khoản bị khóa.

#### UC03 – Xem, sửa hồ sơ cá nhân

| Mục | Nội dung |
|------------|--------------------------------------------------|
| Mã, tên | UC03 – Xem, sửa hồ sơ cá nhân |
| Tác nhân chính | Người dùng |
| Tác nhân phụ | — |
| User story | US-10 |
| Mô tả | Người dùng xem và cập nhật thông tin cá nhân của tài khoản (họ tên, email, số điện thoại). |
| Tiền điều kiện | Đã đăng nhập. |
| Hậu điều kiện | Thông tin tài khoản được cập nhật. |
| Sơ đồ liên quan | — |
| Trạng thái triển khai | Đã làm |

**Luồng sự kiện chính**

1. Người dùng mở /ho-so, hệ thống gọi GET /me.
2. Người dùng sửa thông tin, bấm Lưu.
3. Frontend gọi PUT /me.
4. Hệ thống kiểm tra dữ liệu, kiểm tra email không trùng tài khoản khác, lưu.
5. Hệ thống trả hồ sơ mới, giao diện cập nhật.

**Luồng thay thế / ngoại lệ**

- 4a. Dữ liệu không hợp lệ: 400 VALIDATION_ERROR.
- 4b. Email trùng: 409 DUPLICATE.

#### UC04 – Đổi mật khẩu

| Mục | Nội dung |
|------------|--------------------------------------------------|
| Mã, tên | UC04 – Đổi mật khẩu |
| Tác nhân chính | Người dùng |
| Tác nhân phụ | — |
| User story | US-10 |
| Mô tả | Người dùng tự đổi mật khẩu. |
| Tiền điều kiện | Đã đăng nhập. |
| Hậu điều kiện | Mật khẩu mới được lưu (BCrypt), passwordChangedAt cập nhật, mustChangePassword = false; các token cũ bị vô hiệu. |
| Sơ đồ liên quan | AD 9.5 · SD 10.5 |
| Trạng thái triển khai | Đã làm |

**Luồng sự kiện chính**

1. Người dùng nhập mật khẩu cũ, mật khẩu mới, xác nhận.
2. Frontend gọi PATCH /me/password.
3. Hệ thống kiểm tra mật khẩu cũ đúng; mật khẩu mới 8–128 ký tự, khác mật khẩu cũ, khác tên đăng nhập; xác nhận khớp.
4. Hệ thống lưu mật khẩu mới.
5. Người dùng đăng nhập lại.

**Luồng thay thế / ngoại lệ**

- 3a. Mật khẩu cũ sai / mật khẩu mới không đạt / xác nhận không khớp: 400 VALIDATION_ERROR theo từng trường.

#### UC05 – Quản lý tài khoản người dùng

| Mục | Nội dung |
|------------|--------------------------------------------------|
| Mã, tên | UC05 – Quản lý tài khoản người dùng |
| Tác nhân chính | Ban quản trị |
| Tác nhân phụ | — |
| User story | US-09 |
| Mô tả | BQT cấp tài khoản, gán vai trò, khóa / mở khóa, đặt lại mật khẩu. |
| Tiền điều kiện | Đăng nhập với vai trò BQT. |
| Hậu điều kiện | Tài khoản được tạo / cập nhật; thay đổi vai trò, khóa có hiệu lực ở request tiếp theo. |
| Sơ đồ liên quan | AD 9.3, 9.4 · SD 10.3, 10.4 |
| Trạng thái triển khai | Đã làm |

**Luồng sự kiện chính**

1. BQT mở /tai-khoan, xem danh sách (lọc theo vai trò, trạng thái, từ khóa).
2. BQT tạo tài khoản: nhập tên đăng nhập, mật khẩu tạm, họ tên, email, vai trò; nếu có vai trò RESIDENT thì chọn nhân khẩu.
3. Hệ thống kiểm tra trùng tên đăng nhập, email, nhân khẩu đã có tài khoản; nhân khẩu phải đang cư trú.
4. Hệ thống tạo tài khoản active, mustChangePassword = true.
5. BQT có thể đổi vai trò (PUT /users/{id}/roles), khóa / mở khóa (PATCH /users/{id}/status), đặt lại mật khẩu (POST /users/{id}/password-reset).

**Luồng thay thế / ngoại lệ**

- 3a. Trùng tên đăng nhập / email / nhân khẩu: 409 DUPLICATE.
- 3b. Vai trò RESIDENT mà thiếu nhân khẩu: 422 RESIDENT_LINK_REQUIRED.
- 5a. BQT tự gỡ vai trò BQT hoặc tự khóa chính mình: 422 SELF_LOCKOUT.
- 5b. Tự đặt lại mật khẩu của chính mình: 422 SELF_RESET_NOT_ALLOWED.
- 5c. Không tìm thấy tài khoản: 404.

**Quy tắc nghiệp vụ, ghi chú**

- Mỗi nhân khẩu có tối đa một tài khoản.
- Không xóa tài khoản, chỉ khóa.
- Lưu ý về 5a, 5b: trước commit c30a7fb, UserService so sánh username của tài khoản đích với getName() của Authentication trong khi principal là đối tượng AppUser, nên điều kiện "chính mình" không bao giờ đúng. Đã sửa: UserService lấy username từ AppUser và có test đơn vị cho SELF_LOCKOUT, SELF_RESET_NOT_ALLOWED (BL-08); frontend vẫn chặn thêm bằng isSelf, canAssignRoles.

### 2. Cư trú: căn hộ, hộ gia đình, nhân khẩu

![Sơ đồ use case 2. Cư trú: căn hộ, hộ gia đình, nhân khẩu](../02_UseCase/UC02_CuTru.png)

#### UC06 – Quản lý danh mục căn hộ

| Mục | Nội dung |
|------------|--------------------------------------------------|
| Mã, tên | UC06 – Quản lý danh mục căn hộ |
| Tác nhân chính | Ban quản trị |
| Tác nhân phụ | Kế toán (chỉ xem) |
| User story | US-38 |
| Mô tả | BQT thêm, sửa căn hộ (số căn hộ, tầng, diện tích) làm danh mục để gắn hộ gia đình. |
| Tiền điều kiện | Đăng nhập BQT. |
| Hậu điều kiện | Căn hộ được lưu, dùng được khi tạo hộ. |
| Sơ đồ liên quan | AD 9.20 · SD 10.20 |
| Trạng thái triển khai | Đã làm |

**Luồng sự kiện chính**

1. BQT mở /can-ho, hệ thống hiển thị danh sách (tìm theo số căn hộ, phân trang).
2. BQT bấm Thêm, nhập số căn hộ, tầng, diện tích, ghi chú.
3. Hệ thống kiểm tra dữ liệu và số căn hộ chưa tồn tại.
4. Hệ thống lưu và cập nhật danh sách.

**Luồng thay thế / ngoại lệ**

- 3a. Số căn hộ đã tồn tại: 409 DUPLICATE apartmentNo.
- 3b. Dữ liệu sai (diện tích ≤ 0...): 400.
- 2a. Sửa căn hộ: PUT /apartments/{id}, cùng kiểm tra trùng (trừ chính nó).

**Quy tắc nghiệp vụ, ghi chú**

- Chưa có chức năng xóa căn hộ.

#### UC07 – Quản lý hộ gia đình

| Mục | Nội dung |
|------------|--------------------------------------------------|
| Mã, tên | UC07 – Quản lý hộ gia đình |
| Tác nhân chính | Ban quản trị |
| Tác nhân phụ | Kế toán (chỉ xem) |
| User story | US-01 |
| Mô tả | BQT tạo hộ gia đình gắn với một căn hộ kèm chủ hộ, cập nhật thông tin và ngừng / kích hoạt lại hộ. |
| Tiền điều kiện | Đăng nhập BQT; căn hộ đã có trong danh mục (UC06). |
| Hậu điều kiện | Hộ ACTIVE, chủ hộ RESIDING và biến động MOVE_IN ban đầu được tạo trong cùng một transaction. |
| Sơ đồ liên quan | AD 9.6 · SD 10.6 |
| Trạng thái triển khai | Đã làm |

**Luồng sự kiện chính**

1. BQT mở /ho-gia-dinh, bấm Thêm hộ.
2. BQT nhập mã hộ, chọn căn hộ từ danh mục, nhập thông tin chủ hộ.
3. Frontend gọi POST /households.
4. Hệ thống chuẩn hóa mã hộ (trim, in hoa), kiểm tra ngày sinh chủ hộ ≥ 01/01/1900, căn hộ tồn tại.
5. Hệ thống kiểm tra trùng: mã hộ, căn hộ đã có hộ sinh sống, CCCD chủ hộ.
6. Hệ thống tạo Household ACTIVE, Resident chủ hộ RESIDING, ResidentMovement MOVE_IN (isInitial).
7. Chuyển tới /ho-gia-dinh/{id}.

**Luồng thay thế / ngoại lệ**

- 4a. Căn hộ không tồn tại: 404.
- 5a. Trùng: 409 DUPLICATE kèm lỗi theo từng trường.
- *a. Sửa hộ: PUT /households/{id}.
- *b. Ngừng / kích hoạt: PATCH /households/{id}/status; hộ INACTIVE không nhận thêm nhân khẩu, không thu tiền, không nhận thông báo.

**Quy tắc nghiệp vụ, ghi chú**

- Không xóa hộ, chỉ đổi trạng thái.

#### UC08 – Đổi chủ hộ

| Mục | Nội dung |
|------------|--------------------------------------------------|
| Mã, tên | UC08 – Đổi chủ hộ |
| Tác nhân chính | Ban quản trị |
| Tác nhân phụ | — |
| User story | US-02 |
| Mô tả | BQT chọn một nhân khẩu khác trong hộ làm chủ hộ. |
| Tiền điều kiện | Hộ ACTIVE. |
| Hậu điều kiện | Chủ hộ cũ head = false, chủ hộ mới head = true. |
| Sơ đồ liên quan | AD 9.7 · SD 10.7 |
| Trạng thái triển khai | Đã làm |

**Luồng sự kiện chính**

1. BQT mở chi tiết hộ, chọn Đổi chủ hộ, chọn nhân khẩu.
2. Frontend gọi PUT /households/{id}/head.
3. Hệ thống kiểm tra nhân khẩu tồn tại, thuộc hộ, đang RESIDING, chưa là chủ hộ.
4. Hệ thống cập nhật chủ hộ.

**Luồng thay thế / ngoại lệ**

- 3a. Hộ không ACTIVE: 422 HOUSEHOLD_INACTIVE.
- 3b. Nhân khẩu không hợp lệ: 422 INVALID_NEW_HEAD (NOT_FOUND / NOT_IN_HOUSEHOLD / NOT_RESIDING / ALREADY_HEAD).

#### UC09 – Quản lý nhân khẩu

| Mục | Nội dung |
|------------|--------------------------------------------------|
| Mã, tên | UC09 – Quản lý nhân khẩu |
| Tác nhân chính | Ban quản trị |
| Tác nhân phụ | Kế toán (chỉ xem) |
| User story | US-02 |
| Mô tả | BQT thêm, sửa, xóa mềm nhân khẩu trong hộ. |
| Tiền điều kiện | Hộ ACTIVE. |
| Hậu điều kiện | Nhân khẩu được thêm (kèm biến động phù hợp), cập nhật hoặc xóa mềm. |
| Sơ đồ liên quan | AD 9.8, 9.9 · SD 10.8, 10.9 |
| Trạng thái triển khai | Đã làm |

**Luồng sự kiện chính**

1. BQT mở chi tiết hộ, bấm Thêm nhân khẩu, chọn hình thức (chuyển đến, mới sinh, tạm trú, đã ở sẵn) và nhập thông tin.
2. Frontend gọi POST /households/{id}/residents.
3. Hệ thống kiểm tra hộ ACTIVE, CCCD không trùng, ngày hợp lệ theo hình thức.
4. Hệ thống lưu nhân khẩu và biến động tương ứng.
5. Sửa: PUT /residents/{id}. Xóa: DELETE /residents/{id}.

**Luồng thay thế / ngoại lệ**

- 3a. CCCD trùng: 409 DUPLICATE.
- 5a. Xóa chủ hộ: 422 (đổi chủ hộ trước).
- 5b. Nhân khẩu đã có tài khoản: 409 HAS_ACCOUNT.
- 5c. Nhân khẩu đã có biến động ngoài bản ghi ban đầu: 409 HAS_HISTORY, gợi ý ghi biến động thay vì xóa.

**Quy tắc nghiệp vụ, ghi chú**

- Xóa là xóa mềm (deletedAt), chỉ dùng để sửa nhập nhầm.

#### UC10 – Ghi nhận biến động nhân khẩu

| Mục | Nội dung |
|------------|--------------------------------------------------|
| Mã, tên | UC10 – Ghi nhận biến động nhân khẩu |
| Tác nhân chính | Ban quản trị |
| Tác nhân phụ | Kế toán (chỉ xem lịch sử biến động) |
| User story | US-03 |
| Mô tả | BQT ghi các biến động: chuyển đến, chuyển đi, chuyển hộ, mất, tạm vắng, tạm trú, trở về; hệ thống lưu lịch sử. |
| Tiền điều kiện | Nhân khẩu tồn tại. |
| Hậu điều kiện | ResidentMovement được lưu; trạng thái cư trú và chủ hộ được cập nhật. |
| Sơ đồ liên quan | AD 9.10a, 9.10b · SD 10.10 |
| Trạng thái triển khai | Đã làm |

**Luồng sự kiện chính**

1. BQT mở chi tiết nhân khẩu, chọn loại biến động, nhập ngày hiệu lực và thông tin theo loại.
2. Frontend gọi POST /residents/{id}/movements.
3. Hệ thống kiểm tra loại hợp lệ, trường bắt buộc theo loại, trạng thái hiện tại được phép chuyển, ngày hợp lệ (không tương lai, không trước ngày sinh / biến động gần nhất).
4. Nếu người rời hộ (chuyển đi, mất, chuyển hộ) là chủ hộ và hộ còn nhân khẩu khác đang cư trú: BQT phải chọn chủ hộ mới (newHeadResidentId); hệ thống kiểm tra chủ hộ mới rồi chuyển vai trò chủ hộ. Nếu hộ không còn ai khác, hệ thống chỉ bỏ vai trò chủ hộ của người rời đi.
5. Hệ thống lưu biến động, cập nhật trạng thái cư trú, hộ (khi chuyển hộ).

**Luồng thay thế / ngoại lệ**

- 3a. Sai dữ liệu: 400.
- 3b. Nhân khẩu đã chuyển đi / mất mà ghi loại khác MOVE_IN: 422 RESIDENT_NOT_RESIDING.
- 3c. Chuyển trạng thái không cho phép: 422 INVALID_TRANSITION.
- 3d. Hộ đích không ACTIVE: 422 HOUSEHOLD_INACTIVE.
- 4a. Chưa chọn chủ hộ mới trong khi hộ còn ứng viên: 422 HEAD_REQUIRED kèm danh sách ứng viên (details.candidates); frontend hiển thị danh sách để BQT chọn rồi gửi lại.
- 4b. Chủ hộ mới không hợp lệ (không tồn tại, không thuộc hộ, không đang cư trú, đã là chủ hộ, trùng người rời đi): 422 INVALID_NEW_HEAD.

**Quy tắc nghiệp vụ, ghi chú**

- BIRTH chỉ ghi qua UC09 (thêm nhân khẩu).

#### UC11 – Tra cứu hộ gia đình, nhân khẩu

| Mục | Nội dung |
|------------|--------------------------------------------------|
| Mã, tên | UC11 – Tra cứu hộ gia đình, nhân khẩu |
| Tác nhân chính | Ban quản trị, Kế toán |
| Tác nhân phụ | — |
| User story | US-04 |
| Mô tả | Tìm nhanh theo họ tên (không dấu vẫn tìm được), mã hộ, số căn hộ. |
| Tiền điều kiện | Đăng nhập BQT / ACCOUNTANT. |
| Hậu điều kiện | Không thay đổi dữ liệu. |
| Sơ đồ liên quan | AD 9.11 · SD 10.11 |
| Trạng thái triển khai | Đã làm |

**Luồng sự kiện chính**

1. Người dùng gõ từ khóa ở /tim-kiem (≥ 2 ký tự).
2. Frontend gọi GET /search?keyword&type&limit.
3. Hệ thống tìm theo unaccent(họ tên), mã hộ, số căn hộ.
4. Hiển thị kết quả hộ và nhân khẩu, bấm để mở chi tiết.

**Luồng thay thế / ngoại lệ**

- 1a. Từ khóa < 2 ký tự: không gọi API.
- 2a. Tham số sai: 400.

**Quy tắc nghiệp vụ, ghi chú**

- Không tìm theo CCCD (khác mô tả cũ).

#### UC12 – Xem hộ của tôi

| Mục | Nội dung |
|------------|--------------------------------------------------|
| Mã, tên | UC12 – Xem hộ của tôi |
| Tác nhân chính | Cư dân |
| Tác nhân phụ | — |
| User story | US-05 |
| Mô tả | Cư dân xem thông tin hộ và các nhân khẩu trong hộ mình. |
| Tiền điều kiện | Tài khoản RESIDENT gắn nhân khẩu. |
| Hậu điều kiện | Không thay đổi dữ liệu. |
| Sơ đồ liên quan | — |
| Trạng thái triển khai | Đã làm |

**Luồng sự kiện chính**

1. Cư dân mở /ho-cua-toi.
2. Frontend gọi GET /me/household.
3. Hệ thống xác định hộ từ tài khoản và trả thông tin.

**Luồng thay thế / ngoại lệ**

- 3a. Tài khoản chưa gắn nhân khẩu: 422 RESIDENT_LINK_REQUIRED.

#### UC13 – Gửi, theo dõi, hủy đề nghị

| Mục | Nội dung |
|------------|--------------------------------------------------|
| Mã, tên | UC13 – Gửi, theo dõi, hủy đề nghị |
| Tác nhân chính | Cư dân |
| Tác nhân phụ | — |
| User story | US-05, US-06 |
| Mô tả | Cư dân gửi đề nghị cập nhật hồ sơ, khai báo tạm vắng, tạm trú; theo dõi và hủy khi còn chờ duyệt. |
| Tiền điều kiện | Hộ của cư dân ACTIVE. |
| Hậu điều kiện | Đề nghị PENDING được tạo hoặc chuyển CANCELLED. |
| Sơ đồ liên quan | AD 9.12, 9.14 · SD 10.12, 10.14 |
| Trạng thái triển khai | Đã làm |

**Luồng sự kiện chính**

1. Cư dân mở /de-nghi, chọn loại đề nghị (PROFILE_UPDATE, TEMPORARY_ABSENCE, TEMPORARY_RESIDENCE), nhập nội dung.
2. Frontend gọi POST /me/resident-requests.
3. Hệ thống kiểm tra nhân khẩu thuộc hộ, dữ liệu hợp lệ, có thay đổi, không trùng đề nghị đang chờ.
4. Hệ thống lưu đề nghị PENDING (lưu beforeValues).
5. Cư dân theo dõi ở /de-nghi/{id}; có thể hủy (POST .../cancel).

**Luồng thay thế / ngoại lệ**

- 3a. Nhân khẩu không thuộc hộ: 403 RESIDENT_NOT_IN_HOUSEHOLD.
- 3b. Không có thay đổi: 422 NO_CHANGES.
- 3c. Đã có đề nghị cùng loại đang chờ: 409 PENDING_REQUEST_EXISTS.
- 3d. CCCD trùng: 409 DUPLICATE.
- 5a. Hủy khi không còn PENDING: 409 REQUEST_NOT_PENDING.

#### UC14 – Duyệt, từ chối đề nghị

| Mục | Nội dung |
|------------|--------------------------------------------------|
| Mã, tên | UC14 – Duyệt, từ chối đề nghị |
| Tác nhân chính | Ban quản trị |
| Tác nhân phụ | — |
| User story | US-05, US-06 |
| Mô tả | BQT xem đề nghị của cư dân, duyệt (áp dụng thay đổi) hoặc từ chối kèm lý do. |
| Tiền điều kiện | Đề nghị PENDING. |
| Hậu điều kiện | Đề nghị APPROVED (dữ liệu được áp dụng) hoặc REJECTED. |
| Sơ đồ liên quan | AD 9.13, 9.14 · SD 10.13, 10.14 |
| Trạng thái triển khai | Đã làm |

**Luồng sự kiện chính**

1. BQT mở /duyet-de-nghi, chọn đề nghị.
2. BQT bấm Duyệt: POST /resident-requests/{id}/approve.
3. Hệ thống kiểm tra còn PENDING, hộ ACTIVE, dữ liệu chưa bị đổi so với lúc gửi.
4. Hệ thống áp dụng: cập nhật hồ sơ / ghi biến động tạm vắng / thêm nhân khẩu tạm trú.
5. Đề nghị chuyển APPROVED.

**Luồng thay thế / ngoại lệ**

- 3a. Không còn PENDING: 409 REQUEST_NOT_PENDING.
- 3b. Dữ liệu đã đổi: 409 REQUEST_OUTDATED.
- 2a. Từ chối: POST .../reject với lý do (1–500 ký tự), đề nghị chuyển REJECTED.

#### UC15 – Tra cứu xác thực cư trú

| Mục | Nội dung |
|------------|--------------------------------------------------|
| Mã, tên | UC15 – Tra cứu xác thực cư trú |
| Tác nhân chính | Cơ quan chức năng |
| Tác nhân phụ | — |
| User story | US-07 |
| Mô tả | Cán bộ được cấp quyền tra cứu thông tin cư trú ở chế độ chỉ xem. |
| Tiền điều kiện | Tài khoản AUTHORITY. |
| Hậu điều kiện | Không thay đổi dữ liệu cư trú; mỗi lượt tra cứu, xem chi tiết thành công ghi một dòng report_access_log. |
| Sơ đồ liên quan | AD 9.35 · SD 10.35 |
| Trạng thái triển khai | Đã làm |

**Luồng sự kiện chính**

1. Cán bộ mở /tra-cuu-cu-tru, chọn kiểu tra cứu (CCCD, mã hộ, số căn hộ, họ tên), nhập từ khóa.
2. Frontend gọi GET /authority/residence/verify.
3. Hệ thống kiểm tra từ khóa 2–100 ký tự, tìm, ghi nhật ký truy cập rồi trả kết quả tối thiểu.
4. Cán bộ mở chi tiết hộ / nhân khẩu (chỉ đọc): GET /authority/households/{id}, /authority/residents/{id}; mỗi lượt xem cũng được ghi nhật ký.

**Luồng thay thế / ngoại lệ**

- 3a. Từ khóa không hợp lệ: 400.
- 3b. Không có kết quả: thông báo không tìm thấy.

**Quy tắc nghiệp vụ, ghi chú**

- Nhật ký (AC4 của US-07, BL-01): report_access_log ghi người xem, thời điểm, mã AUTHORITY_RESIDENCE_VERIFY / AUTHORITY_HOUSEHOLD_DETAIL / AUTHORITY_RESIDENT_DETAIL, hành động VIEW, mức PERSONAL, tham số (từ khóa và kiểu tra cứu, hoặc mã hộ / nhân khẩu), số kết quả.
- Nhật ký được ghi trước khi trả dữ liệu; ghi lỗi thì yêu cầu thất bại. Yêu cầu bị từ chối (400, 403, 404) không phát sinh nhật ký.

### 3. Thu phí và công nợ

![Sơ đồ use case 3. Thu phí và công nợ](../02_UseCase/UC03_ThuPhi.png)

#### UC16 – Quản lý khoản thu

| Mục | Nội dung |
|------------|--------------------------------------------------|
| Mã, tên | UC16 – Quản lý khoản thu |
| Tác nhân chính | Kế toán, Ban quản trị |
| Tác nhân phụ | — |
| User story | US-12 |
| Mô tả | Tạo, sửa, ngừng / kích hoạt khoản thu bắt buộc hoặc tự nguyện. |
| Tiền điều kiện | Đăng nhập ACCOUNTANT / BQT. |
| Hậu điều kiện | Khoản thu được lưu. |
| Sơ đồ liên quan | AD 9.15 · SD 10.15 |
| Trạng thái triển khai | Đã làm |

**Luồng sự kiện chính**

1. Người dùng mở /khoan-thu, bấm Thêm.
2. Nhập mã, tên, loại (MANDATORY / VOLUNTARY), cách tính (PER_AREA / FIXED / MANUAL), đơn giá, chu kỳ (MONTHLY / ONE_TIME), hạn nộp (ngày 1–28).
3. Frontend gọi POST /fee-categories.
4. Hệ thống kiểm tra mã [A-Z0-9_]{2,30} chưa tồn tại, quy tắc theo loại.
5. Hệ thống lưu khoản thu.

**Luồng thay thế / ngoại lệ**

- 4a. Mã trùng: 409 DUPLICATE.
- 4b. Sai quy tắc: 400 VALIDATION_ERROR.
- *a. Sửa khi đã phát sinh công nợ mà đổi cách tính / chu kỳ: 409 HAS_TRANSACTIONS (gợi ý tạo khoản mới).
- *b. Ngừng / kích hoạt: PATCH /fee-categories/{id}/status.

**Quy tắc nghiệp vụ, ghi chú**

- MANDATORY: cách tính PER_AREA hoặc FIXED, 0 < đơn giá ≤ 1 tỷ. VOLUNTARY: MANUAL.
- Không xóa khoản thu.

#### UC17 – Tính thử phí cho một hộ

| Mục | Nội dung |
|------------|--------------------------------------------------|
| Mã, tên | UC17 – Tính thử phí cho một hộ |
| Tác nhân chính | Kế toán, Ban quản trị |
| Tác nhân phụ | — |
| User story | US-13 |
| Mô tả | Xem trước số tiền một khoản thu áp lên một hộ. |
| Tiền điều kiện | Hộ ACTIVE, khoản thu active. |
| Hậu điều kiện | Không thay đổi dữ liệu. |
| Sơ đồ liên quan | AD 9.16 · SD 10.16 |
| Trạng thái triển khai | Đã làm |

**Luồng sự kiện chính**

1. Người dùng chọn hộ và khoản thu.
2. Frontend gọi POST /fee-calculation/preview.
3. Hệ thống tính: PER_AREA = diện tích × đơn giá; FIXED = đơn giá.
4. Hiển thị công thức và số tiền.

**Luồng thay thế / ngoại lệ**

- 3a. Hộ INACTIVE: 422 HOUSEHOLD_INACTIVE.
- 3b. Khoản thu ngừng: 422 FEE_INACTIVE.
- 3c. Khoản tự nguyện / MANUAL: 422 FEE_NOT_BILLABLE.
- 3d. Căn hộ thiếu diện tích: 422 MISSING_AREA.

#### UC18 – Quản lý kỳ thu

| Mục | Nội dung |
|------------|--------------------------------------------------|
| Mã, tên | UC18 – Quản lý kỳ thu |
| Tác nhân chính | Kế toán, Ban quản trị |
| Tác nhân phụ | — |
| User story | US-14 |
| Mô tả | Tạo, sửa, xóa kỳ thu; BQT đóng sổ / mở lại kỳ. |
| Tiền điều kiện | Đăng nhập ACCOUNTANT / BQT. |
| Hậu điều kiện | Kỳ thu được lưu / đổi trạng thái. |
| Sơ đồ liên quan | AD 9.17, 9.19 · SD 10.17, 10.19 |
| Trạng thái triển khai | Đã làm |

**Luồng sự kiện chính**

1. Người dùng mở /ky-thu, bấm Tạo, nhập mã, tên, ngày bắt đầu, kết thúc.
2. Hệ thống kiểm tra ngày hợp lệ, mã không trùng, không chồng lấn kỳ khác.
3. Hệ thống lưu kỳ OPEN.
4. BQT đóng sổ: PATCH /billing-periods/{id}/status = CLOSED (kỳ phải đã lập danh sách); có thể mở lại.

**Luồng thay thế / ngoại lệ**

- 2a. Trùng mã: 409. Chồng lấn: 422 PERIOD_OVERLAP.
- *a. Sửa / xóa kỳ đã lập danh sách: 409 ALREADY_GENERATED.
- 4a. Đóng kỳ chưa lập danh sách: 422 PERIOD_NOT_GENERATED.

#### UC19 – Lập danh sách khoản phải thu

| Mục | Nội dung |
|------------|--------------------------------------------------|
| Mã, tên | UC19 – Lập danh sách khoản phải thu |
| Tác nhân chính | Kế toán, Ban quản trị |
| Tác nhân phụ | Bộ lập lịch |
| User story | US-14 |
| Mô tả | Sinh khoản phải thu cho các hộ ACTIVE theo các khoản thu bắt buộc; có thể chạy thử. Hằng tháng hệ thống tự làm việc này cho phí quản lý / dịch vụ. |
| Tiền điều kiện | Kỳ OPEN, chưa lập. |
| Hậu điều kiện | Receivable được tạo, kỳ ghi generatedAt / generatedBy. |
| Sơ đồ liên quan | AD 9.18, 9.37 · SD 10.18, 10.37 |
| Trạng thái triển khai | Đã làm |

**Luồng sự kiện chính**

1. Người dùng mở kỳ, bấm Lập danh sách: POST /billing-periods/{id}/generate?dryRun=true.
2. Hệ thống khóa kỳ, tính trước số khoản sẽ sinh, các hộ bị bỏ qua.
3. Người dùng xác nhận: POST .../generate.
4. Hệ thống ghi receivable và đánh dấu kỳ đã lập.

**Luồng thay thế / ngoại lệ**

- 2a. Kỳ CLOSED: 422 PERIOD_CLOSED. Đã lập: 409 ALREADY_GENERATED.
- 2b. Không có khoản thu active: 422 NO_ACTIVE_FEE. Không sinh được khoản nào: 422 NOTHING_TO_GENERATE.
- Luồng tự động: 00:00 ngày 1 hằng tháng, bộ lập lịch tạo kỳ PERIOD-yyyyMM (nếu chưa có), sinh receivable cho phí quản lý / dịch vụ chung cư và gửi thông báo thu phí một lần.

#### UC20 – Thu tiền mặt

| Mục | Nội dung |
|------------|--------------------------------------------------|
| Mã, tên | UC20 – Thu tiền mặt |
| Tác nhân chính | Kế toán, Ban quản trị |
| Tác nhân phụ | — |
| User story | US-15 |
| Mô tả | Ghi nhận tiền mặt nộp tại quầy cho một hoặc nhiều khoản phải thu của một hộ, lập phiếu thu và cập nhật công nợ. |
| Tiền điều kiện | Hộ ACTIVE; có khoản còn nợ; kỳ chưa CLOSED. |
| Hậu điều kiện | Receivable cập nhật paidAmount, trạng thái; PaymentReceipt CASH được tạo. |
| Sơ đồ liên quan | AD 9.21 · SD 10.21 |
| Trạng thái triển khai | Đã làm |

**Luồng sự kiện chính**

1. Kế toán mở /thu-tien, chọn hộ, hệ thống hiển thị các khoản còn nợ.
2. Kế toán chọn khoản, nhập số tiền, ngày thu, người nộp.
3. Frontend gọi POST /payments/cash kèm expectedVersion từng khoản.
4. Hệ thống khóa các khoản theo id tăng dần, kiểm tra từng khoản.
5. Hệ thống cập nhật khoản, tạo phiếu thu.
6. Chuyển tới /phieu-thu/{id}.

**Luồng thay thế / ngoại lệ**

- 3a. Ngày thu ở tương lai hoặc trùng khoản: 400.
- 4a. Hộ INACTIVE: 422.
- 4b. Dữ liệu đã bị người khác đổi: 409 VERSION_CONFLICT.
- 4c. Khoản đã thu đủ: 409 RECEIVABLE_ALREADY_PAID.
- 4d. Số tiền ≤ 0 hoặc lớn hơn còn nợ: 422 INVALID_PAYMENT_AMOUNT.
- 4e. Kỳ đã đóng: 422 PERIOD_CLOSED.

**Quy tắc nghiệp vụ, ghi chú**

- Số tiền làm tròn HALF_UP về đồng.
- Mọi lỗi làm rollback cả phiếu thu.

#### UC21 – Xem phiếu thu

| Mục | Nội dung |
|------------|--------------------------------------------------|
| Mã, tên | UC21 – Xem phiếu thu |
| Tác nhân chính | Kế toán, Ban quản trị |
| Tác nhân phụ | — |
| User story | US-15 |
| Mô tả | Xem danh sách và chi tiết phiếu thu, in / xuất. |
| Tiền điều kiện | Đăng nhập. |
| Hậu điều kiện | Không thay đổi dữ liệu. |
| Sơ đồ liên quan | — |
| Trạng thái triển khai | Đã làm |

**Luồng sự kiện chính**

1. Mở /phieu-thu, lọc theo kỳ, hộ, ngày.
2. GET /payments/receipts, chọn một phiếu: GET /payments/receipts/{id}.
3. Hiển thị chi tiết, in.

**Luồng thay thế / ngoại lệ**

- Không có.

#### UC22 – Theo dõi công nợ

| Mục | Nội dung |
|------------|--------------------------------------------------|
| Mã, tên | UC22 – Theo dõi công nợ |
| Tác nhân chính | Kế toán, Ban quản trị |
| Tác nhân phụ | — |
| User story | US-16 |
| Mô tả | Theo dõi hộ đã nộp đủ, một phần, chưa nộp, quá hạn trong kỳ. |
| Tiền điều kiện | Kỳ đã lập danh sách. |
| Hậu điều kiện | Không thay đổi dữ liệu. |
| Sơ đồ liên quan | AD 9.22 · SD 10.22 |
| Trạng thái triển khai | Đã làm |

**Luồng sự kiện chính**

1. Mở /cong-no, chọn kỳ.
2. Hệ thống trả tổng quan và danh sách hộ kèm trạng thái.
3. Lọc, tìm, mở chi tiết hộ; có thể chuyển sang thu tiền (UC20).

**Luồng thay thế / ngoại lệ**

- 2a. Kỳ chưa lập danh sách: 422 PERIOD_NOT_GENERATED.

#### UC23 – Xem công nợ của hộ

| Mục | Nội dung |
|------------|--------------------------------------------------|
| Mã, tên | UC23 – Xem công nợ của hộ |
| Tác nhân chính | Cư dân |
| Tác nhân phụ | — |
| User story | US-17 |
| Mô tả | Cư dân xem các khoản phải nộp, đã nộp và lịch sử phiếu thu của hộ mình. |
| Tiền điều kiện | Tài khoản RESIDENT gắn nhân khẩu. |
| Hậu điều kiện | Không thay đổi dữ liệu. |
| Sơ đồ liên quan | AD 9.23 · SD 10.23 |
| Trạng thái triển khai | Đã làm |

**Luồng sự kiện chính**

1. Mở /cong-no-cua-toi.
2. Hệ thống xác định hộ từ tài khoản, trả tổng còn nợ, khoản theo kỳ, phiếu thu.
3. Cư dân mở chi tiết phiếu thu.

**Luồng thay thế / ngoại lệ**

- 2a. Chưa gắn nhân khẩu: 422 RESIDENT_LINK_REQUIRED.
- 3a. Phiếu thu của hộ khác: 403 FORBIDDEN. Phiếu thu không tồn tại: 404.

**Quy tắc nghiệp vụ, ghi chú**

- Hộ luôn lấy từ tài khoản, không nhận householdId từ client.

#### UC24 – Cấu hình tài khoản nhận tiền

| Mục | Nội dung |
|------------|--------------------------------------------------|
| Mã, tên | UC24 – Cấu hình tài khoản nhận tiền |
| Tác nhân chính | Ban quản trị |
| Tác nhân phụ | Kế toán (xem) |
| User story | US-21 |
| Mô tả | BQT khai báo ngân hàng, số tài khoản, chủ tài khoản, ảnh QR tĩnh, mẫu nội dung chuyển khoản. |
| Tiền điều kiện | Đăng nhập BQT. |
| Hậu điều kiện | Cấu hình active mới nhất được lưu. |
| Sơ đồ liên quan | AD 9.24 |
| Trạng thái triển khai | Đã làm |

**Luồng sự kiện chính**

1. Mở /tai-khoan-ngan-hang, xem cấu hình hiện tại.
2. Sửa thông tin, bấm Lưu: PUT /payment-settings/bank-transfer.
3. Hệ thống kiểm tra và lưu.

**Luồng thay thế / ngoại lệ**

- 2a. Sai dữ liệu: 400.

#### UC25 – Xem thông tin chuyển khoản, QR

| Mục | Nội dung |
|------------|--------------------------------------------------|
| Mã, tên | UC25 – Xem thông tin chuyển khoản, QR |
| Tác nhân chính | Cư dân |
| Tác nhân phụ | — |
| User story | US-21 |
| Mô tả | Cư dân xem số tiền cần nộp, tài khoản ngân hàng, QR và nội dung chuyển khoản của hộ mình. |
| Tiền điều kiện | Tài khoản RESIDENT. |
| Hậu điều kiện | Không thay đổi dữ liệu. |
| Sơ đồ liên quan | AD 9.24 · SD 10.24 |
| Trạng thái triển khai | Đã làm |

**Luồng sự kiện chính**

1. Mở /chuyen-khoan, chọn kỳ.
2. GET /me/payment-info.
3. Hệ thống tính số còn nợ, lấy cấu hình, sinh nội dung chuyển khoản từ mẫu.
4. Hiển thị QR, nút sao chép.

**Luồng thay thế / ngoại lệ**

- 2a. Truyền householdId của hộ khác: 403.
- 3a. Không còn nợ: báo đã thanh toán đủ.
- 3b. Chưa cấu hình tài khoản: 404.

**Quy tắc nghiệp vụ, ghi chú**

- Xác nhận chuyển khoản (US-22) chưa làm; kế toán vẫn ghi nhận bằng phiếu thu.

### 4. Đóng góp và thu hộ

![Sơ đồ use case 4. Đóng góp và thu hộ](../02_UseCase/UC04_DongGop_ThuHo.png)

#### UC26 – Quản lý đợt vận động

| Mục | Nội dung |
|------------|--------------------------------------------------|
| Mã, tên | UC26 – Quản lý đợt vận động |
| Tác nhân chính | Ban quản trị |
| Tác nhân phụ | Kế toán, Cư dân (xem) |
| User story | US-18 |
| Mô tả | BQT tạo, sửa, đóng / mở đợt vận động đóng góp. |
| Tiền điều kiện | Đăng nhập BQT. |
| Hậu điều kiện | Đợt vận động được lưu. |
| Sơ đồ liên quan | AD 9.25 |
| Trạng thái triển khai | Đã làm |

**Luồng sự kiện chính**

1. Mở /van-dong, bấm Tạo, nhập mã, tên, mô tả, ngày bắt đầu, kết thúc.
2. POST /donation-campaigns.
3. Hệ thống kiểm tra mã chưa tồn tại, lưu đợt OPEN.
4. Sửa: PUT; đóng / mở: PATCH .../status.

**Luồng thay thế / ngoại lệ**

- 3a. Trùng mã: 409.

#### UC27 – Ghi nhận đóng góp

| Mục | Nội dung |
|------------|--------------------------------------------------|
| Mã, tên | UC27 – Ghi nhận đóng góp |
| Tác nhân chính | Kế toán, Ban quản trị |
| Tác nhân phụ | — |
| User story | US-18 |
| Mô tả | Ghi từng khoản đóng góp của hộ / cá nhân cho một đợt. |
| Tiền điều kiện | Đợt OPEN và chưa quá ngày kết thúc. |
| Hậu điều kiện | DonationRecord được lưu. |
| Sơ đồ liên quan | AD 9.25 · SD 10.25 |
| Trạng thái triển khai | Đã làm |

**Luồng sự kiện chính**

1. Mở chi tiết đợt, bấm Ghi nhận.
2. Nhập người góp, hộ / nhân khẩu (tùy chọn), số tiền, ngày.
3. POST /donation-campaigns/{id}/donations.
4. Hệ thống kiểm tra và lưu.

**Luồng thay thế / ngoại lệ**

- 4a. Ngày ở tương lai: 400.
- 4b. Đợt đã đóng / quá hạn: 422 CAMPAIGN_CLOSED.
- 4c. Nhân khẩu không thuộc hộ: 400.
- 4d. Số tiền ≤ 0: 400.

#### UC28 – Xem đóng góp của hộ

| Mục | Nội dung |
|------------|--------------------------------------------------|
| Mã, tên | UC28 – Xem đóng góp của hộ |
| Tác nhân chính | Cư dân |
| Tác nhân phụ | — |
| User story | US-18 |
| Mô tả | Cư dân xem các đợt vận động và khoản đã đóng góp của hộ mình. |
| Tiền điều kiện | Tài khoản RESIDENT. |
| Hậu điều kiện | Không thay đổi dữ liệu. |
| Sơ đồ liên quan | — |
| Trạng thái triển khai | Đã làm |

**Luồng sự kiện chính**

1. Mở trang tài chính của tôi, phần Đóng góp.
2. GET /me/donations, GET /donation-campaigns.
3. Hiển thị danh sách.

**Luồng thay thế / ngoại lệ**

- Không có.

#### UC29 – Cấu hình đơn giá thu hộ

| Mục | Nội dung |
|------------|--------------------------------------------------|
| Mã, tên | UC29 – Cấu hình đơn giá thu hộ |
| Tác nhân chính | Ban quản trị |
| Tác nhân phụ | Kế toán (xem) |
| User story | US-29 |
| Mô tả | BQT cấu hình cách nhập và đơn giá (cố định hoặc bậc thang) cho điện, nước, internet, gửi xe. Đơn giá gửi xe theo loại xe cũng là mức phí tháng hiển thị ở đăng ký gửi xe (UC44, UC45) và là đơn giá dùng khi lập phí gửi xe từ các xe đang gửi (UC45). |
| Tiền điều kiện | Đăng nhập BQT. |
| Hậu điều kiện | utility_rate và utility_rate_tier được lưu. |
| Sơ đồ liên quan | AD 9.27 |
| Trạng thái triển khai | Đã làm |

**Luồng sự kiện chính**

1. Mở phần đơn giá trong /thu-ho.
2. Chọn dịch vụ, cách nhập (FIXED_AMOUNT / METER_READING / QUANTITY), mô hình giá (FLAT / TIERED), đơn giá hoặc các bậc.
3. PUT /utility-rates/{serviceType}.
4. Hệ thống kiểm tra bậc liên tục, giá không âm, danh mục phí chưa dùng cho dịch vụ thu hộ khác, lưu.

**Luồng thay thế / ngoại lệ**

- 4a. Sai cấu hình: 400 kèm lỗi.
- 4b. Danh mục phí đã gắn cho dịch vụ thu hộ khác: 400 VALIDATION_ERROR ở trường feeCategoryId (“Danh mục này đã dùng cho dịch vụ thu hộ khác, hãy chọn danh mục riêng cho từng dịch vụ”). Mỗi dịch vụ, kể cả từng loại xe gửi, phải có danh mục phí riêng vì khoản phải thu là duy nhất theo hộ, danh mục phí, kỳ (bản sửa sau commit b638120; cấu hình đã lưu trước đó không tự chuyển đổi).

#### UC30 – Nhập khoản thu hộ

| Mục | Nội dung |
|------------|--------------------------------------------------|
| Mã, tên | UC30 – Nhập khoản thu hộ |
| Tác nhân chính | Kế toán, Ban quản trị |
| Tác nhân phụ | — |
| User story | US-29 |
| Mô tả | Nhập chỉ số / số lượng / số tiền điện, nước, internet, gửi xe theo kỳ (nhập tay hoặc Excel), sinh khoản phải thu tương ứng. |
| Tiền điều kiện | Kỳ OPEN; đơn giá đã cấu hình. |
| Hậu điều kiện | UtilityCharge và Receivable liên kết được tạo / cập nhật. |
| Sơ đồ liên quan | AD 9.27 · SD 10.27 |
| Trạng thái triển khai | Đã làm |

**Luồng sự kiện chính**

1. Mở /thu-ho, chọn kỳ và dịch vụ.
2. Nhập tay (PUT .../utility-charges, ≤ 500 dòng) hoặc tải file mẫu và nhập Excel (POST .../import, có chạy thử dryRun).
3. Hệ thống kiểm tra từng dòng, tính tiền theo đơn giá.
4. Lưu và hiển thị tổng hợp.

**Luồng thay thế / ngoại lệ**

- 1a. Kỳ đóng / chưa mở: 422 PERIOD_CLOSED / PERIOD_NOT_OPEN.
- 1b. Chưa có đơn giá: 422 UTILITY_RATE_NOT_CONFIGURED.
- 2a. File không phải .xlsx, > 5 MB, thiếu cột: 400.
- 2b. Dịch vụ gửi xe: thay cho nhập tay, bấm “Lấy từ đăng ký gửi xe” để lập khoản thu hộ từ các xe ACTIVE của từng hộ (UC45 bước 6, 7; US-28).
- 3a. Hộ INACTIVE: 422. Version lệch: 409. Khoản đã thu tiền: 409 UTILITY_CHARGE_LOCKED.

#### UC44 – Đăng ký gửi xe, xem phương tiện của hộ

| Mục | Nội dung |
|------------|--------------------------------------------------|
| Mã, tên | UC44 – Đăng ký gửi xe, xem phương tiện của hộ |
| Tác nhân chính | Cư dân |
| Tác nhân phụ | — |
| User story | US-30 |
| Mô tả | Cư dân xem phương tiện, chỗ để xe, mức phí gửi xe của hộ mình; đăng ký gửi xe mới; hủy đăng ký hoặc ngừng gửi xe. |
| Tiền điều kiện | Tài khoản RESIDENT gắn với nhân khẩu thuộc một hộ. |
| Hậu điều kiện | Vehicle PENDING được tạo (chờ duyệt ở UC45), hoặc chuyển CANCELLED khi cư dân hủy / ngừng gửi. |
| Sơ đồ liên quan | AD 9.39 · SD 10.40 |
| Trạng thái triển khai | Đã làm |

**Luồng sự kiện chính**

1. Mở /gui-xe: GET /me/vehicles trả danh sách xe của hộ (loại xe, biển số, chỗ để xe, trạng thái, phí tháng), biểu phí theo loại xe và tổng phí tháng của hộ.
2. Bấm đăng ký, chọn loại xe (MOTORBIKE / CAR / BICYCLE), nhập biển số (bắt buộc trừ xe đạp), nhãn hiệu, màu, ghi chú.
3. POST /me/vehicles.
4. Hệ thống chuẩn hóa biển số (in hoa, bỏ khoảng trắng), kiểm tra, lưu đăng ký ở trạng thái PENDING chờ BQT / Kế toán duyệt.
5. Khi cần, cư dân hủy đăng ký đang chờ duyệt hoặc ngừng gửi xe đang hoạt động (có hỏi xác nhận): POST /me/vehicles/{id}/cancel. Hệ thống chuyển CANCELLED và trả chỗ để xe, giữ nguyên người duyệt, thời điểm duyệt và ghi chú duyệt trước đó.

**Luồng thay thế / ngoại lệ**

- 1a. Tài khoản chưa gắn nhân khẩu / hộ: 422 RESIDENT_LINK_REQUIRED.
- 4a. Thiếu loại xe; thiếu biển số (xe máy, ô tô); biển số không phải 4–20 ký tự chữ, số, dấu chấm, gạch nối: 400 VALIDATION_ERROR.
- 4b. Biển số đang có đăng ký PENDING hoặc ACTIVE (của bất kỳ hộ nào): 409 DUPLICATE.
- 5a. Phương tiện của hộ khác: 403 FORBIDDEN. Phương tiện đã REJECTED / CANCELLED: 422 INVALID_STATUS_TRANSITION.

**Quy tắc nghiệp vụ, ghi chú**

- Cư dân chỉ thấy phương tiện của hộ mình: hộ lấy từ tài khoản đăng nhập, không truyền từ client.
- Phí tháng của một xe = đơn giá gửi xe đang bật của loại xe đó ở cấu hình thu hộ (PARKING_MOTORBIKE / PARKING_CAR / PARKING_BICYCLE, UC29) cộng VAT; loại xe chưa cấu hình thì không có mức phí.
- Tổng phí tháng của hộ chỉ cộng các xe ACTIVE; xe PENDING chưa được tính.
- Biển số của đăng ký đã CANCELLED / REJECTED được đăng ký lại.
- Phí gửi xe của các xe ACTIVE được đưa vào kỳ thu khi lập phí gửi xe ở UC45 (US-28); xe PENDING chưa bị tính phí. Cư dân tự hủy / ngừng gửi thì không gửi thông báo.

#### UC45 – Duyệt, quản lý đăng ký gửi xe

| Mục | Nội dung |
|------------|--------------------------------------------------|
| Mã, tên | UC45 – Duyệt, quản lý đăng ký gửi xe |
| Tác nhân chính | Ban quản trị, Kế toán |
| Tác nhân phụ | Bộ lập lịch (lập phí gửi xe đầu tháng) |
| User story | US-28, US-30 |
| Mô tả | BQT / Kế toán xem phương tiện đăng ký gửi của các hộ, duyệt và xếp chỗ để xe, đổi chỗ để xe, từ chối hoặc ngừng gửi xe; lập khoản thu hộ gửi xe của kỳ từ các xe đang gửi. |
| Tiền điều kiện | Đăng nhập BQT / ACCOUNTANT. Lập phí gửi xe: kỳ thu OPEN, loại xe có đơn giá gửi xe đang bật (UC29). |
| Hậu điều kiện | Trạng thái, chỗ để xe, người duyệt và thời điểm duyệt được lưu; hộ nhận thông báo. Khi lập phí gửi xe: UtilityCharge gửi xe và Receivable liên kết của kỳ được tạo / cập nhật. |
| Sơ đồ liên quan | AD 9.39, 9.37 · SD 10.40, 10.37 |
| Trạng thái triển khai | Đã làm |

**Luồng sự kiện chính**

1. Mở /quan-ly-gui-xe, lọc theo trạng thái, loại xe, từ khóa (biển số, mã hộ, số căn hộ, chỗ để xe, nhãn hiệu): GET /vehicles.
2. Duyệt đăng ký PENDING, nhập chỗ để xe (không bắt buộc): PATCH /vehicles/{id}/status với status = ACTIVE, parkingSlot.
3. Hoặc từ chối đăng ký (REJECTED, bắt buộc lý do), ngừng gửi một xe đang ACTIVE (CANCELLED): PATCH /vehicles/{id}/status.
4. Hệ thống lưu trạng thái, chỗ để xe, lý do, người duyệt, thời điểm và gửi thông báo trong ứng dụng cho hộ.
5. Đổi chỗ để xe của một xe đang ACTIVE (nút “Đổi chỗ để xe”): PATCH /vehicles/{id}/status với status = ACTIVE và parkingSlot mới (để trống là bỏ xếp chỗ). Hệ thống chỉ đổi chỗ để xe, giữ nguyên người duyệt và thời điểm duyệt, gửi thông báo “Đổi chỗ để xe” cho hộ.
6. Lập phí gửi xe của kỳ: ở /thu-ho chọn kỳ và một dịch vụ gửi xe, bấm “Lấy từ đăng ký gửi xe”: POST /billing-periods/{id}/utility-charges/parking/generate.
7. Với mỗi loại xe có đơn giá gửi xe đang bật và nhập theo số lượng (QUANTITY), hệ thống đếm số xe ACTIVE của từng hộ đang hoạt động, lưu khoản thu hộ của kỳ (số lượng = số xe, ghi chú “Tự động từ danh sách xe đăng ký gửi”) và khoản phải thu tương ứng theo cùng cách tính tiền với nhập tay ở UC30; trả số khoản thêm mới, cập nhật, giữ nguyên, bỏ qua và tổng tiền.
8. Tác vụ đầu tháng (AD 9.37) tự chạy bước 7 cho kỳ vừa lập danh sách phải thu, ngay sau khi lập và trước khi gửi thông báo thu phí (cùng transaction), dùng tài khoản BQT (không có thì Kế toán) đang hoạt động làm người thực hiện; số tiền trong thông báo thu phí đã gồm phí gửi xe.

**Luồng thay thế / ngoại lệ**

- 1a. Cư dân, cơ quan chức năng gọi /vehicles: 403 FORBIDDEN.
- 2a. Chỗ để xe đã xếp cho một xe ACTIVE khác (không phân biệt hoa thường), kể cả khi đổi chỗ ở bước 5: 409 DUPLICATE.
- 3a. Từ chối thiếu lý do: 400 VALIDATION_ERROR.
- 3b. Chuyển trạng thái không hợp lệ (ví dụ ACTIVE về PENDING): 422 INVALID_STATUS_TRANSITION.
- 3c. Phương tiện không tồn tại: 404 NOT_FOUND.
- 6a. Cư dân, cơ quan chức năng gọi: 403 FORBIDDEN. Kỳ thu không tồn tại: 404 NOT_FOUND. Kỳ đã đóng / chưa mở: 422 PERIOD_CLOSED / PERIOD_NOT_OPEN.
- 7a. Loại xe chưa có đơn giá đang bật hoặc không nhập theo số lượng: bỏ qua loại xe đó, trả trong skippedServiceTypes, không báo lỗi.
- 7b. Hộ đã có khoản thu hộ gửi xe trong kỳ đúng số xe: giữ nguyên (unchangedCount). Khoản khác số xe nhưng đã có tiền nộp: không sửa (skippedPaidCount).
- 8a. Tác vụ đầu tháng không lập được khoản phải thu nào trong lượt chạy (kể cả khi kỳ đã lập danh sách từ trước): không lập phí gửi xe; BQT / Kế toán dùng bước 6.
- 8b. Tác vụ đầu tháng lập phí gửi xe cho một hộ gặp lỗi nghiệp vụ (ví dụ khoản phải thu đã có tiền nộp): bỏ qua hộ đó, ghi log và đếm vào failedCount; kỳ thu vừa lập và các hộ khác không bị ảnh hưởng. Ở bước 6 (bấm nút) thì lỗi được trả về và không khoản nào được lưu.

**Quy tắc nghiệp vụ, ghi chú**

- PENDING → ACTIVE / REJECTED / CANCELLED; ACTIVE → CANCELLED; REJECTED và CANCELLED là trạng thái kết thúc. Gửi ACTIVE cho xe đang ACTIVE là đổi chỗ để xe, không phải duyệt lại.
- Xe không còn ACTIVE thì trả chỗ để xe (parking_slot để trống).
- Mỗi chỗ để xe chỉ xếp cho một xe ACTIVE: service kiểm tra trước khi lưu; trên PostgreSQL có thêm chỉ mục duy nhất uq_vehicle_slot_active chặn hai người duyệt cùng lúc (chỉ mục không tạo trên H2 dùng cho test nên nhánh này chưa được kiểm chứng).
- Lập phí gửi xe chạy lại nhiều lần cho cùng một kỳ không sinh trùng; xe PENDING, hộ ngừng hoạt động không bị tính.
- BQT / Kế toán không đăng ký xe thay hộ; đăng ký do cư dân gửi ở UC44.
- US-28, US-30 chỉ nêu Ban quản trị; mã nguồn cho cả Kế toán duyệt và lập phí gửi xe (quyết định của product owner).
- Hạn chế: tác vụ đầu tháng chỉ lập phí gửi xe khi chính lượt chạy đó lập danh sách phải thu; hộ không còn xe đang gửi thì khoản thu hộ gửi xe đã lập trong kỳ không tự xóa (xóa tay ở UC30); US-28 chưa có acceptance criteria.

### 5. Thông báo và góp ý

![Sơ đồ use case 5. Thông báo và góp ý](../02_UseCase/UC05_ThongBao_GopY.png)

#### UC31 – Gửi thông báo thu phí

| Mục | Nội dung |
|------------|--------------------------------------------------|
| Mã, tên | UC31 – Gửi thông báo thu phí |
| Tác nhân chính | Kế toán, Ban quản trị |
| Tác nhân phụ | Bộ lập lịch |
| User story | US-24 |
| Mô tả | Gửi thông báo số tiền phải nộp của kỳ cho từng hộ còn phải nộp. |
| Tiền điều kiện | Kỳ đã lập danh sách. |
| Hậu điều kiện | Batch FEE_NOTICE và các delivery được tạo. |
| Sơ đồ liên quan | AD 9.28 · SD 10.28 |
| Trạng thái triển khai | Đã làm |

**Luồng sự kiện chính**

1. Mở kỳ thu, bấm Gửi thông báo thu phí.
2. POST /billing-periods/{id}/notifications/fee-notices.
3. Hệ thống khóa kỳ, chọn hộ ACTIVE còn phải nộp, tạo batch và gửi từng hộ.
4. Hiển thị số đã gửi / lỗi / bỏ qua.

**Luồng thay thế / ngoại lệ**

- 3a. Kỳ chưa lập: 422 PERIOD_NOT_GENERATED.
- 3b. Đã gửi cho kỳ này: 409 ALREADY_NOTIFIED.
- 3c. Không có hộ: 422 NO_TARGET_HOUSEHOLDS.
- 3d. Hộ không có kênh liên lạc: delivery SKIPPED; lỗi kênh: FAILED.

**Quy tắc nghiệp vụ, ghi chú**

- Mỗi kỳ chỉ gửi thông báo thu phí một lần; gửi lại phần lỗi qua UC34.

#### UC32 – Nhắc nợ

| Mục | Nội dung |
|------------|--------------------------------------------------|
| Mã, tên | UC32 – Nhắc nợ |
| Tác nhân chính | Kế toán, Ban quản trị |
| Tác nhân phụ | — |
| User story | US-25 |
| Mô tả | Gửi nhắc nợ cho các hộ còn nợ (mặc định chỉ hộ quá hạn). |
| Tiền điều kiện | Kỳ đã lập danh sách. |
| Hậu điều kiện | Batch DEBT_REMINDER được tạo. |
| Sơ đồ liên quan | AD 9.29 · SD 10.29 |
| Trạng thái triển khai | Đã làm |

**Luồng sự kiện chính**

1. Mở kỳ thu, bấm Nhắc nợ, chọn chỉ quá hạn hay tất cả hộ còn nợ.
2. POST .../debt-reminders.
3. Hệ thống lọc hộ và gửi.
4. Hiển thị kết quả.

**Luồng thay thế / ngoại lệ**

- 3a. Không có hộ phù hợp: 422 NO_OVERDUE_HOUSEHOLDS.

#### UC33 – Gửi thông báo chung

| Mục | Nội dung |
|------------|--------------------------------------------------|
| Mã, tên | UC33 – Gửi thông báo chung |
| Tác nhân chính | Ban quản trị |
| Tác nhân phụ | — |
| User story | US-26 |
| Mô tả | Gửi thông báo bảo trì, điện nước, an ninh, thông tin chung tới một hộ, nhóm hộ, theo tầng hoặc toàn bộ. |
| Tiền điều kiện | Đăng nhập BQT. |
| Hậu điều kiện | Một NotificationBatch được tạo với targetType theo yêu cầu (SINGLE_HOUSEHOLD / HOUSEHOLD_GROUP / BY_FLOOR / ALL_HOUSEHOLDS). |
| Sơ đồ liên quan | AD 9.30 · SD 10.30 |
| Trạng thái triển khai | Đã làm |

**Luồng sự kiện chính**

1. Mở /thong-bao-da-gui, bấm Soạn thông báo.
2. Nhập tiêu đề, nội dung, loại, đối tượng.
3. POST /notifications/broadcast.
4. Hệ thống xác định hộ nhận, độ ưu tiên, gửi.
5. Chuyển tới chi tiết đợt gửi.

**Luồng thay thế / ngoại lệ**

- 3a. Loại FEE_NOTICE / DEBT_REMINDER hoặc thiếu tham số đối tượng: 400.
- 4a. Hộ chọn INACTIVE: 422. Không có hộ nhận: 422 NO_TARGET_HOUSEHOLDS.

**Quy tắc nghiệp vụ, ghi chú**

- Loại khác GENERAL được đặt IMPORTANT.

#### UC34 – Theo dõi đợt gửi, gửi lại

| Mục | Nội dung |
|------------|--------------------------------------------------|
| Mã, tên | UC34 – Theo dõi đợt gửi, gửi lại |
| Tác nhân chính | Kế toán, Ban quản trị |
| Tác nhân phụ | — |
| User story | US-24, US-25, US-26 |
| Mô tả | Xem danh sách đợt gửi, chi tiết từng hộ, gửi lại các delivery lỗi. |
| Tiền điều kiện | Có batch. |
| Hậu điều kiện | Delivery FAILED được gửi lại. |
| Sơ đồ liên quan | AD 9.29 · SD 10.29 |
| Trạng thái triển khai | Đã làm |

**Luồng sự kiện chính**

1. Mở /thong-bao-da-gui, chọn một đợt.
2. GET /notifications/batches/{id} và .../deliveries.
3. Bấm Gửi lại: POST .../retry.
4. Hệ thống gửi lại delivery FAILED, cập nhật trạng thái batch.

**Luồng thay thế / ngoại lệ**

- 3a. Không còn delivery lỗi: 422.

#### UC35 – Xem thông báo

| Mục | Nội dung |
|------------|--------------------------------------------------|
| Mã, tên | UC35 – Xem thông báo |
| Tác nhân chính | Cư dân |
| Tác nhân phụ | — |
| User story | US-27 |
| Mô tả | Cư dân xem thông báo gửi tới hộ mình, lọc quan trọng / chưa đọc, đánh dấu đã đọc. |
| Tiền điều kiện | Tài khoản RESIDENT. |
| Hậu điều kiện | readAt được ghi khi mở. |
| Sơ đồ liên quan | AD 9.31 · SD 10.31 |
| Trạng thái triển khai | Đã làm |

**Luồng sự kiện chính**

1. Mở /thong-bao.
2. GET /me/notifications (chỉ delivery SENT của hộ).
3. Mở một thông báo, hệ thống đánh dấu đã đọc.
4. Có thể đánh dấu tất cả đã đọc.

**Luồng thay thế / ngoại lệ**

- 3a. Thông báo của hộ khác: 403 FORBIDDEN. Thông báo không tồn tại hoặc chưa gửi thành công tới hộ (delivery FAILED / SKIPPED): 404.

#### UC36 – Gửi, theo dõi góp ý

| Mục | Nội dung |
|------------|--------------------------------------------------|
| Mã, tên | UC36 – Gửi, theo dõi góp ý |
| Tác nhân chính | Cư dân |
| Tác nhân phụ | — |
| User story | US-33 |
| Mô tả | Cư dân gửi góp ý, khiếu nại, đánh giá dịch vụ và theo dõi phản hồi. |
| Tiền điều kiện | Tài khoản RESIDENT. |
| Hậu điều kiện | Feedback NEW được tạo. |
| Sơ đồ liên quan | AD 9.32 · SD 10.32 |
| Trạng thái triển khai | Một phần |

**Luồng sự kiện chính**

1. Mở /gop-y, bấm Gửi góp ý, chọn loại (SUGGESTION / COMPLAINT / SERVICE_RATING), danh mục dịch vụ, nhập nội dung (điểm 1–5 nếu đánh giá).
2. POST /me/feedbacks.
3. Hệ thống kiểm tra, giới hạn 10 góp ý / ngày, lưu NEW.
4. Cư dân theo dõi ở /gop-y/{id}: trạng thái và phản hồi công khai.

**Luồng thay thế / ngoại lệ**

- 3a. Dữ liệu sai: 400.
- 3b. Quá 10 góp ý trong ngày: 429 FEEDBACK_LIMIT_EXCEEDED.

**Quy tắc nghiệp vụ, ghi chú**

- Nội dung góp ý không sửa được sau khi gửi (trigger trg_feedback_immutable).
- Khoảng trống: BQT / kế toán chưa tự gửi góp ý được (bị chặn ở SecurityConfig); chưa đính kèm ảnh.

#### UC37 – Xử lý góp ý

| Mục | Nội dung |
|------------|--------------------------------------------------|
| Mã, tên | UC37 – Xử lý góp ý |
| Tác nhân chính | Ban quản trị |
| Tác nhân phụ | — |
| User story | US-33 |
| Mô tả | BQT xem, phản hồi (công khai / nội bộ), đổi trạng thái góp ý, xem thống kê. |
| Tiền điều kiện | Đăng nhập BQT. |
| Hậu điều kiện | FeedbackResponse / trạng thái mới được lưu; người gửi nhận thông báo. |
| Sơ đồ liên quan | AD 9.33 · SD 10.33 |
| Trạng thái triển khai | Đã làm |

**Luồng sự kiện chính**

1. Mở /quan-ly-gop-y, lọc (≤ 366 ngày).
2. Mở chi tiết, nhập phản hồi: POST /feedbacks/{id}/responses.
3. Đổi trạng thái: PATCH /feedbacks/{id}/status.
4. Hệ thống thông báo cho người gửi.

**Luồng thay thế / ngoại lệ**

- 3a. Chuyển trạng thái không hợp lệ: 422 INVALID_STATUS_TRANSITION.
- 3b. Từ chối thiếu lý do: 400.

**Quy tắc nghiệp vụ, ghi chú**

- NEW → IN_PROGRESS / RESOLVED / REJECTED; IN_PROGRESS → RESOLVED / REJECTED; RESOLVED / REJECTED → IN_PROGRESS.

#### UC42 – Gửi, theo dõi yêu cầu sửa chữa

| Mục | Nội dung |
|------------|--------------------------------------------------|
| Mã, tên | UC42 – Gửi, theo dõi yêu cầu sửa chữa |
| Tác nhân chính | Cư dân |
| Tác nhân phụ | — |
| User story | US-31 |
| Mô tả | Cư dân gửi yêu cầu sửa chữa (phản ánh sự cố kỹ thuật) kèm ảnh sự cố và theo dõi trạng thái, lịch sử xử lý các yêu cầu của hộ mình. |
| Tiền điều kiện | Tài khoản RESIDENT gắn với nhân khẩu thuộc một hộ. |
| Hậu điều kiện | RepairRequest NEW được tạo kèm mã SC-yyyyMM-xxxx và một dòng repair_request_history; các ảnh đã tải lên được gắn vào yêu cầu (repair_attachment). |
| Sơ đồ liên quan | AD 9.38 · SD 10.39 |
| Trạng thái triển khai | Đã làm |

**Luồng sự kiện chính**

1. Mở /sua-chua, bấm gửi yêu cầu, chọn hạng mục (ELECTRICITY / WATER / ELEVATOR / STRUCTURE / EQUIPMENT / OTHER), nhập mô tả, vị trí; tiêu đề, thời điểm xảy ra và ảnh sự cố không bắt buộc.
2. Khi cư dân chọn ảnh, giao diện tải từng ảnh lên trước: POST /me/repair-requests/attachments (multipart, trường file). Hệ thống kiểm tra, lưu ảnh vào repair_attachment (chưa gắn yêu cầu nào) và trả mã ảnh.
3. POST /me/repair-requests, kèm attachmentIds là mã các ảnh đã tải lên.
4. Hệ thống kiểm tra, lấy hộ và người gửi từ tài khoản đăng nhập, lưu trạng thái NEW, sinh mã SC-yyyyMM-xxxx, gắn các ảnh vào yêu cầu, ghi dòng lịch sử đầu tiên.
5. Cư dân theo dõi ở /sua-chua (GET /me/repair-requests, lọc theo trạng thái, hạng mục) và /sua-chua/{id} (GET /me/repair-requests/{id}): trạng thái hiện tại, lịch sử từng lần đổi và ảnh đính kèm (GET /me/repair-requests/attachments/{id}); hộ nhận thông báo khi trạng thái đổi (UC43).

**Luồng thay thế / ngoại lệ**

- 2a. Không chọn tệp; ảnh lớn hơn 5 MB; nội dung tệp không phải ảnh JPG, PNG hoặc WEBP; tài khoản đang có 20 ảnh đã tải lên mà chưa gửi kèm yêu cầu nào: 400 VALIDATION_ERROR.
- 2b. Tài khoản chưa gắn nhân khẩu / hộ: 422 RESIDENT_LINK_REQUIRED.
- 4a. Thiếu hạng mục, mô tả hoặc vị trí; mô tả > 5000 ký tự; thời điểm xảy ra ở tương lai; quá 5 tệp đính kèm cho một yêu cầu: 400 VALIDATION_ERROR.
- 4b. Mã ảnh không tồn tại, do tài khoản khác tải lên hoặc đã gắn vào yêu cầu khác: 400 VALIDATION_ERROR, yêu cầu không được tạo.
- 4c. Tài khoản chưa gắn nhân khẩu / hộ: 422 RESIDENT_LINK_REQUIRED.
- 5a. Mở yêu cầu hoặc ảnh của hộ khác: 403 FORBIDDEN. Yêu cầu, ảnh không tồn tại: 404 NOT_FOUND.

**Quy tắc nghiệp vụ, ghi chú**

- Nội dung yêu cầu chỉ ghi một lần lúc tạo; không có API sửa hoặc hủy yêu cầu, không thêm hoặc bớt ảnh sau khi gửi.
- Bỏ trống tiêu đề thì hệ thống lấy 80 ký tự đầu của mô tả.
- Mọi tài khoản cư dân thuộc cùng hộ đều xem được yêu cầu và ảnh của hộ (lọc theo hộ, không theo người gửi), vì thông báo tiến độ gửi cho cả hộ; hộ khác bị từ chối. US-31 AC4 ghi “sự cố do người khác gửi”: mã nguồn từ chối theo hộ, người cùng hộ vẫn xem được.
- Ảnh đính kèm: tối đa 5 ảnh cho một yêu cầu, mỗi ảnh tối đa 5 MB; loại ảnh (JPG, PNG, WEBP) xác định theo nội dung tệp, không theo Content-Type do trình duyệt gửi; ảnh lưu trong CSDL (bảng repair_attachment), không lưu ra thư mục.
- Chỉ gắn được ảnh do chính tài khoản đó tải lên và chưa thuộc yêu cầu nào; ảnh chưa gắn yêu cầu chỉ người tải lên xem được.
- Trường attachmentUrls (tối đa 5 đường dẫn http(s)) vẫn còn trong API nhưng giao diện không dùng; tổng số ảnh và đường dẫn của một yêu cầu không quá 5.
- Hạn chế: ảnh đã tải lên nhưng không gửi kèm yêu cầu nào chưa có tác vụ dọn (mỗi tài khoản bị chặn ở 20 ảnh chờ).

#### UC43 – Xử lý yêu cầu sửa chữa

| Mục | Nội dung |
|------------|--------------------------------------------------|
| Mã, tên | UC43 – Xử lý yêu cầu sửa chữa |
| Tác nhân chính | Ban quản trị, Kế toán |
| Tác nhân phụ | — |
| User story | US-32 |
| Mô tả | BQT / Kế toán tiếp nhận yêu cầu sửa chữa của cư dân, cập nhật tiến độ xử lý kèm ghi chú. |
| Tiền điều kiện | Đăng nhập BQT / ACCOUNTANT. |
| Hậu điều kiện | Trạng thái mới và một dòng repair_request_history được lưu; hộ của người gửi nhận thông báo. |
| Sơ đồ liên quan | AD 9.38 · SD 10.39 |
| Trạng thái triển khai | Đã làm |

**Luồng sự kiện chính**

1. Mở /quan-ly-sua-chua, lọc theo trạng thái, hạng mục, từ khóa (mã, tiêu đề, mô tả, vị trí, người gửi, mã hộ, số căn hộ): GET /repair-requests.
2. Mở chi tiết /quan-ly-sua-chua/{id}: GET /repair-requests/{id} (nội dung cư dân gửi, ảnh đính kèm, lịch sử xử lý); từng ảnh tải qua GET /repair-requests/attachments/{id}.
3. Cập nhật tiến độ: chọn trạng thái mới, nhập ghi chú: PATCH /repair-requests/{id}/status.
4. Hệ thống lưu trạng thái, ghi repair_request_history (trạng thái cũ, trạng thái mới, ghi chú, người thực hiện, thời điểm) và gửi thông báo trong ứng dụng cho hộ của người gửi.

**Luồng thay thế / ngoại lệ**

- 1a. Cư dân, cơ quan chức năng gọi /repair-requests: 403 FORBIDDEN.
- 2a. Ảnh không tồn tại hoặc chưa được gửi kèm yêu cầu nào: 404 NOT_FOUND.
- 3a. Chuyển trạng thái không hợp lệ (ví dụ DONE về NEW): 422 INVALID_STATUS_TRANSITION.
- 3b. Từ chối thiếu ghi chú: 400 VALIDATION_ERROR.
- 3c. Yêu cầu không tồn tại: 404 NOT_FOUND.

**Quy tắc nghiệp vụ, ghi chú**

- NEW → IN_PROGRESS / DONE / REJECTED; IN_PROGRESS → DONE / REJECTED; DONE và REJECTED là trạng thái kết thúc (ghi resolved_at).
- US-32 chỉ nêu Ban quản trị; mã nguồn cho cả Kế toán xử lý (quyết định của product owner).

### 6. Báo cáo, thống kê

![Sơ đồ use case 6. Báo cáo, thống kê](../02_UseCase/UC06_BaoCao.png)

#### UC38 – Xem tổng quan thu phí

| Mục | Nội dung |
|------------|--------------------------------------------------|
| Mã, tên | UC38 – Xem tổng quan thu phí |
| Tác nhân chính | Ban quản trị, Kế toán |
| Tác nhân phụ | — |
| User story | US-34 |
| Mô tả | Dashboard: đã thu, còn thiếu, tỷ lệ hoàn thành, top hộ nợ, thống kê theo tháng / năm. |
| Tiền điều kiện | Đăng nhập BQT / ACCOUNTANT. |
| Hậu điều kiện | Không thay đổi dữ liệu. |
| Sơ đồ liên quan | AD 9.34 · SD 10.38 |
| Trạng thái triển khai | Đã làm |

**Luồng sự kiện chính**

1. Mở /tong-quan-thu-phi (hoặc dashboard trang chủ).
2. GET /dashboard/fee-overview, /fee-statistics, /top-debtors.
3. Hiển thị thẻ số liệu và biểu đồ.

**Luồng thay thế / ngoại lệ**

- Không có.

#### UC39 – Lập, xuất báo cáo thu phí

| Mục | Nội dung |
|------------|--------------------------------------------------|
| Mã, tên | UC39 – Lập, xuất báo cáo thu phí |
| Tác nhân chính | Kế toán, Ban quản trị |
| Tác nhân phụ | — |
| User story | US-35 |
| Mô tả | Lập báo cáo tổng hợp, chi tiết theo hộ, danh sách phiếu thu, danh sách nợ và xuất Excel / PDF. |
| Tiền điều kiện | Đăng nhập BQT / ACCOUNTANT. |
| Hậu điều kiện | File được tải; lượt xuất ghi report_access_log. |
| Sơ đồ liên quan | AD 9.34 · SD 10.34 |
| Trạng thái triển khai | Đã làm |

**Luồng sự kiện chính**

1. Mở /bao-cao-thu-phi, chọn loại và bộ lọc.
2. GET /reports/fee-collection, xem trước.
3. Bấm Xuất: GET .../export?format=xlsx|pdf.
4. Hệ thống sinh file, ghi log.

**Luồng thay thế / ngoại lệ**

- 2a. Bộ lọc sai: 400.
- 3a. Báo cáo quá lớn: 422 REPORT_TOO_LARGE.

#### UC40 – Thống kê đóng góp, biên bản giao nhận

| Mục | Nội dung |
|------------|--------------------------------------------------|
| Mã, tên | UC40 – Thống kê đóng góp, biên bản giao nhận |
| Tác nhân chính | Ban quản trị |
| Tác nhân phụ | Kế toán (xem) |
| User story | US-36 |
| Mô tả | Thống kê theo đợt, xuất thống kê / bản nháp, lập, xuất, hủy biên bản giao nhận tiền ủng hộ. |
| Tiền điều kiện | Đợt vận động tồn tại. |
| Hậu điều kiện | donation_handover được tạo / hủy. |
| Sơ đồ liên quan | AD 9.26 · SD 10.26 |
| Trạng thái triển khai | Đã làm |

**Luồng sự kiện chính**

1. Mở /van-dong/{id}/thong-ke.
2. GET .../statistics, xuất .../statistics/export.
3. Lập biên bản: POST .../handovers (bên nhận, ngày, số tiền).
4. Xuất biên bản: GET /donation-handovers/{id}/export (xlsx / pdf / docx).
5. Hủy biên bản: PATCH .../cancel.

**Luồng thay thế / ngoại lệ**

- 3a. Đợt chưa kết thúc: 422 CAMPAIGN_NOT_ENDED.
- 3b. Không có đóng góp: 422 NO_DONATIONS.
- 3c. Số tiền vượt tổng: 422 HANDOVER_AMOUNT_EXCEEDED.
- 5a. Biên bản không còn hiệu lực: 422 INVALID_STATUS_TRANSITION.

#### UC41 – Báo cáo cư trú, biến động, PCCC

| Mục | Nội dung |
|------------|--------------------------------------------------|
| Mã, tên | UC41 – Báo cáo cư trú, biến động, PCCC |
| Tác nhân chính | Cơ quan chức năng, Ban quản trị |
| Tác nhân phụ | — |
| User story | US-37 |
| Mô tả | Xem, xuất báo cáo cư trú, biến động nhân khẩu, PCCC theo hộ / tầng. |
| Tiền điều kiện | Đăng nhập AUTHORITY / BQT. |
| Hậu điều kiện | Lượt xem ở mức chi tiết PERSONAL và mọi lượt xuất file ghi report_access_log; lượt xem mức tổng hợp (SUMMARY) và GET /authority/reports/dashboard không ghi log. |
| Sơ đồ liên quan | AD 9.36 · SD 10.36 |
| Trạng thái triển khai | Đã làm |

**Luồng sự kiện chính**

1. Mở /bao-cao-cu-tru, chọn loại, khoảng thời gian, nhóm theo, mức chi tiết.
2. GET /authority/reports/{loại}.
3. Hệ thống kiểm tra, tổng hợp, ghi log, trả báo cáo.
4. Xuất file: GET .../export.

**Luồng thay thế / ngoại lệ**

- 2a. Khoảng > 366 ngày: 400.
- 2b. Mức PERSONAL thiếu mục đích / số văn bản: 400.


# 4. Yêu cầu giao diện ngoài

## 4.1 Giao diện người dùng

Ứng dụng web một trang (React). Sau đăng nhập, mỗi vai trò thấy menu và dashboard riêng. Các màn hình chính:

| Đường dẫn | Màn hình | Vai trò |
|---|---|---|
| /dang-nhap | Đăng nhập | Tất cả |
| / | Dashboard theo vai trò | BQT, Kế toán, Cư dân, CQCN |
| /ho-so | Hồ sơ, đổi mật khẩu | Tất cả |
| /can-ho | Danh mục căn hộ | BQT, Kế toán |
| /ho-gia-dinh, /ho-gia-dinh/:id | Hộ gia đình | BQT, Kế toán |
| /nhan-khau, /nhan-khau/:id | Nhân khẩu, biến động | BQT, Kế toán |
| /tim-kiem | Tìm kiếm nhanh | BQT, Kế toán |
| /duyet-de-nghi, /duyet-de-nghi/:id | Duyệt đề nghị | BQT |
| /tai-khoan | Tài khoản người dùng | BQT |
| /khoan-thu, /ky-thu, /ky-thu/:id | Khoản thu, kỳ thu, lập danh sách, thông báo kỳ | BQT, Kế toán |
| /thu-tien, /phieu-thu, /phieu-thu/:id | Thu tiền mặt, phiếu thu | BQT, Kế toán |
| /cong-no | Theo dõi công nợ | BQT, Kế toán |
| /thu-ho | Đơn giá và khoản thu hộ | BQT, Kế toán |
| /van-dong, /van-dong/:id | Đợt vận động, đóng góp | BQT, Kế toán, Cư dân (chỉ xem) |
| /van-dong/:id/thong-ke | Thống kê, biên bản giao nhận | BQT, Kế toán |
| /thong-bao-da-gui, /thong-bao-da-gui/:id | Thông báo đã gửi, soạn thông báo chung, chi tiết đợt gửi | BQT, Kế toán |
| /tai-khoan-ngan-hang | Cấu hình tài khoản nhận tiền | BQT (sửa), Kế toán (chỉ xem) |
| /quan-ly-gop-y, /quan-ly-gop-y/:id | Xử lý góp ý | BQT |
| /quan-ly-sua-chua, /quan-ly-sua-chua/:id | Xử lý yêu cầu sửa chữa | BQT, Kế toán |
| /quan-ly-gui-xe | Duyệt, quản lý đăng ký gửi xe | BQT, Kế toán |
| /tong-quan-thu-phi, /bao-cao-thu-phi | Tổng quan, báo cáo thu phí | BQT, Kế toán |
| /ho-cua-toi, /de-nghi, /de-nghi/:id | Hộ của tôi, đề nghị | Cư dân |
| /cong-no-cua-toi, /chuyen-khoan | Công nợ, QR chuyển khoản | Cư dân |
| /thong-bao, /gop-y, /gop-y/:id | Thông báo, góp ý | Cư dân |
| /sua-chua, /sua-chua/:id | Gửi, theo dõi yêu cầu sửa chữa | Cư dân |
| /gui-xe | Phương tiện của hộ, đăng ký gửi xe | Cư dân |
| /tra-cuu-cu-tru, /tra-cuu-cu-tru/ho/:id, /tra-cuu-cu-tru/nhan-khau/:id | Tra cứu xác thực cư trú | CQCN |
| /bao-cao-cu-tru | Báo cáo cư trú, biến động, PCCC | CQCN, BQT |

Thiết kế giao diện chi tiết: tệp Figma của nhóm (Sprint 1, Sprint 2).

## 4.2 Giao diện phần mềm (REST API)

- Tiền tố `/api/v1`, dữ liệu JSON UTF-8, header `Authorization: Bearer <JWT>` cho mọi API trừ `POST /auth/login` và `GET /health`.
- Kết quả thành công: `{ success: true, message, data }`. Lỗi: `{ success: false, code, message, errors, details }` với các mã như VALIDATION_ERROR (400), UNAUTHORIZED / TOKEN_INVALID / INVALID_CREDENTIALS (401), FORBIDDEN (403), NOT_FOUND (404), DUPLICATE / VERSION_CONFLICT / ALREADY_GENERATED / ALREADY_NOTIFIED (409), các lỗi nghiệp vụ 422, FEEDBACK_LIMIT_EXCEEDED (429).
- Danh sách phân trang trả `{ content, page, size, totalElements, totalPages }`.
- Xuất file: Excel (.xlsx, Apache POI), PDF (OpenPDF, phông DejaVu), Word (.docx) qua header `Content-Disposition: attachment`.
- Mô tả chi tiết từng API nằm trong tài liệu API contract riêng của nhóm (141 endpoint ở 36 controller sau commit b638120; 137 sau commit 355c6ef).

## 4.3 Giao diện phần cứng, truyền thông

- Không có thiết bị phần cứng đặc thù; máy in dùng qua trình duyệt.
- Truyền thông HTTP(S) giữa trình duyệt và nginx; nội bộ Docker network giữa nginx, backend, PostgreSQL.

# 5. Yêu cầu phi chức năng

Danh sách đã chuẩn hóa từ hai sheet NFR trên Drive (bỏ các dòng còn ghi MySQL / ứng dụng desktop). Chi tiết: `01_Requirements/06_NFR.md`.


| Mã | Nhóm | Yêu cầu | Đánh giá hiện tại |
|----------|------------|-------------------------|--------------|
| NFR-01 | Hiệu năng | Danh sách hộ, nhân khẩu hiển thị và thao tác trong ≤ 3 giây với 10.000 hồ sơ (có phân trang). | Đáp ứng thiết kế (phân trang, chỉ mục) |
| NFR-02 | Hiệu năng | Tìm kiếm hộ, nhân khẩu, khoản thu phản hồi ≤ 3 giây. | Đáp ứng thiết kế |
| NFR-03 | Hiệu năng | Lập danh sách khoản thu cho toàn bộ hộ và xuất báo cáo thống kê ≤ 10 giây. | Đáp ứng thiết kế (INSERT…SELECT hàng loạt) |
| NFR-04 | Khả năng mở rộng | Giữ hiệu năng khi số hộ, cư dân tăng gấp đôi. | Chưa đo |
| NFR-05 | Bảo mật | Mật khẩu băm BCrypt, không lưu văn bản thô. | Đáp ứng |
| NFR-06 | Bảo mật | Chỉ người đã đăng nhập mới dùng được chức năng; mỗi vai trò chỉ thấy và thao tác đúng quyền (RBAC); cư dân chỉ xem dữ liệu hộ mình; cơ quan chức năng chỉ xem. | Đáp ứng |
| NFR-07 | Bảo mật | Khóa tài khoản tạm thời khi đăng nhập sai nhiều lần (đề xuất 5 lần/15 phút). | Chưa đáp ứng |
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


# 6. Mô hình dữ liệu

Hệ thống có 29 bảng: 17 bảng ánh xạ JPA (apartment, household, resident, resident_movement, resident_request, app_user, app_role, fee_category, billing_period, receivable, payment_receipt, payment_receipt_detail, bank_payment_config, donation_campaign, donation_record, notification_batch, household_notification), bảng nối user_role và 11 bảng tạo bằng JDBC (utility_rate, utility_rate_tier, utility_charge, feedback, feedback_response, repair_request, repair_request_history, repair_attachment, vehicle, donation_handover, report_access_log). Ba bảng repair_request, repair_request_history, vehicle được thêm ở commit 355c6ef (US-31, US-32, US-28, US-30); bảng repair_attachment (ảnh đính kèm yêu cầu sửa chữa, nội dung ảnh lưu trong cột BYTEA) được thêm ở commit b638120 (US-31). Cũng ở commit b638120, trên PostgreSQL có thêm chỉ mục duy nhất uq_vehicle_slot_active: mỗi chỗ để xe chỉ xếp cho một xe ACTIVE.

![Mô hình miền](../03_Class/CL00_DomainModel.png)

Sơ đồ lớp chi tiết theo phân hệ: `03_Class/CL01` đến `CL10` (`CL10_SuaChua_GuiXe` cho yêu cầu sửa chữa và đăng ký gửi xe).

![Sơ đồ lớp sửa chữa, gửi xe](../03_Class/CL10_SuaChua_GuiXe.png)

# 7. Kiến trúc hệ thống

## 7.1 Sơ đồ thành phần

![Sơ đồ thành phần](../04_Component_Deployment/CP01_Component.png)

## 7.2 Sơ đồ triển khai

![Sơ đồ triển khai](../04_Component_Deployment/DP01_Deployment.png)

# 8. Ma trận truy vết


| US | Epic / Feature | Nguồn (RAW) | Use case | Activity | Sequence | API / Service | Trạng thái |
|------|-------|---------|------|------|------|-------------|-------|
| US-01 | EP-01 / F01.1 | RAW-027, đề bài | UC07 | 9.6 | 10.6 | POST /households, PUT /households/{id}, PATCH /households/{id}/status · HouseholdService | Hoàn thành |
| US-02 | EP-01 / F01.2 | RAW-027, đề bài | UC08, UC09 | 9.7, 9.8, 9.9 | 10.7, 10.8, 10.9 | POST/GET /households/{id}/residents, PUT/DELETE /residents/{id}, PUT /households/{id}/head · ResidentService | Hoàn thành |
| US-03 | EP-01 / F01.3 | RAW-028, RAW-029, RAW-048 | UC10 | 9.10b, 9.10a | 10.10 | POST/GET /residents/{id}/movements · ResidentService.recordMovement | Hoàn thành |
| US-04 | EP-01 / F01.4 | RAW-030 | UC11 | 9.11 | 10.11 | GET /search · SearchService | Hoàn thành |
| US-05 | EP-01 / F01.5 | RAW-001, RAW-005 | UC12, UC13, UC14 | 9.12, 9.13, 9.14 | 10.12, 10.13, 10.14 | GET /me/household, POST /me/resident-requests, POST /resident-requests/{id}/approve, POST /resident-requests/{id}/reject · ResidentRequestService | Hoàn thành |
| US-06 | EP-01 / F01.5 | RAW-010 | UC13, UC14 | 9.12, 9.13, 9.14 | 10.12, 10.13, 10.14 | POST /me/resident-requests (TEMPORARY_ABSENCE/RESIDENCE) · ResidentRequestService | Hoàn thành |
| US-07 | EP-01 / F01.6 | RAW-033, RAW-046, RAW-047, RAW-050, RAW-056 | UC15 | 9.35 | 10.35 | GET /authority/residence/verify, /authority/households/{id}, /authority/residents/{id} · AuthorityService, ReportAccessLogService | Hoàn thành |
| US-08 | EP-02 / F02.1 | RAW-015, đề bài | UC01, UC02 | 9.1, 9.2 | 10.1, 10.2 | POST /auth/login · AuthService, JwtService | Hoàn thành |
| US-09 | EP-02 / F02.2 | RAW-015, RAW-050, RAW-056 | UC05 | 9.3, 9.4 | 10.3, 10.4 | /users, /roles · UserService | Hoàn thành |
| US-10 | EP-02 / F02.3 | RAW-005, RAW-016 | UC03, UC04 | 9.5 | 10.5 | GET/PUT /me, PATCH /me/password · MeService | Hoàn thành |
| US-12 | EP-03 / F03.1 | RAW-020, RAW-021, RAW-034, RAW-042 | UC16 | 9.15 | 10.15 | /fee-categories · FeeCategoryService | Hoàn thành |
| US-13 | EP-03 / F03.2 | RAW-018, RAW-019, RAW-039, RAW-043, đề bài | UC17 | 9.16 | 10.16 | POST /fee-calculation/preview · FeeCalculationService | Hoàn thành |
| US-14 | EP-03 / F03.3 | RAW-035, đề bài | UC18, UC19 | 9.17, 9.18, 9.19, 9.37 | 10.17, 10.18, 10.19, 10.37 | POST /billing-periods/{id}/generate · BillingGenerationService; MonthlyAutoBillingService | Hoàn thành |
| US-15 | EP-03 / F03.4 | RAW-023, RAW-026, RAW-044, đề bài | UC20, UC21 | 9.21 | 10.21 | POST /payments/cash · PaymentService.payCash | Hoàn thành |
| US-16 | EP-03 / F03.5 | RAW-024, RAW-037 | UC22 | 9.22 | 10.22 | GET /billing-periods/{id}/household-debts, /debt-summary · DebtTrackingService | Hoàn thành |
| US-17 | EP-03 / F03.5 | RAW-002, RAW-012, RAW-014 | UC23 | 9.23 | 10.23 | GET /me/receivables, /me/receivables/summary, /me/payments · MeFinanceService | Hoàn thành |
| US-18 | EP-03 / F03.6 | RAW-021, RAW-025, đề bài | UC26, UC27, UC28 | 9.25 | 10.25 | /donation-campaigns, POST /donation-campaigns/{id}/donations · DonationCampaignService | Hoàn thành |
| US-21 | EP-05 / F05.1 | RAW-008, RAW-038 | UC24, UC25 | 9.24 | 10.24 | GET /me/payment-info, PUT /payment-settings/bank-transfer · PaymentInfoService | Hoàn thành |
| US-22 | EP-05 / F05.2 | RAW-011, RAW-038, RAW-068 | — | — | — | — | Chưa làm |
| US-24 | EP-06 / F06.1 | RAW-002, RAW-022, RAW-036 | UC31, UC34 | 9.28, 9.29 | 10.28, 10.29 | POST /billing-periods/{id}/notifications/fee-notices · NotificationService | Hoàn thành |
| US-25 | EP-06 / F06.2 | RAW-037, RAW-063 | UC32, UC34 | 9.29 | 10.29 | POST /billing-periods/{id}/notifications/debt-reminders, POST /notifications/batches/{id}/retry | Hoàn thành |
| US-26 | EP-06 / F06.3 | RAW-004, RAW-006, RAW-053, RAW-054 | UC33, UC34 | 9.30 | 10.30 | POST /notifications/broadcast · NotificationService.broadcast | Hoàn thành |
| US-27 | EP-06 / F06.4 | RAW-004, RAW-013 | UC35 | 9.31 | 10.31 | GET /me/notifications, PATCH /me/notifications/{id}/read · ResidentNotificationService | Hoàn thành |
| US-28 | EP-07 / F07.1 | RAW-006, đề bài | UC45 | 9.39, 9.37 | 10.40, 10.37 | GET /vehicles, PATCH /vehicles/{id}/status · VehicleService; POST /billing-periods/{id}/utility-charges/parking/generate · ParkingBillingService | Hoàn thành |
| US-29 | EP-07 / F07.2 | RAW-003, RAW-053, RAW-054 | UC29, UC30 | 9.27 | 10.27 | /billing-periods/{id}/utility-charges, /utility-rates · UtilityChargeService, UtilityImportService | Hoàn thành |
| US-30 | EP-07 / F07.3 | RAW-003, RAW-006 | UC44, UC45 | 9.39 | 10.40 | GET/POST /me/vehicles, POST /me/vehicles/{id}/cancel, PATCH /vehicles/{id}/status · VehicleService | Hoàn thành |
| US-31 | EP-08 / F08.1 | RAW-007, RAW-061 | UC42 | 9.38 | 10.39 | POST/GET /me/repair-requests, GET /me/repair-requests/{id}, POST /me/repair-requests/attachments, GET /me/repair-requests/attachments/{id} · RepairRequestService | Hoàn thành |
| US-32 | EP-08 / F08.1 | RAW-007, RAW-061 | UC43 | 9.38 | 10.39 | GET /repair-requests, GET /repair-requests/{id}, PATCH /repair-requests/{id}/status, GET /repair-requests/attachments/{id} · RepairRequestService | Hoàn thành |
| US-33 | EP-08 / F08.2 | RAW-007, RAW-009, RAW-017, RAW-058, RAW-061, RAW-072 | UC36, UC37 | 9.32, 9.33 | 10.32, 10.33 | /me/feedbacks, /feedbacks · FeedbackService | Hoàn thành một phần |
| US-34 | EP-09 / F09.1 | RAW-031, RAW-040, RAW-049 | UC38 | 9.34 | 10.38 | GET /dashboard/fee-overview, /fee-statistics, /top-debtors · FeeStatisticsService | Hoàn thành |
| US-35 | EP-09 / F09.1 | RAW-039, RAW-040 | UC39 | 9.34 | 10.34 | GET /reports/fee-collection, /export · FeeReportService | Hoàn thành |
| US-36 | EP-09 / F09.2 | RAW-032, RAW-051 | UC40 | 9.26 | 10.26 | /donation-campaigns/{id}/statistics, /handovers, /donation-handovers/{id} · DonationHandoverService | Hoàn thành |
| US-37 | EP-09 / F09.3 | RAW-033, RAW-047, RAW-048, RAW-055, RAW-056 | UC41 | 9.36 | 10.36 | GET /authority/reports/residence, /movements, /fire-safety (+/export), /dashboard · AuthorityReportService, ResidencyDashboardService | Hoàn thành |
| US-38 | EP-01 / F01.1 | RAW-027, đề bài | UC06 | 9.20 | 10.20 | /apartments · ApartmentService | Hoàn thành |


# 9. Khoảng trống và vấn đề mở

| # | Vấn đề | Ảnh hưởng | Đề xuất |
|---|---|---|---|
| 1 | US-07 AC4: trước đây lượt tra cứu xác thực cư trú của cơ quan chức năng chưa ghi nhật ký truy cập (chỉ báo cáo US-37 có ghi). | Không còn: mỗi lượt tra cứu và xem chi tiết hộ, nhân khẩu thành công đều ghi report_access_log. | Đã sửa ở commit 355c6ef: AuthorityController ghi report_access_log, có test tích hợp (BL-01). |
| 2 | US-22 (xác nhận chuyển khoản theo sao kê) chưa làm. | Kế toán vẫn phải lập phiếu thu tay cho tiền chuyển khoản. | Giữ trong backlog (Chưa xếp, v2.0). |
| 3 | US-33: chỉ cư dân gửi được góp ý (BQT / kế toán bị chặn ở SecurityConfig); chưa đính kèm ảnh. | Lệch so với mô tả US. | Mở quyền hoặc sửa US; thêm tải ảnh đính kèm (BL-03). |
| 4 | Chưa khóa tài khoản sau nhiều lần đăng nhập sai (NFR-07). | Rủi ro dò mật khẩu. | Thêm bộ đếm lần sai và khóa tạm thời. |
| 5 | Chưa có bảng nhật ký thao tác (audit log) chung cho thao tác ghi. | Khó truy vết ai sửa dữ liệu. | Thêm audit log ở tầng service. |
| 6 | Chưa có script sao lưu / phục hồi CSDL. | Mất dữ liệu khi hỏng volume. | Thêm pg_dump định kỳ. |
| 7 | US-28, US-31: phần tự động tính phí gửi xe và tải ảnh đính kèm yêu cầu sửa chữa (còn thiếu sau commit 355c6ef) đã làm ở commit b638120. Việc thông báo thu phí đầu tháng gửi trước khi có phí gửi xe đã sửa ở bản sửa sau commit b638120. Còn lại: BQT / Kế toán không đăng ký xe thay hộ; hộ không còn xe đang gửi thì khoản thu hộ gửi xe đã lập trong kỳ không tự xóa; US-28 chưa có AC; ảnh đã tải lên nhưng không gửi kèm yêu cầu nào chưa có tác vụ dọn. | Hộ không dùng ứng dụng chưa đăng ký xe được; kế toán phải xóa tay khoản gửi xe của hộ đã ngừng gửi. | Cho BQT / Kế toán đăng ký xe thay hộ; viết AC cho US-28; thêm tác vụ dọn ảnh chưa dùng. |
| 8 | Cư dân muốn xem công khai thu chi quỹ (góp ý nhóm SE_04) nằm ngoài phạm vi 1.0. | — | Ghi nhận cho phiên bản sau. |
| 9 | UC05 luồng 5a, 5b: trước đây kiểm tra "chính mình" khi gỡ vai trò BQT, khóa tài khoản, đặt lại mật khẩu so sánh username với getName() trong khi principal là AppUser nên không bao giờ đúng. | Không còn: gọi thẳng API cũng bị từ chối với 422. | Đã sửa ở commit c30a7fb: UserService lấy username từ AppUser, có test đơn vị (BL-08). |
| 10 | UC01 luồng 6a: trước đây frontend không nhắc, không bắt buộc đổi mật khẩu khi cờ mustChangePassword bật; API vẫn không chặn thao tác khi cờ còn bật. | Đã giảm: giao diện buộc đổi mật khẩu; gọi thẳng API vẫn dùng được mật khẩu tạm. | Đã sửa ở commit c30a7fb: frontend chuyển người dùng về tab Đổi mật khẩu cho tới khi đổi xong (BL-07). |

# Phụ lục A. Danh mục activity diagram


| Mã | Luồng | Ảnh |
|------------|--------------------------|----------------------|
| 9.1 | Đăng nhập và khởi tạo phiên | `../05_Activity/png/9.1.png` |
| 9.2 | Xác thực JWT và phân quyền cho mỗi request | `../05_Activity/png/9.2.png` |
| 9.3 | Tạo tài khoản người dùng | `../05_Activity/png/9.3.png` |
| 9.4 | Quản trị tài khoản: đổi vai trò, khóa / mở khóa, đặt lại mật khẩu | `../05_Activity/png/9.4.png` |
| 9.5 | Đổi mật khẩu | `../05_Activity/png/9.5.png` |
| 9.6 | Tạo hộ gia đình kèm chủ hộ | `../05_Activity/png/9.6.png` |
| 9.7 | Đổi chủ hộ | `../05_Activity/png/9.7.png` |
| 9.8 | Thêm nhân khẩu vào hộ | `../05_Activity/png/9.8.png` |
| 9.9 | Xóa nhân khẩu (xóa mềm) | `../05_Activity/png/9.9.png` |
| 9.10a | Ghi nhận biến động nhân khẩu — phần 1: kiểm tra hợp lệ | `../05_Activity/png/9.10a.png` |
| 9.10b | Ghi nhận biến động nhân khẩu — phần 2: xử lý chủ hộ và ghi dữ liệu | `../05_Activity/png/9.10b.png` |
| 9.11 | Tìm kiếm nhanh hộ gia đình và nhân khẩu | `../05_Activity/png/9.11.png` |
| 9.12 | Cư dân gửi đề nghị (cập nhật hồ sơ, tạm vắng, tạm trú) | `../05_Activity/png/9.12.png` |
| 9.13 | Ban quản trị duyệt đề nghị | `../05_Activity/png/9.13.png` |
| 9.14 | Từ chối đề nghị (BQT) và hủy đề nghị (cư dân) | `../05_Activity/png/9.14.png` |
| 9.15 | Tạo và cập nhật khoản thu | `../05_Activity/png/9.15.png` |
| 9.16 | Tính thử phí cho một hộ | `../05_Activity/png/9.16.png` |
| 9.17 | Quản lý kỳ thu: tạo, sửa, xóa | `../05_Activity/png/9.17.png` |
| 9.18 | Lập danh sách khoản phải thu cho kỳ thu | `../05_Activity/png/9.18.png` |
| 9.19 | Đóng sổ và mở lại kỳ thu | `../05_Activity/png/9.19.png` |
| 9.20 | Quản lý danh mục căn hộ (US-38) | `../05_Activity/png/9.20.png` |
| 9.21 | Thu tiền mặt và lập phiếu thu (US-15) | `../05_Activity/png/9.21.png` |
| 9.22 | Theo dõi công nợ theo kỳ thu (US-16) | `../05_Activity/png/9.22.png` |
| 9.23 | Cư dân xem công nợ và lịch sử thanh toán (US-17) | `../05_Activity/png/9.23.png` |
| 9.24 | Cấu hình tài khoản nhận tiền và xem thông tin chuyển khoản / QR (US-21) | `../05_Activity/png/9.24.png` |
| 9.25 | Đợt vận động và ghi nhận đóng góp (US-18) | `../05_Activity/png/9.25.png` |
| 9.26 | Thống kê đóng góp và lập biên bản bàn giao (US-36) | `../05_Activity/png/9.26.png` |
| 9.27 | Cấu hình đơn giá và nhập khoản thu hộ điện, nước, internet (US-29) | `../05_Activity/png/9.27.png` |
| 9.28 | Gửi thông báo thu phí cho một kỳ (US-24) | `../05_Activity/png/9.28.png` |
| 9.29 | Nhắc nợ và gửi lại thông báo lỗi (US-25) | `../05_Activity/png/9.29.png` |
| 9.30 | Gửi thông báo chung (US-26) | `../05_Activity/png/9.30.png` |
| 9.31 | Cư dân xem thông báo (US-27) | `../05_Activity/png/9.31.png` |
| 9.32 | Cư dân gửi góp ý / phản ánh (US-33) | `../05_Activity/png/9.32.png` |
| 9.33 | Ban quản trị xử lý góp ý | `../05_Activity/png/9.33.png` |
| 9.34 | Tổng quan và báo cáo thu phí (US-34, US-35) | `../05_Activity/png/9.34.png` |
| 9.35 | Cơ quan chức năng tra cứu xác thực cư trú (US-07) | `../05_Activity/png/9.35.png` |
| 9.36 | Báo cáo cư trú, biến động và phòng cháy chữa cháy (US-37) | `../05_Activity/png/9.36.png` |
| 9.37 | Tự động lập kỳ thu và danh sách phải thu hằng tháng | `../05_Activity/png/9.37.png` |
| 9.38 | Yêu cầu sửa chữa (US-31, US-32) | `../05_Activity/png/9.38.png` |
| 9.39 | Đăng ký gửi xe (US-30, US-28) | `../05_Activity/png/9.39.png` |


# Phụ lục B. Danh mục sequence diagram

| Mã | Luồng | Ảnh |
|-------------|------------------------|----------------------|
| 10.1 | Đăng nhập và khởi tạo phiên | `../06_Sequence/png/10.1.png` |
| 10.2 | Xác thực JWT và phân quyền cho mỗi request | `../06_Sequence/png/10.2.png` |
| 10.3 | Tạo tài khoản người dùng | `../06_Sequence/png/10.3.png` |
| 10.4 | Quản trị tài khoản: đổi vai trò, khóa / mở khóa, đặt lại mật khẩu | `../06_Sequence/png/10.4.png` |
| 10.5 | Đổi mật khẩu | `../06_Sequence/png/10.5.png` |
| 10.6 | Tạo hộ gia đình kèm chủ hộ | `../06_Sequence/png/10.6.png` |
| 10.7 | Đổi chủ hộ | `../06_Sequence/png/10.7.png` |
| 10.8 | Thêm nhân khẩu vào hộ | `../06_Sequence/png/10.8.png` |
| 10.9 | Xóa nhân khẩu (xóa mềm) | `../06_Sequence/png/10.9.png` |
| 10.10 | Ghi nhận biến động nhân khẩu | `../06_Sequence/png/10.10.png` |
| 10.11 | Tìm kiếm nhanh hộ gia đình và nhân khẩu | `../06_Sequence/png/10.11.png` |
| 10.12 | Cư dân gửi đề nghị (cập nhật hồ sơ, tạm vắng, tạm trú) | `../06_Sequence/png/10.12.png` |
| 10.13 | Ban quản trị duyệt đề nghị | `../06_Sequence/png/10.13.png` |
| 10.14 | Từ chối đề nghị (BQT) và hủy đề nghị (cư dân) | `../06_Sequence/png/10.14.png` |
| 10.15 | Tạo và cập nhật khoản thu | `../06_Sequence/png/10.15.png` |
| 10.16 | Tính thử phí cho một hộ | `../06_Sequence/png/10.16.png` |
| 10.17 | Quản lý kỳ thu: tạo, sửa, xóa | `../06_Sequence/png/10.17.png` |
| 10.18 | Lập danh sách khoản phải thu cho kỳ thu | `../06_Sequence/png/10.18.png` |
| 10.19 | Đóng sổ và mở lại kỳ thu | `../06_Sequence/png/10.19.png` |
| 10.20 | Quản lý danh mục căn hộ (US-38) | `../06_Sequence/png/10.20.png` |
| 10.21 | Thu tiền mặt và lập phiếu thu (US-15) | `../06_Sequence/png/10.21.png` |
| 10.22 | Theo dõi công nợ theo kỳ thu (US-16) | `../06_Sequence/png/10.22.png` |
| 10.23 | Cư dân xem công nợ và lịch sử thanh toán (US-17) | `../06_Sequence/png/10.23.png` |
| 10.24 | Xem thông tin chuyển khoản / QR (US-21) | `../06_Sequence/png/10.24.png` |
| 10.25 | Ghi nhận đóng góp cho đợt vận động (US-18) | `../06_Sequence/png/10.25.png` |
| 10.26 | Lập biên bản bàn giao tiền đóng góp (US-36) | `../06_Sequence/png/10.26.png` |
| 10.27 | Nhập khoản thu hộ bằng file Excel (US-29) | `../06_Sequence/png/10.27.png` |
| 10.28 | Gửi thông báo thu phí (US-24) | `../06_Sequence/png/10.28.png` |
| 10.29 | Nhắc nợ và gửi lại (US-25) | `../06_Sequence/png/10.29.png` |
| 10.30 | Gửi thông báo chung (US-26) | `../06_Sequence/png/10.30.png` |
| 10.31 | Cư dân xem và đánh dấu đã đọc thông báo (US-27) | `../06_Sequence/png/10.31.png` |
| 10.32 | Cư dân gửi góp ý (US-33) | `../06_Sequence/png/10.32.png` |
| 10.33 | Ban quản trị phản hồi và đổi trạng thái góp ý | `../06_Sequence/png/10.33.png` |
| 10.34 | Xuất báo cáo thu phí (US-35) | `../06_Sequence/png/10.34.png` |
| 10.35 | Cơ quan chức năng tra cứu xác thực cư trú (US-07) | `../06_Sequence/png/10.35.png` |
| 10.36 | Báo cáo cư trú, biến động, PCCC (US-37) | `../06_Sequence/png/10.36.png` |
| 10.37 | Tự động lập kỳ thu hằng tháng | `../06_Sequence/png/10.37.png` |
| 10.38 | Tổng quan thu phí (US-34) | `../06_Sequence/png/10.38.png` |
| 10.39 | Yêu cầu sửa chữa (US-31, US-32) | `../06_Sequence/png/10.39.png` |
| 10.40 | Đăng ký gửi xe (US-30, US-28) | `../06_Sequence/png/10.40.png` |
