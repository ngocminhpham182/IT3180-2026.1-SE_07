# Sơ đồ tuần tự (Sequence Diagram) – BlueMoon, bản đầy đủ Sprint 1 + Sprint 2

> Bản rà soát ngày 18/12/2026, đối chiếu với mã nguồn nhánh `sprint_1` (commit 48cf62c).
> - 10.1 – 10.19 giữ nguyên từ `docs/UML/SequenceDiagram.md` (bản gốc không bị sửa), riêng **10.1** (điều hướng về dashboard `/`) và **10.6** (chọn căn hộ từ danh mục, kiểm tra căn hộ đã có hộ) đã được sửa cho khớp code.
> - 10.20 – 10.37 là các luồng mới của Sprint 2, đánh số trùng với activity diagram 9.20 – 9.37. 10.38 (tổng quan thu phí, US-34) bổ sung sau, tương ứng phần "Tổng quan" của activity 9.34.
> - 10.39 (yêu cầu sửa chữa) và 10.40 (đăng ký gửi xe) bổ sung theo commit 355c6ef, tương ứng activity 9.38 và 9.39; **10.35** được sửa để thể hiện việc ghi nhật ký truy cập (US-07 AC4).
> - **10.37**, **10.39**, **10.40** được sửa theo commit b638120: lập phí gửi xe từ xe đang gửi (US-28), tải ảnh sự cố và xem yêu cầu sửa chữa theo hộ (US-31), đổi chỗ để xe.
> - SD-02 (10.2) là luồng xác thực JWT dùng chung, các sơ đồ khác không vẽ lại bước này.
> - Ảnh PNG của từng sơ đồ nằm trong thư mục `png/` cùng cấp.

| Mã | Luồng |
|---|---|
| 10.1 | Đăng nhập và khởi tạo phiên |
| 10.2 | Xác thực JWT và phân quyền cho mỗi request |
| 10.3 | Tạo tài khoản người dùng |
| 10.4 | Quản trị tài khoản: đổi vai trò, khóa / mở khóa, đặt lại mật khẩu |
| 10.5 | Đổi mật khẩu |
| 10.6 | Tạo hộ gia đình kèm chủ hộ |
| 10.7 | Đổi chủ hộ |
| 10.8 | Thêm nhân khẩu vào hộ |
| 10.9 | Xóa nhân khẩu (xóa mềm) |
| 10.10 | Ghi nhận biến động nhân khẩu |
| 10.11 | Tìm kiếm nhanh hộ gia đình và nhân khẩu |
| 10.12 | Cư dân gửi đề nghị (cập nhật hồ sơ, tạm vắng, tạm trú) |
| 10.13 | Ban quản trị duyệt đề nghị |
| 10.14 | Từ chối đề nghị (BQT) và hủy đề nghị (cư dân) |
| 10.15 | Tạo và cập nhật khoản thu |
| 10.16 | Tính thử phí cho một hộ |
| 10.17 | Quản lý kỳ thu: tạo, sửa, xóa |
| 10.18 | Lập danh sách khoản phải thu cho kỳ thu |
| 10.19 | Đóng sổ và mở lại kỳ thu |
| 10.20 | Quản lý danh mục căn hộ (US-38) |
| 10.21 | Thu tiền mặt và lập phiếu thu (US-15) |
| 10.22 | Theo dõi công nợ theo kỳ thu (US-16) |
| 10.23 | Cư dân xem công nợ và lịch sử thanh toán (US-17) |
| 10.24 | Xem thông tin chuyển khoản / QR (US-21) |
| 10.25 | Ghi nhận đóng góp cho đợt vận động (US-18) |
| 10.26 | Lập biên bản bàn giao tiền đóng góp (US-36) |
| 10.27 | Nhập khoản thu hộ bằng file Excel (US-29) |
| 10.28 | Gửi thông báo thu phí (US-24) |
| 10.29 | Nhắc nợ và gửi lại (US-25) |
| 10.30 | Gửi thông báo chung (US-26) |
| 10.31 | Cư dân xem và đánh dấu đã đọc thông báo (US-27) |
| 10.32 | Cư dân gửi góp ý (US-33) |
| 10.33 | Ban quản trị phản hồi và đổi trạng thái góp ý |
| 10.34 | Xuất báo cáo thu phí (US-35) |
| 10.35 | Cơ quan chức năng tra cứu xác thực cư trú (US-07) |
| 10.36 | Báo cáo cư trú, biến động, PCCC (US-37) |
| 10.37 | Tự động lập kỳ thu hằng tháng |
| 10.38 | Tổng quan thu phí (US-34) |
| 10.39 | Yêu cầu sửa chữa (US-31, US-32) |
| 10.40 | Đăng ký gửi xe (US-30, US-28) |

### 10.1 Đăng nhập và khởi tạo phiên

*Mã nguồn:* LoginPage.jsx · AuthContext.login() · AuthController.login() · AuthService.login() · JwtService.generateToken() · MeController.getMe() · UserService.getMe()

POST /auth/login là endpoint nghiệp vụ duy nhất permitAll (ngoài GET /health và các request OPTIONS). Sau khi nhận token, FE gọi thêm GET /me để lấy hồ sơ đầy đủ (kèm householdId) trước khi coi là đăng nhập thành công.

```mermaid
sequenceDiagram
    autonumber
    actor U as Người dùng
    box rgb(231,246,238) Frontend · React
        participant LP as LoginPage
        participant AC as AuthContext
    end
    box rgb(255,246,221) Backend · Spring Boot
        participant C as AuthController
        participant S as AuthService
        participant PE as PasswordEncoder<br/>(BCrypt)
        participant J as JwtService
        participant GEH as Global<br/>ExceptionHandler
        participant MC as MeController
        participant US as UserService
    end
    box rgb(241,245,249) Spring Data JPA / PostgreSQL
        participant UR as AppUserRepository
    end

    U->>LP: Nhập username, password và bấm Đăng nhập
    LP->>LP: Kiểm tra đã nhập đủ hai trường
    LP->>+AC: login(credentials)
    AC->>+C: POST /auth/login (skipAuth, không gửi token)
    Note over C: @Valid LoginRequest, sai thì 400 VALIDATION_ERROR
    C->>+S: login(request)
    S->>UR: findByUsernameIgnoreCase(username)
    UR-->>S: Optional AppUser
    break Không có user hoặc user.active = false
        S--xGEH: throw InvalidCredentialsException
        GEH-->>AC: 401 INVALID_CREDENTIALS
        AC-->>LP: throw ApiError
        LP-->>U: Sai tài khoản hoặc mật khẩu
    end
    S->>PE: matches(password, user.passwordHash)
    PE-->>S: true / false
    break Mật khẩu không khớp
        S--xGEH: throw InvalidCredentialsException
        GEH-->>AC: 401 INVALID_CREDENTIALS
        AC-->>LP: throw ApiError
        LP-->>U: Sai tài khoản hoặc mật khẩu
    end
    S->>S: user.setLastLoginAt(now)
    S->>J: generateToken(user)
    J-->>S: JWT (sub = username, userId, roles, iat, exp = iat + 28800 s)
    S-->>-C: LoginResponse(accessToken, Bearer, expiresIn, expiresAt, user)
    Note over S,UR: Kết thúc @Transactional: UPDATE app_user SET last_login_at
    C-->>-AC: 200 ApiResponse(data = LoginResponse)
    AC->>AC: sessionStorage: bluemoon_access_token, bluemoon_expires_at
    AC->>+MC: GET /me (Authorization: Bearer token)
    Note over AC,MC: Đi qua JwtAuthenticationFilter (xem SD-02)
    MC->>+US: getMe()
    US->>UR: findByUsernameIgnoreCase(principal.username)
    UR-->>US: AppUser
    US-->>-MC: UserResponse (kèm roles, residentId, householdId)
    MC-->>-AC: 200 ApiResponse(data = UserResponse)
    AC->>AC: Kiểm tra id, roles, active rồi lưu bluemoon_user, setUser, setToken
    AC-->>-LP: user
    LP->>LP: navigate(homeForRoles(user.roles))
    Note over LP: Có vai trò BQT / ACCOUNTANT / RESIDENT / AUTHORITY → "/" (HomePage hiển thị dashboard theo vai trò), còn lại → "/ho-so"
    LP-->>U: Dashboard theo vai trò
```

### 10.2 Xác thực JWT và phân quyền cho mỗi request

*Mã nguồn:* api/http.js request() · JwtAuthenticationFilter · JwtService · SecurityConfig · GlobalExceptionHandler · AuthContext

Sơ đồ dùng chung cho mọi API cần đăng nhập. Các sơ đồ sau chỉ ghi chú "xem SD-02" thay vì vẽ lại đoạn này.

```mermaid
sequenceDiagram
    autonumber
    box rgb(231,246,238) Frontend · React
        participant P as Trang / Component
        participant H as api/http.js
        participant AC as AuthContext
    end
    box rgb(255,246,221) Backend · Spring Boot
        participant F as JwtAuthentication<br/>Filter
        participant J as JwtService
        participant SC as SecurityFilterChain<br/>(SecurityConfig)
        participant C as Controller
        participant S as Service
        participant GEH as Global<br/>ExceptionHandler
    end
    box rgb(241,245,249) Spring Data JPA / PostgreSQL
        participant UR as AppUserRepository
    end

    P->>+H: api.get / post / put / patch / delete(path, body)
    H->>H: Đọc token từ sessionStorage, gắn Authorization: Bearer
    H->>F: HTTP request (timeout 15 s)
    alt Không có header Bearer
        F->>SC: filterChain.doFilter (chưa xác thực)
    else Có Bearer token
        F->>J: isTokenValid(token)
        J-->>F: true / false (chữ ký HMAC, hạn dùng)
        break Token sai chữ ký hoặc hết hạn
            F-->>H: 401 TOKEN_INVALID
        end
        F->>J: extractUsername(token), extractIssuedAt(token)
        J-->>F: username, iat
        F->>UR: findByUsernameIgnoreCase(username)
        UR-->>F: AppUser kèm roles (EAGER)
        break Không có user, user bị khóa, hoặc iat trước passwordChangedAt
            F-->>H: 401 TOKEN_INVALID
        end
        F->>F: SecurityContext.setAuthentication(principal = AppUser, ROLE_x)
        F->>SC: filterChain.doFilter (đã xác thực)
    end
    SC->>SC: Đối chiếu authorizeHttpRequests theo method + path
    break Endpoint cần đăng nhập nhưng chưa xác thực
        SC-->>H: 401 UNAUTHORIZED (authenticationEntryPoint)
    end
    break Không có vai trò được phép
        SC-->>H: 403 FORBIDDEN (accessDeniedHandler)
    end
    SC->>C: Gọi handler (@Valid body, @AuthenticationPrincipal AppUser)
    C->>S: Gọi nghiệp vụ (@Transactional)
    alt Xử lý thành công
        S-->>C: DTO kết quả
        C-->>H: 2xx ApiResponse(success = true, message, data)
        H-->>P: payload.data
    else Service ném exception
        S--xGEH: exception nghiệp vụ / validation
        GEH-->>H: 4xx ApiErrorResponse(code, message, errors, details)
        H-->>P: throw ApiError(code, status, fields, details)
    end
    opt Phản hồi 401 và token gửi đi vẫn là token hiện tại
        H->>AC: dispatchEvent(bluemoon:session-expired)
        AC->>AC: signOut: xóa token, hạn dùng, user khỏi sessionStorage
        AC-->>P: Protected chuyển hướng về /dang-nhap
    end
    deactivate H
```

### 10.3 Tạo tài khoản người dùng

*Mã nguồn:* UserForm.jsx · UserController.createUser() · UserService.createUser() — chỉ vai trò BQT

```mermaid
sequenceDiagram
    autonumber
    actor U as Ban quản trị
    box rgb(231,246,238) Frontend · React
        participant FE as UserForm<br/>(UsersPage)
    end
    box rgb(255,246,221) Backend · Spring Boot
        participant RC as ResidentController
        participant C as UserController
        participant S as UserService
        participant PE as PasswordEncoder
        participant GEH as Global<br/>ExceptionHandler
    end
    box rgb(241,245,249) Spring Data JPA / PostgreSQL
        participant UR as AppUserRepository
        participant RR as ResidentRepository
        participant RoR as AppRoleRepository
    end

    U->>FE: Nhập username, mật khẩu, họ tên, chọn vai trò
    opt Có chọn vai trò RESIDENT
        U->>FE: Gõ tên nhân khẩu cần liên kết
        FE->>RC: GET /residents?keyword&status=RESIDING&size=10 (debounce 300 ms)
        RC-->>FE: Danh sách nhân khẩu đang cư trú
        U->>FE: Chọn nhân khẩu (residentId)
    end
    U->>FE: Bấm Lưu
    FE->>FE: validateUser(form)
    FE->>+C: POST /users
    Note over FE,C: Bearer JWT, hasRole(BQT) — xem SD-02. @Valid CreateUserRequest, sai thì 400
    C->>+S: createUser(request)
    S->>UR: existsByUsernameIgnoreCase(username)
    UR-->>S: boolean
    break Username đã tồn tại
        S--xGEH: throw DuplicateException(username)
        GEH-->>FE: 409 DUPLICATE
    end
    opt Có email
        S->>UR: existsByEmailIgnoreCase(email)
        UR-->>S: boolean
    end
    break Email đã tồn tại
        S--xGEH: throw DuplicateException(email)
        GEH-->>FE: 409 DUPLICATE
    end
    break Password trùng username
        S--xGEH: throw IllegalArgumentException
        GEH-->>FE: 400 VALIDATION_ERROR
    end
    break Có vai trò RESIDENT nhưng residentId = null
        S--xGEH: throw ResidentLinkRequiredException
        GEH-->>FE: 422 RESIDENT_LINK_REQUIRED
    end
    opt Có residentId
        S->>RR: findById(residentId)
        RR-->>S: Optional Resident
        break Không tồn tại hoặc status khác RESIDING
            S--xGEH: throw IllegalArgumentException
            GEH-->>FE: 400 VALIDATION_ERROR
        end
        S->>UR: existsByResidentId(residentId)
        UR-->>S: boolean
        break Nhân khẩu đã có tài khoản
            S--xGEH: throw DuplicateException(residentId)
            GEH-->>FE: 409 DUPLICATE
        end
    end
    loop Với mỗi mã vai trò
        S->>RoR: findByCode(roleCode)
        RoR-->>S: AppRole
    end
    S->>PE: encode(password)
    PE-->>S: passwordHash
    S->>UR: save(AppUser: active = true, mustChangePassword = true)
    UR-->>S: AppUser đã có id
    S-->>-C: UserResponse
    C-->>-FE: 201 ApiResponse (Tạo tài khoản thành công)
    FE-->>U: Đóng form, tải lại danh sách tài khoản
```

### 10.4 Quản trị tài khoản: đổi vai trò, khóa / mở khóa, đặt lại mật khẩu

*Mã nguồn:* UsersPage.jsx · UserController · UserService.updateUserRoles() / updateUserStatus() / resetPassword() — chỉ vai trò BQT

Cả ba thao tác đều bắt đầu bằng findById (không có thì 404 NOT_FOUND). Tài khoản bị khóa hoặc bị đặt lại mật khẩu sẽ bị từ chối ngay ở request kế tiếp nhờ kiểm tra trong JwtAuthenticationFilter.

