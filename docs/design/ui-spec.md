# T8 — Thông số giao diện

Nguồn: page final ngày 24/11/2026; [snapshot](figma-snapshot.json) lưu số đo layer và kiểu chữ thực tế. [Chỉ mục ảnh](screen-index.md) bao phủ từng trạng thái. Các yêu cầu dưới đây giữ hướng T8 đã được chọn.

## Phong cách

Nền ivory, chữ tối và màu burgundy. Tinos dùng cho tên phim và mã ghế nổi bật; Roboto dùng cho thao tác, chú thích, thông tin và tiền. Không thêm thẻ riêng bao vùng sơ đồ hoặc đặt một thẻ vé nhỏ bên trong Sheet.

| Vai trò | Màu |
|---|---|
| Canvas / nền app | `#F5EFE7` |
| Giấy / Sheet | `#FFFAF1` |
| Chữ chính / phụ | `#2B2630` / `#51464C` |
| Nhấn / ghế đang chọn | `#B63A42` / `#BD353C` |
| Burgundy / thao tác | `#742934` / `#982F3A` |
| Viền UI / viền ghế | `#DED2C8` / `#B7A399` |
| Ghế trống / đã đặt / khóa | `#FFFAF4` / `#D6C7BD` / `#EEE8E1` |
| Nền nhấn nhẹ | `#F6E1DD` |

Giá trị đầy đủ, ID biến và code syntax Android ở [tokens.json](tokens.json). Spacing 4/8/12/16/24, radius 6/12/20 là nền tảng; hình vé và màn hình cong dùng Path riêng.

| Text style | Font | Cỡ / line height tại frame tham chiếu |
|---|---|---|
| Film title | Tinos Regular | 27 / 29 |
| Seat code | Tinos Bold | 27 / 30 |
| Price | Roboto Bold | 31 / 36 |
| Section | Roboto SemiBold | 14 / 20 |
| Body | Roboto Medium | 12 / 18 |
| Secondary | Roboto Regular | 11 / 16 |
| Label | Roboto SemiBold | 11 / 14 |
| Control | Roboto SemiBold | 12 / 16 |
| VIP number | Roboto Bold | 14 / 16 |
| VIP selected number | Roboto Bold | 13 / 14 |

Đây là shared styles; một số layer giữ kích thước riêng của T8. Đọc số đo layer trong snapshot khi đối chiếu. Triển khai chữ bằng sp; kiểm tra font scale, độ tương phản và chữ nhỏ trên máy thật trước khi chốt.

## Bố cục dọc

Frame tham chiếu P02: **430 × 950**. Các tọa độ sau là Figma px, gồm cả vùng thanh hệ thống.

| Vùng | X / Y | Rộng × cao |
|---|---|---|
| Thanh trạng thái tham chiếu | 25 / 15 | 380 × 14 |
| Navigation | 23 / 54 | 384 × 32 |
| Film header | 23 / 100 | 384 × 99 |
| Bộ lọc | 23 / 205 | 384 × 32 |
| Cinema Canvas | 23 / 260 | 384 × 434 |
| Gợi ý tương tác | 87,5 / 708 | 255 × 13 |
| Selection Sheet gọn | 1 / 735 | 428 × 214 |
| Thanh điều hướng hệ thống tham chiếu | 160 / 936 | 112 × 4 |

Navigation và header chứa Picture House, poster 06, tên phim hai dòng, ngày 23.11, giờ 19:30 và Phòng 03. Đây là dữ liệu demo, không phải thông tin phát hành phim.

Canvas nằm trực tiếp trên nền app. Bên trong có tiêu đề/số kết quả, màn hình cong kiểu C gốc, nhãn THƯỜNG/VIP/GHẾ ĐÔI, nhãn hàng A–K, 3 khối ghế và 2 lối đi thẳng. Legend và nút Toàn cảnh ở dưới sơ đồ. Vùng Canvas là viewport có clip, không phải card trang trí.

Sheet gọn là toàn bộ phần giấy vé: góc trên mềm, khoét nửa tròn ở hai mép, filmstrip dọc mép và đường đục lỗ phía trên tổng tiền. Đường cong của góc/khoét phải tiếp tuyến mượt; nền Sheet dùng Path liền mạch. Dùng SVG tham chiếu trong [design-assets](../../design-assets/sources.md) để dựng Path/Drawable co giãn, không kéo giãn ảnh chụp.

Sheet mở rộng P03: y = 550, cao 400, khoảng **42%** chiều cao frame; Canvas còn vùng nhìn thấy. Danh sách dài P11 có viewport cao 202, clip và cuộn dọc. Giá tổng luôn ở footer, không cuộn mất cùng danh sách.

## Bố cục ngang

Frame **950 × 430**, dùng layout ngang riêng. Header và bộ lọc thu gọn; sơ đồ fit vào phần trung tâm. Legend và công cụ bố trí hai bên để dành chỗ cho ghế.

Sheet gọn bắt đầu y = 336, cao 94. Sheet mở rộng bắt đầu y = 242, cao 188, khoảng **44%** chiều cao. Danh sách nằm bên trái; tổng tiền bên phải. Các số đo layer chi tiết nằm trong phần `layout.landscape` của snapshot.

## Components và trạng thái

