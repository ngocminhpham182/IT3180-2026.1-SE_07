# Báo cáo tổng hợp: rà soát tài liệu, SRS và UML – BlueMoon (SE_07)

Ngày 18/12/2026 · Người yêu cầu: Panh · Phạm vi: tài liệu yêu cầu và sơ đồ UML (API contract và Figma Sprint 2 được làm ở hai luồng việc riêng). Cập nhật 19/12/2026 theo commit 355c6ef, xem mục 7; cập nhật tiếp theo commit b638120, xem mục 8.

## 1. Cách làm

1. Đọc toàn bộ thư mục dự án trên Drive: As-Is, Visionary, Client wishlist (3 sheet + sheet theo vai trò), UserStory (33 US, 137 AC), Epic, Features, Traceability, NFR (2 sheet), RawLog, Product backlog, ProductVision, sprint1_review, bản review của nhóm SE_04.
2. Đọc mã nguồn nhánh `sprint_1` (commit 48cf62c): 32 controller, 33 service, 25 bảng dữ liệu, SecurityConfig, GlobalExceptionHandler, 38 trang React, Docker Compose.
3. Đối chiếu từng US / AC / sơ đồ với code; chỗ nào tài liệu sai so với code thì sửa theo code, chỗ nào code thiếu so với yêu cầu thì ghi là khoảng trống (không tự ý đổi yêu cầu).
4. Các file gốc **không bị sửa hay xóa**. Bản mới nằm ở:
   - Repo: thư mục `docs/SE07_SRS_UML/` (trên nhánh `sprint_1`).
   - Drive: thư mục mới **"SE_07 – SRS & UML đã rà soát (18-12-2026)"** nằm trong thư mục gốc của dự án.

## 2. Đã làm gì, nằm ở đâu

