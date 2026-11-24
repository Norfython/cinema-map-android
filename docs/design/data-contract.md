# T8 — Hợp đồng dữ liệu

Các giá trị này là dữ liệu mock sẽ triển khai, đồng bộ với Figma final. Chưa có `MockCinemaData.kt` trong app.

## Ghế và giá

| Phân khu | Hàng / mã ID | Đối tượng | Chỗ ngồi | Giá một đối tượng |
|---|---|---:|---:|---:|
| Thường | A–D; A01–D18 | 72 | 72 | 80.000đ |
| VIP | E–I; E01–I18 | 90 | 90 | 120.000đ |
| Đôi | J–K; J01–K09 | 18 | 36 | 160.000đ/cặp |
| Tổng | 11 hàng, A–K | **180** | **198** | Theo loại |

ID là chuỗi ổn định, số có hai chữ số. Ghế đôi có một ID, một vùng hit-test và một giá cho cả cặp. Phân biệt số đối tượng đang chọn với số chỗ: chọn J07 nghĩa là 1 ghế đôi / 2 chỗ / 160.000đ.

Một hàng đơn/VIP chia ba khối, mỗi khối 6 ghế; hàng đôi có 3 cặp mỗi khối. Geometry world: ghế đơn rộng 32, khe 8; ghế đôi rộng 72. Mỗi khối rộng `6×32 + 5×8 = 3×72 + 2×8 = 232`.

World rộng 808, lề hai bên 24, lối đi rộng 32. Ba khối X: [24,256], [288,520], [552,784]. Không đặt ghế vào hai lối đi [256,288], [520,552]. Nhãn phân khu có khoảng dọc riêng.

[seat-reference.json](seat-reference.json) lưu bounds của 180 ghế **theo tọa độ Canvas Figma tại P02**, sau fit; không phải tọa độ world 808. Dùng để đối chiếu tỷ lệ và phân khu, không trộn trực tiếp với world units. Giá trị component thể hiện trạng thái hiển thị của P02, gồm G14/G15 đang chọn; trạng thái gốc của hai ghế này vẫn là AVAILABLE.

## Trạng thái gốc cố định

| Trạng thái | ID |
|---|---|
| LOCKED | A01–A06; F01–F06 |
| BOOKED | B01–B12; G01–G12; J01–J06; K01–K06 |
| AVAILABLE | Tất cả ID còn lại |

| Loại | Trống | Đã đặt | Khóa | Tổng |
|---|---:|---:|---:|---:|
| Thường | 54 | 12 | 6 | 72 |
| VIP | 72 | 12 | 6 | 90 |
| Đôi | 6 | 12 | 0 | 18 |
| Tổng | **132** | **36** | **12** | **180** |

Trạng thái đang chọn là lớp hiển thị suy ra từ `selectedIds`, không ghi đè trạng thái gốc. Dữ liệu sinh lại phải giống nhau; không random trong onDraw hoặc khi xoay.

## Bộ lọc

Loại ghế và trạng thái gốc kết hợp bằng AND. Trạng thái menu gồm Tất cả / Trống / Đã đặt / Bị khóa. Số kết quả đếm **đối tượng**, không đếm số chỗ, không trừ ghế đang chọn khỏi trạng thái AVAILABLE.

| Loại | Trạng thái | Kết quả |
|---|---|---:|
| Tất cả | Tất cả | 180 |
| Thường | Tất cả | 72 |
| VIP | Tất cả | 90 |
| Đôi | Tất cả | 18 |
| Đôi | Trống | 6 |
| Đôi | Đã đặt | 12 |
| Đôi | Bị khóa | **0** |
| Tất cả | Trống / Đã đặt / Bị khóa | 132 / 36 / 12 |

Ca 0 kết quả xuất phát từ dữ liệu, không hard-code riêng trong hàm lọc.

## Vùng trung tâm

Vùng địa lý cố định: E07–E12, F07–F12, G07–G12 và H07–H12, tổng 24 ID. Tính box từ union bounds của đúng các ID này, không chọn theo pixel màn hình. Đường khung và nhãn là trang trí dẫn hướng, không phải đối tượng Seat bổ sung; số ghế vẫn là 180.

Vùng không thay đổi loại, giá, baseStatus, bộ lọc hoặc selectedIds. Ghế đã đặt trong vùng vẫn không chọn được. Khi lọc rỗng, khung vẫn là ngữ cảnh của sơ đồ, không tạo kết quả lọc giả.

## State và fixture tham chiếu

State dùng một nguồn: danh sách ghế, `selectedIds: Set<String>`, bộ lọc, `focusedSeatId`, trạng thái Sheet. Tính số ghế, số chỗ và tổng tiền từ ID; tiền dùng số nguyên VND.

| Frame | Lựa chọn | Tổng |
|---|---|---:|
| P00 | Rỗng | 0đ |
| P01 | G14 | 120.000đ |
| P02 / P03 | G14, G15 | 240.000đ |
| P11 / Support Many collapsed | G14, G15, H01–H10 | 1.440.000đ |

Lọc Đôi khi đang chọn G14/G15: 18 kết quả, vẫn có 2 ghế trong Sheet và 240.000đ; hiện thông báo 2 lựa chọn ngoài bộ lọc. Xóa bộ lọc đưa số kết quả về 180, không xóa lựa chọn.

Định dạng tiền: dấu chấm phân nhóm và hậu tố đ, ví dụ 1.440.000đ. Luôn hiển thị 0đ khi rỗng, không dùng giá trị tổng cũ.
