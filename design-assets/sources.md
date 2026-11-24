# T8 — Assets và nguồn

Các file ở đây phục vụ bàn giao thiết kế; chưa được đưa vào Android resources. [Manifest](asset-manifest.json) ghi node nguồn, kích thước và SHA-256.

## Poster đã chọn

- File: [spider-man-brand-new-day-06.jpg](poster/spider-man-brand-new-day-06.jpg), 509 × 755.
- Tên tham chiếu trong quá trình chọn: **ảnh 06 / IMP #2**.
- [Trang lưu trữ nguồn](https://www.impawards.com/2026/spiderman_brand_new_day_ver2.html).
- [Ảnh nguồn](https://www.impawards.com/2026/posters/spiderman_brand_new_day_ver2.jpg).
- Được sao chép nguyên từ ảnh tham khảo đã lưu trong workspace. Chưa đối chiếu riêng artwork này với Sony; không ghi đây là poster chính thức do dự án tạo hoặc ảnh có giấy phép mở.
- Khi triển khai: giữ tỷ lệ, crop theo ô poster trong header; có thể tạo bản tối ưu kích thước trong res/drawable, giữ bản nguồn này để đối chiếu.

## SVG xuất trực tiếp từ T8 final

| Nhóm | File | Sử dụng |
|---|---|---|
| Icon | [Lên](icons/chevron-up.svg), [xuống](icons/chevron-down.svg), [Reset](icons/reset.svg), [Back](icons/back.svg) | Vector nét bo tròn của T8 |
| Chú thích | [Thông tin](icons/info.svg) | Biểu tượng đi cùng nhãn Chú thích, không dùng icon đơn lẻ làm trigger khó nhận ra |
| VIP C | [Vương miện](icons/vip-c-crown.svg) | Huy hiệu hướng C đã chốt; tint trắng khi chọn, burgundy ở trạng thái khác; dải dưới huy hiệu dựng theo geometry trong snapshot |
| Mắt nhện | [Trái](icons/spider-eye-left.svg), [phải](icons/spider-eye-right.svg) | Dấu nhận diện ghế đang chọn / summary |
| Màn hình | [Màn hình cong](canvas/cinema-screen-curve.svg) | Đường cong kiểu C đã được chọn |
| Vé | [Nền](ticket/ticket-background.svg), [viền](ticket/ticket-outline.svg) | Path liền mạch của Sheet gọn |
| Mép vé | [Filmstrip trái](ticket/ticket-filmstrip-left.svg), [phải](ticket/ticket-filmstrip-right.svg), [lỗ](ticket/ticket-filmstrip-hole.svg) | Trang trí mép giấy |
| Đục lỗ | [Chấm](ticket/ticket-perforation-dot.svg) | Lặp theo đường ngang, không kéo giãn chấm |

SVG là nguồn hình học; không phải mọi file đều chuyển thẳng thành VectorDrawable mà không chỉnh. Dùng viewBox và path để chuyển đổi, kiểm tra stroke/clip/fill thực tế. Sheet mở rộng cần dựng lại Path theo kích thước mới, giữ hình dạng góc và khoét mép; không stretch toàn bộ vé gọn.

Hai mắt là hai hình riêng; ghép theo vị trí trong ảnh/snapshot. Filmstrip và chấm được lặp theo khoảng cách đều, tránh phần dư tạo khoảng ngăn cách lỗi. Dùng asset tên rõ nghĩa, không trích icon từ screenshot.

## Fonts

Đã lưu file font để tham chiếu và triển khai offline:

- [Tinos Regular](fonts/tinos/Tinos-Regular.ttf), [Tinos Bold](fonts/tinos/Tinos-Bold.ttf) từ [Google Fonts — Tinos](https://github.com/google/fonts/tree/main/ofl/tinos). [Giấy phép OFL đi kèm](fonts/tinos/OFL.txt) lấy từ [kho Tinos của tác giả](https://github.com/googlefonts/tinos/blob/main/OFL.txt).
- [Roboto Variable](fonts/roboto/Roboto-Variable.ttf) từ [Google Fonts — Roboto](https://github.com/google/fonts/tree/main/ofl/roboto), kèm [OFL](fonts/roboto/OFL.txt). File nguồn là Roboto[wdth,wght].ttf; giữ wdth=100 và dùng wght 400/500/600/700 cho Regular/Medium/SemiBold/Bold.

Các file tải ngày 24/11/2026; URL nguồn và SHA-256 nằm trong manifest. Kiểu chữ, cỡ và line-height đã lưu trong [tokens](../docs/design/tokens.json). Khi thêm vào res/font, khai báo family/weight thích hợp, giữ giấy phép và kiểm tra render tiếng Việt; chưa xác nhận font khớp tuyệt đối renderer Figma trên thiết bị.

## Phạm vi quyền sử dụng

Poster và biểu tượng theo chủ đề phim được dùng làm tài liệu bài tập. Việc ghi nguồn không đồng nghĩa cấp giấy phép sử dụng thương mại. Không coi toàn bộ thư mục này là tài sản do sinh viên tự sáng tác.
