# T8 — Đặc tả tương tác

Đặc tả này quy định hành vi ứng dụng. Prototype Figma chỉ minh họa các nhánh đại diện; không dùng việc một hotspot chưa được nối làm lý do bỏ chức năng. [Ảnh đầy đủ và 4 flow](screen-index.md).

## Canvas và lựa chọn

| Thao tác | Kết quả |
|---|---|
| Chạm ghế trống, khớp lọc | Toggle ID vào tập lựa chọn; Canvas và Sheet cập nhật cùng nguồn state |
| Chạm ghế đã chọn | Bỏ chọn; không sửa trạng thái gốc |
| Chạm ghế trống ngoài lọc | Không chọn mới |
| Chạm ghế đã đặt / khóa | Không đổi lựa chọn; phản hồi ngắn “Ghế đã được đặt” / “Ghế đang bị khóa” |
| Chạm lối đi / vùng trống | Không chọn ghế |
| Chạm × trên summary gọn | Xóa toàn bộ lựa chọn; giữ bộ lọc và viewport |
| Chạm × của một hàng danh sách | Xóa đúng ID, giữ các ID còn lại |

Các phản hồi không được che hết vùng thao tác; mẫu overlay có thể đóng bằng chạm ngoài và tự đóng sau khoảng 2,2 giây. Không cho trạng thái BOOKED/LOCKED trở thành SELECTED.

Phân biệt tap và drag bằng touch slop; sau pinch hoặc ACTION_CANCEL không phát sinh tap giả. Hit-test đổi tọa độ screen về world và khớp hình ghế, gồm góc bo và ghế đôi.

## Lọc và chú thích

Chip loại Tất cả / Thường / VIP / Đôi và menu trạng thái hoạt động độc lập, kết hợp AND. Đổi loại giữ trạng thái lọc hiện tại; đổi trạng thái giữ loại. “Xóa bộ lọc” đặt cả hai về Tất cả.

Lọc làm mờ ghế không khớp, giữ ngữ cảnh sơ đồ. Ghế đang chọn ngoài lọc vẫn có dấu lựa chọn, có thể bỏ chọn; Sheet luôn chứa toàn bộ lựa chọn và hiển thị số ghế ngoài lọc. Không xóa hoặc tính lại lựa chọn chỉ vì đổi bộ lọc.

Số kết quả dựa trên dữ liệu gốc. Không có kết quả: hiện “Không có ghế phù hợp”, điều kiện hiện hành và hành động xóa lọc. Reset và Sheet vẫn dùng được. Không chặn toàn màn hình bằng empty-state.

Chạm nút **ⓘ Chú thích** cạnh Legend trên màn hình dọc Sheet gọn để mở chú thích đầy đủ gồm tên loại, giá và các trạng thái. Vùng Legend cũng có thể giữ shortcut mở popup; không dùng vùng bấm vô hình làm cách mở duy nhất. Nút rõ nhãn đã được nối vào overlay chú thích từ cả P00 khi chưa chọn ghế. Đóng bằng nút hoặc chạm ngoài; lựa chọn/bộ lọc bên dưới giữ nguyên. Trong Android, dialog/overlay nhận focus phù hợp và nút Back đóng overlay trước.

## Bottom Sheet

| Trạng thái | Nội dung |
|---|---|
| Rỗng | Hướng dẫn chạm ghế trống, tổng 0đ |
| Gọn, có chọn | Mã ghế hoặc tóm tắt khi dài, số đối tượng/số chỗ, giá tổng, Chi tiết và xóa toàn bộ |
| Mở rộng | Danh sách mã/loại/giá, định vị, xóa từng ghế; tổng tiền cố định |
| Danh sách dài | Cuộn bên trong danh sách, không để nội dung tràn khỏi Sheet hoặc phủ tổng tiền |

“Chi tiết” và kéo handle mở Sheet; chevron xuống hoặc kéo handle thu gọn. Các ảnh tham chiếu thể hiện hai vị trí dừng; không cho mở tới mức mất toàn bộ vùng Canvas. Xem tỷ lệ dọc/ngang trong [ui-spec](ui-spec.md).

