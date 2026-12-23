# User Stories & Acceptance Criteria

> Bản rà soát ngày 18/12/2026, đối chiếu mã nguồn nhánh `sprint_1` (commit 48cf62c). File gốc trong Drive giữ nguyên. Bảng tính tương ứng: `SE_07_Requirements_DaRaSoat.xlsx`. Cập nhật 19/12/2026 theo commit 355c6ef (yêu cầu sửa chữa, đăng ký gửi xe, nhật ký tra cứu cư trú). Cập nhật tiếp 19/12/2026 theo commit b638120 (tự động tính phí gửi xe, ảnh đính kèm yêu cầu sửa chữa, đổi chỗ để xe).

### US-01 · F01.1 · Must · Hoàn thành

As a ban quản trị, I want to thêm mới, cập nhật và ngừng/kích hoạt lại hộ gia đình (mã hộ khẩu, căn hộ, chủ hộ), so that theo dõi chính xác danh sách hộ và lấy diện tích căn hộ làm căn cứ tính phí.

- Epic EP-01, nguồn RAW-027, đề bài, phiên bản v1.0, Sprint 1.
- Thay đổi: Sửa mô tả: hộ gắn với Căn hộ (số căn hộ, tầng, diện tích nằm ở Căn hộ, không nằm ở hộ); không có xóa cứng, chỉ ngừng hoạt động.

| AC | Loại | Tên | Given | When | Then | Kiểm chứng |
|---|---|---|---|---|---|---|
| AC1 | Thành công | Thêm hộ thành công | Ban quản trị đã đăng nhập, mã hộ khẩu và số căn hộ chưa tồn tại. | Nhập mã hộ khẩu, chọn căn hộ đã có trong danh mục, nhập thông tin chủ hộ rồi nhấn “Lưu”. | Hệ thống lưu hộ mới và hiển thị trong danh sách hộ. | Đáp ứng |
| AC2 | Thất bại | Trùng dữ liệu | Mã hộ khẩu đã tồn tại hoặc căn hộ đã có hộ đang hoạt động. | Ban quản trị nhấn “Lưu”. | Hệ thống từ chối và báo rõ trường bị trùng. | Đáp ứng |
| AC3 | Không đủ điều kiện | Không xóa cứng hộ | Hộ đã có nhân khẩu hoặc khoản thu. | Ban quản trị muốn loại hộ khỏi danh sách. | Hệ thống không có thao tác xóa; chỉ cho đổi trạng thái sang “Ngừng hoạt động” (có thể kích hoạt lại). | Đáp ứng |
| AC4 | Hệ thống | Lưu dữ liệu  | Ban quản trị thêm, sửa hoặc đổi trạng thái hộ thành công. | Thao tác hoàn tất. | Hệ thống lưu đúng dữ liệu vào CSDL  | Đáp ứng |

### US-02 · F01.2 · Must · Hoàn thành

As a ban quản trị, I want to quản lý danh sách nhân khẩu trong từng hộ (thêm, sửa, xóa mềm, đổi chủ hộ), so that nắm bắt số lượng người thực tế đang cư trú thay vì tra cứu sổ sách thủ công.

- Epic EP-01, nguồn RAW-027, đề bài, phiên bản v1.0, Sprint 1.
- Thay đổi: Bổ sung phạm vi xóa mềm và đổi chủ hộ đúng như mã nguồn.

| AC | Loại | Tên | Given | When | Then | Kiểm chứng |
|---|---|---|---|---|---|---|
| AC1 | Thành công | Thêm nhân khẩu | Hộ đã tồn tại trong hệ thống. | Ban quản trị nhập họ tên, ngày sinh, quan hệ với chủ hộ và lưu. | Nhân khẩu xuất hiện trong danh sách thành viên của hộ. | Đáp ứng |
| AC2 | Thành công | Xem thành viên của hộ | Hộ có nhiều nhân khẩu. | Ban quản trị mở chi tiết hộ. | Hệ thống hiển thị đủ danh sách người đang sinh sống. | Đáp ứng |
| AC3 | Thất bại | Thiếu thông tin bắt buộc | Ban quản trị để trống họ tên hoặc ngày sinh. | Nhấn “Lưu”. | Hệ thống không lưu và báo trường còn thiếu. | Đáp ứng |
| AC4 | Không đủ điều kiện | Hộ không còn hoạt động | Hộ đã bị đánh dấu ngừng hoạt động. | Ban quản trị thêm nhân khẩu vào hộ này. | Hệ thống từ chối và báo hộ không còn hoạt động. | Đáp ứng |
| AC5 | Hệ thống | Cập nhật danh sách thành viên | Hộ có nhân khẩu được thêm hoặc xóa. | Thao tác lưu xong. | Hệ thống cập nhật đúng danh sách và số nhân khẩu của hộ, không ảnh hưởng hộ khác. | Đáp ứng |

### US-03 · F01.3 · Must · Hoàn thành

As a ban quản trị, I want to ghi nhận các biến động cư trú (chuyển đến, chuyển đi, chuyển hộ, sinh, mất, tạm vắng, tạm trú, trở về) và lưu lại lịch sử, so that dữ liệu cư dân luôn chuẩn xác và sẵn sàng cung cấp cho công an/chính quyền.

- Epic EP-01, nguồn RAW-028, RAW-029, RAW-048, phiên bản v1.0, Sprint 1.
- Thay đổi: Bổ sung loại biến động chuyển hộ và trở về (có trong MovementType).

| AC | Loại | Tên | Given | When | Then | Kiểm chứng |
|---|---|---|---|---|---|---|
| AC1 | Thành công | Ghi nhận biến động | Nhân khẩu đang thuộc một hộ. | Ban quản trị chọn loại biến động (chuyển đi, sinh, mất, tạm vắng, tạm trú) và nhập ngày hiệu lực. | Tình trạng cư trú được cập nhật và bản ghi biến động được lưu. | Đáp ứng |
| AC2 | Thất bại | Ngày không hợp lệ | Ban quản trị khai báo tạm vắng. | Ngày kết thúc trước ngày bắt đầu. | Hệ thống từ chối và báo lỗi ngày. | Đáp ứng |
| AC3 | Không đủ điều kiện | Nhân khẩu không còn cư trú | Nhân khẩu đã được ghi nhận chuyển đi hoặc mất. | Ban quản trị ghi nhận tạm vắng cho nhân khẩu này. | Hệ thống từ chối và báo nhân khẩu không còn cư trú. | Đáp ứng |
| AC4 | Hệ thống | Xem lịch sử | Nhân khẩu có nhiều lần biến động. | Ban quản trị mở lịch sử biến động. | Hệ thống hiển thị đầy đủ theo thời gian và không cho xóa bản ghi cũ. | Đáp ứng |

### US-04 · F01.4 · Must · Hoàn thành

As a ban quản trị hoặc kế toán, I want to tìm kiếm nhanh hộ gia đình và nhân khẩu theo họ tên (gõ không dấu vẫn tìm được), số căn hộ hoặc mã hộ khẩu, so that xử lý công việc và tra cứu thông tin tức thì.

- Epic EP-01, nguồn RAW-030, phiên bản v1.0, Sprint 1.
- Thay đổi: Bổ sung vai trò kế toán (được phép theo SecurityConfig) và tìm không dấu; sửa nguồn RAW (RAW-021/022 là nhu cầu thu phí, nguồn đúng là RAW-030).

| AC | Loại | Tên | Given | When | Then | Kiểm chứng |
|---|---|---|---|---|---|---|
| AC1 | Thành công | Tìm thấy kết quả | Hệ thống có dữ liệu hộ, nhân khẩu. | Ban quản trị nhập một phần tên, số căn hộ hoặc số hộ khẩu. | Hệ thống trả danh sách khớp trong ≤ 3 giây. | Đáp ứng |
| AC2 | Thất bại | Không có kết quả | Từ khóa không khớp dữ liệu nào. | Ban quản trị tìm kiếm. | Hệ thống hiển thị thông báo “Không tìm thấy” thay vì danh sách trống không giải thích. | Đáp ứng |
| AC3 | Không đủ điều kiện | Không có quyền tìm kiếm | Người dùng chưa đăng nhập hoặc vai trò không được phép tra cứu toàn bộ hộ. | Thực hiện tìm kiếm. | Hệ thống từ chối hoặc chỉ trả dữ liệu thuộc quyền của người dùng. | Đáp ứng |
| AC4 | Hệ thống | Kết quả đúng và đầy đủ | Có hộ đã bị xóa mềm và nhân khẩu đã chuyển đi. | Ban quản trị tìm theo tên. | Hệ thống trả đúng bản ghi khớp kèm tình trạng cư trú hiện tại, không trả bản ghi đã xóa. | Đáp ứng |