```mermaid
sequenceDiagram
    autonumber
    actor U as Ban quản trị
    box rgb(231,246,238) Frontend · React
        participant FE as UsersPage
    end
    box rgb(255,246,221) Backend · Spring Boot
        participant C as UserController
        participant S as UserService
        participant PE as PasswordEncoder
        participant GEH as Global<br/>ExceptionHandler
    end
    box rgb(241,245,249) Spring Data JPA / PostgreSQL
        participant UR as AppUserRepository
        participant RoR as AppRoleRepository
    end

    Note over FE,C: Bearer JWT, hasRole(BQT) — xem SD-02
    alt Đổi vai trò
        U->>FE: Chọn lại vai trò và lưu
        FE->>FE: canAssignRoles(current, target, roles)
        FE->>+C: PUT /users/{id}/roles
        C->>+S: updateUserRoles(id, request)
        S->>UR: findById(id)
        UR-->>S: AppUser
        break Vai trò bị lặp trong danh sách
            S--xGEH: throw IllegalArgumentException
            GEH-->>FE: 400 VALIDATION_ERROR
        end
        break Có RESIDENT nhưng user.residentId = null
            S--xGEH: throw ResidentLinkRequiredException
            GEH-->>FE: 422 RESIDENT_LINK_REQUIRED
        end
        break BQT tự gỡ vai trò BQT của chính mình
            S--xGEH: throw SelfLockoutException
            GEH-->>FE: 422 SELF_LOCKOUT
        end
        loop Với mỗi mã vai trò
            S->>RoR: findByCode(roleCode)
            RoR-->>S: AppRole
        end
        S->>UR: save(user với tập vai trò mới)
        S-->>-C: UserResponse
        C-->>-FE: 200 ApiResponse (Cập nhật vai trò thành công)
    else Khóa / mở khóa
        U->>FE: Bấm Khóa hoặc Mở khóa và xác nhận
        FE->>+C: PATCH /users/{id}/status (active)
        C->>+S: updateUserStatus(id, request)
        S->>UR: findById(id)
        UR-->>S: AppUser
        break Tự khóa chính mình
            S--xGEH: throw SelfLockoutException
            GEH-->>FE: 422 SELF_LOCKOUT
        end
        S->>UR: save(user.active = request.active)
        S-->>-C: UserResponse
        C-->>-FE: 200 ApiResponse (Cập nhật trạng thái tài khoản thành công)
    else Đặt lại mật khẩu
        U->>FE: Bấm Đặt lại mật khẩu và xác nhận
        FE->>+C: POST /users/{id}/password-reset (body rỗng)
        C->>+S: resetPassword(id, request)
        S->>UR: findById(id)
        UR-->>S: AppUser
        break Đặt lại mật khẩu của chính mình
            S--xGEH: throw SelfResetNotAllowedException
            GEH-->>FE: 422 SELF_RESET_NOT_ALLOWED
        end
        opt newPassword = null
            S->>S: generateTemporaryPassword(): 10 ký tự, SecureRandom
        end
        break Mật khẩu trùng username
            S--xGEH: throw IllegalArgumentException
            GEH-->>FE: 400 VALIDATION_ERROR
        end
        S->>PE: encode(newPassword)
        PE-->>S: passwordHash
        S->>UR: save(passwordHash, mustChangePassword = true, passwordChangedAt = now)
        S-->>-C: PasswordResetResponse(id, username, mật khẩu tạm)
        C-->>-FE: 200 ApiResponse (Đã đặt lại mật khẩu)
        FE-->>U: Hiển thị mật khẩu tạm một lần
    end
    FE-->>U: Tải lại danh sách, thông báo kết quả
```

### 10.5 Đổi mật khẩu

*Mã nguồn:* ProfilePage.jsx · MeController.changePassword() · MeService.changePassword()

```mermaid
sequenceDiagram
    autonumber
    actor U as Người dùng
    box rgb(231,246,238) Frontend · React
        participant FE as ProfilePage
        participant AC as AuthContext
    end
    box rgb(255,246,221) Backend · Spring Boot
        participant C as MeController
        participant S as MeService
        participant PE as PasswordEncoder
        participant GEH as Global<br/>ExceptionHandler
    end
    box rgb(241,245,249) Spring Data JPA / PostgreSQL
        participant UR as AppUserRepository
    end

    U->>FE: Nhập mật khẩu cũ, mật khẩu mới, xác nhận
    FE->>FE: validatePassword(form, username)
    FE->>+C: PATCH /me/password
    Note over FE,C: Bearer JWT, authenticated — xem SD-02. @Valid: newPassword 8–128 ký tự, sai thì 400
    C->>+S: changePassword(request)
    S->>UR: findByUsernameIgnoreCase(username từ SecurityContext)
    UR-->>S: AppUser
    S->>PE: matches(oldPassword, passwordHash)
    PE-->>S: true / false
    break Mật khẩu cũ không đúng
        S--xGEH: throw PasswordValidationException(oldPassword)
        GEH-->>FE: 400 VALIDATION_ERROR (errors.oldPassword)
    end
    S->>PE: matches(newPassword, passwordHash)
    PE-->>S: true / false
    break Mật khẩu mới trùng mật khẩu hiện tại
        S--xGEH: throw PasswordValidationException(newPassword)
        GEH-->>FE: 400 VALIDATION_ERROR (errors.newPassword)
    end
    break Mật khẩu mới trùng username
        S--xGEH: throw PasswordValidationException(newPassword)
        GEH-->>FE: 400 VALIDATION_ERROR (errors.newPassword)
    end
    break confirmPassword khác newPassword
        S--xGEH: throw PasswordValidationException(confirmPassword)
        GEH-->>FE: 400 VALIDATION_ERROR (errors.confirmPassword)
    end
    S->>PE: encode(newPassword)
    PE-->>S: passwordHash mới
    S->>UR: save(passwordHash, mustChangePassword = false, passwordChangedAt = now)
    S-->>-C: void
    C-->>-FE: 204 No Content
    FE->>AC: signOut(Đổi mật khẩu thành công, vui lòng đăng nhập lại)
    AC->>AC: Xóa token và user khỏi sessionStorage
    AC-->>U: Chuyển về /dang-nhap kèm thông báo
    Note over AC,UR: Token cũ có iat trước passwordChangedAt nên không còn dùng được
```

### 10.6 Tạo hộ gia đình kèm chủ hộ

*Mã nguồn:* HouseholdForm.jsx · HouseholdController.createHousehold() · HouseholdService.createHousehold() — chỉ vai trò BQT

```mermaid
sequenceDiagram
    autonumber
    actor U as Ban quản trị
    box rgb(231,246,238) Frontend · React
        participant FE as HouseholdForm<br/>(HouseholdsPage)
    end
    box rgb(255,246,221) Backend · Spring Boot
        participant C as HouseholdController
        participant S as HouseholdService
        participant GEH as Global<br/>ExceptionHandler
    end
    box rgb(241,245,249) Spring Data JPA / PostgreSQL
        participant AR as ApartmentRepository
        participant HR as HouseholdRepository
        participant RR as ResidentRepository
        participant MR as ResidentMovement<br/>Repository
    end

    Note over FE: Tải danh mục căn hộ để chọn: GET /apartments<br/>(ApartmentController, xem SD 10.20)
    U->>FE: Nhập mã hộ, chọn căn hộ, nhập thông tin chủ hộ, bấm Lưu
    FE->>FE: validateHousehold(form, creating = true)
    FE->>+C: POST /households
    Note over FE,C: Bearer JWT, hasRole(BQT) — xem SD-02. @Valid CreateHouseholdRequest, sai thì 400
    C->>+S: createHousehold(request, currentUser)
    S->>S: Chuẩn hóa: trim + IN HOA householdCode
    break Ngày sinh chủ hộ trước 01/01/1900
        S--xGEH: throw IllegalArgumentException
        GEH-->>FE: 400 VALIDATION_ERROR
    end
    S->>AR: findById(apartmentId)
    break Không có căn hộ
        S--xGEH: throw ResourceNotFoundException
        GEH-->>FE: 404 NOT_FOUND (Không tìm thấy căn hộ)
    end
    S->>HR: existsByHouseholdCode(code)
    HR-->>S: boolean
    S->>HR: existsByApartment_Id(apartmentId)
    HR-->>S: boolean (trùng → "Căn hộ này đã có hộ gia đình sinh sống")
    opt Chủ hộ có CCCD/CMND
        S->>RR: existsByIdentityNumberAndDeletedAtIsNull(identityNumber)
        RR-->>S: boolean
    end
    break Có ít nhất một trường bị trùng
        S--xGEH: throw HouseholdDuplicateException(errors)
        GEH-->>FE: 409 DUPLICATE (errors theo từng trường)
        FE-->>U: Đánh dấu lỗi tại các trường bị trùng
    end
    rect rgb(248,250,252)
        Note over S,MR: Cùng một @Transactional — lỗi ở bước nào cũng rollback cả ba bản ghi
        S->>HR: saveAndFlush(Household: status = ACTIVE)
        HR-->>S: Household đã có id
        S->>RR: saveAndFlush(Resident: head = true, RESIDING, moveInDate = hôm nay)
        RR-->>S: Resident đã có id
        S->>MR: save(ResidentMovement: MOVE_IN, isInitial = true, recordedBy = currentUser)
        MR-->>S: ResidentMovement
    end
    S-->>-C: HouseholdResponse(head, residentCount = 1, presentCount = 1)
    C-->>-FE: 201 ApiResponse (Tạo hộ gia đình thành công)
    FE-->>U: Chuyển tới /ho-gia-dinh/{id}
```

### 10.7 Đổi chủ hộ

*Mã nguồn:* HouseholdDetailPage.jsx · HouseholdController.changeHouseholdHead() · HouseholdService.changeHouseholdHead() — chỉ vai trò BQT

```mermaid
sequenceDiagram
    autonumber
    actor U as Ban quản trị
    box rgb(231,246,238) Frontend · React
        participant FE as HouseholdDetailPage
    end
    box rgb(255,246,221) Backend · Spring Boot
        participant C as HouseholdController
        participant S as HouseholdService
        participant GEH as Global<br/>ExceptionHandler
    end
    box rgb(241,245,249) Spring Data JPA / PostgreSQL
        participant HR as HouseholdRepository
        participant RR as ResidentRepository
    end

    U->>FE: Chọn thành viên làm chủ hộ mới, bấm Đổi chủ hộ
    FE->>+C: PUT /households/{id}/head (residentId)
    Note over FE,C: Bearer JWT, hasRole(BQT) — xem SD-02
    C->>+S: changeHouseholdHead(householdId, residentId)
    S->>HR: findByIdAndDeletedAtIsNull(householdId)
    HR-->>S: Optional Household
    break Không tìm thấy hộ
        S--xGEH: throw ResourceNotFoundException
        GEH-->>FE: 404 NOT_FOUND
    end
    break Hộ không ở trạng thái ACTIVE
        S--xGEH: throw HouseholdInactiveException
        GEH-->>FE: 422 HOUSEHOLD_INACTIVE
    end
    S->>RR: findByIdAndDeletedAtIsNull(residentId)
    RR-->>S: Optional Resident (chủ hộ mới)
    break Không tồn tại, khác hộ, không RESIDING, hoặc đã là chủ hộ
        S--xGEH: throw InvalidNewHeadException(reason)
        GEH-->>FE: 422 INVALID_NEW_HEAD (NOT_FOUND, NOT_IN_HOUSEHOLD, NOT_RESIDING, ALREADY_HEAD)
    end
    S->>RR: findByHouseholdIdAndHeadTrueAndDeletedAtIsNull(householdId)
    RR-->>S: Optional Resident (chủ hộ hiện tại)
    opt Hộ đang có chủ hộ
        S->>RR: saveAndFlush(currentHead.head = false)
    end
    S->>RR: saveAndFlush(newHead.head = true)
    S-->>-C: HouseholdResponse (head mới, residentCount, presentCount)
    C-->>-FE: 200 ApiResponse (Thay đổi chủ hộ thành công)
    FE->>C: GET /households/{id} và GET /households/{id}/residents
    C-->>FE: Chi tiết hộ và danh sách nhân khẩu
    FE-->>U: Đã đổi chủ hộ thành công
```

### 10.8 Thêm nhân khẩu vào hộ

*Mã nguồn:* ResidentForm.jsx · ResidentController.createResident() · ResidentService.createResident() — chỉ vai trò BQT

Cũng chính phương thức createResident này được ResidentRequestService.approve gọi lại khi BQT duyệt đề nghị tạm trú (xem SD-13).

```mermaid
sequenceDiagram
    autonumber
    actor U as Ban quản trị
    box rgb(231,246,238) Frontend · React
        participant FE as ResidentForm<br/>(HouseholdDetailPage)
    end
    box rgb(255,246,221) Backend · Spring Boot
        participant C as ResidentController
        participant S as ResidentService
        participant GEH as Global<br/>ExceptionHandler
    end
    box rgb(241,245,249) Spring Data JPA / PostgreSQL
        participant HR as HouseholdRepository
        participant RR as ResidentRepository
        participant MR as ResidentMovement<br/>Repository
    end

    U->>FE: Nhập thông tin nhân khẩu, hình thức vào hộ, bấm Lưu
    FE->>FE: validateResident(form, creating = true)
    FE->>+C: POST /households/{id}/residents
    Note over FE,C: Bearer JWT, hasRole(BQT) — xem SD-02. @Valid + @AssertTrue của CreateResidentRequest, sai thì 400
    C->>+S: createResident(householdId, request, currentUser)
    S->>HR: findByIdAndDeletedAtIsNull(householdId)
    HR-->>S: Optional Household
    break Không tìm thấy hộ
        S--xGEH: throw ResourceNotFoundException
        GEH-->>FE: 404 NOT_FOUND
    end
    break Hộ không ở trạng thái ACTIVE
        S--xGEH: throw HouseholdInactiveException
        GEH-->>FE: 422 HOUSEHOLD_INACTIVE
    end
    opt Có CCCD/CMND
        S->>RR: existsByIdentityNumberAndDeletedAtIsNull(identityNumber)
        RR-->>S: boolean
    end
    break CCCD/CMND đã tồn tại
        S--xGEH: throw DuplicateException(identityNumber)
        GEH-->>FE: 409 DUPLICATE
    end
    S->>S: Mặc định entryType = MOVE_IN, entryDate = hôm nay
    alt entryType = TEMPORARY_RESIDENCE
        S->>S: status = TEMPORARY_RESIDENCE, statusUntil = endDate, moveInDate = startDate
    else MOVE_IN, BIRTH, EXISTING
        S->>S: status = RESIDING, moveInDate = entryDate
    end
    S->>RR: save(Resident: head = false)
    RR-->>S: Resident đã có id
    opt entryType khác EXISTING
        S->>MR: save(ResidentMovement: loại theo entryType, isInitial = true, recordedBy)
        MR-->>S: ResidentMovement
    end
    S-->>-C: ResidentResponse
    C-->>-FE: 201 ApiResponse (Thêm nhân khẩu thành công)
    FE-->>U: Đóng form, tải lại danh sách nhân khẩu
```

### 10.9 Xóa nhân khẩu (xóa mềm)

*Mã nguồn:* ResidentDetailPage.jsx · ResidentController.deleteResident() · ResidentService.deleteResident() — chỉ vai trò BQT

