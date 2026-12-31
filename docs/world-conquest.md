# THẾ GIỚI, CẢNH QUAN, PHẾ TÍCH & CONQUEST (0.9.9)

> Đọc file này khi làm nhiệm vụ về **địa hình 8 hành tinh, phế tích lấy chìa, mật độ công trình, dungeon trên trời/dưới đất, hoặc rương & loot**.

## 1. Tệp tài liệu & mã nguồn liên quan
- Cảnh quan 8 hành tinh & kiểm định QA: [`Eclipse/landscape/README.md`](../Eclipse/landscape/README.md), [`Eclipse/landscape/QA.md`](../Eclipse/landscape/QA.md), [`Eclipse/landscape/BASELINE.md`](../Eclipse/landscape/BASELINE.md)
- Định vị & bảo vệ 8 phế tích theo chương: `Eclipse/landscape/Sites.java`, `Eclipse/landscape/Relief.java`, `Eclipse/landscape/Scenery.java`, `Eclipse/landscape/PlanetSurface.java`
- Mật độ công trình, dungeon lưới 1248, 8 Hộ Vệ: `Eclipse/Conquest.java`, `Eclipse/conquest.py`
- Waystone, tuyến đền & dungeon ngẫu nhiên: `Eclipse/Routes.java`, `Eclipse/wild.py`

## 2. Quy tắc bảo vệ save & địa hình
- Thế giới mới tự tạo cờ `sol-landscape-v1` ở thư mục gốc save; **save cũ không có cờ này vẫn chạy chế độ cũ**, không tự tạo/xóa cờ trong save đang chơi.
- Tám phế tích (`r0..r7`) chỉ tìm đất và dựng khi người chơi tới đúng chương (`td = 10i+2` hoặc `10i+3`), tránh làm lag khi mới tạo world.

## 3. Conquest, Phế Tích & Loot
- **Mật độ 6 cấp:** DistrictDensity áp dụng các mốc lọc 300, 500, 700, 1.000, 1.500 và 2.000 block; chỉ lọc ứng viên gốc theo seed và biome, không đổi vị trí hay sinh bù chunk đã khám phá. Các mốc là mục tiêu mật độ, không phải khoảng cách sinh cố định. Kiểm tra ứng viên theo seed giữ khoảng cách tâm tối thiểu 300 block giữa các bộ được quản lý (tăng theo biên ngang bảo thủ của từng họ công trình, bao gồm đường chéo và 32 block đệm), ưu tiên công trình hiếm/lớn. Giữ nguyên làng, stronghold, mansion, monument, ancient city vanilla và các quy tắc loại trừ gốc của mod; không dùng ứng viên giả định sai biome của chúng để chặn boss. Conquest kiểm tra thêm công trình thực tế trong vùng lân cận đã tải trước khi dựng địa điểm mới. Không sửa các công trình đã sinh; các mod ngoài nhóm quản lý và các công trình lớn bất thường cần kiểm thử thực tế. Giữ nguyên lưới 1.248 và cơ chế cờ sol-landscape-v1.
- **Đảo trên trời & Hầm sâu (`fieldsky` / `fielddeep`):** Phân bố theo lưới `GRID = 1248`, chia 3 hạng (**Pháo đài / Thành trì / Huyền thoại**), khóa theo từng dimension hành tinh, có quái canh gác theo đợt (`sol_sealed`), rương theo hạng và Waystone sau khi dọn sạch.
- **8 Phế tích giữ chìa (`r0..r7`):** Đã thiết kế lại theo chuẩn **kiến trúc độc bản V2** (mỗi công trình 1 phong cách mặt bằng, dáng đứng siêu thực và **cơ chế mở khóa riêng**, bỏ khuôn mẫu sân vuông + 2 cầu ngang cũ).
- **6 Cấp rương & Loot:** `conquest.py` sinh `sol:loot_table/conquest/1..6` và 6 Global Loot Modifiers (`sol:bonus_1..6`) gắn thêm phần thưởng vào rương các mod khám phá.

## 4. Thiết kế V2 — Tám phế tích giữ chìa & Cơ chế mở khóa riêng

Mỗi phế tích có **phong cách kiến trúc riêng** và **cơ chế giải ấn khác nhau** trước khi có thể gõ trụ `Lodestone` ở tâm để đánh thức Kẻ Gác Chìa (vẫn giữ nguyên vị trí 8 ổ khóa Tu Viện ở cột cuối):

