# T8 — Checklist triển khai và đối chiếu

Danh sách gốc để đối chiếu thiết kế. Ứng dụng đã được triển khai; kết quả Pass/giới hạn thực tế được quản lý tại [checklist cuối](../test-checklist.md) và [báo cáo kiểm chứng](../testing/final/README.md). Không suy ra trạng thái kiểm thử từ ảnh Figma hoặc từ checkbox lịch sử.

## Nền tảng và dữ liệu

- [ ] Đọc bộ bàn giao từ README thư mục design; sử dụng page final, không dùng bản thử màu.
- [ ] Bật View Binding; giữ Kotlin + XML Views + một Custom Canvas.
- [ ] Thêm màu/dimens/type từ tokens, fonts và assets có nguồn.
- [ ] Sinh 180 ID duy nhất: 72 thường / 90 VIP / 18 đôi; tổng 198 chỗ.
- [ ] Geometry ba khối rộng bằng nhau; hai lối đi thẳng từ A đến K.
- [ ] Dữ liệu gốc 132 trống / 36 đã đặt / 12 khóa; Ghế đôi + Bị khóa trả 0.

## Giao diện

- [ ] Đối chiếu P00, P01, P02: empty, một ghế và hai ghế; không còn thông tin cũ sau xóa.
- [ ] Canvas trực tiếp trên nền, màn hình cong đúng mẫu, nhãn hàng/phân khu rõ.
- [ ] Khung Vùng trung tâm bao đúng 24 ghế E07–H12, không bao hàng D/I hoặc khối trái/phải; nét đứt accent rõ, nhãn sát khung và không có đường nối; không che mã ghế.
- [ ] Pan/Zoom/Reset/xoay giữ khung gắn với world; guide không nhận chạm, không ảnh hưởng lọc/giá/lựa chọn và khác vòng focus nét liền.
- [ ] Zoom vào giữa khu: phân biệt Thường/VIP nhờ dáng ghế và huy hiệu hướng C, không cần thấy nhãn đầu khu; màu trạng thái vẫn nhất quán.
- [ ] Khấc ghế đôi không đi qua mã, gạch, × hoặc mắt nhện.
- [ ] Poster 06 đúng tỷ lệ crop; tên phim, mã ghế và tổng tiền giữ phân cấp T8.
- [ ] Sheet là một vùng vé liền mạch, góc và khoét mép mượt; không xuất hiện vạch/lỗ lệch ở các kích thước.
- [ ] P03/P11: mở rộng, tổng cố định và danh sách dài cuộn riêng.
- [ ] P04–P06, P10, P12–P14: menu/lọc/không kết quả và số lựa chọn ngoài lọc đúng.
- [ ] P07, P08, P08b, P09: focus, phản hồi khóa/đã đặt và chú thích.
- [ ] Vòng focus trùng bounds đúng G14/G15 sau mọi Pan/Zoom, không bị Auto Layout/clip đẩy lệch sang G18.
- [ ] P06: chữ Xóa bộ lọc căn giữa, thông báo ngoài bộ lọc cách hàng chip khoảng 8dp.
- [ ] Từ màn hình chưa chọn ghế, thấy rõ nút Chú thích và mở được popup loại/giá ghế.
- [ ] L00–L02: ngang rỗng/đã chọn/mở rộng, Canvas còn dùng được.
- [ ] Insets, font scaling và vùng chạm control 48dp; nhãn truy cập cho icon; thử TalkBack.

## Hành vi và state

- [ ] Pan tới biên, pinch ở giữa/góc; min/max và chuyển từ hai ngón về một ngón không giật.
- [ ] Hit-test đúng sau Pan → Zoom → Pan; lối đi và góc bo không chọn nhầm.
- [ ] Drag/pinch/cancel không sinh tap giả.
- [ ] Chỉ ghế hợp lệ được chọn; toggle, xóa từng mục và xóa toàn bộ đồng bộ tức thì.
- [ ] Lọc không làm mất lựa chọn; xóa/focus được ghế chọn ngoài lọc.
- [ ] Tổng G14/G15 = 240.000đ; 12 ghế fixture = 1.440.000đ; một ghế đôi = 2 chỗ.
- [ ] Reset chỉ đổi viewport; thao tác mới hủy animation đang chạy.
- [ ] Xoay ít nhất ba lần khi đang lọc, có chọn, Sheet mở; dữ liệu còn đúng.

## Minh chứng sau triển khai

- [ ] Chạy test geometry/transform/hit-test/state có giá trị.
- [ ] Chạy lint và assembleDebug; ghi lệnh, ngày và kết quả thực tế.
- [ ] Chụp ảnh app tại các trạng thái đại diện, so với ảnh Figma; ghi sai khác cần chấp nhận.
- [ ] Kiểm tra cử chỉ trên thiết bị/emulator; ghi rõ môi trường và hạn chế.
- [ ] Cập nhật tiến độ README, nhật ký AI và video ứng dụng chạy thật.
- [ ] Chỉ commit sau khi người dùng đã kiểm tra bộ thay đổi theo yêu cầu hiện tại.