```mermaid
sequenceDiagram
    autonumber
    actor U as Ban quản trị
    box rgb(231,246,238) Frontend · React
        participant FE as ResidentDetailPage
    end
    box rgb(255,246,221) Backend · Spring Boot
        participant C as ResidentController
        participant S as ResidentService
        participant GEH as Global<br/>ExceptionHandler
    end
    box rgb(241,245,249) Spring Data JPA / PostgreSQL
        participant RR as ResidentRepository
        participant UR as AppUserRepository
        participant MR as ResidentMovement<br/>Repository
    end

    U->>FE: Bấm Xóa nhân khẩu và xác nhận
    FE->>+C: DELETE /residents/{id}
    Note over FE,C: Bearer JWT, hasRole(BQT) — xem SD-02
    C->>+S: deleteResident(id)
    S->>RR: findByIdAndDeletedAtIsNull(id)
    RR-->>S: Optional Resident
    break Không tìm thấy nhân khẩu
        S--xGEH: throw ResourceNotFoundException
        GEH-->>FE: 404 NOT_FOUND
    end
    break Nhân khẩu đang là chủ hộ
        S--xGEH: throw ResidentDeleteException(INVALID_NEW_HEAD)
        GEH-->>FE: 422 INVALID_NEW_HEAD (hãy đổi chủ hộ trước khi xóa)
    end
    S->>UR: existsByResidentId(id)
    UR-->>S: boolean
    break Nhân khẩu đang gắn với tài khoản đăng nhập
        S--xGEH: throw ResidentDeleteException(HAS_ACCOUNT)
        GEH-->>FE: 409 HAS_ACCOUNT
    end
    S->>MR: countByResident_IdAndIsInitialFalse(id)
    MR-->>S: movementCount
    break movementCount lớn hơn 0
        S--xGEH: throw ResidentDeleteException(HAS_HISTORY)
        GEH-->>FE: 409 HAS_HISTORY (suggestedAction = RECORD_MOVEMENT)
        FE-->>U: Gợi ý ghi nhận biến động thay vì xóa
    end
    S->>RR: save(resident.deletedAt = now)
    S-->>-C: void
    C-->>-FE: 204 No Content
    FE-->>U: Chuyển về /ho-gia-dinh/{householdId}
```

### 10.10 Ghi nhận biến động nhân khẩu

*Mã nguồn:* MovementPanel.jsx (MovementForm) · ResidentController.recordMovement() · ResidentService.recordMovement() — chỉ vai trò BQT

Dòng resident bị khóa bằng SELECT ... FOR UPDATE suốt transaction nên hai biến động đồng thời trên cùng một người sẽ được xử lý tuần tự. Khi chủ hộ rời hộ mà chưa chọn người thay, API trả HEAD_REQUIRED kèm danh sách ứng viên để form hiển thị và gửi lại.

```mermaid
sequenceDiagram
    autonumber
    actor U as Ban quản trị
    box rgb(231,246,238) Frontend · React
        participant FE as MovementForm<br/>(MovementPanel)
    end
    box rgb(255,246,221) Backend · Spring Boot
        participant C as ResidentController
        participant S as ResidentService
        participant GEH as Global<br/>ExceptionHandler
    end
    box rgb(241,245,249) Spring Data JPA / PostgreSQL
        participant RR as ResidentRepository
        participant MR as ResidentMovement<br/>Repository
        participant HR as HouseholdRepository
        participant UR as AppUserRepository
    end

    U->>FE: Chọn loại biến động, nhập ngày và thông tin liên quan
    FE->>FE: validateMovement(form, resident, history)
    FE->>+C: POST /residents/{id}/movements
    Note over FE,C: Bearer JWT, hasRole(BQT) — xem SD-02
    C->>+S: recordMovement(id, request, currentUser)
    S->>RR: findByIdForUpdate(id) — SELECT ... FOR UPDATE
    RR-->>S: Optional Resident (đã khóa dòng)
    break Không tìm thấy nhân khẩu
        S--xGEH: throw ResourceNotFoundException
        GEH-->>FE: 404 NOT_FOUND
    end
    break Thiếu loại, loại là BIRTH, note quá 500 ký tự, hoặc thiếu trường bắt buộc theo loại
        S--xGEH: throw AppValidationException(errors)
        GEH-->>FE: 400 VALIDATION_ERROR (errors theo từng trường)
    end
    break Đang MOVED_OUT hoặc DECEASED mà loại khác MOVE_IN
        S--xGEH: throw ResidentNotResidingException
        GEH-->>FE: 422 RESIDENT_NOT_RESIDING
    end
    break Trạng thái hiện tại không thuộc allowedFrom của loại biến động
        S--xGEH: throw InvalidTransitionException(allowedFrom)
        GEH-->>FE: 422 INVALID_TRANSITION
        FE->>C: GET /residents/{id} để lấy trạng thái mới nhất
    end
    break Ngày ở tương lai, trước ngày sinh, hoặc trước moveInDate
        S--xGEH: throw AppValidationException(errors)
        GEH-->>FE: 400 VALIDATION_ERROR
    end
    S->>MR: findFirstByResident_IdOrderByEffectiveDateDesc...(id)
    MR-->>S: Optional ResidentMovement (biến động gần nhất)
    break Ngày hiệu lực trước ngày của biến động gần nhất
        S--xGEH: throw AppValidationException
        GEH-->>FE: 400 VALIDATION_ERROR
    end
    opt Loại là TRANSFER hoặc MOVE_IN
        break TRANSFER tới chính hộ hiện tại
            S--xGEH: throw AppValidationException(newHouseholdId)
            GEH-->>FE: 400 VALIDATION_ERROR
        end
        S->>HR: findByIdAndDeletedAtIsNull(newHouseholdId)
        HR-->>S: Optional Household (hộ đích)
        break Không tìm thấy hộ đích hoặc hộ đích không ACTIVE
            S--xGEH: throw ResourceNotFoundException / HouseholdInactiveException
            GEH-->>FE: 404 NOT_FOUND / 422 HOUSEHOLD_INACTIVE
        end
    end
    opt Nhân khẩu là chủ hộ và loại là MOVE_OUT, DEATH hoặc TRANSFER
        S->>RR: findCandidatesForNewHead(householdId, residentId)
        RR-->>S: Danh sách thành viên khác đang RESIDING
        alt Có ứng viên
            break Request chưa có newHeadResidentId
                S--xGEH: throw HeadRequiredException(candidates)
                GEH-->>FE: 422 HEAD_REQUIRED (details.candidates)
                FE-->>U: Hiển thị danh sách ứng viên để chọn chủ hộ mới và gửi lại
            end
            S->>RR: findByIdAndDeletedAtIsNull(newHeadResidentId)
            RR-->>S: Optional Resident (chủ hộ mới)
            break Trùng người rời hộ, không tồn tại, khác hộ, đã là chủ hộ, hoặc không RESIDING
                S--xGEH: throw InvalidNewHeadException(reason)
                GEH-->>FE: 422 INVALID_NEW_HEAD
            end
            S->>RR: saveAndFlush(resident.head = false)
            S->>RR: saveAndFlush(newHead.head = true)
        else Không có ứng viên
            break Request vẫn gửi newHeadResidentId
                S--xGEH: throw InvalidNewHeadException(NOT_FOUND)
                GEH-->>FE: 422 INVALID_NEW_HEAD
            end
            S->>RR: saveAndFlush(resident.head = false)
        end
    end
    S->>S: Cập nhật resident theo loại: status, household, statusUntil, moveInDate, moveOutDate
    S->>RR: saveAndFlush(resident)
    RR-->>S: Resident sau cập nhật
    opt Loại là MOVE_OUT hoặc DEATH
        S->>UR: findByResidentId(residentId)
        UR-->>S: Optional AppUser
        opt Có tài khoản liên kết
            S->>UR: save(user.active = false)
        end
    end
    S->>MR: save(ResidentMovement: loại, effectiveDate, old/newHousehold, isInitial = false, recordedBy)
    MR-->>S: ResidentMovement
    S-->>-C: RecordMovementResponse(movement, resident)
    C-->>-FE: 201 ApiResponse (Ghi nhận biến động thành công)
    FE-->>U: Cập nhật trạng thái nhân khẩu và lịch sử biến động
```

### 10.11 Tìm kiếm nhanh hộ gia đình và nhân khẩu

*Mã nguồn:* SearchPage.jsx · SearchController.search() · SearchService.search() — vai trò BQT, ACCOUNTANT

```mermaid
sequenceDiagram
    autonumber
    actor U as BQT / Kế toán
    box rgb(231,246,238) Frontend · React
        participant FE as SearchPage
    end
    box rgb(255,246,221) Backend · Spring Boot
        participant C as SearchController
        participant S as SearchService
        participant GEH as Global<br/>ExceptionHandler
    end
    box rgb(241,245,249) Spring Data JPA / PostgreSQL
        participant HR as HouseholdRepository
        participant RR as ResidentRepository
    end

    U->>FE: Gõ từ khóa, chọn loại tìm kiếm
    FE->>FE: Bỏ qua nếu từ khóa ngắn hơn 2 hoặc dài hơn 100 ký tự
    FE->>FE: Debounce 300 ms, abort request trước đó
    FE->>+C: GET /search?keyword&type&limit
    Note over FE,C: Bearer JWT, hasAnyRole(BQT, ACCOUNTANT) — xem SD-02
    C->>+S: search(keyword, type, limit)
    break keyword không dài 2–100 ký tự, type không hợp lệ, hoặc limit ngoài 1–50
        S--xGEH: throw AppValidationException(errors)
        GEH-->>FE: 400 VALIDATION_ERROR
    end
    S->>S: escapeSqlLike(keyword)
    opt type = ALL hoặc HOUSEHOLD
        S->>HR: quickSearchHouseholds(keyword, limit)
        HR-->>S: Danh sách hộ (mã hộ, căn hộ, tầng, trạng thái, tên chủ hộ)
        S->>HR: countQuickSearchHouseholds(keyword)
        HR-->>S: totalHouseholds
    end
    opt type = ALL hoặc RESIDENT
        S->>RR: quickSearchResidents(keyword, limit)
        RR-->>S: Danh sách nhân khẩu kèm thông tin hộ
        S->>RR: countQuickSearchResidents(keyword)
        RR-->>S: totalResidents
        S->>S: Tính statusExpired theo statusUntil và ngày hôm nay
    end
    S->>S: Tổng hợp empty, totals, hasMore
    S-->>-C: SearchResponse(empty, households, residents, totals, hasMore)
    C-->>-FE: 200 ApiResponse(data = SearchResponse)
    FE-->>U: Hiển thị hai nhóm kết quả hoặc thông báo không tìm thấy
```

### 10.12 Cư dân gửi đề nghị (cập nhật hồ sơ, tạm vắng, tạm trú)

*Mã nguồn:* MyHouseholdPage.jsx · ResidentRequestForm.jsx · MeController.getMyHousehold() · ResidentRequestController.submitRequest() · ResidentRequestService.getMyHousehold() / submit() — chỉ vai trò RESIDENT

```mermaid
sequenceDiagram
    autonumber
    actor U as Cư dân
    box rgb(231,246,238) Frontend · React
        participant MP as MyHouseholdPage
        participant FE as ResidentRequestForm
    end
    box rgb(255,246,221) Backend · Spring Boot
        participant MC as MeController
        participant C as ResidentRequest<br/>Controller
        participant S as ResidentRequest<br/>Service
        participant GEH as Global<br/>ExceptionHandler
    end
    box rgb(241,245,249) Spring Data JPA / PostgreSQL
        participant RR as ResidentRepository
        participant MR as ResidentMovement<br/>Repository
        participant QR as ResidentRequest<br/>Repository
    end

    U->>MP: Mở trang Hộ của tôi
    MP->>MC: GET /me/household
    Note over MP,MC: Bearer JWT, hasRole(RESIDENT) — xem SD-02
    MC->>S: getMyHousehold(currentUser)
    S->>RR: findByIdAndDeletedAtIsNull(currentUser.residentId)
    RR-->>S: Resident và Household của người dùng
    S->>RR: findByHousehold_IdAndDeletedAtIsNullAndStatusIn(3 trạng thái còn ở hộ)
    RR-->>S: Danh sách thành viên
    S->>QR: findByHousehold_IdAndStatus(householdId, PENDING)
    QR-->>S: Các đề nghị đang chờ
    S-->>MC: MyHouseholdResponse
    MC-->>MP: 200 household, myResidentId, residents, pendingRequests
    U->>MP: Chọn loại đề nghị (và nhân khẩu nếu cần)
    MP->>FE: Mở form theo loại
    U->>FE: Điền thông tin và bấm Gửi
    FE->>FE: validateRequest(body, resident)
    FE->>+C: POST /me/resident-requests
    C->>+S: submit(currentUser, request)
    S->>RR: findByIdAndDeletedAtIsNull(currentUser.residentId)
    RR-->>S: Optional Resident (người gửi)
    break Tài khoản chưa gắn nhân khẩu
        S--xGEH: throw ResidentLinkRequiredException
        GEH-->>FE: 422 RESIDENT_LINK_REQUIRED
    end
    break Body thiếu type
        S--xGEH: throw AppValidationException
        GEH-->>FE: 400 VALIDATION_ERROR
    end
    break Hộ của người gửi không ACTIVE
        S--xGEH: throw HouseholdInactiveException
        GEH-->>FE: 422 HOUSEHOLD_INACTIVE
    end
    alt type = PROFILE_UPDATE
        S->>RR: findByIdAndDeletedAtIsNull(residentId)
        RR-->>S: Optional Resident (đối tượng)
        break Nhân khẩu không thuộc hộ của người gửi
            S--xGEH: throw ResidentNotInHouseholdException
            GEH-->>FE: 403 RESIDENT_NOT_IN_HOUSEHOLD
        end
        S->>S: validateProfileFields (Validator + ngày sinh), sai thì 400
        break Nhân khẩu MOVED_OUT / DECEASED, hoặc không có thay đổi
            S--xGEH: throw ResidentNotResidingException / NoChangesException
            GEH-->>FE: 422 RESIDENT_NOT_RESIDING / NO_CHANGES
        end
        opt Có đổi CCCD/CMND
            S->>RR: existsByIdentityNumberAndDeletedAtIsNullAndIdNot(CCCD mới, id)
            RR-->>S: boolean
            break CCCD mới trùng người khác
                S--xGEH: throw DuplicateException
                GEH-->>FE: 409 DUPLICATE
            end
        end
        S->>QR: findFirstByResident_IdAndTypeAndStatus(id, PROFILE_UPDATE, PENDING)
        QR-->>S: Optional ResidentRequest
        S->>S: proposed = hồ sơ đề nghị, beforeValues = hồ sơ hiện tại
    else type = TEMPORARY_ABSENCE
        S->>RR: findByIdAndDeletedAtIsNull(residentId)
        RR-->>S: Optional Resident (đối tượng)
        break Nhân khẩu không thuộc hộ của người gửi
            S--xGEH: throw ResidentNotInHouseholdException
            GEH-->>FE: 403 RESIDENT_NOT_IN_HOUSEHOLD
        end
        S->>MR: findFirstByResident_IdOrderByEffectiveDateDesc...(id)
        MR-->>S: Biến động gần nhất (để kiểm tra startDate)
        S->>S: validateAbsenceDates, sai thì 400
        break Nhân khẩu không ở trạng thái RESIDING
            S--xGEH: throw ResidentNotResidingException / InvalidTransitionException
            GEH-->>FE: 422 RESIDENT_NOT_RESIDING / INVALID_TRANSITION
        end
        S->>QR: findFirstByResident_IdAndTypeAndStatus(id, TEMPORARY_ABSENCE, PENDING)
        QR-->>S: Optional ResidentRequest
        S->>S: proposed = startDate, endDate
    else type = TEMPORARY_RESIDENCE
        S->>S: validateResidenceFields (ngày + thông tin khách), sai thì 400
        S->>RR: existsByIdentityNumberAndDeletedAtIsNull(CCCD của khách)
        RR-->>S: boolean
        break CCCD của khách đã có trong hệ thống
            S--xGEH: throw DuplicateException
            GEH-->>FE: 409 DUPLICATE
        end
        S->>QR: findPendingTemporaryResidenceIdByIdentityNumber(CCCD)
        QR-->>S: Optional id
        S->>S: proposed = startDate, endDate, person
    end
    break Đã có đề nghị cùng loại đang PENDING
        S--xGEH: throw PendingRequestExistsException(requestId)
        GEH-->>FE: 409 PENDING_REQUEST_EXISTS
        FE-->>U: Đưa liên kết tới đề nghị đang chờ
    end
    S->>QR: saveAndFlush(ResidentRequest: PENDING, submittedBy, submittedAt, proposed, beforeValues)
    QR-->>S: ResidentRequest đã có id
    Note over S,QR: Nếu DB báo DataIntegrityViolation (gửi đồng thời) thì cũng trả 409 PENDING_REQUEST_EXISTS
    S-->>-C: ResidentRequestResponse
    C-->>-FE: 201 ApiResponse (Đã gửi đề nghị, đang chờ Ban quản trị duyệt)
    FE-->>U: Chuyển tới /de-nghi/{id}
```