### US-05 · F01.5 · Must · Hoàn thành

As a cư dân, I want to xem thông tin hộ của mình và gửi đề nghị chỉnh sửa thông tin cá nhân, nhân khẩu, so that dữ liệu luôn chuẩn xác mà không cần đến gặp trực tiếp Ban quản trị.

- Epic EP-01, nguồn RAW-001, RAW-005, phiên bản v1.0, Sprint 1.
- Thay đổi: Thống nhất ưu tiên Must (sheet User Story ghi Should, backlog ghi Must; đã làm ở Sprint 1).

| AC | Loại | Tên | Given | When | Then | Kiểm chứng |
|---|---|---|---|---|---|---|
| AC1 | Thành công | Gửi đề nghị sửa | Cư dân đã đăng nhập và đang xem hộ của mình. | Cư dân sửa thông tin (tên, ngày sinh, thành viên...) và nhấn “Gửi đề nghị”. | Đề nghị ở trạng thái “Chờ duyệt”, dữ liệu gốc chưa thay đổi. | Đáp ứng |
| AC2 | Thất bại | Dữ liệu không hợp lệ | Cư dân đang soạn đề nghị sửa. | Nhập ngày sinh ở tương lai hoặc để trống họ tên rồi gửi. | Hệ thống từ chối và báo trường không hợp lệ. | Đáp ứng |
| AC3 | Không đủ điều kiện | Giới hạn quyền xem | Cư dân đăng nhập. | Cư dân cố truy cập hộ khác. | Hệ thống từ chối truy cập. | Đáp ứng |
| AC4 | Hệ thống | Ban quản trị duyệt | Có đề nghị chờ duyệt. | Ban quản trị chọn “Duyệt” (hoặc “Từ chối” kèm lý do). | Duyệt thì dữ liệu được cập nhật, từ chối thì dữ liệu giữ nguyên; cư dân thấy kết quả. | Đáp ứng |

### US-06 · F01.5 · Must · Hoàn thành

As a cư dân, I want to gửi tờ khai tạm vắng, tạm trú trực tuyến cho Ban quản trị phê duyệt, so that tiết kiệm thời gian đi lại làm thủ tục.

- Epic EP-01, nguồn RAW-010, phiên bản v1.0, Sprint 1.
- Thay đổi: Thống nhất ưu tiên Must như backlog.

| AC | Loại | Tên | Given | When | Then | Kiểm chứng |
|---|---|---|---|---|---|---|
| AC1 | Thành công | Khai báo hợp lệ | Cư dân đã đăng nhập. | Nhập loại khai báo (tạm vắng/tạm trú), thời gian, người liên quan và gửi. | Khai báo ở trạng thái “Chờ duyệt”. | Đáp ứng |
| AC2 | Thất bại | Thiếu thông tin | Cư dân bỏ trống thời gian. | Nhấn gửi. | Hệ thống không gửi và báo trường còn thiếu. | Đáp ứng |
| AC3 | Không đủ điều kiện | Nhân khẩu không thuộc hộ | Cư dân đã đăng nhập. | Khai báo tạm vắng cho người không thuộc hộ mình. | Hệ thống từ chối khai báo. | Đáp ứng |
| AC4 | Hệ thống | Duyệt khai báo | Khai báo đang chờ duyệt. | Ban quản trị duyệt. | Hệ thống ghi vào lịch sử biến động nhân khẩu (liên kết US-03). | Đáp ứng |

### US-07 · F01.6 · Should · Hoàn thành

As a cơ quan chức năng, I want to tra cứu và xác thực thông tin cư trú của cư dân ở chế độ chỉ xem khi được cấp quyền, so that phục vụ quản lý nhân khẩu và đảm bảo an ninh trật tự.

- Epic EP-01, nguồn RAW-033, RAW-046, RAW-047, RAW-050, RAW-056, phiên bản v1.0, Sprint 2.
- Thay đổi: AC4 đã được hiện thực ở commit 355c6ef (BL-01): AuthorityController ghi một dòng report_access_log (người xem, thời điểm, từ khóa / mã hộ / mã nhân khẩu đã xem, số kết quả) cho mỗi lượt tra cứu và mỗi lượt xem chi tiết hộ, nhân khẩu thành công; ghi log lỗi thì không trả dữ liệu. Tra cứu được theo số CCCD, mã hộ, số căn hộ, họ tên. Đồng bộ nguồn với Client wishlist: thêm RAW-033.

| AC | Loại | Tên | Given | When | Then | Kiểm chứng |
|---|---|---|---|---|---|---|
| AC1 | Thành công | Xem và xác thực | Cơ quan chức năng có tài khoản được cấp quyền. | Tìm hộ hoặc nhân khẩu cần rà soát. | Hệ thống hiển thị thông tin cư trú ở chế độ chỉ xem. | Đáp ứng |
| AC2 | Thất bại | Không tìm thấy hộ | Cơ quan chức năng đã đăng nhập. | Tìm mã hộ khẩu không tồn tại. | Hệ thống báo không tìm thấy, không hiển thị dữ liệu của hộ khác. | Đáp ứng |
| AC3 | Không đủ điều kiện | Không có quyền | Người dùng không thuộc vai trò cơ quan chức năng. | Truy cập chức năng này. | Hệ thống từ chối. | Đáp ứng |
| AC4 | Hệ thống | Ghi log | Cơ quan chức năng vừa xem thông tin. | Phiên xem kết thúc. | Hệ thống ghi log gồm người xem, thời điểm, dữ liệu đã xem. | Đáp ứng |

### US-08 · F02.1 · Must · Hoàn thành

As a người dùng, I want to đăng nhập bằng tài khoản và mật khẩu được cấp, so that bảo vệ thông tin và chỉ người có thẩm quyền mới truy cập được hệ thống.

- Epic EP-02, nguồn RAW-015, đề bài, phiên bản v1.0, Sprint 1.
- Thay đổi: Sửa AC3 cho khớp mã nguồn: tài khoản không tồn tại, bị khóa hay sai mật khẩu đều nhận cùng một thông báo; chưa có khóa tạm thời sau nhiều lần sai (NFR-07, BL-04).

| AC | Loại | Tên | Given | When | Then | Kiểm chứng |
|---|---|---|---|---|---|---|
| AC1 | Thành công | Đăng nhập thành công | Người dùng có tài khoản hợp lệ, không bị khóa. | Nhập đúng tài khoản, mật khẩu và nhấn “Đăng nhập”. | Hệ thống cho phép đăng nhập và chuyển vào giao diện đúng vai trò. | Đáp ứng |
| AC2 | Thất bại | Đăng nhập thất bại | Tài khoản tồn tại. | Nhập sai mật khẩu. | Hệ thống từ chối và báo “Sai tài khoản hoặc mật khẩu”. | Đáp ứng |
| AC3 | Không đủ điều kiện | Không xác thực được người dùng | Tài khoản không tồn tại hoặc bị khóa. | Người dùng đăng nhập. | Hệ thống từ chối với cùng thông báo “Sai tài khoản hoặc mật khẩu”, không tiết lộ tài khoản có tồn tại hay đang bị khóa. | Đáp ứng |
| AC4 | Hệ thống | Nhận diện đúng người dùng | Hệ thống nhận yêu cầu đăng nhập bằng mật khẩu. | Đối chiếu mật khẩu với thông tin xác thực (mật khẩu đã băm) của tài khoản. | Hệ thống xác định đúng tài khoản liên kết và chỉ xác thực thành công khi kết quả đối chiếu khớp. | Đáp ứng |

### US-09 · F02.2 · Must · Hoàn thành

As a ban quản trị, I want to cấp tài khoản, gán vai trò, khóa/mở khóa và đặt lại mật khẩu, so that mỗi cá nhân chỉ thao tác trong phạm vi trách nhiệm được giao.

- Epic EP-02, nguồn RAW-015, RAW-050, RAW-056, phiên bản v1.0, Sprint 1.
- Thay đổi: Bổ sung khóa/mở khóa và đặt lại mật khẩu (có trong UserController). Đồng bộ nguồn với Client wishlist: thêm RAW-050, bỏ RAW-016 (nhu cầu tự sửa hồ sơ thuộc US-10).

