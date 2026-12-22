# Báo cáo kiểm thử – BlueMoon

> BlueMoon · nhánh sprint_2 · commit 9513525 kèm bản sửa lỗi ngày 22/12/2026 · chạy ngày 22/12/2026. Danh sách test case: [TEST_CASES.md](TEST_CASES.md). Kiểm thử API: [API_TESTING.md](API_TESTING.md).

## 1. Kết luận

- Mọi bộ test tự động đạt với lệnh chạy mặc định: backend 135/135 (`./mvnw test`, BUILD SUCCESS), node:test 47/47, Vitest 194/194 (`npm run check`, 3 lần liên tiếp), Playwright 36/36, build frontend không còn cảnh báo.
- Ngày 22/12/2026 có hai lượt chạy. Lượt đầu trên commit `9513525` phát hiện 9 lỗi còn mở (BUG-01 đến BUG-08, BUG-12); trong lúc sửa phát hiện thêm BUG-13 và BUG-14. Cả 11 lỗi đã được sửa và kiểm tra lại trong lượt hai. Số liệu trong báo cáo này là của lượt hai; mục 3 có bảng so sánh.
- Đã chạy bản JAR trên **PostgreSQL 17.2 trống** (profile `docker`): Flyway áp dụng V1 thành công, backend khởi động, `/health` trả UP, 11 tài khoản mẫu đăng nhập được, tìm kiếm không dấu và phân quyền đúng (38 kiểm tra bằng script).
- **Chưa kiểm thử**: Docker Compose (máy kiểm thử không có Docker, nên bản sửa BUG-02 mới được kiểm ở mức tệp cấu hình), hiệu năng, và 20 test case chức năng chưa có test tự động.
- Các bản sửa lỗi nằm trong commit ngay sau `9513525` trên nhánh `sprint_2`.

| Loại test case | Tổng | Đạt | Không đạt / lỗi | Chưa thực thi | Bị chặn / không áp dụng |
|---|---|---|---|---|---|
| Chức năng (theo AC) | 150 | 129 | 0 | 20 | 1 |
| Giao diện | 34 | 34 | 0 | 0 | 0 |
| Tích hợp | 35 | 34 | 0 | 0 | 1 |

## 2. Môi trường

| Hạng mục | Giá trị |
|---|---|
| Mã nguồn | Nhánh `sprint_2`, commit `9513525 kèm bản sửa lỗi ngày 22/12/2026` |
| Ngày chạy | 22/12/2026 |
| Hệ điều hành | Windows 11 Pro |
| Backend | Java 25.0.2 (LTS), Maven Wrapper, Spring Boot 4.1.2 |
| Frontend | Node.js v24.22.1, Vite 6, Vitest 4, Playwright 1.64 |
| Cơ sở dữ liệu | Test tự động: H2 2.4.240 trong bộ nhớ, chế độ tương thích PostgreSQL. Kiểm tra migration và API: PostgreSQL 17.2 chạy tại chỗ (bản giải nén, cụm dữ liệu trống). Máy kiểm thử không có Docker |
| Trình duyệt | Chromium (Playwright 1.64), khung 1440×1000 và 390×844 |

## 3. Kết quả theo bộ kiểm thử