### 10.13 Ban quản trị duyệt đề nghị

*Mã nguồn:* ResidentRequestDetailPage.jsx · ResidentRequestController.approveRequest() · ResidentRequestService.approve() · ResidentService.recordMovement() / createResident() — chỉ vai trò BQT

ResidentRequestService gọi lại ResidentService trong cùng transaction, nên việc duyệt tái sử dụng toàn bộ kiểm tra của luồng ghi nhận biến động (SD-10) và thêm nhân khẩu (SD-08).

```mermaid
sequenceDiagram
    autonumber
    actor U as Ban quản trị
    box rgb(231,246,238) Frontend · React
        participant FE as ResidentRequest<br/>DetailPage
    end
    box rgb(255,246,221) Backend · Spring Boot
        participant C as ResidentRequest<br/>Controller
        participant S as ResidentRequest<br/>Service
        participant RS as ResidentService
        participant GEH as Global<br/>ExceptionHandler
    end
    box rgb(241,245,249) Spring Data JPA / PostgreSQL
        participant QR as ResidentRequest<br/>Repository
        participant RR as ResidentRepository
    end

    U->>FE: Mở chi tiết đề nghị
    FE->>C: GET /resident-requests/{id}
    C-->>FE: 200 ResidentRequestResponse (proposed, before, changes)
    U->>FE: Nhập ghi chú (tùy chọn) và xác nhận Duyệt
    FE->>+C: POST /resident-requests/{id}/approve (note)
    Note over FE,C: Bearer JWT, hasRole(BQT) — xem SD-02
    C->>+S: approve(id, approveRequest, bqtUser)
    S->>QR: findByIdForUpdate(id) — SELECT ... FOR UPDATE
    QR-->>S: Optional ResidentRequest (đã khóa dòng)
    break Không tìm thấy đề nghị
        S--xGEH: throw ResourceNotFoundException
        GEH-->>FE: 404 NOT_FOUND
    end
    break Trạng thái khác PENDING
        S--xGEH: throw RequestNotPendingException(status)
        GEH-->>FE: 409 REQUEST_NOT_PENDING
        FE->>C: GET /resident-requests/{id} để tải trạng thái mới nhất
    end
    break Hộ của đề nghị không ACTIVE
        S--xGEH: throw HouseholdInactiveException
        GEH-->>FE: 422 HOUSEHOLD_INACTIVE
    end
    alt type = PROFILE_UPDATE
        S->>RR: findByIdForUpdate(residentId) — SELECT ... FOR UPDATE
        RR-->>S: Optional Resident (đã khóa dòng)
        S->>S: calculateChanges(before, proposed), findOutdatedFields(resident, before, changes)
        break Nhân khẩu không còn, hoặc trường cần đổi đã khác beforeValues
            S--xGEH: throw RequestOutdatedException(outdatedFields)
            GEH-->>FE: 409 REQUEST_OUTDATED
            FE-->>U: Báo dữ liệu đã thay đổi, khóa nút Duyệt
        end
        opt Có đổi CCCD/CMND
            S->>RR: existsByIdentityNumberAndDeletedAtIsNullAndIdNot(CCCD mới, id)
            RR-->>S: boolean
            break CCCD mới trùng người khác
                S--xGEH: throw DuplicateException
                GEH-->>FE: 409 DUPLICATE
            end
        end
        S->>S: applyProfileChanges(resident, proposed, changes)
        S->>RR: save(resident)
    else type = TEMPORARY_ABSENCE
        S->>S: Dựng CreateMovementRequest(TEMPORARY_ABSENCE, startDate, endDate, note)
        S->>+RS: recordMovement(residentId, movementRequest, bqtUser)
        Note over RS,RR: Chạy toàn bộ luồng SD-10: khóa resident, kiểm tra chuyển trạng thái và ngày, lưu biến động
        break recordMovement ném lỗi 400 / 422
            RS--xGEH: exception của luồng biến động
            GEH-->>FE: Lỗi tương ứng, đề nghị vẫn PENDING (rollback)
        end
        RS-->>-S: RecordMovementResponse (movement.id)
    else type = TEMPORARY_RESIDENCE
        S->>RR: existsByIdentityNumberAndDeletedAtIsNull(CCCD của khách)
        RR-->>S: boolean
        break CCCD của khách đã có trong hệ thống
            S--xGEH: throw DuplicateException
            GEH-->>FE: 409 DUPLICATE
        end
        S->>+RS: createResident(householdId, CreateResidentRequest(TEMPORARY_RESIDENCE), bqtUser)
        Note over RS,RR: Chạy luồng SD-08: tạo Resident TEMPORARY_RESIDENCE và biến động ban đầu
        RS-->>-S: ResidentResponse (id nhân khẩu mới)
    end
    S->>QR: save(status = APPROVED, decidedBy, decidedAt, decisionNote, resultResidentId, resultMovementId)
    QR-->>S: ResidentRequest
    S-->>-C: ResidentRequestResponse (decision, result)
    C-->>-FE: 200 ApiResponse (Đã duyệt đề nghị)
    FE-->>U: Hiển thị trạng thái Đã duyệt
```

### 10.14 Từ chối đề nghị (BQT) và hủy đề nghị (cư dân)

*Mã nguồn:* ResidentRequestDetailPage.jsx · ResidentRequestController.rejectRequest() / cancelMyRequest() · ResidentRequestService.reject() / cancel()

```mermaid
sequenceDiagram
    autonumber
    actor U as BQT / Cư dân
    box rgb(231,246,238) Frontend · React
        participant FE as ResidentRequest<br/>DetailPage
    end
    box rgb(255,246,221) Backend · Spring Boot
        participant C as ResidentRequest<br/>Controller
        participant S as ResidentRequest<br/>Service
        participant GEH as Global<br/>ExceptionHandler
    end
    box rgb(241,245,249) Spring Data JPA / PostgreSQL
        participant QR as ResidentRequest<br/>Repository
    end

    alt BQT từ chối
        U->>FE: Nhập lý do từ chối và xác nhận
        FE->>+C: POST /resident-requests/{id}/reject (reason)
        Note over FE,C: hasRole(BQT) — xem SD-02. @Valid RejectRequest: reason bắt buộc, tối đa 500 ký tự
        C->>+S: reject(id, rejectRequest, bqtUser)
        S->>QR: findByIdForUpdate(id) — SELECT ... FOR UPDATE
        QR-->>S: Optional ResidentRequest
        break Không tìm thấy đề nghị
            S--xGEH: throw ResourceNotFoundException
            GEH-->>FE: 404 NOT_FOUND
        end
        break Trạng thái khác PENDING
            S--xGEH: throw RequestNotPendingException(status)
            GEH-->>FE: 409 REQUEST_NOT_PENDING
        end
        S->>QR: save(status = REJECTED, decidedBy = bqtUser, decidedAt, decisionReason)
        S-->>-C: ResidentRequestResponse
        C-->>-FE: 200 ApiResponse (Đã từ chối đề nghị)
    else Cư dân hủy
        U->>FE: Bấm Hủy đề nghị và xác nhận
        FE->>+C: POST /me/resident-requests/{id}/cancel
        Note over FE,C: hasRole(RESIDENT) — xem SD-02
        C->>+S: cancel(id, currentUser)
        S->>QR: findByIdForUpdate(id) — SELECT ... FOR UPDATE
        QR-->>S: Optional ResidentRequest
        break Không tìm thấy, hoặc không phải do người này gửi
            S--xGEH: throw ResourceNotFoundException
            GEH-->>FE: 404 NOT_FOUND
        end
        break Trạng thái khác PENDING
            S--xGEH: throw RequestNotPendingException(status)
            GEH-->>FE: 409 REQUEST_NOT_PENDING
        end
        S->>QR: save(status = CANCELLED, decidedBy = currentUser, decidedAt)
        S-->>-C: ResidentRequestResponse
        C-->>-FE: 200 ApiResponse (Đã hủy đề nghị)
    end
    FE-->>U: Hiển thị trạng thái mới của đề nghị
    opt Nhận 409 REQUEST_NOT_PENDING
        FE->>C: GET lại chi tiết đề nghị
        C-->>FE: Trạng thái do bên kia vừa quyết định
    end
```

### 10.15 Tạo và cập nhật khoản thu

*Mã nguồn:* FeeForm.jsx · FeeCategoryController.create() / update() · FeeCategoryService.create() / update() — vai trò ACCOUNTANT, BQT

```mermaid
sequenceDiagram
    autonumber
    actor U as Kế toán / BQT
    box rgb(231,246,238) Frontend · React
        participant FE as FeeForm<br/>(FeesPage)
    end
    box rgb(255,246,221) Backend · Spring Boot
        participant C as FeeCategory<br/>Controller
        participant S as FeeCategory<br/>Service
        participant GEH as Global<br/>ExceptionHandler
    end
    box rgb(241,245,249) Spring Data JPA / PostgreSQL
        participant FR as FeeCategory<br/>Repository
        participant VR as ReceivableRepository
    end

    U->>FE: Nhập thông tin khoản thu và bấm Lưu
    FE->>FE: validateFee(form)
    Note over FE,C: Bearer JWT, hasAnyRole(ACCOUNTANT, BQT) — xem SD-02
    alt Tạo mới
        FE->>+C: POST /fee-categories
        C->>+S: create(request)
        S->>S: Chuẩn hóa: code trim + IN HOA, name trim
        S->>FR: existsByCode(code)
        FR-->>S: boolean
        break Mã khoản thu đã tồn tại
            S--xGEH: throw FeeCategoryDuplicateException
            GEH-->>FE: 409 DUPLICATE
        end
        S->>S: Kiểm tra theo feeKind (MANDATORY: PER_AREA/FIXED, đơn giá, chu kỳ, hạn nộp 1–28. VOLUNTARY: MANUAL)
        break Có lỗi trong map errors
            S--xGEH: throw FeeCategoryValidationException(errors)
            GEH-->>FE: 400 VALIDATION_ERROR (errors theo từng trường)
        end
        S->>FR: save(FeeCategory: active = true)
        FR-->>S: FeeCategory đã có id
        S-->>-C: FeeCategoryResponse(inUse = false)
        C-->>-FE: 201 ApiResponse (Tạo danh mục khoản thu thành công)
    else Cập nhật
        FE->>+C: PUT /fee-categories/{id}
        C->>+S: update(id, request)
        S->>FR: findById(id)
        FR-->>S: Optional FeeCategory
        break Không tìm thấy khoản thu
            S--xGEH: throw ResourceNotFoundException
            GEH-->>FE: 404 NOT_FOUND
        end
        S->>S: Chuẩn hóa và kiểm tra như khi tạo
        break Có lỗi trong map errors
            S--xGEH: throw FeeCategoryValidationException(errors)
            GEH-->>FE: 400 VALIDATION_ERROR
        end
        S->>FR: existsByCodeIgnoreCaseAndIdNot(code, id)
        FR-->>S: boolean
        break Mã trùng với khoản thu khác
            S--xGEH: throw FeeCategoryDuplicateException
            GEH-->>FE: 409 DUPLICATE
        end
        S->>VR: existsByFeeCategory_Id(id)
        VR-->>S: inUse
        break inUse và có đổi code, feeKind, calculationMethod hoặc billingCycle
            S--xGEH: throw HasTransactionsException(errors)
            GEH-->>FE: 409 HAS_TRANSACTIONS (suggestedAction = CREATE_NEW)
        end
        S->>FR: save(category với các trường mới)
        FR-->>S: FeeCategory
        S-->>-C: FeeCategoryResponse(inUse)
        C-->>-FE: 200 ApiResponse (Cập nhật khoản thu thành công)
    end
    FE-->>U: Đóng form, tải lại danh mục khoản thu
```

### 10.16 Tính thử phí cho một hộ

*Mã nguồn:* FeePreview.jsx · FeeCalculationController.preview() · FeeCalculationService.preview() — vai trò ACCOUNTANT, BQT

```mermaid
sequenceDiagram
    autonumber
    actor U as Kế toán / BQT
    box rgb(231,246,238) Frontend · React
        participant FE as FeePreview<br/>(FeesPage)
    end
    box rgb(255,246,221) Backend · Spring Boot
        participant C as FeeCalculation<br/>Controller
        participant S as FeeCalculation<br/>Service
        participant GEH as Global<br/>ExceptionHandler
    end
    box rgb(241,245,249) Spring Data JPA / PostgreSQL
        participant HR as HouseholdRepository
        participant FR as FeeCategory<br/>Repository
    end

    U->>FE: Mở Tính thử trên một khoản thu, chọn hộ
    FE->>+C: POST /fee-calculation/preview (householdId, feeCategoryId)
    Note over FE,C: Bearer JWT, hasAnyRole(ACCOUNTANT, BQT) — xem SD-02. @Valid: hai id bắt buộc và lớn hơn 0
    C->>+S: preview(request)
    S->>HR: findByIdAndDeletedAtIsNull(householdId)
    HR-->>S: Optional Household
    break Không tìm thấy hộ
        S--xGEH: throw ResourceNotFoundException
        GEH-->>FE: 404 NOT_FOUND
    end
    break Hộ không ACTIVE
        S--xGEH: throw HouseholdInactiveException
        GEH-->>FE: 422 HOUSEHOLD_INACTIVE
    end
    S->>FR: findById(feeCategoryId)
    FR-->>S: Optional FeeCategory
    break Không tìm thấy khoản thu
        S--xGEH: throw ResourceNotFoundException
        GEH-->>FE: 404 NOT_FOUND
    end
    break Khoản thu đã ngừng sử dụng
        S--xGEH: throw FeeInactiveException
        GEH-->>FE: 422 FEE_INACTIVE
    end
    break Khoản VOLUNTARY hoặc cách tính MANUAL
        S--xGEH: throw FeeNotBillableException
        GEH-->>FE: 422 FEE_NOT_BILLABLE
    end
    alt calculationMethod = PER_AREA
        break Hộ chưa có diện tích
            S--xGEH: throw MissingAreaException(householdId)
            GEH-->>FE: 422 MISSING_AREA
        end
        S->>S: amount = round(area × unitPrice, 0, HALF_UP)
    else calculationMethod = FIXED
        S->>S: amount = round(unitPrice, 0, HALF_UP)
    end
    S-->>-C: FeeCalculationPreviewResponse(area, unitPrice, amount, formula)
    C-->>-FE: 200 ApiResponse(data = preview)
    Note over S,FR: Transaction readOnly, không ghi dữ liệu
    FE-->>U: Hiển thị công thức và số tiền
```

