# Đặc tả use case – Hệ thống quản lý chung cư BlueMoon

> Bản 18/12/2026, viết theo mã nguồn nhánh `sprint_1` (commit 48cf62c); cập nhật 19/12/2026 theo commit 355c6ef (thêm UC42–UC45, sửa UC15) và commit b638120 (sửa UC42–UC45, UC29, UC30). AD = activity diagram (`05_Activity`), SD = sequence diagram (`06_Sequence`). Mã lỗi là trường `code` trong ApiErrorResponse kèm HTTP status.

## Danh mục use case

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

## 1. Tài khoản và phân quyền

![Sơ đồ use case 1. Tài khoản và phân quyền](../02_UseCase/UC01_TaiKhoan.png)

### UC01 – Đăng nhập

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
- Hệ thống không có chức năng khóa tài khoản khi đăng nhập sai nhiều lần (NFR-07 đã loại khỏi phạm vi).

### UC02 – Đăng xuất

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

### UC03 – Xem, sửa hồ sơ cá nhân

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

### UC04 – Đổi mật khẩu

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

### UC05 – Quản lý tài khoản người dùng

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

## 2. Cư trú: căn hộ, hộ gia đình, nhân khẩu

![Sơ đồ use case 2. Cư trú: căn hộ, hộ gia đình, nhân khẩu](../02_UseCase/UC02_CuTru.png)

### UC06 – Quản lý danh mục căn hộ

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

### UC07 – Quản lý hộ gia đình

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

### UC08 – Đổi chủ hộ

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

### UC09 – Quản lý nhân khẩu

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

### UC10 – Ghi nhận biến động nhân khẩu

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

### UC11 – Tra cứu hộ gia đình, nhân khẩu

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

### UC12 – Xem hộ của tôi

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

### UC13 – Gửi, theo dõi, hủy đề nghị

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

### UC14 – Duyệt, từ chối đề nghị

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

### UC15 – Tra cứu xác thực cư trú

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

## 3. Thu phí và công nợ

![Sơ đồ use case 3. Thu phí và công nợ](../02_UseCase/UC03_ThuPhi.png)

### UC16 – Quản lý khoản thu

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

### UC17 – Tính thử phí cho một hộ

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

### UC18 – Quản lý kỳ thu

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

### UC19 – Lập danh sách khoản phải thu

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
- Luồng tự động: 00:00 ngày 1 hằng tháng, bộ lập lịch tạo kỳ PERIOD-yyyyMM (nếu chưa có), sinh receivable cho mọi khoản thu bắt buộc, hằng tháng, đang áp dụng trong fee_category (tính theo diện tích hoặc mức cố định), lập phí gửi xe và gửi thông báo thu phí một lần.

### UC20 – Thu tiền mặt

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

### UC21 – Xem phiếu thu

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

### UC22 – Theo dõi công nợ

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

### UC23 – Xem công nợ của hộ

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

### UC24 – Cấu hình tài khoản nhận tiền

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

### UC25 – Xem thông tin chuyển khoản, QR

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


## 4. Đóng góp và thu hộ

![Sơ đồ use case 4. Đóng góp và thu hộ](../02_UseCase/UC04_DongGop_ThuHo.png)

### UC26 – Quản lý đợt vận động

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

### UC27 – Ghi nhận đóng góp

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

### UC28 – Xem đóng góp của hộ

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

### UC29 – Cấu hình đơn giá thu hộ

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

### UC30 – Nhập khoản thu hộ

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

### UC44 – Đăng ký gửi xe, xem phương tiện của hộ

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

### UC45 – Duyệt, quản lý đăng ký gửi xe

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

## 5. Thông báo và góp ý

![Sơ đồ use case 5. Thông báo và góp ý](../02_UseCase/UC05_ThongBao_GopY.png)

### UC31 – Gửi thông báo thu phí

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

### UC32 – Nhắc nợ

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

### UC33 – Gửi thông báo chung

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

### UC34 – Theo dõi đợt gửi, gửi lại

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

### UC35 – Xem thông báo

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

### UC36 – Gửi, theo dõi góp ý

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

### UC37 – Xử lý góp ý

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

### UC42 – Gửi, theo dõi yêu cầu sửa chữa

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

### UC43 – Xử lý yêu cầu sửa chữa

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

## 6. Báo cáo, thống kê

![Sơ đồ use case 6. Báo cáo, thống kê](../02_UseCase/UC06_BaoCao.png)

### UC38 – Xem tổng quan thu phí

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

### UC39 – Lập, xuất báo cáo thu phí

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

### UC40 – Thống kê đóng góp, biên bản giao nhận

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

### UC41 – Báo cáo cư trú, biến động, PCCC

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
