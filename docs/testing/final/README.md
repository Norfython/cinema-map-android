# Kiểm chứng cuối — 27/11/2026

Báo cáo kiểm chứng ứng dụng Android tại commit [`dbf3a2d`](https://github.com/Norfython/cinema-map-android/commit/dbf3a2d84f747e3dbfecdacd89fe18fce665e2e9). Manifest SHA256 của các tệp đầu vào và kết quả được lưu trong [verification-summary.json](verification-summary.json).

## Môi trường

Linux x86_64, Intel i5-10210U (4 nhân/8 luồng), RAM khoảng 16 GB. Android SDK Platform 37.0, Gradle 9.6.0, AGP 9.4.1, Java launcher 21 / daemon Temurin 25. Emulator Android 15/API35 x86_64, KVM, 2 lõi và 2.560 MB RAM; đồ họa SwiftShader. Không cần cài Android Studio trên Linux.

| Cấu hình | Mục đích | Kết quả |
|---|---|---|
| 1080×2400, 420dpi, font 1.0 | Điện thoại cao, bố cục dọc/ngang và quay demo | 9/9 Android tests đạt |
| 1080×1920, 540dpi, font 1.3 | Rộng 320dp/chữ 130%, cả dọc/ngang | 9/9 Android tests đạt |
| 1080×1920, 420dpi, font 1.0 | Kiểm tra baseline và tái hiện Canvas quá thấp | Baseline 8/8 đạt nhưng regression mới phát hiện lỗi |

Lượt kiểm tra trước commit cũng đã chạy `testDebugUnitTest lintDebug assembleDebug assembleDebugAndroidTest` và `connectedDebugAndroidTest` thành công; 9 Android tests đạt trên emulator Android 15.

## Lệnh và kết quả

```bash
bash gradlew --max-workers=1 testDebugUnitTest lintDebug assembleDebug assembleDebugAndroidTest
adb install -r app/build/outputs/apk/debug/app-debug.apk
adb install -r app/build/outputs/apk/androidTest/debug/app-debug-androidTest.apk
adb shell am instrument -w -r com.norf.cinemamap.test/androidx.test.runner.AndroidJUnitRunner
```

- Unit tests: **18 đạt, 0 fail/error/skipped**.
- Android tests: **9 đạt ở từng cấu hình** trong hai dòng đầu bảng. Bao gồm state/recreate/ba lần xoay, lọc rỗng, menu/nhãn, gesture transitions, giá/danh sách/cuộn/xóa/focus và vùng Canvas thực tế.
- Lint: **0 lỗi / 26 cảnh báo**. Các nhóm: 12 `InconsistentLayout` (ID theo từng layout dọc/ngang, truy cập theo cây View tương ứng), 5 `GradleDependency`, 4 `UseKtx`, 2 `AndroidGradlePluginVersion`, 2 `IconXmlAndPng`, 1 `NestedWeights`. Không tắt toàn bộ lint hoặc nâng dependencies hàng loạt để xóa cảnh báo.
- Build APK và AndroidTest APK: **BUILD SUCCESSFUL**. Một cảnh báo Kotlin về `Bundle.getParcelable` deprecated còn được ghi nhận.
- Log `AndroidRuntime:E` đã xóa trước và thu lại sau hai lượt test cuối: không có crash mới của app trong phạm vi hai lượt đó.

## Lỗi đã tái hiện và sửa

1. **Canvas bị ép về 5px** khi lọc không kết quả và mở vé trên màn hình thấp. Test cũ chỉ đo khoảng cách đầu Canvas tới Sheet nên có thể báo đạt dù chiều cao Canvas gần 0. `MapVisibilityTest` mới đo `min(map.height, sheetTop-mapTop)`, xác nhận vé thực sự mở và yêu cầu còn ít nhất 48dp. Bố cục portrait gọn thu thông tin phụ, gom Chú thích/Toàn cảnh, rút thông báo lọc và giữ phần tóm tắt một dòng.
2. **Landscape 320dp/font 130 thiếu khoảng 3dp** vùng tương tác. Thu header ngắn 56→48dp và tiêu đề23→20sp; toàn bộ 9 tests sau sửa đạt ở cấu hình này.
3. **Race khi xoay và thay Activity**: callback insets đã post của View cũ đọc orientation từ Resources mới, tìm `landscapeHeader` trên cây portrait và crash. Activity hiện nhận diện hướng từ View đã inflate, bỏ qua cấu hình Sheet khi Activity đã kết thúc/bị hủy. Chạy lại cả hai ma trận sau sửa đều đạt.
4. **Kiểm tra “visible” chưa tính sibling occlusion**: review độc lập phát hiện `getGlobalVisibleRect` không biết nút bị Sheet che. Test nay đo Canvas lúc mở vé và đo control sau khi thu vé, đồng thời kiểm tra đáy control không nằm sau Sheet. Việc vé mở phủ các control phía dưới là hành vi hiện có; thu vé để truy cập lại.

Kiểm tra tiến trình nền: chọn G14/G15, VIP và mở vé; Home → `am kill --user 0` → PID thực sự mất → mở lại từ launcher với PID mới. UI hierarchy mới xác nhận G14/G15, VIP, vé mở và 240.000đ vẫn đúng. [Ảnh khôi phục](portrait-process-restored.png).

## Source sạch và minh chứng

Đã export 183 tệp vào thư mục nguồn mới, không mang `.gradle`, `build`, SDK hoặc cấu hình máy; `testDebugUnitTest lintDebug assembleDebug` thành công với 52 tasks được thực thi. 86 build inputs khớp hash giữa source hiện tại và snapshot. APK nguồn sạch đã được cài và mở trên emulator, thấy Canvas và tổng tiền: [ảnh khởi chạy](clean-source-launch.png). Toàn bộ nội dung entry trong hai APK khớp nhau; hash container APK có thể khác do metadata đóng gói/ký. Chi tiết tại [verification-summary.json](verification-summary.json). Snapshot nguồn sạch dùng trong lượt kiểm chứng có cùng 86 tệp đầu vào build với commit mã nguồn nêu trên. Tài liệu và video được bổ sung trong commit hồ sơ kế tiếp.

Ảnh được tạo trực tiếp bằng screenshot API/ADB trên cùng APK dùng quay demo:

| Ảnh | Nội dung |
|---|---|
| [portrait-empty.png](portrait-empty.png) | Góc nhìn mặc định, chưa chọn |
| [portrait-two-selected.png](portrait-two-selected.png) | G14/G15 và 240.000đ |
| [portrait-expanded.png](portrait-expanded.png) | 12 ghế, vé mở và 1.440.000đ |
| [portrait-no-results.png](portrait-no-results.png) | Lọc rỗng, giữ lựa chọn |
| [legend.png](legend.png) | Loại/giá/trạng thái |
| [landscape-restored.png](landscape-restored.png) | Xoay ngang, giữ hai ghế/VIP/vé mở |
| [portrait-restored.png](portrait-restored.png) | Trở lại dọc, state không mất |
| [compact-320-font130.png](compact-320-font130.png) | Chữ lớn, lọc rỗng và vé mở trên màn hình hẹp |

[Video](../../demo/cinema-map-demo.mp4) và [kịch bản](../../demo-script.md) bổ sung minh chứng Pan/Pinch/Reset/tap sau biến đổi.

## Kiểm tra file video

MP4 dài **204 giây (3:24)**, 1920×1080/30fps, H.264/AAC, khoảng **10,9 MB**, 9 chapter. Đã giải mã toàn bộ bằng FFmpeg, log lỗi rỗng; rà khung hình các chương, đoạn ngang và các cảnh zoom/chọn/lọc. Âm lượng đo được khoảng −16,89 LUFS, true peak −3,83 dBTP. Luồng quay cuối assert zoom >2× fit trước khi pan và chọn ghế sau zoom >1,25× fit. Không dùng bản ghi System UI ANR.

Sinh viên vẫn cần xem/nghe toàn bộ bản cuối trước khi duyệt nộp.

## Giới hạn

Một lượt quay lại ngay sau cold boot gặp hộp ANR của **System UI emulator**, làm input injection không còn hướng tới cửa sổ app. Đoạn quay đó bị loại và log giữ local; sau khi đóng hộp thông báo và hệ thống ổn định, quay lại có assertion mức zoom thực tế. Không quy lỗi môi trường này thành lỗi ứng dụng hoặc tính lượt đó là Pass.

Sinh viên đã xác nhận chạy thử ứng dụng trên điện thoại và hiệu chỉnh nhật ký AI. Các kết quả kiểm thử tự động trong báo cáo được thực hiện trên emulator; chưa kiểm thử toàn bộ API 26–37 hoặc đo FPS/độ trễ trên điện thoại. Canvas chưa có virtual accessibility node cho từng ghế nên TalkBack chưa hoàn chỉnh. Quyền đọc repository và video cần được bảo đảm cho tài khoản giảng viên. Báo cáo cũ trong các thư mục khác mô tả từng giai đoạn; kết quả cuối này thay thế hạn chế màn hình 320dp đã được sửa trong phạm vi cấu hình đã chạy.