| Mã | Bộ kiểm thử | Lệnh | Tổng | Đạt | Lỗi | Nhận xét |
|---|---|---|---|---|---|---|
| S1 | Backend: unit, cấu hình, khởi động ngữ cảnh, tích hợp API (JUnit 5, Mockito, MockMvc + H2) | `cd backend && ./mvnw test` | 135 | 135 | 0 | BUILD SUCCESS trong 44,9 giây, chạy trên bản không có application.properties và không đặt biến môi trường. Gồm 111 test unit và cấu hình, 1 test contextLoads, 23 test tích hợp API. |
| S2 | Unit frontend (node:test) | `cd frontend && node --test tests/*.test.mjs` | 47 | 47 | 0 | Đạt toàn bộ. |
| S3 | Thành phần và luồng giao diện (Vitest + Testing Library, API giả lập), chạy song song 4 worker | `cd frontend && npm run check` | 194 | 194 | 0 | Sau khi sửa BUG-05 chạy 3 lần liên tiếp đều đạt 194/194 (34 đến 36 giây mỗi lần). |
| S4 | Build frontend (Vite) | `cd frontend && npm run build` | 1 | 1 | 0 | Build thành công, không còn cảnh báo kích thước: gói chính 427,91 kB, react 142,93 kB, router 39,66 kB, vendor 32,42 kB. |
| S5 | Trình duyệt (Playwright, bản build + API giả lập) | `cd frontend && npx playwright test` | 36 | 36 | 0 | Đạt 36/36 trong 1,2 phút, gồm cả dashboard.spec.js ở desktop và mobile. |
| S6 | Migration và khởi động trên PostgreSQL 17.2 trống (thủ công) | `java -jar target/bluemoon-0.0.1-SNAPSHOT.jar, profile docker` | 3 | 3 | 0 | V1 áp dụng thành công; backend khởi động trong 17,5 giây; đồng bộ sequence thành công; GET /health trả 200 UP. |
| S7 | Kiểm tra nhanh API trên PostgreSQL 17.2 (thủ công, bằng script) | `Script gọi HTTP tới backend đang chạy` | 38 | 38 | 0 | 11/11 tài khoản trong account.json đăng nhập được; 4 tài khoản demo cũ và mật khẩu sai trả 401; số liệu mẫu đúng; tìm 'nguyen' ra cùng kết quả với 'Nguyễn'; 5 kiểm tra 403, 1 kiểm tra 401; tạo khoản thu mới được id 9, tạo trùng mã trả 409. |

So sánh hai lượt chạy ngày 22/12/2026:

| Bộ kiểm thử | Lượt 1 (commit 9513525) | Lượt 2 (sau khi sửa lỗi) |
|---|---|---|
| `./mvnw test` | 113 chạy, 111 đạt, 2 lỗi, BUILD FAILURE (BUG-01, BUG-03) | 135/135, BUILD SUCCESS |
| `node --test` | 47/47 | 47/47 |
| `npm run check` (Vitest song song) | 193/194 ở cả hai lần chạy (BUG-05) | 194/194 ở cả ba lần chạy |
| `npm run build` | Thành công, cảnh báo gói 643,60 kB (BUG-08) | Thành công, gói chính 427,91 kB, không cảnh báo |
| `npx playwright test` | 34/36 (BUG-04) | 36/36 |
| Chạy trên PostgreSQL trống | V1 dừng: `function f_unaccent(text) does not exist` (BUG-12) | V1 áp dụng thành công, backend khởi động |

## 4. Kết quả theo user story

"Đạt một phần" nghĩa là mọi test case đã chạy đều đạt nhưng còn test case chưa thực thi.