| # | Hạng mục | Kết quả | Vị trí |
|---|---|---|---|
| 1 | As-Is | Gộp Sheet1 (4 bước) + Sheet2 (11 bước) thành 12 bước, tách vai trò Kế toán, thêm bước tiếp nhận góp ý, thêm cột US giải quyết | `01_Requirements/01_AsIs_Scenarios.md`, sheet "1. As-Is" |
| 2 | Visionary | Gộp 2 sheet thành 15 bước; sửa người thực hiện theo phân quyền thật; chuyển quản lý chi, thuế sang Ngoài phạm vi; thêm trạng thái | `01_Requirements/02_Visionary_Scenarios.md`, sheet "2. Visionary" |
| 3 | Client wishlist | Gộp thành CW01–CW24; sửa ánh xạ RAW sai (US-11 không tồn tại, RAW-021/022 gán nhầm US-04...) | `01_Requirements/03_Client_Wishlist.md`, sheet "3", "3b" |
| 4 | User story | 34 US (thêm US-38 Quản lý căn hộ); thống nhất độ ưu tiên giữa sheet US và backlog; sửa mô tả cho khớp code; ghi trạng thái thực tế | `01_Requirements/04_User_Stories_Acceptance_Criteria.md`, sheet "5" |
| 5 | Acceptance criteria | Kiểm chứng 137 AC gốc với code: sửa 17, thêm 9, tổng 146 (bản 18/12 có 15 AC chưa đáp ứng: US-07 AC4 và 14 AC của US-30, 31, 32; sau commit 355c6ef cả 15 AC đã đáp ứng, không còn AC nào chưa đáp ứng, còn 2 AC đáp ứng một phần); mỗi AC có cột "Kiểm chứng" và bằng chứng (API / service) | cùng file trên, sheet "6" |
| 6 | Product backlog | Bổ sung US-22, 28, 30, 31, 32 bị thiếu; cập nhật trạng thái (bản gốc ghi tất cả "Chưa bắt đầu"); thêm 8 hạng mục kỹ thuật BL-01..08 cho Sprint 3; cập nhật 19/12: BL-01, US-30, US-32 hoàn thành, US-28, US-31 hoàn thành một phần; sau commit b638120 US-28, US-31 hoàn thành | `01_Requirements/05_Product_Backlog.md`, sheet "7" |
| 7 | NFR | Chuẩn hóa 27 NFR; sửa dòng ghi MySQL / ứng dụng desktop thành PostgreSQL / web; đánh giá mức đáp ứng | `01_Requirements/06_NFR.md`, sheet "8" |
| 8 | Nhật ký thay đổi | Liệt kê mọi chỗ đã sửa so với bản gốc | `01_Requirements/07_Nhat_ky_thay_doi.md`, sheet "9" |
| 9 | Use case diagram | Vẽ lại: 1 sơ đồ tổng quan + 6 sơ đồ phân hệ, 45 use case (41 ở bản 18/12, thêm UC42–UC45 cho sửa chữa, gửi xe), đủ 4 vai trò + Bộ lập lịch (bản Astah cũ thiếu Cơ quan chức năng và toàn bộ Sprint 2) | `02_UseCase/` |
| 10 | Use case specification | Đặc tả 45 use case: tác nhân, tiền / hậu điều kiện, luồng chính, luồng ngoại lệ kèm mã lỗi thật, quy tắc nghiệp vụ, sơ đồ liên quan | `07_UseCase_Spec/DacTa_UseCase.docx` |
| 11 | Class diagram | Mô hình miền + 10 sơ đồ lớp theo phân hệ CL01–CL10 (bản cũ chỉ có Sprint 1); hệ thống có 29 bảng (25 ở bản 18/12, thêm repair_request, repair_request_history, vehicle ở commit 355c6ef và repair_attachment ở commit b638120, đều ở CL10) | `03_Class/` |
| 12 | Component diagram | Vẽ lại theo cấu trúc thật của frontend2 và backend | `04_Component_Deployment/CP01_Component.png` |
| 13 | Deployment diagram | Vẽ lại theo Docker Compose (nginx :3000, backend :8080, PostgreSQL 17); bản cũ ghi cổng 5173 của môi trường dev | `04_Component_Deployment/DP01_Deployment.png` |
| 14 | Activity diagram | Giữ 9.1–9.19, sửa 9.1 (sau đăng nhập về dashboard `/`) và 9.6 (hộ chọn căn hộ từ danh mục); thêm 18 sơ đồ Sprint 2 (9.20–9.37); thêm 9.38 (yêu cầu sửa chữa), 9.39 (đăng ký gửi xe) | `05_Activity/` (40 PNG) |
| 15 | Sequence diagram | Giữ 10.1–10.19, sửa 10.1, 10.6; thêm 19 sơ đồ Sprint 2 (10.20–10.38; 10.38 là tổng quan thu phí US-34); thêm 10.39 (yêu cầu sửa chữa), 10.40 (đăng ký gửi xe) | `06_Sequence/` (40 PNG) |
| 16 | SRS | Tài liệu SRS đầy đủ theo cấu trúc IEEE 830: giới thiệu, tổng quan, yêu cầu chức năng (US + AC + use case), giao diện, NFR, dữ liệu, kiến trúc, ma trận truy vết, khoảng trống | `08_SRS/SRS_BlueMoon.docx` (68 trang) |

## 3. Những lỗi chính đã sửa trong tài liệu gốc

- Hộ gia đình giờ gắn với **Căn hộ** (bảng apartment riêng, US-38); tài liệu cũ vẫn ghi hộ chứa số căn hộ, tầng, diện tích.
- Tìm kiếm nhanh không tìm theo CCCD (chỉ họ tên không dấu, mã hộ, số căn hộ).
- Hạn nộp phí là ngày 1–28 (không phải 1–31).
- Sau đăng nhập mọi vai trò về dashboard `/` (không còn `/ho-gia-dinh`, `/ho-cua-toi`).
- Công nghệ: React 18 + Vite 6, Spring Boot 4.1, PostgreSQL 17 (bản NFR cũ ghi MySQL, ứng dụng desktop).
- Sheet Epic dùng bộ epic khác với sheet Features; đã lấy bộ Features (EP-01..03, 05..09) làm chuẩn.
- Có tác vụ tự động ngày 1 hằng tháng (tự lập kỳ, lập phải thu, gửi thông báo) mà tài liệu chưa mô tả; đã thêm US-14 AC5 và AD/SD 9.37 / 10.37.

## 4. Khoảng trống của hệ thống (code chưa đáp ứng yêu cầu)