| STT | Phế tích *(Hành tinh)* | Phong cách kiến trúc V2 (Mặt bằng & Điểm nhấn siêu thực) | Cơ chế mở khóa Hộ Vệ riêng | Ổ khóa Tu Viện (X, Z), Y 124 |
|---:|---|---|---|---|
| **01** | **Lò Chuông Câm** *(Sao Thủy)* | **Gothic Bell Foundry:** Thập giá + 2 buồng bát giác `(±15, -6)`, tháp chuông nhọn `Y+28` treo Chuông Đồng 4 xích | **Nghi lễ nhóm lửa + gõ chuông:** Nhóm lại 2 lò đúc bát giác rồi gõ thẳng vào Quả Chuông Đồng ở tâm | `-16, -20` |
| **02** | **Thánh Đường Hơi Độc** *(Sao Kim)* | **Steampunk Refinery:** Sân tròn 2 tầng + 3 nhánh chữ Y `(±19, ±8)` & `(0, -20)`, 3 ống khói lệch cao `Y+18..25` | **Giải đố thứ tự 1 → 2 → 3:** Vặn 3 van hơi theo đúng thứ tự áp suất Thấp → Trung → Cao; sai sẽ phụt hơi đẩy lùi & reset | `16, -20` |
| **03** | **Thành Lũy Cờ Rách** *(Sao Hỏa)* | **Fractured War Bastion:** Hình thoi bị vết nứt thiên thạch cắt chéo, 2 chòi lệch tầng `(-22,+6)` / `(+20,-10)`, tháp nghiêng & 3 cờ đỏ rách | **Kéo cờ + phá vây phục kích:** Kéo lại 3 cột cờ chiến; mỗi lần chạm sẽ gọi 1 toán lính cát đỏ phục kích, dọn sạch mới mở | `25, -6` |
| **04** | **Điện Tro Sấm** *(Sao Mộc)* | **Faraday Observatory:** Đài bát giác nâng `Y+3` + 2 đảo chéo `(±24, ±10)`, cầu kính tím, 4 trụ chụm đỉnh `Y+28` phóng sét pha lê | **Chạy đua nối mạch (25 giây):** Chạm đảo trụ sét 1 mở đếm ngược 25s → chạy qua cầu kính sang đảo 2 rồi về tâm để khép mạch | `21, 17` |
| **05** | **Lăng Vành Khuyết** *(Sao Thổ)* | **Orbital Necropolis:** Mặt đồng hồ tròn + hành lang lưỡi liềm `(±24, -14)`, 2 vòng đá nghiêng `25°` lơ lửng `Y+11..26` | **Xoay đồng hồ thiên văn:** Chạm 2 bệ xoay (Vòng Ngoài & Vòng Trong) sao cho 2 tia sáng cùng khớp về hướng Đông (vành khuyết) | `11, 28` |
| **06** | **Tu Viện Đêm Trắng** *(Thiên Vương)* | **Twin-Axis Glacial Cloister:** Ngôi sao 6 cánh chia đôi cực Băng/Calcite `(±26, 0)`, mũi băng xiên `30°` + dải Cực Quang | **Vận chuyển 2 cực Lạnh / Ấm:** Lấy Lửa Lam ở cực Băng (Tây) thắp Đài Lam, rồi lấy Lửa Ấm ở cực Calcite (Đông) thắp Đài Bình Minh | `-13, 28` |
| **07** | **Thánh Điện Triều Đen** *(Hải Vương)* | **Inverted Abyssal Vortex:** Hố xoáy ốc chìm `Y-5` + 2 tay xoắn `(±25, ±12)`, 4 thác nước + 6 xương sườn thủy quái | **Biến đổi địa hình (Xả nước):** Hố ban đầu khô cạn; mở 4 cửa xả triều làm 4 thác nước thật đổ xuống ngập đáy hố & sáng đèn biển | `-24, 14` |
| **08** | **Đại Điện Rễ Tù** *(Trái Đất)* | **Hollow World-Tree:** Thân cây rỗng hữu cơ + 5 rễ sao biển `(±28, ±14)`, thân xoắn `Y+32`, tán đỗ quyên rộng & lõi rễ xuyên đỉnh | **Đánh phá 3 Lõi Rễ:** Trụ tâm bị lồng rễ quấn kín; lần theo 5 nhánh rễ tìm & chém vỡ 3 Lõi Rễ phát sáng để phá lồng | `-25, -7` |

Ở Tu Viện, đặt chìa bằng tay chính vào khối lodestone trên bậc vàng có tên hành tinh. Chạm lần hai để khởi hành. Quyền sử dụng được lưu theo tiến trình từng người. Dùng sai chìa không tiêu hao vật phẩm.

### Triển khai và tương thích save

- Tám phế tích lấy chìa nằm ở Overworld. Khi một người chơi đến chặng nhận Ấn, `Sites.java` chọn vị trí theo seed, khảo sát vùng 63 × 63 khối và tìm nền khô phía nam (+Z). Phế tích đã dựng giữ nguyên vị trí và cách mở cũ.
- `Eclipse/shrines.py` tạo từng mặt bằng. Mỗi tick dựng tối đa 210 lệnh xây, sau đó lưu số đợt kế tiếp vào `#v2batch`. Chỉ bật mốc dẫn đường khi đã đặt trụ và điểm tương tác. Dấu `sol_v2` phân biệt công trình mới với sân hai cánh cũ.
- Sau khi dùng Ấn tại phế tích, dùng tay chính bấm vào khối có nhãn. Riêng Lõi Rễ dùng chuột trái. Mỗi cờ Sao Hỏa gọi ba Koboleton của Cataclysm, gồm một tinh anh. Đồng hồ Sao Mộc chạy 500 tick tính cả đường quay về trụ.
- `Eclipse/ShrineTrials.java` lưu tiến độ riêng cho từng người. Nước, lửa và lồng rễ thay đổi chung trong world. Người chơi đến sau vẫn tương tác được tại các vị trí đã thay đổi và phải tự giải ấn để gọi Hộ Vệ.
- Chạy `python -X utf8 Eclipse/check_shrines.py` để đối chiếu vị trí với Java, kiểm tra đường đi từ phía nam, khoảng trống gọi Hộ Vệ và bốn dòng nước. Phép kiểm tra này chỉ xét hình học của bản dựng.


## Bản thử Conquest · Phân bố và phần thưởng
Bảng Eclipse/resources/sol/districts.tsv cung cấp giới hạn dimension cho conquest.py. Các mức lọc lúc chạy nằm trong Eclipse/Conquest.java. Khoảng cách gốc của mod và biome có thể làm công trình thưa hơn mốc lọc. Đảo và hầm giữ lưới 1248 để bảo toàn tâm cũ.
Mỗi cánh có hạng trừ một đợt, lõi có số đợt bằng hạng, mỗi đợt 4–6 quái. Rương Conquest có thêm một lượt chọn vật phẩm theo trọng số. Xem [kế hoạch Anti](qa/ANTI-CONQUEST-QA.md).


## Phong ấn V3 · Bản thử Conquest

Mặt bằng mới đọc từ NBT trong minecraft-builds/shrines. Tên đường dẫn conquest/v2 và nhãn sol_v2 được giữ để tương thích. Bia Cổ Ngữ nằm lệch hai khối bên phải mốc vào phía nam. Phế tích được dựng trước đây không tự thay mẫu. Dùng nhật ký trong K nếu không thấy bia.

