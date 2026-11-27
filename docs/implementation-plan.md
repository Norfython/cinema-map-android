# Kế hoạch thực hiện Interactive Cinema Map — Kotlin, 4 ngày

> Kế hoạch gốc cho bốn ngày, giữ lại để đối chiếu phạm vi. Ứng dụng đã được triển khai; kết quả kiểm chứng hiện tại ghi tại [checklist cuối](test-checklist.md) và [báo cáo 27/11/2026](testing/final/README.md). Các checkbox theo lịch bên dưới không thay thế báo cáo thực tế.

**Goal:** Xây dựng ứng dụng Android sơ đồ rạp phim với 180 đối tượng ghế trên một Canvas, tương tác đúng, trạng thái nhất quán và hồ sơ nộp bài đầy đủ.

**Architecture:** Một Activity chứa giao diện XML, một Custom View vẽ sơ đồ, một ViewModel quản lý lựa chọn và bộ lọc. Dữ liệu mock và phép tính hình học tách khỏi lớp vẽ; Bottom Sheet và Canvas cùng quan sát một nguồn trạng thái.

**Tech Stack:** Kotlin, Android Views/XML, Canvas, ViewModel, StateFlow, SavedStateHandle, Material Components, View Binding, JUnit. Không dùng Compose, backend, Room hoặc thư viện bản đồ.

**Spec:** Đề thi giữa kỳ Phát triển phần mềm cho thiết bị di động, đề tài 2 — sơ đồ phòng chiếu rạp phim; đối chiếu các mục 2–3, 5–8 trong đề được giảng viên cung cấp. PDF không được lưu trong repository. Các lựa chọn chi tiết trong tài liệu là đề xuất triển khai, không phải yêu cầu bổ sung của giảng viên.

## 1. Phạm vi, lịch và nguyên tắc

- Bài cá nhân, chọn đề tài 2: sơ đồ phòng chiếu rạp phim.
- Đề cho một tuần; kế hoạch chủ động hoàn thành trong **4 ngày**, khoảng **26–30 giờ tập trung**.
- Lịch dự kiến: **23–26/11/2026**, múi giờ Việt Nam. Đây là lịch công việc dự kiến, không khẳng định hạn nộp của lớp. Nếu bắt đầu muộn hơn, dịch cả bốn ngày tương ứng.
- Nếu ngày đầu không còn đủ thời gian, lấy ngày làm việc đầy đủ tiếp theo làm Ngày 1; không ép toàn bộ khối lượng vào buổi tối.
- Yêu cầu chức năng cho phép 50–250 đối tượng, nhưng thang điểm Canvas ghi 150–250: chốt **180 đối tượng ghế**.
- Tất cả ghế, màn hình chiếu, lối đi và nhãn sơ đồ được vẽ trên **một Canvas**. Các nút công cụ, chip lọc và Bottom Sheet là UI thông thường bên ngoài Canvas.
- Có ít nhất ba trạng thái; triển khai bốn: trống, đang chọn, đã đặt, bị khóa.
- Phải giữ lựa chọn khi xoay, hoạt động được dọc/ngang, dùng dữ liệu mock.
- Commit phản ánh công việc thực sự, tạo ngay sau khi hoàn thành và kiểm tra. Không giả ngày, chia nhỏ commit rỗng hoặc tạo lịch sử hồi tố.
- “Tự nhiên như sinh viên làm” nghĩa là phạm vi vừa sức, hiểu được mã, có vòng kiểm tra/sửa lỗi thực tế; vẫn ghi trung thực việc dùng AI theo đề.

### Ưu tiên để bảo vệ điểm

| Hạng mục | Điểm | Mục tiêu |
|---|---:|---|
| Canvas, bố cục, hiệu năng | 25% | 180 ghế, phân khu, lối đi, trạng thái rõ, thao tác mượt |
| Tương tác và tọa độ | 25% | Pan có biên, zoom đúng tâm, hit-testing đúng sau biến đổi |
| Chức năng và UX | 20% | Legend, lọc, Reset View, Bottom Sheet đồng bộ |
| Kiến trúc và trạng thái | 15% | Tách dữ liệu/lớp vẽ, giữ lựa chọn khi xoay |
| Chất lượng và ổn định | 10% | Luồng chính và trường hợp biên ổn định |
| Hồ sơ và quy trình | 5% | Git, video, README, nhật ký AI |

Không thêm đăng nhập, thanh toán, nhiều rạp, nhiều suất chiếu hoặc kết nối mạng. Chưa cần màn hình onboarding, splash tùy biến hay nút đặt vé giả nếu không còn thời gian.

## 2. Thiết lập repository — thực hiện đầu tiên

Repository: `cinema-map-android`; tên app hiện tại: `PN Cinema`; package đã khởi tạo: `com.norf.cinemamap`.