| # | Vấn đề | Đề xuất |
|---|---|---|
| 1 | US-07 AC4: trước đây tra cứu cư trú của cơ quan chức năng chưa ghi nhật ký truy cập | Đã sửa ở commit 355c6ef: AuthorityController ghi report_access_log cho mỗi lượt tra cứu, xem chi tiết; có test tích hợp (BL-01) |
| 2 | US-22 xác nhận chuyển khoản theo sao kê chưa làm | Giữ trong backlog (Chưa xếp, v2.0) |
| 3 | US-33: BQT / kế toán chưa gửi được góp ý (bị chặn ở SecurityConfig); chưa đính kèm ảnh | Mở quyền hoặc sửa US; thêm tải ảnh đính kèm (BL-03) |
| 4 | UC05 luồng 5a, 5b (422 SELF_LOCKOUT, SELF_RESET_NOT_ALLOWED): trước đây kiểm tra "tự khóa / tự gỡ quyền / tự đặt lại mật khẩu của chính mình" so sánh username với getName() trong khi principal là AppUser nên không bao giờ đúng | Đã sửa ở commit c30a7fb: UserService lấy username từ AppUser, có test đơn vị (BL-08) |
| 5 | Chưa khóa tài khoản sau nhiều lần đăng nhập sai (NFR-07) | Thêm bộ đếm |
| 6 | Chưa có audit log chung, chưa có script sao lưu CSDL | Bổ sung Sprint 3 |
| 7 | US-30, US-32 và phần danh mục phương tiện của US-28, phần gửi / theo dõi của US-31 đã làm ở commit 355c6ef; tự động tính phí gửi xe (US-28) và tải ảnh đính kèm yêu cầu sửa chữa (US-31) đã làm ở commit b638120. Việc thông báo thu phí đầu tháng gửi trước khi có phí gửi xe đã sửa ở bản sửa sau commit b638120. Còn lại: BQT / Kế toán không đăng ký xe thay hộ; hộ không còn xe đang gửi thì khoản gửi xe đã lập trong kỳ không tự xóa; US-28 chưa có AC; ảnh tải lên mà không gửi kèm yêu cầu chưa có tác vụ dọn | Cho BQT / Kế toán đăng ký xe thay hộ; viết AC cho US-28; thêm tác vụ dọn ảnh chưa dùng |
| 8 | Cư dân muốn xem công khai thu chi quỹ (góp ý của nhóm SE_04) | Ngoài phạm vi v1.0 |
| 9 | UC01 luồng 6a: trước đây frontend không nhắc, không bắt buộc đổi mật khẩu khi cờ mustChangePassword bật; API vẫn không chặn thao tác khi cờ còn bật | Đã sửa ở commit c30a7fb: frontend chuyển người dùng về tab Đổi mật khẩu cho tới khi đổi xong (BL-07) |

## 5. Quyết định tự đưa ra (Panh xem lại nếu muốn khác)

- Không sửa được file Astah (.asta) bằng công cụ tự động nên vẽ lại bằng PlantUML (có cả mã nguồn `.puml` và ảnh `.png`). Nếu môn học bắt buộc nộp file Astah, nhóm có thể vẽ lại theo các ảnh này.
- Activity / sequence giữ Mermaid như bản cũ của nhóm, cùng màu và cách đánh số, để ghép tiếp vào SDD.
- Đánh số use case UC01–UC45 mới (UC42–UC45 thêm ngày 19/12/2026), thay cho UC-01..07 trong SDD cũ.
- Lấy code làm chuẩn khi tài liệu và code khác nhau, trừ khi code thiếu chức năng (khi đó ghi là khoảng trống).

## 6. Bước tiếp theo đề xuất

1. Nhóm đọc `SRS_BlueMoon.docx` và sheet "6. Acceptance Criteria", xác nhận các AC đã sửa.
2. Chép các bảng đã rà soát vào sheet gốc trên Drive nếu nhóm muốn dùng bản mới làm chính.
3. Đưa các mục ở phần 4 vào Sprint 3.

## 7. Cập nhật 19/12/2026 (commit 355c6ef)

Commit 355c6ef thêm ba nhóm chức năng mà bản 18/12/2026 còn ghi là chưa làm. Mã nguồn sau commit: 36 controller (trước 32), 35 service (trước 33), 137 endpoint (trước 126), 28 bảng dữ liệu (trước 25).