Chạm thiết bị để mở đợt canh, hạ toàn bộ quân được đánh dấu rồi chạm lại. Mỗi điểm có 5–8 quân mỗi đợt. Ba phế tích đầu có một đợt mỗi điểm, năm nơi sau có hai. Sao Mộc phải giải phóng cả hai đảo trước khi chạy. Với Sao Hỏa, giành lại cờ thay cho đợt phục kích cũ. Lõi Rễ dùng chuột trái. Trên hành tinh cần đủ ba dấu và giải phóng cả ba thiết bị, mỗi thiết bị hai đợt.

Những người Survival hoặc Adventure cùng bước trong bán kính 64 khối được chia tiến độ. Không yêu cầu cùng FTB Team. Ấn đã phá không đặt lại khi giải sai. Nước và lồng rễ thay đổi chung trong thế giới. Kiểm tra riêng tình trạng công trình cũ đang dựng dở trước khi chuyển phiên bản.

## Tám công trình cuối chương V3

Bộ mẫu độc lập trong `minecraft-builds/planet-bosses-v3`. Mỗi thư mục chứa một NBT Java DataVersion 3465 và `plan.json`. Tọa độ dưới đây là khối lodestone trên mặt sàn tính từ góc nhỏ nhất của mẫu theo X, Y, Z. Vị trí đứng cao hơn một khối. Đường đen trên `review.png` nối các mốc thiết kế, vòng trắng đánh dấu tâm. Hình chiếu đã cắt bớt vỏ ngoài để nhìn vào trong.

| Hành tinh | Tâm sàn | Bố cục |
|---|---|---|
| Sao Thủy | 53,63,64 | Phố chợ dưới cầu, đường lên hai chặng tới sàn treo giữa bốn tháp. |
| Sao Kim | 140,10,87 | Ba dãy xưởng chữ Y dưới mái kính, hội tụ ở giếng áp suất. |
| Sao Hỏa | 173,20,39 | Trại và kho đối bờ, ba cầu ngang, đường gấp vào vách đông. |
| Sao Mộc | 97,99,49 | Ba bệ lệch trục nối bằng sống đá, chênh 40 khối mỗi bậc. |
| Sao Thổ | 222,54,37 | Bảy đảo nối thành cung hở, trận cuối trên đảo tận cùng. |
| Thiên Vương | 94,13,98 | Ba hành lang quanh khoang băng bên trong núi tuyết. |
| Hải Vương | 216,9,25 | Sáu thềm lùi dần, kho, thư viện và hồ trên đường xuống đáy. |
| Trái Đất | 114,81,116 | Đường xoắn trong thân cây dẫn lên chạc phân tám nhánh. |

Dùng công cụ nhập NBT hỗ trợ cấu trúc lớn trong vùng trống của bản sao thế giới. Mẫu chỉ ghi các khối đã đặt. Đá có sẵn sẽ lấp phòng và đường đi nếu chưa dọn thể tích trước khi nhập. Căn mái Sao Kim và đỉnh vách Sao Hỏa với địa hình ngoài mẫu. Mốc lodestone chỉ dùng định vị. Bộ này chưa gắn với sinh công trình, triệu hồi boss hoặc tiến trình nhiệm vụ. Không thay đổi save cũ.

Chạy `rebuild.ps1` tại thư mục V3 trong repo có minecraft-builder-skill và Lodestone. Kiểm tra bằng `python review.py` trên Windows với NumPy, Pillow và Arial. Script đọc trực tiếp bản ghi NBT của runner, kiểm tra một tâm, vùng 27 × 27 cao sáu khối và khả năng tới các mốc qua bốn hướng với bước cao tối đa một khối, khoảng trống ba khối. Mô hình coi mọi block đã ghi là khối đặc, chưa mô phỏng chất lỏng, va chạm thực tế hoặc AI.

## Kiến trúc cuối chương V4 · Bản duyệt độc lập

Xem [thư viện hình](../minecraft-builds/planet-bosses-v4/index.html), [kiểm thử và tọa độ](../minecraft-builds/planet-bosses-v4/QA.md) và [manifest](../minecraft-builds/planet-bosses-v4/manifest.json). Dùng tuyến V3 làm khung, dựng tám hệ kết cấu riêng và chép nguyên bản ghi NBT V1. Khu chiến đấu được bảo toàn từ mặt sàn đến Y+12 theo bán kính từng lõi. Các tệp này chưa được forge.py gọi.

Origin V4 khớp sàn court tại Z −107. Không lấy Lodestone tiền sảnh thay port tại Z 7, không thay marker theo V3. Khi ghép cần xử lý riêng các mốc retry ở Kim và Hải Vương, back ở Hỏa và s2 ở Thiên Vương và Trái Đất. Giữ nguyên cơ chế shaft của hai hầm, ShrineTrials, cờ sol-landscape-v1 và các save đang chơi. Phạm vi kiểm tra client chỉ là bản sao QA với các mẫu ở vùng riêng trên Overworld.

## Dân làng hành tinh · Sol Citizens 1.21.1

Nguồn nghề, bàn nghề, trang phục và đặc tính trong [citizens.py](../Eclipse/citizens.py). [rpg99.py](../Eclipse/rpg99.py) sinh tám hàm travel/town và xuất datapack Sol-Citizens-1.21.1.zip trong config/paxi/datapacks. Chạy riêng `python Eclipse/citizens.py` để xuất bản bổ sung cho profile 0.9.9 đã có đủ nghề. Dùng một bản datapack trong Paxi.

Mỗi làng có bốn dân làng cấp 2 khi tạo. An làm nghề More Villagers theo bảng. Lâm làm nông dân với thùng ủ, Minh làm giáo sĩ với giàn pha thuốc, Vy vẽ bản đồ với bàn bản đồ. Lính gác là NPC riêng. Trang phục nền dùng kiểu làng có sẵn của Minecraft, kết hợp lớp nghề. Hiệu ứng cấp I không hiện hạt, áp dụng cho cả bốn người.

