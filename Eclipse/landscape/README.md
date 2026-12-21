# Throne of Sol · Cảnh quan tám hành tinh

Đã tích hợp vào dist099 và [bộ cài CurseForge 0.9.9-alpha](../Throne-Of-Sol-099/Throne-Of-Sol-0.9.9-alpha.zip) cho Minecraft 1.21.1 / NeoForge 21.1.265. Xem [mốc trước sửa](BASELINE.md) và [kết quả kiểm tra](QA.md).

Dùng bộ cài đầy đủ khi nhập vào CurseForge. Sol-Landscape-preview.zip chỉ là delta QA đã loại Distant Horizons. Bản phát hành giữ Distant Horizons và Photon trong manifest. Sau khi tạo world mới, cần giữ JAR và datapack cùng phiên bản để định vị phế tích. Quy trình forge.py --crown áp dụng dữ liệu cảnh quan sau khi tạo nhiệm vụ. Chạy release99.py để đóng gói dist099.

## Tám tuyến

Mốc bên dưới ghi X Y Z tuyệt đối. Bảy biome sol là nguồn fixed của từng dimension, giữ nguyên noise settings, surface rule cũ và bổ sung địa hình cục bộ khi Minecraft dựng bề mặt chunk mới. Hành tinh thứ tám dùng Overworld sẵn có. Các tên trong cột đầu là tên Waystone làng.

|Làng|Dimension|Biome|Nguồn cảnh quan dùng thật|Cách tới điểm kiểm tra sau khi chạm trụ làng|
|---|---|---|---|---|
|Lò Chuông|sol:thuy|sol:thuy|Sol, hẻm bazan, vách đen chia bậc, lòng cạn uốn lượn|Về 3 81 7, theo trục bắc tới gương ở Z−59, bệ 0 81 −84|
|Bến Hổ Phách|sol:kim|sol:kim|Sol, thềm vàng, hốc chứa nước và cây keo thấp ở rìa|Về 3 97 7, qua van, xuống Z−71, khóa ba tầng, bệ 0 6 −84|
|Cồn Đỏ|sol:hoa|sol:hoa|Sol, sóng đá đỏ, rãnh, túi băng nén|Về 3 172 7, khoan −38 172 −43 cạnh giếng, qua cờ tới 0 172 −84|
|Đỉnh Sét|sol:moc|sol:moc|Sol, đỉnh đá tuf phủ canxit, sườn và hõm sâu, giữ thời tiết cũ|Về 3 87 7, qua ba cột thu sét, bệ 0 87 −84|
|Vành Cát|sol:tho|sol:tho|Sol, gờ sa thạch đồng tâm với cung khuyết phía đông|Về 3 163 7, khớp vòng, bệ 0 163 −84, nhánh vault4 −16 163 −96|
|Trạm Sương|sol:bang|sol:bang|Sol, băng xanh, khe hẹp, thông thấp, điểm sáng ấm hai sườn|Về 3 93 7, qua thiên cầu tới 0 93 −84|
|Bến Triều|sol:hai|sol:hai|Sol, vũng biển sâu, rãnh và cột prismarine, nước giới hạn ở hai sườn|Về 3 97 7, cân áp, xuống Z−71 và ba tầng, bệ 0 6 −84|
|Vườn Rễ|minecraft:overworld|Theo seed của Overworld|Terralith 2.6.2 và Sol, cụm sồi sẫm tán nhiều tầng, giữ địa hình nền|Về 1603 89 7, theo X1600 tới kênh nước, bệ 1600 89 −84|

Trụ đền có thể cao hơn 0–4 khối theo Routes.temple. Từ bãi đáp 1.500–3.000 m, theo Ấn Hành Tinh tới làng cách tâm khoảng 1.050 m. Chạm Waystone làng để chuyển hướng tới trụ đền, đi vào từ phía nam. Mỗi đền đọc ba trạm tại các độ lệch X/Z (−26,−12), (27,−27), (−35,−43) so với gốc đền, sau đó mới thao tác ba bệ ở Z−59. Thắng hai lượt boss, kiểm tra huy hiệu, trở ra theo đường cũ và dùng trụ đã kích hoạt ngoài giao tranh. Chương 8 theo chuyển cảnh tự động. Không coi marker port là cổng dịch chuyển tự do.

## Phạm vi bảo vệ

