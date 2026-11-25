# Kiểm chứng cử chỉ, lựa chọn và vé

Ngày kiểm tra: 25/11/2026. Pixel 5 emulator, Android 11/API 30. Giữ bộ dữ liệu và giao diện đã có.

![Vé thu gọn với G14/G15](two-selected.png)

![Vé mở rộng](expanded.png)

## Kết quả

`gradlew.bat testDebugUnitTest lintDebug assembleDebug connectedDebugAndroidTest` thành công: 15 unit tests, 4 Android tests, không failure. Sau rà soát giao diện, lint 0 errors / 13 warnings.

Các cảnh báo được giữ để theo dõi gồm gợi ý cập nhật dependency/toolchain, cấu trúc layout, icon từ template và KTX. FrameLayout của Sheet giữ riêng nền vé và phần nội dung có chiều cao nhìn thấy thay đổi; không bỏ parent theo gợi ý lint vì hai phần có trách nhiệm khác nhau. Không tắt lint.

Legend dọc có ID riêng để tô màu từng ký hiệu; ngang dùng các nhãn riêng nên lookup này được xử lý nullable. Lint ghi nhận khác ID giữa hai cấu hình; đây không phải lỗi thiếu View trong luồng chạy.

## Rà soát hình ảnh theo phản hồi

Asset `design-assets/icons/spider-eye-left.svg` và `spider-eye-right.svg` xác nhận mắt có nền trắng ivory, viền gần đen `#101D30`, stroke 1,2. Đã thay mắt vẽ tay bằng vector từ đúng path gốc; áp kích thước mắt VIP 14 × 11 tại y=6,25 và vương miện theo snapshot. Ghế VIP chọn dùng viền đỏ thay viền be. Bổ sung badge mắt ở summary, tay nắm Sheet, nhãn tổng tiền, dòng danh sách hai tầng với giá riêng và nền hồng khi focus; bổ sung các chi tiết header dọc và màu ký hiệu Legend còn thiếu. Các ảnh phía trên được cập nhật từ app chạy thực tế. Logic lựa chọn, giá và cử chỉ giữ nguyên.

Unit tests kiểm tra round-trip, clamp từng trục, giữ anchor khi tâm pinch di chuyển, giới hạn scale, reveal trong viewport, hit-test tâm/góc bo/tay vịn/đôi/lối đi sau transform, điều kiện chọn, tổng và xóa/focus lặp. Android tests gửi MotionEvent thật vào View để kiểm tra tap/drag/cancel/pinch 2→1; kiểm tra footer và summary không bị cắt sau chọn; danh sách 12 ghế, tổng 1.440.000đ, xóa đầu/cuối, focus cùng dòng hai lần và clear về 0đ.

## Trách nhiệm và giới hạn

- `ViewportTransform`: `screen = world × scale + offset`, phép nghịch đảo cho hit-test. Min là fit, max là 5 × fit. Trục nhỏ căn giữa; trục lớn clamp vào biên. `zoomTo` nhận thêm tâm cũ để giữ world anchor khi hai ngón cùng di chuyển.
- `SeatHitTester`: union hình bo góc tựa/đệm/tay vịn như renderer; trả một đối tượng ghế, không nhận guide hoặc khoảng trống.
- `CinemaViewModel`: nguồn lựa chọn duy nhất, state bất biến; giá cộng Long, thứ tự hàng/số ổn định; SavedStateHandle đã được nhận ở constructor, restore đầy đủ chưa triển khai.
- `CinemaMapView`: phát callback; chặn tap sau multi-touch/drag/cancel; cử chỉ mới hủy animation. Reset/focus dùng chung transform, animation 280ms. Vòng focus cục bộ tắt sau 1,8 giây; `focusRequest` tăng ở mỗi lần bấm dòng để cùng ID vẫn focus lại sau pan.
- `BottomSheetBehavior`: gọn/mở rộng, danh sách cuộn riêng và tổng cố định. Mở rộng khoảng 42% vùng nội dung dọc, 44% ngang; tối thiểu đủ cao hơn peek. Peek dọc tối đa 190dp, ngang 84dp. Có bù padding hệ thống trong offset của Behavior; chiều cao nội dung/nền vé cập nhật sau layout và khi kéo.
- Map giữ kích thước khi Sheet mở, `setObscuredBottom` giới hạn vùng nhìn thấy theo vị trí Sheet thật; không trừ lại phần đã dành cho vé gọn. Focus giữ scale, lựa chọn và điều kiện lọc.

Lựa chọn giữ qua tái tạo Activity bằng ViewModel. Chưa nghiệm thu ma trận xoay/font lớn/process death; các phần này thuộc chặng tiếp theo. Lọc UI và popup Chú thích chưa hoạt động. Emulator từng có lỗi System UI/network stack lúc boot; các test sau boot ổn định đã chạy thành công. Chưa thử pinch bằng hai ngón trên điện thoại thật.

## Tự thử

Run `app` trong project hiện tại hoặc cài `app/build/outputs/apk/debug/app-debug.apk`.

1. Kéo đến biên, pinch giữa/góc, thả từ hai ngón về một ngón: không có tap giả.
2. Chọn G14/G15 → 240.000đ; Reset giữ hai ghế. Mở Chi tiết, xóa G14 → 120.000đ; bấm G15 để focus, pan rồi bấm lại để focus lần nữa.
3. Chọn G14/G15/H01–H10 → 12 ghế / 12 chỗ / 1.440.000đ; cuộn danh sách, xóa H10 và clear.
4. Chọn J07 → một ghế đôi / hai chỗ / 160.000đ. Ghế khóa/đã đặt chỉ hiện phản hồi.

Dừng ở mốc 2 để người dùng duyệt trước khi làm bộ lọc và khôi phục.