| US | Tên | Trạng thái US | Số TC | Đạt | Chưa thực thi | Test tự động liên quan | Kết quả |
|---|---|---|---|---|---|---|---|
| US-01 | Quản lý hộ gia đình | Hoàn thành | 4 | 3 | 1 | 9 | ĐẠT MỘT PHẦN |
| US-02 | Quản lý nhân khẩu trong hộ | Hoàn thành | 5 | 5 | 0 | 5 | ĐẠT |
| US-03 | Ghi nhận biến động cư trú | Hoàn thành | 4 | 4 | 0 | 11 | ĐẠT |
| US-04 | Tìm kiếm nhanh hộ và nhân khẩu | Hoàn thành | 4 | 2 | 2 | 9 | ĐẠT MỘT PHẦN |
| US-05 | Cư dân xem hộ và đề nghị sửa thông tin | Hoàn thành | 4 | 4 | 0 | 14 | ĐẠT |
| US-06 | Khai báo tạm vắng, tạm trú trực tuyến | Hoàn thành | 4 | 4 | 0 | 10 | ĐẠT |
| US-07 | Cơ quan chức năng tra cứu cư trú | Hoàn thành | 4 | 4 | 0 | 9 | ĐẠT |
| US-08 | Đăng nhập | Hoàn thành | 4 | 3 | 1 | 8 | ĐẠT MỘT PHẦN |
| US-09 | Quản lý tài khoản và vai trò | Hoàn thành | 4 | 3 | 1 | 8 | ĐẠT MỘT PHẦN |
| US-10 | Hồ sơ cá nhân và đổi mật khẩu | Hoàn thành | 5 | 3 | 2 | 6 | ĐẠT MỘT PHẦN |
| US-12 | Tạo và quản lý khoản thu | Hoàn thành | 5 | 3 | 2 | 3 | ĐẠT MỘT PHẦN |
| US-13 | Tính phí theo diện tích | Hoàn thành | 4 | 2 | 2 | 1 | ĐẠT MỘT PHẦN |
| US-14 | Lập danh sách khoản phải thu theo kỳ | Hoàn thành | 5 | 5 | 0 | 12 | ĐẠT |
| US-15 | Thu tiền mặt và lập phiếu thu | Hoàn thành | 5 | 5 | 0 | 10 | ĐẠT |
| US-16 | Theo dõi công nợ theo kỳ | Hoàn thành | 5 | 3 | 2 | 5 | ĐẠT MỘT PHẦN |
| US-17 | Cư dân xem công nợ và lịch sử nộp | Hoàn thành | 5 | 4 | 1 | 6 | ĐẠT MỘT PHẦN |
| US-18 | Đợt vận động đóng góp tự nguyện | Hoàn thành | 5 | 4 | 1 | 10 | ĐẠT MỘT PHẦN |
| US-21 | Thông tin chuyển khoản và mã QR tĩnh | Hoàn thành | 5 | 5 | 0 | 12 | ĐẠT |
| US-22 | Xác nhận chuyển khoản theo sao kê | Chưa làm | 1 | 0 | 0 | 0 | KHÔNG ÁP DỤNG |
| US-24 | Gửi thông báo thu phí của kỳ | Hoàn thành | 4 | 4 | 0 | 8 | ĐẠT |
| US-25 | Gửi nhắc nợ | Hoàn thành | 4 | 3 | 1 | 7 | ĐẠT MỘT PHẦN |
| US-26 | Gửi thông báo chung | Hoàn thành | 5 | 4 | 1 | 7 | ĐẠT MỘT PHẦN |
| US-27 | Cư dân xem thông báo | Hoàn thành | 4 | 4 | 0 | 9 | ĐẠT |
| US-28 | Quản lý phương tiện và tự động tính phí gửi xe | Hoàn thành | 3 | 3 | 0 | 5 | ĐẠT |
| US-29 | Nhập khoản thu hộ điện, nước, internet, gửi xe | Hoàn thành | 6 | 6 | 0 | 7 | ĐẠT |
| US-30 | Cư dân đăng ký gửi xe | Hoàn thành | 4 | 4 | 0 | 4 | ĐẠT |
| US-31 | Cư dân gửi yêu cầu sửa chữa | Hoàn thành | 5 | 5 | 0 | 5 | ĐẠT |
| US-32 | Tiếp nhận và xử lý yêu cầu sửa chữa | Hoàn thành | 5 | 5 | 0 | 4 | ĐẠT |
| US-33 | Góp ý, khiếu nại, đánh giá dịch vụ | Hoàn thành một phần | 6 | 4 | 2 | 5 | ĐẠT MỘT PHẦN |
| US-34 | Tổng quan thu phí | Hoàn thành | 4 | 4 | 0 | 9 | ĐẠT |
| US-35 | Báo cáo thu phí và xuất file | Hoàn thành | 5 | 5 | 0 | 6 | ĐẠT |
| US-36 | Thống kê đóng góp và biên bản giao nhận | Hoàn thành | 5 | 5 | 0 | 8 | ĐẠT |
| US-37 | Báo cáo cư trú, biến động, PCCC | Hoàn thành | 4 | 4 | 0 | 10 | ĐẠT |
| US-38 | Quản lý danh mục căn hộ | Hoàn thành | 4 | 3 | 1 | 6 | ĐẠT MỘT PHẦN |

