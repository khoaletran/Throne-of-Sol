# Đối chiếu trước sửa · 0.9.9-alpha

Nguồn đo là dist099/overrides/config/paxi/datapacks/eclipse/data/sol, Routes.java, SolItems.java, Sol.java, wild.py, FTB ch01–08 và COT-TRUYEN.md. Chỉ số i tính từ 0. Bảng ghi gốc O của build/p{i}_*, khoảng ghi khối tương đối đóng X/Y/Z (kể cả air), vị trí đèn cổng X/Z tương đối marker hub, tâm phế tích cũ Overworld X/Z, hậu tố vật phẩm solrpg và mốc td dùng chìa.

Ghi chú sau đối chiếu — trong lúc thử, bản nền được cập nhật riêng với võ đài Kael 35×35 cách trụ làng 300–500 m, lối rơi từ Tu Viện và vị trí đáp trên làng. Patch giữ nguyên mã này, loại ứng viên đền chìa trong vòng 1.024 m quanh làng gần gốc do findNearestMapStructure trả về. Vị trí làng/đáp không được tính lại từ tọa độ phế tích.

|i, làng|dimension và biome cố định cùng ID trừ dòng 7|O|X / Y / Z|đèn|phế tích|hậu tố, td|
|---|---|---|---|---|---|---|
|0 Lò Chuông|sol:thuy|0 80 0|−93..93 / −45..92 / −164..16|−16 −20|384 128|mercury 4|
|1 Bến Hổ Phách|sol:kim|0 96 0|−73..73 / −98..50 / −164..15|16 −20|−480 256|venus 14|
|2 Cồn Đỏ|sol:hoa|0 171 0|−82..82 / −34..56 / −145..21|25 −6|192 −640|mars 24|
|3 Đỉnh Sét|sol:moc|0 86 0|−93..93 / −45..77 / −164..16|21 17|720 430|jupiter 34|
|4 Vành Cát|sol:tho|0 162 0|−84..84 / −44..79 / −162..17|11 28|−820 −320|saturn 44|
|5 Trạm Sương|sol:bang|0 92 0|−92..92 / −40..95 / −161..16|−13 28|−210 920|uranus 54|
|6 Bến Triều|sol:hai|0 96 0|−73..73 / −98..50 / −164..15|−24 14|970 −610|neptune 64|
|7 Vườn Rễ|minecraft:overworld, biome theo seed|1600 88 0|−89..86 / −32..124 / −172..18|−25 −7|−1100 620|earth 74|

## Quy tắc hiện hành cho từng dòng

- Spawn sol:tuvien (0.5,121,7.5), yaw 180, Waystone (3,121,7). Routes.villageExit tìm làng #minecraft:village gần gốc nhất, bán kính 100 chunk, tìm trụ cách tâm mảnh đầu 2..26, Kael theo đích. Không thể thay mọi làng vanilla mà bảo đảm giữ làng này.
- Với B=10i, td B+2..3 dùng seal_* ở Overworld, locate → found{i}, nav{i}, call{i} tại tâm +1Y, warden{i} cách +4X, hạ trong 30 khối → won{i}, key_*. build/r{i} lấy motion_blocking_no_leaves trừ 1, nền 21×21, toàn bộ 21×23×22 (X±10, Y−7..15, Z−10..11), thang nam X±1 Z+11. #r{i} và #hub đủ mới đặt #ready.
- GateKey tay chính khi td=B+4, transit=combat=0 → open{i} → depart{i} → arrive{i} khi #p{i} td=1. Đèn hub Y+3 chỉ báo trạng thái. Routes.retirePlaques dọn bệ tương tác cũ. Dùng chìa lại tại Tu Viện khi đúng chương giai đoạn ≥5 và voyage=0, không giao tranh hoặc chuyển cảnh.
- Routes.prepare chọn làng ở bán kính 1050 quanh O theo RNG người chơi, làm tròn tâm chunk +8, ghi #tr{i}x/y/z. travel/town{i} rộng 15×15, sàn Y=max WORLD_SURFACE, trụ cao hơn sàn 1, chân −15, bốn cửa ±7 và thang tới −16. Chênh cao ≤14, ≥2 hướng khô. Điểm đáp trLand{i}, landX/Z{i} cách (Ox,7) 1500..3000 theo hướng làng ±0,25 rad, kiểm tra 3×3, tối đa 24 lượt. Không có đường lát cố định tới làng. Theo ấn planet_seal_* tới trụ làng rồi đền, chuột phải đổi đích.
- Từ đây cộng O. port{i} (0,1,7), trụ đền (3,1..5,7). Vào từ nam, đi bắc. td B+5..7 lần lượt s{i}_0..2 tại (−26,1,−12), (27,1,−27), (−35,1,−43), trạm phụ _3 (44,1,−8), relic{i} (±16,1,7), X âm với i=0,2,4. Khoan i=2 (−38,1,−43). B+8 ans{i}_0..2 ở X −10/0/10 Y1 Z−59. Giữ operate, device, finish và lời chứng.
- B+9 retry{i} (0,H,−84), court{i} (0,H,−107), H=1 trừ i=1,6 có H=−90. Hai hầm xuống từ Z−69/−71, Y tuyệt đối 77/55/33, khóa X±18 Z−105, down Z−125, thang X3/−3/3 Z−128, đáy tương tác Y6. vault4 (16,1,−96), vault6 (7,−63,−113). Theo bản build thực tế của Thổ, court4 ở Y163. Đánh mini → seal{i} → king → victory{i}, medal_* và td B+10. Đi ngược về Waystone đã kích hoạt, ngoài giao tranh, trTemple{i} khi quay lại đền. victory7 chuyển Tu Viện rồi nhánh Mặt Trời.
- wild/cell 384×384, roll 84..299 mỗi trục, bỏ tâm ±319 quanh gốc và X1280..1920 Z±319 trên Trái Đất. Giữ toàn bộ quy tắc, công trình và độ cao tại vị trí có thể sinh. Sol.protectedAt giữ lõi X±98 Z−180..120 (Trái Đất tới 116), phế tích ±16. Không coi danh sách này là kiểm thử đi bộ.
