# Lò chuông • hồ sơ dựng bản thử
## Căn cứ và quyết định
Đối chiếu [NightfallCraft – The Casket of Reveries](https://www.curseforge.com/minecraft/modpacks/nightfallcraft-the-casket-of-reveries) với profile cục bộ cùng tên. Manifest cục bộ ghi The Casket of Reveries 2.2.9.8, Forge 47.4.4, MC 1.20.1 và gợi ý 8192 MB. Đây là bản cài tại máy, chưa đối chiếu hash với ZIP phát hành. Đọc trực tiếp chương xu_zhang có ảnh nền riêng và khóa dịch, shen_mo có 21 dòng task kill và thưởng XP, nightfall_invade-common.toml tách hệ số công và máu Arterius. Những chi tiết ấy không chứng minh nhịp trận hay độ khó. Trang phát hành mô tả cơ chế thu tia lửa và bàn thờ. Không nhập mã, bố cục, tên nhân vật hay asset của họ.

| Hạng mục | A • 1.21.1 NeoForge 21.1.265 | B • 1.20.1 Forge 47.4.4 |
|---|---|---|
| Quest, combat | FTB advancement đọc điểm máy chủ, Epic Fight 21, Awakening | FTB và Epic Fight 20 có tiền lệ ở NightfallCraft. Không xác minh được bản Forge của [The Awakening](https://www.curseforge.com/minecraft/mc-mods/the-awakening/files/10179623) |
| Thế giới, tộc | Paxi, noise gốc + dimension, thuộc tính và hiệu ứng bằng function | Datapack worldgen 1.20, Forge event cho tộc |
| Ấn | custom_data, thống kê used, particle riêng người xem | NBT cũ, cần đồng bộ sự kiện dùng vật phẩm nếu viết mod |
| Dựng và cài | WorldEdit 7.3.8 Creative, CurseForge manifest | WorldEdit nhánh Forge phù hợp 1.20.1, CurseForge manifest |
| Đánh đổi | Có sẵn client, tiết kiệm chuyển phiên bản. Tốn chunk ép tải, actionbar có thể đè HUD | Nhiều ví dụ boss, phải thay mod bắt buộc hoặc port chưa kiểm được |

Chọn A cho thử nghiệm. Phương án mở rộng cùng nhánh là chuyển định vị và trạng thái đấu sang NeoForge event, lưu vị trí bằng SavedData để giải phóng chunk, dùng HUD riêng. Chưa làm vì cần quy trình phát hành JAR bổ sung. Bản gốc trong workspace là 0.6.1. Bộ mới bỏ phụ thuộc owo-lib và Unbound, chưa tái hiện lỗi custom_payload cũ. Không có Waystones, co-op hoặc dịch chuyển tự động đi lấy chìa.

## Bảng dựng
| Mẫu WorldEdit | Cõi, X Z | Hành động |
|---|---|---|
| cloister | Overworld 0 0 | Hành lang tám đèn, hướng dẫn, học, rương, cổng và bàn đọc |
| ruin | Overworld 384 128 | Trụ gọi Vindicator có tag, HP đặt 42. Đánh trong 28 khối |
| pier | Thủy 0 0 | Trạm về, mái che |
| shelter | Thủy 72 24 | Lời bà ghi sổ |
| kiln | Thủy 144 −24 | Lò ba ống khói, khuôn nứt |
| shaft | Thủy 216 16 | Lối chìm từ bắc, chữ dưới sàn |
| post | Thủy 112 88 | Hòm thư và passive Heal I |
| choir | Thủy 304 0 | Ba bệ, Overseer, trụ về. Hạ trong 40 khối |

Chiều cao lấy từ motion_blocking_no_leaves. Nền tuff dày sáu khối, thang ở mép nam. Thế giới dùng eroded_badlands, trưa cố định, nước bốc hơi. Cảnh báo nắng sau khoảng 12 giây, gây 2 điểm sát thương ở giây 25 và mỗi 7 giây tiếp theo, vào mái để đặt lại. Miễn khu sân. Mái đá tự nhiên cũng hữu ích. Tháp đất cao và mặt nước có thể gây chênh cốt theo seed. Chưa có đường lát nối liên tục. Bản schematic dùng //copy khối, không gồm entity. Sao chép chúng không bật nhiệm vụ. Xem các hàm build để biết vị trí tương tác, nhãn và marker.

## Nhịp chiến đấu và lời chứng
Giữ chiêu gốc Overseer (300 HP quan sát lúc gọi). Thêm chu kỳ 120 tick, chuông ở tick 85 khóa điểm chân, 35 tick thoát bán kính 3 trước 5 sát thương lửa. Di chuyển khỏi vùng thay vì giữ Guard. Heal I là sách rẽ nhánh, cần lắp kỹ năng. Chưa đo khung parry, stamina, thế tay phụ hoặc sát thương qua khiên. Chưa lập bảng phân loại đỡ từng chiêu gốc. Mục tiêu lượt sau là xen kẽ nhịp kiếm đỡ được với cú trì hoãn cho parry, để đủ thời gian hồi một Roll trước đợt nóng. Không tuyên bố đã triển khai các pha này.

**Có tiết lộ lời giải.** Theo cách giới hạn hiểu biết người thuật trong [The Moonstone](https://www.victorianlondon.org/etexts/collins/moonstone-0005.shtml), bà giữ sổ chỉ nhìn thấy lúc rót vàng. Khuôn cho biết sắt treo muộn hơn. Bia giới hạn ở chuông đã treo. Trong ba bệ chỉ còn đồng. Từ [tiểu luận của Poe](https://www.gutenberg.org/files/55749/55749-h/55749-h.htm), chọn trước cảm giác bất an khi lời hứa “giữ hộ” trở lại với nghĩa khác. Huy hiệu là bằng chứng Hộ Vệ đã nhường tiếng nói. Chìa chỉ mở đường.

## Khung nối tiếp chưa triển khai
| Chương | Động tác giải mã dự kiến | Lời chứng dự kiến |
|---|---|---|
| Kim | Xoay máng hứng mưa theo vết ăn mòn | Người giữ hộ đem cân cả phần nước đã bốc hơi. |
| Hỏa | Tìm nhịp cờ ngược bão bụi | Các cờ hồi hương đều quay về một mái. |
| Mộc | Nối đất tháp dẫn sét theo vết cháy | Sấm rời tháp khi ông ta đọc tên ta. |
| Thổ | Đọc khoảng trống giữa các vành bóng | Mảnh còn thiếu vừa khít đèn trong Tu viện. |
| Thiên Vương | Đổi hướng buồm theo dải băng đọng | Mỗi lần đèn sáng, một làng quên mất bình minh. |
| Hải Vương | Xả buồng áp theo tiếng vọng | Không tiếng chuông nào quay về. |
| Đất | Ghép mùa cây trong vùng Overworld thật | Hắn định đốt mọi cõi để chỉ mình hắn còn quyền ban ngày. |

Mốc thứ tám chuyển Tu viện sang cõi Mặt Trời, giữ các đèn, bàn và trục cửa. Đi qua kho lưỡi chuông rồi đánh Dẫn Đường, không có khóa thứ chín. Dự kiến toàn bộ 24–32 giờ chính, 42–58 giờ nếu làm nhiều nội dung, trải 1–2 tuần. Chưa đo thời lượng chơi. Bản này chỉ có một Hộ Vệ và một đường phụ, không có các chương còn lại, boss phụ, rồng, trang sức thiết kế riêng hay bản đồ phụ.

## Đối chiếu thực tế
| Tiêu chí | Bản thử | Khoảng trống so với mốc |
|---|---|---|
| Mật độ, tuyến | 6 điểm trong cõi Thủy, 2 ở Overworld | Chưa kiểm nhiều seed hoặc đo mật độ NightfallCraft |
| Thoại và dấu | 3 nguồn và 1 mâu thuẫn, có đọc lại | Chưa có hệ hội thoại tùy biến như mô tả phát hành |
| Combat | Hai trận, một chiêu vùng bổ sung | Chưa có bề rộng như chương shen_mo |
| Loot | Thưởng FTB theo hành động và nhánh thư | Chưa có kinh tế build dài |
| Mở đầu | Chọn tộc, chạm NPC và bàn | Chưa có nền và trình bày riêng như xu_zhang |
| Hiệu năng | Client thử Xmx4G | Chưa đo FPS, TPS hoặc đối chứng RAM. 8 GB của bản kia là khuyến nghị |
