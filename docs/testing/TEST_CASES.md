# Test case – BlueMoon

> BlueMoon · nhánh sprint_2 · commit 9513525 kèm bản sửa lỗi ngày 22/12/2026 · chạy ngày 22/12/2026. Sinh từ tiêu chí nghiệm thu trong [04_User_Stories_Acceptance_Criteria.md](../UML/01_Requirements/04_User_Stories_Acceptance_Criteria.md) và kết quả chạy bộ test tự động. Kết quả chạy chi tiết: [TEST_REPORT.md](TEST_REPORT.md). Kiểm thử API: [API_TESTING.md](API_TESTING.md).

## 1. Cách đọc

- Mỗi tiêu chí nghiệm thu (AC) ứng với một test case chức năng, mã `TC_US<số>_AC<số>`. US-28 chưa có AC nên có 3 test case viết theo mô tả (`TC_US28_S1..S3`). US-22 chưa làm.
- Cột **Test tự động** ghi test đang kiểm tiêu chí đó: `JUnit` (service, cấu hình backend), `MockMvc+H2` (API tích hợp), `Vitest` (giao diện với API giả lập), `node:test` (hàm tiện ích frontend), `Playwright` (trình duyệt).
- Cột **Kết quả** chỉ ghi **ĐẠT** khi test tự động tương ứng chạy đạt ngày 22/12/2026. **CHƯA THỰC THI** nghĩa là chưa có test tự động và chưa chạy thủ công.
- Tài khoản mẫu và mật khẩu: [account.json](../database/account.json). Dữ liệu mẫu do Flyway nạp khi backend khởi động lần đầu.

## 2. Tổng hợp

| Loại test case | Tổng | Đạt | Không đạt / lỗi | Chưa thực thi | Bị chặn / không áp dụng |
|---|---|---|---|---|---|
| Chức năng | 150 | 129 | 0 | 20 | 1 |
| Giao diện | 34 | 34 | 0 | 0 | 0 |
| Tích hợp | 35 | 34 | 0 | 0 | 1 |

## 3. Kịch bản kiểm thử (34 user story)

| Kịch bản | US | Tên | Vai trò | Màn hình | Số TC | Đạt | Chưa thực thi | Kết quả |
|---|---|---|---|---|---|---|---|---|
| TS-01 | US-01 | Quản lý hộ gia đình | Ban quản trị | /ho-gia-dinh, /ho-gia-dinh/:id | 4 | 3 | 1 | ĐẠT MỘT PHẦN |
| TS-02 | US-02 | Quản lý nhân khẩu trong hộ | Ban quản trị | /ho-gia-dinh/:id, /nhan-khau, /nhan-khau/:id | 5 | 5 | 0 | ĐẠT |
| TS-03 | US-03 | Ghi nhận biến động cư trú | Ban quản trị | /nhan-khau/:id (khung Biến động) | 4 | 4 | 0 | ĐẠT |
| TS-04 | US-04 | Tìm kiếm nhanh hộ và nhân khẩu | Ban quản trị / Kế toán | /tim-kiem | 4 | 2 | 2 | ĐẠT MỘT PHẦN |
| TS-05 | US-05 | Cư dân xem hộ và đề nghị sửa thông tin | Cư dân | /ho-cua-toi, /de-nghi, /duyet-de-nghi | 4 | 4 | 0 | ĐẠT |
| TS-06 | US-06 | Khai báo tạm vắng, tạm trú trực tuyến | Cư dân | /de-nghi, /duyet-de-nghi/:id | 4 | 4 | 0 | ĐẠT |
| TS-07 | US-07 | Cơ quan chức năng tra cứu cư trú | Cơ quan chức năng | /tra-cuu-cu-tru, /tra-cuu-cu-tru/ho/:id, /tra-cuu-cu-tru/nhan-khau/:id | 4 | 4 | 0 | ĐẠT |
| TS-08 | US-08 | Đăng nhập | Mọi người dùng | /dang-nhap | 4 | 3 | 1 | ĐẠT MỘT PHẦN |
| TS-09 | US-09 | Quản lý tài khoản và vai trò | Ban quản trị | /tai-khoan | 4 | 3 | 1 | ĐẠT MỘT PHẦN |
| TS-10 | US-10 | Hồ sơ cá nhân và đổi mật khẩu | Mọi người dùng | /ho-so | 5 | 3 | 2 | ĐẠT MỘT PHẦN |
| TS-11 | US-12 | Tạo và quản lý khoản thu | Kế toán / Ban quản trị | /khoan-thu | 5 | 3 | 2 | ĐẠT MỘT PHẦN |
| TS-12 | US-13 | Tính phí theo diện tích | Kế toán | /khoan-thu (Tính thử phí) | 4 | 2 | 2 | ĐẠT MỘT PHẦN |
| TS-13 | US-14 | Lập danh sách khoản phải thu theo kỳ | Kế toán | /ky-thu, /ky-thu/:id | 5 | 5 | 0 | ĐẠT |
| TS-14 | US-15 | Thu tiền mặt và lập phiếu thu | Kế toán / Ban quản trị | /thu-tien, /phieu-thu, /phieu-thu/:id | 5 | 5 | 0 | ĐẠT |
| TS-15 | US-16 | Theo dõi công nợ theo kỳ | Ban quản trị / Kế toán | /cong-no | 5 | 3 | 2 | ĐẠT MỘT PHẦN |
| TS-16 | US-17 | Cư dân xem công nợ và lịch sử nộp | Cư dân | /cong-no-cua-toi | 5 | 4 | 1 | ĐẠT MỘT PHẦN |
| TS-17 | US-18 | Đợt vận động đóng góp tự nguyện | Ban quản trị (tạo), Kế toán (ghi nhận) | /van-dong, /van-dong/:id | 5 | 4 | 1 | ĐẠT MỘT PHẦN |
| TS-18 | US-21 | Thông tin chuyển khoản và mã QR tĩnh | Cư dân (xem), Ban quản trị (cấu hình) | /chuyen-khoan, /tai-khoan-ngan-hang | 5 | 5 | 0 | ĐẠT |
| TS-19 | US-22 | Xác nhận chuyển khoản theo sao kê | Ban quản trị | – (chưa có) | 1 | 0 | 0 | KHÔNG ÁP DỤNG |
| TS-20 | US-24 | Gửi thông báo thu phí của kỳ | Kế toán / Ban quản trị | /ky-thu/:id (khung Thông báo), /thong-bao-da-gui | 4 | 4 | 0 | ĐẠT |
| TS-21 | US-25 | Gửi nhắc nợ | Kế toán / Ban quản trị | /ky-thu/:id (Nhắc nợ), /thong-bao-da-gui/:id | 4 | 3 | 1 | ĐẠT MỘT PHẦN |
| TS-22 | US-26 | Gửi thông báo chung | Ban quản trị | /thong-bao-da-gui (Soạn thông báo) | 5 | 4 | 1 | ĐẠT MỘT PHẦN |
| TS-23 | US-27 | Cư dân xem thông báo | Cư dân | /thong-bao | 4 | 4 | 0 | ĐẠT |
| TS-24 | US-28 | Quản lý phương tiện và tự động tính phí gửi xe | Ban quản trị / Kế toán | /quan-ly-gui-xe, /thu-ho (Lấy từ đăng ký gửi xe) | 3 | 3 | 0 | ĐẠT |
| TS-25 | US-29 | Nhập khoản thu hộ điện, nước, internet, gửi xe | Kế toán / Ban quản trị | /thu-ho | 6 | 6 | 0 | ĐẠT |
| TS-26 | US-30 | Cư dân đăng ký gửi xe | Cư dân | /gui-xe | 4 | 4 | 0 | ĐẠT |
| TS-27 | US-31 | Cư dân gửi yêu cầu sửa chữa | Cư dân | /sua-chua, /sua-chua/:id | 5 | 5 | 0 | ĐẠT |
| TS-28 | US-32 | Tiếp nhận và xử lý yêu cầu sửa chữa | Ban quản trị / Kế toán | /quan-ly-sua-chua, /quan-ly-sua-chua/:id | 5 | 5 | 0 | ĐẠT |
| TS-29 | US-33 | Góp ý, khiếu nại, đánh giá dịch vụ | Cư dân (gửi), Ban quản trị (xử lý) | /gop-y, /gop-y/:id, /quan-ly-gop-y, /quan-ly-gop-y/:id | 6 | 4 | 2 | ĐẠT MỘT PHẦN |
| TS-30 | US-34 | Tổng quan thu phí | Ban quản trị / Kế toán | /tong-quan-thu-phi, / (dashboard) | 4 | 4 | 0 | ĐẠT |
| TS-31 | US-35 | Báo cáo thu phí và xuất file | Kế toán / Ban quản trị | /bao-cao-thu-phi | 5 | 5 | 0 | ĐẠT |
| TS-32 | US-36 | Thống kê đóng góp và biên bản giao nhận | Ban quản trị (lập), Kế toán (xem) | /van-dong/:id/thong-ke | 5 | 5 | 0 | ĐẠT |
| TS-33 | US-37 | Báo cáo cư trú, biến động, PCCC | Cơ quan chức năng / Ban quản trị | /bao-cao-cu-tru | 4 | 4 | 0 | ĐẠT |
| TS-34 | US-38 | Quản lý danh mục căn hộ | Ban quản trị | /can-ho | 4 | 3 | 1 | ĐẠT MỘT PHẦN |

## 4. Test case chức năng

### US-01 – Quản lý hộ gia đình

As a ban quản trị, I want to thêm mới, cập nhật và ngừng/kích hoạt lại hộ gia đình (mã hộ khẩu, căn hộ, chủ hộ), so that theo dõi chính xác danh sách hộ và lấy diện tích căn hộ làm căn cứ tính phí.

- Vai trò: Ban quản trị. Tài khoản thử: haian. Màn hình: `/ho-gia-dinh, /ho-gia-dinh/:id`.
- Dữ liệu kiểm thử: Căn hộ chưa có hộ: 104 (tầng 1). Mã hộ mới: TEST_104. Chủ hộ: Phạm Thị Thu, 12/03/1990, Nữ, CCCD 001190000104. Dữ liệu trùng: mã hộ 1_101, căn hộ 101 (đã có hộ 1_101).

| Mã TC | Loại | Tên | Tiền điều kiện | Thao tác | Kết quả mong đợi | Test tự động | Kết quả |
|---|---|---|---|---|---|---|---|
| TC_US01_AC1 | Thành công | Thêm hộ thành công | Ban quản trị đã đăng nhập, mã hộ khẩu và số căn hộ chưa tồn tại. | Nhập mã hộ khẩu, chọn căn hộ đã có trong danh mục, nhập thông tin chủ hộ rồi nhấn “Lưu”. | Hệ thống lưu hộ mới và hiển thị trong danh sách hộ. | [JUnit] ApartmentAndHouseholdServiceTest.createHousehold_linksExistingApartment<br>[Vitest] forms.test.jsx › US01 AC1 submits household with selected apartmentId and nested hea… | ĐẠT |
| TC_US01_AC2 | Thất bại | Trùng dữ liệu | Mã hộ khẩu đã tồn tại hoặc căn hộ đã có hộ đang hoạt động. | Ban quản trị nhấn “Lưu”. | Hệ thống từ chối và báo rõ trường bị trùng. | [JUnit] ApartmentAndHouseholdServiceTest.createHousehold_occupiedApartment_throwsDuplicate<br>[Vitest] forms.test.jsx › US01 AC2 maps duplicate code, apartment and nested identity errors | ĐẠT |
| TC_US01_AC3 | Không đủ điều kiện | Không xóa cứng hộ | Hộ đã có nhân khẩu hoặc khoản thu. | Ban quản trị muốn loại hộ khỏi danh sách. | Hệ thống không có thao tác xóa; chỉ cho đổi trạng thái sang “Ngừng hoạt động” (có thể kích hoạt lại). | [Vitest] flows.test.jsx › US01 AC3 allows deactivating household without soft-delete button | ĐẠT |
| TC_US01_AC4 | Hệ thống | Lưu dữ liệu | Ban quản trị thêm, sửa hoặc đổi trạng thái hộ thành công. | Thao tác hoàn tất. | Hệ thống lưu đúng dữ liệu vào CSDL | – | CHƯA THỰC THI |

Test tự động khác của US-01: `[JUnit] ApartmentAndHouseholdServiceTest.updateHousehold_relinksToNewApartment`; `[JUnit] ApartmentAndHouseholdServiceTest.createHousehold_missingApartment_throwsNotFound`; `[Vitest] flows.test.jsx › US01 changes head only through dedicated endpoint`; `[Vitest] forms.test.jsx › US01 rejects invalid household locally`

### US-02 – Quản lý nhân khẩu trong hộ

As a ban quản trị, I want to quản lý danh sách nhân khẩu trong từng hộ (thêm, sửa, xóa mềm, đổi chủ hộ), so that nắm bắt số lượng người thực tế đang cư trú thay vì tra cứu sổ sách thủ công.

- Vai trò: Ban quản trị. Tài khoản thử: haian. Màn hình: `/ho-gia-dinh/:id, /nhan-khau, /nhan-khau/:id`.
- Dữ liệu kiểm thử: Hộ 1_101 (căn 101, chủ hộ Đỗ Thị Mai). Nhân khẩu thêm: Trần Gia Bảo, 05/05/2020, Nam, quan hệ Con. Thiếu dữ liệu: họ tên rỗng; ngày sinh rỗng. Hộ ngừng hoạt động: đổi trạng thái hộ TEST_104 sang INACTIVE trước khi thử.

| Mã TC | Loại | Tên | Tiền điều kiện | Thao tác | Kết quả mong đợi | Test tự động | Kết quả |
|---|---|---|---|---|---|---|---|
| TC_US02_AC1 | Thành công | Thêm nhân khẩu | Hộ đã tồn tại trong hệ thống. | Ban quản trị nhập họ tên, ngày sinh, quan hệ với chủ hộ và lưu. | Nhân khẩu xuất hiện trong danh sách thành viên của hộ. | [Vitest] flows.test.jsx › US02 AC2/AC5 adds member, reloads only current household and update… | ĐẠT |
| TC_US02_AC2 | Thành công | Xem thành viên của hộ | Hộ có nhiều nhân khẩu. | Ban quản trị mở chi tiết hộ. | Hệ thống hiển thị đủ danh sách người đang sinh sống. | [Vitest] flows.test.jsx › US02 AC2/AC5 adds member, reloads only current household and update… | ĐẠT |
| TC_US02_AC3 | Thất bại | Thiếu thông tin bắt buộc | Ban quản trị để trống họ tên hoặc ngày sinh. | Nhấn “Lưu”. | Hệ thống không lưu và báo trường còn thiếu. | [Vitest] forms.test.jsx › US02 AC3 rejects missing name and birth date | ĐẠT |
| TC_US02_AC4 | Không đủ điều kiện | Hộ không còn hoạt động | Hộ đã bị đánh dấu ngừng hoạt động. | Ban quản trị thêm nhân khẩu vào hộ này. | Hệ thống từ chối và báo hộ không còn hoạt động. | [Vitest] flows.test.jsx › US02 AC4 hides add capability for inactive household<br>[Vitest] forms.test.jsx › US02 AC4 blocks inactive households locally | ĐẠT |
| TC_US02_AC5 | Hệ thống | Cập nhật danh sách thành viên | Hộ có nhân khẩu được thêm hoặc xóa. | Thao tác lưu xong. | Hệ thống cập nhật đúng danh sách và số nhân khẩu của hộ, không ảnh hưởng hộ khác. | [Vitest] flows.test.jsx › US02 successful deletion returns to household with refreshed member… | ĐẠT |

### US-03 – Ghi nhận biến động cư trú

As a ban quản trị, I want to ghi nhận các biến động cư trú (chuyển đến, chuyển đi, chuyển hộ, sinh, mất, tạm vắng, tạm trú, trở về) và lưu lại lịch sử, so that dữ liệu cư dân luôn chuẩn xác và sẵn sàng cung cấp cho công an/chính quyền.

- Vai trò: Ban quản trị. Tài khoản thử: haian. Màn hình: `/nhan-khau/:id (khung Biến động)`.
- Dữ liệu kiểm thử: Nhân khẩu đang cư trú: Trần Đình Trọng (hộ 1_101). Tạm vắng 01/01/2027–31/01/2027, lý do Công tác. Sai ngày: 20/01/2027–10/01/2027. Nhân khẩu đã chuyển đi: Lý Quốc Hưng (MOVED_OUT).

| Mã TC | Loại | Tên | Tiền điều kiện | Thao tác | Kết quả mong đợi | Test tự động | Kết quả |
|---|---|---|---|---|---|---|---|
| TC_US03_AC1 | Thành công | Ghi nhận biến động | Nhân khẩu đang thuộc một hộ. | Ban quản trị chọn loại biến động (chuyển đi, sinh, mất, tạm vắng, tạm trú) và nhập ngày hiệu lực. | Tình trạng cư trú được cập nhật và bản ghi biến động được lưu. | [JUnit] ResidentServiceMovementTest.recordMovement_temporaryAbsence_success<br>[Vitest] supplement-flows.test.jsx › US03 records temporary absence, updates resident, and renders immut… | ĐẠT |
| TC_US03_AC2 | Thất bại | Ngày không hợp lệ | Ban quản trị khai báo tạm vắng. | Ngày kết thúc trước ngày bắt đầu. | Hệ thống từ chối và báo lỗi ngày. | [JUnit] ResidentServiceMovementTest.recordMovement_endDateBeforeStartDate_throwsException | ĐẠT |
| TC_US03_AC3 | Không đủ điều kiện | Nhân khẩu không còn cư trú | Nhân khẩu đã được ghi nhận chuyển đi hoặc mất. | Ban quản trị ghi nhận tạm vắng cho nhân khẩu này. | Hệ thống từ chối và báo nhân khẩu không còn cư trú. | [JUnit] ResidentServiceMovementTest.recordMovement_alreadyMovedOut_throwsResidentNotResiding | ĐẠT |
| TC_US03_AC4 | Hệ thống | Xem lịch sử | Nhân khẩu có nhiều lần biến động. | Ban quản trị mở lịch sử biến động. | Hệ thống hiển thị đầy đủ theo thời gian và không cho xóa bản ghi cũ. | [JUnit] ResidentServiceMovementTest.getMovements_returnsListSorted<br>[Vitest] supplement-flows.test.jsx › US03 records temporary absence, updates resident, and renders immut… | ĐẠT |