### 10.17 Quản lý kỳ thu: tạo, sửa, xóa

*Mã nguồn:* PeriodForm.jsx · PeriodDetailPage.jsx · BillingPeriodController · BillingPeriodService.create() / update() / delete() — vai trò ACCOUNTANT, BQT

```mermaid
sequenceDiagram
    autonumber
    actor U as Kế toán / BQT
    box rgb(231,246,238) Frontend · React
        participant FE as PeriodForm /<br/>PeriodDetailPage
    end
    box rgb(255,246,221) Backend · Spring Boot
        participant C as BillingPeriod<br/>Controller
        participant S as BillingPeriod<br/>Service
        participant GEH as Global<br/>ExceptionHandler
    end
    box rgb(241,245,249) Spring Data JPA / PostgreSQL
        participant PR as BillingPeriod<br/>Repository
    end

    Note over FE,C: Bearer JWT, hasAnyRole(ACCOUNTANT, BQT) — xem SD-02
    alt Tạo kỳ thu
        U->>FE: Nhập mã, tên, ngày bắt đầu, ngày kết thúc
        FE->>FE: validatePeriod(form)
        FE->>+C: POST /billing-periods
        C->>+S: create(request)
        break endDate trước startDate
            S--xGEH: throw InvalidBillingPeriodDateRangeException
            GEH-->>FE: 400 VALIDATION_ERROR
        end
        S->>PR: existsByCode(code)
        PR-->>S: boolean
        break Mã kỳ thu đã tồn tại
            S--xGEH: throw DuplicateException(code)
            GEH-->>FE: 409 DUPLICATE
        end
        S->>PR: findFirstByStartDateLessThanEqualAndEndDateGreaterThanEqual(endDate, startDate)
        PR-->>S: Optional BillingPeriod (kỳ bị chồng lấn)
        break Khoảng ngày chồng lấn kỳ khác
            S--xGEH: throw BillingPeriodOverlapException(id, code)
            GEH-->>FE: 422 PERIOD_OVERLAP
        end
        S->>PR: save(BillingPeriod: status = OPEN, generatedAt = null)
        PR-->>S: BillingPeriod đã có id
        S-->>-C: BillingPeriodResponse
        C-->>-FE: 201 ApiResponse (Tạo kỳ thu thành công)
        FE-->>U: Chuyển tới /ky-thu/{id}
    else Sửa kỳ thu
        U->>FE: Sửa mã, tên hoặc khoảng ngày
        FE->>+C: PUT /billing-periods/{id}
        C->>+S: update(id, request)
        S->>PR: findByIdForUpdate(id) — SELECT ... FOR UPDATE
        PR-->>S: Optional BillingPeriod
        break Không tìm thấy kỳ thu
            S--xGEH: throw ResourceNotFoundException
            GEH-->>FE: 404 NOT_FOUND
        end
        break Kỳ đã lập danh sách (generatedAt khác null)
            S--xGEH: throw BillingPeriodAlreadyGeneratedException
            GEH-->>FE: 409 ALREADY_GENERATED
        end
        break endDate trước startDate
            S--xGEH: throw InvalidBillingPeriodDateRangeException
            GEH-->>FE: 400 VALIDATION_ERROR
        end
        S->>PR: existsByCodeAndIdNot(code, id)
        PR-->>S: boolean
        break Mã trùng với kỳ thu khác
            S--xGEH: throw DuplicateException(code)
            GEH-->>FE: 409 DUPLICATE
        end
        S->>PR: findOverlappingPeriod(id, startDate, endDate)
        PR-->>S: Optional BillingPeriod
        break Khoảng ngày chồng lấn kỳ khác
            S--xGEH: throw BillingPeriodOverlapException(id, code)
            GEH-->>FE: 422 PERIOD_OVERLAP
        end
        S->>S: Gán code, name, startDate, endDate (entity managed, tự UPDATE khi commit)
        S-->>-C: BillingPeriodResponse
        C-->>-FE: 200 ApiResponse (Cập nhật kỳ thu thành công)
    else Xóa kỳ thu
        U->>FE: Bấm Xóa và xác nhận
        FE->>+C: DELETE /billing-periods/{id}
        C->>+S: delete(id)
        S->>PR: findByIdForUpdate(id) — SELECT ... FOR UPDATE
        PR-->>S: Optional BillingPeriod
        break Không tìm thấy kỳ thu
            S--xGEH: throw ResourceNotFoundException
            GEH-->>FE: 404 NOT_FOUND
        end
        break Kỳ đã lập danh sách
            S--xGEH: throw BillingPeriodAlreadyGeneratedException
            GEH-->>FE: 409 ALREADY_GENERATED
        end
        S->>PR: delete(period)
        S-->>-C: void
        C-->>-FE: 204 No Content
        FE-->>U: Chuyển về /ky-thu
    end
```

### 10.18 Lập danh sách khoản phải thu cho kỳ thu

*Mã nguồn:* PeriodDetailPage.jsx perform() · BillingGenerationController.generate() · BillingGenerationService.generate() · ReceivableRepository — vai trò ACCOUNTANT, BQT

Hai lần gọi (xem trước và lập thật) đi qua cùng một phương thức generate. Khóa trên kỳ thu và trên các khoản thu MANDATORY bảo đảm hai người bấm cùng lúc không sinh trùng khoản phải thu và khoản ONE_TIME chỉ được tính một lần.

```mermaid
sequenceDiagram
    autonumber
    actor U as Kế toán / BQT
    box rgb(231,246,238) Frontend · React
        participant FE as PeriodDetailPage
    end
    box rgb(255,246,221) Backend · Spring Boot
        participant C as BillingGeneration<br/>Controller
        participant S as BillingGeneration<br/>Service
        participant GEH as Global<br/>ExceptionHandler
    end
    box rgb(241,245,249) Spring Data JPA / PostgreSQL
        participant PR as BillingPeriod<br/>Repository
        participant VR as ReceivableRepository
    end

    Note over FE,C: Bearer JWT, hasAnyRole(ACCOUNTANT, BQT) — xem SD-02
    U->>FE: Bấm Xem trước
    FE->>+C: POST /billing-periods/{id}/generate?dryRun=true
    C->>+S: generate(id, dryRun = true, currentUser)
    Note over S,VR: Chạy các bước kiểm tra và tính toán như lần lập thật bên dưới, không INSERT
    S-->>-C: BillingGenerationResponse(dryRun = true)
    C-->>-FE: 200 generatedCount, householdCount, totalAmount, byFee, skipped, inactiveHouseholdCount
    FE-->>U: Hiển thị bản xem trước và nút Xác nhận lập
    U->>FE: Xác nhận lập danh sách
    FE->>+C: POST /billing-periods/{id}/generate
    C->>+S: generate(id, dryRun = false, currentUser)
    S->>PR: findByIdForUpdate(id) — SELECT ... FOR UPDATE
    PR-->>S: Optional BillingPeriod (đã khóa dòng)
    break Không tìm thấy kỳ thu
        S--xGEH: throw ResourceNotFoundException
        GEH-->>FE: 404 NOT_FOUND
    end
    break Kỳ đã CLOSED
        S--xGEH: throw BillingPeriodClosedException
        GEH-->>FE: 422 PERIOD_CLOSED
    end
    break Kỳ đã lập danh sách
        S--xGEH: throw BillingPeriodAlreadyGeneratedException
        GEH-->>FE: 409 ALREADY_GENERATED
        FE->>C: GET /billing-periods/{id} để đồng bộ trạng thái
    end
    S->>VR: lockActiveMandatoryFeeCategories() — SELECT ... FOR UPDATE
    VR-->>S: Danh sách id khoản thu đã khóa
    S->>VR: countEligibleFees()
    VR-->>S: Số khoản thu đủ điều kiện
    break Không có khoản thu đủ điều kiện
        S--xGEH: throw NoActiveFeeException
        GEH-->>FE: 422 NO_ACTIVE_FEE
    end
    S->>VR: getGenerationAggregates()
    VR-->>S: Theo từng khoản thu: receivableCount, totalAmount
    S->>VR: getSkippedReceivables()
    VR-->>S: Các cặp hộ – khoản thu PER_AREA thiếu diện tích
    break Tổng receivableCount = 0
        S--xGEH: throw NothingToGenerateException(skipped)
        GEH-->>FE: 422 NOTHING_TO_GENERATE (details.skipped)
    end
    S->>VR: countHouseholdsToGenerate(), countInactiveHouseholds()
    VR-->>S: householdCount, inactiveHouseholdCount
    S->>VR: generateReceivables(periodId, userId) — INSERT ... SELECT hộ ACTIVE × khoản thu đủ điều kiện
    VR-->>S: insertedCount
    break insertedCount khác generatedCount
        S--xC: throw IllegalStateException (không có handler riêng)
        C-->>FE: 500 Internal Server Error, rollback toàn bộ
    end
    S->>PR: save(period.generatedAt = now, generatedBy = currentUser)
    S-->>-C: BillingGenerationResponse(dryRun = false)
    C-->>-FE: 200 ApiResponse (Lập danh sách khoản thu thành công)
    FE->>C: GET /billing-periods/{id}
    C-->>FE: BillingPeriodDetailResponse (kèm summary)
    FE-->>U: Đã lập danh sách khoản phải thu
    opt Lỗi TIMEOUT, NETWORK_ERROR hoặc 5xx ở lần lập thật
        FE->>C: GET /billing-periods/{id} (reconcile)
        C-->>FE: generated = true / false
        FE-->>U: Báo đúng tình trạng kỳ trước khi cho lập lại
    end
```

### 10.19 Đóng sổ và mở lại kỳ thu

*Mã nguồn:* PeriodDetailPage.jsx · BillingPeriodController.updateStatus() · BillingPeriodService.updateStatus() — chỉ vai trò BQT

```mermaid
sequenceDiagram
    autonumber
    actor U as Ban quản trị
    box rgb(231,246,238) Frontend · React
        participant FE as PeriodDetailPage
    end
    box rgb(255,246,221) Backend · Spring Boot
        participant C as BillingPeriod<br/>Controller
        participant S as BillingPeriod<br/>Service
        participant GEH as Global<br/>ExceptionHandler
    end
    box rgb(241,245,249) Spring Data JPA / PostgreSQL
        participant PR as BillingPeriod<br/>Repository
    end

    U->>FE: Bấm Đóng sổ hoặc Mở lại và xác nhận
    FE->>+C: PATCH /billing-periods/{id}/status (status)
    Note over FE,C: Bearer JWT, hasRole(BQT) — xem SD-02
    C->>+S: updateStatus(id, request, currentUser)
    S->>PR: findByIdForUpdate(id) — SELECT ... FOR UPDATE
    PR-->>S: Optional BillingPeriod (đã khóa dòng)
    break Không tìm thấy kỳ thu
        S--xGEH: throw ResourceNotFoundException
        GEH-->>FE: 404 NOT_FOUND
    end
    alt Trạng thái yêu cầu trùng trạng thái hiện tại
        S->>S: Không thay đổi gì
    else Yêu cầu CLOSED
        break Kỳ chưa lập danh sách (generatedAt = null)
            S--xGEH: throw PeriodNotGeneratedException
            GEH-->>FE: 422 PERIOD_NOT_GENERATED
        end
        S->>S: status = CLOSED, closedAt = now, closedBy = currentUser
    else Yêu cầu OPEN
        S->>S: status = OPEN, closedAt = null, closedBy = null
    end
    Note over S,PR: Entity đang managed nên UPDATE billing_period tự chạy khi commit
    S-->>-C: BillingPeriodResponse
    C-->>-FE: 200 ApiResponse (Cập nhật trạng thái kỳ thu thành công)
    FE->>C: GET /billing-periods/{id}
    C-->>FE: BillingPeriodDetailResponse
    FE-->>U: Hiển thị trạng thái mới của kỳ thu
```

### 10.20 Quản lý danh mục căn hộ (US-38)

*Mã nguồn:* ApartmentsPage.jsx · ApartmentController · ApartmentService — BQT

```mermaid
sequenceDiagram
    autonumber
    actor U as Ban quản trị
    box rgb(231,246,238) Frontend · React
        participant FE as ApartmentsPage<br/>+ ApartmentForm
    end
    box rgb(255,246,221) Backend · Spring Boot
        participant C as ApartmentController
        participant S as ApartmentService
    end
    box rgb(241,245,249) JPA / PostgreSQL
        participant AR as ApartmentRepository
    end
    U->>FE: Nhập số căn hộ, tầng, diện tích, bấm Lưu
    FE->>+C: POST /apartments (hoặc PUT /apartments/{id})
    Note over FE,C: Bearer JWT, hasRole(BQT) — xem SD-02
    C->>+S: createApartment / updateApartment
    S->>AR: existsByApartmentNo (trừ chính nó khi sửa)
    AR-->>S: boolean
    alt Số căn hộ đã tồn tại
        S-->>C: throw DuplicateException(apartmentNo)
        C-->>FE: 409 DUPLICATE
        FE-->>U: Báo lỗi tại trường Số căn hộ
    else Hợp lệ
        S->>AR: save(Apartment)
        AR-->>S: Apartment
        S-->>-C: ApartmentResponse
        C-->>-FE: 201 / 200 ApiResponse
        FE-->>U: Đóng form, tải lại danh sách
    end
```

### 10.21 Thu tiền mặt và lập phiếu thu (US-15)

*Mã nguồn:* CashPaymentPage.jsx · PaymentController.payCash() · PaymentService.payCash() — ACCOUNTANT, BQT

```mermaid
sequenceDiagram
    autonumber
    actor U as Kế toán / BQT
    box rgb(231,246,238) Frontend · React
        participant FE as CashPaymentPage
    end
    box rgb(255,246,221) Backend · Spring Boot
        participant DC as DebtTrackingController
        participant C as PaymentController
        participant S as PaymentService
    end
    box rgb(241,245,249) JPA / PostgreSQL
        participant HR as HouseholdRepository
        participant RR as ReceivableRepository
        participant PR as PaymentReceiptRepository
    end
    U->>FE: Chọn hộ (HouseholdPicker)
    FE->>+DC: GET /households/{id}/debt-details
    DC-->>-FE: Các khoản còn nợ của hộ ở mọi kỳ (kèm version)
    U->>FE: Chọn khoản, nhập số tiền, ngày thu, ghi chú
    FE->>+C: POST /payments/cash {householdId, paymentDate, note, items[receivableId, amount, expectedVersion]}
    C->>+S: payCash(request, currentUser)
    S->>S: Kiểm tra ngày thu không ở tương lai, không trùng receivableId (400)
    S->>HR: findByIdAndDeletedAtIsNull(householdId)
    HR-->>S: Optional Household
    break Không tìm thấy hộ
        S-->>C: ResourceNotFoundException
        C-->>FE: 404 NOT_FOUND
    end
    break Hộ không ACTIVE
        S-->>C: HouseholdInactiveException
        C-->>FE: 422 HOUSEHOLD_INACTIVE
    end
    loop Từng receivableId theo thứ tự tăng dần
        S->>RR: findByIdForUpdate(id) (SELECT … FOR UPDATE)
        RR-->>S: Receivable (đã khóa)
        S->>S: Thuộc hộ? Kỳ chưa CLOSED? version == expectedVersion?<br/>outstanding > 0? amount (làm tròn) > 0 và ≤ outstanding?
        break Khoản vi phạm
            S-->>C: 400 VALIDATION_ERROR / 422 PERIOD_CLOSED / 409 VERSION_CONFLICT<br/>409 RECEIVABLE_ALREADY_PAID / 422 INVALID_PAYMENT_AMOUNT
            C-->>FE: ApiErrorResponse, cả giao dịch rollback
        end
        S->>RR: saveAndFlush(paidAmount mới, status PAID / PARTIALLY_PAID)
    end
    S->>PR: save(PaymentReceipt CASH + các PaymentReceiptDetail)
    PR-->>S: PaymentReceipt
    S-->>-C: CashPaymentResponse
    C-->>-FE: 201 ApiResponse<CashPaymentResponse>
    FE-->>U: Chuyển tới /phieu-thu/{id}
```

