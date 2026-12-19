# Sơ đồ hoạt động (Activity Diagram) – BlueMoon, bản đầy đủ Sprint 1 + Sprint 2

> Bản rà soát ngày 18/12/2026, đối chiếu với mã nguồn nhánh `sprint_1` (commit 48cf62c).
> - 9.1 – 9.19 giữ nguyên từ `docs/UML/ActivityDiagram.md` (bản gốc không bị sửa), riêng **9.1** (điều hướng sau đăng nhập về `/` theo dashboard vai trò) và **9.6** (hộ chọn căn hộ từ danh mục, kiểm tra trùng theo căn hộ) đã được sửa cho khớp code.
> - 9.20 – 9.37 là các luồng mới của Sprint 2.
> - 9.38 – 9.39 (yêu cầu sửa chữa, đăng ký gửi xe) bổ sung theo commit 355c6ef; **9.35** được sửa để thể hiện việc ghi nhật ký truy cập (US-07 AC4).
> - **9.37**, **9.38**, **9.39** được sửa theo commit b638120: lập phí gửi xe từ xe đang gửi (US-28), tải ảnh sự cố và xem yêu cầu sửa chữa theo hộ (US-31), đổi chỗ để xe.
> - Quy ước màu: xanh dương = người dùng, xanh lá = Frontend, vàng = Backend, đỏ = lỗi / kết thúc bất thường.
> - Ảnh PNG của từng sơ đồ nằm trong thư mục `png/` cùng cấp.

| Mã | Luồng |
|---|---|
| 9.1 | Đăng nhập và khởi tạo phiên |
| 9.2 | Xác thực JWT và phân quyền cho mỗi request |
| 9.3 | Tạo tài khoản người dùng |
| 9.4 | Quản trị tài khoản: đổi vai trò, khóa / mở khóa, đặt lại mật khẩu |
| 9.5 | Đổi mật khẩu |
| 9.6 | Tạo hộ gia đình kèm chủ hộ |
| 9.7 | Đổi chủ hộ |
| 9.8 | Thêm nhân khẩu vào hộ |
| 9.9 | Xóa nhân khẩu (xóa mềm) |
| 9.10a | Ghi nhận biến động nhân khẩu — phần 1: kiểm tra hợp lệ |
| 9.10b | Ghi nhận biến động nhân khẩu — phần 2: xử lý chủ hộ và ghi dữ liệu |
| 9.11 | Tìm kiếm nhanh hộ gia đình và nhân khẩu |
| 9.12 | Cư dân gửi đề nghị (cập nhật hồ sơ, tạm vắng, tạm trú) |
| 9.13 | Ban quản trị duyệt đề nghị |
| 9.14 | Từ chối đề nghị (BQT) và hủy đề nghị (cư dân) |
| 9.15 | Tạo và cập nhật khoản thu |
| 9.16 | Tính thử phí cho một hộ |
| 9.17 | Quản lý kỳ thu: tạo, sửa, xóa |
| 9.18 | Lập danh sách khoản phải thu cho kỳ thu |
| 9.19 | Đóng sổ và mở lại kỳ thu |
| 9.20 | Quản lý danh mục căn hộ (US-38) |
| 9.21 | Thu tiền mặt và lập phiếu thu (US-15) |
| 9.22 | Theo dõi công nợ theo kỳ thu (US-16) |
| 9.23 | Cư dân xem công nợ và lịch sử thanh toán (US-17) |
| 9.24 | Cấu hình tài khoản nhận tiền và xem thông tin chuyển khoản / QR (US-21) |
| 9.25 | Đợt vận động và ghi nhận đóng góp (US-18) |
| 9.26 | Thống kê đóng góp và lập biên bản bàn giao (US-36) |
| 9.27 | Cấu hình đơn giá và nhập khoản thu hộ điện, nước, internet (US-29) |
| 9.28 | Gửi thông báo thu phí cho một kỳ (US-24) |
| 9.29 | Nhắc nợ và gửi lại thông báo lỗi (US-25) |
| 9.30 | Gửi thông báo chung (US-26) |
| 9.31 | Cư dân xem thông báo (US-27) |
| 9.32 | Cư dân gửi góp ý / phản ánh (US-33) |
| 9.33 | Ban quản trị xử lý góp ý |
| 9.34 | Tổng quan và báo cáo thu phí (US-34, US-35) |
| 9.35 | Cơ quan chức năng tra cứu xác thực cư trú (US-07) |
| 9.36 | Báo cáo cư trú, biến động và phòng cháy chữa cháy (US-37) |
| 9.37 | Tự động lập kỳ thu và danh sách phải thu hằng tháng |
| 9.38 | Yêu cầu sửa chữa (US-31, US-32) |
| 9.39 | Đăng ký gửi xe (US-30, US-28) |

### 9.1 Đăng nhập và khởi tạo phiên

*Mã nguồn:* LoginPage.jsx · AuthContext.login() · AuthController.login() · AuthService.login() · JwtService.generateToken() · UserService.getMe()

Ba trường hợp sai (không có user, tài khoản bị khóa, sai mật khẩu) đều trả cùng một lỗi INVALID_CREDENTIALS để không lộ thông tin tài khoản. Token chỉ nằm trong sessionStorage của trình duyệt, backend không lưu phiên (STATELESS).

```mermaid
flowchart TD
    S((" ")):::start --> A1["Người dùng nhập tên đăng nhập, mật khẩu<br/>và bấm Đăng nhập"]:::user
    A1 --> D1{"Đã nhập đủ<br/>cả hai trường?"}
    D1 -- "Thiếu" --> X1("LoginPage báo thiếu thông tin<br/>(không gọi API)"):::err
    D1 -- "Đủ" --> A2["AuthContext.login gọi<br/>POST /auth/login (không kèm token)"]:::fe
    A2 --> D2{"LoginRequest<br/>qua được @Valid?"}
    D2 -- "Không" --> X2("400 VALIDATION_ERROR"):::err
    D2 -- "Có" --> A3["AuthService tìm user theo username<br/>(không phân biệt hoa thường)"]:::be
    A3 --> D3{"Tìm thấy user?"}
    D3 -- "Không" --> X3("401 INVALID_CREDENTIALS<br/>Sai tài khoản hoặc mật khẩu"):::err
    D3 -- "Có" --> D4{"Tài khoản<br/>đang active?"}
    D4 -- "Không" --> X3
    D4 -- "Có" --> D5{"BCrypt khớp<br/>mật khẩu?"}
    D5 -- "Không" --> X3
    D5 -- "Có" --> A4["Ghi lastLoginAt = thời điểm hiện tại"]:::be
    A4 --> A5["JwtService.generateToken:<br/>sub = username, userId, roles, iat, exp = iat + 8 giờ"]:::be
    A5 --> A6["200 LoginResponse:<br/>accessToken, tokenType, expiresIn, expiresAt, user"]:::be
    A6 --> A7["Lưu accessToken và hạn dùng<br/>vào sessionStorage"]:::fe
    A7 --> A8["Gọi GET /me (kèm Bearer token)<br/>để xác minh tài khoản"]:::fe
    A8 --> D6{"Kết quả GET /me?"}
    D6 -- "User hợp lệ, active" --> A9["Lưu user vào sessionStorage,<br/>cập nhật state token + user"]:::fe
    D6 -- "404 NOT_FOUND" --> A9b["Dùng thông tin user<br/>trong LoginResponse"]:::fe
    D6 -- "Lỗi khác" --> X4("signOut: xóa phiên,<br/>LoginPage hiển thị lỗi"):::err
    A9b --> A9
    A9 --> D7{"homeForRoles(roles)"}
    D7 -- "Có vai trò BQT / ACCOUNTANT /<br/>RESIDENT / AUTHORITY" --> P1["Chuyển tới / : HomePage hiển thị<br/>dashboard theo vai trò"]:::fe
    D7 -- "Không có vai trò hợp lệ" --> P3["Chuyển tới /ho-so"]:::fe
    P1 --> E(((" "))):::stop
    P3 --> E
    classDef start fill:#1f2937,stroke:#1f2937,color:#ffffff
    classDef stop fill:#ffffff,stroke:#1f2937,stroke-width:3px
    classDef user fill:#e8f0fe,stroke:#3b6fd4,color:#12284d
    classDef fe fill:#e7f6ee,stroke:#2f8f5b,color:#103b25
    classDef be fill:#fff6dd,stroke:#b7791f,color:#4a3204
    classDef err fill:#fdeceb,stroke:#c0392b,color:#6e1710
```

### 9.2 Xác thực JWT và phân quyền cho mỗi request

*Mã nguồn:* api/http.js request() · JwtAuthenticationFilter.doFilterInternal() · SecurityConfig.securityFilterChain() · GlobalExceptionHandler · AuthContext (sự kiện bluemoon:session-expired)

Đây là luồng dùng chung: mọi sơ đồ còn lại đều giả định request đã đi qua luồng này. Vai trò được đọc lại từ DB ở mỗi request nên việc khóa tài khoản, đổi vai trò hay đổi mật khẩu có hiệu lực ngay, không cần chờ token hết hạn.

```mermaid
flowchart TD
    S((" ")):::start --> A1["api.request: gắn header<br/>Authorization: Bearer token (nếu có token)"]:::fe
    A1 --> D0{"Request có header<br/>Bearer?"}
    D0 -- "Không" --> Z1
    D0 -- "Có" --> D1{"Token đúng chữ ký<br/>và còn hạn?"}
    D1 -- "Không" --> X1["401 TOKEN_INVALID"]:::err
    D1 -- "Có" --> A2["Lấy username và iat từ token,<br/>tìm AppUser trong DB"]:::be
    A2 --> D2{"User tồn tại<br/>và đang active?"}
    D2 -- "Không" --> X1
    D2 -- "Có" --> D3{"iat của token trước<br/>passwordChangedAt?"}
    D3 -- "Có" --> X1
    D3 -- "Không" --> A3["Nạp vai trò mới nhất từ DB thành ROLE_x,<br/>đặt AppUser vào SecurityContext"]:::be
    A3 --> Z1{"SecurityConfig:<br/>endpoint yêu cầu gì?"}
    Z1 -- "permitAll: /auth/login, OPTIONS" --> C1
    Z1 -- "Cần đăng nhập hoặc vai trò" --> D4{"Đã xác thực?"}
    D4 -- "Chưa" --> X2["401 UNAUTHORIZED<br/>(authenticationEntryPoint)"]:::err
    D4 -- "Rồi" --> D5{"Có vai trò<br/>được phép?"}
    D5 -- "Không" --> X3("403 FORBIDDEN (accessDeniedHandler)<br/>FE hiển thị không có quyền"):::err
    D5 -- "Có" --> C1["Controller nhận request,<br/>gọi Service xử lý nghiệp vụ"]:::be
    C1 --> D6{"Service ném<br/>exception?"}
    D6 -- "Có" --> X4("GlobalExceptionHandler trả ApiErrorResponse:<br/>success=false, code, message, errors, details"):::err
    D6 -- "Không" --> R1["Trả ApiResponse:<br/>success=true, message, data"]:::be
    R1 --> R2["api.request trả payload.data<br/>cho trang gọi"]:::fe
    R2 --> E(((" "))):::stop
    X1 --> F1["api.request phát sự kiện<br/>bluemoon:session-expired"]:::fe
    X2 --> F1
    F1 --> F2["AuthContext.signOut: xóa sessionStorage,<br/>Protected chuyển về /dang-nhap"]:::fe
    F2 --> E
    classDef start fill:#1f2937,stroke:#1f2937,color:#ffffff
    classDef stop fill:#ffffff,stroke:#1f2937,stroke-width:3px
    classDef user fill:#e8f0fe,stroke:#3b6fd4,color:#12284d
    classDef fe fill:#e7f6ee,stroke:#2f8f5b,color:#103b25
    classDef be fill:#fff6dd,stroke:#b7791f,color:#4a3204
    classDef err fill:#fdeceb,stroke:#c0392b,color:#6e1710
```

### 9.3 Tạo tài khoản người dùng

*Mã nguồn:* UserForm.jsx · UserController.createUser() · UserService.createUser() — chỉ vai trò BQT

Tài khoản mới luôn có active = true và mustChangePassword = true. Tài khoản có vai trò RESIDENT bắt buộc gắn với một nhân khẩu đang cư trú và mỗi nhân khẩu chỉ có tối đa một tài khoản.

```mermaid
flowchart TD
    S((" ")):::start --> A1["BQT mở form Tạo tài khoản, nhập thông tin,<br/>chọn vai trò (và nhân khẩu nếu là RESIDENT)"]:::user
    A1 --> D1{"validateUser<br/>ở FE đạt?"}
    D1 -- "Không" --> X1("Hiển thị lỗi từng trường<br/>(không gọi API)"):::err
    D1 -- "Đạt" --> A2["POST /users"]:::fe
    A2 --> D2{"CreateUserRequest<br/>qua được @Valid?"}
    D2 -- "Không" --> X2("400 VALIDATION_ERROR"):::err
    D2 -- "Có" --> D3{"Username<br/>đã tồn tại?"}
    D3 -- "Có" --> X3("409 DUPLICATE (username)"):::err
    D3 -- "Chưa" --> D4{"Có email và email<br/>đã tồn tại?"}
    D4 -- "Có" --> X4("409 DUPLICATE (email)"):::err
    D4 -- "Không" --> D5{"Password trùng<br/>username?"}
    D5 -- "Có" --> X5("400 VALIDATION_ERROR"):::err
    D5 -- "Không" --> D6{"Có vai trò RESIDENT<br/>mà thiếu residentId?"}
    D6 -- "Có" --> X6("422 RESIDENT_LINK_REQUIRED"):::err
    D6 -- "Không" --> D7{"Có residentId?"}
    D7 -- "Không" --> A3
    D7 -- "Có" --> D8{"Nhân khẩu tồn tại<br/>và đang RESIDING?"}
    D8 -- "Không" --> X7("400 VALIDATION_ERROR<br/>Nhân khẩu không tồn tại / phải đang cư trú"):::err
    D8 -- "Có" --> D9{"Nhân khẩu đã có<br/>tài khoản?"}
    D9 -- "Có" --> X8("409 DUPLICATE (residentId)"):::err
    D9 -- "Chưa" --> A3["Tra AppRole theo từng mã vai trò"]:::be
    A3 --> A4["Tạo AppUser: mật khẩu băm BCrypt,<br/>active = true, mustChangePassword = true"]:::be
    A4 --> A5["Lưu app_user và user_role"]:::be
    A5 --> A6["201 UserResponse"]:::be
    A6 --> A7["Đóng form, tải lại danh sách tài khoản"]:::fe
    A7 --> E(((" "))):::stop
    classDef start fill:#1f2937,stroke:#1f2937,color:#ffffff
    classDef stop fill:#ffffff,stroke:#1f2937,stroke-width:3px
    classDef user fill:#e8f0fe,stroke:#3b6fd4,color:#12284d
    classDef fe fill:#e7f6ee,stroke:#2f8f5b,color:#103b25
    classDef be fill:#fff6dd,stroke:#b7791f,color:#4a3204
    classDef err fill:#fdeceb,stroke:#c0392b,color:#6e1710
```

### 9.4 Quản trị tài khoản: đổi vai trò, khóa / mở khóa, đặt lại mật khẩu

*Mã nguồn:* UsersPage.jsx · UserController · UserService.updateUserRoles() / updateUserStatus() / resetPassword() — chỉ vai trò BQT

Lưu ý khi đối chiếu với code: trước commit c30a7fb, ba kiểm tra "chính mình" dùng SecurityContext.getAuthentication().getName() trong khi principal do JwtAuthenticationFilter đặt là đối tượng AppUser, nên các nhánh SELF_LOCKOUT và SELF_RESET_NOT_ALLOWED không bao giờ xảy ra. Đã sửa: UserService lấy username từ AppUser (có test đơn vị); phía FE vẫn chặn thêm bằng isSelf() và canAssignRoles().

