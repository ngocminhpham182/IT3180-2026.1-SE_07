# Script dựng dữ liệu mẫu và chụp màn hình Sprint 2

Các script này đã dùng để tạo dữ liệu và chụp ảnh trong `../screens/` và `../proposed/`. Chúng chỉ chạy với môi trường demo cục bộ, không dùng cho dữ liệu thật.

## Chuẩn bị

1. Chạy backend (cổng 8080) và frontend Vite (cổng 5173) cục bộ.
2. Khôi phục `backend/bluemoon.backup` (23 hộ, 64 nhân khẩu, 12 tài khoản).
3. Tạo 5 danh mục khoản thu cho thu hộ: điện, nước, gửi xe máy, gửi ô tô, internet. Trong lần chạy gốc, các danh mục này có id 9–13.
4. Đặt biến môi trường:

| Biến | Bắt buộc | Mặc định | Ý nghĩa |
|---|---|---|---|
| `DEMO_PASSWORD` | Có | — | Mật khẩu tài khoản demo, giống `DEMO_PASSWORD` trong `.env` |
| `BLUEMOON_API_URL` | Không | `http://127.0.0.1:8080` | Địa chỉ backend |
| `BLUEMOON_WEB_URL` | Không | `http://127.0.0.1:5173` | Địa chỉ frontend (cho `cap.js`) |
| `SEED_DIR` | Không | `tools/.seed` | Nơi các script ghi id kỳ thu và đợt vận động cho nhau |
| `BM_UTILITY_CATEGORY_IDS` | Không | `{"ELECTRICITY":9,"WATER":10,"PARKING_MOTORBIKE":11,"PARKING_CAR":12,"INTERNET":13}` | Id danh mục ở bước 3 |
| `BM_INACTIVE_FEE_CATEGORY_ID` | Không | `5` | Danh mục mà `s3.py` tắt |
| `BM_EXISTING_PERIOD_ID` | Không | `1` | Kỳ thu 11/2026 có sẵn trong bản backup |

Cần Python 3 với gói `qrcode` (dùng trong `s2.py`) và Node có gói `playwright` (dùng trong `cap.js`).

## Thứ tự chạy

| Script | Việc làm |
|---|---|
| `s2.py` | Cấu hình đơn giá thu hộ (điện bậc thang, nước, xe, internet) và tài khoản ngân hàng kèm mã QR |
| `s3.py` | Tạo kỳ thu 10/2026 và 12/2026, nhập thu hộ cho 3 kỳ, lập phải thu; ghi id 3 kỳ vào `SEED_DIR/periods` |
| `s4.py` | Nối chỉ số điện, nước giữa các kỳ cho liên tục |
| `s5.py` | Thu tiền mặt theo tỉ lệ khác nhau cho từng kỳ (lấy `expectedVersion` qua `GET /households/{id}/debt-details`) |
| `s7.py` | Tạo 3 đợt vận động, ghi nhận đóng góp, đóng đợt đầu; ghi id vào `SEED_DIR/camps` |
| `s9.py` | Tạo 8 góp ý của cư dân và phản hồi của BQT |
| `cap.js` | Chụp màn theo `plan.json`: `node cap.js [thư_mục_ra] [deviceScaleFactor] [vai_trò]`. Đặt `FIXCSS=../proposed/sprint2-ui-fixes.css` để chụp bản đề xuất |

Ghi chú:

- Bộ bàn giao không có `s1.py` và `s6.py`. Bước 3 ở trên thay cho phần tạo danh mục thu hộ. Trước đây `s5.py` đọc `versions.txt` do một bước ngoài bộ này tạo ra; nay `s5.py` tự lấy version qua API.
- Đã bỏ `s8.py` vì nó ghi nhận lại đúng các khoản đóng góp của đợt đầu mà `s7.py` đã ghi, chạy cả hai sẽ bị trùng.
- Các script không kiểm tra dữ liệu đã có. Chạy lại trên cùng cơ sở dữ liệu sẽ tạo trùng; hãy khôi phục backup trước mỗi lần chạy.
