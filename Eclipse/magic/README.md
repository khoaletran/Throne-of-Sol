# SOL Magic

Bản cho Minecraft 1.21.1 NeoForge. Dùng cùng bản solrpg.jar cho máy khách và máy chủ vì gói tin đồng bộ chiêu đã thay đổi.

Bản này chạy trên NeoForge 21.1.265. Chỉ đặt một bản solrpg.jar trong thư mục mods.

## Điều khiển mặc định

- Nhấn nhanh Tab để đổi sang chiêu đã mở tiếp theo. Giữ Tab để mở vòng chọn nhỏ giữa màn hình, rê theo một trong 5 hướng rồi thả Tab. Mỗi múi rộng 72°, vẫn nhận hướng khi chuột vượt ra ngoài vòng. Trả chuột về tâm để giữ nguyên chiêu. Bộ 4 chiêu có múi Hủy. Alt + số chọn trực tiếp. K → Kỹ năng hiển thị kiểu dùng của từng chiêu.
- Khi dùng Ấn Chuyển Mệnh, rê chuột lên biểu tượng trong màn xác nhận để xem tên bộ có thể nhận. Vòng Ấn lớn xuất hiện giữa màn hình. Máy chủ chọn kết quả và tiêu hao ấn khi xác nhận thành công.
- Ô 4 chuyển dạng Fenrir, Nemea hoặc Roc. Dùng lại để trở về dạng người. Ba ô đầu dùng chung hồi chiêu giữa hai dạng.

## Hóa Thú và Đại Hình

Mỗi lần Hóa Thú cần 50 mana. Fenrir và Nemea tiêu hao 6 mana mỗi giây, Roc tiêu hao 8. Hồi chiêu 20 giây bắt đầu khi tắt. Giữ Space khi hóa Roc để lên cao, thả để lượn hoặc giữ Shift để lượn nhanh. Dùng Bổ Xuống khi đang bay để tăng sát thương theo độ cao.

Cự Thể dùng được cả khi tay trống. Chụp & Đập bắt đạn ở dạng thường, chụp quái khi Cự Hóa. Giữ rồi thả Xung Phong Thiết Giáp hoặc Bá Quốc để tụ lực. Đại Hình duy trì 9 giây sau khi nở, tiêu hao 8 mana mỗi giây. Ba ô giữa tự đổi như sau.

| Ô | Chiêu | Thao tác | Mana | Hồi |
|---|---|---|---:|---:|
| 2 | Xả Hơi Đốt | Nhấn | 28 | 6 giây |
| 3 | Cự Dậm Địa Chấn | Nhấn | 40 | 8 giây |
| 4 | Bá Quốc Tối Thượng | Giữ rồi thả | 64 | 12 giây |

## Hình ảnh

Mở K → Cài đặt để chọn chất lượng hiệu ứng, rung camera và giảm chớp sáng. Menu và lệnh dùng chung cấu hình lưu tại `config/sol-magic-fx.properties`. Khi Cinematic Dialogue cũng dùng K, giữ Shift và nhấn K để mở bảng quản trị.

| Lệnh | Công dụng |
| --- | --- |
| `/solfx low` | Giảm hạt, dư ảnh và tắt rung camera của SOL. Giữ nguyên vùng trúng |
| `/solfx standard` | Dùng mức mặc định |
| `/solfx cinematic` | Tăng chi tiết một số hiệu ứng |
| `/solfx shake` | Bật hoặc tắt rung camera |
| `/solfx fov` | Bật hoặc tắt thay đổi góc nhìn |
| `/solfx flash` | Bật hoặc tắt chế độ giảm chớp, đồng thời giảm hạt và ngừng rung cùng thay đổi FOV của SOL |

Quản trị viên có thể dùng `/solmagic awaken_test roc` để xem hoạt ảnh thức tỉnh mà không đổi năng lực.

## Tài nguyên