Test tự động khác của US-03: `[JUnit] ResidentServiceMovementTest.recordMovement_invalidTransition_throwsException`; `[JUnit] ResidentServiceMovementTest.recordMovement_moveOut_deactivatesLinkedAccount`; `[JUnit] ResidentServiceMovementTest.recordMovement_headLeaving_headRequired`; `[JUnit] ResidentServiceMovementTest.recordMovement_headLeaving_withValidNewHead_success`; `[Vitest] supplement-flows.test.jsx › US03 HEAD_REQUIRED preserves data and retries with selected replace…`; `[Vitest] supplement-flows.test.jsx › US03 accountant sees history but cannot record changes`

### US-04 – Tìm kiếm nhanh hộ và nhân khẩu

As a ban quản trị hoặc kế toán, I want to tìm kiếm nhanh hộ gia đình và nhân khẩu theo họ tên (gõ không dấu vẫn tìm được), số căn hộ hoặc mã hộ khẩu, so that xử lý công việc và tra cứu thông tin tức thì.

- Vai trò: Ban quản trị / Kế toán. Tài khoản thử: haian, mailan. Màn hình: `/tim-kiem`.
- Dữ liệu kiểm thử: Từ khóa: 'do thi mai' (không dấu), '101', '1_101'. Không có kết quả: 'zzqq9999'. Quá ngắn: 'a' (dưới 2 ký tự). Nhân khẩu đã chuyển đi: 'Ly Quoc Hung'.

| Mã TC | Loại | Tên | Tiền điều kiện | Thao tác | Kết quả mong đợi | Test tự động | Kết quả |
|---|---|---|---|---|---|---|---|
| TC_US04_AC1 | Thành công | Tìm thấy kết quả | Hệ thống có dữ liệu hộ, nhân khẩu. | Ban quản trị nhập một phần tên, số căn hộ hoặc số hộ khẩu. | Hệ thống trả danh sách khớp trong ≤ 3 giây. | [JUnit] SearchServiceTest.search_all_success<br>[Playwright] supplement.spec.js › supplement: search, movement, fees and billing work at desktop/mobi… | ĐẠT |
| TC_US04_AC2 | Thất bại | Không có kết quả | Từ khóa không khớp dữ liệu nào. | Ban quản trị tìm kiếm. | Hệ thống hiển thị thông báo “Không tìm thấy” thay vì danh sách trống không giải thích. | [JUnit] SearchServiceTest.search_noResults_returnsEmptyTrue<br>[Vitest] supplement-flows.test.jsx › US04 validates keyword, renders empty state and current resident st… | ĐẠT |
| TC_US04_AC3 | Không đủ điều kiện | Không có quyền tìm kiếm | Người dùng chưa đăng nhập hoặc vai trò không được phép tra cứu toàn bộ hộ. | Thực hiện tìm kiếm. | Hệ thống từ chối hoặc chỉ trả dữ liệu thuộc quyền của người dùng. | – | CHƯA THỰC THI |
| TC_US04_AC4 | Hệ thống | Kết quả đúng và đầy đủ | Có hộ đã bị xóa mềm và nhân khẩu đã chuyển đi. | Ban quản trị tìm theo tên. | Hệ thống trả đúng bản ghi khớp kèm tình trạng cư trú hiện tại, không trả bản ghi đã xóa. | – | CHƯA THỰC THI |

Test tự động khác của US-04: `[JUnit] SearchServiceTest.search_keywordTooShort_throwsValidationException`; `[JUnit] SearchServiceTest.search_invalidType_throwsValidationException`; `[JUnit] SearchServiceTest.search_invalidLimit_throwsValidationException`; `[JUnit] SearchServiceTest.search_onlyHousehold_returnsOnlyHouseholds`; `[Vitest] supplement-flows.test.jsx › US04 discards stale search results after a newer query`

### US-05 – Cư dân xem hộ và đề nghị sửa thông tin

As a cư dân, I want to xem thông tin hộ của mình và gửi đề nghị chỉnh sửa thông tin cá nhân, nhân khẩu, so that dữ liệu luôn chuẩn xác mà không cần đến gặp trực tiếp Ban quản trị.

- Vai trò: Cư dân. Tài khoản thử: vanan (hộ 2_207). Màn hình: `/ho-cua-toi, /de-nghi, /duyet-de-nghi`.
- Dữ liệu kiểm thử: Cư dân vanan – hộ 2_207, căn 207. Sửa số điện thoại thành 0987654321. Sai: ngày sinh 01/01/2030; họ tên rỗng. Hộ khác: 1_101. BQT duyệt: haian; lý do từ chối: 'Thiếu giấy tờ đối chiếu'.

| Mã TC | Loại | Tên | Tiền điều kiện | Thao tác | Kết quả mong đợi | Test tự động | Kết quả |
|---|---|---|---|---|---|---|---|
| TC_US05_AC1 | Thành công | Gửi đề nghị sửa | Cư dân đã đăng nhập và đang xem hộ của mình. | Cư dân sửa thông tin (tên, ngày sinh, thành viên...) và nhấn “Gửi đề nghị”. | Đề nghị ở trạng thái “Chờ duyệt”, dữ liệu gốc chưa thay đổi. | [JUnit] ResidentRequestServiceTest.submit_profileUpdate_valid_createsPendingRequest<br>[Vitest] resident-request-flows.test.jsx › US05 prefilled form blocks no-change then submits all six fields wi…<br>[Playwright] resident-requests.spec.js › US05 resident submits and cancels a request on desktop/mobile | ĐẠT |
| TC_US05_AC2 | Thất bại | Dữ liệu không hợp lệ | Cư dân đang soạn đề nghị sửa. | Nhập ngày sinh ở tương lai hoặc để trống họ tên rồi gửi. | Hệ thống từ chối và báo trường không hợp lệ. | [JUnit] ResidentRequestServiceTest.submit_profileUpdate_invalidFields_throwsValidation | ĐẠT |
| TC_US05_AC3 | Không đủ điều kiện | Giới hạn quyền xem | Cư dân đăng nhập. | Cư dân cố truy cập hộ khác. | Hệ thống từ chối truy cập. | [JUnit] ResidentRequestServiceTest.getMine_otherUserRequest_throwsNotFound<br>[Vitest] resident-request-flows.test.jsx › resident cannot access another household or the BQT queue | ĐẠT |
| TC_US05_AC4 | Hệ thống | Ban quản trị duyệt | Có đề nghị chờ duyệt. | Ban quản trị chọn “Duyệt” (hoặc “Từ chối” kèm lý do). | Duyệt thì dữ liệu được cập nhật, từ chối thì dữ liệu giữ nguyên; cư dân thấy kết quả. | [JUnit] ResidentRequestServiceTest.approve_profileUpdate_updatesOnlyChangedFields<br>[JUnit] ResidentRequestServiceTest.reject_pendingRequest_setsRejectedStatus<br>[Vitest] resident-request-flows.test.jsx › BQT sees diff, must enter rejection reason, and result contains reason | ĐẠT |

Test tự động khác của US-05: `[JUnit] ResidentRequestServiceTest.submit_profileUpdate_noChanges_throwsNoChanges`; `[JUnit] ResidentRequestServiceTest.submit_whenPendingExists_throwsConflict`; `[JUnit] ResidentRequestServiceTest.approve_profileUpdate_whenOutdated_throwsConflict`; `[JUnit] ResidentRequestServiceTest.cancel_alreadyDecided_throwsConflict`; `[JUnit] ResidentRequestServiceTest.getMyHousehold_returnsHouseholdData`

### US-06 – Khai báo tạm vắng, tạm trú trực tuyến

As a cư dân, I want to gửi tờ khai tạm vắng, tạm trú trực tuyến cho Ban quản trị phê duyệt, so that tiết kiệm thời gian đi lại làm thủ tục.

- Vai trò: Cư dân. Tài khoản thử: vanan (hộ 2_207). Màn hình: `/de-nghi, /duyet-de-nghi/:id`.
- Dữ liệu kiểm thử: Tạm vắng: nhân khẩu Nguyễn Văn An, 05/01/2027–20/01/2027, lý do Về quê. Tạm trú: khách Lê Minh Khang, 10/08/1995, Nam, 05/01/2027–05/02/2027. Thiếu: bỏ trống Từ ngày. Nhân khẩu hộ khác: residentId = 1 (Đỗ Thị Mai, hộ 1_101).

| Mã TC | Loại | Tên | Tiền điều kiện | Thao tác | Kết quả mong đợi | Test tự động | Kết quả |
|---|---|---|---|---|---|---|---|
| TC_US06_AC1 | Thành công | Khai báo hợp lệ | Cư dân đã đăng nhập. | Nhập loại khai báo (tạm vắng/tạm trú), thời gian, người liên quan và gửi. | Khai báo ở trạng thái “Chờ duyệt”. | [JUnit] ResidentRequestServiceTest.submit_temporaryAbsence_valid_createsPendingRequest<br>[JUnit] ResidentRequestServiceTest.submit_temporaryResidence_valid_createsPendingRequest | ĐẠT |
| TC_US06_AC2 | Thất bại | Thiếu thông tin | Cư dân bỏ trống thời gian. | Nhấn gửi. | Hệ thống không gửi và báo trường còn thiếu. | [JUnit] ResidentRequestServiceTest.submit_temporaryAbsence_missingDates_throwsValidation<br>[Vitest] resident-request-flows.test.jsx › US06 missing dates never submits; server field errors map to the form | ĐẠT |
| TC_US06_AC3 | Không đủ điều kiện | Nhân khẩu không thuộc hộ | Cư dân đã đăng nhập. | Khai báo tạm vắng cho người không thuộc hộ mình. | Hệ thống từ chối khai báo. | [JUnit] ResidentRequestServiceTest.submit_otherHouseholdResident_throwsForbidden | ĐẠT |
| TC_US06_AC4 | Hệ thống | Duyệt khai báo | Khai báo đang chờ duyệt. | Ban quản trị duyệt. | Hệ thống ghi vào lịch sử biến động nhân khẩu (liên kết US-03). | [JUnit] ResidentRequestServiceTest.approve_temporaryAbsence_callsRecordMovement<br>[JUnit] ResidentRequestServiceTest.approve_temporaryResidence_callsCreateResident<br>[Playwright] resident-requests.spec.js › US06 BQT approves a guest and opens resulting resident history | ĐẠT |

Test tự động khác của US-06: `[Vitest] resident-request-flows.test.jsx › US06 guest request sends person, not residentId; repeated click sen…`; `[Vitest] resident-request-flows.test.jsx › approved absence provides link to resident history`

### US-07 – Cơ quan chức năng tra cứu cư trú

As a cơ quan chức năng, I want to tra cứu và xác thực thông tin cư trú của cư dân ở chế độ chỉ xem khi được cấp quyền, so that phục vụ quản lý nhân khẩu và đảm bảo an ninh trật tự.

- Vai trò: Cơ quan chức năng. Tài khoản thử: vanthang. Màn hình: `/tra-cuu-cu-tru, /tra-cuu-cu-tru/ho/:id, /tra-cuu-cu-tru/nhan-khau/:id`.
- Dữ liệu kiểm thử: Từ khóa: CCCD 001188056789 (Đỗ Thị Mai), mã hộ 1_101, số căn 101. Không tồn tại: mã hộ 9_999. Vai trò khác: mailan (Kế toán), vanan (Cư dân).

| Mã TC | Loại | Tên | Tiền điều kiện | Thao tác | Kết quả mong đợi | Test tự động | Kết quả |
|---|---|---|---|---|---|---|---|
| TC_US07_AC1 | Thành công | Xem và xác thực | Cơ quan chức năng có tài khoản được cấp quyền. | Tìm hộ hoặc nhân khẩu cần rà soát. | Hệ thống hiển thị thông tin cư trú ở chế độ chỉ xem. | [JUnit] AuthorityServiceTest.verify_byIdentityNumber_returnsMatchingResident<br>[JUnit] AuthorityServiceTest.getHousehold_success_returnsHeadAndResidents<br>[Vitest] sprint2-flows.test.jsx › US07 authority looks up residence and opens the read-only household… | ĐẠT |
| TC_US07_AC2 | Thất bại | Không tìm thấy hộ | Cơ quan chức năng đã đăng nhập. | Tìm mã hộ khẩu không tồn tại. | Hệ thống báo không tìm thấy, không hiển thị dữ liệu của hộ khác. | [JUnit] AuthorityServiceTest.getHousehold_notFound_throws404<br>[Vitest] sprint2-flows.test.jsx › US07 AC2/AC3 short keyword is blocked and not-found shows a clear e… | ĐẠT |
| TC_US07_AC3 | Không đủ điều kiện | Không có quyền | Người dùng không thuộc vai trò cơ quan chức năng. | Truy cập chức năng này. | Hệ thống từ chối. | [Vitest] sprint2-flows.test.jsx › US07 non-authority roles cannot open the lookup | ĐẠT |
| TC_US07_AC4 | Hệ thống | Ghi log | Cơ quan chức năng vừa xem thông tin. | Phiên xem kết thúc. | Hệ thống ghi log gồm người xem, thời điểm, dữ liệu đã xem. | [MockMvc+H2] ReportingApiIntegrationTest.us07_authorityLookupByIdentityNumberIsLogged | ĐẠT |

Test tự động khác của US-07: `[JUnit] AuthorityServiceTest.verify_shortKeyword_throwsValidation`; `[JUnit] AuthorityServiceTest.getResident_success_returnsMovements`

### US-08 – Đăng nhập

As a người dùng, I want to đăng nhập bằng tài khoản và mật khẩu được cấp, so that bảo vệ thông tin và chỉ người có thẩm quyền mới truy cập được hệ thống.

- Vai trò: Mọi người dùng. Tài khoản thử: haian, mailan, vanan, vanthang. Màn hình: `/dang-nhap`.
- Dữ liệu kiểm thử: Hợp lệ: haian / mật khẩu trong docs/database/account.json. Sai mật khẩu: haian / 'saimatkhau'. Không tồn tại: 'khongco'. Bị khóa: quochung (is_active = false).

| Mã TC | Loại | Tên | Tiền điều kiện | Thao tác | Kết quả mong đợi | Test tự động | Kết quả |
|---|---|---|---|---|---|---|---|
| TC_US08_AC1 | Thành công | Đăng nhập thành công | Người dùng có tài khoản hợp lệ, không bị khóa. | Nhập đúng tài khoản, mật khẩu và nhấn “Đăng nhập”. | Hệ thống cho phép đăng nhập và chuyển vào giao diện đúng vai trò. | [Vitest] flows.test.jsx › US08 AC1 verifies /me before entering role-specific pages<br>[Playwright] smoke.spec.js › built app: login, responsive list, modal focus and session logout | ĐẠT |
| TC_US08_AC2 | Thất bại | Đăng nhập thất bại | Tài khoản tồn tại. | Nhập sai mật khẩu. | Hệ thống từ chối và báo “Sai tài khoản hoặc mật khẩu”. | [Vitest] flows.test.jsx › US08 AC2 invalid credentials do not show expired-token notice<br>[Vitest] http.test.js › does not expire the session on invalid login and hides enumeration … | ĐẠT |
| TC_US08_AC3 | Không đủ điều kiện | Không xác thực được người dùng | Tài khoản không tồn tại hoặc bị khóa. | Người dùng đăng nhập. | Hệ thống từ chối với cùng thông báo “Sai tài khoản hoặc mật khẩu”, không tiết lộ tài khoản có tồn tại hay đang bị khóa. | [Vitest] http.test.js › does not expire the session on invalid login and hides enumeration … | ĐẠT |
| TC_US08_AC4 | Hệ thống | Nhận diện đúng người dùng | Hệ thống nhận yêu cầu đăng nhập bằng mật khẩu. | Đối chiếu mật khẩu với thông tin xác thực (mật khẩu đã băm) của tài khoản. | Hệ thống xác định đúng tài khoản liên kết và chỉ xác thực thành công khi kết quả đối chiếu khớp. | – | CHƯA THỰC THI |

Test tự động khác của US-08: `[Vitest] flows.test.jsx › US08 expires an idle session at stored expiry and clears data on lo…`; `[Vitest] flows.test.jsx › US08 explicitly logs out and clears the session`; `[Vitest] flows.test.jsx › US08 AC3 allows B to log in after A fails login`; `[Playwright] smoke.spec.js › built app: direct protected route requires login`

### US-09 – Quản lý tài khoản và vai trò

As a ban quản trị, I want to cấp tài khoản, gán vai trò, khóa/mở khóa và đặt lại mật khẩu, so that mỗi cá nhân chỉ thao tác trong phạm vi trách nhiệm được giao.

- Vai trò: Ban quản trị. Tài khoản thử: haian. Màn hình: `/tai-khoan`.
- Dữ liệu kiểm thử: Tài khoản mới: username 'test_kt01', họ tên 'Kế toán thử', vai trò ACCOUNTANT, mật khẩu tạm tối thiểu 6 ký tự. Trùng: username 'mailan'. Cư dân kiểm tra phân quyền: vanan.

| Mã TC | Loại | Tên | Tiền điều kiện | Thao tác | Kết quả mong đợi | Test tự động | Kết quả |
|---|---|---|---|---|---|---|---|
| TC_US09_AC1 | Thành công | Cấp tài khoản | Ban quản trị đã đăng nhập. | Nhập thông tin người dùng, chọn vai trò (ban quản trị, kế toán, cư dân, cơ quan chức năng) và lưu. | Tài khoản được tạo với đúng quyền của vai trò. | [Vitest] flows.test.jsx › US09 AC1 creates account with multiple roles and chosen resident th… | ĐẠT |
| TC_US09_AC2 | Thất bại | Trùng tên đăng nhập | Tên đăng nhập đã tồn tại. | Ban quản trị tạo tài khoản mới cùng tên. | Hệ thống từ chối và yêu cầu đổi tên. | [Vitest] forms.test.jsx › US09 AC2 displays duplicate username beside field | ĐẠT |
| TC_US09_AC3 | Không đủ điều kiện | Phân quyền hiệu lực | Cư dân đăng nhập. | Mở các chức năng nghiệp vụ (tạo khoản thu, sửa hộ). | Hệ thống ẩn hoặc từ chối chức năng ngoài quyền. | [Vitest] flows.test.jsx › US09 AC3 resident cannot open BQT routes or fetch users<br>[node:test] permissions.test.mjs › 2 kiểm tra ma trận quyền | ĐẠT |
| TC_US09_AC4 | Hệ thống | Lưu tài khoản an toàn | Tài khoản mới được tạo. | Lưu tài khoản. | Mật khẩu được lưu dạng băm, không lưu thô, và hệ thống ghi log việc cấp tài khoản. | – | CHƯA THỰC THI |

