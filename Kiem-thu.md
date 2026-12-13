# Nhật ký bàn giao 0.7.0-slice.1
## Phạm vi
Đã thay tuyến 0.6.1 bằng datapack mới, 11 quest, 14 mod, một cõi, một phế tích giữ chìa, một Hộ Vệ và một thư phụ. Chưa phải chiến dịch tám chương. Dùng launcher thử cục bộ Java 21 với tài nguyên client đã cài, profile Lab tách riêng và save mới bằng NBT + Quick Play. Không dùng token tài khoản. Chưa thử thao tác Import trong GUI CurseForge hay Create New World bằng tay. Công cụ thử riêng không đi cùng ZIP chơi.

Các lượt có **lệnh điều khiển trong save thử**, dịch chuyển tới mốc để rút ngắn kiểm tra, gây sát thương bằng lệnh gắn người chơi và trong một số ca đưa vật phẩm vào tay chính. Các thao tác click gửi tương tác client đến entity gần. Không kiểm chứng được đường ngắm chuột tự nhiên ở mọi bệ bằng cách này. Đã chạy cả Creative và Survival. Không có lượt phá đảo Survival liên tục.

| Ca | Quan sát |
|---|---|
| Khởi động | NeoForge 21.1.265 vào client tích hợp, Paxi nạp dimension, FTB đọc 11 quest. Sửa khoảng trắng khiến sol:setup lỗi ở lượt đầu. |
| 24680 | Tám marker, hub Y64, phế tích Y64, lò Y89. WorldEdit //set thảm và //copy, //schem save. Bản dựng chính do function tạo. Mẫu là snapshot khối từ Foundry trước khi đổi chân thang và thêm thảm vào bộ sinh. Save BellWorks riêng có cập nhật. |
| Hội thoại và FTB | Chọn Người bằng trigger. Click hướng dẫn và bàn tập, điểm 1 rồi 2. Có Guard, Roll, Parrying trong túi. Đóng mở lại save giữ điểm 3. Hai lần gọi Claim All qua client, danh sách túi trùng nhau, balô 27 ô + 1 nâng cấp, 8 bánh, 16 đuốc. |
| Chỉ đường | Gọi useItem trong Survival, nav 1, FTB ghi Hạt tro, khoảng cách từ hơn 400 về 7, ảnh cột lửa tại trụ. Chưa có ảnh rõ của đốm hướng xa, chưa đo độ dễ đọc khi HUD mod chồng lên. |
| Mất đồ, chết | Xóa ấn rồi xin lại có 1, chết bằng lệnh rồi respawn về Tu viện, điểm 3, tộc 1, nav 1. Xin lại chìa sau khi xóa có 1. |
| Cổng | Vindicator có tag chết ở phế tích nhận chìa. Móc thường bị từ chối, móc có dữ liệu đúng đưa sang sol:thuy. Kiểm cổng bằng chìa thử tương đương sau khi thử mất đồ. |
| Dấu và sân | Từ chối khi thiếu dấu. Ở sai dimension, gọi hàm đọc đầu không tăng điểm. Ba tương tác đưa tới 8. Sắt sai giữ 8. Đồng gọi Cordon Overseer 300 HP. Thư phụ có thoại. |
| Kết | Hạ boss bằng lệnh damage với player_attack, mốc 10 và lời chứng. Trụ về chuyển về Overworld, Hồi âm đưa tới 11. |
| Giới hạn | Chưa kiểm Guard, parry, Roll trong thực chiến, passive, animation, khiên, tầm với vũ khí, tất cả tộc từ đầu tới cuối, FPS, co-op, mốc 8 và Mặt Trời. |

### Lưu ý kỹ thuật
- Lượt NBT khởi tạo đầu thiếu DragonFight, đã dùng level.dat do game lưu cho những lượt sau. Một lượt khởi tạo dừng trước khi sinh chunk. Đã gặp cảnh báo Epic Fight wooden_sword, lỗi kết nối dịch vụ Epic Fight, log Display thiếu chuỗi dù nhãn hiện. Đã bổ sung alignment. Khi cửa sổ thử chạy ẩn có cảnh báo OpenGL và một ảnh 1 pixel bị loại.
- Phép thử đóng giao diện balô bằng cách gỡ màn hình trực tiếp khiến Sophisticated Backpacks báo lỗi wrapper lúc chết. Cần tách trường hợp này với thao tác đóng container bình thường.
- Không có cơ chế bảo vệ công trình, lọc seed biển, dọn chunk ép tải hoặc khôi phục mọi block bị phá. Có thể mất huy hiệu vật lý khi chết, cờ tiến độ và lời đọc ở bàn vẫn độc lập. NPC có thể chết trong Creative.
- ZIP nguồn gồm bản đã sinh và build.py. Có thể chạy Python 3.11+ từ thư mục giải nén ZIP nguồn (giữ thư mục pack đi kèm) để tái sinh pack. Bảng phiên bản trong nguồn là snapshot JAR cục bộ. Để xem world dựng, giải nén Creative vào saves của một profile riêng đã cài pack. Chép file .schem vào config/worldedit/schematics để dùng //schem load và //paste. 


## Kiểm lại với seed −7301
- World mới tạo từ metadata đã lưu, thay seed, không mang region cũ. Bắt đầu Survival, #ready = 1, đủ tám marker. Hub Y63, di tích Y65, lò Y63, sân Y68. Chọn Điểu tộc, max health trả về 16. Không còn dòng Display entityNot a string ở lượt này.
- Nhận riêng mốc đầu cho đúng 1 backpack, 8 bread, 16 torch. Client vào BackpackScreen. Dùng thao tác đóng container chuẩn rồi thả, thế giới ghi nhận item balô có storage_uuid. Không thấy lỗi wrapper ở lượt này. Chưa kiểm nhặt lại sau khởi động lại.
- Đưa nhân vật sang sol:thuy bằng lệnh ở mốc 2. Dùng ấn trả lời sai cõi, còn đúng ấn ở tay, điểm giữ 2. Dùng lại tại Overworld được 3. Hạ Vindicator không tag ngay cạnh trụ, vẫn 3, không nhận chìa.
- Nhật ký trích trong Minh-chung chỉ lấy các dòng liên quan. Ảnh Tu viện, cột và Overseer là ảnh client ở các thời điểm khác nhau.
