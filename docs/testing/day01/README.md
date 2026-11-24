# Kiểm chứng ngày 1 — 24/11/2026

Phạm vi: sơ đồ tĩnh theo thiết kế có sẵn. Chưa có tương tác chọn, pan/zoom, lọc, Reset, popup hoặc Sheet nghiệp vụ.

## Kết quả

- `gradlew.bat --version`: Gradle 9.6.0; daemon Java 25 (Temurin 25.0.3); launcher Java 8. Giữ nguyên AGP 9.4.1, SDK 37, minSdk 26 và Java source/target 11.
- Baseline `assembleDebug`: thành công.
- Bản cuối `gradlew.bat testDebugUnitTest lintDebug assembleDebug`: thành công. 5 tests, không failure; lint 0 errors / 6 warnings.
- Cảnh báo: 2 gợi ý cập nhật AGP/core, 2 icon từ template, 2 gợi ý KTX Canvas. Không tắt lint hoặc tự nâng toolchain.
- Cài APK và mở Activity trên Pixel_5_API_30, Android 11 / API 30. Xem trực tiếp ảnh dọc/ngang dưới đây. Log AndroidRuntime không có crash. System UI của emulator báo ANR lúc boot; đã đóng hộp thoại rồi chụp lại. Chưa kiểm tra điện thoại thật hoặc font scale lớn.

![App dọc](portrait.png)

![App ngang](landscape.png)

## Kiến trúc và giao diện bàn giao

- `MockCinemaData.create()` sinh dữ liệu ổn định, 180 ID, 198 chỗ; 132 trống, 36 đã đặt, 12 khóa.
- Model và `MapGeometry` là Kotlin thuần. World 808 × 624; ghế và guide dùng cùng transform. Union trung tâm gồm 24 ghế E–H/07–12.
- `CinemaMapView.render(seats, selectedIds, filter, focusedSeatId)` chỉ vẽ state từ bên ngoài; khởi động với selection rỗng. Chưa nối callbacks tap.
- MainActivity inflate View Binding, áp system bars/cutout insets và cấp dữ liệu một lần. XML dùng CoordinatorLayout, chuẩn bị Sheet ở chặng sau. TicketDrawable chỉ vẽ nền vé co giãn.
- ID: `main`, `cinemaMap`, `filterBar`, `legendButton`, `resetView`, `selectionSheet`, `totalPrice`, giống nhau ở dọc/ngang.
- Fonts Tinos/Roboto và poster dùng bản local từ `design-assets/`; nguồn và giấy phép giữ tại đó.
- Không thêm lifecycle/RecyclerView/coroutines trước khi sử dụng ở ngày 2. Giữ một bộ model/geometry dùng chung.

## Sửa bố cục ngang theo phản hồi

Bỏ bố cục hai cột đã tự điều chỉnh trước đó. Header phim và bộ lọc nằm trên; sơ đồ ở giữa, Legend bên trái, Toàn cảnh bên phải; vé tóm tắt trải ngang dưới cùng với tổng tiền bên phải theo `docs/design/screens/landscape/l00-empty.png`. TicketDrawable dùng khoét hai mép ở giữa và bo đáy khi ngang. Màn hình dọc giữ nguyên bố cục.

Đã đổi message commit tài liệu thành `docs: record static map verification and device screenshots`, không chứa “day one”.

## Tự chạy và duyệt mốc 1

Mở project hiện tại trong Android Studio, chọn thiết bị và Run `app`, hoặc cài `app/build/outputs/apk/debug/app-debug.apk`. Không tạo project mới.

Kiểm tra đủ A–K, ba loại ghế, hai lối đi thẳng, khung trung tâm đúng, tiêu đề/font/insets không bị che và tổng ban đầu 0đ. Bộ lọc/nút chỉ là giao diện tĩnh. Chờ sinh viên duyệt mốc 1 trước ngày 2.