Test tự động khác của US-09: `[JUnit] MeServiceTest.updateUserStatus_rejectsLockingOwnAccount`; `[JUnit] MeServiceTest.resetPassword_rejectsResettingOwnPassword`; `[Vitest] flows.test.jsx › US09 prevents BQT self-lockout and self-removal of BQT role`; `[Vitest] flows.test.jsx › US09 updates another account roles and status using dedicated endpo…`

### US-10 – Hồ sơ cá nhân và đổi mật khẩu

As a người dùng, I want to xem, sửa thông tin cá nhân và chủ động đổi mật khẩu, so that nâng cao tính bảo mật cho tài khoản cá nhân.

- Vai trò: Mọi người dùng. Tài khoản thử: mailan. Màn hình: `/ho-so`.
- Dữ liệu kiểm thử: Sửa hồ sơ: họ tên 'Hoàng Mai Lan A', điện thoại 0902000099. Đổi mật khẩu: mật khẩu cũ đúng + mật khẩu mới hợp lệ; mật khẩu cũ sai 'saimatkhau'. Sau khi thử phải đổi lại mật khẩu ban đầu.

| Mã TC | Loại | Tên | Tiền điều kiện | Thao tác | Kết quả mong đợi | Test tự động | Kết quả |
|---|---|---|---|---|---|---|---|
| TC_US10_AC1 | Thành công | Sửa thông tin cá nhân | Người dùng đã đăng nhập. | Sửa thông tin của chính mình và lưu. | Hệ thống cập nhật và hiển thị thông tin mới. | [JUnit] MeServiceTest.updateProfile_updatesFullNameEmailAndPhoneWithAppUserPrincipal<br>[Vitest] flows.test.jsx › US10 AC1 submits only own editable fields and displays updated name | ĐẠT |
| TC_US10_AC2 | Thành công | Đổi mật khẩu thành công | Người dùng nhập đúng mật khẩu cũ. | Nhập mật khẩu mới hợp lệ và xác nhận. | Hệ thống lưu mật khẩu mới dạng băm, lần đăng nhập sau dùng mật khẩu mới. | [JUnit] MeServiceTest.changePassword_updatesHashClearsMustChangeAndSetsPasswordChangedAt | ĐẠT |
| TC_US10_AC3 | Thất bại | Sai mật khẩu cũ | Người dùng nhập sai mật khẩu cũ. | Nhấn “Đổi mật khẩu”. | Hệ thống từ chối, mật khẩu không đổi. | [JUnit] MeServiceTest.changePassword_rejectsWrongOldPassword | ĐẠT |
| TC_US10_AC4 | Không đủ điều kiện | Không sửa thông tin người khác | Người dùng đã đăng nhập. | Cố sửa thông tin hoặc mật khẩu của tài khoản khác. | Hệ thống từ chối. | – | CHƯA THỰC THI |
| TC_US10_AC5 | Hệ thống | Mật khẩu mới có hiệu lực | Người dùng vừa đổi mật khẩu thành công. | Đăng nhập lại bằng mật khẩu cũ. | Hệ thống từ chối, chỉ chấp nhận mật khẩu mới. | – | CHƯA THỰC THI |

Test tự động khác của US-10: `[JUnit] MeServiceTest.updateProfile_rejectsDuplicateEmail`; `[Vitest] must-change-password.test.jsx › tài khoản dùng mật khẩu tạm bị chuyển về tab đổi mật khẩu`

### US-12 – Tạo và quản lý khoản thu

As a kế toán hoặc ban quản trị, I want to tạo khoản thu bắt buộc hoặc tự nguyện kèm phương thức tính, đơn giá, chu kỳ và hạn nộp, so that thu đúng kỳ, đúng đối tượng và thuận tiện khi theo dõi.

- Vai trò: Kế toán / Ban quản trị. Tài khoản thử: mailan. Màn hình: `/khoan-thu`.
- Dữ liệu kiểm thử: Khoản bắt buộc: mã FEE-TEST, tên 'Phí bảo trì thử', PER_AREA, đơn giá 2.000, hằng tháng, hạn nộp ngày 28. Sai: đơn giá 0; hạn nộp 31. Khoản đã phát sinh công nợ: FEE-QL (Phí quản lý chung cư). Khoản tự nguyện: mã FEE-TN-TEST.

| Mã TC | Loại | Tên | Tiền điều kiện | Thao tác | Kết quả mong đợi | Test tự động | Kết quả |
|---|---|---|---|---|---|---|---|
| TC_US12_AC1 | Thành công | Tạo khoản thu bắt buộc | Kế toán đã đăng nhập. | Nhập mã, tên, loại “bắt buộc”, phương thức tính (theo m²/cố định/nhập tay), đơn giá, chu kỳ, ngày hạn nộp và lưu. | Khoản thu được tạo ở trạng thái đang áp dụng và được dùng khi lập danh sách thu cho toàn bộ hộ. | – | CHƯA THỰC THI |
| TC_US12_AC2 | Thất bại | Thông tin khoản thu không hợp lệ | Kế toán đang tạo khoản thu. | Nhập đơn giá ≤ 0 (với khoản theo m²/cố định) hoặc ngày hạn nộp ngoài 1–28 rồi lưu. | Hệ thống từ chối và báo trường không hợp lệ. | – | CHƯA THỰC THI |
| TC_US12_AC3 | Không đủ điều kiện | Khoản đã phát sinh công nợ | Khoản thu đã có hộ nộp tiền. | Kế toán muốn xóa hoặc đổi phương thức tính/chu kỳ. | Hệ thống không cung cấp thao tác xóa; chỉ cho ngừng áp dụng; từ chối đổi phương thức tính/chu kỳ. | [Vitest] supplement-flows.test.jsx › US12 locks in-use fields but allows price change | ĐẠT |
| TC_US12_AC4 | Hệ thống | Khoản tự nguyện | Kế toán tạo khoản thu loại “tự nguyện”. | Một hộ không đóng. | Hộ đó không bị tính nợ. | [Vitest] supplement-flows.test.jsx › US12 creates a voluntary category without fee, due day or debt fields | ĐẠT |
| TC_US12_AC5 | Hệ thống | Đổi đơn giá | Khoản thu đã có hóa đơn kỳ trước. | Kế toán đổi đơn giá. | Đơn giá mới chỉ áp dụng cho kỳ sau, kỳ cũ giữ nguyên. | [Vitest] supplement-flows.test.jsx › US12 locks in-use fields but allows price change | ĐẠT |

Test tự động khác của US-12: `[Vitest] supplement-flows.test.jsx › US12 duplicate code stays on form with field error and preserves input`

### US-13 – Tính phí theo diện tích

As a kế toán, I want hệ thống tự động tính phí dịch vụ và phí quản lý theo diện tích từng căn hộ, so that loại bỏ công đoạn tính toán thủ công và tránh nhầm lẫn số liệu.

- Vai trò: Kế toán. Tài khoản thử: mailan. Màn hình: `/khoan-thu (Tính thử phí)`.
- Dữ liệu kiểm thử: FEE-QL đơn giá 7.000 đ/m², hộ 1_101 căn 101 diện tích 92 m² → 644.000 đ. Ví dụ theo AC: 60 m² × 7.000 = 420.000 đ. FEE-DV đơn giá 5.000 đ/m², đổi thử trong khoảng 2.500–16.500.

| Mã TC | Loại | Tên | Tiền điều kiện | Thao tác | Kết quả mong đợi | Test tự động | Kết quả |
|---|---|---|---|---|---|---|---|
| TC_US13_AC1 | Thành công | Tính đúng theo diện tích | Đơn giá phí quản lý 7.000 đồng/m², căn hộ 60 m². | Hệ thống tính phí tháng. | Số tiền là 420.000 đồng, không làm tròn sai lệch. | [Vitest] supplement-flows.test.jsx › US13 displays server formula and exact amount; missing area links t… | ĐẠT |
| TC_US13_AC2 | Thất bại | Thiếu diện tích | Hộ chưa có diện tích. | Hệ thống tính phí. | Hệ thống bỏ qua hộ đó và báo danh sách hộ thiếu dữ liệu. | [Vitest] supplement-flows.test.jsx › US13 displays server formula and exact amount; missing area links t… | ĐẠT |
| TC_US13_AC3 | Không đủ điều kiện | Không có quyền đổi đơn giá | Người dùng không phải kế toán hoặc Ban quản trị. | Cố đổi đơn giá. | Hệ thống từ chối. | – | CHƯA THỰC THI |
| TC_US13_AC4 | Hệ thống | Đơn giá thay đổi được | Kế toán cập nhật đơn giá phí dịch vụ trong khoảng 2.500 đến 16.500 đồng/m². | Hệ thống tính kỳ tiếp theo. | Phí được tính theo đơn giá mới mà không cần sửa mã nguồn. | – | CHƯA THỰC THI |

### US-14 – Lập danh sách khoản phải thu theo kỳ

As a kế toán, I want to tự động lập danh sách các khoản phải thu hằng tháng cho toàn bộ căn hộ, so that sẵn sàng số liệu thu phí đầu kỳ nhanh chóng.

- Vai trò: Kế toán. Tài khoản thử: mailan (lập), haian (đóng/mở kỳ). Màn hình: `/ky-thu, /ky-thu/:id`.
- Dữ liệu kiểm thử: Kỳ có sẵn: PERIOD-202612 (01–31/12/2026, OPEN, đã lập 146 khoản phải thu). Kỳ mới: PERIOD-202701 (01–31/01/2027). Tự động: cron 0 0 0 1 * * giờ Asia/Ho_Chi_Minh.

| Mã TC | Loại | Tên | Tiền điều kiện | Thao tác | Kết quả mong đợi | Test tự động | Kết quả |
|---|---|---|---|---|---|---|---|
| TC_US14_AC1 | Thành công | Lập danh sách tháng | Đã có khoản thu bắt buộc đang hiệu lực. | Kế toán chọn kỳ thu và nhấn “Lập danh sách”. | Hệ thống sinh khoản cần thu cho tất cả hộ trong ≤ 10 giây. | [Vitest] supplement-flows.test.jsx › US14 previews skipped households before generating once and showing… | ĐẠT |
| TC_US14_AC2 | Thất bại | Không tạo trùng | Kỳ thu đó đã được lập danh sách. | Kế toán lập lại. | Hệ thống cảnh báo và không tạo bản ghi trùng. | [Vitest] supplement-flows.test.jsx › US14 ALREADY_GENERATED switches to receivables without a second POST | ĐẠT |
| TC_US14_AC3 | Không đủ điều kiện | Chưa có khoản thu hiệu lực | Chưa có khoản thu bắt buộc nào đang hiệu lực. | Kế toán nhấn “Lập danh sách”. | Hệ thống không lập và báo cần tạo khoản thu trước. | [Vitest] supplement-flows.test.jsx › US14 NO_ACTIVE_FEE gives a path to create fees | ĐẠT |
| TC_US14_AC4 | Hệ thống | Tính đúng từng hộ | Danh sách tháng đã lập. | Kế toán mở chi tiết một hộ. | Số tiền của hộ đúng theo diện tích và đơn giá của kỳ, đơn giá áp dụng được lưu kèm. | [JUnit] BillingPeriodServiceTest.getReceivables_success<br>[Vitest] supplement-flows.test.jsx › US14 previews skipped households before generating once and showing… | ĐẠT |
| TC_US14_AC5 | Hệ thống | Tự lập kỳ hằng tháng | Danh mục khoản thu (bảng fee_category) có ít nhất một khoản bắt buộc đang áp dụng, chu kỳ hằng tháng. | Đến 00:00 ngày 1 hằng tháng (giờ Việt Nam). | Hệ thống tự tạo kỳ PERIOD-yyyyMM (nếu chưa có), lập khoản phải thu cho mọi khoản thu đó trong fee_category (tính theo diện tích hoặc mức cố định), lập phí gửi xe cho hộ có xe và phát thông báo thu phí một lần. | [JUnit] MonthlyAutoBillingServiceTest.runForMonth_createsPeriod_generatesAllMonthlyFixedAndAreaFees_andSendsNotices<br>[JUnit] MonthlyAutoBillingServiceTest.runForMonth_alreadyGeneratedAndNotified_isIdempotent<br>[JUnit] MonthlyAutoBillingServiceTest.runForMonth_noMatchingFees_doesNotMarkGeneratedOrNotify | ĐẠT |

Test tự động khác của US-14: `[JUnit] BillingPeriodServiceTest.getReceivables_withFilters`; `[Vitest] supplement-flows.test.jsx › US14 creates a monthly period using exact month boundaries`; `[Vitest] supplement-flows.test.jsx › US14 BQT closes generated period only after confirmation`; `[Vitest] supplement-flows.test.jsx › US14 accountant cannot close or reopen a period`; `[Vitest] supplement-flows.test.jsx › US14 timeout after a committed generation reconciles to existing re…`

### US-15 – Thu tiền mặt và lập phiếu thu

As a kế toán hoặc ban quản trị, I want to ghi nhận tiền mặt nộp tại quầy (số tiền từng khoản, ngày thu), lập phiếu thu và cập nhật công nợ ngay, so that số liệu luôn chuẩn xác và có chứng từ đối chiếu.

- Vai trò: Kế toán / Ban quản trị. Tài khoản thử: mailan. Màn hình: `/thu-tien, /phieu-thu, /phieu-thu/:id`.
- Dữ liệu kiểm thử: Hộ còn nợ trong PERIOD-202612 (chọn ở /cong-no). Nộp đủ: bằng số còn thiếu. Nộp một phần: 200.000 trên khoản 420.000 → còn 220.000. Sai: 0; -1; 'abc'; lớn hơn số còn thiếu. Kỳ đã đóng: đóng thử một kỳ bằng tài khoản haian.

| Mã TC | Loại | Tên | Tiền điều kiện | Thao tác | Kết quả mong đợi | Test tự động | Kết quả |
|---|---|---|---|---|---|---|---|
| TC_US15_AC1 | Thành công | Nộp đủ | Hộ còn khoản cần thu. | Kế toán nhập số tiền bằng số cần đóng, ngày nộp và lưu. | Khoản được đánh dấu “Đã nộp”, còn thiếu bằng 0. | [JUnit] PaymentServiceTest.payCash_fullAndPartialPayment_success<br>[Vitest] sprint2-flows.test.jsx › US15 AC1/AC2/AC5 records a cash payment with expectedVersion and op… | ĐẠT |
| TC_US15_AC2 | Thành công | Nộp một phần | Hộ cần đóng 420.000 đồng. | Kế toán ghi nhận 200.000 đồng. | Hệ thống ghi số tiền, ngày và hiển thị còn thiếu 220.000 đồng. | [JUnit] PaymentServiceTest.payCash_fullAndPartialPayment_success<br>[Vitest] sprint2-flows.test.jsx › US15 AC1/AC2/AC5 records a cash payment with expectedVersion and op… | ĐẠT |
| TC_US15_AC3 | Thất bại | Số tiền không hợp lệ | Kế toán nhập số tiền ≤ 0 hoặc không phải số. | Nhấn “Lưu”. | Hệ thống từ chối và báo lỗi. | [JUnit] PaymentServiceTest.payCash_overpayment_throwsInvalidPaymentAmount<br>[Vitest] sprint2-flows.test.jsx › US15 AC3 amount above outstanding is rejected before calling the se… | ĐẠT |
| TC_US15_AC4 | Không đủ điều kiện | Kỳ thu đã khóa | Kỳ thu đã đóng sổ. | Kế toán ghi nhận khoản nộp cho kỳ đó. | Hệ thống từ chối ghi nhận và báo kỳ thu đã đóng (muốn ghi phải mở lại kỳ). | [JUnit] PaymentServiceTest.payCash_periodClosed_throwsPeriodClosed<br>[Vitest] sprint2-flows.test.jsx › US15 AC4 closed billing period is reported | ĐẠT |
| TC_US15_AC5 | Hệ thống | Ghi đồng thời | Hai người ghi nhận cùng khoản nộp một lúc. | Cả hai lưu. | Hệ thống chỉ ghi một lần, người sau nhận cảnh báo trùng. | [JUnit] PaymentServiceTest.payCash_versionMismatch_throwsVersionConflict<br>[Vitest] sprint2-flows.test.jsx › US15 AC5 version conflict reloads debts instead of overwriting | ĐẠT |

Test tự động khác của US-15: `[JUnit] PaymentServiceTest.payCash_inactiveHousehold_throwsHouseholdInactive`; `[JUnit] ReceivableResponseTest.from_treatsMissingPaidAmountAsZero`

### US-16 – Theo dõi công nợ theo kỳ

As a ban quản trị hoặc kế toán, I want to theo dõi danh sách hộ đã nộp, nộp một phần, chưa nộp và quá hạn trong kỳ, so that đôn đốc và nhắc nhở đúng đối tượng.

- Vai trò: Ban quản trị / Kế toán. Tài khoản thử: haian, mailan. Màn hình: `/cong-no`.
- Dữ liệu kiểm thử: Kỳ PERIOD-202612. Bộ lọc trạng thái: Đã nộp, Nộp một phần, Chưa nộp, Quá hạn. Kỳ chưa lập danh sách: PERIOD-202701 vừa tạo. Cư dân: vanan.