| AC | Loại | Tên | Given | When | Then | Kiểm chứng |
|---|---|---|---|---|---|---|
| AC1 | Thành công | Cấp tài khoản | Ban quản trị đã đăng nhập. | Nhập thông tin người dùng, chọn vai trò (ban quản trị, kế toán, cư dân, cơ quan chức năng) và lưu. | Tài khoản được tạo với đúng quyền của vai trò. | Đáp ứng |
| AC2 | Thất bại | Trùng tên đăng nhập | Tên đăng nhập đã tồn tại. | Ban quản trị tạo tài khoản mới cùng tên. | Hệ thống từ chối và yêu cầu đổi tên. | Đáp ứng |
| AC3 | Không đủ điều kiện | Phân quyền hiệu lực | Cư dân đăng nhập. | Mở các chức năng nghiệp vụ (tạo khoản thu, sửa hộ). | Hệ thống ẩn hoặc từ chối chức năng ngoài quyền. | Đáp ứng |
| AC4 | Hệ thống | Lưu tài khoản an toàn | Tài khoản mới được tạo. | Lưu tài khoản. | Mật khẩu được lưu dạng băm, không lưu thô, và hệ thống ghi log việc cấp tài khoản. | Đáp ứng một phần |

### US-10 · F02.3 · Must · Hoàn thành

As a người dùng, I want to xem, sửa thông tin cá nhân và chủ động đổi mật khẩu, so that nâng cao tính bảo mật cho tài khoản cá nhân.

- Epic EP-02, nguồn RAW-005, RAW-016, phiên bản v1.0, Sprint 1.
- Thay đổi: Giữ nguyên ý; thêm RAW-016.

| AC | Loại | Tên | Given | When | Then | Kiểm chứng |
|---|---|---|---|---|---|---|
| AC1 | Thành công | Sửa thông tin cá nhân | Người dùng đã đăng nhập. | Sửa thông tin của chính mình và lưu. | Hệ thống cập nhật và hiển thị thông tin mới. | Đáp ứng |
| AC2 | Thành công | Đổi mật khẩu thành công | Người dùng nhập đúng mật khẩu cũ. | Nhập mật khẩu mới hợp lệ và xác nhận. | Hệ thống lưu mật khẩu mới dạng băm, lần đăng nhập sau dùng mật khẩu mới. | Đáp ứng |
| AC3 | Thất bại | Sai mật khẩu cũ | Người dùng nhập sai mật khẩu cũ. | Nhấn “Đổi mật khẩu”. | Hệ thống từ chối, mật khẩu không đổi. | Đáp ứng |
| AC4 | Không đủ điều kiện | Không sửa thông tin người khác | Người dùng đã đăng nhập. | Cố sửa thông tin hoặc mật khẩu của tài khoản khác. | Hệ thống từ chối. | Đáp ứng |
| AC5 | Hệ thống | Mật khẩu mới có hiệu lực | Người dùng vừa đổi mật khẩu thành công. | Đăng nhập lại bằng mật khẩu cũ. | Hệ thống từ chối, chỉ chấp nhận mật khẩu mới. | Đáp ứng |

### US-12 · F03.1 · Must · Hoàn thành

As a kế toán hoặc ban quản trị, I want to tạo khoản thu bắt buộc hoặc tự nguyện kèm phương thức tính, đơn giá, chu kỳ và hạn nộp, so that thu đúng kỳ, đúng đối tượng và thuận tiện khi theo dõi.

- Epic EP-03, nguồn RAW-020, RAW-021, RAW-034, RAW-042, phiên bản v1.0, Sprint 1.
- Thay đổi: Bổ sung vai trò BQT, phương thức tính (theo m², cố định, nhập tay) và chu kỳ (hằng tháng, một lần).

| AC | Loại | Tên | Given | When | Then | Kiểm chứng |
|---|---|---|---|---|---|---|
| AC1 | Thành công | Tạo khoản thu bắt buộc | Kế toán đã đăng nhập. | Nhập mã, tên, loại “bắt buộc”, phương thức tính (theo m²/cố định/nhập tay), đơn giá, chu kỳ, ngày hạn nộp và lưu. | Khoản thu được tạo ở trạng thái đang áp dụng và được dùng khi lập danh sách thu cho toàn bộ hộ. | Đáp ứng |
| AC2 | Thất bại | Thông tin khoản thu không hợp lệ | Kế toán đang tạo khoản thu. | Nhập đơn giá ≤ 0 (với khoản theo m²/cố định) hoặc ngày hạn nộp ngoài 1–28 rồi lưu. | Hệ thống từ chối và báo trường không hợp lệ. | Đáp ứng |
| AC3 | Không đủ điều kiện | Khoản đã phát sinh công nợ | Khoản thu đã có hộ nộp tiền. | Kế toán muốn xóa hoặc đổi phương thức tính/chu kỳ. | Hệ thống không cung cấp thao tác xóa; chỉ cho ngừng áp dụng; từ chối đổi phương thức tính/chu kỳ. | Đáp ứng |
| AC4 | Hệ thống | Khoản tự nguyện | Kế toán tạo khoản thu loại “tự nguyện”. | Một hộ không đóng. | Hộ đó không bị tính nợ. | Đáp ứng |
| AC5 | Hệ thống | Đổi đơn giá | Khoản thu đã có hóa đơn kỳ trước. | Kế toán đổi đơn giá. | Đơn giá mới chỉ áp dụng cho kỳ sau, kỳ cũ giữ nguyên. | Đáp ứng |

### US-13 · F03.2 · Must · Hoàn thành

As a kế toán, I want hệ thống tự động tính phí dịch vụ và phí quản lý theo diện tích từng căn hộ, so that loại bỏ công đoạn tính toán thủ công và tránh nhầm lẫn số liệu.

- Epic EP-03, nguồn RAW-018, RAW-019, RAW-039, RAW-043, đề bài, phiên bản v1.0, Sprint 1.
- Thay đổi: Sửa nguồn RAW cho đúng RawLog. Đồng bộ nguồn với Client wishlist: thêm RAW-039.

| AC | Loại | Tên | Given | When | Then | Kiểm chứng |
|---|---|---|---|---|---|---|
| AC1 | Thành công | Tính đúng theo diện tích | Đơn giá phí quản lý 7.000 đồng/m², căn hộ 60 m². | Hệ thống tính phí tháng. | Số tiền là 420.000 đồng, không làm tròn sai lệch. | Đáp ứng |
| AC2 | Thất bại | Thiếu diện tích | Hộ chưa có diện tích. | Hệ thống tính phí. | Hệ thống bỏ qua hộ đó và báo danh sách hộ thiếu dữ liệu. | Đáp ứng |
| AC3 | Không đủ điều kiện | Không có quyền đổi đơn giá | Người dùng không phải kế toán hoặc Ban quản trị. | Cố đổi đơn giá. | Hệ thống từ chối. | Đáp ứng |
| AC4 | Hệ thống | Đơn giá thay đổi được | Kế toán cập nhật đơn giá phí dịch vụ trong khoảng 2.500 đến 16.500 đồng/m². | Hệ thống tính kỳ tiếp theo. | Phí được tính theo đơn giá mới mà không cần sửa mã nguồn. | Đáp ứng |

### US-14 · F03.3 · Must · Hoàn thành

As a kế toán, I want to tự động lập danh sách các khoản phải thu hằng tháng cho toàn bộ căn hộ, so that sẵn sàng số liệu thu phí đầu kỳ nhanh chóng.

- Epic EP-03, nguồn RAW-035, đề bài, phiên bản v1.0, Sprint 1.
- Thay đổi: Bổ sung AC5: hệ thống tự lập kỳ và phát thông báo vào 00:00 ngày 1 hằng tháng (MonthlyAutoBillingScheduler).

| AC | Loại | Tên | Given | When | Then | Kiểm chứng |
|---|---|---|---|---|---|---|
| AC1 | Thành công | Lập danh sách tháng | Đã có khoản thu bắt buộc đang hiệu lực. | Kế toán chọn kỳ thu và nhấn “Lập danh sách”. | Hệ thống sinh khoản cần thu cho tất cả hộ trong ≤ 10 giây. | Đáp ứng |
| AC2 | Thất bại | Không tạo trùng | Kỳ thu đó đã được lập danh sách. | Kế toán lập lại. | Hệ thống cảnh báo và không tạo bản ghi trùng. | Đáp ứng |
| AC3 | Không đủ điều kiện | Chưa có khoản thu hiệu lực | Chưa có khoản thu bắt buộc nào đang hiệu lực. | Kế toán nhấn “Lập danh sách”. | Hệ thống không lập và báo cần tạo khoản thu trước. | Đáp ứng |
| AC4 | Hệ thống | Tính đúng từng hộ | Danh sách tháng đã lập. | Kế toán mở chi tiết một hộ. | Số tiền của hộ đúng theo diện tích và đơn giá của kỳ, đơn giá áp dụng được lưu kèm. | Đáp ứng |
| AC5 | Hệ thống | Tự lập kỳ hằng tháng | Danh mục khoản thu (bảng fee_category) có ít nhất một khoản bắt buộc đang áp dụng, chu kỳ hằng tháng. | Đến 00:00 ngày 1 hằng tháng (giờ Việt Nam). | Hệ thống tự tạo kỳ PERIOD-yyyyMM (nếu chưa có), lập khoản phải thu cho mọi khoản thu đó trong fee_category (tính theo diện tích hoặc mức cố định), lập phí gửi xe cho hộ có xe và phát thông báo thu phí một lần. | Đáp ứng |