- Chỉ thế giới khởi tạo mới có tệp sol-landscape-v1. Save có thời gian đã chạy hoặc scoreboard hiện hữu được giữ chế độ cũ nếu không có tệp này. Không tự tạo hoặc xóa cờ này trong save đang chơi.
- Lớp cảnh quan chỉ tác động hai bên đền tại 120 < |X−Ox| < 244 và |Z| < 244. Chừa hai dải đi ngang |Z| ≤14 và |Z+114| ≤10. Tách cả trục đứng khỏi nền móng, mái, hầm, sân, khoan, cửa và phòng boss. Làng và bãi đáp không nằm trong miền sửa. Dải ngoài còn cách biên loại trừ tâm công trình wild ở 320 ít nhất 76 khối. Cây nằm trọn chunk và bỏ qua chunk có tham chiếu công trình. Không tạo đường lát mới trên hành trình ngẫu nhiên.
- Bục Tu Viện lấy trụ hiện hữu (3,121,7) làm tâm. Bốn góc đá đen chạm khắc, đèn linh hồn, viền bán khối, chừa bốn lối và ô trụ. Chỉ đặt vào không khí lúc dựng hub mới. Không tạo điểm dịch chuyển mới.
- Tám đền lấy chìa là ngoại lệ duy nhất cho tọa độ. Chọn điểm theo seed quanh giao lưới 384 m trong vành 1.000–3.000 m quanh làng Hạ Giới, cách đền khác ít nhất 1.000 m, lọc độ cao và nước, loại công trình giao hộp, block entity trong vùng và lối thang nam bị chắn. Tránh tâm, spawn, làng mở đầu, vùng đến Vườn Rễ và các đền đã chọn. Ghi #rx0..7, #rz0..7 trong td, dùng cùng tọa độ cho Sol.RUINS, HUD, Ấn, hạt chỉ đường và vùng bảo vệ. Xem tọa độ thử trong QA. Trong thế giới theo seed, #ready chỉ chờ #hub. Tìm đất khi người chơi có td = 10i+2 hoặc 10i+3. Không dựng trước chương sau. Dùng lại mọi phế tích đã có khi mở save. Tốc độ phụ thuộc tìm bãi khô, số chunk tải và seed.
- Cấu hình Simple Vein Miner dùng đúng mục [mining] và [blocks] của bản 1.2, chỉ cho c:ores. Không bật chặt cây dây chuyền. Thử phát sinh ở biên khu bảo vệ vẫn cần kiểm tra thực tế.

## Đối chiếu mod

Đã mở các JAR đúng file ID trong manifest, không đưa tài nguyên của chúng vào patch.

- [Terralith 2.6.2](https://www.curseforge.com/minecraft/mc-mods/terralith/files/8222737) có dimension/overworld và noise_settings/overworld trong data/minecraft. Không định nghĩa sol. Giữ trong profile QA.
- [Tectonic 3.0.28](https://www.curseforge.com/minecraft/mc-mods/tectonic/files/8855043) có pack.mcmeta chọn overlay.terratonic khi NeoForge nạp terralith. Vì yêu cầu loại Terratonic và giữ làng gốc nên không ghép hai JAR trong patch.
- [Tan’s Huge Trees 1.8.0](https://www.curseforge.com/minecraft/mc-mods/tans-huge-trees/files/8026658) đăng ký bước before_plants với neoforge:any. Điều đó không bảo đảm cây thật sẽ mọc ở từng biome hoặc tán không vượt vùng cấm. Không bật toàn cục, dùng cây cục bộ từ khối vanilla.
- [Better Villages 3.3.1](https://www.curseforge.com/minecraft/mc-mods/better-village-neoforge/files/6593297) thay mẫu data/minecraft/structure/village. Làng vanilla gần nhất gắn tuyến Kael, nên giữ mẫu cũ. [Panda’s Falling Trees 0.14.0](https://www.curseforge.com/minecraft/mc-mods/pandas-falling-trees/files/7858908) không được dùng sinh cây, tạm loại vì chưa xác nhận cách ly khỏi khối công trình. Bỏ hai thư viện đi kèm của chúng khỏi manifest thử.
- [Distant Horizons 3.4.1](https://www.curseforge.com/minecraft/mc-mods/distant-horizons/files/10154168) tách khỏi phép đo cơ bản. Photon v1.4 có trong profile gốc, không bật trong phép đo. Không dùng ReTerraForged.