## 5. Test case chưa thực thi

20 test case chức năng chưa có test tự động tương ứng. Các test case này cần chạy thủ công trên hệ thống thật (xem [DEVELOPMENT_SETUP.md](../DEVELOPMENT_SETUP.md)); lượt kiểm tra nhanh API ngày 22/12/2026 không bao phủ chúng.

| Mã TC | US | Tiêu chí | Kết quả mong đợi |
|---|---|---|---|
| TC_US01_AC4 | US-01 | Lưu dữ liệu | Hệ thống lưu đúng dữ liệu vào CSDL |
| TC_US04_AC3 | US-04 | Không có quyền tìm kiếm | Hệ thống từ chối hoặc chỉ trả dữ liệu thuộc quyền của người dùng. |
| TC_US04_AC4 | US-04 | Kết quả đúng và đầy đủ | Hệ thống trả đúng bản ghi khớp kèm tình trạng cư trú hiện tại, không trả bản ghi đã xóa. |
| TC_US08_AC4 | US-08 | Nhận diện đúng người dùng | Hệ thống xác định đúng tài khoản liên kết và chỉ xác thực thành công khi kết quả đối chiếu khớp. |
| TC_US09_AC4 | US-09 | Lưu tài khoản an toàn | Mật khẩu được lưu dạng băm, không lưu thô, và hệ thống ghi log việc cấp tài khoản. |
| TC_US10_AC4 | US-10 | Không sửa thông tin người khác | Hệ thống từ chối. |
| TC_US10_AC5 | US-10 | Mật khẩu mới có hiệu lực | Hệ thống từ chối, chỉ chấp nhận mật khẩu mới. |
| TC_US12_AC1 | US-12 | Tạo khoản thu bắt buộc | Khoản thu được tạo ở trạng thái đang áp dụng và được dùng khi lập danh sách thu cho toàn bộ hộ. |
| TC_US12_AC2 | US-12 | Thông tin khoản thu không hợp lệ | Hệ thống từ chối và báo trường không hợp lệ. |
| TC_US13_AC3 | US-13 | Không có quyền đổi đơn giá | Hệ thống từ chối. |
| TC_US13_AC4 | US-13 | Đơn giá thay đổi được | Phí được tính theo đơn giá mới mà không cần sửa mã nguồn. |
| TC_US16_AC2 | US-16 | Lọc | Chỉ các hộ chưa đóng khoản bắt buộc được hiển thị. |
| TC_US16_AC5 | US-16 | Khoản tự nguyện | Hộ không bị liệt kê là còn nợ vì khoản này. |
| TC_US17_AC2 | US-17 | Lọc đã nộp, chưa nộp | Hệ thống chỉ hiển thị khoản theo trạng thái chọn. |
| TC_US18_AC5 | US-18 | Hộ không đóng | Hộ không bị tính nợ. |
| TC_US25_AC4 | US-25 | Hộ đã đóng | Hộ đó không nhận thông báo. |
| TC_US26_AC2 | US-26 | Thông báo điện, nước | Cư dân nhận thông báo với loại “Điện/Nước”. |
| TC_US33_AC4 | US-33 | Chưa đăng nhập | Hệ thống yêu cầu đăng nhập. |
| TC_US33_AC6 | US-33 | Giới hạn số góp ý mỗi ngày | Hệ thống từ chối và báo vượt giới hạn. |
| TC_US38_AC3 | US-38 | Không có quyền sửa | Hệ thống từ chối (kế toán chỉ được xem). |

## 6. Lỗi