| Mã TC | Loại | Tên | Tiền điều kiện | Thao tác | Kết quả mong đợi | Test tự động | Kết quả |
|---|---|---|---|---|---|---|---|
| TC_US16_AC1 | Thành công | Xem trạng thái tháng | Kỳ thu đã được lập danh sách. | Ban quản trị chọn kỳ cần xem. | Hệ thống hiển thị từng hộ với trạng thái đã nộp, nộp một phần, chưa nộp hoặc quá hạn. | [JUnit] DebtTrackingServiceTest.getHouseholdDebts_and_summary_aggregatesCorrectly<br>[Vitest] sprint2-flows.test.jsx › US16 tracks paid, partial and unpaid households with summary | ĐẠT |
| TC_US16_AC2 | Thành công | Lọc | Danh sách đã hiển thị. | Ban quản trị lọc “Chưa đóng”. | Chỉ các hộ chưa đóng khoản bắt buộc được hiển thị. | – | CHƯA THỰC THI |
| TC_US16_AC3 | Thất bại | Kỳ chưa lập danh sách | Kỳ thu chưa lập danh sách. | Ban quản trị chọn kỳ đó. | Hệ thống báo chưa có dữ liệu. | [JUnit] DebtTrackingServiceTest.getHouseholdDebts_notGenerated_throwsPeriodNotGenerated<br>[Vitest] sprint2-flows.test.jsx › US16 AC3 period without generated list shows guidance | ĐẠT |
| TC_US16_AC4 | Không đủ điều kiện | Không có quyền xem toàn bộ | Người dùng là cư dân. | Mở danh sách công nợ toàn bộ hộ. | Hệ thống từ chối. | [Vitest] sprint2-flows.test.jsx › US16 AC4 resident cannot open debt tracking or cash collection | ĐẠT |
| TC_US16_AC5 | Hệ thống | Khoản tự nguyện | Hộ không đóng khoản tự nguyện. | Ban quản trị xem danh sách nợ. | Hộ không bị liệt kê là còn nợ vì khoản này. | – | CHƯA THỰC THI |

### US-17 – Cư dân xem công nợ và lịch sử nộp

As a cư dân, I want to xem chi tiết công nợ và lịch sử các khoản đã nộp/chưa nộp của hộ mình, so that chủ động nắm bắt nghĩa vụ tài chính và nộp phí đúng hạn.

- Vai trò: Cư dân. Tài khoản thử: vanan (hộ 2_207). Màn hình: `/cong-no-cua-toi`.
- Dữ liệu kiểm thử: Cư dân vanan – hộ 2_207. Lọc theo trạng thái khoản phải thu. Phiếu thu của hộ khác: lấy id phiếu thu của hộ 1_101 từ /phieu-thu (tài khoản mailan).

| Mã TC | Loại | Tên | Tiền điều kiện | Thao tác | Kết quả mong đợi | Test tự động | Kết quả |
|---|---|---|---|---|---|---|---|
| TC_US17_AC1 | Thành công | Xem công nợ | Cư dân đã đăng nhập. | Mở mục công nợ. | Hệ thống hiển thị các khoản phải đóng, đã đóng, còn nợ của hộ mình. | [JUnit] MeFinanceServiceTest.getMyReceivables_and_summary_returnsOwnHouseholdOnly<br>[Vitest] sprint2-flows.test.jsx › US17 resident sees own summary, receivables and payment history | ĐẠT |
| TC_US17_AC2 | Thành công | Lọc đã nộp, chưa nộp | Hộ có nhiều khoản phí. | Cư dân lọc theo trạng thái. | Hệ thống chỉ hiển thị khoản theo trạng thái chọn. | – | CHƯA THỰC THI |
| TC_US17_AC3 | Thất bại | Bộ lọc không có kết quả | Hộ không có khoản nào ở trạng thái đã chọn. | Cư dân lọc theo trạng thái. | Hệ thống báo không có khoản nào. | [Vitest] sprint2-flows.test.jsx › US17 AC3 empty filter result and unlinked account are explained | ĐẠT |
| TC_US17_AC4 | Không đủ điều kiện | Giới hạn dữ liệu | Cư dân đăng nhập. | Mở công nợ. | Hệ thống không hiển thị dữ liệu của hộ khác. | [JUnit] MeFinanceServiceTest.getMyPaymentById_otherHouseholdReceipt_throwsAccessDenied<br>[JUnit] MeFinanceServiceTest.getMyReceivables_and_summary_returnsOwnHouseholdOnly | ĐẠT |
| TC_US17_AC5 | Hệ thống | Công nợ khớp dữ liệu nộp | Hộ có khoản nộp một phần. | Cư dân xem công nợ. | Số còn thiếu khớp dữ liệu ghi nhận nộp. | [JUnit] ReceivableResponseTest.from_usesPaidAmountOfReceivable | ĐẠT |

Test tự động khác của US-17: `[JUnit] MeFinanceServiceTest.getMyReceivables_unlinkedUser_throwsResidentLinkRequired`

### US-18 – Đợt vận động đóng góp tự nguyện

As a ban quản trị, I want to tạo và quản lý các đợt vận động đóng góp tự nguyện, ghi nhận từng khoản đóng góp theo đợt, so that quản lý minh bạch từng nguồn quỹ từ thiện, xã hội.

- Vai trò: Ban quản trị (tạo), Kế toán (ghi nhận). Tài khoản thử: haian, mailan. Màn hình: `/van-dong, /van-dong/:id`.
- Dữ liệu kiểm thử: Đợt có sẵn: QUY_VI_NGUOI_NGHEO_2026 (01–31/12/2026, OPEN). Đợt mới: mã QUY_TEST_2027, 01/01/2027–31/01/2027. Sai: tên rỗng; ngày kết thúc 31/12/2026 trước ngày bắt đầu 01/01/2027. Ghi nhận: hộ 1_101, 200.000 đ.

| Mã TC | Loại | Tên | Tiền điều kiện | Thao tác | Kết quả mong đợi | Test tự động | Kết quả |
|---|---|---|---|---|---|---|---|
| TC_US18_AC1 | Thành công | Tạo đợt đóng góp | Ban quản trị đã đăng nhập. | Tạo đợt (tên quỹ, thời gian thu) loại “tự nguyện”. | Đợt được lưu và tách riêng khỏi khoản bắt buộc. | [JUnit] DonationCampaignServiceTest.create_success | ĐẠT |
| TC_US18_AC2 | Thành công | Ghi nhận đóng góp | Đợt đang mở. | Ban quản trị ghi nhận hộ đóng góp kèm số tiền, ngày. | Khoản được gắn đúng đợt; đợt khác không bị ảnh hưởng. | [JUnit] DonationCampaignServiceTest.recordDonation_openCampaign_success<br>[Vitest] sprint2-flows.test.jsx › US18 AC2 accountant records a donation from outside the building | ĐẠT |
| TC_US18_AC3 | Thất bại | Thông tin đợt không hợp lệ | Ban quản trị đang tạo đợt. | Để trống tên quỹ hoặc chọn ngày kết thúc trước ngày bắt đầu. | Hệ thống từ chối và báo lỗi. | [JUnit] DonationCampaignServiceTest.create_invalidDateRange_throwsValidation<br>[Vitest] sprint2-flows.test.jsx › US18 AC3 campaign form rejects end date before start date | ĐẠT |
| TC_US18_AC4 | Không đủ điều kiện | Đợt đã đóng | Đợt đóng góp đã kết thúc. | Ghi nhận thêm đóng góp. | Hệ thống từ chối. | [JUnit] DonationCampaignServiceTest.recordDonation_closedCampaign_throwsCampaignClosed<br>[Vitest] sprint2-flows.test.jsx › US18 AC4 expired campaign does not accept donations<br>[Vitest] sprint2-flows.test.jsx › US18 AC4 server CAMPAIGN_CLOSED is shown and locks recording | ĐẠT |
| TC_US18_AC5 | Hệ thống | Hộ không đóng | Hộ không tham gia đợt. | Xem danh sách đợt. | Hộ không bị tính nợ. | – | CHƯA THỰC THI |

Test tự động khác của US-18: `[JUnit] DonationCampaignServiceTest.create_duplicateCode_throwsDuplicate`; `[Vitest] sprint2-flows.test.jsx › US18 resident can view campaigns but not the donor list`

### US-21 – Thông tin chuyển khoản và mã QR tĩnh

As a cư dân, I want to xem thông tin tài khoản ngân hàng và mã QR tĩnh của Ban quản trị kèm cú pháp nộp tiền, so that tôi có thể chuyển khoản thanh toán thuận tiện và chính xác.

- Vai trò: Cư dân (xem), Ban quản trị (cấu hình). Tài khoản thử: vanan, haian, mailan. Màn hình: `/chuyen-khoan, /tai-khoan-ngan-hang`.
- Dữ liệu kiểm thử: Cấu hình mẫu trong bảng bank_payment_config (ngân hàng MB). Cú pháp chuyển khoản theo mẫu đã cấu hình, dạng [Mã căn hộ] [Kỳ thu]. Hộ đã nộp đủ: thu đủ các khoản của hộ rồi mở lại /chuyen-khoan.

| Mã TC | Loại | Tên | Tiền điều kiện | Thao tác | Kết quả mong đợi | Test tự động | Kết quả |
|---|---|---|---|---|---|---|---|
| TC_US21_AC1 | Thành công | Hiển thị mã QR tĩnh và thông tin chuyển khoản | Cư dân đã đăng nhập và mở mục chi tiết khoản phí cần nộp. | Chọn hình thức chuyển khoản ngân hàng. | Hệ thống hiển thị ảnh mã QR tĩnh của Ban quản trị, số tài khoản, ngân hàng thụ hưởng, tên chủ tài khoản và cú pháp chuyển tiền mẫu chứa mã căn hộ. | [JUnit] PaymentInfoServiceTest.paymentInfo_withOutstanding<br>[Vitest] notification-flows.test.jsx › US21 resident sees bank account, static QR and the transfer syntax …<br>[Playwright] notifications.spec.js › resident: notification list, detail and bank transfer QR | ĐẠT |
| TC_US21_AC2 | Thất bại | Đã hoàn thành đóng phí | Căn hộ đã nộp đủ toàn bộ các khoản phí trong kỳ. | Cư dân mở xem hình thức thanh toán. | Hệ thống hiển thị thông báo căn hộ đã hoàn thành đóng phí kỳ này, không còn khoản nợ cần thanh toán. | [JUnit] PaymentInfoServiceTest.paymentInfo_allPaid<br>[Vitest] notification-flows.test.jsx › US21 hides the QR and syntax once the household has paid everything | ĐẠT |
| TC_US21_AC3 | Không đủ điều kiện | Xem thông tin căn hộ khác | Người dùng đăng nhập tài khoản với vai trò cư dân. | Cố ý tìm kiếm hoặc xem thông tin nợ phí của căn hộ khác. | Hệ thống từ chối truy cập và cảnh báo không có quyền xem thông tin của hộ khác. | [JUnit] PaymentInfoServiceTest.paymentInfo_otherHouseholdForbidden | ĐẠT |
| TC_US21_AC4 | Hệ thống | Cú pháp nội dung chuẩn hóa | Màn hình mã QR tĩnh hiển thị. | Cư dân xem nội dung hướng dẫn. | Cú pháp gợi ý hiển thị đúng định dạng chuẩn: [Mã Căn Hộ] [Kỳ thu] (hỗ trợ nút sao chép nội dung nhanh). | [Vitest] notification-flows.test.jsx › US21 resident sees bank account, static QR and the transfer syntax … | ĐẠT |
| TC_US21_AC5 | Hệ thống | Cấu hình tài khoản nhận tiền | Ban quản trị đã đăng nhập. | Nhập mã/tên ngân hàng, số tài khoản, chủ tài khoản, ảnh QR, mẫu cú pháp và lưu. | Cư dân thấy thông tin mới ở màn hình chuyển khoản; kế toán chỉ được xem. | [JUnit] PaymentInfoServiceTest.updateBankTransferConfig_upserts<br>[Vitest] notification-flows.test.jsx › US21 manager sets up the bank account while the accountant can only… | ĐẠT |

Test tự động khác của US-21: `[JUnit] PaymentInfoServiceTest.paymentInfo_defaultsToLatestOpenPeriod`; `[JUnit] PaymentInfoServiceTest.paymentInfo_residentLinkRequired`; `[JUnit] PaymentInfoServiceTest.paymentInfo_noPeriods`; `[JUnit] PaymentInfoServiceTest.paymentInfo_notFound`

### US-22 – Xác nhận chuyển khoản theo sao kê

As a ban quản trị, I want to kiểm tra sao kê ngân hàng và xác nhận nộp tiền chuyển khoản thủ công cho từng hộ, so that ghi nhận chính xác trạng thái đóng phí và giảm trừ công nợ.

- Vai trò: Ban quản trị. Tài khoản thử: –. Màn hình: `– (chưa có)`.
- Dữ liệu kiểm thử: Chưa có: user story chưa viết tiêu chí nghiệm thu, chưa xếp sprint.

| Mã TC | Loại | Tên | Tiền điều kiện | Thao tác | Kết quả mong đợi | Test tự động | Kết quả |
|---|---|---|---|---|---|---|---|
| TC_US22_NA | – | Xác nhận chuyển khoản theo sao kê | – | – | – | – | KHÔNG ÁP DỤNG |

### US-24 – Gửi thông báo thu phí của kỳ

As a kế toán hoặc ban quản trị, I want hệ thống gửi thông báo số tiền cần đóng của kỳ cho từng hộ, so that tiết kiệm thời gian soạn thư và phát giấy báo thủ công.

- Vai trò: Kế toán / Ban quản trị. Tài khoản thử: mailan. Màn hình: `/ky-thu/:id (khung Thông báo), /thong-bao-da-gui`.
- Dữ liệu kiểm thử: Kỳ PERIOD-202612 đã lập danh sách. Kỳ chưa lập: PERIOD-202701. Hộ thiếu liên hệ: hộ chưa có thông tin liên hệ của chủ hộ.

| Mã TC | Loại | Tên | Tiền điều kiện | Thao tác | Kết quả mong đợi | Test tự động | Kết quả |
|---|---|---|---|---|---|---|---|
| TC_US24_AC1 | Thành công | Gửi thông báo thu phí | Đã lập danh sách thu của tháng. | Kế toán chọn “Gửi thông báo”. | Mỗi hộ nhận thông báo với đúng số tiền và hạn nộp, không phải soạn từng thư. | [JUnit] NotificationServiceTest.feeNotices_sendsTotalsAndSkipsMissingContact<br>[Vitest] notification-flows.test.jsx › US24 accountant issues the monthly fee notice once and sees skipped… | ĐẠT |
| TC_US24_AC2 | Thất bại | Thiếu liên hệ | Hộ chưa có thông tin liên hệ. | Hệ thống gửi thông báo. | Hệ thống báo danh sách hộ gửi không được. | [JUnit] NotificationServiceTest.feeNotices_sendsTotalsAndSkipsMissingContact<br>[JUnit] NotificationServiceTest.feeNotices_headPhoneCountsAsContact | ĐẠT |
| TC_US24_AC3 | Không đủ điều kiện | Chưa lập danh sách thu | Tháng chưa lập danh sách thu. | Kế toán chọn “Gửi thông báo”. | Hệ thống không gửi và báo cần lập danh sách trước. | [JUnit] NotificationServiceTest.feeNotices_periodNotGenerated | ĐẠT |
| TC_US24_AC4 | Hệ thống | Lưu lịch sử gửi | Thông báo được gửi. | Kế toán xem lịch sử. | Hệ thống lưu hộ nhận, thời điểm, trạng thái và không gửi trùng. | [JUnit] NotificationServiceTest.feeNotices_alreadyNotified<br>[Vitest] notification-flows.test.jsx › US24 keeps the fee notice locked when the period was already notified | ĐẠT |

Test tự động khác của US-24: `[JUnit] NotificationServiceTest.feeNotices_periodNotFound`; `[Vitest] notification-flows.test.jsx › US24 disables the fee notice when history shows the period was noti…`

### US-25 – Gửi nhắc nợ

As a kế toán hoặc ban quản trị, I want to gửi thông báo nhắc nợ đến các hộ còn nợ hoặc quá hạn, so that thu hồi công nợ đầy đủ và đúng thời hạn.

- Vai trò: Kế toán / Ban quản trị. Tài khoản thử: mailan. Màn hình: `/ky-thu/:id (Nhắc nợ), /thong-bao-da-gui/:id`.
- Dữ liệu kiểm thử: Kỳ PERIOD-202612, hạn nộp 28/12/2026. Chọn 'Chỉ hộ quá hạn' (overdueOnly). Kiểm tra sau hạn nộp để có hộ quá hạn; trước hạn nộp dùng cho AC3.

| Mã TC | Loại | Tên | Tiền điều kiện | Thao tác | Kết quả mong đợi | Test tự động | Kết quả |
|---|---|---|---|---|---|---|---|
| TC_US25_AC1 | Thành công | Nhắc nợ | Có hộ chưa đóng khoản bắt buộc quá hạn. | Kế toán chọn “Nhắc nợ”. | Chỉ các hộ quá hạn nhận thông báo nhắc. | [JUnit] NotificationServiceTest.debtReminders_overdueOnlyFilter<br>[Vitest] notification-flows.test.jsx › US25 sends debt reminders, reports failures and retries the failed … | ĐẠT |
| TC_US25_AC2 | Thất bại | Gửi nhắc nợ lỗi | Kênh gửi gặp lỗi. | Hệ thống gửi nhắc nợ. | Hệ thống ghi nhận gửi lỗi và cho phép gửi lại. | [JUnit] NotificationServiceTest.debtReminders_failureThenRetry<br>[Vitest] notification-flows.test.jsx › US25 sends debt reminders, reports failures and retries the failed … | ĐẠT |
| TC_US25_AC3 | Không đủ điều kiện | Không có hộ quá hạn | Không hộ nào quá hạn. | Kế toán chọn “Nhắc nợ”. | Hệ thống báo không có hộ cần nhắc. | [JUnit] NotificationServiceTest.debtReminders_noOverdueHouseholds<br>[Vitest] notification-flows.test.jsx › US25 tells the accountant when no household is overdue | ĐẠT |
| TC_US25_AC4 | Hệ thống | Hộ đã đóng | Hộ đã nộp đủ. | Kế toán nhắc nợ. | Hộ đó không nhận thông báo. | – | CHƯA THỰC THI |

Test tự động khác của US-25: `[JUnit] NotificationServiceTest.retry_nothingFailed`; `[Vitest] notification-flows.test.jsx › batch detail lists per-household delivery and retries failed househ…`

### US-26 – Gửi thông báo chung