### US-15 · F03.4 · Must · Hoàn thành

As a kế toán hoặc ban quản trị, I want to ghi nhận tiền mặt nộp tại quầy (số tiền từng khoản, ngày thu), lập phiếu thu và cập nhật công nợ ngay, so that số liệu luôn chuẩn xác và có chứng từ đối chiếu.

- Epic EP-03, nguồn RAW-023, RAW-026, RAW-044, đề bài, phiên bản v1.0, Sprint 2.
- Thay đổi: Thống nhất ưu tiên Must (đề bài gốc CW11). AC4 sửa: chỉ từ chối, phần “điều chỉnh có ghi log” chuyển thành hạng mục backlog BL-02.

| AC | Loại | Tên | Given | When | Then | Kiểm chứng |
|---|---|---|---|---|---|---|
| AC1 | Thành công | Nộp đủ | Hộ còn khoản cần thu. | Kế toán nhập số tiền bằng số cần đóng, ngày nộp và lưu. | Khoản được đánh dấu “Đã nộp”, còn thiếu bằng 0. | Đáp ứng |
| AC2 | Thành công | Nộp một phần | Hộ cần đóng 420.000 đồng. | Kế toán ghi nhận 200.000 đồng. | Hệ thống ghi số tiền, ngày và hiển thị còn thiếu 220.000 đồng. | Đáp ứng |
| AC3 | Thất bại | Số tiền không hợp lệ | Kế toán nhập số tiền ≤ 0 hoặc không phải số. | Nhấn “Lưu”. | Hệ thống từ chối và báo lỗi. | Đáp ứng |
| AC4 | Không đủ điều kiện | Kỳ thu đã khóa | Kỳ thu đã đóng sổ. | Kế toán ghi nhận khoản nộp cho kỳ đó. | Hệ thống từ chối ghi nhận và báo kỳ thu đã đóng (muốn ghi phải mở lại kỳ). | Đáp ứng (đã sửa AC) |
| AC5 | Hệ thống | Ghi đồng thời | Hai người ghi nhận cùng khoản nộp một lúc. | Cả hai lưu. | Hệ thống chỉ ghi một lần, người sau nhận cảnh báo trùng. | Đáp ứng |

### US-16 · F03.5 · Must · Hoàn thành

As a ban quản trị hoặc kế toán, I want to theo dõi danh sách hộ đã nộp, nộp một phần, chưa nộp và quá hạn trong kỳ, so that đôn đốc và nhắc nhở đúng đối tượng.

- Epic EP-03, nguồn RAW-024, RAW-037, phiên bản v1.0, Sprint 2.
- Thay đổi: Thống nhất Must (CW12); bổ sung trạng thái quá hạn và vai trò kế toán.

| AC | Loại | Tên | Given | When | Then | Kiểm chứng |
|---|---|---|---|---|---|---|
| AC1 | Thành công | Xem trạng thái tháng | Kỳ thu đã được lập danh sách. | Ban quản trị chọn kỳ cần xem. | Hệ thống hiển thị từng hộ với trạng thái đã nộp, nộp một phần, chưa nộp hoặc quá hạn. | Đáp ứng |
| AC2 | Thành công | Lọc | Danh sách đã hiển thị. | Ban quản trị lọc “Chưa đóng”. | Chỉ các hộ chưa đóng khoản bắt buộc được hiển thị. | Đáp ứng |
| AC3 | Thất bại | Kỳ chưa lập danh sách | Kỳ thu chưa lập danh sách. | Ban quản trị chọn kỳ đó. | Hệ thống báo chưa có dữ liệu. | Đáp ứng |
| AC4 | Không đủ điều kiện | Không có quyền xem toàn bộ | Người dùng là cư dân. | Mở danh sách công nợ toàn bộ hộ. | Hệ thống từ chối. | Đáp ứng |
| AC5 | Hệ thống | Khoản tự nguyện | Hộ không đóng khoản tự nguyện. | Ban quản trị xem danh sách nợ. | Hộ không bị liệt kê là còn nợ vì khoản này. | Đáp ứng |

### US-17 · F03.5 · Should · Hoàn thành

As a cư dân, I want to xem chi tiết công nợ và lịch sử các khoản đã nộp/chưa nộp của hộ mình, so that chủ động nắm bắt nghĩa vụ tài chính và nộp phí đúng hạn.

- Epic EP-03, nguồn RAW-002, RAW-012, RAW-014, phiên bản v1.0, Sprint 2.
- Thay đổi: Thêm RAW-014.

| AC | Loại | Tên | Given | When | Then | Kiểm chứng |
|---|---|---|---|---|---|---|
| AC1 | Thành công | Xem công nợ | Cư dân đã đăng nhập. | Mở mục công nợ. | Hệ thống hiển thị các khoản phải đóng, đã đóng, còn nợ của hộ mình. | Đáp ứng |
| AC2 | Thành công | Lọc đã nộp, chưa nộp | Hộ có nhiều khoản phí. | Cư dân lọc theo trạng thái. | Hệ thống chỉ hiển thị khoản theo trạng thái chọn. | Đáp ứng |
| AC3 | Thất bại | Bộ lọc không có kết quả | Hộ không có khoản nào ở trạng thái đã chọn. | Cư dân lọc theo trạng thái. | Hệ thống báo không có khoản nào. | Đáp ứng |
| AC4 | Không đủ điều kiện | Giới hạn dữ liệu | Cư dân đăng nhập. | Mở công nợ. | Hệ thống không hiển thị dữ liệu của hộ khác. | Đáp ứng |
| AC5 | Hệ thống | Công nợ khớp dữ liệu nộp | Hộ có khoản nộp một phần. | Cư dân xem công nợ. | Số còn thiếu khớp dữ liệu ghi nhận nộp. | Đáp ứng |

### US-18 · F03.6 · Must · Hoàn thành

As a ban quản trị, I want to tạo và quản lý các đợt vận động đóng góp tự nguyện, ghi nhận từng khoản đóng góp theo đợt, so that quản lý minh bạch từng nguồn quỹ từ thiện, xã hội.

- Epic EP-03, nguồn RAW-021, RAW-025, đề bài, phiên bản v1.0, Sprint 2.
- Thay đổi: Thống nhất Must (đề bài CW08); kế toán cũng được ghi nhận đóng góp.

| AC | Loại | Tên | Given | When | Then | Kiểm chứng |
|---|---|---|---|---|---|---|
| AC1 | Thành công | Tạo đợt đóng góp | Ban quản trị đã đăng nhập. | Tạo đợt (tên quỹ, thời gian thu) loại “tự nguyện”. | Đợt được lưu và tách riêng khỏi khoản bắt buộc. | Đáp ứng |
| AC2 | Thành công | Ghi nhận đóng góp | Đợt đang mở. | Ban quản trị ghi nhận hộ đóng góp kèm số tiền, ngày. | Khoản được gắn đúng đợt; đợt khác không bị ảnh hưởng. | Đáp ứng |
| AC3 | Thất bại | Thông tin đợt không hợp lệ | Ban quản trị đang tạo đợt. | Để trống tên quỹ hoặc chọn ngày kết thúc trước ngày bắt đầu. | Hệ thống từ chối và báo lỗi. | Đáp ứng |
| AC4 | Không đủ điều kiện | Đợt đã đóng | Đợt đóng góp đã kết thúc. | Ghi nhận thêm đóng góp. | Hệ thống từ chối. | Đáp ứng |
| AC5 | Hệ thống | Hộ không đóng | Hộ không tham gia đợt. | Xem danh sách đợt. | Hộ không bị tính nợ. | Đáp ứng |

### US-21 · F05.1 · Should · Hoàn thành

As a cư dân, I want to xem thông tin tài khoản ngân hàng và mã QR tĩnh của Ban quản trị kèm cú pháp nộp tiền, so that tôi có thể chuyển khoản thanh toán thuận tiện và chính xác.