Dữ liệu gồm 153 biểu tượng gốc, 127 âm chiêu, 104 lớp âm theo bộ và 9 âm đặc trưng. Model trong `solmodels` dùng atlas màu và lớp phát sáng cộng màu. Có 60 model chứa đủ ba clip `spawn`, `loop`, `impact`. Hộ Linh có `idle`, `attack`, `guard`. Quỹ đạo và vị trí tiếp đất do mã thi triển điều khiển.

Từ thư mục gốc dự án, chạy `python Eclipse/magic/pack_v2_assets.py` khi cần chuyển lại các ZIP gốc, bản vá 3 model và các đợt A, B, C. Script đọc Downloads mặc định và nhận thư mục ZIP qua đối số đầu tiên. Chạy `python Eclipse/magic/master_assets.py` để dựng lại 4 ribbon và 9 âm bổ sung. Script này dùng NumPy, Pillow và imageio-ffmpeg. Các tài nguyên đã chuyển nằm trong `Eclipse/resources` nên khi biên dịch JAR không cần dựng lại.

Chạy `python Eclipse/magic/verify_magic.py --icons ../SOL-Magic-153-Icon-16x16.zip` từ thư mục dự án để kiểm tra hai bản JAR, 153 icon, định dạng âm thanh, mô hình và cấu hình chiêu.

## Thi triển

Vòng thức tỉnh có 22 bộ. Từ Cực, Dị Chất, Luật Ấn và Dời Nợ được giữ trong dữ liệu để tương thích.

| Kiểu | Điều khiển |
|---|---|
| Nhấn | Nhấn C để thi triển ngay. |
| Tụ lực | Giữ C qua các mốc 8, 20, 36 tick. Có thể thả sớm. Tự xả ở 50 tick. |
| Duy trì | Giữ C khi dùng Hàn Phong, Màn Quang, Hội Tụ, Phong Bộ và Trượt Băng. |
| Kéo | Giữ C tại điểm đầu, lia tâm rồi thả. Khe Gãy và Đan Chéo dài tối đa 14 khối. |
| Đổi pha | Nhấn lần nữa để thực hiện pha tiếp theo. |
| Bật/tắt | Nhấn lại để dừng sớm. Hồi chiêu vẫn được tính. |

Mastery lưu riêng từng bộ từ 0 đến 50. Cấp nhân vật quyết định mở chiêu.

Kích Nổ cho phân thân nổ cách nhau 4 tick. Cự Ảnh cao 3,6 khối, hồi chiêu sau khi biến mất. Gọi Linh duy trì bằng 2,5 Mana mỗi giây. Giữ Chốt chuyển giữa bay theo vai và canh gác. Hợp Linh khoác giáp lên người. Khai Kiếm tạo kiếm liên kết. Cự Kiếm Giáng Lâm cắm một lần sau 48 tick.

Địa hình tạm lưu trạng thái khối trước khi đặt. Hệ thống bỏ qua máy và rương, kiểm tra quyền xây và chỉ khôi phục nếu khối vẫn khớp với khối tạm. Sóng Rút dập lửa và chỉ tạo nước ở vị trí được bao kín.


## Kiểm tra hiệu ứng trong sandbox

`python Eclipse/magic/verify_magic.py --jar <đường-dẫn-JAR> --cast-log <log-thử>` kiểm tra một bản JAR và đối chiếu đủ 107 mã chiêu trong log thử tích hợp. Có thể truyền nhiều lần `--cast-log`. Khi bỏ `--jar`, script so sánh hai bản trong pack và dist099.

Hố va chạm chỉ áp dụng trên các khối nền được phép. Trong thời gian chờ hoàn nguyên, việc đào hoặc đặt khối ở ô tạm bị chặn. Tâm Bạo giữ lại phần sàn dưới chân. Khi hết thời gian, hố khép từ viền vào tâm. Nếu một mod hoặc lệnh khác đã thay khối tạm bằng khối mới, SOL giữ thay đổi đó.