### 10.22 Theo dõi công nợ theo kỳ thu (US-16)

*Mã nguồn:* DebtTrackingPage.jsx · DebtTrackingController · DebtTrackingService — ACCOUNTANT, BQT

```mermaid
sequenceDiagram
    autonumber
    actor U as Kế toán / BQT
    participant FE as DebtTrackingPage
    participant C as DebtTrackingController
    participant S as DebtTrackingService
    participant DB as PostgreSQL
    U->>FE: Chọn kỳ thu, trạng thái, từ khóa
    par Tổng quan
        FE->>C: GET /billing-periods/{id}/debt-summary
        C->>S: getDebtSummary(periodId)
    and Danh sách
        FE->>C: GET /billing-periods/{id}/household-debts?status&keyword&page
        C->>S: getHouseholdDebts(...)
    end
    S->>DB: Kiểm tra kỳ đã generatedAt
    alt Kỳ chưa lập danh sách
        S-->>C: PeriodNotGeneratedException
        C-->>FE: 422 PERIOD_NOT_GENERATED
    else Đã lập
        S->>DB: Tổng hợp receivable theo hộ (phải thu, đã thu, còn nợ, quá hạn)
        DB-->>S: Kết quả
        S-->>C: Summary + PageResponse
        C-->>FE: 200 ApiResponse
        FE-->>U: Thẻ tổng quan và bảng công nợ
    end
    opt Xem chi tiết một hộ
        FE->>C: GET /households/{id}/debt-details?billingPeriodId&status
        C->>S: getHouseholdDebtDetails(id, billingPeriodId, status)
        S-->>C: Các khoản phải thu của hộ (đã thu, còn nợ, quá hạn, version)
        C-->>FE: 200
    end
```

### 10.23 Cư dân xem công nợ và lịch sử thanh toán (US-17)

*Mã nguồn:* MyFinancePage.jsx · MeController · MeFinanceService (resolveLinkedHousehold) — RESIDENT

```mermaid
sequenceDiagram
    autonumber
    actor U as Cư dân
    participant FE as MyFinancePage
    participant C as MeController
    participant S as MeFinanceService
    participant H as ResidentRepository
    participant DB as PostgreSQL
    U->>FE: Mở /cong-no-cua-toi
    FE->>C: GET /me/receivables/summary, /me/receivables?billingPeriodId&status, /me/payments?year
    C->>S: getMyReceivablesSummary / getMyReceivables / getMyPayments(currentUser)
    S->>H: resolveLinkedHousehold: findByIdAndDeletedAtIsNull(residentId)
    alt Tài khoản không gắn nhân khẩu / hộ
        H-->>S: không có
        S-->>C: ResidentLinkRequiredException
        C-->>FE: 422 RESIDENT_LINK_REQUIRED
    else Có hộ
        H-->>S: Resident → Household
        S->>DB: Receivable / PaymentReceipt WHERE household_id = hộ của tài khoản
        DB-->>S: Dữ liệu
        S-->>C: Response
        C-->>FE: 200 ApiResponse
        FE-->>U: Tổng còn nợ, khoản theo kỳ, lịch sử phiếu thu
    end
    opt Mở một phiếu thu
        FE->>C: GET /me/payments/{id}
        C->>S: getMyPaymentById(currentUser, id)
        S->>DB: findByIdAndHouseholdIdWithDetails(id, hộ của tài khoản)
        alt Phiếu thuộc hộ khác
            S-->>C: AccessDeniedException
            C-->>FE: 403 FORBIDDEN
        else Phiếu không tồn tại
            S-->>C: ResourceNotFoundException
            C-->>FE: 404 NOT_FOUND
        else Thuộc hộ mình
            S-->>C: PaymentReceiptDetailResponse
            C-->>FE: 200 ApiResponse
        end
    end
```

### 10.24 Xem thông tin chuyển khoản / QR (US-21)

*Mã nguồn:* PaymentInfoPage.jsx · MePaymentController · PaymentInfoService · HouseholdDueService — RESIDENT

```mermaid
sequenceDiagram
    autonumber
    actor U as Cư dân
    participant FE as PaymentInfoPage
    participant C as MePaymentController
    participant S as PaymentInfoService
    participant H as CurrentHouseholdResolver
    participant D as HouseholdDueService
    participant BR as BankPaymentConfigRepository
    U->>FE: Mở /chuyen-khoan, chọn kỳ
    FE->>C: GET /me/payment-info?billingPeriodId
    C->>S: getMyPaymentInfo(user, periodId, householdId?)
    S->>H: resolve(user)
    H-->>S: Household
    alt householdId truyền lên khác hộ của mình
        S-->>C: ForbiddenException
        C-->>FE: 403 FORBIDDEN
    end
    S->>S: resolvePeriod(periodId, household)
    alt periodId truyền lên không tồn tại
        S-->>C: ResourceNotFoundException
        C-->>FE: 404 NOT_FOUND
    end
    Note over S: Không truyền kỳ: lấy kỳ OPEN gần nhất có khoản của hộ<br/>(không có kỳ nào → allPaid = true)
    S->>D: getHouseholdDue(periodId, household)
    D-->>S: outstandingAmount
    alt Không còn nợ
        S-->>C: allPaid = true
        C-->>FE: 200
        FE-->>U: Hộ đã thanh toán đủ
    else Còn nợ
        S->>BR: findFirstByActiveTrueOrderByIdDesc()
        alt Chưa cấu hình
            S-->>C: ResourceNotFoundException
            C-->>FE: 404 NOT_FOUND
        else Có cấu hình
            S->>S: buildTransferSyntax(mẫu, số căn hộ / mã hộ, mã kỳ)
            S-->>C: Số tiền, ngân hàng, số TK, QR, nội dung CK
            C-->>FE: 200
            FE-->>U: Hiển thị QR và nút sao chép nội dung
        end
    end
```

### 10.25 Ghi nhận đóng góp cho đợt vận động (US-18)

*Mã nguồn:* DonationForm.jsx · DonationCampaignController.recordDonation() · DonationCampaignService — BQT, ACCOUNTANT

```mermaid
sequenceDiagram
    autonumber
    actor U as BQT / Kế toán
    participant FE as DonationCampaignDetailPage
    participant C as DonationCampaignController
    participant S as DonationCampaignService
    participant DB as Repositories
    U->>FE: Nhập người góp, hộ / nhân khẩu (tùy chọn), số tiền, ngày
    FE->>C: POST /donation-campaigns/{id}/donations
    C->>S: recordDonation(campaignId, request, user)
    S->>S: donationDate ≤ hôm nay?
    S->>DB: findById(campaign)
    alt Đợt CLOSED hoặc quá endDate
        S-->>C: CampaignClosedException
        C-->>FE: 422 CAMPAIGN_CLOSED
    end
    opt Có householdId / residentId
        S->>DB: Tìm hộ, nhân khẩu, kiểm tra nhân khẩu thuộc hộ
    end
    S->>S: amount làm tròn > 0?
    S->>DB: save(DonationRecord, recordedBy = user)
    DB-->>S: DonationRecord
    S-->>C: DonationRecordResponse
    C-->>FE: 201
    FE-->>U: Cập nhật tổng tiền và danh sách
```

### 10.26 Lập biên bản bàn giao tiền đóng góp (US-36)

*Mã nguồn:* DonationStatisticsPage.jsx · DonationStatisticsController.createHandover() · DonationHandoverController.export() · DonationHandoverService · ExportService (POI / OpenPDF)

```mermaid
sequenceDiagram
    autonumber
    actor U as BQT
    participant FE as DonationStatisticsPage
    participant C as DonationStatisticsController
    participant HC as DonationHandoverController
    participant S as DonationHandoverService
    participant DB as Repositories / JDBC
    participant X as ExportService
    U->>FE: Nhập bên nhận, ngày giao, số tiền
    FE->>C: POST /donation-campaigns/{id}/handovers
    C->>S: create(campaignId, request, user)
    S->>DB: Khóa đợt (FOR UPDATE), tổng đã nhận
    alt Không có đóng góp
        S-->>C: 422 NO_DONATIONS
    else Đợt chưa kết thúc
        S-->>C: 422 CAMPAIGN_NOT_ENDED
    else Ngày giao ở tương lai / trước ngày bắt đầu, hoặc số tiền ≤ 0
        S-->>C: 400 VALIDATION_ERROR
    else Số tiền > số còn lại chưa bàn giao
        S-->>C: 422 HANDOVER_AMOUNT_EXCEEDED
    else Hợp lệ
        S->>DB: INSERT donation_handover (ACTIVE, mã BBGN-yyyyMM-xxxx)
        S-->>C: Biên bản (Map)
        C-->>FE: 201
        U->>FE: Tải biên bản
        FE->>HC: GET /donation-handovers/{id}/export?format=pdf|docx
        HC->>S: export(id, format, user)
        S->>X: render(document, format)
        X-->>S: bytes
        S->>DB: Ghi report_access_log (EXPORT)
        S-->>HC: ExportFile
        HC-->>FE: 200 (file đính kèm)
    end
```

### 10.27 Nhập khoản thu hộ bằng file Excel (US-29)

*Mã nguồn:* UtilityChargesPage.jsx · UtilityChargeController.importFile() · UtilityImportService · UtilityChargeService

```mermaid
sequenceDiagram
    autonumber
    actor U as Kế toán
    participant FE as UtilityChargesPage
    participant C as UtilityChargeController
    participant I as UtilityImportService
    participant S as UtilityChargeService
    participant DB as PostgreSQL
    U->>FE: Chọn kỳ, loại dịch vụ, tải file mẫu
    FE->>C: GET /billing-periods/{id}/utility-charges/import-template?serviceType
    C->>I: template(periodId, serviceType)
    I-->>FE: File .xlsx liệt kê sẵn các hộ
    U->>FE: Chọn file đã điền, bấm Kiểm tra
    FE->>C: POST .../import (multipart, serviceType, dryRun=true)
    C->>I: importFile(periodId, file, serviceType, dryRun, user)
    alt Thiếu serviceType
        I-->>FE: 400 VALIDATION_ERROR
    end
    I->>S: openContext(periodId, serviceType, user)
    alt Kỳ không OPEN / chưa có đơn giá
        S-->>FE: 422 PERIOD_CLOSED / PERIOD_NOT_OPEN / UTILITY_RATE_NOT_CONFIGURED
    end
    I->>I: Kiểm tra .xlsx, ≤ 5 MB, dòng tiêu đề, đủ cột bắt buộc
    alt File sai định dạng / quá lớn / thiếu cột
        I-->>FE: 400 VALIDATION_ERROR (errors.file)
    end
    loop Từng dòng dữ liệu
        I->>S: compute(ctx, item) — mã hộ tồn tại, không trùng, chỉ số hợp lệ, hộ ACTIVE
        alt Dòng lỗi
            I->>I: Ghi lỗi theo dòng, bỏ qua dòng
        else Dòng hợp lệ và dryRun = false
            S->>DB: persist — upsert utility_charge + receivable liên kết
            Note over S,DB: Khoản đã thu mà số tiền đổi → UTILITY_CHARGE_LOCKED,<br/>ghi thành lỗi của dòng
        else Dòng hợp lệ và dryRun = true
            I->>I: Chỉ đếm thành công (không ghi DB, chưa kiểm tra khóa khoản đã thu)
        end
    end
    I-->>C: totalRows, successCount, failedCount, errors[]
    C-->>FE: 200 Kết quả nhập (lỗi theo dòng không làm hỏng request)
    FE-->>U: Bảng kết quả và lỗi theo dòng
```

### 10.28 Gửi thông báo thu phí (US-24)

*Mã nguồn:* PeriodNotifications.jsx · BillingNotificationController · NotificationService · NotificationChannel (InAppNotificationChannel)

```mermaid
sequenceDiagram
    autonumber
    actor U as Kế toán / BQT
    participant FE as PeriodDetailPage
    participant C as BillingNotificationController
    participant S as NotificationService
    participant D as NotificationChannel
    participant DB as PostgreSQL
    U->>FE: Bấm Gửi thông báo thu phí
    FE->>C: POST /billing-periods/{id}/notifications/fee-notices
    C->>S: sendFeeNotices(periodId, request, user)
    S->>DB: SELECT billing_period FOR UPDATE
    alt Kỳ không tồn tại
        S-->>C: 404 NOT_FOUND
    else Kỳ chưa lập danh sách
        S-->>C: 422 PERIOD_NOT_GENERATED
    else Đã có batch FEE_NOTICE
        S-->>C: 409 ALREADY_NOTIFIED
    else Không có hộ ACTIVE có tổng phải thu > 0
        S-->>C: 422 NO_TARGET_HOUSEHOLDS
    else Hợp lệ
        S->>DB: INSERT notification_batch
        loop Từng hộ (household_notification)
            alt Không có kênh liên lạc (không có tài khoản cư dân / SĐT chủ hộ)
                S->>S: SKIPPED (không gọi kênh)
            else Có kênh liên lạc
                S->>D: attemptDelivery → deliver(notification)
                alt Kênh lỗi
                    D-->>S: Exception → FAILED (lưu lỗi)
                else Thành công
                    D-->>S: SENT (sentAt)
                end
            end
        end
        S->>DB: INSERT household_notification (saveAll)
        S->>DB: Cập nhật batch COMPLETED / PARTIAL_FAILURE / FAILED
        S-->>C: NotificationBatchResponse
        C-->>FE: 201
        FE-->>U: Số đã gửi, lỗi, bỏ qua
    end
```

### 10.29 Nhắc nợ và gửi lại (US-25)

*Mã nguồn:* PeriodNotifications.jsx · NotificationBatchDetailPage.jsx · BillingNotificationController.sendDebtReminders() · NotificationController.retry() · NotificationService

```mermaid
sequenceDiagram
    autonumber
    actor U as Kế toán / BQT
    participant FE as Frontend
    participant C as Controllers
    participant S as NotificationService
    participant D as NotificationChannel
    U->>FE: Nhắc nợ (overdueOnly mặc định true)
    FE->>C: POST /billing-periods/{id}/notifications/debt-reminders
    C->>S: sendDebtReminders(periodId, request{overdueOnly, customMessage}, user)
    alt Kỳ không tồn tại
        S-->>FE: 404 NOT_FOUND
    else Kỳ chưa lập danh sách
        S-->>FE: 422 PERIOD_NOT_GENERATED
    else Không có hộ còn nợ (quá hạn nếu overdueOnly)
        S-->>FE: 422 NO_OVERDUE_HOUSEHOLDS
    else Có hộ
        S->>D: attemptDelivery cho từng hộ có kênh liên lạc (như 10.28)
        S-->>FE: 201 batch DEBT_REMINDER
    end
    U->>FE: Mở chi tiết đợt gửi, bấm Gửi lại
    FE->>C: POST /notifications/batches/{batchId}/retry
    C->>S: retry(batchId)
    alt Không tìm thấy đợt gửi
        S-->>FE: 404 NOT_FOUND
    else Không còn hộ ở trạng thái FAILED
        S-->>FE: 422 NO_TARGET_HOUSEHOLDS
    else Có
        S->>D: deliver lại các household_notification FAILED
        S-->>FE: 200 batch đã cập nhật
    end
```

