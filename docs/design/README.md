# T8 — Bộ bàn giao UI/UX

Bản thiết kế được sinh viên lựa chọn ngày 24/11/2026: **T8**, nền ivory, nhấn burgundy, poster 06 của *Spider-Man: Brand New Day*. Đây là bộ tham chiếu thiết kế gốc; ứng dụng đã được triển khai. Xem [ảnh app thật và kết quả kiểm chứng](../testing/final/README.md) để đối chiếu phần triển khai và các điều chỉnh cho màn hình thấp.

Nguồn thiết kế: [page T8 · Final UI UX trên Figma](https://www.figma.com/design/vo0lZ1oZ1qaZWT8BQUBAiR/Mobile?node-id=43-7). [Màn hình chính đã chọn hai ghế](https://www.figma.com/design/vo0lZ1oZ1qaZWT8BQUBAiR/Mobile?node-id=46-68). Bản T8 gốc và các thử nghiệm được giữ nguyên trên các page cũ.

![T8 — chọn hai ghế](screens/portrait/p02-two-selected.png)

## Thứ tự đọc cho người triển khai / agent

1. [Chỉ mục màn hình](screen-index.md): đủ 35 ảnh, node ID, link nguồn và 4 flow prototype.
2. [Thông số giao diện](ui-spec.md): bố cục, typography, components và cách thích ứng kích thước.
3. [Hợp đồng dữ liệu](data-contract.md): phân bố ghế, giá, trạng thái và kết quả lọc.
4. [Đặc tả tương tác](interaction-spec.md): chọn, bỏ chọn, Sheet, focus, pan/zoom và xoay.
5. [Checklist triển khai](implementation-checklist.md): tiêu chí kiểm tra trước khi đánh dấu hoàn thành.
6. [Nguồn assets](../../design-assets/sources.md): poster, SVG và cách sử dụng.

## Nguồn chuẩn và bản lưu offline

Figma là nguồn tham chiếu trực quan. Các đặc tả Markdown trong thư mục này quy định hành vi ứng dụng mà prototype chưa mô phỏng hết. Khi phát hiện mâu thuẫn, ghi lại và thống nhất trước khi thay đổi thiết kế hoặc dữ liệu.

Bản lưu ngày 24/11/2026 gồm:

- 24 ảnh màn hình/trạng thái: 21 dọc, gồm các frame Support, và 3 ngang.
- 4 overlay nền trong suốt: chú thích, chi tiết, phản hồi khóa và đã đặt.
- 7 bảng tham chiếu: foundations, component review, bốn component set và handoff.
- [tokens.json](tokens.json): 15 màu semantic, 5 spacing, 3 radius và 10 kiểu chữ.
- [figma-snapshot.json](figma-snapshot.json): inventory, biến gốc/alias, kiểu chữ, biến thể components, số đo bốn frame đại diện và các liên kết prototype.
- [seat-reference.json](seat-reference.json): đủ 180 ID và bounds tương đối với Canvas ở frame P02.
- [central-zone.json](central-zone.json): khung Vùng trung tâm, 24 ID E07–H12, số đo dọc/ngang và kết quả kiểm tra trên 24 màn hình.
- [export-manifest.json](export-manifest.json): ánh xạ node → file, kích thước frame/ảnh, dung lượng và SHA-256.
- [asset-manifest.json](../../design-assets/asset-manifest.json): 15 SVG, poster 06, 3 file font và 2 giấy phép OFL, kèm nguồn và SHA-256.

Agent không có Figma vẫn có thể đọc toàn bộ tài liệu và ảnh local. Khi có Figma, dùng node ID để lấy thông số chi tiết; không chọn nhầm các page thử nghiệm. Bản JSON là dữ liệu tham chiếu, không phải mã Android hoặc state runtime.

## Giới hạn đã biết

Thêm mục thử nghiệm VIP trong [Component review](https://www.figma.com/design/vo0lZ1oZ1qaZWT8BQUBAiR/Mobile?node-id=44-102): **A / Lounge**, **B / Bọc viền**, **C / Huy hiệu**. Mỗi hướng có 4 trạng thái phóng lớn 1,75× và hàng so sánh với ghế Thường ở 0,4275×. [Ảnh so sánh riêng](components/vip-exploration.png), [metadata](vip-exploration.json). Sinh viên đã chốt C / Huy hiệu: đã áp dụng lên bốn trạng thái VIP của toàn bộ 24 màn hình T8. A/B được giữ làm tài liệu so sánh. Ảnh thử nghiệm riêng được lưu ngoài 35 export bàn giao chính.

Prototype minh họa các nhánh chính, không bao phủ mọi tổ hợp ghế và bộ lọc. Một số thao tác trong overlay chỉ minh họa bố cục. Pinch, pan, hit-testing, tổng tiền tùy dữ liệu và khôi phục trạng thái phải được triển khai và kiểm thử trên Android.

Ảnh xuất có thể bao gồm bóng đổ nên khác kích thước frame 430 × 950 hoặc 950 × 430. Không lấy kích thước PNG làm kích thước layout. Kích thước Figma cũng không được chuyển thành bitmap toàn màn hình: dùng dp/sp, layout linh hoạt và geometry world riêng.

## Kiểm tra bộ bàn giao — 24/11/2026

Đã kiểm tra bằng script: đủ 35 export, 21 file assets/font/giấy phép; kích thước PNG và SHA-256 khớp manifest; 15 SVG đọc được; 180 ID duy nhất, bounds không chồng nhau và nằm trong Canvas tham chiếu. Phân bố component ở P02 là 72 thường / 90 VIP / 18 đôi, trong đó 130 trống, 2 đang chọn, 36 đã đặt và 12 khóa. Các đích prototype trong snapshot tồn tại; không có liên kết NAVIGATE về chính frame nguồn. Không phát hiện link local bị thiếu trong bộ tài liệu.

Đã xem lại ảnh xuất màn hình chính, trạng thái 12 lựa chọn thu gọn và Sheet ngang mở rộng. Đây là kiểm tra bản bàn giao, chưa chạy Gradle, lint hoặc kiểm thử Android.

### Sửa theo góp ý rà soát

- VIP đã chốt hướng C: tựa bo mềm, tay vịn gọn, đệm liền và huy hiệu vương miện; số 14/13 Bold. Phương án viền/vạch góc ban đầu đã được thay thế.
- Đường chia ghế đôi đổi thành khấc ở mép trên để tránh nhãn/icon.
- Nút Xóa bộ lọc căn giữa; sáu thông báo ngoài bộ lọc cách hàng chip 8px.
- Focus G14/G15 lấy tâm/bounds ghế và đặt trực tiếp trong Cinema Canvas; sai số tâm đo được dưới 0,001px.
- Thêm nút có icon và chữ Chú thích bên Legend. Có liên kết mở popup trên 21 frame dọc, gồm P00; ở các frame Sheet mở rộng, hàng Legend có thể nằm ngoài viewport đang clip.

Đã xuất lại đủ 35 ảnh và ảnh so sánh riêng sau khi chốt C, cập nhật snapshot/manifest. Kiểm tra 24 màn hình có 90 VIP mỗi màn, không có lỗi mất mã ghế. Trường vipApproval trong snapshot ghi nhận bản áp dụng. Hình học component và kết quả kiểm tra được lưu trong các trường seatComponentGeometry và reviewFixes của snapshot. Các thay đổi này chưa phải kiểm chứng trên Android.

Đã bổ sung khung Vùng trung tâm trên 24 màn hình: khung chứa đủ 24 ghế E07–H12, không chứa thêm ghế ngoài vùng, nhãn không chồng lên ghế. Khung nét đứt màu accent, không tô nền, nhãn nằm sát phía trên và không còn đường nối; dùng chung nhóm tọa độ sơ đồ và không có reaction. Đã xuất lại 24 ảnh màn hình bị ảnh hưởng; hướng dẫn triển khai tại ui-spec/interaction-spec.

## Cập nhật bộ bàn giao

Khi sửa thiết kế đã chốt, cập nhật đặc tả, xuất lại những frame/assets bị ảnh hưởng và làm mới manifest/hash. Không lưu URL tải Figma tạm thời vào repo. Chỉ cập nhật nhật ký AI theo công việc thực tế; ảnh Figma không phải ảnh ứng dụng đang chạy.
