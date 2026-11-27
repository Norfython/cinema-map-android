# PN Cinema — Sơ đồ rạp phim

Bài giữa kỳ môn **Phát triển phần mềm cho thiết bị di động**, đề tài 2: sơ đồ phòng chiếu rạp phim. Ứng dụng được viết bằng Kotlin và XML Views, sử dụng một Custom Canvas để vẽ sơ đồ và dữ liệu giả lập để xử lý lựa chọn ghế.

Repository: [Norfython/cinema-map-android](https://github.com/Norfython/cinema-map-android).

## Chức năng

- Hiển thị 180 đối tượng ghế, tương ứng 198 chỗ ngồi, với ghế thường, VIP, ghế đôi, hai lối đi và vùng trung tâm.
- Phân biệt bốn trạng thái: trống, đang chọn, đã đặt và bị khóa.
- Kéo sơ đồ có giới hạn biên; phóng to, thu nhỏ bằng hai ngón tay và chọn ghế sau khi thay đổi góc nhìn.
- Lọc kết hợp loại ghế và trạng thái; thông báo khi không có kết quả hoặc có lựa chọn nằm ngoài bộ lọc.
- Nút **Toàn cảnh** đưa sơ đồ về góc nhìn ban đầu; nút **Chú thích** giải thích loại ghế, giá và ký hiệu.
- Bottom Sheet hình vé có trạng thái thu gọn/mở rộng, tổng tiền và danh sách cuộn. Có thể xóa từng ghế, xóa toàn bộ hoặc chạm một mục để định vị ghế trên sơ đồ.
- Giữ danh sách lựa chọn, bộ lọc và trạng thái mở vé khi xoay màn hình.

Giá vé và trạng thái ghế đều là dữ liệu mẫu; ứng dụng không thực hiện thanh toán hay đặt vé thực tế.

## Video và hình ảnh

[**Xem video demo — 3 phút 24 giây**](docs/demo/cinema-map-demo.mp4) · [Phụ đề tiếng Việt](docs/demo/cinema-map-demo.vi.srt)

Video ghi lại ứng dụng chạy trên Android Emulator, có lời dẫn tổng hợp tiếng Việt và nhạc nền. Nội dung gồm Pan, Pinch-to-Zoom, chọn/bỏ chọn, bộ lọc, Bottom Sheet, Reset View và giữ trạng thái khi xoay. [Kịch bản và mốc thời gian](docs/demo-script.md).

<p>
  <img src="docs/testing/final/portrait-two-selected.png" width="280" alt="Chọn G14 và G15, tổng tiền 240.000đ">
  <img src="docs/testing/final/portrait-expanded.png" width="280" alt="Vé mở rộng với danh sách ghế đã chọn">
</p>

## Cài đặt và chạy

| Thành phần | Cấu hình |
|---|---|
| Ngôn ngữ và giao diện | Kotlin, XML Views, View Binding |
| Minimum SDK | API 26 |
| Compile / Target SDK | API 37 |
| Android Gradle Plugin | 9.4.1 |
| Gradle Wrapper | 9.6.0 |
| JVM chạy Gradle | Java 25, cấu hình trong `gradle-daemon-jvm.properties` |
| Java source / target | Java 11 |

### Android Studio

1. Clone repository và mở thư mục chứa `settings.gradle.kts` cùng thư mục `app/`.
2. Chờ Gradle Sync; cài Android SDK Platform 37.0 và các SDK Tools được yêu cầu.
3. Lần chạy đầu cần kết nối mạng để tải dependencies và JDK theo cấu hình toolchain.
4. Chọn emulator hoặc điện thoại Android từ API 26 trở lên, sau đó nhấn **Run**.

### Dòng lệnh

Trên Windows, mở PowerShell tại thư mục gốc dự án:

```powershell
.\gradlew.bat testDebugUnitTest
.\gradlew.bat lintDebug
.\gradlew.bat assembleDebug
.\gradlew.bat connectedDebugAndroidTest
```

Trên Linux, cấu hình `ANDROID_HOME` hoặc `sdk.dir` trong `local.properties`, rồi chạy:

```bash
bash gradlew testDebugUnitTest lintDebug assembleDebug
bash gradlew connectedDebugAndroidTest
```

`connectedDebugAndroidTest` cần emulator/điện thoại đã kết nối và xuất hiện trong `adb devices`. APK debug được tạo tại `app/build/outputs/apk/debug/app-debug.apk`. Đường dẫn SDK trong `local.properties` được cấu hình riêng trên từng máy và không đưa vào Git.

## Kiến trúc mã nguồn

```text
app/src/main/java/com/norf/cinemamap/
├── MainActivity.kt              # Kết nối giao diện, bộ lọc và Bottom Sheet
├── data/MockCinemaData.kt       # Dữ liệu ghế cố định
├── model/                      # Seat, SeatFilter, WorldRect và enum
├── map/
│   ├── MapGeometry.kt          # Bố cục ghế, lối đi và vùng trung tâm
│   ├── ViewportTransform.kt    # Chuyển tọa độ và giới hạn Pan/Zoom
│   ├── SeatHitTester.kt        # Kiểm tra hình học tại vị trí chạm
│   └── CinemaMapView.kt        # Vẽ Canvas và xử lý cử chỉ
└── ui/
    ├── CinemaUiState.kt        # Trạng thái và các giá trị suy ra
    ├── CinemaViewModel.kt      # StateFlow và SavedStateHandle
    ├── SelectedSeatAdapter.kt  # Danh sách ghế trên vé
    ├── FilterBarLayout.kt      # Bố trí bộ lọc theo chiều rộng
    └── TicketDrawable.kt       # Vẽ nền vé
```

Dữ liệu ghế, trạng thái lựa chọn và lớp vẽ được tách riêng. Toàn bộ sơ đồ nằm trên một Canvas; các View XML dùng cho bộ lọc, nút công cụ và Bottom Sheet. `MainActivity` quan sát `StateFlow` từ ViewModel để cập nhật các thành phần giao diện.

## Tổ chức dữ liệu

| Loại ghế | Hàng | Số đối tượng | Giá mỗi đối tượng | Số chỗ mỗi đối tượng |
|---|---|---:|---:|---:|
| Thường | A–D | 72 | 80.000đ | 1 |
| VIP | E–I | 90 | 120.000đ | 1 |
| Đôi | J–K | 18 | 160.000đ | 2 |

Mỗi đối tượng có ID, hàng, số ghế, loại, trạng thái gốc, giá và hình chữ nhật giới hạn trong hệ tọa độ sơ đồ. Một ghế đôi có một ID và được tính là hai chỗ ngồi, giá 160.000đ mỗi cặp.

`MockCinemaData` tạo dữ liệu cố định gồm 132 đối tượng trống, 36 đã đặt và 12 bị khóa. Các hàng chia thành ba khối có chiều rộng tương ứng để hai lối đi thẳng hàng giữa ghế đơn và ghế đôi. Vùng trung tâm bao 24 ghế E07–H12.

Tổ hợp **Ghế đôi + Bị khóa** có 0 kết quả, dùng để kiểm tra thông báo lọc rỗng. Ví dụ, chọn G14 và G15 cho tổng 240.000đ. [Chi tiết dữ liệu](docs/design/data-contract.md).

## Chuyển đổi tọa độ và hit-testing

Ứng dụng dùng hai hệ tọa độ: `world` để bố trí sơ đồ và `screen` để xử lý vị trí chạm trong `CinemaMapView`. Với tỷ lệ `scale` và độ dịch chuyển `offset`:

```text
screenX = worldX × scale + offsetX
screenY = worldY × scale + offsetY
worldX  = (screenX - offsetX) / scale
worldY  = (screenY - offsetY) / scale
```

Khi pinch, ứng dụng xác định điểm world dưới tâm hai ngón tay trước khi đổi tỷ lệ, rồi tính lại offset để giữ điểm đó dưới tâm cử chỉ mới:

```text
anchorWorld = screenToWorld(previousFocus)
newOffset   = currentFocus - anchorWorld × newScale
```

Tỷ lệ được giới hạn từ mức vừa khung đến 5 lần mức đó. Offset được giới hạn theo viewport; ở biên, việc giữ sơ đồ trong vùng cho phép được ưu tiên. Khi sơ đồ nhỏ hơn viewport, nó được căn giữa.

Khi chạm, vị trí screen được đổi về world trước khi `SeatHitTester` kiểm tra các phần tựa, đệm và tay vịn có góc bo của ghế. Sau đó ứng dụng kiểm tra trạng thái ghế và bộ lọc để xử lý lựa chọn. Chạm vào lối đi không chọn ghế; ghế đã đặt hoặc bị khóa hiển thị phản hồi. Drag, pinch và `ACTION_CANCEL` được phân biệt với tap để tránh chọn nhầm.

## Quản lý trạng thái

`CinemaViewModel` giữ tập ID đang chọn, bộ lọc và trạng thái mở vé. Danh sách ghế, số chỗ, tổng tiền kiểu `Long` và số lựa chọn ngoài bộ lọc được tính từ cùng trạng thái này. Vì vậy, thao tác trên Canvas hoặc xóa trên vé đều cập nhật cùng một tập lựa chọn.

Bộ lọc không xóa ghế đã chọn; nút Toàn cảnh chỉ đặt lại góc nhìn. Trạng thái gốc của ghế được giữ riêng với trạng thái đang chọn.

`SavedStateHandle` lưu lựa chọn, bộ lọc và trạng thái mở vé khi Activity được tạo lại. Vị trí cuộn được lưu qua trạng thái của LayoutManager. Khi xoay màn hình, bố cục và viewport được tính lại theo kích thước mới.

## Hiệu năng

- Tái sử dụng `Paint`, `Path`, `RectF`, Drawable và fonts trong lớp vẽ.
- Chuẩn bị dữ liệu hình học và hit tester khi nhận dữ liệu ghế, không tạo lại trong `onDraw()`.
- Dùng một Canvas cho toàn bộ sơ đồ, không tạo View riêng cho từng ghế.
- Vẽ lại khi trạng thái, cử chỉ, kích thước hoặc animation thay đổi. Animation Reset/focus kéo dài 280ms và được hủy khi có cử chỉ mới.

## Kiểm thử

| Nội dung | Kết quả |
|---|---|
| Unit tests: dữ liệu, hình học, tọa độ, hit-testing, lựa chọn và khôi phục trạng thái | 18 tests đạt |
| Android tests trên emulator Android 15 / API 35 | 9 tests đạt ở từng cấu hình bên dưới |
| Lint | 0 lỗi, 26 cảnh báo |
| Build và cài APK từ snapshot nguồn sạch | Thành công |

Các cấu hình emulator đã chạy là 1080×2400/420dpi với cỡ chữ mặc định và 1080×1920/540dpi với cỡ chữ 130% (rộng 320dp), ở cả chế độ dọc và ngang. Ứng dụng cũng đã được sinh viên chạy thử trên điện thoại.

[Báo cáo kiểm thử và ảnh ứng dụng](docs/testing/final/README.md) · [Checklist theo yêu cầu đề bài](docs/test-checklist.md).

## Giới hạn và tài liệu

- Chưa có virtual accessibility node cho từng ghế, nên thao tác chọn ghế bằng TalkBack chưa hoàn chỉnh.
- Chưa đo FPS/độ trễ trên điện thoại hoặc kiểm thử toàn bộ dải API 26–37.
- Khi vé mở rộng, một số nút phía dưới có thể bị che; thu gọn vé để dùng lại Chú thích và Toàn cảnh.

Bản thiết kế và nguồn ảnh/fonts được lưu tại [docs/design](docs/design/README.md) và [design-assets/sources.md](design-assets/sources.md). [Kế hoạch triển khai](docs/implementation-plan.md).

## Nhật ký sử dụng AI Agent

Công cụ sử dụng: **Codex, GPT-6.1-Sol** trên Linux/Windows và **Antigravity, Gemini 4 Hydrogen**. Nhật ký dưới đây ghi nhiệm vụ, nội dung hỗ trợ và phần sinh viên thực hiện, chỉnh sửa, kiểm chứng theo từng ngày.

| Công cụ, phiên bản, nền tảng | Thời gian truy cập | Tóm tắt prompt | Mục đích sử dụng | Nội dung AI tạo | Nội dung sinh viên tự thực hiện, chỉnh sửa và kiểm chứng |
|---|---|---|---|---|---|
| Codex, GPT-6.1-Sol | 23/11/2026 | Hỗ trợ phân tích đề giữa kỳ, và xác định các yêu cầu cần đáp ứng. | Tổng hợp yêu cầu, xác định mức độ ưu tiên và tiêu chí nghiệm thu | Bảng phân tích yêu cầu, gợi ý quy mô đối tượng, danh sách chức năng và hồ sơ cần chuẩn bị | Sinh viên lựa chọn đề tài sơ đồ rạp phim và xác định phạm vi bài làm. Các tiêu chí được dùng làm cơ sở lập kế hoạch. |
| Codex, GPT-6.1-Sol | 23/11/2026 | Hỗ trợ lập kế hoạch thực hiện trong bốn ngày, gồm thiết kế, lập trình, kiểm thử và tài liệu | Phân chia công việc và xây dựng tiêu chí hoàn thành cho từng giai đoạn | Bản dự thảo kế hoạch, cấu trúc thư mục, phương án quản lý dữ liệu và trạng thái, danh sách kiểm thử | Sinh viên xác định thời lượng bốn ngày, yêu cầu ưu tiên thiết lập repository trước thiết kế và đề xuất cấu trúc nhật ký AI. Kế hoạch được chỉnh theo các yêu cầu này; thời lượng và phương án UI vẫn cần đánh giá khi triển khai. |
| Antigravity, Gemini 4 Hydrogen | 23/11/2026 | Kiểm tra kế hoạch thực hiện dựa trên đề thi PDF | Đối chiếu kế hoạch với yêu cầu và thang điểm đề thi | Báo cáo rà soát: chỉ ra lệch chiều rộng hàng ghế đôi, thiếu ca lọc 0 kết quả và rủi ro `focusSeat` bị Bottom Sheet che | Sinh viên tiếp nhận góp ý, chuyển các điểm cần sửa sang vòng thiết kế dữ liệu/UI và giữ linh hoạt phần nghiệp vụ khi code. |
| Codex, GPT-6.1-Sol | 23/11/2026 | Điều chỉnh bố cục ghế đôi, chuẩn bị tổ hợp lọc không có kết quả và sửa tên cột nhật ký | Hoàn thiện thiết kế dữ liệu và trường hợp kiểm thử | Phương án tổ hợp của ghế; công thức chiều rộng khối ghế; tổ hợp Ghế đôi + Bị khóa trả về 0; schema nhật ký cập nhật | Sinh viên đề xuất yêu cầu căn thẳng hai lối đi, bổ sung ca lọc rỗng. AI kiểm tra số lượng và chiều rộng bằng script; bố cục mới ở mức thiết kế. |
| Codex, GPT-6.1-Sol | 23/11/2026 | Hỗ trợ soạn README và kế hoạch dành cho repository; chuẩn hóa nhật ký AI | Tổ chức tài liệu theo yêu cầu nộp bài | Dự thảo README.md và docs/implementation-plan.md; bảng nhật ký AI được tổng hợp. | Sinh viên tự thực hiện setup repo, tạo dự án Android và điều chỉnh lại nhật ký AI. |
| Codex, GPT-6.1-Sol | 23/11/2026 | Hỗ trợ khảo sát phương án giao diện rạp phim, so sánh các biến thể và tinh chỉnh theo phản hồi | Xác định hướng UI phù hợp với sơ đồ ghế và chủ đề phim | Các phương án Figma, biến thể màu/chữ, ảnh poster tham khảo và các lần điều chỉnh Canvas, màn hình cong, Sheet hình vé, góc bo và icon | Sinh viên so sánh các phương án, lựa chọn C/D1/T2 làm cơ sở qua từng vòng; yêu cầu bỏ card quanh Canvas, cải thiện bố cục ghế, độ nổi bật của chữ, hình vé và mũi tên. Tự điều chỉnh thêm về giao diện. |
| Codex, GPT-6.1-Sol | 24/11/2026 | Từ mẫu gốc đã hiệu chỉnh, tách thành page riêng và bổ sung đầy đủ UI/UX | Hoàn thiện bộ trạng thái và hướng dẫn tương tác trước khi lập trình | Page T8 · Final UI UX: màn hình dọc/ngang, các trạng thái lựa chọn/lọc/không kết quả, Sheet, focus, chú thích, phản hồi; components, tokens và prototype các luồng chính | Sinh viên quyết định dùng bản gốc sử dụng. AI dựng các trạng thái mở rộng; mức độ phù hợp của toàn bộ bộ bàn giao tiếp tục được sinh viên xem xét và hiệu chỉnh thêm. |
| Codex, GPT-6.1-Sol | 24/11/2026 | Chuẩn bị bộ bàn giao đầy đủ trong repo và cập nhật nhật ký AI; giữ thay đổi chưa commit để kiểm tra | Cung cấp tài liệu và assets cho bước triển khai | docs/design/: 35 ảnh xuất, chỉ mục node, đặc tả UI/hành vi/dữ liệu, tokens, snapshot và checklist; design-assets/: poster, SVG và fonts kèm nguồn; đồng bộ README và kế hoạch với giao diện | Sinh viên yêu cầu lưu đủ trạng thái thay vì chỉ ảnh đại diện, yêu cầu giải thích thay đổi và chưa commit. Bộ thay đổi được chuẩn bị để sinh viên kiểm tra. |
| Codex, GPT-6.1-Sol | 24/11/2026 | Đối chiếu và chỉnh năm vấn đề thị giác/tương tác được phát hiện khi rà soát giao diện | Cải thiện nhận diện loại ghế, độ rõ của thao tác và độ chính xác của focus trước khi triển khai | Chỉnh component VIP và khấc ghế đôi; căn giữa nút xóa lọc, thêm khoảng thở; sửa tọa độ focus G14/G15; bổ sung nút Chú thích có liên kết; xuất lại 35 ảnh và cập nhật đặc tả, snapshot, manifests | Sinh viên trực tiếp rà soát bộ ảnh, chỉ ra năm vấn đề, mô tả tình huống zoom làm mất nhãn khu và đề xuất hướng khắc phục. AI kiểm tra cấu trúc Figma, thực hiện sửa và kiểm tra số đo/liên kết; sinh viên tiếp tục xem xét bản sửa. |
| Codex, GPT-6.1-Sol | 24/11/2026 | Bổ sung bounding box để nhận diện khu ghế trung tâm | Hỗ trợ định hướng trên sơ đồ mà không che trạng thái ghế | Khung nét đứt nhẹ quanh E–H cột 07–12 trên 24 màn hình; ảnh xuất, metadata và đặc tả vẽ/hit-testing | Sinh viên đề xuất khoanh vùng trung tâm và yêu cầu bổ sung sau khi xem phương án. Sau đó kiểm tra box bao đúng 24 ghế, không bao ghế lân cận và nhãn không chồng lên ghế. |
| Antigravity, Gemini 4 Hydrogen | 24/11/2026 | Rà soát thiết kế UI/UX, đặt câu hỏi đánh giá và kiểm tra lại bản sửa | Kiểm thử thị giác độc lập trước khi lập trình Android | Nhận xét về UI tốt, bộ 11 câu hỏi đánh giá UI và kết quả kiểm tra lại bản sửa | Sinh viên đối chiếu trên ảnh Figma, hiệu chỉnh lại các chi tiết nhỏ và kiểm tra lại từng màn hình sau sửa. |
| Codex, GPT-6.1-Sol | 24/11/2026 | Hỗ trợ rà soát cấu hình dự án và thiết lập View Binding cho giao diện XML | Chuẩn bị nền tảng triển khai trên dự án đã có | Điều chỉnh cấu hình View Binding và quy tắc loại trừ tệp sinh tự động trong Git; mã liên quan tại app/build.gradle.kts | Sinh viên tự khởi tạo dự án Android, lựa chọn Kotlin/XML và tổ chức repository. Sau đó xác định cấu hình để điều chỉnh. |
| Codex, GPT-6.1-Sol | 24/11/2026 | Hỗ trợ xây dựng model, dữ liệu ghế cố định và công thức bố trí ba khối ghế | Chuyển yêu cầu dữ liệu và bố cục đã thống nhất thành mã có thể kiểm tra | Seat, SeatFilter, WorldRect, MockCinemaData và MapGeometry; các test số lượng, ID, trạng thái, giá, lối đi và vùng trung tâm | Sinh viên cung cấp dữ liệu, cách thiết kế lớp, xác định yêu cầu phân khu, đề xuất căn thẳng lối đi giữa ghế đơn và ghế đôi, bổ sung ca lọc không có kết quả và chốt phạm vi vùng trung tâm. Hiệu chỉnh thêm code. |
| Codex, GPT-6.1-Sol | 24/11/2026 | Hỗ trợ triển khai sơ đồ tĩnh và hiệu chỉnh giao diện dọc/ngang theo thiết kế đã chọn | Đưa phương án giao diện vào ứng dụng Android | CinemaMapView, TicketDrawable, bố cục XML, fonts và poster local; phần vẽ ghế, màn hình cong, nhãn và vùng trung tâm | Sinh viên xác định giao diện, điều chỉnh lại bố cục ngang được hiệu chỉnh theo phản hồi để bám thiết kế đã duyệt, thay cho phương án hai cột ban đầu mà AI triển khai. |
| Codex, GPT-6.1-Sol | 24/11/2026 | Hỗ trợ kiểm tra phần sơ đồ tĩnh và tổng hợp kết quả kiểm chứng | Đối chiếu dữ liệu, khả năng build và hình thức hiển thị trước khi bổ sung tương tác | Các unit test dữ liệu/hình học và báo cáo testDebugUnitTest, lintDebug, assembleDebug; báo cáo ghi 5 tests đạt, lint không có lỗi và có 6 cảnh báo, kèm ảnh dọc/ngang | Sinh viên yêu cầu chia công việc thành các mốc kiểm tra, rà soát phần việc đã thực hiện và phản hồi về bố cục cần điều chỉnh. Kết quả lệnh và ảnh được dùng làm minh chứng cho phạm vi sơ đồ tĩnh |
| Codex, GPT-6.1-Sol | 25/11/2026 | Hỗ trợ xây dựng phép biến đổi tọa độ, Pan/Zoom và kiểm tra vị trí chạm ghế | Giữ thao tác chính xác khi sơ đồ được kéo hoặc thu phóng | ViewportTransform, SeatHitTester và phần kết nối cử chỉ trong CinemaMapView; các test chuyển đổi hai chiều, giới hạn Pan/Zoom, tâm pinch di chuyển, hình bo góc, tay vịn và lối đi | Sinh viên xác định yêu cầu thao tác trên sơ đồ, giữ cùng hệ tọa độ cho ghế và vùng trung tâm, đồng thời yêu cầu kiểm tra lựa chọn sau Pan/Zoom, làm cơ sở đối chiếu cho phần biến đổi và hit-testing. Sau đó hiệu chỉnh thêm. |
| Codex, GPT-6.1-Sol | 25/11/2026 | Hỗ trợ quản lý lựa chọn và tính tổng tiền từ dữ liệu ghế | Tránh trùng hoặc lệch trạng thái giữa sơ đồ và phần tóm tắt | CinemaUiState, CinemaViewModel, định dạng tiền và các test chọn/bỏ chọn, ghế không khả dụng, ghế đôi, xóa và yêu cầu focus lặp; danh sách và tổng tiền suy ra từ một tập ID | Sinh viên thống nhất các quy ước, yêu cầu lựa chọn không bị xóa khi chỉ đổi góc nhìn và code xử lý thêm về phần logic. |
| Codex, GPT-6.1-Sol | 25/11/2026 | Hỗ trợ kết nối sơ đồ với Bottom Sheet, danh sách lựa chọn, xóa và định vị ghế | Hoàn thiện luồng thao tác hai chiều theo bố cục đã chọn | BottomSheetBehavior, SelectedSeatAdapter, bố cục vé gọn/mở rộng và phần kết nối trong MainActivity; tính vùng Canvas còn nhìn thấy, Reset/focus có animation và cơ chế hủy animation khi có cử chỉ mới | Sinh viên lựa chọn hình thức vé và bố cục, yêu cầu danh sách cuộn riêng, tự hiệu chỉnh để tổng tiền luôn nhìn thấy và thao tác xóa/focus không làm mất các lựa chọn khác. |
| Codex, GPT-6.1-Sol | 25/11/2026 | Hỗ trợ rà soát hình thức ghế đang chọn và các chi tiết trên vé | Giữ giao diện ứng dụng nhất quán với assets và thiết kế đã duyệt | Thay mắt vẽ tay bằng vector theo path nguồn; chỉnh viền ghế VIP đang chọn, badge summary, tay nắm Sheet, dòng danh sách, nhãn tổng tiền, trạng thái focus và màu ký hiệu Legend; cập nhật ảnh ứng dụng | Sinh viên đã lựa chọn các thành phần về hình thức, đồng thời đặt yêu cầu về cỡ chữ và độ rõ của thông tin. |
| Codex, GPT-6.1-Sol | 25/11/2026 | Hỗ trợ bổ sung kiểm tra tương tác và tổng hợp kết quả kiểm chứng | Kiểm tra cử chỉ, đồng bộ danh sách và khả năng hiển thị của Sheet | Các test ViewportTransform, SeatHitTester, CinemaViewModel, SeatInteractionTest và SheetLayoutTest; báo cáo tại docs/testing/interaction/README.md ghi 15 unit tests, 4 Android tests đạt | Sinh viên yêu cầu kiểm tra theo các luồng đã thống nhất và sử dụng báo cáo, ảnh ứng dụng cùng hướng dẫn thao tác để rà soát sản phẩm và tự rà soát thêm. |
| Codex, GPT-6.1-Sol | 26/11/2026 | Hỗ trợ lưu và khôi phục lựa chọn, bộ lọc và trạng thái mở vé | Giữ dữ liệu nghiệp vụ khi Activity được tạo lại | Phần đọc/ghi SavedStateHandle trong CinemaViewModel; kiểm tra ID không tồn tại, ghế khóa/đã đặt, ID trùng và enum không hợp lệ; bổ sung FilterRestoreTest | Sinh viên xác định yêu cầu không mất lựa chọn và điều kiện lọc khi xoay hoặc tạo lại giao diện, đồng thời giữ quy ước dữ liệu ghế đã thống nhất. Tự thực hiện điều chỉnh thêm. |
| Codex, GPT-6.1-Sol | 26/11/2026 | Hỗ trợ kết nối bộ lọc loại/trạng thái, kết quả rỗng và hộp Chú thích | Hoàn thiện thao tác lọc mà không làm lệch lựa chọn hoặc tổng tiền | Loại ghế, menu trạng thái, phép lọc AND, số kết quả, chỉ báo lựa chọn ngoài lọc, nút Xóa bộ lọc, dialog loại/giá/trạng thái và phản hồi Snackbar cho ghế không khả dụng | Sinh viên đề xuất ca lọc không có kết quả, cách thiết kế, yêu cầu giữ lựa chọn ngoài bộ lọc và làm rõ cách mở Chú thích, kiểm tra luồng mới. |
| Codex, GPT-6.1-Sol | 26/11/2026 | Hỗ trợ rà soát bố cục dọc/ngang và khả năng giữ vị trí danh sách | Tránh Sheet che sơ đồ hoặc mất ngữ cảnh khi tái tạo giao diện | Điều chỉnh insets và chiều cao Sheet, giữ ý định mở/đóng, lưu trạng thái LayoutManager và chỉ phục hồi sau khi có dữ liệu; bổ sung kiểm tra recreation, xoay và một ca khôi phục tiến trình nền | Sinh viên kiểm tra và phát hiện lỗi, đặt yêu cầu dùng được ở cả hai hướng, giữ lựa chọn và danh sách khi chuyển hướng, đồng thời giữ vùng Canvas còn thao tác được. Trực tiếp kiểm tra, rà soát thêm. |
| Codex, GPT-6.1-Sol | 26/11/2026 | Hỗ trợ sửa bố cục hàng lọc và căn menu trạng thái | Giữ nhãn trạng thái đầy đủ và tránh thông báo chiếm quá nhiều chiều cao | FilterBarLayout đo nhãn trạng thái dài nhất, chuyển thành hai hàng khi thiếu chỗ; menu căn mép phải, thông báo ngang rút gọn và giữ mô tả đầy đủ cho accessibility; bổ sung FilterLayoutTest | Sinh viên giữ yêu cầu chữ/control không bị cắt và sơ đồ còn dùng được khi lọc. Tự kiểm tra đối chiếu và điều chỉnh thêm |
| Codex, GPT-6.1-Sol | 27/11/2026 | Hỗ trợ rà soát, tái hiện và sửa các vấn đề còn lại của bố cục và xoay màn hình | Giữ vùng tương tác Canvas và tránh lỗi khi Activity được tạo lại | MapVisibilityTest tái hiện Canvas còn 5px; chỉnh bố cục portrait gọn và header landscape; sửa callback dùng nhầm hướng bố cục; cải thiện phép đo test theo phản hồi review. | Sinh viên giữ lựa chọn giao diện, hoàn thiện ứng dụng và sử dụng kết quả kiểm chứng làm cơ sở rà soát. |
| Codex, GPT-6.1-Sol             | 27/11/2026 | Hỗ trợ hoàn thiện tài liệu và dựng video minh họa đẹp, rõ thao tác, đúng nội dung đề thi | Chuẩn bị hồ sơ nộp bài và minh chứng chức năng bằng ứng dụng thật | Driver phát MotionEvent và ghi hình trên emulator, ảnh app, lời dẫn tổng hợp tiếng Việt; cập nhật README, checklist và báo cáo build/khôi phục tiến trình. | Sinh viên chuẩn bị kịch bản, luồng minh họa, phụ đề, nhạc nền, yêu cầu agent hỗ trợ quay và dựng video, xác định tiêu chí thẩm mỹ và nội dung cần đáp ứng. |