```mermaid
flowchart TD
    S((" ")):::start --> A1["BQT chọn một tài khoản<br/>trong danh sách"]:::user
    A1 --> D0{"Thao tác?"}
    D0 -- "Đổi vai trò" --> R1["PUT /users/{id}/roles"]:::fe
    D0 -- "Khóa / mở khóa" --> T1["PATCH /users/{id}/status"]:::fe
    D0 -- "Đặt lại mật khẩu" --> P1["POST /users/{id}/password-reset"]:::fe

    R1 --> R2{"Tìm thấy<br/>tài khoản?"}
    R2 -- "Không" --> XN1("404 NOT_FOUND"):::err
    R2 -- "Có" --> R3{"Danh sách vai trò<br/>có phần tử trùng?"}
    R3 -- "Có" --> XR1("400 VALIDATION_ERROR"):::err
    R3 -- "Không" --> R4{"Thêm RESIDENT nhưng tài khoản<br/>chưa gắn nhân khẩu?"}
    R4 -- "Có" --> XR2("422 RESIDENT_LINK_REQUIRED"):::err
    R4 -- "Không" --> R5{"BQT tự gỡ vai trò BQT<br/>của chính mình?"}
    R5 -- "Có" --> XL1("422 SELF_LOCKOUT"):::err
    R5 -- "Không" --> R6["Thay toàn bộ tập vai trò, lưu"]:::be
    R6 --> OK1["200 UserResponse"]:::be

    T1 --> T2{"Tìm thấy<br/>tài khoản?"}
    T2 -- "Không" --> XN2("404 NOT_FOUND"):::err
    T2 -- "Có" --> T3{"Tự khóa<br/>chính mình?"}
    T3 -- "Có" --> XL2("422 SELF_LOCKOUT"):::err
    T3 -- "Không" --> T4["Đặt active theo yêu cầu, lưu"]:::be
    T4 --> OK1

    P1 --> P2{"Tìm thấy<br/>tài khoản?"}
    P2 -- "Không" --> XN3("404 NOT_FOUND"):::err
    P2 -- "Có" --> P3{"Đặt lại mật khẩu<br/>của chính mình?"}
    P3 -- "Có" --> XP1("422 SELF_RESET_NOT_ALLOWED"):::err
    P3 -- "Không" --> P4{"Có gửi<br/>newPassword?"}
    P4 -- "Không" --> P5["Sinh mật khẩu tạm 10 ký tự<br/>bằng SecureRandom"]:::be
    P4 -- "Có" --> P6
    P5 --> P6{"Mật khẩu trùng<br/>username?"}
    P6 -- "Có" --> XP2("400 VALIDATION_ERROR"):::err
    P6 -- "Không" --> P7["Băm BCrypt, mustChangePassword = true,<br/>passwordChangedAt = now (vô hiệu token cũ), lưu"]:::be
    P7 --> P8["200 PasswordResetResponse<br/>kèm mật khẩu tạm"]:::be
    P8 --> P9["Hiển thị mật khẩu tạm một lần<br/>để BQT chuyển cho người dùng"]:::fe

    OK1 --> F1["Tải lại danh sách tài khoản"]:::fe
    F1 --> E(((" "))):::stop
    P9 --> E
    classDef start fill:#1f2937,stroke:#1f2937,color:#ffffff
    classDef stop fill:#ffffff,stroke:#1f2937,stroke-width:3px
    classDef user fill:#e8f0fe,stroke:#3b6fd4,color:#12284d
    classDef fe fill:#e7f6ee,stroke:#2f8f5b,color:#103b25
    classDef be fill:#fff6dd,stroke:#b7791f,color:#4a3204
    classDef err fill:#fdeceb,stroke:#c0392b,color:#6e1710
```

### 9.5 Đổi mật khẩu

*Mã nguồn:* ProfilePage.jsx · MeController.changePassword() · MeService.changePassword()

Sau khi đổi, passwordChangedAt được cập nhật nên mọi token phát hành trước đó bị JwtAuthenticationFilter từ chối. FE chủ động đăng xuất để người dùng đăng nhập lại bằng mật khẩu mới.

```mermaid
flowchart TD
    S((" ")):::start --> A1["Người dùng nhập mật khẩu cũ,<br/>mật khẩu mới và xác nhận"]:::user
    A1 --> D1{"validatePassword<br/>ở FE đạt?"}
    D1 -- "Không" --> X1("Hiển thị lỗi từng trường<br/>(không gọi API)"):::err
    D1 -- "Đạt" --> A2["PATCH /me/password"]:::fe
    A2 --> D2{"@Valid: đủ 3 trường,<br/>mật khẩu mới 8–128 ký tự?"}
    D2 -- "Không" --> X2("400 VALIDATION_ERROR"):::err
    D2 -- "Có" --> A3["MeService lấy user hiện tại<br/>từ SecurityContext"]:::be
    A3 --> D3{"Mật khẩu cũ<br/>khớp BCrypt?"}
    D3 -- "Không" --> X3("400 VALIDATION_ERROR<br/>oldPassword: Mật khẩu cũ không đúng"):::err
    D3 -- "Có" --> D4{"Mật khẩu mới trùng<br/>mật khẩu hiện tại?"}
    D4 -- "Có" --> X4("400 VALIDATION_ERROR<br/>newPassword: phải khác mật khẩu cũ"):::err
    D4 -- "Không" --> D5{"Mật khẩu mới<br/>trùng username?"}
    D5 -- "Có" --> X5("400 VALIDATION_ERROR<br/>newPassword: không được trùng username"):::err
    D5 -- "Không" --> D6{"confirmPassword khớp<br/>newPassword?"}
    D6 -- "Không" --> X6("400 VALIDATION_ERROR<br/>confirmPassword: không khớp"):::err
    D6 -- "Có" --> A4["Băm BCrypt mật khẩu mới,<br/>mustChangePassword = false,<br/>passwordChangedAt = now, lưu"]:::be
    A4 --> A5["204 No Content"]:::be
    A5 --> A6["signOut kèm thông báo:<br/>đổi mật khẩu thành công, hãy đăng nhập lại"]:::fe
    A6 --> A7["Chuyển về /dang-nhap"]:::fe
    A7 --> E(((" "))):::stop
    classDef start fill:#1f2937,stroke:#1f2937,color:#ffffff
    classDef stop fill:#ffffff,stroke:#1f2937,stroke-width:3px
    classDef user fill:#e8f0fe,stroke:#3b6fd4,color:#12284d
    classDef fe fill:#e7f6ee,stroke:#2f8f5b,color:#103b25
    classDef be fill:#fff6dd,stroke:#b7791f,color:#4a3204
    classDef err fill:#fdeceb,stroke:#c0392b,color:#6e1710
```

### 9.6 Tạo hộ gia đình kèm chủ hộ

*Mã nguồn:* HouseholdForm.jsx · HouseholdController.createHousehold() · HouseholdService.createHousehold() — chỉ vai trò BQT

Ba bản ghi (household, resident chủ hộ, resident_movement MOVE_IN ban đầu) được tạo trong cùng một transaction: lỗi ở bất kỳ bước nào sẽ rollback toàn bộ.

```mermaid
flowchart TD
    S((" ")):::start --> A0["HouseholdForm tải danh mục căn hộ<br/>GET /apartments (xem 9.20)"]:::fe
    A0 --> A1["BQT nhập mã hộ, chọn căn hộ từ danh mục<br/>và nhập thông tin chủ hộ"]:::user
    A1 --> D1{"validateHousehold<br/>ở FE đạt?"}
    D1 -- "Không" --> X1("Hiển thị lỗi từng trường<br/>(không gọi API)"):::err
    D1 -- "Đạt" --> A2["POST /households"]:::fe
    A2 --> D2{"CreateHouseholdRequest<br/>qua được @Valid?"}
    D2 -- "Không" --> X2("400 VALIDATION_ERROR"):::err
    D2 -- "Có" --> A3["Chuẩn hóa: trim + IN HOA mã hộ,<br/>CCCD / SĐT rỗng thành null"]:::be
    A3 --> D3{"Ngày sinh chủ hộ<br/>trước 01/01/1900?"}
    D3 -- "Có" --> X3("400 VALIDATION_ERROR"):::err
    D3 -- "Không" --> D3b{"Căn hộ apartmentId<br/>tồn tại?"}
    D3b -- "Không" --> X3b("404 NOT_FOUND<br/>Không tìm thấy căn hộ"):::err
    D3b -- "Có" --> A4["Kiểm tra trùng và gom lỗi: householdCode,<br/>căn hộ đã có hộ sinh sống, head.identityNumber"]:::be
    A4 --> D4{"Có trường<br/>bị trùng?"}
    D4 -- "Có" --> X4("409 DUPLICATE<br/>kèm errors theo từng trường"):::err
    D4 -- "Không" --> A5["Tạo Household: status = ACTIVE<br/>(saveAndFlush)"]:::be
    A5 --> A6["Tạo Resident chủ hộ: head = true,<br/>status = RESIDING, moveInDate = hôm nay"]:::be
    A6 --> A7["Tạo ResidentMovement MOVE_IN:<br/>isInitial = true, recordedBy = BQT hiện tại"]:::be
    A7 --> A8["201 HouseholdResponse<br/>residentCount = 1, presentCount = 1"]:::be
    A8 --> A9["Chuyển tới trang chi tiết hộ vừa tạo<br/>/ho-gia-dinh/{id}"]:::fe
    A9 --> E(((" "))):::stop
    classDef start fill:#1f2937,stroke:#1f2937,color:#ffffff
    classDef stop fill:#ffffff,stroke:#1f2937,stroke-width:3px
    classDef user fill:#e8f0fe,stroke:#3b6fd4,color:#12284d
    classDef fe fill:#e7f6ee,stroke:#2f8f5b,color:#103b25
    classDef be fill:#fff6dd,stroke:#b7791f,color:#4a3204
    classDef err fill:#fdeceb,stroke:#c0392b,color:#6e1710
```

### 9.7 Đổi chủ hộ

*Mã nguồn:* HouseholdDetailPage.jsx · HouseholdController.changeHouseholdHead() · HouseholdService.changeHouseholdHead() — chỉ vai trò BQT

Chủ hộ cũ được bỏ cờ head và flush trước khi gán chủ hộ mới để không vi phạm ràng buộc "mỗi hộ một chủ hộ" trong DB.

```mermaid
flowchart TD
    S((" ")):::start --> A1["BQT chọn một thành viên trong hộ<br/>làm chủ hộ mới"]:::user
    A1 --> A2["PUT /households/{id}/head<br/>body: residentId"]:::fe
    A2 --> D1{"Tìm thấy hộ<br/>(chưa xóa mềm)?"}
    D1 -- "Không" --> X1("404 NOT_FOUND"):::err
    D1 -- "Có" --> D2{"Hộ đang<br/>ACTIVE?"}
    D2 -- "Không" --> X2("422 HOUSEHOLD_INACTIVE"):::err
    D2 -- "Có" --> D3{"Tìm thấy nhân khẩu<br/>được chọn?"}
    D3 -- "Không" --> X3("422 INVALID_NEW_HEAD<br/>reason: NOT_FOUND"):::err
    D3 -- "Có" --> D4{"Nhân khẩu<br/>thuộc hộ này?"}
    D4 -- "Không" --> X4("422 INVALID_NEW_HEAD<br/>reason: NOT_IN_HOUSEHOLD"):::err
    D4 -- "Có" --> D5{"Trạng thái<br/>RESIDING?"}
    D5 -- "Không" --> X5("422 INVALID_NEW_HEAD<br/>reason: NOT_RESIDING"):::err
    D5 -- "Có" --> D6{"Đã là chủ hộ?"}
    D6 -- "Có" --> X6("422 INVALID_NEW_HEAD<br/>reason: ALREADY_HEAD"):::err
    D6 -- "Chưa" --> D7{"Hộ đang có<br/>chủ hộ?"}
    D7 -- "Có" --> A3["Chủ hộ cũ: head = false<br/>(saveAndFlush)"]:::be
    D7 -- "Không" --> A4
    A3 --> A4["Chủ hộ mới: head = true<br/>(saveAndFlush)"]:::be
    A4 --> A5["200 HouseholdResponse"]:::be
    A5 --> A6["Tải lại chi tiết hộ,<br/>thông báo đổi chủ hộ thành công"]:::fe
    A6 --> E(((" "))):::stop
    classDef start fill:#1f2937,stroke:#1f2937,color:#ffffff
    classDef stop fill:#ffffff,stroke:#1f2937,stroke-width:3px
    classDef user fill:#e8f0fe,stroke:#3b6fd4,color:#12284d
    classDef fe fill:#e7f6ee,stroke:#2f8f5b,color:#103b25
    classDef be fill:#fff6dd,stroke:#b7791f,color:#4a3204
    classDef err fill:#fdeceb,stroke:#c0392b,color:#6e1710
```

### 9.8 Thêm nhân khẩu vào hộ

*Mã nguồn:* ResidentForm.jsx · ResidentController.createResident() · ResidentService.createResident() — chỉ vai trò BQT

Endpoint này không bao giờ tạo chủ hộ (head luôn = false). Hình thức EXISTING dùng để nhập người đã ở sẵn nên không sinh bản ghi biến động.

```mermaid
flowchart TD
    S((" ")):::start --> A1["BQT nhập thông tin nhân khẩu,<br/>quan hệ với chủ hộ và hình thức vào hộ"]:::user
    A1 --> D1{"validateResident<br/>ở FE đạt?"}
    D1 -- "Không" --> X1("Hiển thị lỗi từng trường<br/>(không gọi API)"):::err
    D1 -- "Đạt" --> A2["POST /households/{id}/residents"]:::fe
    A2 --> D2{"CreateResidentRequest qua được<br/>@Valid và các @AssertTrue?"}
    D2 -- "Không" --> X2("400 VALIDATION_ERROR"):::err
    D2 -- "Có" --> D3{"Tìm thấy hộ?"}
    D3 -- "Không" --> X3("404 NOT_FOUND"):::err
    D3 -- "Có" --> D4{"Hộ đang<br/>ACTIVE?"}
    D4 -- "Không" --> X4("422 HOUSEHOLD_INACTIVE"):::err
    D4 -- "Có" --> D5{"Có CCCD/CMND và<br/>đã tồn tại?"}
    D5 -- "Có" --> X5("409 DUPLICATE (identityNumber)"):::err
    D5 -- "Không" --> A3["Mặc định: entryType = MOVE_IN,<br/>entryDate = hôm nay (giờ Việt Nam)"]:::be
    A3 --> D6{"entryType là<br/>TEMPORARY_RESIDENCE?"}
    D6 -- "Có" --> A4["status = TEMPORARY_RESIDENCE,<br/>statusUntil = endDate, moveInDate = startDate"]:::be
    D6 -- "Không" --> A5["status = RESIDING,<br/>moveInDate = entryDate"]:::be
    A4 --> A6["Lưu Resident (head = false)"]:::be
    A5 --> A6
    A6 --> D7{"entryType là<br/>EXISTING?"}
    D7 -- "Có" --> A8
    D7 -- "Không" --> A7["Lưu ResidentMovement ban đầu (isInitial = true):<br/>MOVE_IN, BIRTH hoặc TEMPORARY_RESIDENCE"]:::be
    A7 --> A8["201 ResidentResponse"]:::be
    A8 --> A9["Đóng form, tải lại danh sách nhân khẩu"]:::fe
    A9 --> E(((" "))):::stop
    classDef start fill:#1f2937,stroke:#1f2937,color:#ffffff
    classDef stop fill:#ffffff,stroke:#1f2937,stroke-width:3px
    classDef user fill:#e8f0fe,stroke:#3b6fd4,color:#12284d
    classDef fe fill:#e7f6ee,stroke:#2f8f5b,color:#103b25
    classDef be fill:#fff6dd,stroke:#b7791f,color:#4a3204
    classDef err fill:#fdeceb,stroke:#c0392b,color:#6e1710
```

### 9.9 Xóa nhân khẩu (xóa mềm)

*Mã nguồn:* ResidentDetailPage.jsx · ResidentController.deleteResident() · ResidentService.deleteResident() — chỉ vai trò BQT

Chỉ xóa được nhân khẩu nhập nhầm: chưa là chủ hộ, chưa có tài khoản và chưa có biến động nào ngoài bản ghi ban đầu. Các trường hợp khác phải ghi nhận biến động (chuyển đi, qua đời).

```mermaid
flowchart TD
    S((" ")):::start --> A1["BQT bấm Xóa và xác nhận<br/>trên trang chi tiết nhân khẩu"]:::user
    A1 --> A2["DELETE /residents/{id}"]:::fe
    A2 --> D1{"Tìm thấy nhân khẩu<br/>(chưa xóa mềm)?"}
    D1 -- "Không" --> X1("404 NOT_FOUND"):::err
    D1 -- "Có" --> D2{"Đang là<br/>chủ hộ?"}
    D2 -- "Có" --> X2("422 INVALID_NEW_HEAD<br/>Hãy đổi chủ hộ trước khi xóa"):::err
    D2 -- "Không" --> D3{"Đang gắn với<br/>tài khoản đăng nhập?"}
    D3 -- "Có" --> X3("409 HAS_ACCOUNT"):::err
    D3 -- "Không" --> D4{"Có biến động khác<br/>bản ghi ban đầu?"}
    D4 -- "Có" --> X4("409 HAS_HISTORY<br/>suggestedAction: RECORD_MOVEMENT"):::err
    D4 -- "Không" --> A3["Đặt deletedAt = now, lưu<br/>(không xóa vật lý)"]:::be
    A3 --> A4["204 No Content"]:::be
    A4 --> A5["Chuyển về trang chi tiết hộ<br/>/ho-gia-dinh/{householdId}"]:::fe
    A5 --> E(((" "))):::stop
    classDef start fill:#1f2937,stroke:#1f2937,color:#ffffff
    classDef stop fill:#ffffff,stroke:#1f2937,stroke-width:3px
    classDef user fill:#e8f0fe,stroke:#3b6fd4,color:#12284d
    classDef fe fill:#e7f6ee,stroke:#2f8f5b,color:#103b25
    classDef be fill:#fff6dd,stroke:#b7791f,color:#4a3204
    classDef err fill:#fdeceb,stroke:#c0392b,color:#6e1710
```

### 9.10a Ghi nhận biến động nhân khẩu — phần 1: kiểm tra hợp lệ

*Mã nguồn:* MovementPanel.jsx (MovementForm) · utils/supplement.js · ResidentController.recordMovement() · ResidentService.recordMovement() bước 1–7 — chỉ vai trò BQT

Bảng chuyển trạng thái hợp lệ: MOVE_OUT và DEATH từ RESIDING / TEMPORARILY_ABSENT / TEMPORARY_RESIDENCE · TRANSFER từ RESIDING / TEMPORARY_RESIDENCE · MOVE_IN từ MOVED_OUT · TEMPORARY_ABSENCE và TEMPORARY_RESIDENCE từ RESIDING · RETURN từ TEMPORARILY_ABSENT. BIRTH chỉ được ghi khi thêm nhân khẩu.