| Làng | Nghề của An | Bàn nghề | Trang phục | Đặc tính |
|---|---|---|---|---|
| Sao Thủy · Lò Chuông | Thợ mỏ | mining_bench | Savanna | Kháng lửa |
| Sao Kim · Bến Hổ Phách | Hải dương học | oceanography_table | Desert | Kháng lửa |
| Sao Hỏa · Cồn Đỏ | Thợ săn | hunting_post | Desert | Tăng tốc |
| Sao Mộc · Đỉnh Sét | Kỹ sư | blueprint_table | Taiga | Rơi chậm |
| Sao Thổ · Vành Cát | Enderian | purpur_altar | Plains | Rơi chậm |
| Thiên Vương · Trạm Sương | Thợ mỏ | mining_bench | Snow | Kháng sát thương |
| Hải Vương · Bến Triều | Hải dương học | oceanography_table | Swamp | Thở dưới nước |
| Trái Đất · Vườn Rễ | Thợ mộc | woodworking_table | Jungle | Hồi phục |

Sau khi nạp datapack, hàm quét chạy sau một giây rồi mỗi năm giây. Chỉ NPC đã tải có cả tr_citizen và astra_npc, đúng tên gốc gồm hậu tố tên làng và chưa có sol_outfit_v1 mới nhận trang phục và hiệu ứng một lần. Không triệu hồi lại làng, không ghi đè nghề, kinh nghiệm, giao dịch hoặc tên do người chơi đổi. Hiệu ứng có thời hạn vô hạn nhưng không tự cấp lại nếu bị xóa sau khi đánh dấu. Gỡ datapack không hoàn nguyên các NPC đã nhận thay đổi.

## Sinh cảnh hành tinh · solhab 1.1

- Nguồn nằm ở [Eclipse/habitats](../Eclipse/habitats). Chỉ dựng khi nhận NPC gác làng mới hoặc marker cổng mới và công trình đã tạo xong. Không quét sửa làng cũ, không ghi cờ địa hình. Nhà lõi vẫn là 5 × 5 với cửa, giường và bàn nghề cho An, Lâm, Minh, Vy. Sáu lô mở rộng 13 × 17 × 13 chọn không lặp theo seed. Bỏ qua lô bị chắn, ngập hoặc không đủ nền. Xem [phối cảnh](../Eclipse/habitats/review/houses.jpg) và [mặt bằng A/B](../Eclipse/habitats/review/mat-bang.png).
- Bốn rương tiếp tế trong lõi. Sáu lô phụ có lần lượt 1, 2, 3, 2, 4, 2 rương và mỗi lô có một thú hiền theo hành tinh. Tổng tối đa 18 rương khi đủ lô. Treasure.java tìm đường đi bộ từ cổng, tránh trục giữa và sân boss. Mục tiêu mỗi quần thể là 8–12 rương khám phá, 3–4 rương có canh, 2 rương bí mật. Số thực tùy mặt bằng. Lootr vẫn quản lý phần thưởng riêng của người chơi. Marker canh dùng chung, chỉ gọi đủ 4–5 con một lần khi đến trong 16 khối ngoài vùng bảo vệ. Độ khó Peaceful không kích hoạt.
- Wildlife.java (`WildlifeRules.java`, cập nhật 2026-12-31) bổ sung lượt thử mỗi **3 giây (`60` tick)** cho mỗi người chơi sinh tồn đã bắt đầu chiến dịch trên **toàn bộ Overworld** (gỡ giới hạn cũ `1200` khối quanh `(1600, 0)`, vẫn giữ vùng an toàn `refuge`) và **8 hành tinh**. Tách riêng trần trong bán kính `56` khối: **quái thù địch** `14` con ban ngày / `18` con ban đêm (`+3`/đồng đội gần, trần `24`), **thú hiền + phản công** riêng `8` con để không chiếm chỗ quái. Tỉ lệ bốc quái thù địch `55%` ngày / `75%` đêm, sinh theo **tốp `2–3` con** (`12%` kèm 1 Tinh Anh), nâng độ cao cho quái bay (`aerialLift`) và tự động fallback sang quái vanilla cùng hành tinh/biome nếu mod ngoài vắng mặt. Bảng quái phủ đủ **5 mod mob trong gói** (`Cataclysm`, `Ice and Fire`, `Mowzie's Mobs`, `The Aether`, `Twilight Forest` — `6–9` loài mỗi hành tinh/biome), khớp từng hành tinh (`sol:thuy`..`sol:nhat`) và lọc theo **5 nhóm biome thực tế trên Overworld** (sa mạc/tuyết/đầm lầy-rừng rậm/biển-sông/rừng-đồng bằng). Đồng thời `Eclipse/forge.py` nâng `spawners.monster` của 8 biome hành tinh lên bảng nhiều loài khớp chủ đề (`weight 20–75`, `minCount 1–2`, `maxCount 2–4`). Sinh vật phản công ghi UUID người gây sát thương, bỏ mục tiêu sau 200 tick hoặc quá 24 khối.
- Dùng mô hình mod có sẵn. Cá dung nham cần hồ đủ sâu ở Thủy, Kim. Sinh vật biển chỉ được chọn khi có nước thật ở Hải Vương hoặc Thiên Vương. Không thêm nước vào tuyến đi bộ. Bộ V4 populated có 24 rương mỗi công trình. Bốn điểm có quân canh, 10 điểm sinh vật hiền và 10 điểm phản công. Xem hướng dẫn trong minecraft-builds/planet-bosses-v4/POPULATED.md. Các NBT này không tự thay đền chiến dịch.


## V5 · Điện ký ức