| Mã | Tiêu đề | Mức độ | Trạng thái | Hướng xử lý |
|---|---|---|---|---|
| BUG-01 | Bộ kiểm thử tích hợp API không khởi động được vì Flyway chạy script PostgreSQL trên H2 | Cao | Đã sửa | Đã sửa: thêm 'spring.flyway.enabled=false' và 'jwt.secret' vào properties của @SpringBootTest trong ReportingApiIntegrationTest. Kiểm tra lại: ./mvnw test đạt 135/135, BUILD SUCCESS. |
| BUG-02 | Docker Compose vẫn trỏ thư mục frontend2 đã bị đổi tên thành frontend | Cao | Đã sửa | Đã sửa: đổi ./frontend2 thành ./frontend trong compose.yaml, compose.dev.yaml, DOCKER.md và docs/API_CONTRACT.md. Chưa chạy docker compose vì máy kiểm thử không có Docker. |
| BUG-03 | Test contextLoads lỗi trên bản clone sạch vì thiếu cấu hình datasource | Trung bình | Đã sửa | Đã sửa: BluemoonApplicationTests khai báo datasource H2, tắt Flyway và đặt jwt.secret ngay trong @SpringBootTest. Kiểm tra lại trên bản không có application.properties và không có biến môi trường: đạt. |
| BUG-04 | Test trình duyệt của dashboard không còn khớp giao diện dashboard hiện tại | Trung bình | Đã sửa | Đã sửa: cập nhật dashboard.spec.js theo dashboard hiện tại (thẻ đầu là Tổng số căn hộ, số cư dân lấy từ /authority/reports/dashboard, bỏ phần tử dash-footnote không còn tồn tại). Đồng thời sửa ManagerDashboard để nút 'Tải lại dashboard' tải lại cả bảng yêu cầu cư dân (BUG-14). Kiểm tra lại: Playwright 36/36. |
| BUG-05 | Test Vitest của US-07 không ổn định khi chạy song song | Thấp | Đã sửa | Đã sửa. Nguyên nhân thật: ba tệp test (sprint2-flows, sprint3-flows, notification-flows) tự gọi configure({asyncUtilTimeout: 4000}), ghi đè cấu hình chung; khi 4 worker chạy song song bước tra cứu của US07 có lúc vượt 4 giây. Đã gỡ ba lời gọi đó và đặt thời gian chờ chung 10 giây trong tests/setup.js. Kiểm tra lại: npm run check 3 lần liên tiếp đều 194/194. |
| BUG-06 | Còn lệnh in debug trong FeeCategoryController | Thấp | Đã sửa | Đã sửa: xóa System.out.println trong FeeCategoryController, JwtAuthenticationFilter (in tên đăng nhập và quyền ở mỗi request) và BluemoonApplication.main (in một chuỗi băm mật khẩu lúc khởi động). |
| BUG-07 | DOCKER.md mô tả tài khoản demo và cách tạo schema không còn đúng sau khi thêm Flyway | Trung bình | Đã sửa | Đã xác minh trên PostgreSQL 17.2 với profile docker và DEMO_ENABLED=true: bqt01, ketoan01, cudan01, coquan01 đều trả 401 vì bộ tạo dữ liệu demo bỏ qua khi database đã có dữ liệu của Flyway. Đã sửa DOCKER.md: mô tả tài khoản mẫu do migration tạo, cách tạo schema bằng Flyway, và ghi rõ DEMO_ENABLED không còn tác dụng. Mã nguồn DemoDataInitializer giữ nguyên. |
| BUG-08 | Gói JavaScript của frontend vượt ngưỡng cảnh báo 500 kB | Thấp | Đã sửa | Đã sửa: tách thư viện thành các gói react, router, vendor bằng manualChunks trong vite.config.js. Gói chính còn 427,91 kB, không còn cảnh báo. |
| BUG-09 | Số đã nộp của khoản phải thu hiển thị sai; BQT tự khóa được tài khoản mình; không ép đổi mật khẩu tạm | Cao | Đã sửa | Commit c30a7fb. Test hồi quy: MeServiceTest.updateUserStatus_rejectsLockingOwnAccount, resetPassword_rejectsResettingOwnPassword; ReceivableResponseTest; must-change-password.test.jsx – đều đạt ngày 22/12/2026. |
| BUG-10 | Thông báo thu phí đầu tháng chưa gồm phí gửi xe; khoản thu hộ dùng chung danh mục phí | Trung bình | Đã sửa | Commit 7d219b3. Test hồi quy: MonthlyAutoBillingServiceTest (3 test), us28_parkingBillingAndSlotChange – đều đạt ngày 22/12/2026 (test tích hợp chạy với Flyway tắt). |
| BUG-11 | Câu thông báo duyệt gửi xe nói hệ thống đã tính phí trong khi chưa tự động tính | Thấp | Đã sửa | Commit c58bbc8. |
| BUG-12 | Migration V1 gọi hàm f_unaccent nhưng không tạo hàm này – khả năng lỗi trên PostgreSQL trống | Cao | Đã sửa | Đã xác minh và sửa. Trên PostgreSQL 17.2 trống, bản chưa sửa dừng với 'ERROR: function f_unaccent(text) does not exist' và Flyway hoàn tác V1. Đã thêm callback Flyway db/migration/beforeMigrate.sql tạo extension unaccent và hàm f_unaccent nếu chưa có (không sửa V1 để giữ nguyên checksum). Kiểm tra lại trên cụm dữ liệu trống: V1 áp dụng thành công, backend khởi động, tìm kiếm không dấu hoạt động. |
| BUG-13 | Đồng bộ sequence lúc khởi động luôn lỗi trên PostgreSQL | Thấp | Đã sửa | Đã sửa: DatabaseSequenceSynchronizer chỉ duyệt các bảng có cột id. Kiểm tra lại trên PostgreSQL 17.2: log báo đồng bộ thành công; tạo khoản thu mới nhận id 9 (dữ liệu mẫu có 8). |
| BUG-14 | Nút 'Tải lại dashboard' của Ban quản trị không tải lại bảng yêu cầu cư dân | Thấp | Đã sửa | Đã sửa: ManagerDashboard truyền refreshKey cho RequestsPanel và tăng giá trị này khi bấm tải lại. Kiểm tra lại: dashboard.spec.js đạt ở desktop và mobile. |