```mermaid
flowchart TD
    S((" ")):::start --> A1["BQT mở form Ghi nhận biến động, chọn loại<br/>(FE chỉ liệt kê loại hợp với trạng thái hiện tại)"]:::user
    A1 --> D1{"validateMovement<br/>ở FE đạt?"}
    D1 -- "Không" --> X1("Hiển thị lỗi từng trường<br/>(không gọi API)"):::err
    D1 -- "Đạt" --> A2["POST /residents/{id}/movements"]:::fe
    A2 --> A3["Khóa dòng resident<br/>(SELECT ... FOR UPDATE)"]:::be
    A3 --> D2{"Tìm thấy<br/>nhân khẩu?"}
    D2 -- "Không" --> X2("404 NOT_FOUND"):::err
    D2 -- "Có" --> D3{"movementType có giá trị, khác BIRTH<br/>và note không quá 500 ký tự?"}
    D3 -- "Không" --> X3("400 VALIDATION_ERROR"):::err
    D3 -- "Có" --> D4{{"Đủ trường bắt buộc theo loại?<br/>effectiveDate · newHouseholdId + relationshipToHead<br/>· startDate, endDate không trước startDate"}}
    D4 -- "Không" --> X4("400 VALIDATION_ERROR<br/>kèm errors theo từng trường"):::err
    D4 -- "Có" --> D5{"Đang MOVED_OUT hoặc DECEASED<br/>mà loại khác MOVE_IN?"}
    D5 -- "Có" --> X5("422 RESIDENT_NOT_RESIDING"):::err
    D5 -- "Không" --> D6{"Trạng thái hiện tại nằm trong<br/>allowedFrom của loại biến động?"}
    D6 -- "Không" --> X6("422 INVALID_TRANSITION<br/>kèm danh sách allowedFrom"):::err
    D6 -- "Có" --> D7{{"Ngày hiệu lực hợp lệ?<br/>không ở tương lai · không trước ngày sinh<br/>· không trước moveInDate (MOVE_OUT, DEATH)"}}
    D7 -- "Không" --> X7("400 VALIDATION_ERROR"):::err
    D7 -- "Có" --> D8{"Ngày hiệu lực trước ngày<br/>của biến động gần nhất?"}
    D8 -- "Có" --> X8("400 VALIDATION_ERROR"):::err
    D8 -- "Không" --> D9{"Loại là TRANSFER<br/>hoặc MOVE_IN?"}
    D9 -- "Không" --> NEXT["Sang phần 2:<br/>xử lý chủ hộ và ghi dữ liệu"]:::be
    D9 -- "Có" --> D10{"TRANSFER tới chính<br/>hộ hiện tại?"}
    D10 -- "Có" --> X9("400 VALIDATION_ERROR<br/>Hộ đích phải khác hộ hiện tại"):::err
    D10 -- "Không" --> D11{"Tìm thấy<br/>hộ đích?"}
    D11 -- "Không" --> X10("404 NOT_FOUND"):::err
    D11 -- "Có" --> D12{"Hộ đích<br/>đang ACTIVE?"}
    D12 -- "Không" --> X11("422 HOUSEHOLD_INACTIVE"):::err
    D12 -- "Có" --> NEXT
    NEXT --> E(((" "))):::stop
    classDef start fill:#1f2937,stroke:#1f2937,color:#ffffff
    classDef stop fill:#ffffff,stroke:#1f2937,stroke-width:3px
    classDef user fill:#e8f0fe,stroke:#3b6fd4,color:#12284d
    classDef fe fill:#e7f6ee,stroke:#2f8f5b,color:#103b25
    classDef be fill:#fff6dd,stroke:#b7791f,color:#4a3204
    classDef err fill:#fdeceb,stroke:#c0392b,color:#6e1710
```

### 9.10b Ghi nhận biến động nhân khẩu — phần 2: xử lý chủ hộ và ghi dữ liệu

*Mã nguồn:* ResidentService.recordMovement() bước 8–11 · MovementPanel.jsx (xử lý HEAD_REQUIRED)

Toàn bộ nằm trong một transaction với dòng resident đã bị khóa. Bản ghi resident_movement chỉ thêm mới (append-only), không sửa hay xóa.

```mermaid
flowchart TD
    S((" ")):::start --> D1{"Nhân khẩu là chủ hộ và loại là<br/>MOVE_OUT, DEATH hoặc TRANSFER?"}
    D1 -- "Không" --> U0
    D1 -- "Có" --> A1["Tìm ứng viên chủ hộ mới: thành viên khác<br/>trong hộ đang RESIDING"]:::be
    A1 --> D2{"Có ứng viên?"}
    D2 -- "Không" --> D3{"Request có gửi<br/>newHeadResidentId?"}
    D3 -- "Có" --> X1("422 INVALID_NEW_HEAD<br/>reason: NOT_FOUND"):::err
    D3 -- "Không" --> A2["Bỏ cờ head của người rời hộ<br/>(hộ tạm thời không có chủ hộ)"]:::be
    A2 --> U0
    D2 -- "Có" --> D4{"Request có gửi<br/>newHeadResidentId?"}
    D4 -- "Không" --> X2["422 HEAD_REQUIRED<br/>kèm danh sách candidates"]:::err
    X2 --> F1["Form hiển thị danh sách ứng viên,<br/>BQT chọn chủ hộ mới và gửi lại"]:::fe
    F1 --> E2(((" "))):::stop
    D4 -- "Có" --> D5{{"Chủ hộ mới hợp lệ?<br/>khác người rời hộ · tồn tại · cùng hộ<br/>· chưa là chủ hộ · đang RESIDING"}}
    D5 -- "Không" --> X3("422 INVALID_NEW_HEAD<br/>reason: SAME_PERSON, NOT_FOUND, NOT_IN_HOUSEHOLD,<br/>ALREADY_HEAD hoặc NOT_RESIDING"):::err
    D5 -- "Có" --> A3["Chủ hộ cũ: head = false (saveAndFlush)<br/>rồi chủ hộ mới: head = true (saveAndFlush)"]:::be
    A3 --> U0{"Loại biến động?"}
    U0 -- "MOVE_OUT" --> U1["status = MOVED_OUT,<br/>moveOutDate = ngày hiệu lực"]:::be
    U0 -- "DEATH" --> U2["status = DECEASED,<br/>moveOutDate = ngày hiệu lực"]:::be
    U0 -- "TRANSFER / MOVE_IN" --> U3["status = RESIDING, household = hộ đích,<br/>moveInDate = ngày hiệu lực, moveOutDate = null,<br/>cập nhật relationshipToHead"]:::be
    U0 -- "TEMPORARY_ABSENCE" --> U4["status = TEMPORARILY_ABSENT,<br/>statusUntil = endDate"]:::be
    U0 -- "TEMPORARY_RESIDENCE" --> U5["status = TEMPORARY_RESIDENCE,<br/>statusUntil = endDate"]:::be
    U0 -- "RETURN" --> U6["status = RESIDING,<br/>statusUntil = null"]:::be
    U1 --> SV["Lưu Resident (saveAndFlush)"]:::be
    U2 --> SV
    U3 --> SV
    U4 --> SV
    U5 --> SV
    U6 --> SV
    SV --> D6{"Loại là MOVE_OUT<br/>hoặc DEATH?"}
    D6 -- "Có" --> A4["Nếu nhân khẩu có tài khoản liên kết:<br/>đặt active = false (khóa đăng nhập)"]:::be
    D6 -- "Không" --> A5
    A4 --> A5["Thêm ResidentMovement: isInitial = false,<br/>oldHousehold / newHousehold theo loại,<br/>recordedBy = BQT hiện tại"]:::be
    A5 --> A6["201 RecordMovementResponse:<br/>movement + resident sau cập nhật"]:::be
    A6 --> A7["Cập nhật thông tin nhân khẩu trên trang,<br/>tải lại lịch sử biến động"]:::fe
    A7 --> E(((" "))):::stop
    classDef start fill:#1f2937,stroke:#1f2937,color:#ffffff
    classDef stop fill:#ffffff,stroke:#1f2937,stroke-width:3px
    classDef user fill:#e8f0fe,stroke:#3b6fd4,color:#12284d
    classDef fe fill:#e7f6ee,stroke:#2f8f5b,color:#103b25
    classDef be fill:#fff6dd,stroke:#b7791f,color:#4a3204
    classDef err fill:#fdeceb,stroke:#c0392b,color:#6e1710
```

### 9.11 Tìm kiếm nhanh hộ gia đình và nhân khẩu

*Mã nguồn:* SearchPage.jsx · SearchController.search() · SearchService.search() — vai trò BQT, ACCOUNTANT

FE chờ 300 ms sau lần gõ cuối và hủy request cũ bằng AbortController. Mỗi nhóm trả tối đa limit kết quả kèm tổng số để FE biết còn kết quả hay không (hasMore).

```mermaid
flowchart TD
    S((" ")):::start --> A1["Người dùng gõ từ khóa,<br/>chọn loại (ALL / HOUSEHOLD / RESIDENT)"]:::user
    A1 --> D1{"Từ khóa dài<br/>2–100 ký tự?"}
    D1 -- "Không" --> X0("Không gọi API,<br/>chờ người dùng nhập tiếp"):::err
    D1 -- "Có" --> A2["Chờ 300 ms (debounce), hủy request trước đó"]:::fe
    A2 --> A3["GET /search?keyword&type&limit"]:::fe
    A3 --> D2{"keyword 2–100 ký tự, type hợp lệ,<br/>limit trong 1–50?"}
    D2 -- "Không" --> X1("400 VALIDATION_ERROR<br/>kèm errors theo tham số"):::err
    D2 -- "Có" --> A4["Escape ký tự đặc biệt của LIKE:<br/>dấu gạch chéo ngược, %, _"]:::be
    A4 --> D3{"type là ALL<br/>hoặc HOUSEHOLD?"}
    D3 -- "Có" --> A5["quickSearchHouseholds(keyword, limit)<br/>và countQuickSearchHouseholds"]:::be
    D3 -- "Không" --> A6["households = danh sách rỗng"]:::be
    A5 --> D4{"type là ALL<br/>hoặc RESIDENT?"}
    A6 --> D4
    D4 -- "Có" --> A7["quickSearchResidents(keyword, limit)<br/>và countQuickSearchResidents"]:::be
    D4 -- "Không" --> A8["residents = danh sách rỗng"]:::be
    A7 --> A9["Tính statusExpired cho người tạm vắng / tạm trú<br/>có statusUntil trước hôm nay"]:::be
    A9 --> A10["Tổng hợp: empty, totals, hasMore"]:::be
    A8 --> A10
    A10 --> A11["200 SearchResponse"]:::be
    A11 --> A12["Hiển thị hai nhóm kết quả,<br/>hoặc trạng thái không tìm thấy"]:::fe
    A12 --> E(((" "))):::stop
    classDef start fill:#1f2937,stroke:#1f2937,color:#ffffff
    classDef stop fill:#ffffff,stroke:#1f2937,stroke-width:3px
    classDef user fill:#e8f0fe,stroke:#3b6fd4,color:#12284d
    classDef fe fill:#e7f6ee,stroke:#2f8f5b,color:#103b25
    classDef be fill:#fff6dd,stroke:#b7791f,color:#4a3204
    classDef err fill:#fdeceb,stroke:#c0392b,color:#6e1710
```

### 9.12 Cư dân gửi đề nghị (cập nhật hồ sơ, tạm vắng, tạm trú)

*Mã nguồn:* MyHouseholdPage.jsx · ResidentRequestForm.jsx · ResidentRequestController.submitRequest() · ResidentRequestService.submit() — chỉ vai trò RESIDENT

Gửi đề nghị không làm thay đổi dữ liệu nhân khẩu: chỉ tạo bản ghi resident_request ở trạng thái PENDING. Với PROFILE_UPDATE, hệ thống chụp lại giá trị hiện tại (beforeValues) để phát hiện dữ liệu đã đổi khi BQT duyệt.

```mermaid
flowchart TD
    S((" ")):::start --> A0["Cư dân mở Hộ của tôi (GET /me/household),<br/>chọn loại đề nghị và điền form"]:::user
    A0 --> D0{"validateRequest<br/>ở FE đạt?"}
    D0 -- "Không" --> X0("Hiển thị lỗi từng trường<br/>(không gọi API)"):::err
    D0 -- "Đạt" --> A1["POST /me/resident-requests"]:::fe
    A1 --> D1{"Tài khoản gắn với<br/>nhân khẩu còn tồn tại?"}
    D1 -- "Không" --> X1("422 RESIDENT_LINK_REQUIRED"):::err
    D1 -- "Có" --> D2{"Body có type?"}
    D2 -- "Không" --> X2("400 VALIDATION_ERROR"):::err
    D2 -- "Có" --> D3{"Hộ của người gửi<br/>đang ACTIVE?"}
    D3 -- "Không" --> X3("422 HOUSEHOLD_INACTIVE"):::err
    D3 -- "Có" --> T{"Loại đề nghị?"}

    T -- "PROFILE_UPDATE" --> P1{"residentId thuộc<br/>hộ của người gửi?"}
    P1 -- "Không" --> XP1("403 RESIDENT_NOT_IN_HOUSEHOLD<br/>(thiếu residentId: 400)"):::err
    P1 -- "Có" --> P2{"Trường hồ sơ và note<br/>hợp lệ?"}
    P2 -- "Không" --> XP2("400 VALIDATION_ERROR"):::err
    P2 -- "Có" --> P3{"Nhân khẩu MOVED_OUT<br/>hoặc DECEASED?"}
    P3 -- "Có" --> XP3("422 RESIDENT_NOT_RESIDING"):::err
    P3 -- "Không" --> P4{"Có khác biệt so với<br/>dữ liệu hiện tại?"}
    P4 -- "Không" --> XP4("422 NO_CHANGES"):::err
    P4 -- "Có" --> P5{"CCCD mới trùng<br/>người khác?"}
    P5 -- "Có" --> XP5("409 DUPLICATE"):::err
    P5 -- "Không" --> P6{"Đã có PROFILE_UPDATE đang<br/>PENDING cho nhân khẩu này?"}
    P6 -- "Có" --> XP6("409 PENDING_REQUEST_EXISTS"):::err
    P6 -- "Không" --> P7["proposed = hồ sơ đề nghị,<br/>beforeValues = hồ sơ hiện tại"]:::be

    T -- "TEMPORARY_ABSENCE" --> B1{"residentId thuộc<br/>hộ của người gửi?"}
    B1 -- "Không" --> XB1("403 RESIDENT_NOT_IN_HOUSEHOLD<br/>(thiếu residentId: 400)"):::err
    B1 -- "Có" --> B2{{"startDate, endDate, note hợp lệ?<br/>(không ở tương lai, không trước ngày sinh<br/>và biến động gần nhất)"}}
    B2 -- "Không" --> XB2("400 VALIDATION_ERROR"):::err
    B2 -- "Có" --> B3{"Nhân khẩu đang<br/>RESIDING?"}
    B3 -- "Không" --> XB3("422 RESIDENT_NOT_RESIDING<br/>hoặc INVALID_TRANSITION"):::err
    B3 -- "Có" --> B4{"Đã có TEMPORARY_ABSENCE đang<br/>PENDING cho nhân khẩu này?"}
    B4 -- "Có" --> XB4("409 PENDING_REQUEST_EXISTS"):::err
    B4 -- "Không" --> B5["proposed = startDate, endDate"]:::be

    T -- "TEMPORARY_RESIDENCE" --> G1{"Ngày, thông tin khách<br/>và note hợp lệ?"}
    G1 -- "Không" --> XG1("400 VALIDATION_ERROR"):::err
    G1 -- "Có" --> G2{"CCCD của khách đã có<br/>trong bảng resident?"}
    G2 -- "Có" --> XG2("409 DUPLICATE"):::err
    G2 -- "Không" --> G3{"Đã có đề nghị tạm trú PENDING<br/>cùng CCCD?"}
    G3 -- "Có" --> XG3("409 PENDING_REQUEST_EXISTS"):::err
    G3 -- "Không" --> G4["proposed = startDate, endDate, person"]:::be

    P7 --> SV["Lưu ResidentRequest: status = PENDING,<br/>submittedBy, submittedAt (saveAndFlush)"]:::be
    B5 --> SV
    G4 --> SV
    SV --> D9{"DB báo vi phạm ràng buộc<br/>(hai request gửi đồng thời)?"}
    D9 -- "Có" --> X9("409 PENDING_REQUEST_EXISTS"):::err
    D9 -- "Không" --> OK["201 ResidentRequestResponse"]:::be
    OK --> F1["Chuyển tới /de-nghi/{id}, thông báo<br/>đã gửi và đang chờ Ban quản trị duyệt"]:::fe
    F1 --> E(((" "))):::stop
    classDef start fill:#1f2937,stroke:#1f2937,color:#ffffff
    classDef stop fill:#ffffff,stroke:#1f2937,stroke-width:3px
    classDef user fill:#e8f0fe,stroke:#3b6fd4,color:#12284d
    classDef fe fill:#e7f6ee,stroke:#2f8f5b,color:#103b25
    classDef be fill:#fff6dd,stroke:#b7791f,color:#4a3204
    classDef err fill:#fdeceb,stroke:#c0392b,color:#6e1710
```

### 9.13 Ban quản trị duyệt đề nghị

*Mã nguồn:* ResidentRequestDetailPage.jsx · ResidentRequestController.approveRequest() · ResidentRequestService.approve() · ResidentService.recordMovement() / createResident() — chỉ vai trò BQT

Việc duyệt và việc áp dụng thay đổi chạy trong cùng một transaction: nếu ghi nhận tạm vắng hoặc tạo nhân khẩu tạm trú thất bại thì đề nghị vẫn giữ trạng thái PENDING.