### 10.30 Gửi thông báo chung (US-26)

*Mã nguồn:* BroadcastForm.jsx · NotificationController.broadcast() · NotificationService — BQT

```mermaid
sequenceDiagram
    autonumber
    actor U as BQT
    participant FE as NotificationsPage
    participant C as NotificationController
    participant S as NotificationService
    participant DB as PostgreSQL
    U->>FE: Soạn tiêu đề, nội dung, loại, đối tượng
    FE->>C: POST /notifications/broadcast {type, targetType, householdIds / floors}
    C->>S: broadcast(request, user)
    S->>S: Kiểm tra loại (≠ FEE_NOTICE, DEBT_REMINDER) và tham số đối tượng
    alt Loại không hợp lệ / thiếu householdIds, floors
        S-->>FE: 400 VALIDATION_ERROR
    end
    S->>DB: Tìm hộ đích (SINGLE_HOUSEHOLD / HOUSEHOLD_GROUP / BY_FLOOR / ALL_HOUSEHOLDS)
    alt Có householdId không tồn tại
        S-->>FE: 400 VALIDATION_ERROR
    else SINGLE_HOUSEHOLD: hộ không ACTIVE
        S-->>FE: 422 HOUSEHOLD_INACTIVE
    else Không có hộ nhận (nhóm / tầng chỉ lấy hộ ACTIVE)
        S-->>FE: 422 NO_TARGET_HOUSEHOLDS
    else Hợp lệ
        S->>S: resolvePriority: GENERAL giữ mức đã chọn (mặc định NORMAL), loại khác → IMPORTANT
        S->>DB: Tạo NotificationBatch (targetType = request.targetType), gửi từng hộ
        S-->>FE: 201 NotificationBatchResponse
        FE-->>U: Đóng form, hiện kết quả gửi, tải lại danh sách đợt gửi
    end
```

### 10.31 Cư dân xem và đánh dấu đã đọc thông báo (US-27)

*Mã nguồn:* MyNotificationsPage.jsx · MeNotificationController · ResidentNotificationService — RESIDENT

```mermaid
sequenceDiagram
    autonumber
    actor U as Cư dân
    participant FE as MyNotificationsPage
    participant C as MeNotificationController
    participant S as ResidentNotificationService
    participant DB as PostgreSQL
    U->>FE: Mở /thong-bao (lọc quan trọng / loại / chưa đọc)
    FE->>C: GET /me/notifications?importantOnly&type&unreadOnly&page&size
    C->>S: list(user, importantOnly, type, unreadOnly, page, size)
    S->>S: CurrentHouseholdResolver.resolve(user) (422 RESIDENT_LINK_REQUIRED nếu chưa liên kết)
    S->>DB: household_notification SENT của hộ, mới nhất trước
    DB-->>S: Trang kết quả
    S-->>FE: 200 PageResponse
    U->>FE: Mở một thông báo trong danh sách (hiện nội dung ngay)
    opt Thông báo chưa đọc
        FE->>C: PATCH /me/notifications/{id}/read
        C->>S: markRead(user, id)
        S->>DB: findById(id)
        alt Không tồn tại / không ở trạng thái SENT
            S-->>FE: 404 NOT_FOUND
        else Thuộc hộ khác
            S-->>FE: 403 FORBIDDEN
        else Thuộc hộ
            S->>DB: read = true, readAt = now
            S-->>FE: 200 thông báo đã cập nhật
        end
    end
    opt Đánh dấu tất cả
        FE->>C: PATCH /me/notifications/read-all
        C->>S: markAllRead(user)
        S-->>FE: 200 updatedCount
    end
```

### 10.32 Cư dân gửi góp ý (US-33)

*Mã nguồn:* FeedbackPage.jsx · MeFeedbackController · FeedbackService — RESIDENT

```mermaid
sequenceDiagram
    autonumber
    actor U as Cư dân
    participant FE as FeedbackPage
    participant C as MeFeedbackController
    participant S as FeedbackService
    participant DB as PostgreSQL (feedback)
    U->>FE: Chọn loại, nhập tiêu đề, nội dung (điểm nếu đánh giá dịch vụ)
    FE->>C: POST /me/feedbacks
    C->>S: create(request, user)
    S->>S: Kiểm tra dữ liệu, SERVICE_RATING bắt buộc có rating, link đính kèm http(s)
    alt Dữ liệu không hợp lệ
        S-->>FE: 400 VALIDATION_ERROR
    end
    S->>S: CurrentHouseholdResolver.resolve(user) (người gửi RESIDENT)
    alt Tài khoản chưa liên kết nhân khẩu / hộ
        S-->>FE: 422 RESIDENT_LINK_REQUIRED
    end
    S->>DB: Đếm góp ý người này gửi trong ngày
    alt Đã đủ 10 góp ý
        S-->>FE: 429 FEEDBACK_LIMIT_EXCEEDED
    else Còn lượt
        S->>DB: INSERT feedback (NEW, household, sender), sinh mã GY-yyyyMM-xxxx
        S-->>FE: 201 chi tiết góp ý (Map)
        FE-->>U: Hiển thị trong danh sách góp ý của tôi
    end
```

### 10.33 Ban quản trị phản hồi và đổi trạng thái góp ý

*Mã nguồn:* FeedbackDetailPage.jsx · FeedbackController · FeedbackService · NotificationService.notifyHousehold()

```mermaid
sequenceDiagram
    autonumber
    actor U as BQT
    participant FE as FeedbackDetailPage
    participant C as FeedbackController
    participant S as FeedbackService
    participant N as NotificationService
    participant DB as PostgreSQL
    U->>FE: Nhập phản hồi (công khai / nội bộ)
    FE->>C: POST /feedbacks/{id}/responses
    C->>S: respond(id, request, user)
    S->>DB: lockStatus(id) — SELECT status … FOR UPDATE
    opt Có newStatus
        S->>S: Kiểm tra chuyển trạng thái (422 INVALID_STATUS_TRANSITION nếu sai)
        S->>DB: UPDATE feedback.status
    end
    S->>DB: INSERT feedback_response
    alt Phản hồi công khai, hoặc ghi chú nội bộ có đổi trạng thái
        S->>N: notifyHousehold (chỉ khi góp ý gắn với hộ)
    else Ghi chú nội bộ, không đổi trạng thái
        Note over S,N: Không gửi thông báo
    end
    S-->>FE: 201
    U->>FE: Đổi trạng thái (kèm lý do nếu từ chối)
    FE->>C: PATCH /feedbacks/{id}/status
    C->>S: updateStatus(id, request, user)
    S->>DB: lockStatus(id) — SELECT status … FOR UPDATE
    alt REJECTED thiếu lý do
        S-->>FE: 400 VALIDATION_ERROR
    else Chuyển trạng thái không hợp lệ
        S-->>FE: 422 INVALID_STATUS_TRANSITION
    else Hợp lệ
        S->>DB: UPDATE feedback.status
        opt Có lý do
            S->>DB: INSERT feedback_response (công khai)
        end
        S->>N: notifyHousehold (chỉ khi góp ý gắn với hộ)
        S-->>FE: 200
    end
```

### 10.34 Xuất báo cáo thu phí (US-35)

*Mã nguồn:* FeeReportPage.jsx · ExportButtons.jsx · FeeReportController · FeeReportService · ReportAccessLogService

```mermaid
sequenceDiagram
    autonumber
    actor U as Kế toán / BQT
    participant FE as FeeReportPage
    participant C as FeeReportController
    participant S as FeeReportService
    participant X as ExportService (POI / OpenPDF)
    participant L as ReportAccessLogService
    U->>FE: Chọn loại báo cáo và bộ lọc
    FE->>C: GET /reports/fee-collection?reportType&fromDate&toDate&asOfDate&feeCategoryId&paymentStatus&paymentMethod&floor&page&size
    C->>S: generate(query, page, size, user)
    alt Bộ lọc sai (ngày tương lai, from > to, > 366 ngày, trạng thái / hình thức sai)
        S-->>FE: 400 VALIDATION_ERROR
    else Số liệu không khớp giao dịch gốc
        S-->>FE: 500 REPORT_RECONCILIATION_FAILED
    else Hợp lệ
        S-->>FE: 200 dữ liệu xem trước (phân trang)
    end
    U->>FE: Bấm Xuất Excel / PDF
    FE->>C: GET /reports/fee-collection/export?format&(cùng bộ lọc)
    C->>S: export(query, format, user)
    alt format không phải XLSX / PDF
        S-->>FE: 400 VALIDATION_ERROR
    end
    S->>S: build(query) (cùng kiểm tra như xem trước)
    S->>X: checkRowLimit(số dòng)
    alt Vượt giới hạn dòng
        X-->>FE: 422 REPORT_TOO_LARGE
    end
    S->>X: render(document, format)
    X-->>S: bytes
    S->>L: log(... EXPORT ...) vào report_access_log
    S-->>C: ExportFile
    C-->>FE: 200 Content-Disposition: attachment
    FE-->>U: Tải file
```

### 10.35 Cơ quan chức năng tra cứu xác thực cư trú (US-07)

*Mã nguồn:* AuthorityLookupPage.jsx · AuthorityController · AuthorityService · ReportAccessLogService — AUTHORITY

```mermaid
sequenceDiagram
    autonumber
    actor U as Cơ quan chức năng
    participant FE as AuthorityLookupPage
    participant C as AuthorityController
    participant S as AuthorityService
    participant L as ReportAccessLogService
    participant DB as PostgreSQL
    U->>FE: Chọn kiểu tra cứu, nhập từ khóa
    FE->>C: GET /authority/residence/verify?keyword&searchType
    C->>S: verify(keyword, searchType)
    alt Từ khóa < 2 hoặc > 100 ký tự
        S-->>FE: 400 VALIDATION_ERROR
    else Hợp lệ
        S->>DB: Tìm theo CCCD / mã hộ / số căn hộ / họ tên
        DB-->>S: Kết quả
        S-->>C: AuthorityVerifyResponse (danh sách tối thiểu, totalMatches)
        C->>L: log(AUTHORITY_RESIDENCE_VERIFY, VIEW, PERSONAL, từ khóa + searchType, totalMatches, user)
        L->>DB: INSERT report_access_log
        C-->>FE: 200 danh sách tối thiểu (trạng thái cư trú)
        Note over C,L: Ghi nhật ký trước khi trả dữ liệu (US-07 AC4), kể cả khi không có kết quả
    end
    opt Xem chi tiết
        FE->>C: GET /authority/households/{id} hoặc /authority/residents/{id}
        C->>S: getHousehold(id) / getResident(id)
        alt Không tìm thấy
            S-->>FE: 404 NOT_FOUND
        else Tìm thấy
            S-->>C: Chi tiết hộ / nhân khẩu
            C->>L: log(AUTHORITY_HOUSEHOLD_DETAIL hoặc AUTHORITY_RESIDENT_DETAIL, VIEW, PERSONAL, id, 1, user)
            L->>DB: INSERT report_access_log
            C-->>FE: 200 chi tiết chỉ đọc
        end
    end
```

### 10.36 Báo cáo cư trú, biến động, PCCC (US-37)

*Mã nguồn:* ResidenceReportPage.jsx · AuthorityReportController · AuthorityReportService · ReportAccessLogService — AUTHORITY, BQT

```mermaid
sequenceDiagram
    autonumber
    actor U as Cơ quan chức năng / BQT
    participant FE as ResidenceReportPage
    participant C as AuthorityReportController
    participant S as AuthorityReportService
    participant L as ReportAccessLogService
    participant DB as PostgreSQL
    U->>FE: Chọn loại báo cáo, khoảng thời gian, mức chi tiết
    FE->>C: GET /authority/reports/{residence|fire-safety}?asOfDate&… hoặc /movements?fromDate&toDate&…<br/>(+ detailLevel, purpose, requestReference)
    C->>S: residence(...) / movements(...) / fireSafety(...)
    S->>S: validate(scope, user)
    alt asOfDate ở tương lai, PERSONAL thiếu mục đích (5–255 ký tự), hoặc BQT xem PERSONAL thiếu số văn bản (AUTHORITY không bắt buộc), hoặc biến động: thiếu / sai khoảng ngày, > 366 ngày
        S-->>FE: 400 VALIDATION_ERROR
    else Hộ / tầng được lọc không tồn tại
        S-->>FE: 404 NOT_FOUND
    else Hợp lệ
        S->>DB: Tổng hợp số liệu (kèm danh sách cá nhân nếu PERSONAL)
        opt detailLevel = PERSONAL
            S->>L: log(VIEW) — INSERT report_access_log
        end
        Note over S,L: Mức SUMMARY không ghi log khi xem
        S-->>FE: 200 báo cáo
    end
    opt Xuất file
        FE->>C: GET .../export?format
        C->>S: exportResidence / exportMovements / exportFireSafety
        alt format không phải XLSX / PDF (hoặc lỗi kiểm tra như trên)
            S-->>FE: 400 VALIDATION_ERROR
        else Vượt giới hạn dòng (checkRowLimit)
            S-->>FE: 422 REPORT_TOO_LARGE
        else Hợp lệ
            S->>L: log(EXPORT) — luôn ghi, mọi mức chi tiết
            S-->>FE: 200 file đính kèm
        end
    end
```

### 10.37 Tự động lập kỳ thu hằng tháng

*Mã nguồn:* MonthlyAutoBillingScheduler.runMonthlyBilling() · MonthlyAutoBillingService · ReceivableRepository · NotificationService · ParkingBillingService

```mermaid
sequenceDiagram
    autonumber
    participant SCH as MonthlyAutoBillingScheduler<br/>(00:00 ngày 1, Asia/Ho_Chi_Minh)
    participant S as MonthlyAutoBillingService
    participant BP as BillingPeriodRepository
    participant FC as FeeCategoryRepository
    participant RR as ReceivableRepository
    participant NB as NotificationBatchRepository
    participant N as NotificationService
    participant PB as ParkingBillingService
    SCH->>S: runForCurrentMonth() (gọi từ runMonthlyBilling)
    S->>S: resolveSystemActor() (BQT active, nếu không có thì Kế toán active)
    alt Không có tài khoản BQT / Kế toán active
        S-->>SCH: Bỏ qua tháng này (ghi log cảnh báo)
    end
    S->>BP: findByCode(PERIOD-yyyyMM) hoặc kỳ trùng khoảng ngày
    alt Chưa có
        S->>BP: saveAndFlush(kỳ OPEN, ngày 1 → cuối tháng)
    end
    opt Kỳ OPEN và chưa lập danh sách
        S->>FC: Khoản BẮT BUỘC, HẰNG THÁNG, active (phí quản lý / dịch vụ)
        alt Không có khoản phù hợp
            S-->>SCH: Kết thúc (0 khoản, không gửi thông báo)
        end
        S->>RR: generateReceivablesForFeeCategories(periodId, actorId, ids)
        RR-->>S: Số receivable đã tạo
        alt Tạo được 0 khoản
            S-->>SCH: Kết thúc (không đặt generatedAt, không gửi thông báo)
        else Tạo được > 0 khoản
            S->>BP: saveAndFlush(generatedAt, generatedBy = actor)
            S->>PB: generateLenient(periodId, actor), cùng transaction (xem 10.40)
            PB-->>S: Số khoản thu hộ gửi xe đã thêm / cập nhật, failedCount
            Note over S,PB: Lỗi nghiệp vụ của một hộ chỉ ghi log,<br/>đếm vào failedCount (US-28)
        end
    end
    S->>NB: Đã có batch FEE_NOTICE của kỳ?
    opt Kỳ đã lập danh sách và chưa có FEE_NOTICE
        S->>N: sendFeeNotices(periodId, FeeNoticeRequest(lời nhắn tự động), actor)
        Note over S,N: ALREADY_NOTIFIED / NO_TARGET_HOUSEHOLDS chỉ ghi log.<br/>Số tiền thông báo gồm cả phí gửi xe đã lập trong kỳ
    end
    S-->>SCH: AutoBillingResult
```