Chi tiết bước tái hiện và nguyên nhân: tệp Bug Report trong thư mục Checklist trên Google Drive của nhóm.

## 7. Hạn chế của lần kiểm thử này

- Test tích hợp tự động chạy trên H2 ở chế độ PostgreSQL với Flyway tắt. PostgreSQL thật mới được kiểm bằng một lượt khởi động và 38 lời gọi API thủ công, chưa có test tự động chạy trên PostgreSQL.
- Chưa chạy Docker Compose và chưa build image.
- Vitest và Playwright dùng API giả lập, nên chưa bắt được lỗi lệch hợp đồng API giữa frontend và backend.
- Các ngưỡng thời gian trong tiêu chí nghiệm thu (tìm kiếm và thống kê ≤ 3 giây, lập danh sách thu ≤ 10 giây) chưa được đo.
- Việc gán test tự động cho từng tiêu chí nghiệm thu dựa trên tên và nội dung test; một test đạt chứng minh hành vi mà test đó kiểm, không thay cho nghiệm thu thủ công toàn bộ tiêu chí.
- Hạng mục backlog chưa làm nên không kiểm: US-22, BL-02, BL-03, BL-05, BL-06. BL-04 (khóa đăng nhập) đã loại khỏi phạm vi.

## 8. Cách chạy lại

```bash
# Backend: 135 test, không cần PostgreSQL hay biến môi trường
cd backend
./mvnw test

# Frontend
cd ../frontend
npm ci
node --test tests/*.test.mjs
npm run check
npm run build
npx playwright install chromium   # chỉ cần lần đầu
npx playwright test
```

Trên Windows PowerShell dùng `.\mvnw.cmd` thay cho `./mvnw`.