- [x] Khởi tạo Android project Kotlin với XML Views, Gradle Kotlin DSL; đã xác minh từ mã nguồn commit `bd3f9af`.
- [x] Đã bật View Binding cho giao diện XML; build được xác minh trong các báo cáo.
- [x] Cấu hình ban đầu có `minSdk 26`, compile/target SDK 37, AGP 9.4.1, Gradle 9.6.0 và Gradle daemon toolchain Java 25, theo mã nguồn đã kiểm tra.
- [ ] Xác minh lại môi trường Android Studio Windows của sinh viên nếu dùng để nộp. Báo cáo cuối đã xác minh build/run trên Linux; kết quả đó không tự xác nhận phiên bản Android Studio Windows hiện tại.
- [x] Repository có Gradle Wrapper, bao gồm `gradle-wrapper.jar`.
- [x] Đã thêm `.gitignore`: `.gradle/`, `**/build/`, `local.properties`, cache IDE và khóa ký cá nhân. Không commit SDK, token hoặc file máy cá nhân.
- [x] Giữ dependency tối thiểu, dùng version catalog nếu template có sẵn; không thêm DI framework cho một màn hình.
- [x] Đã tạo repository GitHub, nhánh `main`, có commit khởi tạo `bd3f9af`.
- [ ] Sau mỗi phần việc hoàn thành, kiểm tra, commit và push; không cần GitFlow cho bài cá nhân.
- [x] Đã có README, kế hoạch, checklist triển khai UI/UX và nhật ký AI; tiếp tục cập nhật theo công việc thực tế.
- [ ] Nếu giảng viên cần repo public, kiểm tra quyền truy cập; nếu private, cấp đúng quyền theo hướng dẫn lớp.

### Cấu trúc dự kiến

```text
cinema-map-android/
├── README.md
├── .gitignore
├── settings.gradle.kts
├── build.gradle.kts
├── gradle.properties
├── gradle/                         # Wrapper + version catalog nếu dùng
├── gradlew / gradlew.bat
├── app/
│   ├── build.gradle.kts
│   └── src/
│       ├── main/
│       │   ├── AndroidManifest.xml
│       │   ├── java/com/norf/cinemamap/
│       │   │   ├── MainActivity.kt
│       │   │   ├── data/MockCinemaData.kt
│       │   │   ├── model/Seat.kt
│       │   │   ├── model/SeatFilter.kt
│       │   │   ├── map/MapGeometry.kt
│       │   │   ├── map/ViewportTransform.kt
│       │   │   ├── map/SeatHitTester.kt
│       │   │   ├── map/CinemaMapView.kt
│       │   │   ├── ui/CinemaUiState.kt
│       │   │   ├── ui/CinemaViewModel.kt
│       │   │   └── ui/SelectedSeatAdapter.kt
│       │   └── res/
│       │       ├── layout/activity_main.xml
│       │       ├── layout/view_selection_sheet.xml
│       │       ├── layout/item_selected_seat.xml
│       │       ├── layout-land/activity_main.xml
│       │       └── values/           # strings, colors, dimens, themes
│       ├── test/java/com/norf/cinemamap/
│       │   ├── MockCinemaDataTest.kt
│       │   ├── ViewportTransformTest.kt
│       │   ├── SeatHitTesterTest.kt
│       │   └── CinemaViewModelTest.kt
│       └── androidTest/              # Chỉ thêm test thiết bị có giá trị nếu đủ thời gian
└── docs/
    ├── implementation-plan.md      # Kế hoạch triển khai dành cho repository
    ├── design/                      # Ảnh Figma và quyết định UX
    ├── test-checklist.md
    └── demo-script.md
```

`java/` là source root Android mặc định và vẫn chứa file Kotlin bình thường. Không cần tạo repository interface, use case hoặc module riêng khi chưa có nhu cầu.

## 3. Thiết kế UI/UX đã chốt — T8