As a ban quản trị, I want to gửi các thông báo chung (bảo trì, điện/nước, an ninh, thông tin chung) đến một hộ, nhóm hộ, theo tầng hoặc toàn bộ, so that mọi người nắm bắt kịp thời các sự kiện trong chung cư.

- Vai trò: Ban quản trị. Tài khoản thử: haian. Màn hình: `/thong-bao-da-gui (Soạn thông báo)`.
- Dữ liệu kiểm thử: Loại: GENERAL, MAINTENANCE, UTILITY, SECURITY. Đối tượng: SINGLE_HOUSEHOLD (1_101), HOUSEHOLD_GROUP (1_101, 1_102), BY_FLOOR (tầng 2), ALL_HOUSEHOLDS. Sai: nội dung rỗng; không chọn hộ.

| Mã TC | Loại | Tên | Tiền điều kiện | Thao tác | Kết quả mong đợi | Test tự động | Kết quả |
|---|---|---|---|---|---|---|---|
| TC_US26_AC1 | Thành công | Gửi thông báo chung | Ban quản trị đã đăng nhập. | Soạn thông báo (loại, nội dung), chọn một hộ, nhóm hộ hoặc tất cả rồi gửi. | Đúng đối tượng nhận thông báo; hệ thống lưu lịch sử đã gửi. | [JUnit] NotificationServiceTest.broadcast_group<br>[Vitest] notification-flows.test.jsx › US26 manager composes a building notice for selected households | ĐẠT |
| TC_US26_AC2 | Thành công | Thông báo điện, nước | Có lịch cắt điện hoặc thông báo thu phí nước từ công ty cung cấp. | Ban quản trị nhập và gửi. | Cư dân nhận thông báo với loại “Điện/Nước”. | – | CHƯA THỰC THI |
| TC_US26_AC3 | Thất bại | Thiếu nội dung hoặc người nhận | Ban quản trị đang soạn thông báo. | Bỏ trống nội dung hoặc không chọn người nhận rồi gửi. | Hệ thống từ chối và báo lỗi. | [JUnit] NotificationServiceTest.broadcast_requiresTargets<br>[JUnit] NotificationServiceTest.broadcast_invalidTargets<br>[Vitest] notification-flows.test.jsx › US26 sends by floor and maps server errors back to the form | ĐẠT |
| TC_US26_AC4 | Không đủ điều kiện | Không có quyền gửi | Người dùng là cư dân. | Gửi thông báo chung. | Hệ thống từ chối. | [Vitest] notification-flows.test.jsx › US26 AC4: accountant sees the history but cannot compose a building… | ĐẠT |
| TC_US26_AC5 | Hệ thống | Gửi đúng đối tượng | Thông báo gửi cho một nhóm hộ. | Hoàn tất gửi. | Chỉ nhóm hộ đã chọn nhận thông báo. | [JUnit] NotificationServiceTest.broadcast_group<br>[JUnit] NotificationServiceTest.broadcast_byFloorGeneral | ĐẠT |

### US-27 – Cư dân xem thông báo

As a cư dân, I want to xem các thông báo gửi đến hộ mình, lọc thông báo quan trọng/chưa đọc, so that không bỏ lỡ tin quan trọng và không bị làm phiền.

- Vai trò: Cư dân. Tài khoản thử: vanan (hộ 2_207). Màn hình: `/thong-bao`.
- Dữ liệu kiểm thử: Hộ 2_207 có thông báo trong dữ liệu mẫu (66 bản ghi household_notification cho các hộ). Bộ lọc: Chưa đọc, Chỉ quan trọng. Thông báo của hộ khác: id thuộc hộ 1_101.

| Mã TC | Loại | Tên | Tiền điều kiện | Thao tác | Kết quả mong đợi | Test tự động | Kết quả |
|---|---|---|---|---|---|---|---|
| TC_US27_AC1 | Thành công | Xem thông báo | Cư dân đã đăng nhập. | Mở danh sách thông báo. | Hệ thống hiển thị thông báo gửi đến hộ mình, mới nhất trước. | [JUnit] ResidentNotificationServiceTest.list_mapsPage<br>[Vitest] notification-flows.test.jsx › US27 resident sees important notices first, opens one and it is mar… | ĐẠT |
| TC_US27_AC2 | Thất bại | Chưa có thông báo | Hộ chưa có thông báo. | Cư dân mở danh sách thông báo. | Hệ thống hiển thị “Chưa có thông báo”. | [Vitest] notification-flows.test.jsx › US27 shows the empty state and marks all notices as read | ĐẠT |
| TC_US27_AC3 | Không đủ điều kiện | Thông báo của hộ khác | Cư dân đã đăng nhập. | Cố mở thông báo gửi cho hộ khác. | Hệ thống từ chối. | [JUnit] ResidentNotificationServiceTest.get_otherHouseholdForbidden | ĐẠT |
| TC_US27_AC4 | Hệ thống | Phân loại mức quan trọng | Thông báo được gắn mức Quan trọng/Bình thường (phí, nợ, bảo trì, điện nước, an ninh luôn là Quan trọng). | Cư dân bật bộ lọc “Chỉ quan trọng”. | Chỉ thông báo mức Quan trọng được hiển thị; thông báo gửi lỗi/bỏ qua không hiển thị. | [Vitest] notification-flows.test.jsx › US27 resident sees important notices first, opens one and it is mar…<br>[node:test] notifications.test.mjs › 7 kiểm tra phân loại thông báo | ĐẠT |

Test tự động khác của US-27: `[JUnit] ResidentNotificationServiceTest.markRead`; `[JUnit] ResidentNotificationServiceTest.get_notFound`; `[JUnit] ResidentNotificationServiceTest.list_residentLinkRequired`; `[Vitest] notification-flows.test.jsx › US27 explains a resident account that is not linked to a household`

### US-28 – Quản lý phương tiện và tự động tính phí gửi xe

As a ban quản trị, I want to quản lý phương tiện đăng ký của từng hộ và tự động tính phí gửi xe hằng tháng, so that tính đúng biểu phí cho xe máy và ô tô.

- Vai trò: Ban quản trị / Kế toán. Tài khoản thử: haian, mailan. Màn hình: `/quan-ly-gui-xe, /thu-ho (Lấy từ đăng ký gửi xe)`.
- Dữ liệu kiểm thử: Đơn giá: ô tô 1.200.000, xe máy 120.000, xe đạp 30.000 đ/xe/tháng. 18 phương tiện mẫu; hộ 1_101 có ô tô 30H-456.78 chỗ B1-A01.

| Mã TC | Loại | Tên | Tiền điều kiện | Thao tác | Kết quả mong đợi | Test tự động | Kết quả |
|---|---|---|---|---|---|---|---|
| TC_US28_S1 | Theo mô tả US | Duyệt đăng ký gửi xe và xếp chỗ | Có đăng ký gửi xe ở trạng thái PENDING. | Ban quản trị hoặc Kế toán mở /quan-ly-gui-xe, lọc PENDING, duyệt và nhập chỗ để xe. | Xe chuyển ACTIVE kèm chỗ để xe; cư dân và cơ quan chức năng gọi GET /vehicles nhận 403. | [MockMvc+H2] ReportingApiIntegrationTest.us30_vehicleRegistrationLifecycle<br>[Vitest] services.test.jsx › kế toán duyệt đăng ký và xếp chỗ | ĐẠT |
| TC_US28_S2 | Theo mô tả US | Lập phí gửi xe của kỳ từ các xe đang gửi | Kỳ thu đang mở; đã cấu hình đơn giá gửi xe; hộ có xe ACTIVE. | Bấm 'Lấy từ đăng ký gửi xe' ở /thu-ho (POST /billing-periods/{id}/utility-charges/parking/generate), rồi bấm lại lần hai. | Mỗi hộ có khoản thu hộ gửi xe = số xe ACTIVE × đơn giá theo loại xe; chạy lại không sinh trùng; khoản đã có tiền nộp không bị sửa. | [MockMvc+H2] ReportingApiIntegrationTest.us28_parkingBillingAndSlotChange | ĐẠT |
| TC_US28_S3 | Theo mô tả US | Đổi chỗ để xe của xe đang gửi | Có xe ở trạng thái ACTIVE. | Ban quản trị hoặc Kế toán đổi chỗ để xe của xe đó. | Chỗ để xe được cập nhật; hộ nhận thông báo trong ứng dụng. | [MockMvc+H2] ReportingApiIntegrationTest.us28_parkingBillingAndSlotChange<br>[Vitest] services.test.jsx › kế toán đổi chỗ để xe của xe đang gửi | ĐẠT |

Test tự động khác của US-28: `[MockMvc+H2] ReportingApiIntegrationTest.us28_parkingBillingAndSlotChange`; `[Vitest] services.test.jsx › kế toán đổi chỗ để xe của xe đang gửi`; `[Vitest] services.test.jsx › kiểm tra form gửi xe và duyệt`

### US-29 – Nhập khoản thu hộ điện, nước, internet, gửi xe

As a kế toán hoặc ban quản trị, I want to nhập số tiền/chỉ số điện, nước, internet, gửi xe của từng hộ theo kỳ (nhập tay hoặc file Excel), so that thu hộ đầy đủ và tập trung vào một lần thu.

- Vai trò: Kế toán / Ban quản trị. Tài khoản thử: mailan (nhập), haian (cấu hình đơn giá). Màn hình: `/thu-ho`.
- Dữ liệu kiểm thử: Kỳ PERIOD-202612 (OPEN). Điện: chỉ số cũ 1200, mới 1350 (bậc thang, VAT 8%). Nước: bậc thang, VAT 5%. Internet: 220.000 đ. Sai: -5; 'abc'. File Excel: tải mẫu từ nút 'Tải file mẫu'.

| Mã TC | Loại | Tên | Tiền điều kiện | Thao tác | Kết quả mong đợi | Test tự động | Kết quả |
|---|---|---|---|---|---|---|---|
| TC_US29_AC1 | Thành công | Nhập điện, nước, internet | Kế toán đã đăng nhập, kỳ thu đã mở. | Nhập số tiền điện, nước, internet của hộ theo thông báo công ty cung cấp. | Hệ thống lưu và cộng vào phần thu của hộ trong kỳ. | [MockMvc+H2] ReportingApiIntegrationTest.us29_configureRateAndEnterCharges<br>[Vitest] sprint3-flows.test.jsx › US29 AC1/AC4 accountant enters provider amounts for two households … | ĐẠT |
| TC_US29_AC2 | Thất bại | Số tiền không hợp lệ | Kế toán nhập số âm hoặc ký tự. | Nhấn “Lưu”. | Hệ thống từ chối và báo lỗi. | [MockMvc+H2] ReportingApiIntegrationTest.us29_configureRateAndEnterCharges<br>[Vitest] sprint3-flows.test.jsx › US29 AC2 rejects negative and non-numeric amounts on the grid and s… | ĐẠT |
| TC_US29_AC3 | Không đủ điều kiện | Kỳ thu chưa mở | Kỳ thu chưa mở hoặc đã đóng. | Kế toán nhập tiền điện, nước, internet. | Hệ thống từ chối và báo trạng thái kỳ. | [MockMvc+H2] ReportingApiIntegrationTest.us29_configureRateAndEnterCharges<br>[Vitest] sprint3-flows.test.jsx › US29 AC3 locks the grid and shows the period status when the period… | ĐẠT |
| TC_US29_AC4 | Hệ thống | Cộng đúng vào hóa đơn | Đã nhập điện, nước, internet cho hai hộ. | Kế toán xem hóa đơn từng hộ. | Mỗi khoản được cộng đúng vào hóa đơn của hộ tương ứng. | [Vitest] sprint3-flows.test.jsx › US29 AC1/AC4 accountant enters provider amounts for two households … | ĐẠT |
| TC_US29_AC5 | Thành công | Nhập từ file Excel | Kỳ thu đang mở, dịch vụ đã cấu hình đơn giá. | Kế toán tải file mẫu, điền số liệu và tải lên. | Hệ thống kiểm tra từng dòng, lưu các dòng hợp lệ và trả danh sách dòng lỗi kèm lý do. | [Vitest] sprint3-flows.test.jsx › US29 prompts BQT to configure a service that has no rate and import… | ĐẠT |
| TC_US29_AC6 | Không đủ điều kiện | Khoản thu hộ đã được thanh toán | Khoản thu hộ của hộ đã có tiền nộp. | Kế toán sửa hoặc xóa khoản đó. | Hệ thống từ chối (UTILITY_CHARGE_LOCKED). | [Vitest] sprint3-flows.test.jsx › US29 shows the server period error when saving is refused and locks… | ĐẠT |

Test tự động khác của US-29: `[JUnit] ReportingRulesTest.tieredAmountChargesEachTierOnItsOwnRange`

### US-30 – Cư dân đăng ký gửi xe

As a cư dân, I want to đăng ký phương tiện gửi xe và kiểm tra chỗ để xe của căn hộ mình, so that nắm rõ chi phí và thông tin dịch vụ tòa nhà.

- Vai trò: Cư dân. Tài khoản thử: vanan (hộ 2_207). Màn hình: `/gui-xe`.
- Dữ liệu kiểm thử: Xe máy, biển số 29X1-123.45, hiệu Honda Vision. Trùng: biển số 30H-456.78 (đã có). Thiếu loại xe. Xe đạp không cần biển số.

| Mã TC | Loại | Tên | Tiền điều kiện | Thao tác | Kết quả mong đợi | Test tự động | Kết quả |
|---|---|---|---|---|---|---|---|
| TC_US30_AC1 | Thành công | Xem dịch vụ | Cư dân đã đăng nhập. | Mở mục dịch vụ. | Hệ thống hiển thị phương tiện, chỗ để xe, mức phí của hộ mình. | [MockMvc+H2] ReportingApiIntegrationTest.us30_vehicleRegistrationLifecycle<br>[Vitest] services.test.jsx › cư dân xem phí, đăng ký xe và thấy lỗi trùng biển số | ĐẠT |
| TC_US30_AC2 | Thất bại | Đăng ký không hợp lệ | Cư dân đang đăng ký xe. | Nhập biển số trùng hoặc thiếu loại xe. | Hệ thống từ chối và báo lỗi. | [MockMvc+H2] ReportingApiIntegrationTest.us30_vehicleRegistrationLifecycle<br>[Vitest] services.test.jsx › cư dân xem phí, đăng ký xe và thấy lỗi trùng biển số | ĐẠT |
| TC_US30_AC3 | Không đủ điều kiện | Phương tiện hộ khác | Cư dân đã đăng nhập. | Cố xem phương tiện của hộ khác. | Hệ thống từ chối. | [MockMvc+H2] ReportingApiIntegrationTest.us30_vehicleRegistrationLifecycle | ĐẠT |
| TC_US30_AC4 | Hệ thống | Đăng ký dịch vụ | Cư dân muốn đăng ký thêm xe. | Gửi yêu cầu đăng ký. | Yêu cầu chờ Ban quản trị xác nhận trước khi tính phí. | [MockMvc+H2] ReportingApiIntegrationTest.us30_vehicleRegistrationLifecycle<br>[Vitest] services.test.jsx › kế toán duyệt đăng ký và xếp chỗ | ĐẠT |

Test tự động khác của US-30: `[Vitest] services.test.jsx › cư dân ngừng gửi xe sau khi xác nhận`

### US-31 – Cư dân gửi yêu cầu sửa chữa

As a cư dân, I want to gửi phản ánh sự cố kỹ thuật kèm hình ảnh và theo dõi trạng thái xử lý, so that Ban quản trị kịp thời tiếp nhận và khắc phục.

- Vai trò: Cư dân. Tài khoản thử: vanan (hộ 2_207). Màn hình: `/sua-chua, /sua-chua/:id`.
- Dữ liệu kiểm thử: Hạng mục WATER, tiêu đề 'Rò nước lavabo', mô tả 'Nước rỉ dưới chậu rửa', vị trí 'Nhà tắm'. Ảnh JPG/PNG/WEBP ≤ 5 MB, tối đa 5 ảnh. Sai: mô tả rỗng; ảnh > 5 MB; tệp .pdf.

| Mã TC | Loại | Tên | Tiền điều kiện | Thao tác | Kết quả mong đợi | Test tự động | Kết quả |
|---|---|---|---|---|---|---|---|
| TC_US31_AC1 | Thành công | Gửi báo cáo sự cố | Cư dân đã đăng nhập. | Nhập mô tả, vị trí, thời gian và gửi. | Sự cố được ghi nhận ở trạng thái “Mới”. | [MockMvc+H2] ReportingApiIntegrationTest.us31_us32_repairRequestLifecycle<br>[Vitest] services.test.jsx › cư dân gửi yêu cầu: thiếu mô tả bị chặn, đủ thì gọi API | ĐẠT |
| TC_US31_AC2 | Thành công | Theo dõi trạng thái | Sự cố đã gửi. | Cư dân mở danh sách sự cố của mình. | Hệ thống hiển thị trạng thái hiện tại. | [MockMvc+H2] ReportingApiIntegrationTest.us31_us32_repairRequestLifecycle | ĐẠT |
| TC_US31_AC3 | Thất bại | Thiếu mô tả | Cư dân đang báo sự cố. | Bỏ trống mô tả rồi gửi. | Hệ thống từ chối và báo lỗi. | [Vitest] services.test.jsx › cư dân gửi yêu cầu: thiếu mô tả bị chặn, đủ thì gọi API | ĐẠT |
| TC_US31_AC4 | Không đủ điều kiện | Sự cố của người khác | Cư dân đã đăng nhập. | Cố xem trạng thái sự cố do người khác gửi. | Hệ thống từ chối. | [MockMvc+H2] ReportingApiIntegrationTest.us31_attachmentsAndHouseholdVisibility | ĐẠT |
| TC_US31_AC5 | Hệ thống | Lưu sự cố | Sự cố được gửi. | Hoàn tất gửi. | Hệ thống lưu mã sự cố duy nhất, người gửi và thời điểm. | [MockMvc+H2] ReportingApiIntegrationTest.us31_us32_repairRequestLifecycle | ĐẠT |

Test tự động khác của US-31: `[Vitest] services.test.jsx › cư dân tải ảnh rồi gửi kèm yêu cầu`; `[Vitest] services.test.jsx › kiểm tra ảnh và thao tác đổi chỗ`