gallery5.py đọc populated, tách tám công trình thành mẫu 32³ và ghép vào tám chiều trống sol:arc0…sol:arc7. Tạo theo cột khi người chơi đạt bước tìm dấu, lưu chỉ số cột ở #arcN bell. Giá trị -1 cho phép vào điện từ bệ. Mỗi chiều có tọa độ cục bộ của NBT riêng. Sau ba dấu hiện trường, đưa về Z -54.5 của hành tinh để tiếp tục trên sân gốc. Vị trí retry, back và s2 vẫn thuộc sân gốc. Tám chiều không thay thế địa hình hành tinh. Không gỡ datapack khi nhân vật còn ở trong điện.

## V5 · Bản chín điện

Eclipse/v5sites.py phân bổ lại theo thứ tự chương. Các cột dưới đây là rương, lượt quái chủ động, tinh anh và thủ lĩnh trong chín chiều phụ. Các con số tính cho một lượt hoàn chỉnh, không tính rương gốc, làng, Boss Chủ Điện hoặc sinh vật phản công.

| Điện | Rương | Quái | Tinh anh | Thủ lĩnh |
|---|---:|---:|---:|---:|
| Thủy | 31 | 60 | 5 | 2 |
| Kim | 33 | 65 | 5 | 2 |
| Hỏa | 35 | 80 | 6 | 3 |
| Mộc | 36 | 75 | 6 | 2 |
| Thổ | 38 | 80 | 7 | 3 |
| Thiên Vương | 38 | 85 | 7 | 3 |
| Hải Vương | 42 | 95 | 8 | 3 |
| Trái Đất | 44 | 100 | 8 | 3 |
| Mặt Trời | 44 | 100 | 8 | 3 |
| Tổng | 341 | 740 | 60 | 24 |

Mẫu solar5.mjs tạo 356 phần cho Đài Thiêu Nhật. Trụ solar dẫn đến sol:arc8 trước khi gọi boss. Bốn cánh sử dụng phím vật liệu ở Y 81. Sau khi giải đủ và đến ngai, người chơi trở lại sol:nhat. Không gỡ mod khi có người trong điện. Chỉ dùng thế giới mới để có đủ các điểm bổ sung.

### Đèn Waystone tại cổng V5

Mẫu sol:den_waystone_5x5 lấy từ Den-Waystone-5x5-Datapack.zip, kích thước 5×6×5. Routes đặt Waystone bằng API tại ô (2,1,2). Chín điểm đến theo Eclipse/resources/sol/gates.txt dùng chung cho gallery5 và Routes. Đèn lệch khỏi trục đi bộ, xuất hiện khi người chơi tới gần cổng. Chỉ dịch chuyển vào đúng lượt thử đang mở, sau khi chạm trụ và ra khỏi giao tranh.

Đảo trên trời và Hầm sâu có nền đèn phía đông thang mặt đất, mở khi dọn lõi. Tu Viện, Võ Đài Kael, đền và làng hành tinh ưu tiên mẫu đèn khi đủ chỗ. Giữ trụ đã đăng ký và dùng trụ đơn nếu không đủ khoảng trống. Không thay cờ tiến trình save.
Tám phế tích lấy chìa ở Overworld dùng độ lệch cổng riêng của Sites. Khi đến gần, máy chủ tìm nền đặt đèn ở hai bên cửa, lưu dấu #lamp theo chương, tránh sinh trùng.

### 1.1.0 beta • Sân chính II
V6 đóng gói qua release6.py. Chỉ giữ định nghĩa arc0–8 để thoát save cũ. Giữ mẫu V5 trong nguồn. Không thay hình dáng công trình. Builds.java lưu loại block và tọa độ trong SavedData từng chiều, không ghi UUID. Ai cũng tháo được block người chơi đặt sau nâng cấp. Ngoại lệ bảo vệ vùng máy, điểm gọi và block gốc. Treasure ưu tiên cạnh tường, phải có đường vòng và lối mở rương. districts.tsv quy định khoảng cách đích khi lọc vị trí sinh, không ép các mod có lưới thưa sinh dày hơn.

## Sân II và cơ quan 1.1.1

`Eclipse/court6.mjs` tạo chín mẫu NBT kích thước 9 × 6 × 4. `Mechanisms.place` tìm khoảng trống gần Z −70 hoặc Z 48 ở Mặt Trời, chỉ đặt khi vùng đã tải và không vướng khối hay sinh vật. Marker `bench6_N` ghi vị trí và trạng thái dùng chung. Không tạo điện V5 riêng hay ghi lại cờ địa hình save cũ. Nếu toàn bộ vị trí đều bị lấp, phải dọn chỗ sau bệ.

## Chuẩn bị trước tuyến truyện 1.1.2

Sites.tick chọn một việc mỗi tick máy chủ cho cả thế giới. Yêu cầu đi đã xác nhận được ưu tiên. Khi có giao tranh chỉ chạy trước mỗi 10 tick, khi thời gian tick trung bình trên 55 ms thì chỉ mỗi 4 tick. Một lần xin tối đa 3 ticket chunk mới. Các hàm xây chia theo ngân sách 100 lệnh hoặc khoảng 6.000 khối, một lệnh fill nguyên khối có thể vượt mức. Không cam kết mọi seed đều hết chờ.

* Tu Viện là điểm khởi đầu. Sau khi có tọa độ làng, dựng võ đài Kael, sau đó khảo sát phế tích đầu. Nếu người chơi xong bài trước khi dựng xong thì Routes.point cập nhật pin Hạ Giới mỗi 10 tick.
* Phế tích hiện tại ưu tiên hơn việc dựng sân hành tinh. Khi phế tích xong hoặc khi vào bước đánh Hộ Vệ, dựng sân, làng, trụ và chọn bãi đáp. Ghi điểm bằng #trNspot, bx/by/bz, giữ chunk đáp tạm thời và kiểm tra nền lại trước khi đưa người chơi đi.
* Bệ Tu Viện vẫn cần chìa và lần chạm khởi hành riêng. Rời bán kính 7 block, mất bệ, đổi chiều không gian hoặc chết thì hủy chờ. Trong giao tranh chưa đưa đi.
* Tại hành tinh, nạp sân II, tìm bộ ba manh mối và ba bệ, kiểm tra bệ khoan Sao Hỏa, lắp truyền động và máy tại chỗ. Khi #trNcourt7 đã có, chuẩn bị phế tích tiếp theo. Sau Trái Đất là sân Mặt Trời, gồm điểm đáp, bốn Vọng âm, trụ cuối và thiên bàn.
* #v2building, #v2batch, #sliceR, #slicePN và #pN bell lưu đợt đang dựng. Giữ tọa độ khảo sát đã chốt và các cờ công trình cũ. Không thay sol-landscape-v1. Tọa độ #rxN, #rzN và #v2yN không phải quyền mở khóa. Thế giới legacy giữ quy tắc tạo phế tích cũ.