```mermaid
flowchart TD
    S((" ")):::start --> A1["BQT mở chi tiết đề nghị, nhập ghi chú<br/>(không bắt buộc) và xác nhận Duyệt"]:::user
    A1 --> A2["POST /resident-requests/{id}/approve"]:::fe
    A2 --> A3["Khóa dòng đề nghị<br/>(SELECT ... FOR UPDATE)"]:::be
    A3 --> D1{"Tìm thấy<br/>đề nghị?"}
    D1 -- "Không" --> X1("404 NOT_FOUND"):::err
    D1 -- "Có" --> D2{"Trạng thái<br/>là PENDING?"}
    D2 -- "Không" --> X2("409 REQUEST_NOT_PENDING<br/>FE tải lại trạng thái mới nhất"):::err
    D2 -- "Có" --> D3{"Hộ của đề nghị<br/>đang ACTIVE?"}
    D3 -- "Không" --> X3("422 HOUSEHOLD_INACTIVE"):::err
    D3 -- "Có" --> T{"Loại đề nghị?"}

    T -- "PROFILE_UPDATE" --> P1["Khóa dòng resident<br/>(SELECT ... FOR UPDATE)"]:::be
    P1 --> P2{"Nhân khẩu<br/>còn tồn tại?"}
    P2 -- "Không" --> XP1("409 REQUEST_OUTDATED"):::err
    P2 -- "Có" --> P3{"Các trường đề nghị đổi còn giống<br/>beforeValues lúc gửi?"}
    P3 -- "Không" --> XP2("409 REQUEST_OUTDATED<br/>kèm danh sách trường đã đổi"):::err
    P3 -- "Có" --> P4{"Đổi CCCD và CCCD mới<br/>trùng người khác?"}
    P4 -- "Có" --> XP3("409 DUPLICATE"):::err
    P4 -- "Không" --> P5["Áp các trường thay đổi vào Resident, lưu<br/>resultResidentId = id nhân khẩu"]:::be

    T -- "TEMPORARY_ABSENCE" --> B1["Dựng CreateMovementRequest TEMPORARY_ABSENCE<br/>note: Theo khai báo số {id}"]:::be
    B1 --> B2["Gọi ResidentService.recordMovement<br/>(toàn bộ kiểm tra của luồng biến động)"]:::be
    B2 --> B3{"Ghi nhận<br/>thành công?"}
    B3 -- "Không" --> XB1("Lỗi của luồng biến động: 400 / 422<br/>đề nghị vẫn PENDING"):::err
    B3 -- "Có" --> B4["resultMovementId = id biến động,<br/>resultResidentId = id nhân khẩu"]:::be

    T -- "TEMPORARY_RESIDENCE" --> G1{"CCCD của khách đã có<br/>trong bảng resident?"}
    G1 -- "Có" --> XG1("409 DUPLICATE"):::err
    G1 -- "Không" --> G2["Gọi ResidentService.createResident<br/>entryType = TEMPORARY_RESIDENCE"]:::be
    G2 --> G3["resultResidentId = id nhân khẩu vừa tạo"]:::be

    P5 --> F["Cập nhật đề nghị: status = APPROVED, decidedBy,<br/>decidedAt, decisionNote, kết quả; lưu"]:::be
    B4 --> F
    G3 --> F
    F --> OK["200 ResidentRequestResponse"]:::be
    OK --> U["Hiển thị trạng thái Đã duyệt,<br/>cập nhật số đề nghị chờ xử lý"]:::fe
    U --> E(((" "))):::stop
    classDef start fill:#1f2937,stroke:#1f2937,color:#ffffff
    classDef stop fill:#ffffff,stroke:#1f2937,stroke-width:3px
    classDef user fill:#e8f0fe,stroke:#3b6fd4,color:#12284d
    classDef fe fill:#e7f6ee,stroke:#2f8f5b,color:#103b25
    classDef be fill:#fff6dd,stroke:#b7791f,color:#4a3204
    classDef err fill:#fdeceb,stroke:#c0392b,color:#6e1710
```

### 9.14 Từ chối đề nghị (BQT) và hủy đề nghị (cư dân)

*Mã nguồn:* ResidentRequestDetailPage.jsx · ResidentRequestService.reject() / cancel()

Cả hai thao tác đều khóa dòng đề nghị trước khi kiểm tra trạng thái, nên khi BQT duyệt và cư dân hủy cùng lúc thì chỉ một bên thành công, bên còn lại nhận REQUEST_NOT_PENDING. Cư dân truy cập đề nghị của người khác nhận 404 thay vì 403 để không lộ sự tồn tại của đề nghị.

```mermaid
flowchart TD
    S((" ")):::start --> D0{"Ai thao tác?"}
    D0 -- "BQT từ chối" --> R1["BQT nhập lý do từ chối và xác nhận"]:::user
    R1 --> R2["POST /resident-requests/{id}/reject"]:::fe
    R2 --> R3{"reason không rỗng,<br/>tối đa 500 ký tự?"}
    R3 -- "Không" --> XR1("400 VALIDATION_ERROR"):::err
    R3 -- "Có" --> R4["Khóa dòng đề nghị (FOR UPDATE)"]:::be
    R4 --> R5{"Tìm thấy<br/>đề nghị?"}
    R5 -- "Không" --> XR2("404 NOT_FOUND"):::err
    R5 -- "Có" --> R6{"Trạng thái<br/>là PENDING?"}
    R6 -- "Không" --> XR3("409 REQUEST_NOT_PENDING"):::err
    R6 -- "Có" --> R7["status = REJECTED, decidedBy = BQT,<br/>decidedAt = now, decisionReason; lưu"]:::be

    D0 -- "Cư dân hủy" --> C1["Cư dân bấm Hủy đề nghị và xác nhận"]:::user
    C1 --> C2["POST /me/resident-requests/{id}/cancel"]:::fe
    C2 --> C3["Khóa dòng đề nghị (FOR UPDATE)"]:::be
    C3 --> C4{"Tìm thấy và do chính<br/>người này gửi?"}
    C4 -- "Không" --> XC1("404 NOT_FOUND"):::err
    C4 -- "Có" --> C5{"Trạng thái<br/>là PENDING?"}
    C5 -- "Không" --> XC2("409 REQUEST_NOT_PENDING"):::err
    C5 -- "Có" --> C6["status = CANCELLED, decidedBy = người gửi,<br/>decidedAt = now; lưu"]:::be

    R7 --> OK["200 ResidentRequestResponse"]:::be
    C6 --> OK
    OK --> U["Hiển thị trạng thái mới của đề nghị"]:::fe
    U --> E(((" "))):::stop
    classDef start fill:#1f2937,stroke:#1f2937,color:#ffffff
    classDef stop fill:#ffffff,stroke:#1f2937,stroke-width:3px
    classDef user fill:#e8f0fe,stroke:#3b6fd4,color:#12284d
    classDef fe fill:#e7f6ee,stroke:#2f8f5b,color:#103b25
    classDef be fill:#fff6dd,stroke:#b7791f,color:#4a3204
    classDef err fill:#fdeceb,stroke:#c0392b,color:#6e1710
```

### 9.15 Tạo và cập nhật khoản thu

*Mã nguồn:* FeeForm.jsx · FeeCategoryController.create() / update() · FeeCategoryService.create() / update() — vai trò ACCOUNTANT, BQT

Khoản bắt buộc (MANDATORY) chỉ tính theo diện tích (PER_AREA) hoặc cố định (FIXED) và phải có đơn giá, chu kỳ, hạn nộp. Khoản tự nguyện (VOLUNTARY) luôn là MANUAL, hệ thống tự đặt đơn giá = 0, chu kỳ ONE_TIME, không có hạn nộp. Khi tạo mới, kiểm tra trùng mã chạy ngay sau bước kiểm tra định dạng mã, trước khi trả các lỗi validation khác.

```mermaid
flowchart TD
    S((" ")):::start --> A1["Kế toán / BQT nhập mã, tên, loại khoản thu,<br/>cách tính, đơn giá, chu kỳ, hạn nộp"]:::user
    A1 --> D1{"validateFee<br/>ở FE đạt?"}
    D1 -- "Không" --> X1("Hiển thị lỗi từng trường<br/>(không gọi API)"):::err
    D1 -- "Đạt" --> D2{"Tạo mới hay<br/>cập nhật?"}
    D2 -- "Tạo mới" --> C1["POST /fee-categories"]:::fe
    D2 -- "Cập nhật" --> U1["PUT /fee-categories/{id}"]:::fe

    C1 --> C2{"Mã (đã trim + IN HOA)<br/>đã tồn tại?"}
    C2 -- "Có" --> XC1("409 DUPLICATE"):::err
    C2 -- "Chưa" --> V

    U1 --> U2{"Tìm thấy<br/>khoản thu?"}
    U2 -- "Không" --> XU1("404 NOT_FOUND"):::err
    U2 -- "Có" --> V

    V{{"Kiểm tra chung đạt?<br/>tên không rỗng · mô tả tối đa 1000 ký tự<br/>· mã khớp [A-Z0-9_]{2,30} · có feeKind và calculationMethod"}}
    V -- "Không" --> XV("400 VALIDATION_ERROR<br/>kèm errors theo từng trường"):::err
    V -- "Có" --> K{"feeKind?"}
    K -- "MANDATORY" --> M1{{"Cách tính PER_AREA hoặc FIXED,<br/>0 < đơn giá ≤ 1 tỷ (tối đa 2 số lẻ),<br/>có chu kỳ, hạn nộp 1–28?"}}
    M1 -- "Không" --> XV
    K -- "VOLUNTARY" --> M2{"Cách tính<br/>là MANUAL?"}
    M2 -- "Không" --> XV
    M2 -- "Có" --> M3["Chuẩn hóa: unitPrice = 0,<br/>billingCycle = ONE_TIME, dueDay = null"]:::be
    M1 -- "Có" --> W{"Tạo mới hay<br/>cập nhật?"}
    M3 --> W

    W -- "Tạo mới" --> C3["Lưu FeeCategory, active = true"]:::be
    C3 --> C4["201 FeeCategoryResponse"]:::be

    W -- "Cập nhật" --> U3{"Mã trùng với<br/>khoản thu khác?"}
    U3 -- "Có" --> XU2("409 DUPLICATE"):::err
    U3 -- "Không" --> U4{"Khoản thu đã phát sinh công nợ và<br/>đổi mã, loại, cách tính hoặc chu kỳ?"}
    U4 -- "Có" --> XU3("409 HAS_TRANSACTIONS<br/>suggestedAction: CREATE_NEW"):::err
    U4 -- "Không" --> U5["Cập nhật các trường, lưu"]:::be
    U5 --> U6["200 FeeCategoryResponse"]:::be

    C4 --> F["Đóng form, tải lại danh mục khoản thu"]:::fe
    U6 --> F
    F --> E(((" "))):::stop
    classDef start fill:#1f2937,stroke:#1f2937,color:#ffffff
    classDef stop fill:#ffffff,stroke:#1f2937,stroke-width:3px
    classDef user fill:#e8f0fe,stroke:#3b6fd4,color:#12284d
    classDef fe fill:#e7f6ee,stroke:#2f8f5b,color:#103b25
    classDef be fill:#fff6dd,stroke:#b7791f,color:#4a3204
    classDef err fill:#fdeceb,stroke:#c0392b,color:#6e1710
```

### 9.16 Tính thử phí cho một hộ

*Mã nguồn:* FeePreview.jsx · FeeCalculationController.preview() · FeeCalculationService.preview() — vai trò ACCOUNTANT, BQT

Chỉ tính và trả kết quả để xem trước, không ghi gì vào DB (transaction readOnly). Số tiền làm tròn tới đồng theo HALF_UP.

```mermaid
flowchart TD
    S((" ")):::start --> A1["Người dùng mở Tính thử trên một khoản thu<br/>và chọn hộ gia đình"]:::user
    A1 --> D1{"Đã chọn hộ?"}
    D1 -- "Chưa" --> X1("Báo: Chọn hộ cần tính phí<br/>(không gọi API)"):::err
    D1 -- "Rồi" --> A2["POST /fee-calculation/preview<br/>body: householdId, feeCategoryId"]:::fe
    A2 --> D2{"Hai id có giá trị<br/>và lớn hơn 0?"}
    D2 -- "Không" --> X2("400 VALIDATION_ERROR"):::err
    D2 -- "Có" --> D3{"Tìm thấy hộ?"}
    D3 -- "Không" --> X3("404 NOT_FOUND"):::err
    D3 -- "Có" --> D4{"Hộ đang<br/>ACTIVE?"}
    D4 -- "Không" --> X4("422 HOUSEHOLD_INACTIVE"):::err
    D4 -- "Có" --> D5{"Tìm thấy<br/>khoản thu?"}
    D5 -- "Không" --> X5("404 NOT_FOUND"):::err
    D5 -- "Có" --> D6{"Khoản thu<br/>đang active?"}
    D6 -- "Không" --> X6("422 FEE_INACTIVE"):::err
    D6 -- "Có" --> D7{"Là khoản<br/>VOLUNTARY?"}
    D7 -- "Có" --> X7("422 FEE_NOT_BILLABLE"):::err
    D7 -- "Không" --> D8{"Cách tính?"}
    D8 -- "PER_AREA" --> D9{"Hộ có<br/>diện tích?"}
    D9 -- "Không" --> X8("422 MISSING_AREA"):::err
    D9 -- "Có" --> A3["amount = làm tròn(area × unitPrice)<br/>formula = area x unitPrice"]:::be
    D8 -- "FIXED" --> A4["amount = làm tròn(unitPrice)<br/>formula = unitPrice"]:::be
    D8 -- "MANUAL" --> X9("422 FEE_NOT_BILLABLE"):::err
    A3 --> A5["200 FeeCalculationPreviewResponse:<br/>hộ, khoản thu, area, unitPrice, amount, formula"]:::be
    A4 --> A5
    A5 --> A6["Hiển thị công thức và số tiền tính thử"]:::fe
    A6 --> E(((" "))):::stop
    classDef start fill:#1f2937,stroke:#1f2937,color:#ffffff
    classDef stop fill:#ffffff,stroke:#1f2937,stroke-width:3px
    classDef user fill:#e8f0fe,stroke:#3b6fd4,color:#12284d
    classDef fe fill:#e7f6ee,stroke:#2f8f5b,color:#103b25
    classDef be fill:#fff6dd,stroke:#b7791f,color:#4a3204
    classDef err fill:#fdeceb,stroke:#c0392b,color:#6e1710
```

### 9.17 Quản lý kỳ thu: tạo, sửa, xóa

*Mã nguồn:* PeriodForm.jsx · PeriodDetailPage.jsx · BillingPeriodController · BillingPeriodService.create() / update() / delete() — vai trò ACCOUNTANT, BQT

Kỳ thu mới luôn ở trạng thái OPEN và chưa lập danh sách. Sau khi đã lập danh sách khoản phải thu (generatedAt khác null) thì không được sửa hay xóa kỳ nữa.

```mermaid
flowchart TD
    S((" ")):::start --> D0{"Thao tác?"}
    D0 -- "Tạo" --> C0["Nhập mã, tên, ngày bắt đầu, ngày kết thúc"]:::user
    C0 --> C1["POST /billing-periods"]:::fe
    C1 --> C2{"@Valid đạt và endDate<br/>không trước startDate?"}
    C2 -- "Không" --> XC1("400 VALIDATION_ERROR"):::err
    C2 -- "Có" --> C3{"Mã kỳ thu<br/>đã tồn tại?"}
    C3 -- "Có" --> XC2("409 DUPLICATE (code)"):::err
    C3 -- "Chưa" --> C4{"Khoảng ngày chồng lấn<br/>kỳ thu khác?"}
    C4 -- "Có" --> XC3("422 PERIOD_OVERLAP<br/>kèm id và mã kỳ bị chồng"):::err
    C4 -- "Không" --> C5["Lưu BillingPeriod: status = OPEN,<br/>generatedAt = null, closedAt = null"]:::be
    C5 --> C6["201 BillingPeriodResponse"]:::be
    C6 --> C7["Chuyển tới /ky-thu/{id}"]:::fe

    D0 -- "Sửa" --> U0["Sửa mã, tên hoặc khoảng ngày"]:::user
    U0 --> U1["PUT /billing-periods/{id}"]:::fe
    U1 --> U2["Khóa dòng kỳ thu (FOR UPDATE)"]:::be
    U2 --> U3{"Tìm thấy<br/>kỳ thu?"}
    U3 -- "Không" --> XU1("404 NOT_FOUND"):::err
    U3 -- "Có" --> U4{"Kỳ đã lập<br/>danh sách?"}
    U4 -- "Có" --> XU2("409 ALREADY_GENERATED"):::err
    U4 -- "Chưa" --> U5{"Khoảng ngày hợp lệ, mã không trùng,<br/>không chồng lấn kỳ khác?"}
    U5 -- "Không" --> XU3("400 VALIDATION_ERROR, 409 DUPLICATE<br/>hoặc 422 PERIOD_OVERLAP"):::err
    U5 -- "Có" --> U6["Cập nhật code, name, startDate, endDate<br/>(giữ nguyên status và các mốc lập / đóng)"]:::be
    U6 --> U7["200 BillingPeriodResponse"]:::be
    U7 --> U8["Tải lại chi tiết kỳ thu"]:::fe

    D0 -- "Xóa" --> R0["Bấm Xóa kỳ thu và xác nhận"]:::user
    R0 --> R1["DELETE /billing-periods/{id}"]:::fe
    R1 --> R2["Khóa dòng kỳ thu (FOR UPDATE)"]:::be
    R2 --> R3{"Tìm thấy<br/>kỳ thu?"}
    R3 -- "Không" --> XR1("404 NOT_FOUND"):::err
    R3 -- "Có" --> R4{"Kỳ đã lập<br/>danh sách?"}
    R4 -- "Có" --> XR2("409 ALREADY_GENERATED"):::err
    R4 -- "Chưa" --> R5["Xóa bản ghi kỳ thu"]:::be
    R5 --> R6["204 No Content"]:::be
    R6 --> R7["Chuyển về /ky-thu"]:::fe

    C7 --> E(((" "))):::stop
    U8 --> E
    R7 --> E
    classDef start fill:#1f2937,stroke:#1f2937,color:#ffffff
    classDef stop fill:#ffffff,stroke:#1f2937,stroke-width:3px
    classDef user fill:#e8f0fe,stroke:#3b6fd4,color:#12284d
    classDef fe fill:#e7f6ee,stroke:#2f8f5b,color:#103b25
    classDef be fill:#fff6dd,stroke:#b7791f,color:#4a3204
    classDef err fill:#fdeceb,stroke:#c0392b,color:#6e1710
```