### US-32 – Tiếp nhận và xử lý yêu cầu sửa chữa

As a ban quản trị, I want to tiếp nhận và cập nhật tiến độ xử lý sự cố, so that cư dân nắm được tình hình và nâng cao hiệu quả vận hành.

- Vai trò: Ban quản trị / Kế toán. Tài khoản thử: haian, mailan. Màn hình: `/quan-ly-sua-chua, /quan-ly-sua-chua/:id`.
- Dữ liệu kiểm thử: 3 yêu cầu mẫu (repair_request). Chuyển trạng thái: NEW → IN_PROGRESS → DONE; REJECTED bắt buộc ghi chú. Sai: DONE → NEW.

| Mã TC | Loại | Tên | Tiền điều kiện | Thao tác | Kết quả mong đợi | Test tự động | Kết quả |
|---|---|---|---|---|---|---|---|
| TC_US32_AC1 | Thành công | Tiếp nhận sự cố | Có sự cố mới. | Ban quản trị mở danh sách sự cố. | Hệ thống hiển thị đầy đủ thông tin do cư dân gửi. | [MockMvc+H2] ReportingApiIntegrationTest.us31_us32_repairRequestLifecycle | ĐẠT |
| TC_US32_AC2 | Thành công | Cập nhật trạng thái | Sự cố đang xử lý. | Ban quản trị đổi trạng thái (đang xử lý, đã xong). | Hệ thống lưu và cư dân thấy trạng thái mới. | [MockMvc+H2] ReportingApiIntegrationTest.us31_us32_repairRequestLifecycle<br>[Vitest] services.test.jsx › kế toán đổi trạng thái, cư dân không có nút đổi | ĐẠT |
| TC_US32_AC3 | Thất bại | Chuyển trạng thái sai | Sự cố đã ở trạng thái “Đã xong”. | Ban quản trị chuyển về “Mới”. | Hệ thống từ chối chuyển trạng thái. | [MockMvc+H2] ReportingApiIntegrationTest.us31_us32_repairRequestLifecycle<br>[Vitest] services.test.jsx › trạng thái kết thúc không chuyển tiếp được | ĐẠT |
| TC_US32_AC4 | Không đủ điều kiện | Không có quyền cập nhật | Người dùng là cư dân. | Đổi trạng thái sự cố. | Hệ thống từ chối. | [MockMvc+H2] ReportingApiIntegrationTest.us31_us32_repairRequestLifecycle<br>[Vitest] services.test.jsx › cư dân bị chặn ở trang quản lý | ĐẠT |
| TC_US32_AC5 | Hệ thống | Lưu lịch sử trạng thái | Sự cố đổi trạng thái. | Mở lịch sử sự cố. | Hệ thống lưu từng lần đổi gồm người thực hiện và thời điểm. | [MockMvc+H2] ReportingApiIntegrationTest.us31_us32_repairRequestLifecycle | ĐẠT |

### US-33 – Góp ý, khiếu nại, đánh giá dịch vụ

As a cư dân, I want to gửi góp ý, khiếu nại hoặc đánh giá dịch vụ vận hành (kèm ảnh) và nhận phản hồi; ban quản trị tiếp nhận, phản hồi và cập nhật trạng thái xử lý, so that Ban quản trị lắng nghe và nâng cao chất lượng phục vụ.

- Vai trò: Cư dân (gửi), Ban quản trị (xử lý). Tài khoản thử: vanan, haian. Màn hình: `/gop-y, /gop-y/:id, /quan-ly-gop-y, /quan-ly-gop-y/:id`.
- Dữ liệu kiểm thử: Loại: SUGGESTION / COMPLAINT / SERVICE_RATING (điểm 1–5). Hạng mục dịch vụ: ví dụ ELEVATOR. Nội dung: 'Thang máy B hay kẹt cửa'. Giới hạn: 10 góp ý mỗi ngày cho một cư dân.

| Mã TC | Loại | Tên | Tiền điều kiện | Thao tác | Kết quả mong đợi | Test tự động | Kết quả |
|---|---|---|---|---|---|---|---|
| TC_US33_AC1 | Thành công | Gửi góp ý | Người dùng đã đăng nhập. | Chọn loại (góp ý/khiếu nại/đánh giá), hạng mục dịch vụ, nhập nội dung (và điểm 1–5 nếu là đánh giá) rồi gửi. | Hệ thống lưu góp ý kèm người gửi và thời gian. | [MockMvc+H2] ReportingApiIntegrationTest.us33_feedbackLifecycle<br>[Vitest] sprint3-flows.test.jsx › US33 AC3 refuses an empty feedback, AC1 sends a valid one without s… | ĐẠT |
| TC_US33_AC2 | Thành công | Xem góp ý | Có góp ý đã gửi. | Ban quản trị mở danh sách góp ý. | Hệ thống hiển thị danh sách góp ý, lọc theo trạng thái/loại/hạng mục; BQT phản hồi và đổi trạng thái (Mới → Đang xử lý → Đã giải quyết/Từ chối). | [MockMvc+H2] ReportingApiIntegrationTest.us33_feedbackLifecycle<br>[Vitest] sprint3-flows.test.jsx › US33 AC2 BQT sees every feedback with its sender, responds and must… | ĐẠT |
| TC_US33_AC3 | Thất bại | Nội dung rỗng | Người dùng đang gửi góp ý. | Bỏ trống nội dung rồi gửi. | Hệ thống từ chối và báo lỗi. | [Vitest] sprint3-flows.test.jsx › US33 AC3 refuses an empty feedback, AC1 sends a valid one without s… | ĐẠT |
| TC_US33_AC4 | Không đủ điều kiện | Chưa đăng nhập | Người dùng chưa đăng nhập. | Gửi góp ý. | Hệ thống yêu cầu đăng nhập. | – | CHƯA THỰC THI |
| TC_US33_AC5 | Hệ thống | Lưu góp ý nguyên vẹn | Góp ý đã gửi. | Mở lại góp ý. | Nội dung, người gửi và thời gian được lưu nguyên vẹn, không sửa được. | [Vitest] sprint3-flows.test.jsx › US33 AC5 reopened feedback is read-only with sender and sent time i… | ĐẠT |
| TC_US33_AC6 | Không đủ điều kiện | Giới hạn số góp ý mỗi ngày | Cư dân đã gửi 10 góp ý trong ngày. | Gửi thêm góp ý. | Hệ thống từ chối và báo vượt giới hạn. | – | CHƯA THỰC THI |

Test tự động khác của US-33: `[JUnit] ReportingRulesTest.feedbackStatusFollowsAllowedTransitions`

### US-34 – Tổng quan thu phí

As a ban quản trị hoặc kế toán, I want to xem tổng quan số tiền đã thu, còn thiếu, tỷ lệ hoàn thành, top hộ nợ và thống kê theo tháng, năm, so that nắm bắt tình hình tài chính của khu dân cư.

- Vai trò: Ban quản trị / Kế toán. Tài khoản thử: haian, mailan. Màn hình: `/tong-quan-thu-phi, / (dashboard)`.
- Dữ liệu kiểm thử: Kỳ PERIOD-202612 có 146 khoản phải thu, 16 phiếu thu. Kỳ không có giao dịch: PERIOD-202701 mới tạo. Thống kê theo tháng/năm 2026.

| Mã TC | Loại | Tên | Tiền điều kiện | Thao tác | Kết quả mong đợi | Test tự động | Kết quả |
|---|---|---|---|---|---|---|---|
| TC_US34_AC1 | Thành công | Tổng quan thu | Đã có dữ liệu thu của kỳ. | Ban quản trị mở màn hình tổng quan. | Hệ thống hiển thị đã thu, còn thiếu, tỷ lệ đóng. | [MockMvc+H2] ReportingApiIntegrationTest.us34_overviewShowsPaidOutstandingAndRate<br>[Vitest] sprint3-flows.test.jsx › US34 AC1/AC4 shows collected, outstanding and completion rate, with… | ĐẠT |
| TC_US34_AC2 | Thất bại | Không có dữ liệu | Kỳ chọn chưa có giao dịch. | Ban quản trị thống kê. | Hệ thống hiển thị số liệu bằng 0, không báo lỗi. | [MockMvc+H2] ReportingApiIntegrationTest.us34_periodWithoutDataReturnsZerosNotError<br>[Vitest] sprint3-flows.test.jsx › US34 AC2 a period without transactions shows zeros with a note, not… | ĐẠT |
| TC_US34_AC3 | Không đủ điều kiện | Không có quyền xem tổng quan | Người dùng là cư dân. | Mở tổng quan toàn chung cư. | Hệ thống từ chối. | [MockMvc+H2] ReportingApiIntegrationTest.us34_residentAndAuthorityAreRejected<br>[Vitest] sprint3-flows.test.jsx › US34 AC3 resident cannot open the building-wide dashboard | ĐẠT |
| TC_US34_AC4 | Hệ thống | Thống kê theo kỳ | Có dữ liệu nhiều tháng. | Chọn thống kê theo tháng hoặc năm. | Số liệu khớp với dữ liệu thu gốc và hiển thị trong ≤ 3 giây. | [MockMvc+H2] ReportingApiIntegrationTest.us34_statisticsByMonthAndYearMatchSourceTotals | ĐẠT |

Test tự động khác của US-34: `[JUnit] ReportingRulesTest.rateIsOneDecimalAndZeroWhenDenominatorIsZero`; `[Vitest] dashboard.test.jsx › thu phí theo tháng: chưa thu = cần thu − đã thu`

### US-35 – Báo cáo thu phí và xuất file

As a kế toán, I want to lập báo cáo thu phí (tổng hợp, chi tiết theo hộ, danh sách phiếu thu, danh sách nợ) theo khoảng thời gian và xuất file Excel/PDF, so that báo cáo tình hình nộp phí cho Ban quản trị.

- Vai trò: Kế toán / Ban quản trị. Tài khoản thử: mailan. Màn hình: `/bao-cao-thu-phi`.
- Dữ liệu kiểm thử: Khoảng 01/12/2026–31/12/2026. Bốn loại báo cáo: tổng hợp, chi tiết theo hộ, danh sách phiếu thu, danh sách nợ. Định dạng XLSX, PDF. Sai: từ 31/12/2026 đến 01/12/2026.

| Mã TC | Loại | Tên | Tiền điều kiện | Thao tác | Kết quả mong đợi | Test tự động | Kết quả |
|---|---|---|---|---|---|---|---|
| TC_US35_AC1 | Thành công | Lập báo cáo thu phí | Có dữ liệu các khoản thu trong kỳ báo cáo. | Kế toán chọn khoảng thời gian và nhấn “Lập báo cáo”. | Hệ thống hiển thị bảng tổng hợp gồm tổng số phải thu, tổng đã thu, tổng còn nợ và chi tiết theo từng loại phí. | [MockMvc+H2] ReportingApiIntegrationTest.us35_summaryReportReconcilesWithReceipts<br>[MockMvc+H2] ReportingApiIntegrationTest.us35_otherReportTypesReconcile | ĐẠT |
| TC_US35_AC2 | Thành công | Xuất file báo cáo | Báo cáo thu phí đã được lập trên màn hình. | Kế toán bấm xuất file Excel hoặc PDF. | Hệ thống tải về file báo cáo đúng định dạng, hiển thị chuẩn tiếng Việt Unicode có dấu. | [MockMvc+H2] ReportingApiIntegrationTest.us35_exportsExcelAndPdfAndLogsAccess | ĐẠT |
| TC_US35_AC3 | Thất bại | Khoảng thời gian không hợp lệ | Kế toán đang chọn thời gian báo cáo. | Chọn ngày bắt đầu lớn hơn ngày kết thúc. | Hệ thống cảnh báo khoảng thời gian không hợp lệ và yêu cầu chọn lại. | [MockMvc+H2] ReportingApiIntegrationTest.us35_invalidRangeAndForbiddenRoles<br>[Vitest] sprint3-flows.test.jsx › US35 AC3 warns on an invalid range; AC1/AC2 export is enabled only … | ĐẠT |
| TC_US35_AC4 | Không đủ điều kiện | Không có quyền lập báo cáo | Người dùng đăng nhập với vai trò cư dân. | Cố gắng truy cập chức năng lập báo cáo thu phí. | Hệ thống từ chối truy cập. | [MockMvc+H2] ReportingApiIntegrationTest.us35_invalidRangeAndForbiddenRoles<br>[Vitest] sprint3-flows.test.jsx › US35 AC4 resident cannot open the fee report | ĐẠT |
| TC_US35_AC5 | Hệ thống | Số liệu khớp dữ liệu gốc | Báo cáo thu phí được tạo. | Hệ thống tổng hợp số liệu. | Các chỉ số tổng thu và dư nợ khớp chính xác 100% với dữ liệu các giao dịch thu phí gốc. | [MockMvc+H2] ReportingApiIntegrationTest.us35_summaryReportReconcilesWithReceipts | ĐẠT |

### US-36 – Thống kê đóng góp và biên bản giao nhận

As a ban quản trị, I want to thống kê khoản đóng góp theo đợt và lập, xuất biên bản giao nhận tiền ủng hộ, so that báo cáo minh bạch với chính quyền, tổ dân phố.

- Vai trò: Ban quản trị (lập), Kế toán (xem). Tài khoản thử: haian, mailan. Màn hình: `/van-dong/:id/thong-ke`.
- Dữ liệu kiểm thử: Đợt QUY_VI_NGUOI_NGHEO_2026 (10 khoản đóng góp mẫu cho 2 đợt). Đợt chưa có đóng góp: QUY_TEST_2027. Đợt còn mở: chỉ xuất bản nháp.

| Mã TC | Loại | Tên | Tiền điều kiện | Thao tác | Kết quả mong đợi | Test tự động | Kết quả |
|---|---|---|---|---|---|---|---|
| TC_US36_AC1 | Thành công | Thống kê theo đợt | Có nhiều đợt đóng góp. | Ban quản trị chọn một đợt. | Hệ thống hiển thị tổng số tiền, số hộ tham gia của đợt đó. | [MockMvc+H2] ReportingApiIntegrationTest.us36_statisticsSumRecordedDonations<br>[Vitest] sprint3-flows.test.jsx › US36 AC1/AC4 open campaign shows totals, warns and only allows a dr… | ĐẠT |
| TC_US36_AC2 | Thành công | Biên bản giao nhận | Đợt đóng góp đã kết thúc. | Ban quản trị xuất biên bản giao nhận tiền ủng hộ. | Biên bản có tên quỹ, tổng tiền, ngày và xuất được ra PDF. | [MockMvc+H2] ReportingApiIntegrationTest.us36_createExportAndCancelOfficialHandover<br>[Vitest] sprint3-flows.test.jsx › US36 AC2 ended campaign: BQT creates the official handover, exports… | ĐẠT |
| TC_US36_AC3 | Thất bại | Đợt chưa có đóng góp | Đợt chưa có khoản đóng góp. | Ban quản trị xuất biên bản. | Hệ thống hiển thị 0 và không xuất biên bản. | [MockMvc+H2] ReportingApiIntegrationTest.us36_noDonationsAndOpenCampaignCannotCreateOfficialHandover<br>[Vitest] sprint3-flows.test.jsx › US36 AC3 a campaign without donations shows 0 and disables every ha… | ĐẠT |
| TC_US36_AC4 | Không đủ điều kiện / quyền | Đợt chưa kết thúc | Đợt còn đang mở. | Ban quản trị xuất biên bản giao nhận. | Hệ thống cảnh báo và chỉ cho xuất bản nháp. | [MockMvc+H2] ReportingApiIntegrationTest.us36_noDonationsAndOpenCampaignCannotCreateOfficialHandover<br>[Vitest] sprint3-flows.test.jsx › US36 AC1/AC4 open campaign shows totals, warns and only allows a dr… | ĐẠT |
| TC_US36_AC5 | Hệ thống xử lý | Tổng khớp khoản đã ghi | Đợt có nhiều khoản đóng góp. | Xem thống kê. | Tổng tiền đợt bằng tổng các khoản đã ghi nhận. | [MockMvc+H2] ReportingApiIntegrationTest.us36_statisticsSumRecordedDonations | ĐẠT |

Test tự động khác của US-36: `[JUnit] ReportingRulesTest.amountInWordsReadsVietnameseNumbers`; `[Vitest] sprint3-flows.test.jsx › US36 accountant can view statistics but not create or cancel handovers`

### US-37 – Báo cáo cư trú, biến động, PCCC

As a cơ quan chức năng hoặc ban quản trị, I want to xem và xuất báo cáo cư trú, biến động và PCCC theo hộ, tầng, so that phục vụ quản lý cư trú, PCCC.

- Vai trò: Cơ quan chức năng / Ban quản trị. Tài khoản thử: vanthang, haian. Màn hình: `/bao-cao-cu-tru`.
- Dữ liệu kiểm thử: Nhóm theo hộ hoặc theo tầng. Tầng không tồn tại: 99. Xem chi tiết cá nhân: phải nhập mục đích; BQT phải nhập thêm số văn bản yêu cầu.

| Mã TC | Loại | Tên | Tiền điều kiện | Thao tác | Kết quả mong đợi | Test tự động | Kết quả |
|---|---|---|---|---|---|---|---|
| TC_US37_AC1 | Thành công | Báo cáo cư trú | Cơ quan chức năng có quyền xem báo cáo. | Chọn báo cáo cư trú theo hộ hoặc tầng. | Hệ thống hiển thị số người cư trú và tình trạng cư trú. | [MockMvc+H2] ReportingApiIntegrationTest.us37_residenceSummaryByHouseholdAndFloor<br>[Vitest] sprint3-flows.test.jsx › US37 AC1/AC4 default report is a summary without personal data; BQT… | ĐẠT |
| TC_US37_AC2 | Thất bại | Không có dữ liệu | Hộ hoặc tầng chọn không tồn tại. | Chọn báo cáo cư trú. | Hệ thống báo không có dữ liệu. | [MockMvc+H2] ReportingApiIntegrationTest.us37_unknownTargetForbiddenRolesAndFutureDate<br>[Vitest] sprint3-flows.test.jsx › US37 AC2 a missing household or floor shows a no-data message | ĐẠT |
| TC_US37_AC3 | Không đủ điều kiện / quyền | Không có quyền | Người dùng không phải cơ quan chức năng hoặc Ban quản trị. | Mở báo cáo cư trú. | Hệ thống từ chối. | [MockMvc+H2] ReportingApiIntegrationTest.us37_unknownTargetForbiddenRolesAndFutureDate<br>[Vitest] sprint3-flows.test.jsx › US37 AC3 accountant and resident cannot open the residence report | ĐẠT |
| TC_US37_AC4 | Hệ thống xử lý | Ẩn thông tin cá nhân | Báo cáo gửi cho bên ngoài. | Xuất báo cáo tổng hợp. | Báo cáo không chứa thông tin cá nhân chi tiết, trừ khi cơ quan có thẩm quyền yêu cầu và được ghi log. | [MockMvc+H2] ReportingApiIntegrationTest.us37_personalDetailNeedsPurposeAndIsLogged<br>[Vitest] sprint3-flows.test.jsx › US37 AC4 authority needs a purpose but the request reference is opt… | ĐẠT |