| # | Chức năng | Kết quả trong mã nguồn | Tài liệu đã cập nhật |
|---|---|---|---|
| 1 | Yêu cầu sửa chữa / sự cố kỹ thuật (US-31, US-32) | Cư dân gửi và theo dõi ở `/sua-chua`; BQT và Kế toán xử lý ở `/quan-ly-sua-chua`; trạng thái NEW → IN_PROGRESS → DONE / REJECTED, có lịch sử và thông báo cho hộ. US-32 hoàn thành; US-31 hoàn thành một phần (chưa tải ảnh đính kèm) | 10 AC chuyển sang Đáp ứng; UC42, UC43; AD 9.38; SD 10.39; CL10 |
| 2 | Đăng ký gửi xe (US-30 và phần danh mục phương tiện của US-28) | Cư dân đăng ký, xem chỗ để xe, mức phí ở `/gui-xe`; BQT và Kế toán duyệt, xếp chỗ, từ chối, ngừng ở `/quan-ly-gui-xe`. US-30 hoàn thành; US-28 hoàn thành một phần (chưa tự động tính phí gửi xe vào kỳ thu) | 4 AC chuyển sang Đáp ứng; UC44, UC45; AD 9.39; SD 10.40; CL10 |
| 3 | Nhật ký tra cứu cư trú (US-07 AC4, BL-01) | Mỗi lượt tra cứu, xem chi tiết hộ / nhân khẩu của cơ quan chức năng ghi report_access_log. US-07 hoàn thành | 1 AC chuyển sang Đáp ứng; UC15; NFR-08 |

- Thống kê AC sau cập nhật: tổng 146 (142 đáp ứng, 2 đáp ứng sau khi sửa AC, 2 đáp ứng một phần, 0 chưa đáp ứng).
- Khác với user story: US-30, US-32 nêu Ban quản trị là người xử lý; mã nguồn cho cả Ban quản trị và Kế toán (quyết định của product owner). Tài liệu ghi theo mã nguồn và nêu rõ điểm khác.
- Khoảng trống còn lại của các chức năng này tại commit 355c6ef: tự động tính phí gửi xe hằng tháng (US-28), tải ảnh đính kèm yêu cầu sửa chữa (US-31), cả hai đã làm ở commit b638120 (mục 8); ngoài ra US-22 vẫn chưa làm.
- Ảnh sơ đồ đã xuất lại ngày 19/12/2026 từ mã nguồn đã sửa: `UC00_TongQuan.png`, `UC01_TaiKhoan.png`, `UC02_CuTru.png`, `UC04_DongGop_ThuHo.png`, `UC05_ThongBao_GopY.png`, `CL00_DomainModel.png`, `CL04_DeNghiCuDan.png`, `CL10_SuaChua_GuiXe.png` (mới), `CP01_Component.png`, AD 9.35, 9.38, 9.39 và SD 10.35, 10.39, 10.40.

## 8. Cập nhật 19/12/2026, lần 2 (commit b638120)

Commit b638120 làm nốt hai phần mà mục 7 còn ghi là khoảng trống và sửa ba điểm liên quan. Mã nguồn sau commit: 36 controller (không đổi), 36 service (trước 35, thêm ParkingBillingService), 141 endpoint (trước 137), 29 bảng dữ liệu (trước 28, thêm repair_attachment).