### 9.18 Lập danh sách khoản phải thu cho kỳ thu

*Mã nguồn:* PeriodDetailPage.jsx perform() · BillingGenerationController.generate() · BillingGenerationService.generate() · ReceivableRepository — vai trò ACCOUNTANT, BQT

Khoản thu đủ điều kiện: MANDATORY, đang active, chu kỳ MONTHLY hoặc ONE_TIME chưa từng phát sinh công nợ. Mỗi hộ ACTIVE nhận một khoản phải thu cho mỗi khoản thu đủ điều kiện; khoản PER_AREA bị bỏ qua với hộ chưa có diện tích (MISSING_AREA). Xem trước (dryRun) và lập thật dùng chung một đường xử lý, chỉ khác ở bước ghi.

```mermaid
flowchart TD
    S((" ")):::start --> A1["Người dùng bấm Xem trước<br/>trên trang chi tiết kỳ thu"]:::user
    A1 --> A2["POST /billing-periods/{id}/generate?dryRun=true"]:::fe
    A2 --> B0
    B0["BillingGenerationService.generate:<br/>khóa dòng kỳ thu (FOR UPDATE)"]:::be --> D1{"Tìm thấy<br/>kỳ thu?"}
    D1 -- "Không" --> X1("404 NOT_FOUND"):::err
    D1 -- "Có" --> D2{"Kỳ đã<br/>CLOSED?"}
    D2 -- "Có" --> X2("422 PERIOD_CLOSED"):::err
    D2 -- "Không" --> D3{"Kỳ đã lập<br/>danh sách?"}
    D3 -- "Có" --> X3("409 ALREADY_GENERATED"):::err
    D3 -- "Chưa" --> B1["Khóa các khoản thu MANDATORY đang active<br/>(FOR UPDATE)"]:::be
    B1 --> D4{"Có khoản thu<br/>đủ điều kiện?"}
    D4 -- "Không" --> X4("422 NO_ACTIVE_FEE"):::err
    D4 -- "Có" --> B2["Tính theo từng khoản thu: số khoản phải thu, tổng tiền<br/>và danh sách bị bỏ qua vì thiếu diện tích"]:::be
    B2 --> D5{"Số khoản phải thu<br/>sinh được = 0?"}
    D5 -- "Có" --> X5("422 NOTHING_TO_GENERATE<br/>kèm danh sách skipped"):::err
    D5 -- "Không" --> B3["Đếm số hộ được lập, số hộ INACTIVE,<br/>cộng tổng tiền"]:::be
    B3 --> D6{"dryRun?"}
    D6 -- "false" --> B4["INSERT ... SELECT hàng loạt vào receivable:<br/>amount_due, due_date = ngày due_day của tháng bắt đầu kỳ"]:::be
    B4 --> D7{"Số dòng INSERT khớp<br/>số đã tính?"}
    D7 -- "Không" --> X6("500 IllegalStateException<br/>rollback toàn bộ"):::err
    D7 -- "Có" --> B5["Đánh dấu kỳ: generatedAt = now,<br/>generatedBy = người dùng; lưu"]:::be
    D6 -- "true" --> P1["200 BillingGenerationResponse (dryRun = true)<br/>không ghi dữ liệu"]:::be
    P1 --> P2["Hiển thị bản xem trước: số khoản, số hộ, tổng tiền,<br/>theo từng khoản thu, các hộ bị bỏ qua"]:::fe
    P2 --> D8{"Người dùng<br/>xác nhận lập?"}
    D8 -- "Hủy" --> E(((" "))):::stop
    D8 -- "Xác nhận" --> P3["POST /billing-periods/{id}/generate"]:::fe
    P3 -. "chạy lại toàn bộ kiểm tra" .-> B0
    B5 --> G1["200 BillingGenerationResponse (dryRun = false)"]:::be
    G1 --> G2["Thông báo đã lập danh sách,<br/>GET /billing-periods/{id} để tải lại tổng hợp"]:::fe
    G2 --> E
    classDef start fill:#1f2937,stroke:#1f2937,color:#ffffff
    classDef stop fill:#ffffff,stroke:#1f2937,stroke-width:3px
    classDef user fill:#e8f0fe,stroke:#3b6fd4,color:#12284d
    classDef fe fill:#e7f6ee,stroke:#2f8f5b,color:#103b25
    classDef be fill:#fff6dd,stroke:#b7791f,color:#4a3204
    classDef err fill:#fdeceb,stroke:#c0392b,color:#6e1710
```

### 9.19 Đóng sổ và mở lại kỳ thu

*Mã nguồn:* PeriodDetailPage.jsx · BillingPeriodController.updateStatus() · BillingPeriodService.updateStatus() — chỉ vai trò BQT

Thao tác có tính idempotent: gửi lại trạng thái đang có sẽ trả 200 mà không thay đổi gì. Kỳ đã CLOSED thì không lập danh sách được nữa (PERIOD_CLOSED).

```mermaid
flowchart TD
    S((" ")):::start --> A1["BQT bấm Đóng sổ hoặc Mở lại<br/>và xác nhận"]:::user
    A1 --> A2["PATCH /billing-periods/{id}/status<br/>body: status = CLOSED hoặc OPEN"]:::fe
    A2 --> A3["Khóa dòng kỳ thu (FOR UPDATE)"]:::be
    A3 --> D1{"Tìm thấy<br/>kỳ thu?"}
    D1 -- "Không" --> X1("404 NOT_FOUND"):::err
    D1 -- "Có" --> D2{"Trạng thái yêu cầu trùng<br/>trạng thái hiện tại?"}
    D2 -- "Có" --> OK
    D2 -- "Không" --> D3{"Trạng thái<br/>yêu cầu?"}
    D3 -- "CLOSED" --> D4{"Kỳ đã lập<br/>danh sách?"}
    D4 -- "Chưa" --> X2("422 PERIOD_NOT_GENERATED"):::err
    D4 -- "Rồi" --> A4["status = CLOSED, closedAt = now,<br/>closedBy = BQT hiện tại"]:::be
    D3 -- "OPEN" --> A5["status = OPEN,<br/>closedAt = null, closedBy = null"]:::be
    A4 --> OK["200 BillingPeriodResponse"]:::be
    A5 --> OK
    OK --> A6["GET /billing-periods/{id},<br/>hiển thị trạng thái mới"]:::fe
    A6 --> E(((" "))):::stop
    classDef start fill:#1f2937,stroke:#1f2937,color:#ffffff
    classDef stop fill:#ffffff,stroke:#1f2937,stroke-width:3px
    classDef user fill:#e8f0fe,stroke:#3b6fd4,color:#12284d
    classDef fe fill:#e7f6ee,stroke:#2f8f5b,color:#103b25
    classDef be fill:#fff6dd,stroke:#b7791f,color:#4a3204
    classDef err fill:#fdeceb,stroke:#c0392b,color:#6e1710
```

### 9.20 Quản lý danh mục căn hộ (US-38)

*Mã nguồn:* ApartmentsPage.jsx · ApartmentForm.jsx · ApartmentController · ApartmentService — BQT ghi, BQT/ACCOUNTANT xem

Căn hộ là danh mục độc lập. Hộ gia đình chọn căn hộ từ danh mục này khi được tạo (xem 9.6), nên mỗi số căn hộ chỉ tồn tại một lần.

```mermaid
flowchart TD
    S((" ")):::start --> A1["BQT mở trang Căn hộ (/can-ho)"]:::user
    A1 --> A2["GET /apartments?keyword&page<br/>hiển thị danh sách"]:::fe
    A2 --> D0{"BQT muốn<br/>thêm hay sửa?"}
    D0 -- "Thêm" --> A3["Nhập số căn hộ, tầng, diện tích"]:::user
    D0 -- "Sửa" --> A3b["Chọn căn hộ, sửa thông tin"]:::user
    A3 --> A4["POST /apartments"]:::fe
    A3b --> A4b["PUT /apartments/{id}"]:::fe
    A4 --> D1{"Dữ liệu qua<br/>@Valid?"}
    A4b --> D1
    D1 -- "Không" --> X1("400 VALIDATION_ERROR"):::err
    D1 -- "Có" --> D2{"Số căn hộ đã tồn tại<br/>(trừ chính nó)?"}
    D2 -- "Có" --> X2("409 DUPLICATE apartmentNo<br/>Số căn hộ đã tồn tại"):::err
    D2 -- "Không" --> A5["Lưu Apartment"]:::be
    A5 --> A6["201/200 ApartmentResponse"]:::be
    A6 --> A7["Đóng form, tải lại danh sách"]:::fe
    A7 --> E(((" "))):::stop
    classDef start fill:#1f2937,stroke:#1f2937,color:#ffffff
    classDef stop fill:#ffffff,stroke:#1f2937,stroke-width:3px
    classDef user fill:#e8f0fe,stroke:#3b6fd4,color:#12284d
    classDef fe fill:#e7f6ee,stroke:#2f8f5b,color:#103b25
    classDef be fill:#fff6dd,stroke:#b7791f,color:#4a3204
    classDef err fill:#fdeceb,stroke:#c0392b,color:#6e1710
```

### 9.21 Thu tiền mặt và lập phiếu thu (US-15)

*Mã nguồn:* CashPaymentPage.jsx · PaymentController.payCash() · PaymentService.payCash() — ACCOUNTANT, BQT

Các khoản phải thu được khóa theo thứ tự id tăng dần (SELECT … FOR UPDATE) để hai người thu không thu trùng cùng một khoản. Mỗi khoản gửi kèm expectedVersion để phát hiện dữ liệu đã bị người khác thay đổi. Màn hình liệt kê mọi khoản còn nợ của hộ ở tất cả các kỳ, không chọn kỳ riêng.

```mermaid
flowchart TD
    S((" ")):::start --> A1["Kế toán / BQT chọn hộ (HouseholdPicker)"]:::user
    A1 --> A2["GET /households/{id}/debt-details<br/>hiển thị các khoản còn nợ (mọi kỳ)"]:::fe
    A2 --> A3["Chọn các khoản, nhập số tiền từng khoản,<br/>ngày thu, ghi chú"]:::user
    A3 --> A4["POST /payments/cash<br/>(householdId, paymentDate, note,<br/>items: receivableId, amount, expectedVersion)"]:::fe
    A4 --> D1{"Ngày thu ở tương lai<br/>hoặc trùng receivableId?"}
    D1 -- "Có" --> X1("400 VALIDATION_ERROR"):::err
    D1 -- "Không" --> D2{"Hộ tồn tại và ACTIVE?"}
    D2 -- "Không tồn tại" --> X2b("404 NOT_FOUND"):::err
    D2 -- "Không ACTIVE" --> X2("422 HOUSEHOLD_INACTIVE"):::err
    D2 -- "Có" --> A5["Khóa từng receivable theo id tăng dần<br/>(findByIdForUpdate)"]:::be
    A5 --> L1{"Với mỗi khoản:<br/>thuộc hộ, kỳ chưa CLOSED,<br/>version khớp, còn nợ?"}
    L1 -- "Không thuộc hộ / kỳ đã đóng" --> X3("400 VALIDATION_ERROR /<br/>422 PERIOD_CLOSED"):::err
    L1 -- "Version lệch" --> X4("409 VERSION_CONFLICT<br/>FE tải lại số liệu mới"):::err
    L1 -- "Đã thu đủ" --> X5("409 RECEIVABLE_ALREADY_PAID"):::err
    L1 -- "Hợp lệ" --> D3{"Số tiền (làm tròn) > 0?"}
    D3 -- "Không" --> X6b("400 VALIDATION_ERROR"):::err
    D3 -- "Có" --> D4{"Số tiền ≤ còn nợ?"}
    D4 -- "Không" --> X6("422 INVALID_PAYMENT_AMOUNT"):::err
    D4 -- "Có" --> A6["Cộng paidAmount, đặt trạng thái<br/>PAID hoặc PARTIALLY_PAID"]:::be
    A6 --> A7["Tạo PaymentReceipt (CASH)<br/>+ PaymentReceiptDetail cho từng khoản"]:::be
    A7 --> A8["201 CashPaymentResponse"]:::be
    A8 --> A9["Chuyển tới /phieu-thu/{id},<br/>cho phép in / xuất phiếu thu"]:::fe
    A9 --> E(((" "))):::stop
    classDef start fill:#1f2937,stroke:#1f2937,color:#ffffff
    classDef stop fill:#ffffff,stroke:#1f2937,stroke-width:3px
    classDef user fill:#e8f0fe,stroke:#3b6fd4,color:#12284d
    classDef fe fill:#e7f6ee,stroke:#2f8f5b,color:#103b25
    classDef be fill:#fff6dd,stroke:#b7791f,color:#4a3204
    classDef err fill:#fdeceb,stroke:#c0392b,color:#6e1710
```

### 9.22 Theo dõi công nợ theo kỳ thu (US-16)

*Mã nguồn:* DebtTrackingPage.jsx · DebtTrackingController · DebtTrackingService — ACCOUNTANT, BQT

```mermaid
flowchart TD
    S((" ")):::start --> A1["Người dùng mở /cong-no, chọn kỳ thu"]:::user
    A1 --> A2["GET /billing-periods/{id}/debt-summary<br/>và /household-debts?status&keyword&page"]:::fe
    A2 --> D1{"Kỳ đã lập danh sách<br/>phải thu?"}
    D1 -- "Chưa" --> X1("422 PERIOD_NOT_GENERATED<br/>FE gợi ý lập danh sách trước"):::err
    D1 -- "Rồi" --> A3["Tổng hợp theo hộ: phải thu, đã thu,<br/>còn nợ, trạng thái (đủ / một phần / chưa / quá hạn)"]:::be
    A3 --> A4["Hiển thị thẻ tổng quan + bảng công nợ,<br/>lọc theo trạng thái, tìm theo mã hộ / căn hộ"]:::fe
    A4 --> D2{"Xem chi tiết<br/>một hộ?"}
    D2 -- "Có" --> A5["GET /households/{id}/debt-details?billingPeriodId&status<br/>các khoản phải thu của hộ (đã thu, còn nợ, quá hạn)"]:::fe
    D2 -- "Không" --> E
    A5 --> D3{"Thu tiền ngay?"}
    D3 -- "Có" --> A6["Chuyển sang luồng thu tiền mặt (9.21)"]:::fe
    D3 -- "Không" --> E(((" "))):::stop
    A6 --> E
    classDef start fill:#1f2937,stroke:#1f2937,color:#ffffff
    classDef stop fill:#ffffff,stroke:#1f2937,stroke-width:3px
    classDef user fill:#e8f0fe,stroke:#3b6fd4,color:#12284d
    classDef fe fill:#e7f6ee,stroke:#2f8f5b,color:#103b25
    classDef be fill:#fff6dd,stroke:#b7791f,color:#4a3204
    classDef err fill:#fdeceb,stroke:#c0392b,color:#6e1710
```

### 9.23 Cư dân xem công nợ và lịch sử thanh toán (US-17)

*Mã nguồn:* MyFinancePage.jsx · MeController (/me/receivables, /me/receivables/summary, /me/payments) · MeFinanceService (resolveLinkedHousehold) — RESIDENT

Hộ luôn được xác định từ tài khoản đăng nhập (residentId → household), không nhận householdId từ client.

```mermaid
flowchart TD
    S((" ")):::start --> A1["Cư dân mở /cong-no-cua-toi"]:::user
    A1 --> A2["GET /me/receivables/summary,<br/>/me/receivables?billingPeriodId&status, /me/payments?year"]:::fe
    A2 --> D1{"Tài khoản có residentId trỏ tới<br/>nhân khẩu chưa xóa và thuộc một hộ?"}
    D1 -- "Không" --> X1("422 RESIDENT_LINK_REQUIRED"):::err
    D1 -- "Có" --> A3["Đọc các khoản phải thu và phiếu thu<br/>chỉ của hộ đó"]:::be
    A3 --> A4["Hiển thị tổng còn nợ, danh sách khoản theo kỳ,<br/>lịch sử phiếu thu"]:::fe
    A4 --> D2{"Mở một phiếu thu?"}
    D2 -- "Có" --> A5["GET /me/payments/{id}"]:::fe
    A5 --> D3{"Phiếu tồn tại và<br/>thuộc hộ mình?"}
    D3 -- "Không tồn tại" --> X2("404 NOT_FOUND"):::err
    D3 -- "Thuộc hộ khác" --> X3("403 FORBIDDEN"):::err
    D3 -- "Có" --> A6["Hiển thị chi tiết phiếu thu"]:::fe
    D2 -- "Không" --> E(((" "))):::stop
    A6 --> E
    classDef start fill:#1f2937,stroke:#1f2937,color:#ffffff
    classDef stop fill:#ffffff,stroke:#1f2937,stroke-width:3px
    classDef user fill:#e8f0fe,stroke:#3b6fd4,color:#12284d
    classDef fe fill:#e7f6ee,stroke:#2f8f5b,color:#103b25
    classDef be fill:#fff6dd,stroke:#b7791f,color:#4a3204
    classDef err fill:#fdeceb,stroke:#c0392b,color:#6e1710
```