- Epic EP-05, nguồn RAW-008, RAW-038, phiên bản v1.0 (đưa sớm từ v2.0), Sprint 2.
- Thay đổi: Thống nhất ưu tiên Should như backlog; bổ sung AC5: BQT cấu hình tài khoản nhận tiền.

| AC | Loại | Tên | Given | When | Then | Kiểm chứng |
|---|---|---|---|---|---|---|
| AC1 | Thành công | Hiển thị mã QR tĩnh và thông tin chuyển khoản | Cư dân đã đăng nhập và mở mục chi tiết khoản phí cần nộp. | Chọn hình thức chuyển khoản ngân hàng. | Hệ thống hiển thị ảnh mã QR tĩnh của Ban quản trị, số tài khoản, ngân hàng thụ hưởng, tên chủ tài khoản và cú pháp chuyển tiền mẫu chứa mã căn hộ. | Đáp ứng |
| AC2 | Thất bại | Đã hoàn thành đóng phí | Căn hộ đã nộp đủ toàn bộ các khoản phí trong kỳ. | Cư dân mở xem hình thức thanh toán. | Hệ thống hiển thị thông báo căn hộ đã hoàn thành đóng phí kỳ này, không còn khoản nợ cần thanh toán. | Đáp ứng |
| AC3 | Không đủ điều kiện | Xem thông tin căn hộ khác | Người dùng đăng nhập tài khoản với vai trò cư dân. | Cố ý tìm kiếm hoặc xem thông tin nợ phí của căn hộ khác. | Hệ thống từ chối truy cập và cảnh báo không có quyền xem thông tin của hộ khác. | Đáp ứng |
| AC4 | Hệ thống | Cú pháp nội dung chuẩn hóa | Màn hình mã QR tĩnh hiển thị. | Cư dân xem nội dung hướng dẫn. | Cú pháp gợi ý hiển thị đúng định dạng chuẩn: [Mã Căn Hộ] [Kỳ thu] (hỗ trợ nút sao chép nội dung nhanh). | Đáp ứng |
| AC5 | Hệ thống | Cấu hình tài khoản nhận tiền | Ban quản trị đã đăng nhập. | Nhập mã/tên ngân hàng, số tài khoản, chủ tài khoản, ảnh QR, mẫu cú pháp và lưu. | Cư dân thấy thông tin mới ở màn hình chuyển khoản; kế toán chỉ được xem. | Đáp ứng |

### US-22 · F05.2 · Could · Chưa làm

As a ban quản trị, I want to kiểm tra sao kê ngân hàng và xác nhận nộp tiền chuyển khoản thủ công cho từng hộ, so that ghi nhận chính xác trạng thái đóng phí và giảm trừ công nợ.

- Epic EP-05, nguồn RAW-011, RAW-038, RAW-068, phiên bản v2.0, Chưa xếp.
- Thay đổi: Có trong sheet User Story nhưng thiếu trong backlog; mã nguồn mới có PaymentMethod.TRANSFER, chưa có API xác nhận. Đưa vào backlog v2.0.
- Acceptance criteria: chưa viết; sẽ bổ sung khi US được xếp vào sprint.

### US-24 · F06.1 · Should · Hoàn thành

As a kế toán hoặc ban quản trị, I want hệ thống gửi thông báo số tiền cần đóng của kỳ cho từng hộ, so that tiết kiệm thời gian soạn thư và phát giấy báo thủ công.

- Epic EP-06, nguồn RAW-002, RAW-022, RAW-036, phiên bản v1.0, Sprint 2.
- Thay đổi: Bổ sung vai trò BQT; thông báo cũng được phát tự động khi lập kỳ hằng tháng.

| AC | Loại | Tên | Given | When | Then | Kiểm chứng |
|---|---|---|---|---|---|---|
| AC1 | Thành công | Gửi thông báo thu phí | Đã lập danh sách thu của tháng. | Kế toán chọn “Gửi thông báo”. | Mỗi hộ nhận thông báo với đúng số tiền và hạn nộp, không phải soạn từng thư. | Đáp ứng |
| AC2 | Thất bại | Thiếu liên hệ | Hộ chưa có thông tin liên hệ. | Hệ thống gửi thông báo. | Hệ thống báo danh sách hộ gửi không được. | Đáp ứng |
| AC3 | Không đủ điều kiện | Chưa lập danh sách thu | Tháng chưa lập danh sách thu. | Kế toán chọn “Gửi thông báo”. | Hệ thống không gửi và báo cần lập danh sách trước. | Đáp ứng |
| AC4 | Hệ thống | Lưu lịch sử gửi | Thông báo được gửi. | Kế toán xem lịch sử. | Hệ thống lưu hộ nhận, thời điểm, trạng thái và không gửi trùng. | Đáp ứng |

### US-25 · F06.2 · Should · Hoàn thành

As a kế toán hoặc ban quản trị, I want to gửi thông báo nhắc nợ đến các hộ còn nợ hoặc quá hạn, so that thu hồi công nợ đầy đủ và đúng thời hạn.

- Epic EP-06, nguồn RAW-037, RAW-063, phiên bản v1.0, Sprint 2.
- Thay đổi: Bổ sung lựa chọn chỉ nhắc hộ quá hạn (overdueOnly).

| AC | Loại | Tên | Given | When | Then | Kiểm chứng |
|---|---|---|---|---|---|---|
| AC1 | Thành công | Nhắc nợ | Có hộ chưa đóng khoản bắt buộc quá hạn. | Kế toán chọn “Nhắc nợ”. | Chỉ các hộ quá hạn nhận thông báo nhắc. | Đáp ứng |
| AC2 | Thất bại | Gửi nhắc nợ lỗi | Kênh gửi gặp lỗi. | Hệ thống gửi nhắc nợ. | Hệ thống ghi nhận gửi lỗi và cho phép gửi lại. | Đáp ứng |
| AC3 | Không đủ điều kiện | Không có hộ quá hạn | Không hộ nào quá hạn. | Kế toán chọn “Nhắc nợ”. | Hệ thống báo không có hộ cần nhắc. | Đáp ứng |
| AC4 | Hệ thống | Hộ đã đóng | Hộ đã nộp đủ. | Kế toán nhắc nợ. | Hộ đó không nhận thông báo. | Đáp ứng |

### US-26 · F06.3 · Should · Hoàn thành

As a ban quản trị, I want to gửi các thông báo chung (bảo trì, điện/nước, an ninh, thông tin chung) đến một hộ, nhóm hộ, theo tầng hoặc toàn bộ, so that mọi người nắm bắt kịp thời các sự kiện trong chung cư.

- Epic EP-06, nguồn RAW-004, RAW-006, RAW-053, RAW-054, phiên bản v1.0, Sprint 2.
- Thay đổi: Bổ sung đối tượng nhận theo tầng (BY_FLOOR).

| AC | Loại | Tên | Given | When | Then | Kiểm chứng |
|---|---|---|---|---|---|---|
| AC1 | Thành công | Gửi thông báo chung | Ban quản trị đã đăng nhập. | Soạn thông báo (loại, nội dung), chọn một hộ, nhóm hộ hoặc tất cả rồi gửi. | Đúng đối tượng nhận thông báo; hệ thống lưu lịch sử đã gửi. | Đáp ứng |
| AC2 | Thành công | Thông báo điện, nước | Có lịch cắt điện hoặc thông báo thu phí nước từ công ty cung cấp. | Ban quản trị nhập và gửi. | Cư dân nhận thông báo với loại “Điện/Nước”. | Đáp ứng |
| AC3 | Thất bại | Thiếu nội dung hoặc người nhận | Ban quản trị đang soạn thông báo. | Bỏ trống nội dung hoặc không chọn người nhận rồi gửi. | Hệ thống từ chối và báo lỗi. | Đáp ứng |
| AC4 | Không đủ điều kiện | Không có quyền gửi | Người dùng là cư dân. | Gửi thông báo chung. | Hệ thống từ chối. | Đáp ứng |
| AC5 | Hệ thống | Gửi đúng đối tượng | Thông báo gửi cho một nhóm hộ. | Hoàn tất gửi. | Chỉ nhóm hộ đã chọn nhận thông báo. | Đáp ứng |

### US-27 · F06.4 · Should · Hoàn thành

As a cư dân, I want to xem các thông báo gửi đến hộ mình, lọc thông báo quan trọng/chưa đọc, so that không bỏ lỡ tin quan trọng và không bị làm phiền.

