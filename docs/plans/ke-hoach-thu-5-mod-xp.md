# Kế hoạch thử 5 mod cho Throne of Sol 1.1.4 XP Test

Ngày rà soát 16/12/2026. Bản Balance Test đã tích hợp bốn mod đầu. Bỏ qua Epicfied và dừng kiểm thử trang bị theo yêu cầu. Các tiêu chí thử bên dưới là kế hoạch ban đầu, không phải kết quả nghiệm thu. Bản đối chứng là `Eclipse/Throne-Of-Sol-1.1.4/Throne-Of-Sol-1.1.4-XP-test-LOCAL.zip`, Minecraft 1.21.1, NeoForge 21.1.265, Java 21. Đã đối chiếu 108 dự án trong manifest với danh sách CurseForge cục bộ và kiểm tra ba JAR trong overrides. Cả năm tệp dưới đây có bản NeoForge 1.21.1. Khả năng chạy chung cần xác nhận trong game.

## Thứ tự và điều kiện nhận mod

### 1. [Simply Bows 0.1.4](https://www.curseforge.com/minecraft/mc-mods/simply-bows/files/8715244) — ưu tiên

- Pack đã có [Architectury API, Fzzy Config và Simply Tooltips](https://www.curseforge.com/minecraft/mc-mods/simply-bows/relations/dependencies). Kiểm tra yêu cầu phiên bản khi khởi động.
- [Tác giả](https://www.curseforge.com/minecraft/mc-mods/simply-bows) cho biết cung, rune và vật liệu nâng cấp có thể xuất hiện trong rương. Dùng cùng seed và rương chưa mở ở hai bản. Ghi số cung, rune và vật liệu trong 30 rương đầu mỗi bản. Kiểm tra rương nhiệm vụ và quà tân thủ.
- Thử cung thường và cung đặc biệt với Người và Tinh Linh cùng cấp, cùng trang bị, có và không có rune. Kiểm phím R, ngắm, bắn, phù phép, số lần trúng, sát thương và số lần nhận XP khi hạ một mục tiêu. Nếu đồ đầu game vượt phần thưởng chương, điều chỉnh nguồn loot rồi thử lại.

### 2. [Profet’s Timber 2.3.11](https://www.curseforge.com/minecraft/mc-mods/profets-timber/files/9946521) — thử thêm mới

- Không thấy Panda’s Falling Trees trong ZIP đối chứng. Kiểm tra lại nếu profile đích đã cài thêm ngoài pack.
- Thử rìu trên cây tự nhiên, cây trồng, cây sát nhà, mái gỗ chạm lá, cây lớn và cây nằm sát biên vùng bảo vệ. So sánh khi đứng và cúi. Ghi số gỗ trước, gỗ rơi và gỗ nằm lại, độ bền rìu, thời gian tick và lỗi sau khi tải lại chunk.
- [Changelog 2.2.0](https://www.curseforge.com/minecraft/mc-mods/profets-timber/files/9682068) giới thiệu `land_blocks`. Xác nhận lại trong cấu hình 2.3.11. Thử 0% trước, sau đó 20% để giữ hiệu ứng thân cây nằm ngang. Chỉ bật nếu không ghi đè công trình, chặn lối đi, nhân gỗ hoặc làm sai dữ liệu khối do người chơi đặt. Nếu chỉ phần đặt gỗ lỗi, giữ 0%.

### 3. [Profet’s Veinminer 2.2.2](https://www.curseforge.com/minecraft/mc-mods/profets-veinminer/files/9965045) — thay có điều kiện

- Tệp được đánh dấu Beta. Trên bản sao, bỏ `overrides/mods/Simple Vein Miner 1.2 - NeoForge 1.21.1.jar` và cấu hình cũ trước khi thử. [Tác giả](https://www.curseforge.com/minecraft/mc-mods/profets-veinminer) cảnh báo tránh các mod đào dây chuyền khác.
- Mục tiêu giữ cúi mới đào mạch, chỉ quặng tương đương `c:ores`, tắt đào đất/cát và khối tùy chọn. Thử giới hạn 16 khối nếu phiên bản hỗ trợ. Kiểm tra thứ tự phá từng khối ở cả máy chủ và máy khách.
- Thử mạch 1, 8 và 24 khối, hai loại quặng tiếp giáp, cuốc sai cấp, cuốc gần hỏng, Fortune, Silk Touch, quặng mod và biên chunk. Đối chiếu với đào tay bằng cùng loại cuốc. Đo riêng XP vanilla và XP Awakened từ hoạt động phá khối. So sánh Fortune qua nhiều mạch, không yêu cầu từng lượt ngẫu nhiên giống nhau.
- Không chấp nhận nếu phá khối bị khóa, nhân vật phẩm hoặc XP, bỏ qua cấp cuốc hay mất đồng bộ. Khi đóng gói, cập nhật các bước còn ghi hoặc kiểm tra mod cũ tại `landscape/preview.py`, `landscape/audit.py`, `release99.py`, `release100.py` và đường đóng gói từ ZIP nền của `release6.py`. Kiểm tra ZIP cuối để tránh đưa JAR cũ trở lại.

### 4. [Simply Entity Equipment 0.1.0 NeoForge](https://www.curseforge.com/minecraft/mc-mods/simply-entity-equipment/files/8715532) — thử sau cung

**Mục tiêu 70–80% mob vanilla phù hợp cầm vũ khí khác mặc định ngay từ đầu game.** Chọn 75% làm mức thử ở mọi vùng. Tăng sức mạnh trang bị theo chương, giữ nguyên tần suất. 25% còn lại dùng trang bị vanilla bình thường.

| Nhóm sinh tự nhiên | Vũ khí thay thế dự kiến |
|---|---|
| Zombie, Husk, Zombie Villager | Kiếm, rìu, giáo hoặc chùy thường tương thích với AI cận chiến |
| Skeleton, Stray, Bogged | Cung khác cung vanilla, giữ khả năng bắn và hiệu ứng mũi tên |
| Wither Skeleton | Vũ khí cận chiến khác kiếm đá, kiểm tra hiệu ứng Wither |

- Tính riêng theo loài trong vùng có loài đó. Chỉ tính mob thực sự cầm vũ khí thay thế ở tay chính. Không tính thay giáp, phù phép cùng món, mob thụ động, Creeper, nhện hoặc mob thiếu AI dùng trang bị. Tạm giữ nguyên Drowned, Pillager và Piglin cho đến khi thử được đinh ba, nỏ và hành vi đặc thù.
- Theo [tài liệu Simply Entity Equipment](https://github.com/Sweenus/SimplyEntityEquipment), dùng một lần xét `chance = 0.75` cho mỗi nhóm đủ điều kiện rồi chọn một món trong danh sách phù hợp. Tránh nhiều quy tắc chồng nhau trên cùng tay. Xác minh cú pháp với JAR NeoForge 0.1.0. Loại mob kịch bản, NPC, Kael, Hộ Vệ, boss, mob triệu hồi và spawner. Nếu JSON thiếu bộ lọc cần thiết, bổ sung điều kiện ở Sol trước khi bật.
- Chỉ thử đồ phổ thông, không cấp đồ độc nhất. Kiểm kê cung hợp lệ trước khi bật nhóm bắn xa. Nếu chưa đủ cung thường thì bổ sung lựa chọn cân bằng trước khi nghiệm thu. Tắt rơi vũ khí được thay, giữ nguyên XP Sol, giáp và loot khác.
- QA trên ít nhất 500 cá thể tự nhiên mỗi nhóm, ghi số đủ điều kiện, số đổi thực tế và tỷ lệ. Nếu ngoài 70–80%, tăng mẫu rồi rà quy tắc chồng lấn và AI trước khi đổi xác suất. So sánh sát thương, thời gian hạ, XP/phút và kiểm tra trang bị sau khi tải lại chunk. Không dùng lệnh summon để đo tỷ lệ tự nhiên.

### 5. [Simply Swords Epicfied Reforged 0.6](https://www.curseforge.com/minecraft/mc-mods/simply-swords-epicfied-reforged/files/9361731) — thử riêng, chưa đưa vào bản chính

- [Bộ phiên bản tác giả thử](https://www.curseforge.com/minecraft/mc-mods/simply-swords-epicfied-reforged) có Epic Fight 21.17.3.1 và Simply Swords 1.70.2 trùng profile. [Quan hệ bắt buộc cấp dự án](https://www.curseforge.com/minecraft/mc-mods/simply-swords-epicfied-reforged/relations/dependencies) còn liệt kê EDP, Indestructible, Resurrection, WoM Plus, SL Library, SLM Epic Fight và SLM Shader chưa thấy trong pack. Xác minh metadata JAR 0.6 và phụ thuộc bắc cầu trước khi cài. WoM hiện có khác WoM Plus.
- JAR efweaponscompat-1.0.0 hiện có 126 JSON capability Simply Swords, 330 magistuarmory, 42 basicweapons và 25 cataclysm. So sánh chính xác đường dẫn JSON của hai JAR. Không bỏ toàn bộ mod cũ nếu chưa bảo toàn các nhóm còn lại. Mỗi ID trùng cần xác định cấu hình nào thực sự được nạp sau reload.
- Thử từng nhóm trang bị, đồ độc nhất, chuyển R, né, đỡ, stamina, huấn luyện Kael, đánh boss và đồng bộ hai người. Chỉ nhận nếu cải thiện rõ so với bản gốc mà không mất tương thích nhóm khác.

## Quy trình chung và hoàn tác

1. Tạo profile thử riêng từ ZIP đối chứng. Dùng thế giới mới cùng seed, thêm bản sao save cũ để thử đăng nhập lại. Không mở save chính bằng profile thử.
2. Chạy đối chứng rồi thử từng thay đổi độc lập. Riêng trang bị mob thử thêm cùng Simply Bows. Dùng client và server cùng bộ mod, kiểm tra khởi động, đăng nhập, tải lại datapack, chết và hồi sinh, lưu rồi mở lại.
3. Với Timber và Veinminer, kiểm từng khối trong và ngoài vùng bảo vệ của Sol.protectedAt, Builds.canBreak và Courts.reserved. Thử cả chuỗi bắt đầu ngoài vùng đi vào trong. Bất kỳ khối nhiệm vụ bị phá hoặc đặt đè đều loại bản thử.
4. Gộp các mod đạt, chạy lại Sao Thủy, Sao Hỏa và Mặt Trời ở Tiêu chuẩn. Ghi phiên bản, seed, thiết lập, log, XP trước/sau, đồ rơi, thời gian tick và kết quả. Dừng khi có crash, mất dữ liệu hoặc phát thưởng trùng.
5. Phát hành thử bằng ZIP mới, ghim đúng fileID trong manifest, kiểm tra điều khoản từng tác giả và ghi công. Khi lỗi, trở lại profile đối chứng cùng bản sao save trước thử nghiệm. Tránh mở save đã có vật phẩm mới sau khi gỡ mod.