Khi chỉ còn một ghế, summary và dòng tính tiền chuyển về số lượng 1. Khi xóa hết, về empty-state, không hiển thị mã/giá cũ. Tổng và số chỗ đúng với loại ghế; không hard-code “2 chỗ liền nhau” cho mọi lựa chọn.

Chạm thân hàng trong danh sách gọi focus cho ID đó. Nút xóa là vùng thao tác riêng, không đồng thời kích hoạt focus. Sheet và Canvas không giữ hai tập lựa chọn riêng.

## Focus, pan, zoom và Reset

Focus đưa ghế vào vùng Canvas thực sự nhìn thấy, có tính phần Sheet che, kèm nhấn mạnh tạm thời. Giữ scale hiện tại và không đổi lựa chọn/bộ lọc. Nếu ghế ngoài lọc, dấu lựa chọn/focus vẫn giúp nhận ra vị trí.

Vẽ highlight/pulse bằng bounds của đúng ID sau phép biến đổi world → screen. Nếu vẽ trong world thì dùng cùng Canvas transform với ghế; nếu vẽ trong screen thì đổi bounds trước. Không trộn tọa độ hàng/khối với tọa độ viewport. P07 và Support Focus G15 đã đặt vòng ở layer Cinema Canvas, tránh Auto Layout dịch vòng sang ghế cuối.

Pan có giới hạn; khi bản đồ nhỏ hơn viewport thì căn giữa trục đó. Pinch bám điểm world dưới tâm hai ngón; clamp min/max scale và offset. Không thay pinch bằng nút cộng/trừ.

Toàn cảnh đưa viewport về fit mặc định với chuyển động ngắn; không xóa lọc, lựa chọn hoặc danh sách. Người dùng chạm/kéo trong animation thì hủy animation để tránh tranh chấp.

Khung Vùng trung tâm bao E07–H12 theo danh sách 24 ID trong [data-contract](data-contract.md). Vẽ khung và nhãn bằng cùng world transform với ghế để pan/zoom/Reset/xoay vẫn đúng vị trí; không vẽ đường nối. Guide không tham gia hit-testing, không có hành động chạm, không thay thế trạng thái chọn hoặc vòng focus. Chạm ghế bên trong khung vẫn xử lý như ghế bình thường; chạm nét khung hoặc lối đi không tạo lựa chọn.

Prototype không mô phỏng phép biến đổi liên tục này. Công thức triển khai:

```text
screen = world × scale + offset
world = (screen - offset) / scale
anchorWorld = (focusBefore - oldOffset) / oldScale
newOffset = focusAfter - anchorWorld × newScale
```

## Xoay và khôi phục

Giữ selectedIds, bộ lọc và trạng thái Sheet qua xoay; tính lại viewport/fit theo kích thước mới. Không giữ pixel offset cũ bằng mọi giá. Chuẩn bị khôi phục ID và bộ lọc qua SavedStateHandle; không tạo lại dữ liệu mock ngẫu nhiên.

Trên máy nhỏ/font lớn, ưu tiên nội dung đọc được, tổng tiền và Canvas còn thao tác được. Thay đổi tỷ lệ Sheet khi cần, đồng thời ghi nhận sai khác so với frame tham chiếu.

## Phạm vi prototype

- Flow 01: P00 → G14 → G15 → Sheet mở rộng → xóa một mục / focus; các frame Support duy trì trạng thái đúng.
- Flow 02: P02 → lọc loại, menu trạng thái; Đôi + Bị khóa → P06; chú thích và phản hồi ghế không khả dụng.
- Flow 03: P11 có 12 lựa chọn, danh sách cuộn; thu gọn/mở lại giữ tổng 1.440.000đ.
- Flow 04: màn hình ngang đã chọn và Sheet mở rộng.

Menu trạng thái trong prototype minh họa trên ngữ cảnh Ghế đôi. Một số overlay chi tiết không nối đầy đủ xóa/focus; trong app vẫn phải thực hiện theo các quy tắc bên trên. Back/navigation trên header không mở thêm màn hình nghiệp vụ ngoài phạm vi bài.
