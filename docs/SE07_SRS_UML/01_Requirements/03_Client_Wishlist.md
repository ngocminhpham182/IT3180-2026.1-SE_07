# Client Wishlist

> Bản rà soát ngày 18/12/2026, đối chiếu mã nguồn nhánh `sprint_1` (commit 48cf62c). File gốc trong Drive giữ nguyên. Bảng tính tương ứng: `SE_07_Requirements_DaRaSoat.xlsx`. Cập nhật 19/12/2026 theo commit 355c6ef (yêu cầu sửa chữa, đăng ký gửi xe, nhật ký tra cứu cư trú). Cập nhật tiếp 19/12/2026 theo commit b638120 (tự động tính phí gửi xe, ảnh đính kèm yêu cầu sửa chữa, đổi chỗ để xe).

## Danh sách mong muốn đã chuẩn hóa

| ID | Bên liên quan | Mong muốn | Nguồn | Phiên bản | US | Trạng thái |
|---|---|---|---|---|---|---|
| CW01 | Ban quản trị | Quản lý thông tin các hộ gia đình tập trung trên phần mềm thay vì sổ sách và Excel. | Đề bài gốc | v1.0 | US-01, US-38 | Hoàn thành |
| CW02 | Ban quản trị | Thêm, sửa và cập nhật thông tin hộ gia đình khi có thay đổi. | Đề bài gốc | v1.0 | US-01 | Hoàn thành |
| CW03 | Ban quản trị | Quản lý danh sách nhân khẩu của từng hộ để biết chính xác ai đang sinh sống. | Đề bài gốc | v1.0 | US-02 | Hoàn thành |
| CW04 | Ban quản trị | Ghi nhận thay đổi nhân khẩu (chuyển đến/đi, sinh, mất, tạm trú, tạm vắng) và lưu lịch sử. | Đề bài gốc | v1.0 | US-03 | Hoàn thành |
| CW05 | Ban quản trị | Tìm kiếm nhanh thông tin hộ gia đình hoặc nhân khẩu. | Đề bài gốc | v1.0 | US-04 | Hoàn thành |
| CW06 | Ban quản trị | Tổng hợp thông tin nhân khẩu để cung cấp cho cơ quan chức năng khi được yêu cầu. | Đề bài gốc | v1.0 | US-07, US-37 | Hoàn thành |
| CW07 | Ban quản trị / Kế toán | Tạo và quản lý các loại khoản thu của chung cư. | Đề bài gốc | v1.0 | US-12 | Hoàn thành |
| CW08 | Ban quản trị / Kế toán | Phân biệt khoản phí bắt buộc và khoản đóng góp tự nguyện. | Đề bài gốc | v1.0 | US-12, US-18 | Hoàn thành |
| CW09 | Ban quản trị / Kế toán | Tính phí dịch vụ và phí quản lý cho từng hộ dựa trên diện tích căn hộ. | Đề bài gốc | v1.0 | US-13 | Hoàn thành |
| CW10 | Ban quản trị / Kế toán | Hằng tháng biết chính xác mỗi hộ cần đóng những khoản nào, bao nhiêu tiền. | Đề bài gốc | v1.0 | US-14, US-24 | Hoàn thành |
| CW11 | Ban quản trị / Kế toán | Ghi nhận mỗi lần hộ nộp tiền (khoản đã nộp, số tiền, ngày nộp). | Đề bài gốc | v1.0 | US-15 | Hoàn thành |
| CW12 | Ban quản trị / Kế toán | Biết hộ nào đã đóng và hộ nào còn chưa đóng khoản bắt buộc. | Đề bài gốc | v1.0 | US-16, US-25 | Hoàn thành |
| CW13 | Ban quản trị / Kế toán | Xem lại lịch sử đóng phí của một hộ khi cần đối chiếu. | Đề bài gốc | v1.0 | US-16 (debt-details), US-15 (phiếu thu) | Hoàn thành |
| CW14 | Ban quản trị / Kế toán | Thống kê số tiền đã thu theo khoản và theo khoảng thời gian. | Đề bài gốc | v1.0 | US-34, US-35, US-36 | Hoàn thành |
| CW15 | Ban quản trị | Chỉ người có thẩm quyền mới được truy cập và thay đổi dữ liệu. | Đề bài gốc | v1.0 | US-08, US-09 | Hoàn thành |
| CW16 | Cư dân | Đăng nhập để xem thông tin căn hộ, hộ của mình. | Nhóm đề xuất (CW-P01) – đã xác nhận | v1.0 | US-05, US-08 | Hoàn thành |
| CW17 | Cư dân | Xem các khoản phải đóng và lịch sử đóng phí của hộ mình. | Nhóm đề xuất (CW-P02) – đã xác nhận | v1.0 | US-17 | Hoàn thành |
| CW18 | Cư dân | Gửi đề nghị cập nhật thông tin hộ để BQT duyệt, không tự sửa dữ liệu lõi. | Nhóm đề xuất (CW-P03) – đã xác nhận | v1.0 | US-05, US-06 | Hoàn thành |
| CW19 | Cư dân / Kế toán | Nhận thông báo thu phí, nhắc nợ và thông báo chung; chỉ thông báo quan trọng được nhấn mạnh. | RAW-002, 004, 013, 022, 036, 037 | v1.0 | US-24..27 | Hoàn thành |
| CW20 | Cư dân | Có mã QR và thông tin chuyển khoản để thanh toán. | RAW-008, 038 | v1.0 / v2.0 | US-21, US-22 | Hoàn thành một phần |
| CW21 | Kế toán | Thu hộ điện, nước, internet, gửi xe theo kỳ. | RAW-003, 053, 054 | v1.0 | US-29 | Hoàn thành |
| CW22 | Cư dân | Gửi góp ý, đánh giá, phản ánh và theo dõi việc xử lý. | RAW-007, 009, 017, 061 | v1.0 / v1.1 (sớm từ v3.0) | US-33, US-31, US-32 | Hoàn thành một phần |
| CW23 | Cơ quan chức năng | Xem, tìm kiếm, xác thực thông tin cư trú; nhận báo cáo cư trú, PCCC; dữ liệu cá nhân chỉ cung cấp khi có thẩm quyền. | RAW-046, 047, 048, 050, 055, 056 | v1.0 | US-07, US-37 | Hoàn thành |
| CW24 | Ban quản trị | Biên bản giao nhận tiền ủng hộ minh bạch. | RAW-051 | v1.0 | US-36 | Hoàn thành |