## Balance Test

`balance_pack.py` và `Loadout.java` giới hạn thay trang bị vào lượt sinh NATURAL của bảy loài vanilla. Xác suất 75% ngoài khu bảo vệ. Chia nhóm theo UUID để không cộng dồn xác suất. Đồ cận chiến sắt, kim cương và netherite theo nhóm chương 1–3, 4–6 và 7–9. Overworld tham chiếu TD người gần nhất trong 128 khối. Loại trừ mob đã gắn tag hoặc có tên tùy chỉnh, không cho rơi đồ thay. Không thay đổi loot nhiệm vụ.

Timber dùng rìu, bảo vệ gỗ người chơi đặt, bật hoạt ảnh và để land_blocks ở 0 để tránh tạo gỗ trên đường đi. Profet’s Veinminer thay Simple Vein Miner, cần cúi, tối đa 16 khối và kiểm tra tag c:ores ở điểm bắt đầu. Vùng đệm kiểm tra trước khi kích hoạt là 32 khối cho cây và 16 cho quặng.

## Frontier Test 1.1.5

- Tu Viện giữ dimension và tọa độ gốc. Hàm build/hub đặt 96 mảnh NBT xen giữa lệnh gọi NPC và điều kiện cũ. Võ đài Kael đặt bằng mẫu NBT cùng móng khảo sát theo seed. Xem [quy tắc xuống làng](combat-training.md).
- Bảy hành tinh từ Sao Thủy tới Hải Vương có thêm trạm Jigsaw sol:frontier/station_0 đến station_6. Mỗi trạm gồm sân và bốn hướng ghép nhà, mỗi hành tinh dùng 12 biến thể. Không thay làng nhiệm vụ.
- Hầm sol:frontier/vault có phòng trung tâm và bốn hướng ghép thư viện hoặc hầm mộ. Đảo sol:frontier/sky dùng nền đá thu nhỏ dần ở Y 184. Các bộ đặt ngẫu nhiên có spacing lần lượt 48, 36 và 56 chunk. Tránh khu trung tâm ±28 chunk theo bộ lọc DistrictDensity khi Sites hoạt động. Chỉ sinh tự nhiên ở chunk mới, không ghi đè công trình đã lưu.
- Giữ cơ chế phế tích có chìa, các điện Hộ Vệ, sân Boss và Mặt Trời theo chương. Không rải ngẫu nhiên NPC cốt truyện, trụ phá ấn hoặc phần thưởng nhiệm vụ. Công trình phụ không cấp tiến trình truyện.


Sites giảm nhịp dựng nền ưu tiên thấp xuống mỗi 2 tick hoặc 8 tick khi trung bình vượt 40 ms, tạm hoãn khi chiến đấu. Lượt di chuyển đang chờ vẫn được ưu tiên. Cập nhật ghim định hướng mỗi giây.

## Hành tinh và khí hậu Coop

Climate.java dùng cùng đồng hồ game cho thời tiết hiển thị và ánh nắng Awakened. SolarLink thay nguồn nắng tự nhiên trong realAmbient và openSunlight, giữ mức tối thiểu của Personal Sun. Hệ số là lựa chọn cân bằng của bản thử, độc lập với đường kính đĩa. Mái che giảm theo ánh sáng trời tại đầu người chơi. Mưa, bụi và chớp là hiệu ứng cục bộ, không sinh sét gây sát thương.

| Vùng | Đĩa | Mây mục tiêu | Hệ số nắng ngoài trời trước thời tiết |
|---|---:|---:|---:|
| Thủy | 3 | 0% | 1 |
| Kim | Quầng | 96% | 0,49 |
| Hỏa | 0,65 | 10% | 0,78 |
| Mộc | 0,2 | 80% | 0,48 |
| Thổ | 0,1 | 17% | 0,45 |
| Thiên Vương | 0,05 | 23% | 0,35 |
| Hải Vương | 0,03 | 87% | 0,28 và bằng 0 dưới Y 88 |
| Vườn Rễ | Vanilla | 42% | Theo giờ và mưa |
| Cõi Mặt Trời | Mép quang miện | 0% mây nước | 1 |

Khi giông Sao Mộc, nhân 0,45. Đợt khí hậu khác nhân 0,7. Vườn Rễ chỉ áp dụng quanh đền Trái Đất, giữ chu kỳ thời tiết Overworld. Sao Thủy có các mảng địa hình bạc mới trên sườn tây bắc ở chunk mới. Không sửa khối đã xây.

Các đền Hộ Vệ chưa chốt tọa độ chọn tâm trong vành 1.000–3.000 m tính theo X/Z từ đá dịch chuyển làng Hạ Giới. Hai tâm phải cách nhau từ 1.000 m. Tránh vùng đền Trái Đất 1.100 m, vùng spawn và gốc 840 m. Giữ kiểm tra địa hình, nước, giao công trình và chunk có người ở. Nếu chưa thấy chỗ phù hợp, thử tiếp trong vành. Không di chuyển đền cũ, không thay cờ landscape.

### Lối mở tạm bằng kỹ năng