### 9.24 Cấu hình tài khoản nhận tiền và xem thông tin chuyển khoản / QR (US-21)

*Mã nguồn:* BankConfigPage.jsx · PaymentInfoPage.jsx · PaymentConfigController · MePaymentController · PaymentInfoService

Hệ thống chỉ hiển thị thông tin để cư dân tự chuyển khoản. Việc xác nhận một giao dịch chuyển khoản (US-22) chưa được làm, kế toán vẫn ghi nhận bằng phiếu thu.

```mermaid
flowchart TD
    S((" ")):::start --> D0{"Ai thao tác?"}
    D0 -- "BQT" --> B1["Mở /tai-khoan-ngan-hang, GET cấu hình hiện tại"]:::fe
    B1 --> B2["Nhập ngân hàng, số TK, chủ TK,<br/>link ảnh QR, mẫu cú pháp chuyển khoản"]:::user
    B2 --> B3["PUT /payment-settings/bank-transfer"]:::fe
    B3 --> DB1{"Hợp lệ?"}
    DB1 -- "Không" --> XB("400 VALIDATION_ERROR"):::err
    DB1 -- "Có" --> B4["Lưu BankPaymentConfig đang active"]:::be
    B4 --> E(((" "))):::stop
    D0 -- "Cư dân" --> C1["Mở /chuyen-khoan,<br/>GET /me/payment-info?billingPeriodId"]:::fe
    C1 --> DC1{"Có householdId khác<br/>hộ của mình?"}
    DC1 -- "Có" --> XC1("403 FORBIDDEN"):::err
    DC1 -- "Không" --> C2["Xác định kỳ thu và số còn nợ của hộ"]:::be
    C2 --> DC2{"Còn nợ?"}
    DC2 -- "Không" --> C3["Trả allPaid = true<br/>FE báo đã thanh toán đủ"]:::fe
    DC2 -- "Có" --> DC3{"Đã có cấu hình<br/>tài khoản active?"}
    DC3 -- "Không" --> XC2("404 Ban quản trị chưa cấu hình tài khoản"):::err
    DC3 -- "Có" --> C4["Trả số tiền, ngân hàng, số TK, QR<br/>và nội dung chuyển khoản sinh từ mẫu"]:::be
    C4 --> C5["Hiển thị QR, nút sao chép nội dung"]:::fe
    C3 --> E
    C5 --> E
    classDef start fill:#1f2937,stroke:#1f2937,color:#ffffff
    classDef stop fill:#ffffff,stroke:#1f2937,stroke-width:3px
    classDef user fill:#e8f0fe,stroke:#3b6fd4,color:#12284d
    classDef fe fill:#e7f6ee,stroke:#2f8f5b,color:#103b25
    classDef be fill:#fff6dd,stroke:#b7791f,color:#4a3204
    classDef err fill:#fdeceb,stroke:#c0392b,color:#6e1710
```

### 9.25 Đợt vận động và ghi nhận đóng góp (US-18)

*Mã nguồn:* DonationCampaignsPage.jsx · DonationCampaignDetailPage.jsx · DonationForm.jsx · DonationCampaignController · DonationCampaignService — BQT, ACCOUNTANT

```mermaid
flowchart TD
    S((" ")):::start --> A1["BQT tạo đợt vận động: mã, tên, mô tả,<br/>ngày bắt đầu / kết thúc, mục tiêu"]:::user
    A1 --> A2["POST /donation-campaigns"]:::fe
    A2 --> D1{"Mã đợt đã tồn tại?"}
    D1 -- "Có" --> X1("409 DUPLICATE code"):::err
    D1 -- "Không" --> A3["Lưu DonationCampaign (OPEN)"]:::be
    A3 --> A4["Mở chi tiết đợt, bấm Ghi nhận đóng góp"]:::user
    A4 --> A5["Chọn hộ (tùy chọn), nhân khẩu (tùy chọn),<br/>nhập tên người góp, số tiền, ngày"]:::user
    A5 --> A6["POST /donation-campaigns/{id}/donations"]:::fe
    A6 --> D2{"Ngày đóng góp<br/>ở tương lai?"}
    D2 -- "Có" --> X2("400 VALIDATION_ERROR"):::err
    D2 -- "Không" --> D3{"Đợt CLOSED hoặc<br/>đã quá ngày kết thúc?"}
    D3 -- "Có" --> X3("422 CAMPAIGN_CLOSED"):::err
    D3 -- "Không" --> D4{"Nhân khẩu thuộc<br/>hộ đã chọn?"}
    D4 -- "Không" --> X4("400 Nhân khẩu không thuộc hộ"):::err
    D4 -- "Có / không chọn" --> D5{"Số tiền > 0?"}
    D5 -- "Không" --> X5("400 Số tiền phải lớn hơn 0"):::err
    D5 -- "Có" --> A7["Lưu DonationRecord, recordedBy = người dùng"]:::be
    A7 --> A8["Cập nhật tổng tiền và danh sách đóng góp"]:::fe
    A8 --> E(((" "))):::stop
    classDef start fill:#1f2937,stroke:#1f2937,color:#ffffff
    classDef stop fill:#ffffff,stroke:#1f2937,stroke-width:3px
    classDef user fill:#e8f0fe,stroke:#3b6fd4,color:#12284d
    classDef fe fill:#e7f6ee,stroke:#2f8f5b,color:#103b25
    classDef be fill:#fff6dd,stroke:#b7791f,color:#4a3204
    classDef err fill:#fdeceb,stroke:#c0392b,color:#6e1710
```

### 9.26 Thống kê đóng góp và lập biên bản bàn giao (US-36)

*Mã nguồn:* DonationStatisticsPage.jsx · DonationStatisticsController · DonationHandoverController · DonationHandoverService

```mermaid
flowchart TD
    S((" ")):::start --> A1["Mở /van-dong/{id}/thong-ke"]:::user
    A1 --> A2["GET /donation-campaigns/{id}/statistics?topLimit"]:::fe
    A2 --> A3["Tổng tiền, số lượt, số hộ, top người góp,<br/>phân bố theo tầng và theo ngày,<br/>đã bàn giao, còn có thể bàn giao"]:::be
    A3 --> D0{"Thao tác tiếp?"}
    D0 -- "Xuất thống kê / bản nháp" --> A4["GET .../statistics/export (xlsx / pdf) hoặc<br/>.../handover-draft/export (pdf / docx)"]:::fe
    A4 --> E(((" "))):::stop
    D0 -- "Lập biên bản" --> A5["Nhập ngày giao, số tiền, địa điểm,<br/>đại diện bên giao / bên nhận, người chứng kiến"]:::user
    A5 --> A6["POST /donation-campaigns/{id}/handovers"]:::fe
    A6 --> A6b["Khóa dòng đợt vận động (FOR UPDATE)"]:::be
    A6b --> D2{"Đợt có đóng góp?"}
    D2 -- "Không" --> X2("422 NO_DONATIONS"):::err
    D2 -- "Có" --> D1{"Đợt đã kết thúc<br/>(CLOSED hoặc quá endDate)?"}
    D1 -- "Chưa" --> X1("422 CAMPAIGN_NOT_ENDED<br/>chỉ xuất được bản nháp"):::err
    D1 -- "Rồi" --> D3{"Ngày giao không ở tương lai,<br/>không trước ngày bắt đầu,<br/>số tiền > 0?"}
    D3 -- "Không" --> X3("400 VALIDATION_ERROR"):::err
    D3 -- "Có" --> D5{"Số tiền ≤ số còn lại chưa bàn giao<br/>(tổng đã nhận − các biên bản ACTIVE)?"}
    D5 -- "Không" --> X5("422 HANDOVER_AMOUNT_EXCEEDED"):::err
    D5 -- "Có" --> A7["Lưu biên bản ACTIVE, sinh mã BBGN-yyyyMM-xxxx"]:::be
    A7 --> A8["GET /donation-handovers/{id}/export?format=pdf|docx<br/>tải biên bản"]:::fe
    A8 --> D4{"Cần hủy biên bản?"}
    D4 -- "Có" --> A9["PATCH /donation-handovers/{id}/cancel<br/>(chỉ khi đang ACTIVE)"]:::fe
    D4 -- "Không" --> E
    A9 --> E
    classDef start fill:#1f2937,stroke:#1f2937,color:#ffffff
    classDef stop fill:#ffffff,stroke:#1f2937,stroke-width:3px
    classDef user fill:#e8f0fe,stroke:#3b6fd4,color:#12284d
    classDef fe fill:#e7f6ee,stroke:#2f8f5b,color:#103b25
    classDef be fill:#fff6dd,stroke:#b7791f,color:#4a3204
    classDef err fill:#fdeceb,stroke:#c0392b,color:#6e1710
```

### 9.27 Cấu hình đơn giá và nhập khoản thu hộ điện, nước, internet (US-29)

*Mã nguồn:* UtilityChargesPage.jsx · UtilityRateController · UtilityChargeController · UtilityChargeService · UtilityImportService — ACCOUNTANT, BQT (chỉ BQT cấu hình đơn giá)

Nhập tay (PUT, cả lô một transaction) và nhập Excel (POST .../import) xử lý lỗi khác nhau: nhập tay gặp lỗi ở bất kỳ dòng nào thì cả lô thất bại; nhập Excel ghi lỗi theo từng dòng, các dòng hợp lệ vẫn được lưu.

```mermaid
flowchart TD
    S((" ")):::start --> A0["BQT cấu hình đơn giá: PUT /utility-rates/{serviceType}<br/>(cách nhập, đơn giá hoặc bậc thang)"]:::user
    A0 --> A1["Kế toán / BQT chọn kỳ thu và loại dịch vụ"]:::user
    A1 --> D2{"Cách nhập?"}
    D2 -- "Nhập tay" --> B1["Nhập chỉ số / số lượng / số tiền từng hộ<br/>PUT .../utility-charges (tối đa 500 hộ, kèm expectedVersion)"]:::fe
    D2 -- "Excel" --> C1["Tải file mẫu GET .../import-template?serviceType"]:::fe
    C1 --> C2["Điền file, POST .../import?serviceType&dryRun"]:::fe
    B1 --> D1{"Kỳ đang OPEN và<br/>đơn giá đã cấu hình, active?"}
    C2 --> D1
    D1 -- "Kỳ đã đóng / chưa mở" --> X1("422 PERIOD_CLOSED / PERIOD_NOT_OPEN"):::err
    D1 -- "Chưa có đơn giá" --> X1b("422 UTILITY_RATE_NOT_CONFIGURED"):::err
    D1 -- "Có, nhập tay" --> B2{"Mỗi dòng: dữ liệu hợp lệ, hộ ACTIVE,<br/>version khớp, khoản chưa được thu tiền?"}
    D1 -- "Có, Excel" --> DC{"File .xlsx ≤ 5 MB,<br/>đủ cột bắt buộc?"}
    DC -- "Không" --> X2("400 VALIDATION_ERROR (lỗi file)"):::err
    DC -- "Có" --> C3["Từng dòng: mã hộ tồn tại, không trùng trong file,<br/>hộ ACTIVE, chỉ số mới ≥ chỉ số cũ, số không âm<br/>(không kiểm tra version)"]:::be
    C3 --> DC2{"dryRun?"}
    DC2 -- "Có" --> C4["200: tổng dòng, dòng hợp lệ, lỗi theo dòng<br/>(không ghi DB, chưa phát hiện khoản đã thu)"]:::be
    C4 --> C5["Người dùng sửa file rồi nhập thật"]:::user
    C5 --> C2
    DC2 -- "Không" --> C6["Lưu các dòng hợp lệ (UtilityCharge + Receivable);<br/>dòng lỗi hoặc khoản đã thu tiền được ghi vào danh sách lỗi"]:::be
    C6 --> C7["200: tổng dòng, thành công, lỗi theo dòng"]:::be
    C7 --> B4
    B2 -- "Dữ liệu sai" --> X2b("400 VALIDATION_ERROR (lỗi theo items[i])"):::err
    B2 -- "Hộ không hoạt động" --> X3("422 HOUSEHOLD_INACTIVE"):::err
    B2 -- "Version lệch" --> X4("409 VERSION_CONFLICT"):::err
    B2 -- "Đã thu tiền, số tiền đổi" --> X5("409 UTILITY_CHARGE_LOCKED"):::err
    B2 -- "Hợp lệ" --> B3["Tính tiền theo đơn giá / bậc thang,<br/>lưu UtilityCharge + Receivable liên kết (cả lô)"]:::be
    B3 --> B4["Cập nhật bảng và GET .../summary"]:::fe
    B4 --> E(((" "))):::stop
    classDef start fill:#1f2937,stroke:#1f2937,color:#ffffff
    classDef stop fill:#ffffff,stroke:#1f2937,stroke-width:3px
    classDef user fill:#e8f0fe,stroke:#3b6fd4,color:#12284d
    classDef fe fill:#e7f6ee,stroke:#2f8f5b,color:#103b25
    classDef be fill:#fff6dd,stroke:#b7791f,color:#4a3204
    classDef err fill:#fdeceb,stroke:#c0392b,color:#6e1710
```

### 9.28 Gửi thông báo thu phí cho một kỳ (US-24)

*Mã nguồn:* PeriodNotifications.jsx · BillingNotificationController.sendFeeNotices() · NotificationService (dispatch, attemptDelivery) · NotificationChannel (InAppNotificationChannel)

Thông báo được ghi vào hệ thống qua kênh trong ứng dụng (InAppNotificationChannel). Một hộ được coi là không liên lạc được khi không có tài khoản cư dân đang hoạt động và chủ hộ không có số điện thoại. Đối tượng nhận là các hộ ACTIVE có tổng phải thu bắt buộc của kỳ > 0 (kể cả hộ đã nộp đủ).

```mermaid
flowchart TD
    S((" ")):::start --> A1["Kế toán / BQT mở kỳ thu, bấm Gửi thông báo thu phí"]:::user
    A1 --> A2["POST /billing-periods/{id}/notifications/fee-notices"]:::fe
    A2 --> A3["Khóa kỳ thu (FOR UPDATE)"]:::be
    A3 --> D1{"Kỳ đã lập danh sách phải thu?"}
    D1 -- "Chưa" --> X1("422 PERIOD_NOT_GENERATED"):::err
    D1 -- "Rồi" --> D2{"Đã có đợt FEE_NOTICE<br/>cho kỳ này?"}
    D2 -- "Có" --> X2("409 ALREADY_NOTIFIED"):::err
    D2 -- "Chưa" --> A4["Chọn các hộ ACTIVE có tổng phải thu<br/>bắt buộc của kỳ > 0 (HouseholdDueService)"]:::be
    A4 --> D3{"Có hộ nào?"}
    D3 -- "Không" --> X3("422 NO_TARGET_HOUSEHOLDS"):::err
    D3 -- "Có" --> A5["Tạo NotificationBatch,<br/>dựng HouseholdNotification cho từng hộ"]:::be
    A5 --> L1{"Với mỗi hộ:<br/>có kênh liên lạc?"}
    L1 -- "Không" --> A6["deliveryStatus = SKIPPED"]:::be
    L1 -- "Có, kênh ném lỗi" --> A7["deliveryStatus = FAILED"]:::be
    L1 -- "Có, gửi được" --> A8["deliveryStatus = SENT, sentAt"]:::be
    A6 --> A9
    A7 --> A9
    A8 --> A9["Lưu household_notification;<br/>batch = COMPLETED / PARTIAL_FAILURE / FAILED"]:::be
    A9 --> A10["Hiển thị số đã gửi, lỗi, bỏ qua"]:::fe
    A10 --> E(((" "))):::stop
    classDef start fill:#1f2937,stroke:#1f2937,color:#ffffff
    classDef stop fill:#ffffff,stroke:#1f2937,stroke-width:3px
    classDef user fill:#e8f0fe,stroke:#3b6fd4,color:#12284d
    classDef fe fill:#e7f6ee,stroke:#2f8f5b,color:#103b25
    classDef be fill:#fff6dd,stroke:#b7791f,color:#4a3204
    classDef err fill:#fdeceb,stroke:#c0392b,color:#6e1710
```

### 9.29 Nhắc nợ và gửi lại thông báo lỗi (US-25)

*Mã nguồn:* PeriodNotifications.jsx · NotificationBatchDetailPage.jsx · BillingNotificationController.sendDebtReminders() · NotificationController.retry()