Sinh viên đã lựa chọn T8. Page riêng [T8 · Final UI UX](https://www.figma.com/design/vo0lZ1oZ1qaZWT8BQUBAiR/Mobile?node-id=43-7) được hoàn thiện ngày 24/11/2026; giữ nguyên bản T8 gốc và các thử nghiệm. Đây là thiết kế, chưa phải giao diện Android đang chạy.

Bộ bàn giao đầy đủ bắt đầu tại [docs/design/README.md](design/README.md). Không chỉ dùng ảnh đại diện trong README để triển khai.

### Hướng phong cách đã chọn

- Ivory / burgundy: nền app #F5EFE7, giấy Sheet #FFFAF1, chữ chính #2B2630, chữ phụ #51464C, nhấn #B63A42, ghế chọn #BD353C.
- Tinos cho tên phim và mã ghế; Roboto cho nội dung, thao tác và giá. Dùng [tokens](design/tokens.json) và [ui-spec](design/ui-spec.md), có kiểm tra dp/sp và font scale trên thiết bị.
- Poster 06 của Spider-Man: Brand New Day; nguồn, SVG và fonts nằm trong [design-assets](../design-assets/sources.md).
- Canvas nằm trực tiếp trên nền, màn hình cong theo mẫu C, 3 khối ghế và 2 lối đi thẳng, có nhãn phân khu.
- Khung Vùng trung tâm bao E07–H12 bằng nét đứt màu accent, không tô nền; nhãn và khung đi cùng world transform, không nhận chạm. Tham chiếu tại [central-zone.json](design/central-zone.json).
- Toàn bộ Bottom Sheet là vùng giấy vé, góc trên và khoét mép mượt, filmstrip và đường đục lỗ; không đặt phần lựa chọn vào card vé riêng.
- Icon chevron/reset/back dạng vector đầu nét bo tròn; trạng thái ghế có ký hiệu bổ sung màu.
- VIP chốt hướng C: tựa bo mềm, tay vịn gọn, đệm liền, vương miện và số lớn 14/13 Bold; áp dụng đồng nhất trên dọc/ngang, giữ nguyên bounds 32 × 32 và màu trạng thái.

### Bố cục và trạng thái

Frame dọc 430 × 950, ngang 950 × 430. Đây là kích thước tham chiếu Figma, không phải kích thước cố định của app.

1. Header phim và suất chiếu demo; filter loại + menu trạng thái.
2. Canvas: tiêu đề/số kết quả, màn hình cong, ghế/nhãn, Legend và Toàn cảnh.
3. Sheet gọn: lựa chọn, số ghế/số chỗ và tổng tiền; rỗng có hướng dẫn.
4. Sheet mở rộng: danh sách cuộn, xóa từng ID và định vị; giá tổng cố định.
5. Chiều cao Sheet mở rộng tham chiếu khoảng 42% dọc và 44% ngang; điều chỉnh theo insets/kích thước thật để còn Canvas thao tác được.

### Đầu ra đã lưu

- [x] Foundations, 4 component set, 15 màu semantic, 10 text style và thông số spacing/radius.
- [x] 24 màn hình/trạng thái: chọn rỗng/một/nhiều, Sheet, loại/trạng thái lọc, không kết quả, focus, phản hồi, chú thích và dọc/ngang; gồm các frame Support.
- [x] 4 overlay và 7 bảng tham chiếu/components; tổng 35 ảnh xuất kèm node ID/link/hash trong manifest.
- [x] Prototype 4 flow chính, có danh sách cuộn và các nhánh lựa chọn đại diện.
- [x] Đặc tả UI, [hành vi](design/interaction-spec.md), [dữ liệu](design/data-contract.md), snapshot và [checklist triển khai](design/implementation-checklist.md).
- [ ] Triển khai và kiểm thử pan/zoom, hit-testing, đồng bộ state, giữ dữ liệu khi xoay trên Android.

Prototype không mô phỏng mọi tổ hợp. Khi lập trình, tuân thủ đặc tả hành vi, không suy ra thiếu chức năng từ một hotspot chưa được nối. Chuyển trọng tâm sang Canvas và trạng thái; không tiếp tục mở rộng biến thể trang trí khi chưa có chức năng.

## 4. Hợp đồng dữ liệu và hành vi

### Dữ liệu sơ đồ

- 11 hàng A–K, chia ba khối trái/giữa/phải với hai lối đi dọc cố định.
- Hàng A–D: 4 × 18 = **72 ghế thường**; E–I: 5 × 18 = **90 ghế VIP**; J–K: 2 × 9 = **18 đối tượng ghế đôi**. Tổng **180 đối tượng**, tương ứng **198 chỗ ngồi**; đồng bộ với T8 final.
- Mỗi khối có 6 ghế đơn hoặc 3 ghế đôi trong một hàng; nhãn hàng dùng mã A01–I18 và J01–K09 tương ứng.
- Một ghế đôi có một ID, một vùng hit-test, một giá cho cả cặp; khi vẽ thể hiện hai chỗ liền nhau.
- Hình học cố định theo world unit: ghế đơn rộng `w = 32`, khe ghế `g = 8`, ghế đôi rộng `2w + g = 72`; mỗi khối rộng `6w + 5g = 232`. Ba ghế đôi cũng chiếm `3 × 72 + 2 × 8 = 232`, nên không cần căn giữa riêng từng hàng.
- Lề trái/phải 24; hai lối đi rộng 32. Ba khối có khoảng X `[24, 256]`, `[288, 520]`, `[552, 784]`; hai lối đi `[256, 288]` và `[520, 552]` xuyên suốt mọi hàng. World rộng 808. Không đặt ghế hoặc nhãn bên trong lối đi.
- Trên Canvas vẽ nhãn phân khu “THƯỜNG”, “VIP”, “GHẾ ĐÔI” ở dải riêng phía trước từng nhóm hàng; thêm nhãn “TRÁI / GIỮA / PHẢI” nếu cần. Chừa khoảng dọc cho nhãn, không đè lên ghế hoặc lối đi.
- Giá giả lập: thường 80.000đ, VIP 120.000đ, đôi 160.000đ/cặp. Tổng tiền dùng số nguyên, không dùng Float.
- Trạng thái gốc sinh xác định: khóa A01–A06 và F01–F06 (12 đối tượng); đã đặt B01–B12, G01–G12, J01–J06, K01–K06 (36 đối tượng); 132 đối tượng còn lại trống. Không random lại khi xoay hoặc vẽ.
- Cố ý không có ghế đôi bị khóa: tổ hợp **Loại = Ghế đôi AND Trạng thái = Bị khóa** luôn trả về 0 đối tượng. Đây là phân bố dữ liệu hợp lệ để kiểm thử, không hard-code nhánh trả kết quả rỗng trong bộ lọc. Ghế đôi vẫn có cả trạng thái trống và đã đặt; ghế thường/VIP vẫn có ghế khóa để đối chiếu.
- Khi quay video: áp dụng tổ hợp trên → thấy “Không có kết quả” và chip điều kiện → xóa lọc → đủ 180 đối tượng xuất hiện trở lại; nếu đã chọn ghế thì lựa chọn vẫn giữ nguyên.
- `Seat`: `id`, `row`, `number`, `type`, `baseStatus`, `priceVnd`, `bounds`.
- `SeatType`: `STANDARD`, `VIP`, `COUPLE`; `SeatStatus`: `AVAILABLE`, `BOOKED`, `LOCKED`.
- `WorldRect`: bốn cạnh dạng Float, không phụ thuộc Android để dễ unit test.

### Một nguồn trạng thái

`CinemaUiState` chứa danh sách ghế, `selectedIds: Set<String>`, `filter: SeatFilter`, `focusedSeatId: String?`. Tổng tiền và danh sách hiển thị được suy ra từ đó.

Các hành động do `CinemaViewModel` cung cấp:

```kotlin
fun toggleSeat(id: String)
fun removeSeat(id: String)
fun setFilter(filter: SeatFilter)
fun clearFilter()
fun focusSeat(id: String)
```

- Trạng thái đang chọn là lớp hiển thị phủ lên trạng thái gốc; bỏ chọn không sửa trạng thái gốc.
- Chỉ ghế trống, phù hợp bộ lọc mới được chọn thêm từ Canvas.
- Ghế đã chọn vẫn có thể bỏ chọn từ Canvas, kể cả khi không còn khớp bộ lọc.
- Bộ lọc loại và trạng thái kết hợp bằng AND. Lọc trạng thái dựa trên **trạng thái gốc** để ghế không biến mất ngay khi chọn.
- Làm mờ ghế không khớp; ghế đã chọn ngoài bộ lọc giữ viền lựa chọn. Sheet vẫn hiện toàn bộ lựa chọn và số mục ngoài bộ lọc.
- “Không có kết quả” có thông báo và nút xóa lọc; không phủ lớp chặn toàn bộ thao tác Reset/Sheet.
- Chạm mục trong Sheet gọi `focusSeat`: di chuyển mượt đến ghế, giữ scale hiện tại và thêm viền focus; không tự thay đổi lựa chọn hoặc bộ lọc. Khi đang ở tỷ lệ toàn cảnh, focus vẫn phải dễ nhận biết.
- Reset View về fit mặc định, không xóa lựa chọn, bộ lọc hoặc danh sách.
- Lưu ID lựa chọn và bộ lọc qua SavedStateHandle. Xoay tính lại fit/biên theo kích thước Canvas mới; cho phép về fit sau xoay, miễn lựa chọn và bộ lọc được giữ. Không hứa giữ pixel offset cũ.

### Công thức và tương tác

Tọa độ screen dưới đây là tọa độ cục bộ của View, không phải toàn màn hình:

```text
screen = world × scale + offset
world = (screen - offset) / scale

anchorWorld = (focusBefore - oldOffset) / oldScale
newScale = clamp(oldScale × scaleFactor, minScale, maxScale)
newOffset = focusAfter - anchorWorld × newScale
```

Khi tâm hai ngón di chuyển, dùng focus trước/sau tương ứng. Khi tới biên, clamp offset có thể hạn chế việc giữ anchor. Tránh cộng thêm Pan một lần nữa cho cùng chuyển động pinch.

- `fitScale = min(availableWidth/worldWidth, availableHeight/worldHeight)` với lề nhìn khoảng 16dp; `minScale = fitScale`, `maxScale = 4 × fitScale`.
- Mỗi trục: nếu bản đồ sau scale nhỏ hơn vùng nhìn thì căn giữa; nếu lớn hơn, giới hạn offset để không kéo bản đồ hoàn toàn khỏi vùng nhìn.
- `ViewportTransform`: `worldToScreen`, `screenToWorld`, `panBy`, `zoomAt`, `fitToViewport`, `clampToBounds`; dùng lớp điểm thuần Kotlin cho các phép tính test được.
- `SeatHitTester.hitTest(xWorld, yWorld, seats)` trả về ID hoặc null. Quét 180 bounds là đủ; chưa cần spatial index.
- Bounds phải khớp hình ghế được vẽ; nếu bo góc, kiểm tra cả phần bo để không chọn vùng rỗng ngoài hình. Nếu dùng vùng chạm mở rộng, cần giới hạn không chồng sang ghế bên cạnh.
- Dùng GestureDetector/ScaleGestureDetector và touch slop; kéo hoặc kết thúc pinch không phát sinh tap. Xử lý cả ACTION_CANCEL.
- Reset và focus dùng animation ngắn khoảng 250–300ms; cử chỉ mới phải hủy animation đang chạy.
- Canvas dùng hình học đã tính và Paint/Path tái sử dụng; không tạo lại danh sách ghế, Paint hoặc Path nặng trong `onDraw()`.

## 5. Kế hoạch công việc theo ngày

Mỗi khối dưới đây có đầu ra kiểm tra được. Khung giờ chỉ là phân bổ thời lượng, không phải lịch sử đã thực hiện.

Cập nhật 24/11: bộ thiết kế T8 và tài liệu bàn giao đã hoàn thành, phần lập trình vẫn chưa triển khai. Các ngày 23–26/11 là lịch dự kiến ban đầu; không đánh dấu nhiệm vụ lập trình đã xong hoặc tạo commit hồi tố để khớp lịch.

### Ngày 1 — 23/11: thiết lập repo, thiết kế và dựng sơ đồ tĩnh (7–8 giờ)

**Buổi đầu — khoảng 4 giờ**

- [ ] Hoàn tất kiểm tra setup đã có theo mục 2: `.gitignore`, README, Gradle Wrapper; xác nhận app khung build/chạy được bên Windows. Không tạo lại repository hoặc commit khởi tạo.
- [ ] Đọc lại đề, chốt phạm vi 180 ghế và đánh dấu yêu cầu trong checklist.
- [x] Đã hoàn thiện bộ frame T8 ở mục 3 ngày 24/11; kiểm tra thiết kế/prototype, chưa kiểm thử chức năng Android.
- [x] Đã xuất đủ 35 ảnh và lưu link, đặc tả, tokens, dữ liệu và assets tại `docs/design/README.md`.

**Buổi sau — khoảng 3–4 giờ**

- [ ] Viết `Seat.kt`, `MapGeometry.kt`, `MockCinemaData.kt` và test dữ liệu.
- [ ] Kiểm tra đúng 180 ID duy nhất, ba loại ghế, trạng thái xác định, không có bounds chồng nhau hoặc nằm ngoài world bounds; mọi hàng có cùng biên ba khối và không xâm phạm hai lối đi. Xác nhận tổ hợp Ghế đôi + Bị khóa trả về 0.
- [ ] Tạo `CinemaMapView` vẽ ghế, nhãn, màn hình chiếu và lối đi; fit toàn cảnh khi có kích thước View.
- [ ] Dựng theme và Legend từ style đã chọn, chưa cần Sheet đầy đủ.
- [ ] Cập nhật README cách chạy và nhật ký AI.

**Nghiệm thu:** app chạy trên thiết bị/emulator, nhìn toàn cảnh rõ, đủ 180 đối tượng trên một Canvas. Ngày đầu kết thúc bằng sản phẩm nhìn được, chưa yêu cầu tương tác hoàn chỉnh.

### Ngày 2 — 24/11: hoàn thành phần khó nhất, tọa độ và cử chỉ (7–8 giờ)

**Buổi đầu — khoảng 4 giờ**

- [ ] Viết test chuyển đổi round-trip tại scale/offset khác nhau rồi triển khai `ViewportTransform`.
- [ ] Làm Pan một ngón và clamp cho từng trục, bao gồm bản đồ nhỏ hơn viewport.
- [ ] Làm pinch đúng tâm, giới hạn min/max; xử lý thêm/bớt ngón và hủy cử chỉ.

**Buổi sau — khoảng 3–4 giờ**

- [ ] Viết test hit-test cho tâm ghế, biên, góc bo, lối đi và ghế đôi; triển khai `SeatHitTester`.
- [ ] Tạo `CinemaUiState`/`CinemaViewModel`; toggle chỉ đổi ghế hợp lệ, dùng Set tránh trùng.
- [ ] Kết nối tap với ViewModel, hiển thị trạng thái đang chọn và tổng số tạm thời.
- [ ] Thêm Reset View có animation và hủy animation khi người dùng thao tác.
- [ ] Thử chọn sau chuỗi Pan → Zoom → Pan, cả vùng trung tâm và các góc.

**Nghiệm thu:** hit-testing đúng sau biến đổi; Pan không mất sơ đồ; zoom không nhảy bất thường; kéo không bị hiểu nhầm là tap. Đây là mốc ưu tiên cao nhất trước khi làm đẹp tiếp.

### Ngày 3 — 25/11: đủ chức năng, đồng bộ và xoay màn hình (7–8 giờ)

**Buổi đầu — khoảng 4 giờ**

- [ ] Thêm Material Bottom Sheet và RecyclerView qua `SelectedSeatAdapter`.
- [ ] Thu gọn: số đối tượng, số chỗ nếu có ghế đôi, tổng tiền; không có lựa chọn hiển thị hướng dẫn.
- [ ] Mở rộng: danh sách cuộn, tên/loại/giá, xóa từng mục, chạm để focus.
- [ ] Triển khai Sheet theo T8: mở rộng khoảng 42% chiều cao dọc và 44% ngang ở frame tham chiếu; kiểm tra insets/kích thước thật để Canvas vẫn thao tác được.
- [ ] Kiểm tra đồng bộ hai chiều và không trùng mục.

**Buổi sau — khoảng 3–4 giờ**

- [ ] Làm lọc loại/trạng thái, nhãn điều kiện, số kết quả và xóa lọc.
- [ ] Triển khai quy ước lựa chọn ngoài bộ lọc và empty result ở mục 4; kiểm tra tổ hợp Ghế đôi + Bị khóa đã chuẩn bị từ ngày 1 và thao tác xóa lọc.
- [ ] Lưu/khôi phục lựa chọn, bộ lọc bằng SavedStateHandle; thu thập StateFlow theo lifecycle.
- [ ] Điều chỉnh XML ngang; tính lại viewport khi kích thước thay đổi.
- [ ] Kiểm tra xoay khi đã chọn ghế, đang lọc, Sheet mở, danh sách đã cuộn.
- [ ] Chạy toàn bộ luồng và ghi lỗi còn lại vào checklist.

**Nghiệm thu:** cuối ngày 3 có toàn bộ chức năng bắt buộc. Chốt phạm vi, không thêm tính năng mới sang ngày 4.

### Ngày 4 — 26/11: sửa lỗi, chứng minh và đóng gói (5–6 giờ)

- [ ] Khoảng 2 giờ: kiểm tra ma trận mục 6, sửa lỗi ưu tiên tọa độ, trạng thái, xoay và che khuất Canvas.
- [ ] Kiểm tra allocations và render khi Pan/Zoom; bỏ cấp phát nặng trong vòng vẽ. Không tối ưu phức tạp nếu chưa có vấn đề đo/quan sát được.
- [ ] Chạy unit test, lint, debug build; cài APK và chạy thử trên thiết bị.
- [ ] Khoảng 1–1,5 giờ: hoàn thiện README, nhật ký AI, ảnh ứng dụng và bảng kết quả kiểm thử.
- [ ] Khoảng 1 giờ: quay video 3–4 phút theo kịch bản mục 8 và kiểm tra link.
- [ ] Khoảng 1 giờ: clone sang thư mục sạch, build theo README, chạy luồng chính; kiểm tra GitHub và nộp bài.
- [ ] Giữ lại khoảng 30 phút đệm nếu phát sinh lỗi build hoặc quyền truy cập.

**Nghiệm thu:** build được từ checkout sạch, mọi yêu cầu có minh chứng, repository/video truy cập được.

## 6. Kiểm thử và Review Focus

### Năm rủi ro phải kiểm tra trực tiếp

1. Cử chỉ chuyển từ hai ngón sang một ngón: không nhảy sơ đồ hoặc tạo lựa chọn giả.
2. Ghế bị lọc nhưng đang được chọn: vẫn xóa/focus được; không mất lựa chọn âm thầm.
3. Xoay khi Sheet đang mở: không che hết bản đồ, không mất/trùng ghế.
4. Chạm góc bo hoặc khoảng cách giữa ghế sau zoom: không chọn nhầm đối tượng.
5. Chạm/kéo giữa animation Reset hoặc focus: animation dừng, góc nhìn không tranh chấp.

### Unit test có giá trị

| Tệp | Các khẳng định cần có |
|---|---|
| `MockCinemaDataTest` | 180 ID duy nhất; 72 thường/90 VIP/18 đôi; 12 khóa/36 đã đặt/132 trống; bounds không chồng và nằm trong sơ đồ; ba khối rộng bằng nhau ở hàng đơn/đôi, hai lối đi không bị chiếm; dữ liệu sinh lại giống nhau |
| `ViewportTransformTest` | Round-trip sai số < 0,001 world unit; giữ anchor khi không clamp biên; min/max scale; căn giữa map nhỏ; clamp map lớn; đổi viewport vẫn hợp lệ |
| `SeatHitTesterTest` | Tâm ghế đúng ID; lối đi null; biên/góc bo đúng hình; ghế đôi một ID; chạm sau screenToWorld cho đúng ghế |
| `CinemaViewModelTest` | Toggle đảo lựa chọn; ghế khóa/đã đặt không chọn; Set không trùng; tổng tiền đúng; lọc không mất chọn; Ghế đôi + Bị khóa trả 0, xóa lọc trả 180; remove khi bị lọc; khôi phục ID/filter |

Viết test cho logic trước hoặc cùng bước triển khai; dùng dependency hỗ trợ Main dispatcher nếu test ViewModel có coroutine. Không viết test chỉ để đếm số file hoặc kiểm tra chi tiết UI không có giá trị.

### Kiểm thử thiết bị — ghi Pass/Fail và ghi chú

- [ ] Pan cả bốn phía ở min/max zoom, không kéo mất toàn bộ sơ đồ.
- [ ] Pinch ở giữa, gần góc, di chuyển tâm hai ngón và thêm/bớt ngón.
- [ ] Tap sau nhiều lần Pan/Zoom; tap lối đi, mép ghế và ghế đôi.
- [ ] Kéo rồi thả không chọn ghế; ACTION_CANCEL không để cử chỉ bị kẹt.
- [ ] Chọn/bỏ chọn không ảnh hưởng ghế khác; ghế khóa/đã đặt không đổi trạng thái gốc.
- [ ] Sheet cập nhật ngay; xóa từng mục, focus từng mục, cuộn khi chọn nhiều ghế.
- [ ] Ghế đôi: số đối tượng, số chỗ và tổng tiền không mâu thuẫn.
- [ ] Lọc không kết quả; xóa lọc; lọc khi đã có lựa chọn.
- [ ] Reset giữ lọc/lựa chọn; thao tác mới giữa animation không giật/nhảy.
- [ ] Xoay dọc/ngang ít nhất ba lần khi đang chọn và lọc; không reset dữ liệu mock.
- [ ] Mở Sheet tối đa ở dọc/ngang vẫn còn vùng Canvas dùng được.
- [ ] Nút/chữ không bị thanh hệ thống, camera cutout hoặc bàn phím che.
- [ ] Chạy trên ít nhất một thiết bị/emulator; nếu có điều kiện thêm một kích thước màn hình khác.
- [ ] Nếu emulator không mô phỏng pinch thuận tiện, kiểm tra multi-touch trên điện thoại thật; không dùng nút +/- thay cho yêu cầu pinch.

### Lệnh xác minh dự kiến

```bash
./gradlew testDebugUnitTest
./gradlew lintDebug
./gradlew assembleDebug
```

Điều kiện đạt: lệnh thành công, không còn lint error chưa xử lý; đọc và phân loại warnings thay vì tắt toàn bộ lint. Sau build, cài bản debug lên thiết bị và kiểm tra lại luồng chính. Build thành công không chứng minh cử chỉ đã đúng.

## 7. Hồ sơ và README

README cần chứa đầy đủ các nội dung sau, có thể trỏ tới tài liệu chi tiết trong `docs/`:

- [ ] Tên đề tài, mô tả, ảnh chụp, số đối tượng và các chức năng.
- [ ] Phiên bản Android Studio/JDK/SDK thực tế; các bước clone, sync, build và run.
- [ ] Sơ đồ trách nhiệm bằng văn bản/cây thư mục, giải thích ViewModel–Canvas–Sheet.
- [ ] Tổ chức dữ liệu mock, ba loại ghế, trạng thái và quy ước ghế đôi.
- [ ] Công thức screen/world, zoom quanh focus và giới hạn Pan.
- [ ] Phương pháp hit-testing và cách xử lý biên.
- [ ] Nguồn trạng thái thống nhất, bộ lọc, Reset, xoay và khôi phục lựa chọn.
- [ ] Biện pháp hiệu năng đã thực hiện; không tuyên bố FPS nếu chưa đo.
- [ ] Hướng dẫn tự kiểm tra và kết quả chạy lệnh thực tế.
- [ ] Link Figma, video và ghi chú hạn chế còn lại nếu có.
- [ ] Nhật ký AI đầy đủ ngay trong README, theo schema đã thống nhất.

Nhật ký AI sử dụng schema đã thống nhất và được ghi đầy đủ ngay trong [README](../README.md#nhật-ký-sử-dụng-ai-agent). Mỗi dòng ghi tóm tắt prompt, đầu ra AI, giới hạn của kết quả và phần sinh viên đã thực hiện/kiểm chứng. Không ghi trước mã nguồn, thiết kế hoặc kết quả kiểm thử chưa có.

## 8. Video và nộp bài

Video **1–5 phút**, mục tiêu khoảng **3 phút 30 giây**, quay ứng dụng đang chạy:

| Thời lượng | Nội dung |
|---|---|
| 0:00–0:25 | Giới thiệu đề tài, 180 đối tượng, phân khu và Legend |
| 0:25–1:10 | Pan đến biên, pinch quanh điểm khác nhau, tap/bỏ chọn sau biến đổi |
| 1:10–1:55 | Sheet thu gọn/mở rộng, tổng tiền, cuộn, focus và xóa mục |
| 1:55–2:35 | Lọc Ghế đôi + Bị khóa → 0 kết quả; xóa lọc → 180 đối tượng; giữ lựa chọn |
| 2:35–3:00 | Reset mượt trong khi có lựa chọn và điều kiện lọc |
| 3:00–3:30 | Xoay dọc/ngang, chứng minh lựa chọn còn nguyên và giao diện dùng được |

Nếu khó thấy hai ngón trong video, bật hiển thị vị trí chạm phù hợp trên thiết bị. Nội dung video phải thể hiện kết quả thao tác, không chỉ mô tả bằng lời.

Trước khi nộp:

- [ ] Commit/push toàn bộ mã và tài liệu cần thiết; không có file máy cá nhân.
- [ ] Clone repository vào thư mục mới, cấu hình SDK cục bộ, chạy đúng hướng dẫn README và cài app.
- [ ] Kiểm tra lịch sử Git có ít nhất 05–07 commit có ý nghĩa, phân bổ thực tế trong bốn ngày.
- [ ] Kiểm tra repository và video bằng cửa sổ riêng tư/tài khoản khác, hoặc xác minh quyền giảng viên nếu repo private.
- [ ] Đưa link repository và video vào đúng nơi nộp của lớp.
- [ ] APK debug có thể đính kèm GitHub Release nếu tiện; không phải yêu cầu bắt buộc trong PDF và không thay thế mã nguồn.

## 9. Phương án khi chậm tiến độ

| Tình huống | Điều chỉnh |
|---|---|
| Figma quá 3 giờ | Giữ frame dọc/ngang, trạng thái ghế và Sheet; bỏ prototype/biến thể trang trí |
| Hết ngày 1 chưa chạy được sơ đồ | Dùng hình học ghế đơn giản hơn; bỏ icon cầu kỳ, vẫn giữ 180 đối tượng và ba loại |
| Cuối ngày 2 hit-testing sai | Dừng UI bổ sung, sửa screen/world và phân biệt tap/drag trước |
| Ngày 3 thiếu thời gian | Giữ hai tiêu chí loại/trạng thái bằng menu hoặc chip đơn giản để dùng ca Ghế đôi + Bị khóa; bỏ animation và trang trí bộ lọc |
| Ngày 4 còn lỗi | Ưu tiên build/chạy, tọa độ, đồng bộ, xoay; không dành thời gian thêm hiệu ứng hoặc màn hình mới |

Không cắt Canvas duy nhất, pinch, hit-testing sau biến đổi, Reset, Legend, bộ lọc tối thiểu, Sheet hai chiều hoặc giữ lựa chọn khi xoay. Các chức năng bổ sung không bù điểm cho yêu cầu bắt buộc.

## 10. Định nghĩa hoàn thành

- [x] App build từ snapshot nguồn sạch có manifest và chạy trên emulator; mã nguồn đã kiểm chứng tại commit `dbf3a2d`.
- [x] Đủ 180 đối tượng trên một Canvas, rõ bố cục, lối đi, nhãn và trạng thái.
- [x] Pan/Zoom/hit-testing đúng, có giới hạn và phản hồi mượt.
- [x] Legend, lọc/xóa lọc/không có kết quả và Reset đúng quy ước.
- [x] Sheet thu gọn/mở rộng/cuộn/focus/xóa; đồng bộ hai chiều ngay.
- [x] Lựa chọn không mất khi xoay; giao diện dọc/ngang sử dụng được.
- [x] Test logic và checklist thiết bị đã thực hiện, ghi kết quả trung thực.
- [ ] README, AI log, lịch sử Git, video và quyền truy cập đều đầy đủ.
- [ ] Có thể tự giải thích vì sao zoom giữ tâm, vì sao hit-testing vẫn đúng sau Pan/Zoom, và vì sao Sheet không có state riêng gây lệch Canvas.

Hoàn thành kế hoạch không đồng nghĩa đã hoàn thành bài thi: chỉ đánh dấu các ô sau khi thực hiện và có bằng chứng kiểm tra.


## Kết quả hoàn thiện 27/11/2026

Đã bổ sung bố cục gọn cho màn hình thấp/chữ lớn và sửa race callback khi xoay; 18 unit tests và 9 Android tests đạt ở từng cấu hình cao mặc định và 320dp/font130%. Build nguồn sạch, ảnh app thật, README và video được ghi ở báo cáo cuối. Lịch gốc là 23–26/11; ngày kiểm chứng thực tế là 27/11, không chỉnh lùi ngày hoặc lịch sử Git. Mã nguồn hoàn thiện được lưu tại commit `dbf3a2d`; hồ sơ nộp gồm README, báo cáo kiểm thử và video trong repository. Việc sinh viên tự giải thích mã và kiểm quyền truy cập bài nộp vẫn cần thực hiện.