- Epic EP-06, nguồn RAW-004, RAW-013, phiên bản v1.0, Sprint 2.
- Thay đổi: AC4 sửa cho khớp thiết kế: mọi thông báo có mức ưu tiên, loại khác GENERAL luôn là Quan trọng; cư dân lọc “Chỉ quan trọng”.

| AC | Loại | Tên | Given | When | Then | Kiểm chứng |
|---|---|---|---|---|---|---|
| AC1 | Thành công | Xem thông báo | Cư dân đã đăng nhập. | Mở danh sách thông báo. | Hệ thống hiển thị thông báo gửi đến hộ mình, mới nhất trước. | Đáp ứng |
| AC2 | Thất bại | Chưa có thông báo | Hộ chưa có thông báo. | Cư dân mở danh sách thông báo. | Hệ thống hiển thị “Chưa có thông báo”. | Đáp ứng |
| AC3 | Không đủ điều kiện | Thông báo của hộ khác | Cư dân đã đăng nhập. | Cố mở thông báo gửi cho hộ khác. | Hệ thống từ chối. | Đáp ứng |
| AC4 | Hệ thống | Phân loại mức quan trọng | Thông báo được gắn mức Quan trọng/Bình thường (phí, nợ, bảo trì, điện nước, an ninh luôn là Quan trọng). | Cư dân bật bộ lọc “Chỉ quan trọng”. | Chỉ thông báo mức Quan trọng được hiển thị; thông báo gửi lỗi/bỏ qua không hiển thị. | Đáp ứng (đã sửa AC) |

### US-28 · F07.1 · Could · Hoàn thành

As a ban quản trị, I want to quản lý phương tiện đăng ký của từng hộ và tự động tính phí gửi xe hằng tháng, so that tính đúng biểu phí cho xe máy và ô tô.

- Epic EP-07, nguồn RAW-006, đề bài, phiên bản v1.1 (đưa sớm từ v2.0), Sprint 3.
- Thay đổi: Có trong sheet User Story nhưng thiếu trong backlog. Commit 355c6ef làm phần danh mục phương tiện: Ban quản trị và Kế toán xem, lọc phương tiện đăng ký của mọi hộ, duyệt / từ chối đăng ký, xếp chỗ để xe, ngừng gửi xe (GET /vehicles, PATCH /vehicles/{id}/status); mức phí tháng của từng xe lấy từ biểu phí gửi xe ở cấu hình thu hộ (US-29). Commit b638120 làm phần tự động tính phí: ParkingBillingService đếm số xe ACTIVE của từng hộ đang hoạt động theo từng loại xe có đơn giá gửi xe đang bật (nhập theo số lượng), lưu thành khoản thu hộ và khoản phải thu của kỳ (POST /billing-periods/{id}/utility-charges/parking/generate, BQT và Kế toán; nút “Lấy từ đăng ký gửi xe” ở /thu-ho); tác vụ đầu tháng tự chạy bước này sau khi lập danh sách phải thu của kỳ và, từ bản sửa sau commit b638120, trước khi gửi thông báo thu phí nên số tiền trong thông báo đã gồm phí gửi xe; chạy lại không sinh trùng, khoản đã có tiền nộp không bị sửa. Cũng ở commit này: đổi được chỗ để xe của xe đang gửi, hộ nhận thông báo. Xếp Hoàn thành vì cả hai phần của mô tả US (quản lý phương tiện đăng ký, tự động tính phí gửi xe hằng tháng) đã có trong mã nguồn. Hạn chế còn lại: BQT / Kế toán không đăng ký xe thay hộ, chỉ cư dân đăng ký (US-30); hộ không còn xe đang gửi thì khoản thu hộ gửi xe đã lập trong kỳ không tự xóa; tác vụ đầu tháng chỉ lập phí gửi xe khi chính lượt chạy đó lập danh sách phải thu (kỳ đã lập tay từ trước thì bấm nút ở /thu-ho).
- Acceptance criteria: chưa viết nên chưa nghiệm thu theo AC; phần đã làm được kiểm chứng qua AC của US-30 và test us30_vehicleRegistrationLifecycle, us28_parkingBillingAndSlotChange (chạy trên H2 chế độ PostgreSQL).

### US-29 · F07.2 · Should · Hoàn thành

As a kế toán hoặc ban quản trị, I want to nhập số tiền/chỉ số điện, nước, internet, gửi xe của từng hộ theo kỳ (nhập tay hoặc file Excel), so that thu hộ đầy đủ và tập trung vào một lần thu.

- Epic EP-07, nguồn RAW-003, RAW-053, RAW-054, phiên bản v1.0 (đưa sớm từ v2.0), Sprint 2.
- Thay đổi: Bổ sung nhập file Excel, cấu hình đơn giá/bậc thang/VAT (BQT) và gửi xe theo số lượng.

| AC | Loại | Tên | Given | When | Then | Kiểm chứng |
|---|---|---|---|---|---|---|
| AC1 | Thành công | Nhập điện, nước, internet | Kế toán đã đăng nhập, kỳ thu đã mở. | Nhập số tiền điện, nước, internet của hộ theo thông báo công ty cung cấp. | Hệ thống lưu và cộng vào phần thu của hộ trong kỳ. | Đáp ứng |
| AC2 | Thất bại | Số tiền không hợp lệ | Kế toán nhập số âm hoặc ký tự. | Nhấn “Lưu”. | Hệ thống từ chối và báo lỗi. | Đáp ứng |
| AC3 | Không đủ điều kiện | Kỳ thu chưa mở | Kỳ thu chưa mở hoặc đã đóng. | Kế toán nhập tiền điện, nước, internet. | Hệ thống từ chối và báo trạng thái kỳ. | Đáp ứng |
| AC4 | Hệ thống | Cộng đúng vào hóa đơn | Đã nhập điện, nước, internet cho hai hộ. | Kế toán xem hóa đơn từng hộ. | Mỗi khoản được cộng đúng vào hóa đơn của hộ tương ứng. | Đáp ứng |
| AC5 | Thành công | Nhập từ file Excel | Kỳ thu đang mở, dịch vụ đã cấu hình đơn giá. | Kế toán tải file mẫu, điền số liệu và tải lên. | Hệ thống kiểm tra từng dòng, lưu các dòng hợp lệ và trả danh sách dòng lỗi kèm lý do. | Đáp ứng |
| AC6 | Không đủ điều kiện | Khoản thu hộ đã được thanh toán | Khoản thu hộ của hộ đã có tiền nộp. | Kế toán sửa hoặc xóa khoản đó. | Hệ thống từ chối (UTILITY_CHARGE_LOCKED). | Đáp ứng |

### US-30 · F07.3 · Won't (v1.0) · Hoàn thành

As a cư dân, I want to đăng ký phương tiện gửi xe và kiểm tra chỗ để xe của căn hộ mình, so that nắm rõ chi phí và thông tin dịch vụ tòa nhà.

- Epic EP-07, nguồn RAW-003, RAW-006, phiên bản v1.1 (đưa sớm từ v2.0), Sprint 3.
- Thay đổi: Thiếu trong backlog. Đã hiện thực ở commit 355c6ef (/me/vehicles, /vehicles · VehicleService, trang /gui-xe và /quan-ly-gui-xe): loại xe MOTORBIKE / CAR / BICYCLE, biển số bắt buộc trừ xe đạp; trạng thái PENDING → ACTIVE / REJECTED / CANCELLED, ACTIVE → CANCELLED; xe ACTIVE còn đổi được chỗ để xe (commit b638120). Khác với AC4: người xác nhận là Ban quản trị hoặc Kế toán (quyết định của product owner). “Tính phí” ở đây là mức phí tháng hiển thị cho hộ (chỉ cộng xe ACTIVE); việc đưa phí vào kỳ thu làm ở US-28 (lập khoản thu hộ gửi xe từ các xe ACTIVE, commit b638120).

| AC | Loại | Tên | Given | When | Then | Kiểm chứng |
|---|---|---|---|---|---|---|
| AC1 | Thành công | Xem dịch vụ | Cư dân đã đăng nhập. | Mở mục dịch vụ. | Hệ thống hiển thị phương tiện, chỗ để xe, mức phí của hộ mình. | Đáp ứng |
| AC2 | Thất bại | Đăng ký không hợp lệ | Cư dân đang đăng ký xe. | Nhập biển số trùng hoặc thiếu loại xe. | Hệ thống từ chối và báo lỗi. | Đáp ứng |
| AC3 | Không đủ điều kiện | Phương tiện hộ khác | Cư dân đã đăng nhập. | Cố xem phương tiện của hộ khác. | Hệ thống từ chối. | Đáp ứng |
| AC4 | Hệ thống | Đăng ký dịch vụ | Cư dân muốn đăng ký thêm xe. | Gửi yêu cầu đăng ký. | Yêu cầu chờ Ban quản trị xác nhận trước khi tính phí. | Đáp ứng |