```mermaid
flowchart TD
    S((" ")):::start --> A1["Chọn kỳ thu, bấm Nhắc nợ<br/>(mặc định chỉ hộ quá hạn)"]:::user
    A1 --> A2["POST .../notifications/debt-reminders<br/>{overdueOnly}"]:::fe
    A2 --> D1{"Kỳ đã lập danh sách?"}
    D1 -- "Chưa" --> X1("422 PERIOD_NOT_GENERATED"):::err
    D1 -- "Rồi" --> A3["Lọc hộ còn nợ (quá hạn nếu overdueOnly)"]:::be
    A3 --> D2{"Có hộ nào?"}
    D2 -- "Không" --> X2("422 NO_OVERDUE_HOUSEHOLDS"):::err
    D2 -- "Có" --> A4["Tạo batch DEBT_REMINDER, gửi từng hộ<br/>(như 9.28: SENT / FAILED / SKIPPED)"]:::be
    A4 --> A5["Hiển thị kết quả; người dùng mở /thong-bao-da-gui/{batchId}<br/>để xem danh sách hộ nhận"]:::fe
    A5 --> D3{"Có delivery FAILED?"}
    D3 -- "Không" --> E(((" "))):::stop
    D3 -- "Có" --> A6["Bấm Gửi lại: POST /notifications/batches/{id}/retry"]:::user
    A6 --> D4{"Còn delivery FAILED?"}
    D4 -- "Không" --> X3("422 NO_TARGET_HOUSEHOLDS"):::err
    D4 -- "Có" --> A7["Gửi lại các delivery FAILED,<br/>cập nhật trạng thái batch"]:::be
    A7 --> A5
    classDef start fill:#1f2937,stroke:#1f2937,color:#ffffff
    classDef stop fill:#ffffff,stroke:#1f2937,stroke-width:3px
    classDef user fill:#e8f0fe,stroke:#3b6fd4,color:#12284d
    classDef fe fill:#e7f6ee,stroke:#2f8f5b,color:#103b25
    classDef be fill:#fff6dd,stroke:#b7791f,color:#4a3204
    classDef err fill:#fdeceb,stroke:#c0392b,color:#6e1710
```

### 9.30 Gửi thông báo chung (US-26)

*Mã nguồn:* NotificationsPage.jsx · BroadcastForm.jsx · NotificationController.broadcast() — BQT

```mermaid
flowchart TD
    S((" ")):::start --> A1["BQT soạn tiêu đề, nội dung, loại thông báo<br/>và chọn đối tượng nhận"]:::user
    A1 --> D0{"Đối tượng?"}
    D0 -- "Một hộ" --> T1["SINGLE_HOUSEHOLD + householdId"]:::fe
    D0 -- "Nhóm hộ" --> T2["HOUSEHOLD_GROUP + danh sách id"]:::fe
    D0 -- "Theo tầng" --> T3["BY_FLOOR + floors"]:::fe
    D0 -- "Toàn bộ" --> T4["ALL_HOUSEHOLDS"]:::fe
    T1 --> A2
    T2 --> A2
    T3 --> A2
    T4 --> A2["POST /notifications/broadcast"]:::fe
    A2 --> D1{"Loại hợp lệ (không phải FEE_NOTICE /<br/>DEBT_REMINDER), đủ tham số đối tượng?"}
    D1 -- "Không" --> X1("400 VALIDATION_ERROR"):::err
    D1 -- "Có" --> DT{"Chọn theo hộ<br/>(SINGLE / GROUP)?"}
    DT -- "Có" --> D2{"Mọi householdId<br/>đều tồn tại?"}
    D2 -- "Không" --> X2("400 VALIDATION_ERROR<br/>Không tìm thấy hộ gia đình có ID"):::err
    D2 -- "Có" --> D2b{"SINGLE_HOUSEHOLD mà<br/>hộ không ACTIVE?"}
    D2b -- "Có" --> X2b("422 HOUSEHOLD_INACTIVE"):::err
    D2b -- "Không" --> A2c["Giữ các hộ ACTIVE<br/>(nhóm hộ bỏ qua hộ ngừng hoạt động)"]:::be
    DT -- "Không (BY_FLOOR / ALL)" --> A2d["Lấy các hộ ACTIVE theo tầng / toàn bộ"]:::be
    A2c --> D3{"Có hộ nhận nào?"}
    A2d --> D3
    D3 -- "Không" --> X3("422 NO_TARGET_HOUSEHOLDS"):::err
    D3 -- "Có" --> A3["Độ ưu tiên: GENERAL dùng mức đã chọn (mặc định NORMAL),<br/>loại khác luôn IMPORTANT"]:::be
    A3 --> A4["Tạo NotificationBatch (targetType theo yêu cầu)<br/>và gửi từng hộ"]:::be
    A4 --> A5["201: đóng form, hiển thị kết quả gửi<br/>và tải lại danh sách đợt gửi"]:::fe
    A5 --> E(((" "))):::stop
    classDef start fill:#1f2937,stroke:#1f2937,color:#ffffff
    classDef stop fill:#ffffff,stroke:#1f2937,stroke-width:3px
    classDef user fill:#e8f0fe,stroke:#3b6fd4,color:#12284d
    classDef fe fill:#e7f6ee,stroke:#2f8f5b,color:#103b25
    classDef be fill:#fff6dd,stroke:#b7791f,color:#4a3204
    classDef err fill:#fdeceb,stroke:#c0392b,color:#6e1710
```

### 9.31 Cư dân xem thông báo (US-27)

*Mã nguồn:* MyNotificationsPage.jsx · MeNotificationController · ResidentNotificationService — RESIDENT

```mermaid
flowchart TD
    S((" ")):::start --> A1["Cư dân mở /thong-bao"]:::user
    A1 --> A2["GET /me/notifications?importantOnly&type&unreadOnly&page"]:::fe
    A2 --> A3["Chỉ lấy thông báo SENT của hộ mình,<br/>sắp xếp mới nhất trước (PageResponse)"]:::be
    A3 --> A4["Hiển thị danh sách, đánh dấu quan trọng / chưa đọc"]:::fe
    A4 --> D1{"Thao tác?"}
    D1 -- "Mở một thông báo" --> A5["GET /me/notifications/{id}"]:::fe
    A5 --> D2{"Thông báo tồn tại, đã SENT<br/>và thuộc hộ mình?"}
    D2 -- "Không tồn tại / chưa SENT" --> X1("404 NOT_FOUND"):::err
    D2 -- "Thuộc hộ khác" --> X2("403 FORBIDDEN"):::err
    D2 -- "Có" --> A6["PATCH /me/notifications/{id}/read<br/>ghi readAt"]:::be
    D1 -- "Đánh dấu tất cả" --> A7["PATCH /me/notifications/read-all"]:::be
    A6 --> E(((" "))):::stop
    A7 --> E
    classDef start fill:#1f2937,stroke:#1f2937,color:#ffffff
    classDef stop fill:#ffffff,stroke:#1f2937,stroke-width:3px
    classDef user fill:#e8f0fe,stroke:#3b6fd4,color:#12284d
    classDef fe fill:#e7f6ee,stroke:#2f8f5b,color:#103b25
    classDef be fill:#fff6dd,stroke:#b7791f,color:#4a3204
    classDef err fill:#fdeceb,stroke:#c0392b,color:#6e1710
```

### 9.32 Cư dân gửi góp ý / phản ánh (US-33)

*Mã nguồn:* FeedbackPage.jsx · MeFeedbackController · FeedbackService.create() · CurrentHouseholdResolver — RESIDENT

Service có hỗ trợ người gửi là BQT/ACCOUNTANT nhưng SecurityConfig chỉ mở /me/feedbacks cho RESIDENT, nên hiện chỉ cư dân gửi được.

```mermaid
flowchart TD
    S((" ")):::start --> A1["Cư dân chọn loại (phản ánh, đề xuất,<br/>đánh giá dịch vụ...), nhập tiêu đề, nội dung"]:::user
    A1 --> A2["POST /me/feedbacks"]:::fe
    A2 --> D1{"Dữ liệu hợp lệ? (SERVICE_RATING<br/>phải có điểm 1-5)"}
    D1 -- "Không" --> X1("400 VALIDATION_ERROR"):::err
    D1 -- "Có" --> DL{"Tài khoản cư dân liên kết<br/>nhân khẩu thuộc một hộ?"}
    DL -- "Không" --> XL("422 RESIDENT_LINK_REQUIRED"):::err
    DL -- "Có" --> D2{"Đã gửi 10 góp ý<br/>trong hôm nay?"}
    D2 -- "Có" --> X2("429 FEEDBACK_LIMIT_EXCEEDED"):::err
    D2 -- "Chưa" --> A3["Lưu Feedback status = NEW<br/>gắn hộ và người gửi"]:::be
    A3 --> A4["Hiển thị trong danh sách góp ý của tôi"]:::fe
    A4 --> A5["Theo dõi: GET /me/feedbacks, /me/feedbacks/{id}<br/>xem trạng thái và phản hồi công khai"]:::fe
    A5 --> E(((" "))):::stop
    classDef start fill:#1f2937,stroke:#1f2937,color:#ffffff
    classDef stop fill:#ffffff,stroke:#1f2937,stroke-width:3px
    classDef user fill:#e8f0fe,stroke:#3b6fd4,color:#12284d
    classDef fe fill:#e7f6ee,stroke:#2f8f5b,color:#103b25
    classDef be fill:#fff6dd,stroke:#b7791f,color:#4a3204
    classDef err fill:#fdeceb,stroke:#c0392b,color:#6e1710
```

### 9.33 Ban quản trị xử lý góp ý

*Mã nguồn:* FeedbackDetailPage.jsx · FeedbackController · FeedbackService.respond() / updateStatus() — chỉ BQT

```mermaid
flowchart TD
    S((" ")):::start --> A1["Mở /quan-ly-gop-y, lọc theo trạng thái,<br/>loại, thời gian (từ ngày ≤ đến ngày)"]:::user
    A1 --> A2["Mở chi tiết GET /feedbacks/{id}"]:::fe
    A2 --> D0{"Thao tác?"}
    D0 -- "Phản hồi" --> B1["Nhập nội dung, chọn công khai / nội bộ,<br/>có thể kèm trạng thái mới<br/>POST /feedbacks/{id}/responses"]:::fe
    B1 --> B0["Khóa dòng góp ý (SELECT … FOR UPDATE)"]:::be
    B0 --> BD{"Có trạng thái mới?"}
    BD -- "Có" --> BT{"Chuyển trạng thái hợp lệ?"}
    BT -- "Không" --> X3("422 INVALID_STATUS_TRANSITION"):::err
    BT -- "Có" --> B2["Lưu FeedbackResponse"]:::be
    BD -- "Không" --> B2
    B2 --> BN{"Ghi chú nội bộ và<br/>không đổi trạng thái?"}
    BN -- "Có" --> E(((" "))):::stop
    BN -- "Không" --> N1["Thông báo cho hộ của người gửi<br/>(bỏ qua nếu góp ý không gắn với hộ)"]:::be
    D0 -- "Đổi trạng thái" --> C1["PATCH /feedbacks/{id}/status"]:::fe
    C1 --> C0["Khóa dòng góp ý (SELECT … FOR UPDATE)"]:::be
    C0 --> DR{"REJECTED mà<br/>thiếu lý do?"}
    DR -- "Có" --> X2("400 Vui lòng nhập lý do từ chối"):::err
    DR -- "Không" --> DC{"Chuyển trạng thái hợp lệ?<br/>NEW → IN_PROGRESS / RESOLVED / REJECTED<br/>IN_PROGRESS → RESOLVED / REJECTED<br/>RESOLVED / REJECTED → IN_PROGRESS"}
    DC -- "Không" --> X1("422 INVALID_STATUS_TRANSITION"):::err
    DC -- "Có" --> C2["Cập nhật trạng thái; nếu có lý do thì<br/>lưu thành phản hồi công khai"]:::be
    C2 --> N1
    N1 --> E
    classDef start fill:#1f2937,stroke:#1f2937,color:#ffffff
    classDef stop fill:#ffffff,stroke:#1f2937,stroke-width:3px
    classDef user fill:#e8f0fe,stroke:#3b6fd4,color:#12284d
    classDef fe fill:#e7f6ee,stroke:#2f8f5b,color:#103b25
    classDef be fill:#fff6dd,stroke:#b7791f,color:#4a3204
    classDef err fill:#fdeceb,stroke:#c0392b,color:#6e1710
```

### 9.34 Tổng quan và báo cáo thu phí (US-34, US-35)

*Mã nguồn:* FeeDashboardPage.jsx · FeeReportPage.jsx · DashboardController · FeeReportController · FeeStatisticsService · FeeReportService

```mermaid
flowchart TD
    S((" ")):::start --> D0{"Màn hình?"}
    D0 -- "Tổng quan" --> A1["GET /dashboard/fee-overview, /fee-statistics,<br/>/top-debtors theo kỳ"]:::fe
    A1 --> A2["Tổng phải thu, đã thu, tỉ lệ, số hộ nợ,<br/>biểu đồ theo kỳ / khoản thu"]:::be
    A2 --> E(((" "))):::stop
    D0 -- "Báo cáo" --> B1["Chọn loại: FEE_SUMMARY, HOUSEHOLD_DETAIL,<br/>RECEIPT_LIST, DEBT_LIST và bộ lọc"]:::user
    B1 --> B2["GET /reports/fee-collection"]:::fe
    B2 --> DB{"Bộ lọc hợp lệ?"}
    DB -- "Không" --> X1("400 VALIDATION_ERROR"):::err
    DB -- "Có" --> B3["Xem trước bảng báo cáo"]:::fe
    B3 --> DX{"Xuất file?"}
    DX -- "Không" --> E
    DX -- "Có" --> B4["GET /reports/fee-collection/export?format=xlsx|pdf"]:::fe
    B4 --> B5["Sinh file (Apache POI / OpenPDF),<br/>ghi report_access_log"]:::be
    B5 --> B6["Trình duyệt tải file"]:::fe
    B6 --> E
    classDef start fill:#1f2937,stroke:#1f2937,color:#ffffff
    classDef stop fill:#ffffff,stroke:#1f2937,stroke-width:3px
    classDef user fill:#e8f0fe,stroke:#3b6fd4,color:#12284d
    classDef fe fill:#e7f6ee,stroke:#2f8f5b,color:#103b25
    classDef be fill:#fff6dd,stroke:#b7791f,color:#4a3204
    classDef err fill:#fdeceb,stroke:#c0392b,color:#6e1710
```

### 9.35 Cơ quan chức năng tra cứu xác thực cư trú (US-07)

*Mã nguồn:* AuthorityLookupPage.jsx · AuthorityHouseholdPage.jsx · AuthorityResidentPage.jsx · AuthorityController · AuthorityService · ReportAccessLogService — AUTHORITY

Mỗi lượt tra cứu hoặc xem chi tiết thành công đều ghi một dòng report_access_log (US-07 AC4) trước khi trả dữ liệu, kể cả khi tra cứu không có kết quả; ghi nhật ký lỗi thì yêu cầu thất bại.

```mermaid
flowchart TD
    S((" ")):::start --> A1["Cán bộ chọn kiểu tra cứu: CCCD, mã hộ,<br/>số căn hộ, họ tên; nhập từ khóa"]:::user
    A1 --> A2["GET /authority/residence/verify?keyword&searchType"]:::fe
    A2 --> D1{"Từ khóa 2-100 ký tự?"}
    D1 -- "Không" --> X1("400 VALIDATION_ERROR"):::err
    D1 -- "Có" --> A3["Tìm hộ / nhân khẩu khớp,<br/>trả thông tin tối thiểu và trạng thái cư trú"]:::be
    A3 --> L1["Ghi report_access_log VIEW: AUTHORITY_RESIDENCE_VERIFY<br/>(người xem, thời điểm, từ khóa, kiểu tra cứu, số kết quả)"]:::be
    L1 --> D2{"Có kết quả?"}
    D2 -- "Không" --> A4["Hiển thị Không tìm thấy thông tin cư trú"]:::fe
    D2 -- "Có" --> A5["Chọn kết quả: GET /authority/households/{id}<br/>hoặc /authority/residents/{id}"]:::fe
    A5 --> D3{"Hộ / nhân khẩu tồn tại?"}
    D3 -- "Không" --> X2("404 NOT_FOUND"):::err
    D3 -- "Có" --> L2["Ghi report_access_log VIEW: AUTHORITY_HOUSEHOLD_DETAIL<br/>hoặc AUTHORITY_RESIDENT_DETAIL (id đã xem)"]:::be
    L2 --> A6["Hiển thị chi tiết cư trú (chỉ đọc)"]:::fe
    A4 --> E(((" "))):::stop
    A6 --> E
    classDef start fill:#1f2937,stroke:#1f2937,color:#ffffff
    classDef stop fill:#ffffff,stroke:#1f2937,stroke-width:3px
    classDef user fill:#e8f0fe,stroke:#3b6fd4,color:#12284d
    classDef fe fill:#e7f6ee,stroke:#2f8f5b,color:#103b25
    classDef be fill:#fff6dd,stroke:#b7791f,color:#4a3204
    classDef err fill:#fdeceb,stroke:#c0392b,color:#6e1710
```

### 9.36 Báo cáo cư trú, biến động và phòng cháy chữa cháy (US-37)

*Mã nguồn:* ResidenceReportPage.jsx · AuthorityReportController · AuthorityReportService · ReportAccessLogService — AUTHORITY, BQT

