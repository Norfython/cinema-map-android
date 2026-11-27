# Đối chiếu yêu cầu và kiểm chứng

Ngày kiểm chứng: **27/11/2026**. Môi trường, bằng chứng lỗi trước/sau và ảnh: [báo cáo cuối](testing/final/README.md). Những mục chưa kiểm tra được nêu riêng, không được coi là Pass.

| Yêu cầu đề bài | Kiểm chứng | Kết quả |
|---|---|---|
| 150–250 đối tượng để đạt mức cao của rubric | MockCinemaDataTest, MapGeometryTest: 180 ID / 198 chỗ, ba khối/hai lối đi | Đạt |
| Một Canvas, dữ liệu tách khỏi lớp vẽ | CinemaMapView + model/data độc lập; XML không tạo View cho từng ghế | Đạt qua rà mã và chạy app |
| Ít nhất ba trạng thái rõ ràng | Trống/chọn/đã đặt/khóa, VIP/đôi khác hình; ảnh app và video | Đạt |
| Pan giới hạn | ViewportTransformTest, MotionEvent và demo kéo | Đạt trên emulator |
| Pinch đúng tâm, giới hạn min/max | ViewportTransformTest, SeatInteractionTest và hai điểm chạm thật trong demo | Đạt trên emulator |
| Hit-testing sau biến đổi và gần biên | SeatHitTesterTest, round-trip transform, cử chỉ/chạm sau zoom | Đạt |
| Không tap giả sau drag/pinch/cancel | SeatInteractionTest | Đạt |
| Chọn/bỏ chọn, phản hồi không khả dụng | ViewModel tests và demo chạm ghế đã đặt/khóa | Đạt |
| Legend đầy đủ và dễ mở | FilterRotationTest + hộp Chú thích trong demo | Đạt; thu vé nếu đang mở rộng |
| Lọc, điều kiện, xóa lọc, kết quả rỗng | FilterRestoreTest, FilterRotationTest, FilterLayoutTest; Đôi + Khóa = 0 | Đạt |
| Reset chỉ đổi góc nhìn và có animation | Transform tests, rà callback và demo khi còn chọn/lọc | Đạt |
| Sheet gọn/mở, cuộn riêng, không che hết Canvas | SheetLayoutTest, MapVisibilityTest và ảnh/video | Đạt; expanded Canvas còn ≥48dp trên cấu hình đã chạy |
| Xóa/focus đồng bộ hai chiều | SheetLayoutTest, ViewModel tests và demo thực tế | Đạt |
| Không trùng lựa chọn, đúng tiền/chỗ | CinemaViewModelTest, FilterRestoreTest và fixture G14/G15/H01–H10 | Đạt |
| Giữ state khi xoay, dọc/ngang ổn định | FilterRotationTest: recreate + ba lần đổi hướng, sheet/scroll/filter/tổng | Đạt trên cấu hình đã chạy |
| Chữ lớn / màn hình hẹp | Toàn bộ 9 Android tests tại 320dp, font scale 1.3 | Đạt sau sửa; chưa suy rộng mọi kích thước |
| Tái sử dụng tài nguyên đồ họa | Rà CinemaMapView/TicketDrawable, không tạo Paint/Path/ghế trong onDraw | Đạt qua rà mã; chưa đo FPS thiết bị vật lý |
| Unit test, lint, APK | Gradle Wrapper với Java25/SDK37; xem báo cáo | 18 unit đạt; lint 0 lỗi / 26 cảnh báo; build đạt |
| Source không phụ thuộc file/cache build cũ | Export nguồn sạch + manifest SHA256, build bằng Wrapper; xem báo cáo | Đạt: 18 unit, lint 0 lỗi, APK build từ nguồn sạch |
| Video 1–5 phút đủ các thao tác | [MP4](demo/cinema-map-demo.mp4), [kịch bản](demo-script.md) | Đạt metadata: 3:24, 1920×1080, H.264/AAC; có 9 chương và phụ đề |
| README và nhật ký AI | README mô tả code thực tế, sáu cột log, liên kết minh chứng | Đã rà soát cấu trúc và liên kết; sinh viên đã hiệu chỉnh log AI |
| Lịch sử Git có ý nghĩa | Lịch sử commit theo tiến độ, gồm các commit triển khai và hoàn thiện | Xem lịch sử Git |

## Kiểm tra trước khi nộp

Các mục kiểm tra thủ công dưới đây đã được sinh viên xác nhận hoàn thành.

- [x] Đã chạy thử ứng dụng trên điện thoại, theo xác nhận của sinh viên.
- [x] Xem toàn bộ MP4, nghe lời dẫn và kiểm tra nội dung đúng phiên bản nộp.
- [x] Sinh viên đã hiệu chỉnh nhật ký AI.
- [x] Đọc lại các thay đổi mã/tài liệu trước khi nộp.
- [x] Bảo đảm tài khoản người chấm truy cập được repository và video.

Chưa kiểm thử: toàn bộ dải API26–37, mọi kích thước/font scale, TalkBack chọn từng ghế, themed launcher icon trên Android13+, đo hiệu năng trên điện thoại. Không có thanh toán, backend hoặc đặt vé thật.
