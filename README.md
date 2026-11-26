# Cinema Map

Ứng dụng Android sơ đồ phòng chiếu rạp phim tương tác, phục vụ bài giữa kỳ môn **Phát triển phần mềm cho thiết bị di động**. Bài làm cá nhân, sử dụng dữ liệu giả lập.

Repository: [Norfython/cinema-map-android](https://github.com/Norfython/cinema-map-android).

## Tiến độ hiện tại

- Đã khởi tạo project Kotlin với giao diện XML, package `com.norf.cinemamap`.
- Đã có Gradle Wrapper và commit khởi tạo `bd3f9af` trên nhánh `main`.
- Đã triển khai sơ đồ tĩnh ngày 1: một Canvas, 180 đối tượng / 198 chỗ, hai lối đi, khung trung tâm 24 ghế và dữ liệu xác định.
- Giao diện XML dùng View Binding, fonts/ảnh local, nền sáng ivory/burgundy, tổng tiền ban đầu 0đ; có bố cục dọc và ngang.
- Đã có pan giới hạn, pinch quanh tâm hai ngón, chọn/bỏ chọn sau biến đổi, Reset có animation và Bottom Sheet hình vé với danh sách cuộn, xóa/focus và tổng tiền đồng bộ.
- Đã nối bộ lọc loại/trạng thái kết hợp AND, xóa lọc, kết quả rỗng, chỉ báo lựa chọn ngoài lọc và hộp Chú thích. Lựa chọn, bộ lọc và Sheet được lưu qua SavedStateHandle; vị trí cuộn danh sách được lưu theo Activity.
- Kiểm chứng lọc, xoay và khôi phục: [kết quả và hướng dẫn thử](docs/testing/filters-restoration/README.md).
- Kiểm chứng tương tác: [kết quả và hướng dẫn thử](docs/testing/interaction/README.md).
- Kiểm tra ngày 24/11/2026: `testDebugUnitTest`, `lintDebug`, `assembleDebug` thành công; 5 unit tests, 0 lỗi lint, 6 cảnh báo (phiên bản dependencies, icon template, gợi ý KTX). Đã cài/chạy và xem dọc/ngang trên Pixel 5 API 30 (Android 11).

Kế hoạch chi tiết: [docs/implementation-plan.md](docs/implementation-plan.md).

Bộ bàn giao thiết kế: [docs/design/README.md](docs/design/README.md), gồm đầy đủ ảnh trạng thái, thông số, hành vi, dữ liệu và assets. Thiết kế đã chốt trên [Figma — T8 · Final UI UX](https://www.figma.com/design/vo0lZ1oZ1qaZWT8BQUBAiR/Mobile?node-id=43-7).

## Phạm vi dự kiến

- Vẽ toàn bộ sơ đồ trên một Canvas: 180 đối tượng, gồm 72 ghế thường, 90 VIP và 18 ghế đôi; tổng 198 chỗ ngồi.
- Chia khu, có nhãn và hai lối đi dọc thẳng hàng; mỗi ghế đôi là một đối tượng chứa hai chỗ ngồi.
- Khung tham chiếu Vùng trung tâm bao 24 ghế E07–H12, thu phóng cùng sơ đồ và không thay đổi giá/trạng thái ghế.
- Phân biệt trống, đang chọn, đã đặt và bị khóa.
- Pan có giới hạn, pinch-to-zoom quanh tâm hai ngón và chọn ghế chính xác sau Pan/Zoom.
- Legend, bộ lọc loại/trạng thái, thông báo không có kết quả và Reset View có chuyển động.
- Bottom Sheet thu gọn/mở rộng, tổng tiền giả lập, danh sách cuộn, xóa và định vị ghế; đồng bộ hai chiều với Canvas.
- Giữ lựa chọn khi xoay, dùng được ở cả màn hình dọc và ngang.

Không có backend, thanh toán hoặc đặt vé thực tế.

## Môi trường và hướng dẫn chạy

Thông số đọc từ cấu hình project tại commit `bd3f9af`:

| Thành phần | Cấu hình |
|---|---|
| Ngôn ngữ / UI | Kotlin / Android Views và XML |
| Minimum SDK | API 26 |
| Compile / Target SDK | API 37 |
| Android Gradle Plugin | 9.4.1 |
| Gradle Wrapper | 9.6.0 |
| Gradle daemon JVM toolchain | Java 25 |
| Java source/target compatibility | Java 11 |

JVM chạy Gradle và mức tương thích mã Java là hai cấu hình khác nhau. Phiên bản Android Studio và kết quả chạy thực tế sẽ được bổ sung sau khi xác nhận trên Windows.

### Android Studio trên Windows

1. Clone repository, hoặc dùng bản local đã kết nối GitHub. Với repo Private, đăng nhập tài khoản có quyền truy cập.
2. Trong Android Studio chọn **Open**, mở thư mục chứa `settings.gradle.kts` và `app/`.
3. Chờ Gradle Sync; cài SDK còn thiếu theo thông báo. Giữ cấu hình toolchain của project nếu Sync hoạt động.
4. Chọn emulator hoặc điện thoại Android có API từ 26 trở lên.
5. Nhấn **Run** để cài và mở ứng dụng.

Lệnh kiểm tra trong PowerShell, chạy ở thư mục gốc project:

```powershell
.\gradlew.bat testDebugUnitTest
.\gradlew.bat lintDebug
.\gradlew.bat assembleDebug
```

Trên Linux/macOS, dùng `./gradlew` thay cho `.\gradlew.bat`. Mỗi hệ điều hành cấu hình SDK riêng qua `local.properties`; không commit file này hoặc sao chép đường dẫn SDK giữa Windows và Linux.

Hiện project chỉ có các test template; các test hình học và trạng thái sẽ được thêm cùng chức năng. APK debug sau khi build thành công nằm tại `app/build/outputs/apk/debug/app-debug.apk`.

## Kiến trúc và dữ liệu dự kiến

```text
app/src/main/java/com/norf/cinemamap/
├── MainActivity.kt              # Hiện có: màn hình khung
├── data/MockCinemaData.kt       # Dự kiến: dữ liệu cố định
├── model/                      # Dự kiến: ghế, loại, trạng thái và bộ lọc
├── map/                        # Dự kiến: Canvas, hình học, transform, hit-testing
└── ui/                         # Dự kiến: ViewModel, UI state và danh sách ghế
```

Dữ liệu ghế tách khỏi lớp vẽ. ViewModel dự kiến giữ tập ID đang chọn và bộ lọc; Canvas và Bottom Sheet cùng đọc nguồn trạng thái đó. Không tạo View riêng cho từng ghế.

Ghế thường/VIP có 18 đối tượng mỗi hàng, ghế đôi có 9 đối tượng mỗi hàng. Mỗi khối rộng bằng nhau để hai lối đi không lệch giữa các loại ghế. Dữ liệu cố định dành sẵn tổ hợp **Ghế đôi + Bị khóa** trả về 0 để kiểm tra thông báo không có kết quả.

Chi tiết bố cục, giá và phân bố trạng thái: [mục 4 của kế hoạch](docs/implementation-plan.md#4-hợp-đồng-dữ-liệu-và-hành-vi).

## Tọa độ và hit-testing dự kiến

Với tọa độ screen cục bộ trong Canvas View:

```text
screen = world × scale + offset
world = (screen - offset) / scale
```

Khi zoom, tính điểm world dưới tâm cử chỉ rồi cập nhật offset để giữ điểm đó dưới tâm mới, trong phạm vi giới hạn Pan. Khi tap, đổi screen về world trước khi kiểm tra hình học ghế; vùng kiểm tra phải khớp hình được vẽ, kể cả góc bo và ghế đôi.

## Quản lý trạng thái và hiệu năng dự kiến

- Dùng tập ID để tránh lựa chọn trùng; trạng thái đang chọn không ghi đè trạng thái gốc.
- Bộ lọc không âm thầm xóa lựa chọn; Reset chỉ đổi góc nhìn.
- ViewModel và SavedStateHandle giữ lựa chọn, bộ lọc khi xoay; tính lại viewport theo kích thước mới.
- Chuẩn bị trước hình học và tái sử dụng Paint/Path; chỉ vẽ lại khi dữ liệu hoặc trạng thái hiển thị thay đổi.

Các biện pháp này sẽ được xác minh khi triển khai; hiện chưa có số đo hiệu năng.

## Thiết kế, kiểm thử và video

- Figma: đã chốt T8, nền ivory và nhấn burgundy, poster 06 của Spider-Man: Brand New Day; ghế VIP dùng hướng C / Huy hiệu, số lớn và tựa bo mềm. Có trạng thái dọc/ngang, Sheet, lọc, không kết quả, focus, chú thích và phản hồi ghế không khả dụng.
- Bản lưu trong repo: [35 ảnh và chỉ mục node](docs/design/screen-index.md), [thông số UI](docs/design/ui-spec.md), [hành vi](docs/design/interaction-spec.md), [dữ liệu](docs/design/data-contract.md), [tokens](docs/design/tokens.json) và [assets/nguồn](design-assets/sources.md).
- Prototype minh họa các nhánh chính; pan/zoom, hit-testing và khôi phục trạng thái vẫn cần triển khai và kiểm thử Android.
- Kiểm thử: danh sách trường hợp và tiêu chí nghiệm thu nằm trong kế hoạch; chưa có kết quả chạy được ghi nhận.
- Video: chưa quay; sẽ bổ sung link video 1–5 phút, thể hiện đủ các chức năng bắt buộc.

Ảnh dưới đây là **thiết kế Figma**, chưa phải ảnh chụp ứng dụng:

<img src="docs/design/screens/portrait/p02-two-selected.png" width="360" alt="Thiết kế T8: sơ đồ rạp và Bottom Sheet hình vé, chọn G14 và G15">

## Nhật ký sử dụng AI Agent

**Công cụ:** Codex (mô hình GPT-6.1-Sol, môi trường hỗ trợ: Linux và Windows) và Antigravity (mô hình Gemini 4 Hydrogen). Nhật ký được tổng hợp theo ngày và nhóm nhiệm vụ.

AI được sử dụng để hỗ trợ phân tích yêu cầu, tham khảo phương án kỹ thuật, rà soát cấu hình, thiết kế Figma, viết mã và chuẩn bị tài liệu kiểm chứng. Sinh viên lựa chọn đề tài và công nghệ, khởi tạo repository và dự án Android, xác định yêu cầu dữ liệu, lựa chọn giao diện và phản hồi để hiệu chỉnh sản phẩm. Phần triển khai hiện có gồm sơ đồ ghế, Pan/Zoom, hit-testing, lựa chọn và tính tiền, Bottom Sheet, bộ lọc, hộp Chú thích và lưu/khôi phục trạng thái; AI hỗ trợ tạo và chỉnh sửa mã theo các yêu cầu đó. Kết quả test, lint, build và ảnh ứng dụng được ghi trong các báo cáo kiểm chứng. Phạm vi kiểm tra chủ yếu trên emulator; vẫn còn hạn chế về vùng sơ đồ ở cấu hình màn hình hẹp và font lớn, chưa thay thế kiểm tra cuối trên thiết bị và hồ sơ nộp bài.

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


### Nguyên tắc cập nhật


- Ghi ngày sử dụng, nhóm nhiệm vụ và nội dung hỗ trợ thực tế; không yêu cầu ghi giờ truy cập.
- Khi AI hỗ trợ lập trình, bổ sung đường dẫn file, lớp/hàm liên quan và mã commit nếu có.
- Phân biệt nội dung AI đề xuất với phần sinh viên tự thực hiện, điều chỉnh và kiểm chứng; ghi rõ lỗi hoặc hạn chế phát hiện được.
- Chỉ ghi kết quả build, kiểm thử và vận hành sau khi thực hiện; nếu chưa kiểm chứng thì nêu đúng trạng thái.
- Tóm tắt prompt bảo toàn yêu cầu và ràng buộc chính; lưu prompt nguyên văn là tùy chọn, không công khai thông tin đăng nhập hoặc dữ liệu riêng tư.