```mermaid
flowchart TD
    S((" ")):::start --> A1["Chọn báo cáo: cư trú / PCCC (ngày báo cáo asOfDate)<br/>hoặc biến động (fromDate, toDate); hộ / tầng; mức chi tiết"]:::user
    A1 --> A2["GET /authority/reports/{residence | movements | fire-safety}"]:::fe
    A2 --> D0{"asOfDate không ở tương lai?"}
    D0 -- "Không" --> X0("400 VALIDATION_ERROR"):::err
    D0 -- "Có" --> D2{"detailLevel = PERSONAL?"}
    D2 -- "Có" --> D3{"Có mục đích (5-255 ký tự);<br/>BQT phải có số văn bản yêu cầu<br/>(AUTHORITY không bắt buộc)?"}
    D3 -- "Không" --> X2("400 VALIDATION_ERROR<br/>Thiếu mục đích / số văn bản"):::err
    D3 -- "Có" --> D1
    D2 -- "Không (SUMMARY)" --> D1{"Báo cáo biến động: có fromDate, toDate,<br/>từ ngày ≤ đến ngày, khoảng ≤ 366 ngày?<br/>(cư trú / PCCC bỏ qua bước này)"}
    D1 -- "Không" --> X1("400 VALIDATION_ERROR"):::err
    D1 -- "Có" --> DT{"Hộ / tầng được chọn tồn tại?"}
    DT -- "Không" --> XT("404 NOT_FOUND"):::err
    DT -- "Có" --> A3["Tổng hợp số liệu; PERSONAL kèm danh sách cá nhân"]:::be
    A3 --> DL{"detailLevel = PERSONAL?"}
    DL -- "Có" --> A4["Ghi report_access_log VIEW<br/>(người xem, loại, mức chi tiết, mục đích)"]:::be
    DL -- "Không (SUMMARY)" --> A5
    A4 --> A5["Hiển thị báo cáo"]:::fe
    A5 --> DX{"Xuất file?"}
    DX -- "Có" --> A6["GET .../{loại}/export?format=xlsx|pdf"]:::fe
    DX -- "Không" --> E(((" "))):::stop
    A6 --> DS{"Số dòng trong giới hạn xuất?"}
    DS -- "Không" --> XS("422 REPORT_TOO_LARGE"):::err
    DS -- "Có" --> A7["Luôn ghi report_access_log EXPORT<br/>(mọi mức chi tiết), sinh file, tải về"]:::be
    A7 --> E
    classDef start fill:#1f2937,stroke:#1f2937,color:#ffffff
    classDef stop fill:#ffffff,stroke:#1f2937,stroke-width:3px
    classDef user fill:#e8f0fe,stroke:#3b6fd4,color:#12284d
    classDef fe fill:#e7f6ee,stroke:#2f8f5b,color:#103b25
    classDef be fill:#fff6dd,stroke:#b7791f,color:#4a3204
    classDef err fill:#fdeceb,stroke:#c0392b,color:#6e1710
```

### 9.37 Tự động lập kỳ thu và danh sách phải thu hằng tháng

*Mã nguồn:* MonthlyAutoBillingScheduler (cron 0 0 0 1 * *, Asia/Ho_Chi_Minh) · MonthlyAutoBillingService · ParkingBillingService.generateLenient() · NotificationService.sendFeeNotices()

Phí gửi xe (US-28) được lập ngay sau khi lập khoản phải thu và trước khi gửi thông báo thu phí, cùng transaction với việc lập kỳ thu, nên số tiền trong thông báo đã gồm phí gửi xe (bản sửa sau commit b638120). Bước này chỉ chạy khi lượt chạy này vừa lập được khoản phải thu; lỗi nghiệp vụ của một hộ chỉ ghi log và đếm vào failedCount.

```mermaid
flowchart TD
    S((" ")):::start --> A1["00:00 ngày 1 hằng tháng,<br/>bộ lập lịch kích hoạt"]:::be
    A1 --> D0{"Có tài khoản active làm người thực hiện?<br/>(ưu tiên BQT, không có thì Kế toán)"}
    D0 -- "Không" --> X0("Bỏ qua, ghi log"):::err
    D0 -- "Có" --> D1{"Đã có kỳ PERIOD-yyyyMM<br/>hoặc kỳ trùng khoảng ngày?"}
    D1 -- "Có" --> A3
    D1 -- "Không" --> A2["Tạo kỳ OPEN: ngày 1 đến cuối tháng"]:::be
    A2 --> A3{"Kỳ OPEN và<br/>chưa lập danh sách?"}
    A3 -- "Không" --> DN
    A3 -- "Có" --> A4["Lấy khoản thu BẮT BUỘC, HẰNG THÁNG, active:<br/>phí quản lý / phí dịch vụ chung cư"]:::be
    A4 --> D2{"Có khoản phù hợp?"}
    D2 -- "Không" --> E(((" "))):::stop
    D2 -- "Có" --> A5["Sinh receivable cho các hộ ACTIVE"]:::be
    A5 --> D3{"Số receivable tạo được > 0?"}
    D3 -- "Không" --> E
    D3 -- "Có" --> A5b["Ghi generatedAt / generatedBy cho kỳ"]:::be
    A5b --> A7["Lập phí gửi xe của kỳ từ xe ACTIVE (9.39),<br/>cùng transaction; lỗi của một hộ chỉ ghi log"]:::be
    A7 --> DN{"Kỳ đã lập danh sách và<br/>chưa có đợt FEE_NOTICE?"}
    DN -- "Không" --> E
    DN -- "Có" --> A6["Gửi thông báo thu phí (9.28);<br/>ALREADY_NOTIFIED / NO_TARGET_HOUSEHOLDS chỉ ghi log"]:::be
    A6 --> E
    classDef start fill:#1f2937,stroke:#1f2937,color:#ffffff
    classDef stop fill:#ffffff,stroke:#1f2937,stroke-width:3px
    classDef user fill:#e8f0fe,stroke:#3b6fd4,color:#12284d
    classDef fe fill:#e7f6ee,stroke:#2f8f5b,color:#103b25
    classDef be fill:#fff6dd,stroke:#b7791f,color:#4a3204
    classDef err fill:#fdeceb,stroke:#c0392b,color:#6e1710
```

### 9.38 Yêu cầu sửa chữa (US-31, US-32)

*Mã nguồn:* RepairRequestsPage.jsx · RepairRequestDetailPage.jsx · ServiceBits.jsx (RepairForm, RepairAttachment) · MeRepairRequestController · RepairRequestController · RepairRequestService · CurrentHouseholdResolver · NotificationService.notifyHousehold() — RESIDENT gửi và theo dõi; BQT, ACCOUNTANT xử lý

Hộ và người gửi lấy từ tài khoản đăng nhập. Nội dung yêu cầu chỉ ghi một lần lúc tạo; mỗi lần đổi trạng thái thêm một dòng vào repair_request_history. DONE và REJECTED là trạng thái kết thúc. Ảnh sự cố được tải lên trước (bảng repair_attachment), tối đa 5 ảnh cho một yêu cầu; mọi tài khoản cư dân cùng hộ xem được yêu cầu và ảnh của hộ.

```mermaid
flowchart TD
    S((" ")):::start --> D0{"Vai trò?"}
    D0 -- "Cư dân" --> A1["Mở /sua-chua, chọn hạng mục, nhập mô tả, vị trí<br/>(tiêu đề, thời điểm xảy ra, ảnh sự cố là tùy chọn)"]:::user
    A1 --> DU{"Có chọn ảnh sự cố?"}
    DU -- "Có" --> U1["Tải từng ảnh lên trước:<br/>POST /me/repair-requests/attachments"]:::fe
    U1 --> DV{"Ảnh hợp lệ? (nội dung là JPG / PNG / WEBP,<br/>tối đa 5 MB, chưa quá 20 ảnh chờ)"}
    DV -- "Không" --> XU("400 VALIDATION_ERROR"):::err
    DV -- "Có" --> U2["Lưu repair_attachment (chưa gắn yêu cầu),<br/>trả mã ảnh"]:::be
    U2 --> A2
    DU -- "Không" --> A2["POST /me/repair-requests<br/>(kèm attachmentIds)"]:::fe
    A2 --> D1{"Dữ liệu hợp lệ? (có hạng mục, mô tả, vị trí,<br/>tối đa 5 tệp đính kèm, ảnh do chính mình tải lên và chưa dùng,<br/>thời điểm không ở tương lai)"}
    D1 -- "Không" --> X1("400 VALIDATION_ERROR"):::err
    D1 -- "Có" --> DL{"Tài khoản cư dân liên kết<br/>nhân khẩu thuộc một hộ?"}
    DL -- "Không" --> XL("422 RESIDENT_LINK_REQUIRED"):::err
    DL -- "Có" --> A3["Lưu repair_request status = NEW, gắn hộ và người gửi,<br/>sinh mã SC-yyyyMM-xxxx, gắn ảnh vào yêu cầu, ghi dòng lịch sử NEW"]:::be
    A3 --> A4["Theo dõi: GET /me/repair-requests,<br/>/me/repair-requests/{id}"]:::fe
    A4 --> D2{"Yêu cầu thuộc hộ của<br/>tài khoản đăng nhập?"}
    D2 -- "Không" --> X2("403 FORBIDDEN"):::err
    D2 -- "Có" --> A5["Hiển thị trạng thái, lịch sử xử lý và ảnh đính kèm<br/>(GET /me/repair-requests/attachments/{id})"]:::fe
    A5 --> E(((" "))):::stop
    D0 -- "BQT / Kế toán" --> B1["Mở /quan-ly-sua-chua, lọc theo trạng thái,<br/>hạng mục, từ khóa"]:::user
    B1 --> B2["GET /repair-requests, mở chi tiết<br/>GET /repair-requests/{id}, xem ảnh<br/>GET /repair-requests/attachments/{id}"]:::fe
    B2 --> B3["Chọn trạng thái mới, nhập ghi chú<br/>PATCH /repair-requests/{id}/status"]:::fe
    B3 --> B4["Khóa dòng yêu cầu (SELECT … FOR UPDATE)"]:::be
    B4 --> D3{"Chuyển trạng thái hợp lệ?<br/>NEW → IN_PROGRESS / DONE / REJECTED<br/>IN_PROGRESS → DONE / REJECTED"}
    D3 -- "Không" --> X3("422 INVALID_STATUS_TRANSITION"):::err
    D3 -- "Có" --> D4{"REJECTED mà<br/>thiếu lý do?"}
    D4 -- "Có" --> X4("400 Vui lòng nhập lý do từ chối"):::err
    D4 -- "Không" --> B5["Cập nhật trạng thái (ghi resolved_at khi DONE / REJECTED),<br/>thêm dòng repair_request_history"]:::be
    B5 --> B6["Thông báo cho hộ của người gửi"]:::be
    B6 --> E
    classDef start fill:#1f2937,stroke:#1f2937,color:#ffffff
    classDef stop fill:#ffffff,stroke:#1f2937,stroke-width:3px
    classDef user fill:#e8f0fe,stroke:#3b6fd4,color:#12284d
    classDef fe fill:#e7f6ee,stroke:#2f8f5b,color:#103b25
    classDef be fill:#fff6dd,stroke:#b7791f,color:#4a3204
    classDef err fill:#fdeceb,stroke:#c0392b,color:#6e1710
```

### 9.39 Đăng ký gửi xe (US-30, US-28)

*Mã nguồn:* VehiclesPage.jsx · ServiceBits.jsx (VehicleForm, VehicleReviewModal) · UtilityChargesPage.jsx · MeVehicleController · VehicleController · VehicleService · UtilityChargeController · ParkingBillingService · CurrentHouseholdResolver · NotificationService.notifyHousehold() — RESIDENT đăng ký và hủy; BQT, ACCOUNTANT duyệt, đổi chỗ để xe, lập phí gửi xe

Mức phí tháng của từng loại xe đọc từ utility_rate (PARKING_MOTORBIKE, PARKING_CAR, PARKING_BICYCLE đang bật, đã cộng VAT); tổng phí tháng của hộ chỉ tính xe ACTIVE. Cư dân tự hủy thì không gửi thông báo và không ghi đè người duyệt. Phí gửi xe của kỳ được lập từ các xe ACTIVE (US-28) khi BQT / Kế toán bấm “Lấy từ đăng ký gửi xe” ở /thu-ho; tác vụ đầu tháng (9.37) cũng chạy bước này.

```mermaid
flowchart TD
    S((" ")):::start --> D0{"Vai trò?"}
    D0 -- "Cư dân" --> A1["Mở /gui-xe: GET /me/vehicles<br/>(xe của hộ, chỗ để, biểu phí, tổng phí tháng)"]:::fe
    A1 --> DA{"Thao tác?"}
    DA -- "Đăng ký" --> A2["Chọn loại xe, nhập biển số,<br/>nhãn hiệu, màu, ghi chú"]:::user
    A2 --> A3["POST /me/vehicles"]:::fe
    A3 --> DL{"Tài khoản cư dân liên kết<br/>nhân khẩu thuộc một hộ?"}
    DL -- "Không" --> XL("422 RESIDENT_LINK_REQUIRED"):::err
    DL -- "Có" --> D1{"Biển số hợp lệ? (bắt buộc trừ xe đạp,<br/>4-20 ký tự chữ, số, dấu chấm, gạch nối)"}
    D1 -- "Không" --> X1("400 VALIDATION_ERROR"):::err
    D1 -- "Có" --> D2{"Biển số đã có đăng ký<br/>PENDING hoặc ACTIVE?"}
    D2 -- "Có" --> X2("409 DUPLICATE"):::err
    D2 -- "Không" --> A4["Lưu vehicle status = PENDING<br/>(biển số chuẩn hóa: in hoa, bỏ khoảng trắng)"]:::be
    A4 --> A5["Hiển thị Chờ Ban quản trị xác nhận"]:::fe
    A5 --> E(((" "))):::stop
    DA -- "Hủy đăng ký" --> C1["POST /me/vehicles/{id}/cancel"]:::fe
    C1 --> D3{"Xe thuộc hộ của<br/>cư dân đăng nhập?"}
    D3 -- "Không" --> X3("403 FORBIDDEN"):::err
    D3 -- "Có" --> D4{"Xe đang PENDING<br/>hoặc ACTIVE?"}
    D4 -- "Không" --> X4("422 INVALID_STATUS_TRANSITION"):::err
    D4 -- "Có" --> C2["Chuyển CANCELLED, trả chỗ để xe<br/>(giữ nguyên người duyệt, thời điểm duyệt)"]:::be
    C2 --> E
    D0 -- "BQT / Kế toán" --> DM{"Thao tác?"}
    DM -- "Lập phí gửi xe của kỳ" --> P1["Mở /thu-ho, chọn kỳ và dịch vụ gửi xe,<br/>bấm Lấy từ đăng ký gửi xe"]:::user
    P1 --> P2["POST /billing-periods/{id}/utility-charges/parking/generate"]:::fe
    P2 --> DP1{"Kỳ thu đang OPEN?"}
    DP1 -- "Không" --> XP("422 PERIOD_CLOSED / PERIOD_NOT_OPEN"):::err
    DP1 -- "Có" --> P3["Với mỗi loại xe có đơn giá gửi xe đang bật (QUANTITY):<br/>đếm xe ACTIVE của từng hộ ACTIVE"]:::be
    P3 --> DP2{"Khoản thu hộ gửi xe<br/>của hộ trong kỳ?"}
    DP2 -- "Chưa có, hoặc khác số xe<br/>và chưa có tiền nộp" --> P4["Lưu utility_charge (số lượng = số xe)<br/>và receivable của kỳ"]:::be
    DP2 -- "Đã đúng số xe, hoặc<br/>đã có tiền nộp" --> P5["Giữ nguyên, không sửa"]:::be
    P4 --> P6["Trả số khoản thêm, cập nhật,<br/>giữ nguyên, bỏ qua và tổng tiền"]:::fe
    P5 --> P6
    P6 --> E
    DM -- "Duyệt, quản lý xe" --> B1["Mở /quan-ly-gui-xe, lọc theo trạng thái,<br/>loại xe, từ khóa: GET /vehicles"]:::user
    B1 --> B2["Duyệt (xếp chỗ), đổi chỗ để xe, từ chối (lý do)<br/>hoặc ngừng gửi: PATCH /vehicles/{id}/status"]:::fe
    B2 --> B3["Khóa dòng phương tiện (SELECT … FOR UPDATE)"]:::be
    B3 --> D5{"REJECTED mà<br/>thiếu lý do?"}
    D5 -- "Có" --> X5("400 Vui lòng nhập lý do từ chối"):::err
    D5 -- "Không" --> D6{"Gửi ACTIVE và chỗ để xe<br/>đã xếp cho xe ACTIVE khác?"}
    D6 -- "Có" --> X6("409 DUPLICATE"):::err
    D6 -- "Không" --> D8{"Xe đang ACTIVE và<br/>gửi lại ACTIVE?"}
    D8 -- "Có" --> B6["Chỉ đổi chỗ để xe (để trống là bỏ xếp chỗ),<br/>giữ nguyên người duyệt"]:::be
    B6 --> B7["Thông báo cho hộ: Đổi chỗ để xe"]:::be
    B7 --> E
    D8 -- "Không" --> D7{"Chuyển trạng thái hợp lệ?<br/>PENDING → ACTIVE / REJECTED / CANCELLED<br/>ACTIVE → CANCELLED"}
    D7 -- "Không" --> X7("422 INVALID_STATUS_TRANSITION"):::err
    D7 -- "Có" --> B4["Cập nhật trạng thái, chỗ để xe,<br/>người duyệt và thời điểm duyệt"]:::be
    B4 --> B5["Thông báo cho hộ: đã duyệt / từ chối / ngừng gửi"]:::be
    B5 --> E
    classDef start fill:#1f2937,stroke:#1f2937,color:#ffffff
    classDef stop fill:#ffffff,stroke:#1f2937,stroke-width:3px
    classDef user fill:#e8f0fe,stroke:#3b6fd4,color:#12284d
    classDef fe fill:#e7f6ee,stroke:#2f8f5b,color:#103b25
    classDef be fill:#fff6dd,stroke:#b7791f,color:#4a3204
    classDef err fill:#fdeceb,stroke:#c0392b,color:#6e1710
```