Test tự động khác của US-37: `[MockMvc+H2] ReportingApiIntegrationTest.us37_movementsAndFireSafetyReports`; `[MockMvc+H2] ReportingApiIntegrationTest.residencyDashboardCountsStatusesAndRecentMovements`; `[Vitest] sprint3-flows.test.jsx › US37 movements and fire-safety tabs request their own endpoints`

### US-38 – Quản lý danh mục căn hộ

As a ban quản trị, I want to quản lý danh mục căn hộ (số căn hộ, tầng, diện tích), so that hộ gia đình được gắn đúng căn hộ và phí theo m² tính đúng diện tích.

- Vai trò: Ban quản trị. Tài khoản thử: haian (ghi), mailan (chỉ xem). Màn hình: `/can-ho`.
- Dữ liệu kiểm thử: Căn hộ mới: số 'T1201', tầng 12, diện tích 75,5 m². Trùng: số 101. Biên: tầng 0, tầng 61, diện tích 0, diện tích 1000,01. 42 căn hộ mẫu.

| Mã TC | Loại | Tên | Tiền điều kiện | Thao tác | Kết quả mong đợi | Test tự động | Kết quả |
|---|---|---|---|---|---|---|---|
| TC_US38_AC1 | Thành công | Thêm căn hộ | Ban quản trị đã đăng nhập. | Nhập số căn hộ, tầng (1–60), diện tích (>0, ≤1000 m²) và lưu. | Căn hộ được tạo và có thể chọn khi tạo hộ gia đình. | [JUnit] ApartmentAndHouseholdServiceTest.createApartment_success_normalizesApartmentNo<br>[Vitest] forms.test.jsx › creates and updates apartment separately from household | ĐẠT |
| TC_US38_AC2 | Thất bại | Trùng số căn hộ | Số căn hộ đã tồn tại. | Lưu căn hộ. | Hệ thống từ chối và báo trùng số căn hộ. | [JUnit] ApartmentAndHouseholdServiceTest.createApartment_duplicate_throwsDuplicateException | ĐẠT |
| TC_US38_AC3 | Không đủ điều kiện | Không có quyền sửa | Người dùng là kế toán. | Thêm/sửa căn hộ. | Hệ thống từ chối (kế toán chỉ được xem). | – | CHƯA THỰC THI |
| TC_US38_AC4 | Hệ thống | Diện tích dùng để tính phí | Căn hộ đã có diện tích. | Lập danh sách thu khoản tính theo m². | Số tiền = diện tích căn hộ × đơn giá. | [JUnit] MonthlyAutoBillingServiceTest.runForMonth_createsPeriod_generatesAllMonthlyFixedAndAreaFees_andSendsNotices<br>[Vitest] supplement-flows.test.jsx › US13 displays server formula and exact amount; missing area links t… | ĐẠT |

Test tự động khác của US-38: `[JUnit] ApartmentAndHouseholdServiceTest.updateApartment_success_updatesFields`

## 5. Test case giao diện