## Mong muốn thô (RAW) và cách xử lý

| RAW | Nhóm | Nội dung | Epic | US | Trạng thái | Ghi chú |
|---|---|---|---|---|---|---|
| RAW-001 | Cư dân | Tôi muốn cập nhật, chỉnh sửa thông tin cá nhân/hộ gia đình, quản lí thành viên trong hộ gia đình | EP-01 | US-05 | Đã đưa vào |  |
| RAW-002 | Cư dân | Tôi muốn nhận thông báo cho các khoản thu phí, theo dõi minh bạch các khoản thu/chi. | EP-03, EP-06 | US-17, US-24 | Đã đưa vào | Theo dõi công nợ các khoản thu (US-17) và nhận thông báo thu phí (US-24); phần theo dõi khoản chi ngoài phạm vi. |
| RAW-003 | Cư dân | Tôi muốn đăng ký/ xem thông tin về các dịch vụ của tòa nhà: gửi xe, sửa chữa,… | EP-07 | US-29, US-30 | Đã đưa vào | Gửi xe: thu theo số lượng xe ở US-29 (đã làm); đăng ký/xem phương tiện, chỗ để xe, mức phí ở US-30 (đã làm, commit 355c6ef); phí gửi xe của các xe đang gửi được tự động đưa vào kỳ thu ở US-28 (commit b638120). Sửa chữa: gửi và theo dõi yêu cầu sửa chữa ở US-31, US-32 (EP-08, đã làm). |
| RAW-004 | Cư dân | Thông báo thông tin: Tôi muốn nhận thông báo kịp thời, rõ ràng khi có các thông tin quan trọng, lịch bảo trì, cắt điện/ nước,… | EP-06 | US-26, US-27 | Đã đưa vào |  |
| RAW-005 | Cư dân | Tôi muốn xem và cập nhật thông tin cá nhân. Sửa được tên, tuổi, ngày sinh, ảnh, .... Mọi thông tin liên quan tới hộ gia đình cũng có thể được sửa đổi | EP-01, EP-02 | US-05, US-10 | Đã đưa vào |  |
| RAW-006 | Cư dân | Tôi muốn được thông báo các vấn đề liên quan tới chỗ để xe của căn hộ/nhà mình đang sở hữu. | EP-06, EP-07 | US-26, US-28, US-30 | Đã đưa vào | Thông báo về chỗ để xe gửi qua US-26 loại GENERAL/SECURITY; quản lý phương tiện, chỗ để xe ở US-28, US-30 (đã làm ở commit 355c6ef; hộ nhận thông báo khi đăng ký gửi xe được duyệt, từ chối hoặc ngừng); từ commit b638120 hộ còn nhận thông báo khi chỗ để xe được đổi, và phí gửi xe hằng tháng được tự động đưa vào kỳ thu (US-28). |
| RAW-007 | Cư dân | Tôi muốn được báo cáo sự cố đang/đã xảy ra trong chung cư để cho ban quản trị có thể xử lí. | EP-08 | US-31, US-32; US-33 | Đã đưa vào | Cư dân gửi yêu cầu sửa chữa / báo sự cố ở US-31, BQT và Kế toán xử lý ở US-32 (đã làm, commit 355c6ef); đính kèm được tối đa 5 ảnh sự cố (commit b638120). Khiếu nại chung vẫn gửi qua US-33 (loại COMPLAINT). |
| RAW-008 | Cư dân | Tôi muốn có mã QR để quét thanh toán | EP-05 | US-21 | Đã đưa vào | Cung cấp mã QR tĩnh tài khoản BQT để cư dân quét chuyển khoản; không sinh QR động theo số tiền. |
| RAW-009 | Cư dân | Tôi muốn được nêu ý kiến, đánh giá, phản hồi đối với ban quản lí/hệ thống | EP-08 | US-33 | Đã đưa vào |  |
| RAW-010 | Cư dân | Tôi muốn có thể tự cập nhật thông tin biến động nhân khẩu (tạm vắng, ...) | EP-01 | US-06 | Đã đưa vào |  |
| RAW-011 | Cư dân | Tôi muốn nhận được xác nhận giao dịch đã hoàn thành kèm biên lai điện tử để đảm bảo quyền lợi của bản thân. | EP-05 | US-22 (v2.0) | Chưa làm | Chưa có API xác nhận chuyển khoản; phiếu thu điện tử chỉ có cho tiền mặt (US-15). |
| RAW-012 | Cư dân | Tôi muốn biết được tình trạng công nợ hiện tại của hộ mà mk lm chủ, tôi có thể xác nhận thông qua thông báo hoặc kiểm tra trên cổng dịch vụ trực tuyến | EP-03 | US-17 | Đã đưa vào |  |
| RAW-013 | Cư dân | Chỉ có các thông báo quan trọng, không thông báo quá nhiều gây phiền hà | EP-06 | US-27 | Đã đưa vào | Yêu cầu phi chức năng, xem NFR-26. |
| RAW-014 | Cư dân | Tôi muốn hệ thống có chức năng cho phép tôi lọc và theo dõi xem những mục phí nào đã nộp hay chưa nộp. | EP-03 | US-17 | Đã đưa vào |  |
| RAW-015 | Ban quản trị | Tôi muốn đăng nhập bằng mật khẩu, để chỉ người được phép mới xem được thông tin cư dân. | EP-02 | US-08, US-09 | Đã đưa vào |  |
| RAW-016 | Ban quản trị | Tôi muốn tự xem và sửa thông tin của mình, để không phải nhờ người khác. | EP-02 | US-10 | Đã đưa vào |  |
| RAW-017 | Ban quản trị | Tôi muốn được nêu ý kiến, đánh giá, phản hồi đối với ban quản lí/hệ thống | EP-08 | US-33 | Đã đưa vào | Cùng nội dung với RAW-009 (phía cư dân); gộp xử lý ở US-33. |
| RAW-018 | Ban quản trị | Tôi muốn hệ thống tự tính phí dịch vụ theo diện tích căn hộ, để không phải tính tay từng hộ mỗi tháng. | EP-03 | US-13 | Đã đưa vào |  |
| RAW-019 | Ban quản trị | Tôi muốn hệ thống tự tính phí quản lý theo m², để tránh sai sót khi nhân số liệu. | EP-03 | US-13 | Đã đưa vào |  |
| RAW-020 | Ban quản trị | Tôi muốn đơn giá có thể thay đổi, vì phí dịch vụ dao động từ 2.500 đến 16.500 đồng/m² và phí quản lý có thể điều chỉnh theo từng thời điểm. | EP-03 | US-12 | Đã đưa vào | Đơn giá cấu hình được (NFR-16). |
| RAW-021 | Ban quản trị | Tôi muốn tách riêng khoản bắt buộc (dịch vụ, quản lý) và khoản đóng góp tự nguyện (quỹ người nghèo, biển đảo, từ thiện), để không nhầm lẫn khi thống kê. | EP-03 | US-12, US-18 | Đã đưa vào | Trước đây ánh xạ nhầm vào US-04. |
| RAW-022 | Ban quản trị | Tôi muốn gửi thông báo thu tiền cho từng hộ mà không phải soạn từng thư, để tiết kiệm công sức. | EP-06 | US-24 | Đã đưa vào | Trước đây ánh xạ nhầm vào US-04. |
| RAW-023 | Ban quản trị | Tôi muốn ghi nhận ngay khi một hộ đóng tiền, để số liệu luôn đúng. | EP-03 | US-15 | Đã đưa vào |  |
| RAW-024 | Ban quản trị | Tôi muốn biết hộ nào đã đóng và hộ nào còn nợ trong tháng, để nhắc đúng người. | EP-03 | US-16 | Đã đưa vào |  |
| RAW-025 | Ban quản trị | Tôi muốn ghi nhận các khoản đóng góp theo đợt, để quản lý từng đợt quyên góp riêng biệt. | EP-03 | US-18 | Đã đưa vào |  |
| RAW-026 | Ban quản trị | Tôi muốn ghi nhận rõ ai đóng, số tiền và ngày đóng, để có căn cứ đối chiếu khi cần. | EP-03 | US-15 | Đã đưa vào |  |
| RAW-027 | Ban quản trị | Tôi muốn biết chính xác mỗi hộ có những ai đang sinh sống, để không phải lục sổ hộ khẩu giấy. | EP-01 | US-01, US-02, US-38 | Đã đưa vào | Hộ gắn với căn hộ trong danh mục căn hộ (US-38). |
| RAW-028 | Ban quản trị | Tôi muốn cập nhật nhanh khi có người chuyển đến, chuyển đi, sinh, mất, tạm vắng hoặc tạm trú, để dữ liệu luôn mới. | EP-01 | US-03 | Đã đưa vào |  |
| RAW-029 | Ban quản trị | Tôi muốn lưu lại lịch sử biến động nhân khẩu, để có thể truy xuất khi cơ quan chức năng hỏi. | EP-01 | US-03 | Đã đưa vào |  |
| RAW-030 | Ban quản trị | Tôi muốn tìm nhanh một hộ hoặc một nhân khẩu theo tên, căn hộ hoặc số hộ khẩu, để trả lời cư dân ngay tại chỗ. | EP-01 | US-04 | Đã đưa vào |  |
| RAW-031 | Ban quản trị | Tôi muốn xem tổng quan tình trạng thu: đã thu bao nhiêu, còn thiếu bao nhiêu, tỷ lệ đóng, để nắm tình hình tài chính. | EP-09 | US-34 | Đã đưa vào |  |
| RAW-032 | Ban quản trị | Tôi muốn thống kê các khoản đóng góp theo đợt, để báo cáo với chính quyền và tổ dân phố. | EP-09 | US-36 | Đã đưa vào |  |
| RAW-033 | Ban quản trị | Tôi muốn cung cấp thông tin hộ và nhân khẩu cho cơ quan chức năng khi có yêu cầu, để đáp ứng nhanh và đúng quy định. | EP-01, EP-09 | US-07, US-37 | Đã đưa vào |  |
| RAW-034 | Kế toán | Mong muốn hệ thống có thể phân chia rõ các khoản thu chi như tiền dịch vụ hay các khoản đóng góp, tổ chức sự kiện cư dân | EP-03 | US-12 | Đưa vào một phần | Hệ thống hỗ trợ phân loại các danh mục thu phí, đóng góp (US-12); các khoản chi ngoài phạm vi. |
| RAW-035 | Kế toán | Muốn tạo danh sách các khoản cần thu theo từng tháng cho toàn bộ hộ dân | EP-03 | US-14 | Đã đưa vào |  |
| RAW-036 | Kế toán | Muốn ứng dụng có khả năng tự gửi thông báo số tiền cần đóng cho từng hộ và xuất hóa đơn số mà không phải in và phát giấy thủ công | EP-06 | US-24 | Đưa vào một phần | Hỗ trợ gửi thông báo số tiền cần đóng (US-24); phần hóa đơn điện tử loại bỏ khỏi phạm vi. |
| RAW-037 | Kế toán | Hệ thống có thể chỉ ra các cư dân chưa đóng tiền bắt buộc trong đợt thu và nhắc để hối hộ đó đóng | EP-03, EP-06 | US-16, US-25 | Đã đưa vào |  |
| RAW-038 | Kế toán | Tôi muốn việc thanh toán được thực hiện trực tuyến | EP-05 | US-21, US-22 | Đưa vào một phần | Hỗ trợ chuyển khoản qua QR tĩnh và BQT đối soát, xác nhận nộp phí thủ công; chưa kết nối cổng thanh toán tự động. |
| RAW-039 | Kế toán | Tôi muốn lấy dữ liệu từ hệ thống và tự động tính | EP-03, EP-09 | US-13, US-35 | Đã đưa vào |  |
| RAW-040 | Kế toán | tôi muốn lập báo cáo thu chi với ban quản trị dễ dàng, | EP-09 | US-34, US-35 | Đã đưa vào |  |
| RAW-041 | Kế toán | Tự tính tiền thuế, có thể xuất chi tiết các khoản kê khai | — | — | Won't – trao đổi lại với bên liên quan | Nghiệp vụ tính và kê khai thuế không thuộc phạm vi phần mềm quản lý thu phí chung cư v1.0. |
| RAW-042 | Kế toán | Tôi muốn tạo khoản thu/chi mới, bắt buộc/tự nguyện, đặt đơn giá và hạn nộp | EP-03 | US-12 | Đã đưa vào | Tạo danh mục khoản thu mới (US-12); chức năng tạo khoản chi loại bỏ do ngoài phạm vi. |
| RAW-043 | Kế toán | Muốn tự động tính phí theo diện tích căn hộ | EP-03 | US-13 | Đã đưa vào |  |
| RAW-044 | Kế toán | Tôi muốn mỗi khi ghi nhận 1 khoản thu của 1 hộ gia đình thì cần ghi lại chi tiết ngày tháng, số tiền thu, còn thiếu bao nhiêu | EP-03 | US-15 | Đã đưa vào |  |
| RAW-045 | Các bên liên quan | Thuế: Xem được danh sách các loại phí thu. | — | — | Won't – trao đổi lại với bên liên quan | Cơ quan thuế không thuộc các đối tượng người dùng của hệ thống. |
| RAW-046 | Các bên liên quan | Cơ quan chức năng: Xem/ tìm kiếm và xác thực thông tin của từng hộ dân | EP-01 | US-07 | Đã đưa vào |  |
| RAW-047 | Các bên liên quan | Tôi muốn xem được danh sách người đang cư trú, thông tin cư trú và tình trạng cư trú | EP-01, EP-09 | US-07, US-37 | Đã đưa vào |  |
| RAW-048 | Các bên liên quan | Quản lý cư trú và nhân khẩu: Thực hiện rà soát nhân khẩu, kiểm soát việc đăng ký thường trú, tạm trú, tạm vắng và quản lý người nước ngoài thuê căn hộ. | EP-01, EP-09 | US-03, US-37 | Đưa vào một phần | Xử lý ở mức tình trạng cư trú; chưa có nghiệp vụ riêng cho người nước ngoài thuê căn hộ. |
| RAW-049 | Các bên liên quan | Tôi muốn sản phẩm có khả năng tổng hợp thu chi theo từng tháng từng năm, tự động tính toán doanh thu và tiền thuế phải đóng cho nhà nước (cục thuế). | EP-09 | US-34 | Đưa vào một phần | Tổng hợp tình hình thu phí và công nợ theo thời gian (US-34); phần phục vụ tính thuế ngoài phạm vi. |
| RAW-050 | Các bên liên quan | Tôi muốn có khả năng truy cập và kiểm soát sâu vào danh sách người dùng trong trường hợp có vấn đề pháp lý cần giải quyết (công an). | EP-01, EP-02 | US-07, US-09 | Đưa vào một phần | Sửa “US-11” (không tồn tại) thành US-09. Chỉ xem, tìm kiếm, xác thực; không truy cập sâu (mâu thuẫn RAW-056). |
| RAW-051 | Các bên liên quan | Muốn nhận báo cáo tổng hợp và biên bản giao nhận tiền ủng hộ các quỹ đóng góp minh bạch | EP-09 | US-36 | Đã đưa vào |  |
| RAW-052 | Các bên liên quan | Cơ quan thuế: thống báo các khoản thu thuế tới từng hộ dân (có thể là các khoản thuế liên quan đến các hoạt động phát sinh trong mỗi khu dân cư) | — | — | Won't – trao đổi lại với bên liên quan | Thông báo thu thuế không thuộc phạm vi phần mềm chung cư v1.0. |
| RAW-053 | Các bên liên quan | Công ty điện lực: thông báo về các khoản thu mỗi tháng, lịch cắt điện. | EP-06, EP-07 | US-26, US-29 | Đưa vào một phần | Công ty điện lực không phải người dùng; Ban quản trị nhập thông tin thu, lịch cắt điện rồi thông báo. |
| RAW-054 | Các bên liên quan | Công ty nước: thông báo thu phí nước mỗi hộ dân cư. | EP-06, EP-07 | US-26, US-29 | Đưa vào một phần | Công ty nước không phải người dùng; Ban quản trị nhập thông tin thu phí nước rồi thông báo. |
| RAW-055 | Các bên liên quan | PCCC: quản lý danh sách số lượng ngừoi trong 1 khu dân cư, tình trạng, công tác PCCC. | EP-09 | US-37 | Đưa vào một phần | PCCC không phải người dùng; chỉ cung cấp số liệu dân cư qua báo cáo cư trú. |
| RAW-056 | Các bên liên quan | Tôi muốn thông tin của cư dân phải được bảo mật hoàn toàn, chỉ được cung cấp cho các cơ quan chức năng thuộc thẩm quyền nhà nước | EP-01, EP-02 | US-07, US-09, US-37 | Đã đưa vào | Sửa “US-11” (không tồn tại). Xử lý qua phân quyền, detailLevel SUMMARY/PERSONAL và report_access_log. |
| RAW-057 | Cư dân | Tích hợp kênh hỏi đáp | — | — | Won't – trao đổi lại với bên liên quan | Cần kênh chat/hỏi đáp riêng, ngoài phạm vi phần mềm thu phí. |
| RAW-058 | Cư dân | Tôi muốn được nêu ý kiến, đánh giá, phản hồi đối với ban quản lí/hệ thống | EP-08 | US-33 | Đã đưa vào | Trùng nội dung RAW-009; gộp xử lý ở US-33. |
| RAW-059 | Cư dân | Tôi cần có thể xem lại các camera hành lang trong trường hợp có mất mát tài sản | — | — | Won't – trao đổi lại với bên liên quan | Cần tích hợp hệ thống camera, ngoài phạm vi. |
| RAW-060 | Cư dân | Tôi muốn có thể báo trước cho ban quản trị, bảo vệ khi có khách tới chơi | — | — | Won't – trao đổi lại với bên liên quan | Thuộc nghiệp vụ an ninh, ngoài phạm vi thu phí. |
| RAW-061 | Cư dân | Tôi muốn được phép xem tiến độ báo cáo sự cố cũng như ai chịu trách nhiệm cho vấn đề đó. | EP-08 | US-31, US-32; một phần US-33 | Đưa vào một phần | Tiến độ và lịch sử xử lý (người cập nhật, thời điểm từng lần đổi trạng thái) xem được ở US-31, US-32 (đã làm, commit 355c6ef; từ commit b638120 mọi tài khoản cư dân cùng hộ đều xem được); chưa có trường phân công riêng người chịu trách nhiệm. Theo dõi trạng thái xử lý góp ý đã có ở US-33. |
| RAW-062 | Cư dân | Tôi muốn đăng ký mượn các dụng cụ dùng chung của Ban quản lý (như xe đẩy hàng, thang chữ A, búa, máy khoan...) theo khung giờ, để tiện sửa chữa hoặc chuyển đồ lặt vặt trong nhà mà không cần phải tự bỏ tiền mua sắm. | — | — | Won't – trao đổi lại với bên liên quan | Cần quản lý tài sản/dụng cụ dùng chung, ngoài phạm vi. |
| RAW-063 | Cư dân | Nếu quên đóng tiền sẽ nhắc liên tục đến khi đóng tiền | EP-06 | US-25 | Đưa vào một phần | Nhắc nợ thủ công theo đợt đã có; nhắc lặp tự động chưa làm. |
| RAW-064 | Cư dân | Có chức năng thanh toán phí bằng QR hoặc liên kết ví điện tử để thiết lập thanh toán tự động hàng tháng. | — | — | Won't – trao đổi lại với bên liên quan | QR đã có ở US-21; liên kết ví điện tử và trừ tiền tự động hằng tháng chưa làm. |
| RAW-065 | Ban quản trị | Tôi muốn có thể đăng nhập bằng VNEID để có thể dễ dàng định danh được các cư dân, từ đó dễ dàng đồng bộ | — | — | Won't – trao đổi lại với bên liên quan | Cần tích hợp dịch vụ định danh điện tử bên ngoài. |
| RAW-066 | Ban quản trị | Tôi muốn các cư dân có thể được add chung vào 1 group để không bị miss thông tin từ ban quản trị | — | — | Won't – trao đổi lại với bên liên quan | Cần tích hợp nền tảng nhắn tin ngoài; thông báo trong hệ thống đã có ở EP-06. |
| RAW-067 | Kế toán | Khi cần các vấn đề pháp lý, cần có mục để truy cập dễ dàng | — | — | Won't – trao đổi lại với bên liên quan | Mâu thuẫn với yêu cầu bảo mật RAW-056; xem cách xử lý ở RAW-050. |
| RAW-068 | Kế toán | Tự động đối chiếu số liệu | — | US-22 (v2.0) | Won't (v1.0) | US-22 chưa làm, nên đối chiếu thủ công cũng chưa có. |
| RAW-069 | Các bên liên quan | Xây dựng cơ chế liên lạc, lập các nhóm trao đổi thông tin (như Zalo, Facebook) giữa công an, bảo vệ và cư dân để xử lý nhanh các sự cố. | — | — | Won't – trao đổi lại với bên liên quan | Cần tích hợp nền tảng bên ngoài. |
| RAW-070 | Các bên liên quan | Tôi muốn sản phẩm có khả năng kiểm tra các hành động liên quan đến vấn đề pháp lý, tự động đánh cờ / ngăn chặn truy cập trong trường hợp phạm phải các điều luật của nhà nước (công an). | — | — | Won't – trao đổi lại với bên liên quan | Ngoài phạm vi; mâu thuẫn với RAW-056. |
| RAW-071 | Các bên liên quan | Tôi muốn có khả năng kiểm soát doanh thu và kiểm soát lợi nhuận dựa trên lợi ích của tôi (nhà đầu tư). | — | — | Won't – trao đổi lại với bên liên quan | Ngoài phạm vi quản lý thu phí cho cư dân. |
| RAW-072 | Các bên liên quan | UBND: lịch sử phản ánh, khiếu nại của cư dân | EP-08 | US-33 | Đưa vào một phần | Lịch sử góp ý/khiếu nại lưu ở bảng feedback; chưa có báo cáo riêng cho UBND. |
