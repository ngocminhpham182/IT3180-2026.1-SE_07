# SE07 – Bộ tài liệu SRS & UML đã rà soát (BlueMoon)

Ngày 18/12/2026 · Đối chiếu mã nguồn nhánh `sprint_1` (commit 48cf62c). Các file gốc (trên Drive và trong `docs/UML/`, `Software_Design_Description.md`) **không bị sửa**; mọi bản mới nằm trong thư mục này. Cập nhật 19/12/2026 theo commit 355c6ef (yêu cầu sửa chữa, đăng ký gửi xe, nhật ký tra cứu cư trú). Cập nhật tiếp 19/12/2026 theo commit b638120 (tự động tính phí gửi xe, ảnh đính kèm yêu cầu sửa chữa, đổi chỗ để xe).

Đọc trước: [`00_BAO_CAO_TONG_HOP.md`](00_BAO_CAO_TONG_HOP.md) (báo cáo chi tiết đã làm gì, ở đâu).

| Thư mục | Nội dung | File chính |
|---|---|---|
| `01_Requirements/` | As-Is, Visionary, Client wishlist, User story + AC, Product backlog, NFR, nhật ký thay đổi (đã rà soát) | `SE_07_Requirements_DaRaSoat.xlsx` (11 sheet) + 7 file `.md` |
| `02_UseCase/` | Sơ đồ use case: 1 tổng quan + 6 phân hệ (45 use case) | `UC00`–`UC06` `.puml` + `.png` |
| `03_Class/` | Mô hình miền + 10 sơ đồ lớp theo phân hệ | `CL00`–`CL10` `.puml` + `.png` |
| `04_Component_Deployment/` | Sơ đồ thành phần, sơ đồ triển khai (Docker Compose) | `CP01`, `DP01` |
| `05_Activity/` | 40 activity diagram (9.1–9.39) | `ActivityDiagram_DayDu.md` + `png/` |
| `06_Sequence/` | 40 sequence diagram (10.1–10.40) | `SequenceDiagram_DayDu.md` + `png/` |
| `07_UseCase_Spec/` | Đặc tả 45 use case | `DacTa_UseCase.md`, `.docx` |
| `08_SRS/` | Tài liệu SRS hoàn chỉnh | `SRS_BlueMoon.docx`, `.md` |

Sửa sơ đồ: sửa file `.puml` rồi chạy `java -jar plantuml.jar -charset UTF-8 -tpng <file>.puml`; Mermaid sửa trực tiếp trong file `.md` (GitHub tự hiển thị) hoặc dùng `mmdc`.