| Mã TC | Màn hình | Mục tiêu | Các bước | Kết quả mong đợi | Test tự động | Kết quả |
|---|---|---|---|---|---|---|
| UI-01 | /dang-nhap | Trang đăng nhập dùng bảng màu chung và phông chữ tiếng Việt cục bộ | Mở /dang-nhap ở khung 1440×1000 và 390×844. | Tiêu đề, ô nhập, nút hiển thị đúng dấu tiếng Việt; màu lấy từ biến trong theme.css; không tải phông từ ngoài. | [Playwright] theme.spec.js › login uses the shared palette and local Vietnamese font | ĐẠT |
| UI-02 | /dang-nhap | Đăng nhập sai không hiện thông báo 'phiên hết hạn' | Nhập sai mật khẩu rồi bấm Đăng nhập. | Chỉ hiện 'Sai tài khoản hoặc mật khẩu'; không có thông báo phiên hết hạn; vẫn ở trang đăng nhập. | [Vitest] flows.test.jsx › US08 AC2 invalid credentials do not show expired-token notice | ĐẠT |
| UI-03 | Route được bảo vệ | Mở thẳng route cần đăng nhập khi chưa đăng nhập | Chưa đăng nhập, mở /ho-gia-dinh. | Chuyển về /dang-nhap; không lộ dữ liệu. | [Playwright] smoke.spec.js › built app: direct protected route requires login | ĐẠT |
| UI-04 | Sidebar | Menu của Ban quản trị có đủ 5 nhóm, đúng thứ tự | Đăng nhập BQT, quan sát sidebar. | Đủ 5 nhóm mục theo components/navigation.js, đúng thứ tự. | [Vitest] dashboard.test.jsx › BQT có đủ 5 nhóm, đúng thứ tự mục | ĐẠT |
| UI-05 | Sidebar | Menu của Cư dân, Kế toán, Cơ quan chức năng đúng cấu trúc; Đăng xuất ở cuối nhóm Cá nhân | Đăng nhập lần lượt 3 vai trò. | Mỗi vai trò chỉ thấy mục của mình; Đăng xuất luôn ở cuối nhóm CÁ NHÂN. | [Vitest] dashboard.test.jsx › RESIDENT, ACCOUNTANT, AUTHORITY theo đúng cấu trúc<br>[Vitest] dashboard.test.jsx › Đăng xuất nằm cuối nhóm CÁ NHÂN ở cả 4 vai trò<br>[Vitest] services.test.jsx › menu chỉ hiện đúng mục theo vai trò | ĐẠT |
| UI-06 | Sidebar | Tài khoản nhiều vai trò không bị lặp mục; mục đang chọn sáng đúng | Đăng nhập tài khoản có 2 vai trò, mở một route con. | Không có mục trùng; mục cha của route con được đánh dấu đang chọn. | [Vitest] dashboard.test.jsx › tài khoản nhiều vai trò không bị lặp mục<br>[Vitest] dashboard.test.jsx › mục đang chọn tính cả route con và tab | ĐẠT |
| UI-07 | Sidebar | Thu gọn và mở nhóm menu | Bấm tiêu đề nhóm. | Nhóm thu gọn/mở ra; trạng thái các nhóm khác không đổi. | [Vitest] dashboard.test.jsx › nhóm sidebar thu gọn/mở ra được, Đăng xuất trong nhóm CÁ NHÂN | ĐẠT |
| UI-08 | Thanh trên | Chuông thông báo của cư dân | Đăng nhập cư dân khi còn/không còn thông báo chưa đọc. | Còn chưa đọc: chuông rung, có chấm tròn và số; hết chưa đọc: chuông bình thường. | [Vitest] dashboard.test.jsx › chuông rung và có chấm tròn khi còn thông báo chưa đọc<br>[Vitest] dashboard.test.jsx › chuông bình thường khi không còn thông báo chưa đọc<br>[Vitest] notification-flows.test.jsx › navigation shows the unread badge for residents and the new menus p… | ĐẠT |
| UI-09 | / (dashboard) | Dashboard BQT hiển thị số liệu, phân quyền, trạng thái lỗi và trạng thái rỗng | Đăng nhập BQT; đổi vai trò; giả lập API lỗi 503 và API trả rỗng. | Thẻ thống kê hiện đúng số liệu; lỗi API hiện thông báo thay vì trang trắng; dữ liệu rỗng hiện trạng thái rỗng. | [Playwright] dashboard.spec.js › dashboard: real UI preview, role permissions, failure and empty states | ĐẠT |
| UI-10 | / (dashboard) | Số liệu dashboard tính đúng | Mở dashboard Kế toán và Cơ quan chức năng. | Chưa thu = cần thu − đã thu; nợ quá hạn không gồm nhóm chưa đến hạn; cơ cấu khoản thu gộp phần sau loại thứ 5 vào 'Phí khác'; đủ 3 nhóm tình trạng cư trú. | [Vitest] dashboard.test.jsx › thu phí theo tháng: chưa thu = cần thu − đã thu<br>[Vitest] dashboard.test.jsx › công nợ quá hạn bỏ nhóm chưa đến hạn<br>[Vitest] dashboard.test.jsx › cơ cấu khoản thu gộp phần sau loại thứ 5 vào Phí khác<br>[Vitest] dashboard.test.jsx › tình trạng cư trú đủ 3 nhóm<br>[Vitest] dashboard.test.jsx › Cơ quan chức năng thấy thẻ cư trú từ API tổng quan | ĐẠT |
| UI-11 | Danh sách | Danh sách đáp ứng trên desktop và mobile; modal giữ focus | Mở danh sách hộ ở 1440×1000 và 390×844, mở modal thêm mới, bấm Tab liên tục rồi Esc. | Bảng không tràn ngang trên mobile; focus chỉ chạy trong modal; đóng modal thì focus trở về nút đã mở. | [Playwright] smoke.spec.js › built app: login, responsive list, modal focus and session logout<br>[Vitest] forms.test.jsx › modal traps keyboard focus and returns focus on close | ĐẠT |
| UI-12 | DatePicker | Chọn ngày bằng lịch | Bấm ô ngày, chọn một ngày. | Ô hiển thị dd/mm/yyyy; giá trị gửi đi là yyyy-mm-dd. | [Vitest] datepicker.test.jsx › opens calendar popup on click, picks a date, formats dd/mm/yyyy and… | ĐẠT |
| UI-13 | DatePicker | Giới hạn min/max và nhập tay | Mở lịch có min/max; gõ '15/01/2027' rồi '2027-01-15'. | Ngày ngoài khoảng bị vô hiệu; cả hai dạng nhập tay đều được nhận. | [Vitest] datepicker.test.jsx › disables dates outside min/max bounds<br>[Vitest] datepicker.test.jsx › accepts both dd/mm/yyyy and yyyy-mm-dd text input | ĐẠT |
| UI-14 | DatePicker | Phím Esc trong modal; chọn tháng; chọn ngày hạn nộp 1–28 | Mở lịch trong modal rồi bấm Esc; mở ô chọn tháng; mở ô ngày hạn nộp. | Esc chỉ đóng lịch, không đóng modal; ô tháng mở lưới tháng; ô hạn nộp chỉ có ngày 1–28. | [Vitest] datepicker.test.jsx › closes only the calendar popup on Escape inside a Modal<br>[Vitest] datepicker.test.jsx › opens month popup for type=<br>[Vitest] datepicker.test.jsx › opens 1-28 day-of-month popup and emits selected day | ĐẠT |
| UI-15 | Giao diện tối | Chế độ tối theo hệ thống, dùng được bàn phím, nhớ lựa chọn | Đổi prefers-color-scheme; dùng Tab/Enter trên nút đổi giao diện; tải lại trang. | Giao diện theo hệ thống khi chưa chọn; lựa chọn thủ công được lưu sau khi tải lại. | [Playwright] dark-mode.spec.js › theme follows system, supports keyboard and persists an explicit ch… | ĐẠT |
| UI-16 | Giao diện tối | Form, điều hướng và bản in ở chế độ tối cho 4 vai trò | Bật chế độ tối, mở form và sidebar bằng 4 vai trò; xem bản in. | Chữ đủ tương phản; bản in dùng nền sáng. | [Playwright] dark-mode.spec.js › dark forms, navigation and print for ${role} (BQT, ACCOUNTANT, RESI… | ĐẠT |
| UI-17 | Giao diện sáng | Form và điều hướng dùng chung một theme cho 4 vai trò | Mở form và sidebar bằng 4 vai trò. | Cùng bảng màu, cùng kiểu nút và ô nhập. | [Playwright] theme.spec.js › shared forms and navigation use the same theme for ${role} (BQT, AC… | ĐẠT |
| UI-18 | Form hộ gia đình | Lỗi hiển thị cạnh trường; không gửi hai lần | Gửi form thiếu dữ liệu; gửi form trùng mã hộ; bấm Lưu hai lần liên tiếp. | Lỗi nằm ngay dưới trường sai (kể cả trường lồng head.identityNumber); chỉ một request được gửi. | [Vitest] forms.test.jsx › US01 rejects invalid household locally<br>[Vitest] forms.test.jsx › US01 AC2 maps duplicate code, apartment and nested identity errors<br>[Vitest] forms.test.jsx › US01 AC1 submits household with selected apartmentId and nested hea… | ĐẠT |
| UI-19 | Form tài khoản | Lỗi trùng tên đăng nhập và ràng buộc liên kết nhân khẩu | Tạo tài khoản trùng username; tạo tài khoản cư dân không chọn nhân khẩu. | Lỗi trùng hiện cạnh ô username; không cho tạo tài khoản cư dân khi chưa chọn nhân khẩu. | [Vitest] forms.test.jsx › US09 AC2 displays duplicate username beside field<br>[Vitest] forms.test.jsx › US09 requires resident link before creating resident account | ĐẠT |
| UI-20 | /ho-so | Tài khoản dùng mật khẩu tạm bị buộc đổi mật khẩu | Đăng nhập tài khoản có mustChangePassword = true (ví dụ maido), thử mở trang khác. | Luôn bị đưa về tab Đổi mật khẩu cho tới khi đổi xong; tài khoản bình thường không bị chặn. | [Vitest] must-change-password.test.jsx › tài khoản dùng mật khẩu tạm bị chuyển về tab đổi mật khẩu<br>[Vitest] must-change-password.test.jsx › tài khoản bình thường vẫn vào được chức năng khác | ĐẠT |
| UI-21 | Phiên làm việc | Hết phiên và đăng xuất | Để phiên quá hạn; nhận phản hồi 401 dạng HTML; bấm Đăng xuất. | Tự đăng xuất, xóa token và dữ liệu trong sessionStorage, hiện lý do; đăng xuất chủ động cũng xóa sạch phiên. | [Vitest] flows.test.jsx › US08 expires an idle session at stored expiry and clears data on lo…<br>[Vitest] flows.test.jsx › US08 explicitly logs out and clears the session<br>[Vitest] http.test.js › handles an HTML 401 as an expired session | ĐẠT |
| UI-22 | Xử lý lỗi mạng | Mất mạng, phản hồi hỏng, quá thời gian chờ, hủy request | Giả lập lỗi mạng, JSON hỏng, request treo, người dùng rời trang. | Hiện thông báo dễ hiểu; thao tác ghi không tự gửi lại; request bị hủy không báo lỗi. | [Vitest] http.test.js › handles network failures and malformed success envelopes<br>[Vitest] http.test.js › times out requests without retrying mutations<br>[Vitest] http.test.js › preserves cancellation | ĐẠT |
| UI-23 | /tim-kiem | Tìm kiếm không hiện kết quả cũ | Gõ nhanh hai từ khóa liên tiếp. | Chỉ kết quả của từ khóa sau cùng được hiển thị. | [Vitest] supplement-flows.test.jsx › US04 discards stale search results after a newer query | ĐẠT |
| UI-24 | Các trang nghiệp vụ | Trang mới mở không có khung báo lỗi rỗng | Mở lần lượt các trang tìm kiếm, khoản thu, kỳ thu. | Không có khung lỗi trống xuất hiện khi chưa có lỗi. | [Vitest] supplement-flows.test.jsx › new pages do not render empty error banners | ĐẠT |
| UI-25 | /thong-bao, /chuyen-khoan | Cư dân xem danh sách, chi tiết thông báo và mã QR ở desktop/mobile | Đăng nhập cư dân, mở /thong-bao, mở một thông báo, mở /chuyen-khoan. | Danh sách, chi tiết và QR hiển thị đủ ở cả hai khung hình. | [Playwright] notifications.spec.js › resident: notification list, detail and bank transfer QR | ĐẠT |
| UI-26 | /ky-thu/:id, /thong-bao-da-gui, /tai-khoan-ngan-hang | BQT xem thông báo của kỳ, lịch sử gửi, form soạn và tài khoản ngân hàng | Đăng nhập BQT, đi qua 4 màn hình. | Các màn hình hiển thị đúng ở desktop và mobile. | [Playwright] notifications.spec.js › manager: period notifications, history, compose form and bank account | ĐẠT |
| UI-27 | /de-nghi | Cư dân gửi và hủy đề nghị ở desktop/mobile | Đăng nhập cư dân, gửi đề nghị rồi hủy. | Trạng thái đổi PENDING → CANCELLED; nút thao tác ẩn sau khi hủy. | [Playwright] resident-requests.spec.js › US05 resident submits and cancels a request on desktop/mobile<br>[Vitest] resident-request-flows.test.jsx › cancel conflict reloads detail and removes actions after another de… | ĐẠT |
| UI-28 | /duyet-de-nghi/:id | BQT xem phần khác biệt, duyệt khách tạm trú, mở lịch sử nhân khẩu | Đăng nhập BQT, mở đề nghị, duyệt, bấm liên kết sang nhân khẩu. | Hiện bảng so sánh cũ/mới; sau khi duyệt có liên kết tới lịch sử cư trú. | [Playwright] resident-requests.spec.js › US06 BQT approves a guest and opens resulting resident history<br>[Vitest] resident-request-flows.test.jsx › BQT handles outdated information and can reject rather than overwrite | ĐẠT |
| UI-29 | /tim-kiem, /nhan-khau/:id, /khoan-thu, /ky-thu | Tìm kiếm, biến động, khoản thu, kỳ thu ở hai khung hình | Đi qua 4 màn hình ở 1440×1000 và 390×844. | Các thao tác chính làm được ở cả hai khung hình. | [Playwright] supplement.spec.js › supplement: search, movement, fees and billing work at desktop/mobi… | ĐẠT |
| UI-30 | Nút xuất file | Tải file báo cáo | Bấm Xuất Excel/PDF. | File được lưu với tên trong header filename*; lỗi dạng JSON được hiện thành thông báo, không lưu file hỏng. | [Vitest] sprint3-flows.test.jsx › download saves the file, reads filename*/export headers and sends B…<br>[Vitest] sprint3-flows.test.jsx › download turns a JSON error body into ApiError instead of saving a … | ĐẠT |
| UI-31 | /sua-chua | Tải ảnh đính kèm yêu cầu sửa chữa | Chọn ảnh hợp lệ; chọn ảnh quá 5 MB; chọn tệp không phải ảnh. | Ảnh hợp lệ hiện xem trước và được gửi kèm; ảnh sai bị từ chối kèm lý do. | [Vitest] services.test.jsx › kiểm tra ảnh và thao tác đổi chỗ<br>[Vitest] services.test.jsx › cư dân tải ảnh rồi gửi kèm yêu cầu<br>[Vitest] sprint3-flows.test.jsx › upload posts FormData without a manual Content-Type and unwraps data | ĐẠT |
| UI-32 | /thu-ho | Lưới nhập thu hộ bị khóa khi kỳ đã đóng hoặc dòng đã có tiền nộp | Mở /thu-ho với kỳ CLOSED; mở kỳ OPEN có dòng đã thanh toán. | Lưới chỉ đọc, hiện trạng thái kỳ; dòng đã thanh toán không sửa được. | [Vitest] sprint3-flows.test.jsx › US29 AC3 locks the grid and shows the period status when the period…<br>[Vitest] sprint3-flows.test.jsx › US29 shows the server period error when saving is refused and locks… | ĐẠT |
| UI-33 | Danh sách có phân trang | Lọc và phân trang phía máy chủ | Ở /ho-gia-dinh và /nhan-khau, nhập từ khóa, chọn trạng thái, chuyển trang. | Tham số search/status/page được gửi lên API; bảng hiển thị trang do máy chủ trả. | [Vitest] flows.test.jsx › household list sends search/status/page to API and renders server p…<br>[Vitest] flows.test.jsx › resident list displays overdue and sends status filter<br>[Vitest] resident-request-flows.test.jsx › my request list applies status and type filters with page reset | ĐẠT |
| UI-34 | Phân quyền hiển thị | Vai trò chỉ xem không thấy nút ghi | Đăng nhập Kế toán, mở hộ gia đình, nhân khẩu, lịch sử thông báo. | Không có nút Thêm/Sửa/Xóa; vẫn xem được dữ liệu. | [Vitest] flows.test.jsx › US09 accountant can read household and residents without mutation c…<br>[Vitest] supplement-flows.test.jsx › US03 accountant sees history but cannot record changes<br>[Vitest] notification-flows.test.jsx › US26 AC4: accountant sees the history but cannot compose a building… | ĐẠT |

## 6. Test case tích hợp

| Mã TC | Nhóm | US | Mục tiêu | Cách thực hiện | Kết quả mong đợi | Kết quả | Ghi chú |
|---|---|---|---|---|---|---|---|
| INT-01 | API | US-34 | Tổng quan kỳ trả đúng đã thu, còn thiếu và tỷ lệ hoàn thành. | [MockMvc+H2] ReportingApiIntegrationTest.us34_overviewShowsPaidOutstandingAndRate | Tổng quan kỳ trả đúng đã thu, còn thiếu và tỷ lệ hoàn thành. | ĐẠT | Đạt khi tắt Flyway; ở cấu hình mặc định cả lớp không khởi động (BUG-01). |
| INT-02 | API | US-34 | Kỳ không có giao dịch trả 200 với số liệu bằng 0. | [MockMvc+H2] ReportingApiIntegrationTest.us34_periodWithoutDataReturnsZerosNotError | Kỳ không có giao dịch trả 200 với số liệu bằng 0. | ĐẠT | Đạt khi tắt Flyway; ở cấu hình mặc định cả lớp không khởi động (BUG-01). |
| INT-03 | API | US-34 | Cư dân và cơ quan chức năng nhận 403; không token nhận 401. | [MockMvc+H2] ReportingApiIntegrationTest.us34_residentAndAuthorityAreRejected | Cư dân và cơ quan chức năng nhận 403; không token nhận 401. | ĐẠT | Đạt khi tắt Flyway; ở cấu hình mặc định cả lớp không khởi động (BUG-01). |
| INT-04 | API | US-34 | Thống kê theo tháng và năm bằng tổng dữ liệu gốc. | [MockMvc+H2] ReportingApiIntegrationTest.us34_statisticsByMonthAndYearMatchSourceTotals | Thống kê theo tháng và năm bằng tổng dữ liệu gốc. | ĐẠT | Đạt khi tắt Flyway; ở cấu hình mặc định cả lớp không khởi động (BUG-01). |
| INT-05 | API | US-35 | Báo cáo tổng hợp khớp tổng phiếu thu. | [MockMvc+H2] ReportingApiIntegrationTest.us35_summaryReportReconcilesWithReceipts | Báo cáo tổng hợp khớp tổng phiếu thu. | ĐẠT | Đạt khi tắt Flyway; ở cấu hình mặc định cả lớp không khởi động (BUG-01). |
| INT-06 | API | US-35 | Ba loại báo cáo còn lại khớp số liệu. | [MockMvc+H2] ReportingApiIntegrationTest.us35_otherReportTypesReconcile | Ba loại báo cáo còn lại khớp số liệu. | ĐẠT | Đạt khi tắt Flyway; ở cấu hình mặc định cả lớp không khởi động (BUG-01). |
| INT-07 | API | US-35 | Khoảng ngày sai trả 400 VALIDATION_ERROR; vai trò không được phép trả 403. | [MockMvc+H2] ReportingApiIntegrationTest.us35_invalidRangeAndForbiddenRoles | Khoảng ngày sai trả 400 VALIDATION_ERROR; vai trò không được phép trả 403. | ĐẠT | Đạt khi tắt Flyway; ở cấu hình mặc định cả lớp không khởi động (BUG-01). |
| INT-08 | API | US-35 | Xuất XLSX và PDF đúng Content-Type, có X-Export-Id và ghi report_access_log. | [MockMvc+H2] ReportingApiIntegrationTest.us35_exportsExcelAndPdfAndLogsAccess | Xuất XLSX và PDF đúng Content-Type, có X-Export-Id và ghi report_access_log. | ĐẠT | Đạt khi tắt Flyway; ở cấu hình mặc định cả lớp không khởi động (BUG-01). |
| INT-09 | API | US-36 | Tổng tiền đợt bằng tổng các khoản đã ghi. | [MockMvc+H2] ReportingApiIntegrationTest.us36_statisticsSumRecordedDonations | Tổng tiền đợt bằng tổng các khoản đã ghi. | ĐẠT | Đạt khi tắt Flyway; ở cấu hình mặc định cả lớp không khởi động (BUG-01). |
| INT-10 | API | US-36 | Đợt chưa có đóng góp trả NO_DONATIONS; đợt còn mở trả CAMPAIGN_NOT_ENDED. | [MockMvc+H2] ReportingApiIntegrationTest.us36_noDonationsAndOpenCampaignCannotCreateOfficialHandover | Đợt chưa có đóng góp trả NO_DONATIONS; đợt còn mở trả CAMPAIGN_NOT_ENDED. | ĐẠT | Đạt khi tắt Flyway; ở cấu hình mặc định cả lớp không khởi động (BUG-01). |
| INT-11 | API | US-36 | Lập biên bản chính thức, xuất PDF, hủy có lý do. | [MockMvc+H2] ReportingApiIntegrationTest.us36_createExportAndCancelOfficialHandover | Lập biên bản chính thức, xuất PDF, hủy có lý do. | ĐẠT | Đạt khi tắt Flyway; ở cấu hình mặc định cả lớp không khởi động (BUG-01). |
| INT-12 | API | US-37 | Tổng hợp cư trú theo hộ và theo tầng. | [MockMvc+H2] ReportingApiIntegrationTest.us37_residenceSummaryByHouseholdAndFloor | Tổng hợp cư trú theo hộ và theo tầng. | ĐẠT | Đạt khi tắt Flyway; ở cấu hình mặc định cả lớp không khởi động (BUG-01). |
| INT-13 | API | US-37 | Hộ/tầng không tồn tại, vai trò sai, ngày tương lai đều bị từ chối đúng mã. | [MockMvc+H2] ReportingApiIntegrationTest.us37_unknownTargetForbiddenRolesAndFutureDate | Hộ/tầng không tồn tại, vai trò sai, ngày tương lai đều bị từ chối đúng mã. | ĐẠT | Đạt khi tắt Flyway; ở cấu hình mặc định cả lớp không khởi động (BUG-01). |
| INT-14 | API | US-37 | Xem chi tiết cá nhân phải có mục đích và được ghi nhật ký. | [MockMvc+H2] ReportingApiIntegrationTest.us37_personalDetailNeedsPurposeAndIsLogged | Xem chi tiết cá nhân phải có mục đích và được ghi nhật ký. | ĐẠT | Đạt khi tắt Flyway; ở cấu hình mặc định cả lớp không khởi động (BUG-01). |
| INT-15 | API | US-37 | Báo cáo biến động và PCCC trả dữ liệu đúng. | [MockMvc+H2] ReportingApiIntegrationTest.us37_movementsAndFireSafetyReports | Báo cáo biến động và PCCC trả dữ liệu đúng. | ĐẠT | Đạt khi tắt Flyway; ở cấu hình mặc định cả lớp không khởi động (BUG-01). |
| INT-16 | API | US-37 | Thẻ cư trú đếm đúng trạng thái và biến động gần đây. | [MockMvc+H2] ReportingApiIntegrationTest.residencyDashboardCountsStatusesAndRecentMovements | Thẻ cư trú đếm đúng trạng thái và biến động gần đây. | ĐẠT | Đạt khi tắt Flyway; ở cấu hình mặc định cả lớp không khởi động (BUG-01). |
| INT-17 | API | US-33 | Vòng đời góp ý từ gửi tới phản hồi; kiểm tra 403 cho vai trò sai. | [MockMvc+H2] ReportingApiIntegrationTest.us33_feedbackLifecycle | Vòng đời góp ý từ gửi tới phản hồi; kiểm tra 403 cho vai trò sai. | ĐẠT | Đạt khi tắt Flyway; ở cấu hình mặc định cả lớp không khởi động (BUG-01). |
| INT-18 | API | US-29 | Cấu hình đơn giá, nhập khoản thu hộ, lỗi dữ liệu, kỳ đóng, tải file mẫu. | [MockMvc+H2] ReportingApiIntegrationTest.us29_configureRateAndEnterCharges | Cấu hình đơn giá, nhập khoản thu hộ, lỗi dữ liệu, kỳ đóng, tải file mẫu. | ĐẠT | Đạt khi tắt Flyway; ở cấu hình mặc định cả lớp không khởi động (BUG-01). |
| INT-19 | API | US-31, US-32 | NEW → IN_PROGRESS → DONE, lịch sử 3 dòng, chuyển sai trả INVALID_STATUS_TRANSITION, 403 cho vai trò sai. | [MockMvc+H2] ReportingApiIntegrationTest.us31_us32_repairRequestLifecycle | NEW → IN_PROGRESS → DONE, lịch sử 3 dòng, chuyển sai trả INVALID_STATUS_TRANSITION, 403 cho vai trò sai. | ĐẠT | Đạt khi tắt Flyway; ở cấu hình mặc định cả lớp không khởi động (BUG-01). |
| INT-20 | API | US-30 | Đăng ký chờ duyệt, trùng biển số trả 409, hộ khác và vai trò sai trả 403, duyệt và ngừng gửi. | [MockMvc+H2] ReportingApiIntegrationTest.us30_vehicleRegistrationLifecycle | Đăng ký chờ duyệt, trùng biển số trả 409, hộ khác và vai trò sai trả 403, duyệt và ngừng gửi. | ĐẠT | Đạt khi tắt Flyway; ở cấu hình mặc định cả lớp không khởi động (BUG-01). |
| INT-21 | API | US-07 | Tra cứu theo CCCD và ghi report_access_log. | [MockMvc+H2] ReportingApiIntegrationTest.us07_authorityLookupByIdentityNumberIsLogged | Tra cứu theo CCCD và ghi report_access_log. | ĐẠT | Đạt khi tắt Flyway; ở cấu hình mặc định cả lớp không khởi động (BUG-01). |
| INT-22 | API | US-28 | Lập phí gửi xe từ xe ACTIVE, chạy lại không sinh trùng, đổi chỗ để xe. | [MockMvc+H2] ReportingApiIntegrationTest.us28_parkingBillingAndSlotChange | Lập phí gửi xe từ xe ACTIVE, chạy lại không sinh trùng, đổi chỗ để xe. | ĐẠT | Đạt khi tắt Flyway; ở cấu hình mặc định cả lớp không khởi động (BUG-01). |
| INT-23 | API | US-31 | Tải ảnh, giới hạn ảnh, tài khoản cùng hộ xem được, hộ khác bị 403. | [MockMvc+H2] ReportingApiIntegrationTest.us31_attachmentsAndHouseholdVisibility | Tải ảnh, giới hạn ảnh, tài khoản cùng hộ xem được, hộ khác bị 403. | ĐẠT | Đạt khi tắt Flyway; ở cấu hình mặc định cả lớp không khởi động (BUG-01). |
| INT-24 | Hạ tầng | – | Khởi động toàn bộ ngữ cảnh Spring | BluemoonApplicationTests.contextLoads | Ngữ cảnh khởi động với cấu hình mặc định. | ĐẠT | Đạt sau khi sửa BUG-03: test tự khai báo H2, không cần application.properties. |
| INT-25 | Hạ tầng | – | Bộ test tích hợp chạy với Flyway bật (cấu hình mặc định) | ./mvnw test | 23 test tích hợp chạy trên H2. | ĐẠT | Đạt sau khi sửa BUG-01: 23/23 test, Flyway tắt trong lớp test. |
| INT-26 | Hạ tầng | – | Flyway V1 tạo 29 bảng và nạp dữ liệu mẫu trên PostgreSQL 17 trống | ./mvnw spring-boot:run với CSDL bluemoon trống | Bảng flyway_schema_history có bản ghi version 1; 29 bảng nghiệp vụ; đăng nhập được bằng haian. | ĐẠT | Chạy thủ công ngày 22/12/2026 trên PostgreSQL 17.2 trống: V1 áp dụng thành công (sau khi sửa BUG-12), đăng nhập được bằng 11 tài khoản mẫu; API trả 42 căn hộ, 26 hộ, 8 khoản thu, kỳ PERIOD-202612. |
| INT-27 | Hạ tầng | – | Docker Compose: db, backend, frontend đều healthy | docker compose up -d --build --wait | docker compose ps báo 3 dịch vụ healthy; http://localhost:3000 mở được. | BỊ CHẶN | Máy kiểm thử không có Docker. Đường dẫn ./frontend2 đã sửa (BUG-02); bản JAR đã chạy được với profile docker và /health trả UP, nhưng chưa build image và chưa chạy docker compose. |
| INT-28 | Hạ tầng | – | Proxy dev của Vite bỏ tiền tố /api/v1 trước khi gọi backend | node --test tests/proxy.test.mjs | /api/v1/me được chuyển thành /me tới http://localhost:8080. | ĐẠT | proxy.test.mjs (1 test). |
| INT-29 | Hạ tầng | – | Trình khởi tạo dữ liệu demo (profile docker) | DemoDataInitializerTest (3 test) | Tạo 4 tài khoản với mật khẩu đã băm; không ghi đè dữ liệu có sẵn; từ chối khi thiếu mật khẩu. | ĐẠT | 3/3 test đạt. Trên hệ thống thật lớp này không tạo gì vì migration đã nạp dữ liệu (BUG-07, đã cập nhật DOCKER.md). |
| INT-30 | Hạ tầng | – | Đồng bộ sequence sau khi nạp dữ liệu có id tường minh | DatabaseSequenceSynchronizerTest (2 test) | Chạy script đồng bộ; lỗi được bắt và không làm dừng ứng dụng. | ĐẠT | 2/2 test đạt. Lỗi câu SQL trên PostgreSQL thật đã sửa và kiểm tra lại (BUG-13). |
| INT-31 | Hạ tầng | – | Health check của profile docker | DockerHealthTest (1 test) | /health trả UP sau khi khởi động xong và truy vấn được CSDL; khi lỗi trả DOWN, không lộ chi tiết. | ĐẠT | 1/1 test đạt; ngoài ra GET /health trả 200 UP khi chạy JAR với profile docker trên PostgreSQL 17.2. |
| INT-32 | Liên phân hệ | – | Duyệt đề nghị tạm vắng ghi biến động; duyệt tạm trú tạo nhân khẩu | ResidentRequestServiceTest.approve_temporaryAbsence_callsRecordMovement, approve_temporaryResidence_callsCreateResident | ResidentRequestService gọi ResidentService đúng tham số. | ĐẠT | Kiểm thử ở mức service với đối tượng giả; chưa chạy trên CSDL thật. |
| INT-33 | Liên phân hệ | – | Tác vụ đầu tháng: tạo kỳ, lập khoản phải thu, lập phí gửi xe, gửi thông báo một lần | MonthlyAutoBillingServiceTest (3 test) | Chạy lại không sinh trùng; không có khoản phù hợp thì không đánh dấu đã lập và không gửi. | ĐẠT | 3/3 test đạt. |
| INT-34 | Liên phân hệ | – | Thu tiền mặt cập nhật công nợ và chống ghi đồng thời | PaymentServiceTest (5 test) | Nộp đủ/một phần đúng số dư; sai phiên bản trả VERSION_CONFLICT; kỳ đóng trả PERIOD_CLOSED. | ĐẠT | 5/5 test đạt. |
| INT-35 | Liên phân hệ | – | Nhân khẩu chuyển đi thì tài khoản liên kết bị vô hiệu hóa | ResidentServiceMovementTest.recordMovement_moveOut_deactivatesLinkedAccount | Tài khoản cư dân gắn với nhân khẩu bị khóa sau biến động chuyển đi. | ĐẠT | 1/1 test đạt. |