### US-31 · F08.1 · Won't (v1.0) · Hoàn thành

As a cư dân, I want to gửi phản ánh sự cố kỹ thuật kèm hình ảnh và theo dõi trạng thái xử lý, so that Ban quản trị kịp thời tiếp nhận và khắc phục.

- Epic EP-08, nguồn RAW-007, RAW-061, phiên bản v1.1 (đưa sớm từ v3.0), Sprint 3.
- Thay đổi: Thiếu trong backlog. Đã hiện thực ở commit 355c6ef dưới tên “yêu cầu sửa chữa” (/me/repair-requests · RepairRequestService, trang /sua-chua): cả 5 AC đáp ứng; mã yêu cầu dạng SC-yyyyMM-xxxx; thời gian xảy ra không bắt buộc. Commit b638120 bổ sung tải ảnh sự cố như mô tả US: POST /me/repair-requests/attachments nhận ảnh JPG / PNG / WEBP (xác định theo nội dung tệp), mỗi ảnh tối đa 5 MB, tối đa 5 ảnh cho một yêu cầu, lưu trong bảng repair_attachment; ảnh hiển thị ở trang chi tiết của cư dân và của BQT / Kế toán. Cũng từ commit này mọi tài khoản cư dân cùng hộ xem được yêu cầu và ảnh của hộ (trước đó chỉ người gửi); hộ khác vẫn bị từ chối (403). Khác với AC4: AC ghi “sự cố do người khác gửi”, mã nguồn từ chối theo hộ chứ không theo người gửi, vì thông báo tiến độ gửi cho cả hộ. Kiểm chứng: test us31_us32_repairRequestLifecycle, us31_attachmentsAndHouseholdVisibility (chạy trên H2 chế độ PostgreSQL).

| AC | Loại | Tên | Given | When | Then | Kiểm chứng |
|---|---|---|---|---|---|---|
| AC1 | Thành công | Gửi báo cáo sự cố | Cư dân đã đăng nhập. | Nhập mô tả, vị trí, thời gian và gửi. | Sự cố được ghi nhận ở trạng thái “Mới”. | Đáp ứng |
| AC2 | Thành công | Theo dõi trạng thái | Sự cố đã gửi. | Cư dân mở danh sách sự cố của mình. | Hệ thống hiển thị trạng thái hiện tại. | Đáp ứng |
| AC3 | Thất bại | Thiếu mô tả | Cư dân đang báo sự cố. | Bỏ trống mô tả rồi gửi. | Hệ thống từ chối và báo lỗi. | Đáp ứng |
| AC4 | Không đủ điều kiện | Sự cố của người khác | Cư dân đã đăng nhập. | Cố xem trạng thái sự cố do người khác gửi. | Hệ thống từ chối. | Đáp ứng |
| AC5 | Hệ thống | Lưu sự cố | Sự cố được gửi. | Hoàn tất gửi. | Hệ thống lưu mã sự cố duy nhất, người gửi và thời điểm. | Đáp ứng |

### US-32 · F08.1 · Won't (v1.0) · Hoàn thành

As a ban quản trị, I want to tiếp nhận và cập nhật tiến độ xử lý sự cố, so that cư dân nắm được tình hình và nâng cao hiệu quả vận hành.

- Epic EP-08, nguồn RAW-007, RAW-061, phiên bản v1.1 (đưa sớm từ v3.0), Sprint 3.
- Thay đổi: Thiếu trong backlog. Đã hiện thực ở commit 355c6ef (/repair-requests · RepairRequestService, trang /quan-ly-sua-chua): trạng thái NEW (Mới) → IN_PROGRESS (Đang xử lý) → DONE (Đã xong) / REJECTED (Từ chối, bắt buộc ghi chú); DONE và REJECTED là trạng thái kết thúc; mỗi lần đổi ghi repair_request_history và gửi thông báo trong ứng dụng cho hộ của người gửi. Khác với mô tả US: Kế toán cũng được tiếp nhận và đổi trạng thái như Ban quản trị (quyết định của product owner).

| AC | Loại | Tên | Given | When | Then | Kiểm chứng |
|---|---|---|---|---|---|---|
| AC1 | Thành công | Tiếp nhận sự cố | Có sự cố mới. | Ban quản trị mở danh sách sự cố. | Hệ thống hiển thị đầy đủ thông tin do cư dân gửi. | Đáp ứng |
| AC2 | Thành công | Cập nhật trạng thái | Sự cố đang xử lý. | Ban quản trị đổi trạng thái (đang xử lý, đã xong). | Hệ thống lưu và cư dân thấy trạng thái mới. | Đáp ứng |
| AC3 | Thất bại | Chuyển trạng thái sai | Sự cố đã ở trạng thái “Đã xong”. | Ban quản trị chuyển về “Mới”. | Hệ thống từ chối chuyển trạng thái. | Đáp ứng |
| AC4 | Không đủ điều kiện | Không có quyền cập nhật | Người dùng là cư dân. | Đổi trạng thái sự cố. | Hệ thống từ chối. | Đáp ứng |
| AC5 | Hệ thống | Lưu lịch sử trạng thái | Sự cố đổi trạng thái. | Mở lịch sử sự cố. | Hệ thống lưu từng lần đổi gồm người thực hiện và thời điểm. | Đáp ứng |

### US-33 · F08.2 · Could · Hoàn thành một phần

As a cư dân, I want to gửi góp ý, khiếu nại hoặc đánh giá dịch vụ vận hành (kèm ảnh) và nhận phản hồi; ban quản trị tiếp nhận, phản hồi và cập nhật trạng thái xử lý, so that Ban quản trị lắng nghe và nâng cao chất lượng phục vụ.

- Epic EP-08, nguồn RAW-007, RAW-009, RAW-017, RAW-058, RAW-061, RAW-072, phiên bản v1.0 (đưa sớm từ v3.0), Sprint 2.
- Thay đổi: Bản gốc ghi “cư dân hoặc ban quản trị” gửi góp ý; API /me/feedbacks chỉ mở cho RESIDENT nên BQT/Kế toán chưa gửi được. Bổ sung phần BQT xử lý (đã làm). Đồng bộ nguồn với Client wishlist: thêm RAW-007, RAW-061 (đáp ứng tạm phần khiếu nại, theo dõi xử lý) và RAW-072.

| AC | Loại | Tên | Given | When | Then | Kiểm chứng |
|---|---|---|---|---|---|---|
| AC1 | Thành công | Gửi góp ý | Người dùng đã đăng nhập. | Chọn loại (góp ý/khiếu nại/đánh giá), hạng mục dịch vụ, nhập nội dung (và điểm 1–5 nếu là đánh giá) rồi gửi. | Hệ thống lưu góp ý kèm người gửi và thời gian. | Đáp ứng một phần |
| AC2 | Thành công | Xem góp ý | Có góp ý đã gửi. | Ban quản trị mở danh sách góp ý. | Hệ thống hiển thị danh sách góp ý, lọc theo trạng thái/loại/hạng mục; BQT phản hồi và đổi trạng thái (Mới → Đang xử lý → Đã giải quyết/Từ chối). | Đáp ứng |
| AC3 | Thất bại | Nội dung rỗng | Người dùng đang gửi góp ý. | Bỏ trống nội dung rồi gửi. | Hệ thống từ chối và báo lỗi. | Đáp ứng |
| AC4 | Không đủ điều kiện | Chưa đăng nhập | Người dùng chưa đăng nhập. | Gửi góp ý. | Hệ thống yêu cầu đăng nhập. | Đáp ứng |
| AC5 | Hệ thống | Lưu góp ý nguyên vẹn | Góp ý đã gửi. | Mở lại góp ý. | Nội dung, người gửi và thời gian được lưu nguyên vẹn, không sửa được. | Đáp ứng |
| AC6 | Không đủ điều kiện | Giới hạn số góp ý mỗi ngày | Cư dân đã gửi 10 góp ý trong ngày. | Gửi thêm góp ý. | Hệ thống từ chối và báo vượt giới hạn. | Đáp ứng |

### US-34 · F09.1 · Must · Hoàn thành

As a ban quản trị hoặc kế toán, I want to xem tổng quan số tiền đã thu, còn thiếu, tỷ lệ hoàn thành, top hộ nợ và thống kê theo tháng, năm, so that nắm bắt tình hình tài chính của khu dân cư.