| # | Chức năng | Kết quả trong mã nguồn | Tài liệu đã cập nhật |
|---|---|---|---|
| 1 | Tự động tính phí gửi xe (US-28) | Với mỗi loại xe có đơn giá gửi xe đang bật (nhập theo số lượng), hệ thống đếm xe ACTIVE của từng hộ đang hoạt động và lập khoản thu hộ, khoản phải thu của kỳ: nút “Lấy từ đăng ký gửi xe” ở `/thu-ho` (BQT, Kế toán) và tác vụ đầu tháng sau khi lập danh sách phải thu, trước khi gửi thông báo thu phí (bản sửa sau commit b638120). Chạy lại không sinh trùng; khoản đã có tiền nộp không bị sửa. US-28 hoàn thành | US-28; UC45, UC29, UC30; AD 9.37, 9.39; SD 10.37, 10.40; CL10 |
| 2 | Ảnh đính kèm yêu cầu sửa chữa (US-31) | Cư dân tải ảnh JPG / PNG / WEBP (kiểm tra theo nội dung tệp), mỗi ảnh tối đa 5 MB, tối đa 5 ảnh một yêu cầu; ảnh lưu ở bảng repair_attachment và hiển thị ở trang chi tiết của cư dân, BQT, Kế toán. US-31 hoàn thành | US-31; UC42, UC43; AD 9.38; SD 10.39; CL00, CL10 |
| 3 | Xem yêu cầu sửa chữa theo hộ | Mọi tài khoản cư dân cùng hộ xem được yêu cầu và ảnh của hộ (trước đó chỉ người gửi); hộ khác nhận 403 | US-31 (ghi chú AC4); UC42; AD 9.38; SD 10.39 |
| 4 | Đổi chỗ để xe sau khi duyệt | BQT / Kế toán đổi hoặc bỏ chỗ để xe của xe đang ACTIVE, hộ nhận thông báo; trên PostgreSQL có chỉ mục duy nhất uq_vehicle_slot_active cho chỗ để xe của xe ACTIVE | UC45; AD 9.39; SD 10.40 |
| 5 | Cư dân tự ngừng gửi xe | Không còn ghi đè người duyệt, thời điểm duyệt, ghi chú duyệt | UC44; AD 9.39; SD 10.40 |

- Thống kê AC không đổi: tổng 146 (142 đáp ứng, 2 đáp ứng sau khi sửa AC, 2 đáp ứng một phần, 0 chưa đáp ứng). US-28 vẫn chưa có AC; không sửa lời AC nào.
- Kiểm chứng: test tích hợp `us28_parkingBillingAndSlotChange`, `us31_attachmentsAndHouseholdVisibility` chạy trên H2 chế độ PostgreSQL; chưa kiểm chứng trên PostgreSQL thật (chỉ mục uq_vehicle_slot_active chỉ tạo trên PostgreSQL) và chưa kiểm thử trên trình duyệt.
- Khác với user story: US-31 AC4 ghi “sự cố do người khác gửi” bị từ chối; mã nguồn từ chối theo hộ, người cùng hộ xem được. Tài liệu ghi theo mã nguồn và nêu rõ điểm khác.
- Hạn chế còn lại: BQT / Kế toán không đăng ký xe thay hộ; hộ không còn xe đang gửi thì khoản gửi xe đã lập trong kỳ không tự xóa; tác vụ đầu tháng chỉ lập phí gửi xe khi chính lượt chạy đó lập danh sách phải thu (kỳ đã lập tay từ trước thì bấm nút ở `/thu-ho`); US-28 chưa có AC. US-22 và ảnh đính kèm góp ý (US-33, BL-03) vẫn chưa làm.
- Bản sửa sau commit b638120 (19/12/2026) bỏ hai hạn chế đã ghi trước đó: (1) tác vụ đầu tháng lập phí gửi xe ngay sau khi lập danh sách phải thu và trước khi gửi thông báo thu phí, cùng transaction (MonthlyAutoBillingService gọi ParkingBillingService.generateLenient), nên số tiền trong thông báo đã gồm phí gửi xe; lỗi nghiệp vụ của một hộ chỉ ghi log và đếm vào failedCount; (2) cấu hình đơn giá thu hộ (UC29) từ chối danh mục phí đã dùng cho dịch vụ thu hộ khác, nên hai loại xe không còn chung một danh mục phí và không ghi đè khoản phải thu của nhau (cấu hình đã lưu trước đó không tự chuyển đổi). Có kiểm tra trong MonthlyAutoBillingServiceTest và `us28_parkingBillingAndSlotChange` (H2 chế độ PostgreSQL); chưa kiểm chứng trên PostgreSQL thật và trình duyệt.
- Nguồn sơ đồ đã sửa, ảnh đã xuất lại ngày 19/12/2026: `UC04_DongGop_ThuHo.puml`, `UC05_ThongBao_GopY.puml`, `CL00_DomainModel.puml`, `CL10_SuaChua_GuiXe.puml`, `CP01_Component.puml`, AD 9.37, 9.38, 9.39 và SD 10.37, 10.39, 10.40.