Vết Rạch, Xung Phong Thiết Giáp và Bá Quốc dùng TempTerrainManager lưu trạng thái khối trước khi mở lối trong 160 tick. Chỉ tác động lên đất, khối cỏ, đá, đá sâu, cát và sỏi. Bỏ qua khối sát chất lỏng, rương, khối có dữ liệu riêng, vùng cấm xây và vùng bị sự kiện BreakEvent từ chối. Không sinh vật phẩm rơi. Ô bị sinh vật chiếm khi đến hạn sẽ đợi trống mới khép trong lúc chơi. Cơ chế lưu và hoàn nguyên khi dỡ chunk hoặc dừng máy chủ vẫn áp dụng.

## 1.1.6

When Dungeons Arise, Dungeons and Taverns và MSS ưu tiên Trái Đất. Mỗi hành tinh còn lại dùng 3 mẫu theo biome. Áp dụng tại chunk mới, giữ cờ sol-landscape-v1 và tiến trình cũ. Xem regions và content trong Eclipse/release116.py.

## 1.1.7 — Trang bị trong rương khám phá

Eclipse/release117.py tạo sáu Global Loot Modifier trong solrpg.jar. Mỗi bảng loot chỉ nằm trong một hạng. Khi tạo loot lần đầu, hạng 1–6 có xác suất tương ứng 8%, 13%, 19%, 25%, 32%, 40% nhận một món thêm. Rương đã sinh đồ không tự làm mới. Không gắn modifier mới vào bảng quái, quà khởi đầu hoặc nhiệm vụ.

Món thường xuất hiện từ hạng 1, món khá từ hạng 2, món hiếm từ hạng 4. Trọng số nhóm dự kiến là 35% vũ khí, 30% giáp và khiên, 20% phụ kiện, 15% bùa và nhẫn. Mỗi thẻ mở rộng theo các vật phẩm thực sự có trong registry. Nếu thiếu mod, hệ thống bỏ qua vật phẩm tương ứng. Giữ nguyên bảng rương gốc và các bonus_1 đến bonus_6 của Conquest.

## 1.1.8

Bản 1.1.8 dùng solrpg:expedition_gear thay cho sáu modifier finds của 1.1.7. Chỉ thêm tối đa một món từ danh mục SOL vào mỗi lượt đủ điều kiện. Bảng gốc của mod vẫn có thể cấp đồ riêng. Bảng rương kiểu minecraft:chest được nhận diện khi chạy, kèm danh mục công trình cũ, rương SOL, làng và cache của solhab. Rương đặt thủ công hoặc chứa sẵn vật phẩm mà không dùng bảng loot không có lượt quay.

Hạng 1–6 lần lượt có 8%, 13%, 19%, 25%, 32%, 40% cơ hội. Nhà dân hạng 1, lò rèn và đền làng hạng 2. Lượt trúng tiếp tục chọn phẩm chất, sau đó chọn nhóm vũ khí / giáp và khiên / phụ kiện / bùa và nhẫn theo trọng số 35 / 30 / 20 / 15, cuối cùng chọn đều trong nhóm. Xem Finds.WEIGHTS theo phần nghìn. Không thay đổi rương đã sinh đồ.

## 1.1.9

ChestRoll xử lý danh sách sau khi các mod sinh loot. Finds giữ phân hạng công trình và trọng số sáu phẩm chất của 1.1.8. Rương Conquest hạng 1–6 nhắm lần lượt 5–7, 7–9, 9–12, 12–15, 15–19 và 19–23 chồng trước khi Minecraft tách chồng. Rương mod đã có nhiều đồ hơn thì giữ lại đồ gốc. Lượt trang bị có thể cộng thêm nếu đã đủ chồng và còn chỗ. Giới hạn danh sách khi thêm trang bị là 27 chồng. Không tự tạo loot cho thùng trang trí hoặc rương đã mở.

Cơ hội nhận ít nhất một món SOL là 15%, 25%, 35%, 50%, 60%, 70%. Khi trúng, số món phân bố đều từ 1 tới giới hạn 1, 1, 2, 2, 3, 4. Loại món đã có khi chọn. Nếu đầy hoặc thiếu mod cung cấp đồ, số món thực có thể thấp hơn. Không bảo đảm hạng 6 luôn có đồ. Danh mục công nghệ được nhận diện theo mã trong Create, Create Optics, PneumaticCraft. Rương thường lọc 100% ống, cáp và máy nhận diện được, 95% linh kiện, 90% thiết bị. Xưởng cơ khí giữ 60%, hầm mỏ 10%, lò rèn giữ 5% thiết bị và linh kiện. Không lọc quặng, thỏi thô, trang bị bảo hộ, vật phẩm có tên riêng hoặc dữ liệu tùy chỉnh. Rương khởi đầu, bảng nhiệm vụ, bảng quái và khối không thuộc phạm vi.

Đồ bù được chọn theo chủ đề như thực phẩm ở nhà dân, khoáng ở lò rèn, sách ở thư viện, thuốc ở đền, phụ kiện trên đảo bay. Tỉ lệ trong từng nhóm được tính riêng vì cơ hội trang bị do hạng rương quyết định. Vật phẩm gốc của mod khác vẫn có thể xuất hiện ngoài các tỉ lệ này.

## Đại tu Worldgen 8 hành tinh (ngoài Trái Đất)