- Epic EP-09, nguồn RAW-031, RAW-040, RAW-049, phiên bản v1.0, Sprint 2.
- Thay đổi: Thống nhất Must (CW14).

| AC | Loại | Tên | Given | When | Then | Kiểm chứng |
|---|---|---|---|---|---|---|
| AC1 | Thành công | Tổng quan thu | Đã có dữ liệu thu của kỳ. | Ban quản trị mở màn hình tổng quan. | Hệ thống hiển thị đã thu, còn thiếu, tỷ lệ đóng. | Đáp ứng |
| AC2 | Thất bại | Không có dữ liệu | Kỳ chọn chưa có giao dịch. | Ban quản trị thống kê. | Hệ thống hiển thị số liệu bằng 0, không báo lỗi. | Đáp ứng |
| AC3 | Không đủ điều kiện | Không có quyền xem tổng quan | Người dùng là cư dân. | Mở tổng quan toàn chung cư. | Hệ thống từ chối. | Đáp ứng |
| AC4 | Hệ thống | Thống kê theo kỳ | Có dữ liệu nhiều tháng. | Chọn thống kê theo tháng hoặc năm. | Số liệu khớp với dữ liệu thu gốc và hiển thị trong ≤ 3 giây. | Đáp ứng |

### US-35 · F09.1 · Should · Hoàn thành

As a kế toán, I want to lập báo cáo thu phí (tổng hợp, chi tiết theo hộ, danh sách phiếu thu, danh sách nợ) theo khoảng thời gian và xuất file Excel/PDF, so that báo cáo tình hình nộp phí cho Ban quản trị.

- Epic EP-09, nguồn RAW-039, RAW-040, phiên bản v1.0, Sprint 2.
- Thay đổi: Bổ sung 4 loại báo cáo có trong FeeReportType.

| AC | Loại | Tên | Given | When | Then | Kiểm chứng |
|---|---|---|---|---|---|---|
| AC1 | Thành công | Lập báo cáo thu phí | Có dữ liệu các khoản thu trong kỳ báo cáo. | Kế toán chọn khoảng thời gian và nhấn “Lập báo cáo”. | Hệ thống hiển thị bảng tổng hợp gồm tổng số phải thu, tổng đã thu, tổng còn nợ và chi tiết theo từng loại phí. | Đáp ứng |
| AC2 | Thành công | Xuất file báo cáo | Báo cáo thu phí đã được lập trên màn hình. | Kế toán bấm xuất file Excel hoặc PDF. | Hệ thống tải về file báo cáo đúng định dạng, hiển thị chuẩn tiếng Việt Unicode có dấu. | Đáp ứng |
| AC3 | Thất bại | Khoảng thời gian không hợp lệ | Kế toán đang chọn thời gian báo cáo. | Chọn ngày bắt đầu lớn hơn ngày kết thúc. | Hệ thống cảnh báo khoảng thời gian không hợp lệ và yêu cầu chọn lại. | Đáp ứng |
| AC4 | Không đủ điều kiện | Không có quyền lập báo cáo | Người dùng đăng nhập với vai trò cư dân. | Cố gắng truy cập chức năng lập báo cáo thu phí. | Hệ thống từ chối truy cập. | Đáp ứng |
| AC5 | Hệ thống | Số liệu khớp dữ liệu gốc | Báo cáo thu phí được tạo. | Hệ thống tổng hợp số liệu. | Các chỉ số tổng thu và dư nợ khớp chính xác 100% với dữ liệu các giao dịch thu phí gốc. | Đáp ứng |

### US-36 · F09.2 · Must · Hoàn thành

As a ban quản trị, I want to thống kê khoản đóng góp theo đợt và lập, xuất biên bản giao nhận tiền ủng hộ, so that báo cáo minh bạch với chính quyền, tổ dân phố.

- Epic EP-09, nguồn RAW-032, RAW-051, phiên bản v1.0, Sprint 2.
- Thay đổi: Thống nhất Must (CW14 + đề bài).

| AC | Loại | Tên | Given | When | Then | Kiểm chứng |
|---|---|---|---|---|---|---|
| AC1 | Thành công | Thống kê theo đợt | Có nhiều đợt đóng góp. | Ban quản trị chọn một đợt. | Hệ thống hiển thị tổng số tiền, số hộ tham gia của đợt đó. | Đáp ứng |
| AC2 | Thành công | Biên bản giao nhận | Đợt đóng góp đã kết thúc. | Ban quản trị xuất biên bản giao nhận tiền ủng hộ. | Biên bản có tên quỹ, tổng tiền, ngày và xuất được ra PDF. | Đáp ứng |
| AC3 | Thất bại | Đợt chưa có đóng góp | Đợt chưa có khoản đóng góp. | Ban quản trị xuất biên bản. | Hệ thống hiển thị 0 và không xuất biên bản. | Đáp ứng |
| AC4 | Không đủ điều kiện / quyền | Đợt chưa kết thúc | Đợt còn đang mở. | Ban quản trị xuất biên bản giao nhận. | Hệ thống cảnh báo và chỉ cho xuất bản nháp. | Đáp ứng |
| AC5 | Hệ thống xử lý | Tổng khớp khoản đã ghi | Đợt có nhiều khoản đóng góp. | Xem thống kê. | Tổng tiền đợt bằng tổng các khoản đã ghi nhận. | Đáp ứng |

### US-37 · F09.3 · Should · Hoàn thành

As a cơ quan chức năng hoặc ban quản trị, I want to xem và xuất báo cáo cư trú, biến động và PCCC theo hộ, tầng, so that phục vụ quản lý cư trú, PCCC.

- Epic EP-09, nguồn RAW-033, RAW-047, RAW-048, RAW-055, RAW-056, phiên bản v1.0, Sprint 2.
- Thay đổi: Bổ sung báo cáo biến động và PCCC; BQT cũng được xem (SecurityConfig). Đồng bộ nguồn với Client wishlist: thêm RAW-056.

| AC | Loại | Tên | Given | When | Then | Kiểm chứng |
|---|---|---|---|---|---|---|
| AC1 | Thành công | Báo cáo cư trú | Cơ quan chức năng có quyền xem báo cáo. | Chọn báo cáo cư trú theo hộ hoặc tầng. | Hệ thống hiển thị số người cư trú và tình trạng cư trú. | Đáp ứng |
| AC2 | Thất bại | Không có dữ liệu | Hộ hoặc tầng chọn không tồn tại. | Chọn báo cáo cư trú. | Hệ thống báo không có dữ liệu. | Đáp ứng |
| AC3 | Không đủ điều kiện / quyền | Không có quyền | Người dùng không phải cơ quan chức năng hoặc Ban quản trị. | Mở báo cáo cư trú. | Hệ thống từ chối. | Đáp ứng |
| AC4 | Hệ thống xử lý | Ẩn thông tin cá nhân | Báo cáo gửi cho bên ngoài. | Xuất báo cáo tổng hợp. | Báo cáo không chứa thông tin cá nhân chi tiết, trừ khi cơ quan có thẩm quyền yêu cầu và được ghi log. | Đáp ứng |

### US-38 · F01.1 · Must · Hoàn thành

As a ban quản trị, I want to quản lý danh mục căn hộ (số căn hộ, tầng, diện tích), so that hộ gia đình được gắn đúng căn hộ và phí theo m² tính đúng diện tích.

- Epic EP-01, nguồn RAW-027, đề bài, phiên bản v1.0, Sprint 2.
- Thay đổi: MỚI: chức năng đã có trong mã nguồn (ApartmentController, trang /can-ho) nhưng chưa có user story.

| AC | Loại | Tên | Given | When | Then | Kiểm chứng |
|---|---|---|---|---|---|---|
| AC1 | Thành công | Thêm căn hộ | Ban quản trị đã đăng nhập. | Nhập số căn hộ, tầng (1–60), diện tích (>0, ≤1000 m²) và lưu. | Căn hộ được tạo và có thể chọn khi tạo hộ gia đình. | Đáp ứng |
| AC2 | Thất bại | Trùng số căn hộ | Số căn hộ đã tồn tại. | Lưu căn hộ. | Hệ thống từ chối và báo trùng số căn hộ. | Đáp ứng |
| AC3 | Không đủ điều kiện | Không có quyền sửa | Người dùng là kế toán. | Thêm/sửa căn hộ. | Hệ thống từ chối (kế toán chỉ được xem). | Đáp ứng |
| AC4 | Hệ thống | Diện tích dùng để tính phí | Căn hộ đã có diện tích. | Lập danh sách thu khoản tính theo m². | Số tiền = diện tích căn hộ × đơn giá. | Đáp ứng |