| Component | Biến thể / thông số |
|---|---|
| Seat | 3 loại × 4 trạng thái = 12; đơn/VIP 32 × 32 world-reference, đôi 72 × 32 |
| Filter chip | Default / Active / Focused / Disabled; mẫu thư viện 88 × 36, độ rộng chip trên màn hình theo nội dung |
| Selected seat row | Default / Focused; 366 × 54; mã, loại, giá và nút xóa |
| Icon | Up / Down / Reset / Back; vector đầu nét bo tròn |

Ghế đang chọn có nền đỏ và dấu mắt nhện; ghế đã đặt có gạch, ghế khóa có ×. Không dựa hoàn toàn vào màu. Ghế đôi là một đối tượng hình học với hai chỗ liền nhau. Thumbnail poster chỉ cạnh tên phim; biểu tượng mắt nhện dùng trong lựa chọn.

VIP đã chốt hướng C / Huy hiệu ngày 24/11: tựa lưng bo mềm, hai tay vịn mảnh, đệm thấp liền và vương miện. Component 32 × 32: tựa x=2, y=1, rộng 28, cao 28, radius trên 7/dưới 5; đệm x=1, y=25, rộng 30, cao 6, radius 3; tay vịn x=0,5 và 28,5, y=18,5, rộng 3, cao 10,5. Mọi trạng thái dùng cùng hình học. Số ghế trống 14 Bold / line 16 ở y=7; đang chọn 13 Bold / line 14 ở y=18. Vương miện có vùng riêng phía trên; mắt nhện giữ giữa huy hiệu và số khi chọn. Giữ màu trạng thái T8, huy hiệu trắng khi chọn và burgundy ở trạng thái còn lại. Phương án vạch góc cũ không dùng nữa. Hình học/variable bindings chi tiết trong seatComponentGeometry của snapshot; metadata quyết định ở vipApproval.

Ghế đôi dùng khấc ngắn ở mép trên, x=35,4, y=0, rộng 1,2, cao 2,2 trong component 72 × 32. Không vẽ đường chia xuyên qua số, dấu gạch, dấu × hoặc mắt nhện; màu trạng thái giữ nguyên.

Vòng focus đặt trong hệ tọa độ Cinema Canvas theo bounds ghế được focus, nới 2,5 mỗi phía, stroke 1,5. Không đặt vào hàng ghế đang Auto Layout để tránh bị đẩy ra cuối hàng; tâm vòng phải trùng tâm ghế. G14 và G15 có frame tham chiếu riêng.

### Khung Vùng trung tâm

Vùng tham chiếu gồm **E–H, cột 07–12**, tổng 24 ghế VIP. Khung bo góc, không tô nền, nét đứt màu accent #B63A42; khác vòng focus nét liền của một ghế. Không mang ý nghĩa giá riêng hoặc “ghế đẹp nhất”.

Tính bounds bằng union của 24 ghế trong world, thêm khoảng đệm nhỏ không lấn hàng D/I hoặc khối bên cạnh. Tại P02: box tương đối Cinema Canvas x=150,86, y=197,14, rộng 105,18, cao 67,38; stroke 0,9, dash 3/2, radius 4, opacity 1. Padding tham chiếu là 3 mỗi phía ngang và 1,2 mỗi phía dọc. Các số đo này là Figma px tại fit; không hard-code chúng làm tọa độ màn hình Android.

Nhãn “Vùng trung tâm” dùng cùng màu accent, nằm sát phía trên khung trong khoảng trống trước hàng E. Không có đường nối dọc. Font tham chiếu Roboto Medium 7,5 / line 9, opacity 1. Thu phóng cùng ghế nên khi zoom số và nhãn cùng rõ hơn.

Layer guide nằm trong nhóm sơ đồ, dùng vị trí tuyệt đối để Auto Layout không đẩy xuống cuối rạp. Nét vẽ không nhận chạm. [central-zone.json](central-zone.json) lưu bounds, style, 24 ID và kết quả kiểm tra trên 24 màn hình.

Ở bố cục dọc Sheet gọn, Legend bốn trạng thái nằm bên trái và nút **ⓘ Chú thích** hiện rõ bên phải, mở popup có loại/giá ghế. Nút tham chiếu 112 × 28; khi triển khai Android mở rộng vùng chạm tối thiểu 48dp và kiểm tra không chồng vùng tương tác khác.

Trong P06, nút Xóa bộ lọc căn giữa cả container lẫn text. Với Android dùng gravity=center cho nội dung nút. Thông báo lựa chọn ngoài bộ lọc cách đáy hàng chip 8px ở Figma; áp dụng khoảng thở tương ứng khoảng 8dp khi triển khai.

## Áp dụng lên Android

- Dùng WindowInsets thực tế. Không vẽ lại đồng hồ, pin hoặc thanh gesture từ ảnh Figma.
- Giữ thứ tự thông tin, khoảng thở và quan hệ bố cục khi đổi kích thước; không khóa app vào 430 × 950.
- Vùng chạm các control ngoài Canvas tối thiểu 48dp, có thể lớn hơn phần vẽ nhìn thấy; tránh vùng chạm chồng nhau.
- Ghế ở fit toàn cảnh có thể nhỏ. Zoom cho phép đọc mã và chạm chính xác; không phóng đại vùng hit-test đến mức lấn lối đi hoặc ghế cạnh.
- Chữ dài, tổng tiền lớn và chọn nhiều ghế không được đè nút xóa/Chi tiết. Danh sách chi tiết là nơi xem đầy đủ mã ghế.
- XML Views cho header/filter/Sheet; một Custom View/Canvas cho toàn bộ sơ đồ. Không tạo 180 View ghế.
