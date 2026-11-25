# Bộ lọc, xoay và khôi phục trạng thái

Kiểm tra 25–26/11/2026 trên Pixel 5 emulator, Android 11/API 30. Đây là kiểm chứng chức năng; chưa thay thế kiểm tra và đóng gói cuối kỳ.

![Không có kết quả nhưng giữ lựa chọn, font 1,3](empty-filter-font130.png)

![Ngang với Sheet mở, font 1,3](landscape-font130.png)

![Hộp Chú thích](legend.png)

## Chức năng

- Chip Tất cả/Thường/VIP/Đôi và menu Tất cả/Trống/Đã đặt/Bị khóa kết hợp AND. Đổi một điều kiện giữ điều kiện còn lại. Xóa bộ lọc giữ nguyên lựa chọn.
- Count lấy từ `baseStatus` và số đối tượng: 180/72/90/18 theo loại; 132/36/12 theo trạng thái; Đôi + Trống/Đã đặt/Khóa tương ứng 6/12/0.
- Lọc chỉ làm mờ ghế không khớp. G14/G15 vẫn giữ 240.000đ khi lọc Đôi; chỉ báo số ghế ngoài lọc, xóa/focus vẫn hoạt động. Reset chỉ đổi viewport.
- Kết quả rỗng có điều kiện và nút Xóa bộ lọc căn giữa ở dọc, không dùng overlay chặn map/Sheet. Hàng thông báo cách chip 8dp.
- Chú thích mở từ trạng thái chưa chọn ghế, có ba loại/giá và bốn trạng thái, đóng bằng nút/chạm ngoài/Back; dialog được dismiss khi Activity hủy. Ghế đã đặt/khóa phản hồi Snackbar ngắn phía trên Sheet, không tạo lựa chọn.

## State và layout

`SavedStateHandle` lưu `selectedIds` (ArrayList String), `filterType`/`filterStatus` (enum name hoặc null), `sheetExpanded` (Boolean). Khôi phục trước khi expose state, loại ID không tồn tại/khóa/đã đặt và loại trùng; enum không nhận diện trở về All. Không lưu View, Context hoặc geometry.

Bundle Activity lưu `selectionListState` của LayoutManager. RecyclerView dùng PREVENT_WHEN_EMPTY, chỉ restore khi đã có dữ liệu, danh sách hiện và Sheet ở trạng thái ổn định đúng ý định ViewModel. Cùng một nguồn state cho dọc/ngang; callback layout không được ghi đè ý định mở/đóng, chỉ kết thúc kéo thật mới cập nhật state từ Behavior.

Coordinator không padding; inset áp vào nội dung và mép/bottom Sheet để cùng hệ tọa độ với Behavior. Peek dọc tối đa190dp, ngang từ96dp và thích ứng font. Expanded hướng tới42%/44%, giảm khi cần để còn ít nhất48dp map. Nút Sheet ngang có vùng chạm48dp; tổng ngang một dòng, autosize18–28sp. Khi chưa thao tác map hoặc sau Reset, overview fit theo viewport; sau pan/zoom/focus chỉ clamp khi resize. Xoay tạo fit mới, giữ state nghiệp vụ.

## Kết quả kiểm tra

- Baseline `testDebugUnitTest assembleDebug`: thành công trước sửa.
- Bản cuối `testDebugUnitTest lintDebug assembleDebug connectedDebugAndroidTest`: thành công; 18 unit tests, 6 Android tests, không failure.
- Unit test mới: đủ count/filter, giữ tiền/lựa chọn ngoài lọc, fresh ViewModel từ handle, ID sai/khóa/đặt/trùng, enum không hợp lệ và ghi lại state sau thao tác.
- Android test mới: bấm chip/menu thật, ca0kết quả, Reset giữ chọn/lọc, dialog qua recreation, cuộn rồi recreation, xoay3lần khi chọn12ghế + filter rỗng + Sheet mở; kiểm tra vùng chạm và phần map còn nhìn thấy tối thiểu48dp.
- Kiểm tra font1,3: chạy riêng hai test FilterRotationTest; có kiểm tra tổng1.440.000đ một dòng và không bị cắt.
- Kiểm tra tiến trình nền thực tế: đưa app về Home, `am kill`, xác nhận PID9767 không còn; tiến trình mới PID10153 khôi phục Activity cũ với G14/G15,240.000đ, Đôi+Khóa và Sheet mở. Lệnh launcher thử nghiệm tạo thêm Activity mới trong task; đã quay lại record cũ bằng Back để kiểm tra đúng restore thay vì nhầm Activity mới với state bị mất. Đây là một ca manual bổ sung, không phải cam kết cho mọi cách hệ điều hành thu hồi tiến trình.
- Lint bản cuối 0errors/19warnings: phiên bản dependencies/toolchain, cấu trúc layout, icon template, KTX, ID chỉ dùng ở dọc và định dạng text động. Không tắt lint. Compiler còn cảnh báo getter Parcelable cũ dùng để hỗ trợ API26.

Lần đầu Espresso bị hộp ANR của System UI emulator lấy focus; đã xác nhận bằng dumpsys và đóng hộp thoại trước chạy lại. Các lỗi thực tế được test bắt và sửa gồm target Sheet ngang36dp, race ý định mở Sheet khi tính layout, và sai tọa độ inset làm map bị che. Không tính các lượt đỏ này là kết quả nghiệm thu.

![State trên Activity cũ sau khi tiến trình được tạo lại](restored-process.png)

## Tự thử mốc 3

Run project hiện tại hoặc cài `app/build/outputs/apk/debug/app-debug.apk`. Chọn G14/G15, mở Sheet, focus/xóa; chọn thêm H01–H10 và cuộn. Lọc Đôi rồi Bị khóa:0kết quả, vẫn giữ giá; Reset giữ điều kiện/lựa chọn. Xóa lọc trở lại180, xoay dọc/ngang ba lần khi Sheet mở. Mở Chú thích từ trạng thái rỗng và chạm ghế khóa/đã đặt.

Canvas chưa có virtual accessibility nodes cho từng ghế; không tuyên bố TalkBack đầy đủ. Chưa thử điện thoại thật, mọi kích thước màn hình hoặc mọi font scale. Dừng chờ duyệt mốc3 trước công việc kiểm thử/video/đóng gói.
