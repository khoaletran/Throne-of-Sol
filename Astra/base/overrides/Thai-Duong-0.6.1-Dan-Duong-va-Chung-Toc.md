# Thái Dương 0.6.1 · Ấn Dẫn Đường và Chủng Tộc
Java 1.21.1 · NeoForge 21.1.265. Import nguyên ZIP vào CurseForge. Nên tạo world Survival mới để mod hiện chọn chủng tộc ở đầu game. Nếu thử trên save cũ, hãy sao lưu rồi thử trên bản sao.

## Ấn Dẫn Đường
1. Ở **Overworld**, mở Sổ Hành Hương và chọn **Ấn Dẫn Đường tới boss giữ chìa** (hoặc `/trigger ho_so set 8`).
2. Cầm ấn ở **tay chính** rồi bấm **chuột phải**. Khi tìm được điểm, ấn biến mất, màn hình hiện khoảng cách ngang tính bằng mét. Từ xa có cột sáng dẫn theo hướng đích; đến gần cột sáng đứng ở đúng tọa độ đích. Chat ghi X/Z để đặt waypoint Xaero nếu thích. Cột xa chỉ báo hướng, không phải vị trí cần dừng.
3. Tới đúng di tích và dùng `/trigger ho_so set 22` để gọi boss giữ chìa. Không có dịch chuyển tự động. Hạ boss, về Tu viện mở cổng, sang hành tinh đọc dấu và giải mã rồi mới khiêu chiến Hộ Vệ.
4. Trong hành tinh, dùng `17` để nhận ấn công trình hoặc `18` để nhận ấn làng qua trigger `ho_so`. Ấn phải dùng đúng chương, đúng cõi. Không tìm được đích thì ấn còn nguyên. Có thể tắt waypoint bằng `/trigger ho_so set 23`. Bản đồ giấy Overworld vẫn có làm dự phòng ở `24`.

Với di tích dưới lòng đất, khoảng cách là X/Z, không phải độ sâu. Cột ở trên địa hình có thể bị che nếu đi trong hang.

## Chọn chủng tộc
Dùng [NeoOrigins 2.2.46](https://www.curseforge.com/minecraft/mc-mods/neoorigins/files/10206847). Bản này giữ bốn lựa chọn, không thêm màn chọn lớp phụ, không đổi nơi xuất hiện, không mở tiến hóa theo số quái hạ.
- **Người (Human):** chơi như bình thường, không có nhược điểm tộc.
- **Điểu tộc (Avian):** rơi chậm, tránh sát thương do rơi và có cú bật; xương nhẹ nên ít máu hơn. Không bay tự do.
- **Người Lùn (Dwarf):** nhìn trong tối và giỏi đào, nhưng tầm với ngắn và đào tốn đói hơn. Giữ kích thước nhân vật bình thường để tránh ảnh hưởng góc nhìn khi đánh.
- **Tộc Băng (Frostborn):** có lợi ở vùng lạnh và chống đóng băng, nhưng yếu với lửa. Bỏ cơ chế gây hại chỉ vì vào Nether, hào quang đóng băng và tự trải băng khi bước.
  
Nếu phím kỹ năng trùng Epic Fight hoặc balô, đổi trong **Options → Controls**. Mod có hỗ trợ phần hiển thị nhân vật của Epic Fight; không coi đó là bảo đảm mọi đòn và kỹ năng đã cân bằng.

Luồng 82 nhiệm vụ, quà đầu game và bố cục thế giới vẫn như 0.6.0; tài liệu này thay cho các bước bản đồ dấu đỏ của bản trước.