### 10.38 Tổng quan thu phí (US-34)

*Mã nguồn:* FeeDashboardPage.jsx · DashboardController · FeeStatisticsService — BQT, ACCOUNTANT

```mermaid
sequenceDiagram
    autonumber
    actor U as BQT / Kế toán
    participant FE as FeeDashboardPage
    participant C as DashboardController
    participant S as FeeStatisticsService
    participant DB as PostgreSQL (Db / JDBC)
    U->>FE: Mở /tong-quan-thu-phi, chọn phạm vi (kỳ gần nhất / kỳ thu / tháng / năm)
    FE->>C: GET /dashboard/fee-overview?billingPeriodId hoặc ?year&month hoặc ?year
    C->>S: overview(billingPeriodId, year, month)
    S->>S: resolveScope(...)
    alt Vừa chọn kỳ vừa chọn năm, có tháng mà thiếu năm, tháng ∉ 1..12, năm ∉ 2000..2100
        S-->>FE: 400 VALIDATION_ERROR
    else billingPeriodId không tồn tại
        S-->>FE: 404 NOT_FOUND
    else Hợp lệ
        S->>DB: KPI phải thu / đã thu / còn nợ, so sánh kỳ trước,<br/>theo khoản thu, thu trong tháng, tuổi nợ
        DB-->>S: Số liệu tổng hợp
        S-->>C: Map (hasData, kpi, comparisonWithPrevious, byFeeCategory, collectionsThisMonth, debtAging)
        C-->>FE: 200 (thông điệp «Chưa có dữ liệu thu» khi hasData = false)
        FE-->>U: Thẻ KPI, biểu đồ theo khoản thu, tuổi nợ
    end
    FE->>C: GET /dashboard/fee-statistics?granularity=MONTH&year hoặc ?granularity=YEAR
    C->>S: statistics(granularity, year, fromYear, toYear)
    alt Thiếu granularity, năm không hợp lệ, fromYear > toYear hoặc > 10 năm
        S-->>FE: 400 VALIDATION_ERROR
    else Hợp lệ
        S->>DB: Tổng phải thu / đã thu theo từng tháng (12 điểm) hoặc từng năm
        S-->>FE: 200 items (điểm không có dữ liệu = 0)
    end
    FE->>C: GET /dashboard/top-debtors?limit=10
    C->>S: topDebtors(limit)
    alt limit ∉ 1..50
        S-->>FE: 400 VALIDATION_ERROR
    else Hợp lệ
        S->>DB: Hộ còn nợ nhiều nhất
        S-->>FE: 200 danh sách hộ nợ
    end
    FE-->>U: Bảng thống kê theo tháng / năm và top hộ nợ
```

### 10.39 Yêu cầu sửa chữa (US-31, US-32)

*Mã nguồn:* RepairRequestsPage.jsx · RepairRequestDetailPage.jsx · MeRepairRequestController · RepairRequestController · RepairRequestService · NotificationService.notifyHousehold() — RESIDENT gửi và theo dõi; BQT, ACCOUNTANT xử lý

```mermaid
sequenceDiagram
    autonumber
    actor R as Cư dân
    actor U as BQT / Kế toán
    participant FE as RepairRequestsPage / RepairRequestDetailPage
    participant CM as MeRepairRequestController
    participant C as RepairRequestController
    participant S as RepairRequestService
    participant N as NotificationService
    participant DB as PostgreSQL (Db / JDBC)
    R->>FE: Chọn hạng mục, nhập mô tả, vị trí (tiêu đề, thời điểm, ảnh sự cố tùy chọn)
    opt Cư dân chọn ảnh sự cố (tối đa 5 ảnh, lặp cho từng ảnh)
        FE->>CM: POST /me/repair-requests/attachments (multipart file)
        CM->>S: uploadAttachment(file, user)
        S->>S: CurrentHouseholdResolver.resolve(user), sniffImageType(nội dung tệp)
        alt Tệp rỗng, lớn hơn 5 MB, không phải JPG / PNG / WEBP hoặc đã có 20 ảnh chờ
            S-->>FE: 400 VALIDATION_ERROR
        else Hợp lệ
            S->>DB: INSERT repair_attachment (household, uploaded_by, content, chưa gắn yêu cầu)
            S-->>FE: 201 mã ảnh, tên tệp
        end
    end
    FE->>CM: POST /me/repair-requests (attachmentIds)
    CM->>S: create(request, user)
    S->>S: Kiểm tra số tệp đính kèm, thời điểm xảy ra không ở tương lai
    alt Dữ liệu không hợp lệ (thiếu hạng mục / mô tả / vị trí, quá 5 tệp đính kèm, thời điểm tương lai)
        S-->>FE: 400 VALIDATION_ERROR
    end
    S->>S: CurrentHouseholdResolver.resolve(user)
    alt Tài khoản chưa liên kết nhân khẩu / hộ
        S-->>FE: 422 RESIDENT_LINK_REQUIRED
    else Hợp lệ
        S->>DB: INSERT repair_request (NEW, household, created_by), sinh mã SC-yyyyMM-xxxx
        S->>DB: UPDATE repair_attachment SET repair_request_id (ảnh do mình tải lên, chưa gắn)
        Note over S,DB: Ảnh không hợp lệ hoặc đã dùng: 400 VALIDATION_ERROR, không tạo yêu cầu
        S->>DB: INSERT repair_request_history (to_status = NEW)
        S-->>CM: Chi tiết yêu cầu kèm ảnh và lịch sử (Map)
        CM-->>FE: 201
        FE-->>R: Hiển thị trong danh sách yêu cầu của tôi
    end
    R->>FE: Mở chi tiết yêu cầu
    FE->>CM: GET /me/repair-requests/{id}
    CM->>S: getMine(id, user)
    S->>DB: SELECT household_id FROM repair_request
    alt Không tìm thấy
        S-->>FE: 404 NOT_FOUND
    else Yêu cầu của hộ khác
        S-->>FE: 403 FORBIDDEN
    else Cùng hộ (người gửi hoặc tài khoản cư dân khác trong hộ)
        S->>DB: SELECT yêu cầu, repair_attachment và repair_request_history
        S-->>FE: 200 trạng thái, danh sách ảnh và lịch sử xử lý
        FE->>CM: GET /me/repair-requests/attachments/{id} (từng ảnh)
        CM->>S: loadAttachment(id, user, false)
        S-->>FE: 200 nội dung ảnh (403 nếu ảnh của hộ khác)
    end
    U->>FE: Mở /quan-ly-sua-chua, lọc theo trạng thái, hạng mục, từ khóa
    FE->>C: GET /repair-requests
    C->>S: listAll(status, category, keyword, page, size)
    S->>DB: SELECT phân trang
    S-->>FE: 200 danh sách yêu cầu của mọi hộ
    opt Xem ảnh đính kèm ở chi tiết yêu cầu
        FE->>C: GET /repair-requests/attachments/{id}
        C->>S: loadAttachment(id, user, true)
        S-->>FE: 200 nội dung ảnh (404 nếu ảnh chưa gắn yêu cầu)
    end
    U->>FE: Chọn trạng thái mới, nhập ghi chú (lý do nếu từ chối)
    FE->>C: PATCH /repair-requests/{id}/status
    C->>S: updateStatus(id, request, user)
    S->>DB: SELECT status … FOR UPDATE
    alt Không tìm thấy
        S-->>FE: 404 NOT_FOUND
    else Chuyển trạng thái không hợp lệ (DONE / REJECTED là kết thúc)
        S-->>FE: 422 INVALID_STATUS_TRANSITION
    else REJECTED thiếu lý do
        S-->>FE: 400 VALIDATION_ERROR
    else Hợp lệ
        S->>DB: UPDATE repair_request.status (resolved_at khi DONE / REJECTED)
        S->>DB: INSERT repair_request_history (from, to, note, changed_by)
        S->>N: notifyHousehold(hộ của người gửi, GENERAL, IMPORTANT)
        S-->>C: Chi tiết yêu cầu kèm lịch sử (Map)
        C-->>FE: 200
        FE-->>U: Cập nhật trạng thái và dòng lịch sử mới
    end
```

### 10.40 Đăng ký gửi xe (US-30, US-28)

*Mã nguồn:* VehiclesPage.jsx · UtilityChargesPage.jsx · MeVehicleController · VehicleController · VehicleService · UtilityChargeController · ParkingBillingService · NotificationService.notifyHousehold() — RESIDENT đăng ký và hủy; BQT, ACCOUNTANT duyệt, đổi chỗ để xe, lập phí gửi xe

```mermaid
sequenceDiagram
    autonumber
    actor R as Cư dân
    actor U as BQT / Kế toán
    participant FE as VehiclesPage / UtilityChargesPage
    participant CM as MeVehicleController
    participant C as VehicleController
    participant S as VehicleService
    participant N as NotificationService
    participant UC as UtilityChargeController
    participant PB as ParkingBillingService
    participant DB as PostgreSQL (Db / JDBC)
    R->>FE: Mở /gui-xe
    FE->>CM: GET /me/vehicles
    CM->>S: getMine(user)
    S->>S: CurrentHouseholdResolver.resolve(user)
    S->>DB: SELECT utility_rate (PARKING_*, đang bật) và vehicle của hộ
    S-->>FE: 200 xe của hộ, chỗ để, biểu phí, tổng phí tháng (chỉ xe ACTIVE)
    R->>FE: Chọn loại xe, nhập biển số, nhãn hiệu, màu
    FE->>CM: POST /me/vehicles
    CM->>S: register(request, user)
    S->>S: CurrentHouseholdResolver.resolve(user), normalizePlate(biển số)
    alt Tài khoản chưa liên kết nhân khẩu / hộ
        S-->>FE: 422 RESIDENT_LINK_REQUIRED
    else Thiếu biển số (trừ xe đạp) hoặc biển số sai định dạng
        S-->>FE: 400 VALIDATION_ERROR
    else Hợp lệ
        S->>DB: Đếm vehicle cùng biển số đang PENDING / ACTIVE
        alt Biển số đã được đăng ký
            S-->>FE: 409 DUPLICATE (licensePlate)
        else Chưa có
            S->>DB: INSERT vehicle (PENDING, household, requested_by)
            S-->>CM: Thông tin xe kèm mức phí tháng (Map)
            CM-->>FE: 201
            FE-->>R: Hiển thị xe ở trạng thái chờ duyệt
        end
    end
    opt Cư dân hủy đăng ký / ngừng gửi
        R->>FE: Bấm hủy
        FE->>CM: POST /me/vehicles/{id}/cancel
        CM->>S: cancelMine(id, user)
        S->>DB: SELECT status, household_id … FOR UPDATE
        alt Xe của hộ khác
            S-->>FE: 403 FORBIDDEN
        else Xe đã REJECTED / CANCELLED
            S-->>FE: 422 INVALID_STATUS_TRANSITION
        else PENDING hoặc ACTIVE
            S->>DB: UPDATE vehicle (CANCELLED, parking_slot = null), giữ reviewed_by, reviewed_at
            S-->>FE: 200
        end
    end
    U->>FE: Mở /quan-ly-gui-xe, lọc theo trạng thái, loại xe, từ khóa
    FE->>C: GET /vehicles
    C->>S: listAll(status, vehicleType, householdId, keyword, page, size)
    S->>DB: SELECT phân trang, kèm mức phí từ utility_rate
    S-->>FE: 200 danh sách phương tiện của các hộ
    U->>FE: Duyệt (xếp chỗ), đổi chỗ để xe, từ chối (lý do) hoặc ngừng gửi
    FE->>C: PATCH /vehicles/{id}/status
    C->>S: review(id, request, user)
    S->>DB: SELECT status, household_id … FOR UPDATE
    alt Không tìm thấy
        S-->>FE: 404 NOT_FOUND
    else REJECTED thiếu lý do
        S-->>FE: 400 VALIDATION_ERROR
    else Gửi ACTIVE mà chỗ để xe đã xếp cho xe ACTIVE khác
        S-->>FE: 409 DUPLICATE (parkingSlot)
    else Xe đang ACTIVE, gửi lại ACTIVE (đổi chỗ để xe)
        S->>DB: UPDATE vehicle.parking_slot (giữ reviewed_by, reviewed_at)
        S->>N: notifyHousehold(hộ đăng ký, GENERAL, NORMAL, tiêu đề Đổi chỗ để xe)
        S-->>FE: 200 xe vẫn ACTIVE với chỗ để xe mới
    else Chuyển trạng thái không hợp lệ
        S-->>FE: 422 INVALID_STATUS_TRANSITION
    else Hợp lệ
        S->>DB: UPDATE vehicle (status, parking_slot, review_note, reviewed_by, reviewed_at)
        S->>N: notifyHousehold(hộ đăng ký, GENERAL, IMPORTANT)
        S-->>C: Thông tin xe (Map)
        C-->>FE: 200
        FE-->>U: Cập nhật trạng thái và chỗ để xe
    end
    U->>FE: Ở /thu-ho chọn kỳ, dịch vụ gửi xe, bấm Lấy từ đăng ký gửi xe
    FE->>UC: POST /billing-periods/{id}/utility-charges/parking/generate
    UC->>PB: generate(periodId, user)
    PB->>DB: SELECT billing_period … FOR UPDATE
    alt Kỳ không tồn tại
        PB-->>FE: 404 NOT_FOUND
    else Kỳ đã đóng / chưa mở
        PB-->>FE: 422 PERIOD_CLOSED / PERIOD_NOT_OPEN
    else Kỳ OPEN
        loop Mỗi loại xe có đơn giá gửi xe đang bật (QUANTITY)
            PB->>DB: Đếm vehicle ACTIVE theo hộ ACTIVE, kèm utility_charge của kỳ
            PB->>DB: Lưu utility_charge và receivable qua UtilityChargeService (giữ nguyên khoản đã đúng số xe hoặc đã có tiền nộp)
        end
        PB-->>UC: createdCount, updatedCount, unchangedCount, skippedPaidCount, failedCount, totalAmount
        UC-->>FE: 200
        FE-->>U: Thông báo số khoản đã thêm, cập nhật, giữ nguyên
    end
    Note over PB,DB: Tác vụ đầu tháng (10.37) gọi generateLenient(periodId, actor)<br/>sau khi lập danh sách phải thu, trước khi gửi thông báo thu phí.<br/>Lỗi của một hộ chỉ ghi log, đếm failedCount
```