- **Phân 6 nhóm mật độ & diện tích thật (`Eclipse/Conquest.java`):** Thay `managedSpacing = 1500` và `footprintRadius = 224` cào bằng bằng bảng `Profile(tier, radius, layer)` cho đủ 24 bộ `sol:expedition/*` và các mod khám phá (`300 / 500 / 700 / 1000 / 1500 / 2000b`, bán kính thật `22 / 36 / 52–56 / 84–88 / 132 / 160–190b`).
- **Tách 3 tầng (`SURFACE` / `UNDERGROUND` / `SKY`) & cô lập theo hành tinh:** Đảo bay chỉ chống đè với đảo bay; hầm ngầm chỉ giữ khoảng trống cửa vào `24b` với mặt đất; ứng viên `sol:expedition/<planet>/...` khác hành tinh không chặn nhau.
- **Dự phòng vị trí & hậu kiểm (`Conquest.scan` / `verifyBuilds`):** Thử tối đa 9 vị trí theo vòng xoắn trong ô `1.248` (kiểm tra chunk đã tải, vùng bảo vệ, chất lỏng, độ dốc `<= 5`), chỉ ghi `status = 3` nếu toàn bộ 9 vị trí đều hỏng. Hậu kiểm sau `80–200` tick: có marker thì mở thông 3 block cửa và ghi `status = 2`; thiếu marker thì log và ghi `status = 4` để cho phép thử lại.
- **Datapack mật độ mới:** Sinh bằng `Eclipse/worldgen_overhaul.py` → `Sol-Worldgen-Overhaul-1.21.1.zip` (chỉ chỉnh 24 `structure_set` của 8 hành tinh `thuy/kim/hoa/moc/tho/bang/hai/nhat`, giữ nguyên Trái Đất/Overworld và cờ `sol-landscape-v1`).
- **Loot 6 hạng (`Finds.java`):** Phân hạng tự động các bảng `sol:expedition/*` từ hạng 2 (nhà nhỏ/trại) đến hạng 6 (cung điện/núi lửa/đảo bay lớn).

## Nghi thức sân và Hộ Vệ • nhánh sol-rituals

Bản chiến dịch dùng BossRites, ShrineTrials và Ritual. Ở phế tích V2, nhấn cúi rồi thả tại dấu khắc để ghi nhận chứng cứ trước khi thao tác với công trình. Đền hai cánh cũ không có tọa độ V2 tiếp tục gọi theo datapack cũ. Không di chuyển đền, thay cờ landscape hoặc sinh lại chunk.

Tại hành tinh, Sổ, Bia và Giếng vẫn cấp mốc 5–8. Sau đó dùng gương dưới mái, ảnh hổ phách, quân lệnh hai bờ, dây dẫn trên tia sét, lịch sáu cung, bàn tay đối diện, đèn vực và mạch lá tùy hành tinh. Kim và Hải Vương đi thang qua ba tầng. Mặt Trời dùng bốn Vọng âm và tám di chứng quanh ngai. Vật chứng hiển thị riêng ở công trình, không chiếm túi, không cần rương phụ. Dữ liệu solArchive2_N lưu theo người, chia sẻ phát hiện cho thành viên SolParty có mặt cùng bước. Tiến độ vaultProof chỉ bắt buộc với lượt mới mở hầm. Giữ các mốc đã mở khi thất bại.

### Kiểm thử trên bản sao chiến dịch

- Solo tại từng phế tích V2 và từng sân. Thử gọi sớm, đọc thiếu một dấu, thử sai vật chứng hoặc hướng nhìn rồi sửa, rời và tải lại. Phải giữ dấu đã đọc, chỉ mở khi đủ điều kiện. Kiểm tra hầm Kim và Hải Vương từng tầng, bốn Vọng âm trước vòng ngai.
- Hai người cùng bước trong SolParty đọc hai dấu khác nhau, thử chạm trụ đồng thời. Chỉ một boss được gọi. Người khác bước và người ngoài sân không nhận tiến độ. Thử mất kết nối lúc đếm ngược, chết khi đang đánh và trở lại sau khi cả nhóm gục.
- Tại Thổ, Trái Đất và Mặt Trời kiểm tra ấn sau boss phụ. Gọi lại đúng Chúa Tể, không lặp giải đố. Kiểm tra trúng trong vùng báo, né tại khe và bên ngoài biên, cả máy chủ lẫn máy khách.
- Save cũ đã mở khóa hoặc đang đánh tiếp tục từ mốc lưu. Kiểm tra cờ landscape và rương phụ còn nguyên.

### Soulslike V2 · ứng viên kiểm thử

SoulHunts đăng ký 30 biến thể boss ẩn và 43 mini boss theo 9 vùng, dùng 7 loại mob gốc cùng 5 dạng chiêu bổ sung. Mỗi 2 giây kiểm tra biome và công trình tại vị trí người chơi. Ban ngày ngoài công trình tìm mini boss, ban đêm, khi giông hoặc trong công trình tìm boss ẩn. Đứng trên mặt đất cầm la bàn tay chính, đợi gợi ý rồi giữ cúi. Cần có vị trí trống cách 8 block. Đổi biome hoặc vùng 256 block để đổi biến thể. Biến thể cuối Sao Thổ và Trái Đất có thể xuất hiện theo cặp khi đủ chỗ. Hạ thử thách tại dungeon, pháo đài nhận thêm XP khám phá một lần. Không ghi block, không reset dữ liệu địa hình.

### Loot & Mythic V2 · bản thử fcd4fca2

Tỷ lệ thêm trang bị 15/25/40/60/75/90%. Đồ bù chọn theo nhóm chủ đề công trình 50%, biome hoặc dimension 30%, chung 20%. Giới hạn rương thưởng 1/2/3 ở cấp IV/V/VI khi loot context xác định được người chơi và công trình.

### Mythic V4 · Rương SOL và xem thử bảo kiếm

Rương SOL dùng tỷ lệ cơ bản Mythic 3%, Legendary 5%, Epic 16%, Rare 31%, nguyên liệu/RPG 30%, khoáng sản 15%. Sau 10/15/20/25 lượt liên tiếp trượt Mythic, tỷ lệ lần kế tiếp là 5/8/12/20%. Trượt 29 lần thì lượt 30 chắc chắn ra kiếm. Server lưu caseMythicMisses trong PlayerPersisted, mặc định 0 trên save cũ, reset khi trúng. Mở nhanh cũng tính từng rương. Không truyền số lần trượt cho client.

Chọn đều giữa các kiếm đã mở khóa theo chương của rương và tiến độ người chơi, loại kiếm từng trúng hoặc có trong hành trang và rương Ender tại lúc trúng. Khi đã đủ nhóm mới cho phép trùng. Không quét kho ngoài hoặc ba lô mod.
