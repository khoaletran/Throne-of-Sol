# CHỈ SỐ RPG, 9 CHỦNG TỘC & TIẾN HÓA (0.9.9)

> Đọc file này khi làm nhiệm vụ về **chỉ số nhân vật, thể lực Epic Fight, cân bằng 9 tộc, tiến hóa 3 cấp, công thức nâng tộc, kích thước nhân vật, lệnh `/sol`**. Không cần đọc `COT-TRUYEN.md` trừ khi sửa lore mô tả tộc.

## 1. Tệp mã nguồn liên quan
- Logic chỉ số, tiến hóa, kích thước, lệnh: `Eclipse/Sol.java`, `Eclipse/SolItems.java`
- Giao diện Hub, chọn tộc, nâng cấp: `Eclipse/Panel.java`, `Eclipse/Choice.java`
- Ngoại hình 3D 3 cấp theo tộc: `Eclipse/RaceVisualLayer.java`, `Eclipse/race/R1T1Layer.java` .. `R9T3Layer.java`, `Eclipse/race/RaceAssets.java`
- Công thức chế tạo vật phẩm nâng tộc: `Eclipse/dist099/overrides/config/paxi/datapacks/eclipse/data/solrpg/recipe/*.json`

## 2. Hệ thống 9 Chủng Tộc & Tiến Hóa
- **9 Tộc:** Người, Điểu Tộc, Người Lùn, Tộc Băng, Thạch Tộc, Triều Tộc, Tinh Linh, Ác Quỷ, Long Tộc.
- **Cân bằng & Nội tại Cấp 3:** Mỗi tộc có ưu/nhược điểm rõ ràng, tổng ngân sách sức mạnh ngang nhau. **Cấp 3 là nội tại tự cường hóa kiểu tộc Người** (tự buff/tương tác chỉ số), **không dùng phép AoE spam**.
- **Tự chế Thánh Vật**. Chọn tộc ở Tu Viện để mở ngay 5 công thức đúng tộc, gồm 3 Thánh Vật và 2 vật phẩm nâng. RelicRecipes kiểm tra tộc trên máy chủ khi ghép trong túi hoặc ở bàn chế tạo. Crafter không được tự động ghép. Không tặng, thu hồi hay cấp lại Thánh Vật khi đổi tộc. Vật phẩm nâng chỉ là nguyên liệu.
- C1 dùng 3 hạt sắt, 1 que và nguyên liệu vanilla đặc trưng. C2 ghép C1 với upg_<slug>_t2, C3 ghép C2 với upg_<slug>_t3. Nhận món cũ theo ID kể cả khi có tên và dữ liệu tùy chỉnh.
- **Tiến hóa trong K**. Ngoài giao tranh, C2 cần vượt Sao Hỏa (td ≥ 30), RPG ≥ 15 và có Thánh Vật C2. C3 cần vượt Sao Thiên Vương (td ≥ 60), RPG ≥ 28 và có Thánh Vật C3. Nếu đã ghép C3 từ sớm, C3 cũng chứng minh đã có C2. Vẫn phải bấm nâng từng cấp. Không tiêu hao Thánh Vật khi nâng. Nội tại theo cấp tộc, không cần cầm món.
- **Nguyên liệu**. 18 công thức vật phẩm nâng tộc dùng toàn nguyên liệu vanilla. C2 có bốn phôi vàng ở góc và kim cương ở giữa. C3 có bốn kim cương ở góc và sao Nether ở giữa. Xem Eclipse/resources/data/solrpg/recipe và Eclipse/quests99.py. Đồng bộ hướng dẫn ở Eclipse/narrative99.py và FTB Quests.

## 3. Kích thước & Thể lực Epic Fight
- **Scale nhân vật:** `Sol.modScale` dùng modifier `solrpg:race_scale` với `AttributeModifier.Operation.ADD_MULTIPLIED_TOTAL` + `p.refreshDimensions()` để nhân sạch với `awakened:scaler_scale` của mod *The Awakening*.
- **Combat Mode (`R`):** `Panel.java` (`PREPARE_MODEL_TO_RENDER`) render theo `player.getScale()`, không nhân đôi scale.
- **Thể lực Epic Fight:** Nối trực tiếp `EpicFightAttributes.MAX_STAMINA` (`25 + v[9]`) và `EpicFightAttributes.STAMINA_REGEN` trong `Sol.java`.

## 4. Lệnh quản trị RPG
- `/solxp <targets> <amount>`: Cộng thẳng EXP nhân vật SOL.
- `/sol race <set|reset> ...`, `/sol tier ...`, `/sol xp ...`, `/sol level ...`, `/sol essence ...`, `/sol upgrade ...`, `/sol stage ...`, `/sol tp <abbey|village|arena>`, `/sol arena rebuild`, `/sol status`.

## XP chiến dịch 1.1.5 RPG Mastery

- SOL lưu cấp và XP nhân vật riêng với XP vanilla và Mastery. Từ cấp L lên cấp tiếp theo cần 50 × L XP (tổng 61.250 XP từ cấp 1 đến 50), tối đa cấp 50. Mỗi lần tăng cấp nhận 3 điểm chỉ số. Giữ cấp đã đạt và dùng XP lẻ đang có để lên cấp theo ngưỡng mới, không tự tăng cấp theo TD hay số thư phụ.
- Nhân Tộc C1/C2/C3 nhận thêm 5/8/10% XP thưởng SOL. Nội tại XP vanilla cũ vẫn tăng 15/25/35%. Không nhân cho Mastery.
- Nhiệm vụ, Hộ Vệ, Chủ Điện, mini boss giữ chìa và lõi dungeon SOL dùng khóa thưởng một lần theo người chơi. Lõi hạng 4/5/6 thưởng 100/180/300 XP. Không phát bù tự động.
- Mob dùng cấp vùng CampaignXp.FLOOR, Hạ Giới cấp 1. Overworld dùng vùng khởi đầu trước TD 2, sau đó dùng chương hiện tại, tối đa Trái Đất. Tạm phân hạng theo HP tối đa tại 30, 50, 100. sol_force ít nhất hạng mạnh, sol_raider ít nhất tinh anh.
- Sea Serpent (iceandfire:sea_serpent) và mob nhóm MONSTER tính theo hạng quái, kể cả khi không triển khai Enemy.
- Động vật trưởng thành thuộc lớp Animal chưa có chủ cho 2 XP RPG khi hạ, trước hệ số Nhân Tộc và spawner. Không áp dụng điểm này cho con non hoặc thú đã thuần có chủ.
- Chỉ người hạ nhận XP mob. Spawner và trial spawner nhân 0,3. Dùng nguồn FinalizeSpawnEvent và chủ sở hữu để loại mob triệu hồi. Mob cũ thiếu dữ liệu nguồn được tính như tự nhiên.

## Bản Balance Test

Công thức ở `Sol.apply`, `HubMana.java`, `Balance.java` và phần xem trước trong `Panel.java`. Nhân vật dùng 3 điểm mỗi cấp, trần 60 mỗi nhánh. Mỗi điểm cho 0,75 HP, 0,40 Công, 0,5 Stamina kèm 0,5% hồi, 1,25 Mana kèm 0,05/s hoặc 0,75 điểm % Ma lực. Máu do Sol quản lý, điểm HP Awakened được đặt về 0 để tránh cộng hai lần. Mỗi đơn vị Ma lực nội bộ ứng với 0,25 điểm %. Stamina cơ bản là 25 cộng thưởng tộc và điểm. Giữ 15% hồi nền của pack.

Khi chuyển hubVersion 3 sang 4, trả lại tổng điểm đã cộng đúng một lần. Cấp và XP cũ được giữ. Sau Kael (TD ≥ 2) có một lần hoàn điểm miễn phí khi ngoài giao tranh, sau đó mỗi lần tốn một mảnh thạch anh tím. Không dùng bản thử trên save chính chưa sao lưu.

Chỉ số chín tộc theo kế hoạch trong docs/plans/KE-HOACH-CAN-BANG-THRONE-OF-SOL.md. Điểu cúi khi rơi để lướt ngắn, ngưỡng giáp nặng thử nghiệm là 15. Mạch Rừng Cổ nhận biết đòn phép qua nguồn sát thương và Mana giảm trong 40 tick gần nhất. Hút máu và thưởng Công cho nhóm tên cùng đích dùng tick làm ranh giới lượt đánh. Cần xác minh riêng các đòn lai và kỹ năng nhiều nhịp.


## 1.1.5 Coop

Tăng 35% sát thương phép trực tiếp được nhận diện trong Balance.spell khi người chơi đánh quái thù địch. Không áp dụng cho PvP. Các nguồn này không cộng thêm hệ số vật lý.

## 1.1.6

Campaign116 lưu sol_earth_progress riêng cho thế giới. Số phiếu cần đạt là 75% làm tròn gần nhất. Mốc đã mở được giữ vĩnh viễn. Sàn cấp theo chương là 1/5/10/15/21/27/33/40/47/50.

## 1.1.10 RC4 · Mastery V2 và XP nhóm (staging)

- Giữ 50 cấp, tổng 2.155 XP và 3 điểm mỗi cấp RPG. Không thưởng gọi kiếm, bật dạng hoặc bấm hụt. Đòn thường cần kiếm liên kết đúng chủ, dạng thú, Cự Hóa, Đại Hình hoặc Hợp Linh.
- Server ghi nhận sát thương thực. Mỗi mục tiêu một nhịp trong 20 tick, tối đa 5 XP hit trong 20 tick. Hạ mục tiêu thay XP hit cuối. Giữ mốc quái 5, thú hợp lệ 2, boss 40, Hộ Vệ 80 và keeper 150. Loại nguồn spawner, trứng, lệnh và thú có chủ khỏi Mastery, giữ ngoại lệ thực thể chiến dịch.
- Mỗi boss lưu UUID người đóng góp trong 1.200 tick từ lần đóng góp gần nhất. Khi boss chết, mỗi người còn kết nối nhận đủ XP RPG theo quy tắc chiến dịch. Mastery yêu cầu đúng năng lực đã tham chiến. Hồi đủ 4 HP bị mất trong giao tranh hoặc giảm đủ 4 sát thương từ quái cho 2 XP, nghỉ 40 tick. Giải hiệu ứng thật cho 1 XP. Không chia pool, không xét đứng gần. Boss hồi đầy hoặc bị loại khỏi thế giới sẽ mất danh sách.
- Di chuyển tối đa 6 XP trong 1.200 tick, không cộng lại tại điểm cách mốc cũ dưới 5 khối. Bay, dạng lớn và Băng Bộ cần 20 khối, dịch chuyển ít nhất 6 khối, Hỏa Bộ và Thiểm Bộ ít nhất 3 khối trong 10 tick.

## Cân bằng chống farm tự nhiên (không dùng trần theo chương)

- **Giữ nguyên đường cong Mastery V2** (`Mastery.cost`, tổng 2.155 XP, không trừ cấp/chiêu save cũ).
- **Mastery XP theo bậc quái (`Mastery.zoneKillBase` / `masteryFactor`):** Quái thường cho XP gốc theo vùng (Hạ Giới `3`, Thủy `4`, Kim `6`, Hỏa `8`, Mộc `11`, Thổ `14`, Thiên Vương `18`, Hải Vương `22`, Trái Đất/End `26`, Mặt Trời `32`). Nhân hệ số theo `delta = mastery - mobTier` (`<= -5`: `×1.25`, `<= 2`: `×1.0`, `3..4`: `×0.5`, `5..6`: `×0.2`, `>= 7`: `0`). Boss/Hộ Vệ không giảm dưới `×0.5`.
- **Giới hạn farm lặp (`Training.java`):** Cộng dồn phần lẻ chính xác (`xpFrac`), mỗi quái thường tối đa `2` lần XP hit (boss `12` lần), XP di chuyển/bay chỉ cấp khi `mastery < 8`.
- **XP RPG quái (`CampaignXp.mob`):** Siết giảm dần theo `delta = level - floor` (`<= -6`: `×1.25`, `<= -3`: `×1.1`, `<= 2`: `×1.0`, `3..4`: `×0.6`, `5..6`: `×0.25`, `7..8`: `×0.1`, `>= 9`: `0`). Boss chương, Hộ Vệ, Mini-boss và FTB Quests giữ nguyên 100% XP thưởng.

### Chuyển dữ liệu năng lực standalone party 22 bộ

Lần nạp người chơi còn giữ Từ Cực, Dị Chất, Luật Ấn hoặc Dời Nợ tạo bản sao cạnh tệp sol_magic/<UUID>.nbt với đuôi .pre22 trước khi lưu thay đổi. Giữ retiredPower, Mastery của từng ID, XP và cấp RPG. Bỏ trang bị bộ cũ, xếp Ấn Chuyển Mệnh vào hàng chờ để chọn lại từ danh sách hoạt động. Không sửa dữ liệu party hay sol-landscape-v1. Quá trình này chỉ xảy ra lúc người chơi nạp dữ liệu trong thế giới đó.


### Cine40 — tiến hóa tộc trong menu K

RaceEvolveEvents theo dõi yêu cầu 41 của menu K trước và sau Sol.tick trên máy chủ. Trong giao tranh yêu cầu bị từ chối. Phim chỉ phát khi cùng tộc, epoch tăng một và cấp tăng đúng một sau kiểm tra gốc. Không phát lại khi chỉ đăng nhập hoặc đồng bộ diện mạo. Chỉ số, vật phẩm, điều kiện tiến hóa, thời gian miễn sát thương và save giữ nguyên.

Gói solrpg:race_evolve_fx mang ID nhân vật, tộc, cấp, seed, cờ chính chủ và cờ xem thử. Phạm vi 48 block cùng dimension cho người xem. Người xem chỉ nhận âm thanh và VFX thế giới. Cần cùng bản mod ở hai phía. Tên lấy từ solrpg.race.<race>.t<tier>.title. Các tộc theo ID 1–9 là Nhân Tộc, Điểu Tộc, Người Lùn, Băng Tộc, Thạch Tộc, Hải Tộc, Tinh Linh, Ác Quỷ và Long Tộc.

Lệnh OP cấp 2 trong thế giới test
- /sol evolvefx <1..9> <2..3> xem riêng một cảnh tiến hóa.
- /sol cine40 chạy thử 22 hệ rồi 18 lần tiến hóa. Mỗi cảnh bắt đầu cách nhau 8 giây. Đứng yên ngoài giao tranh và bật camera ở mức Trung bình hoặc Cao.
- /sol cine40 stop dừng hàng đợi. Di chuyển để thoát camera hiện tại. Các lệnh xem thử chỉ gửi hiệu ứng cho chính người gọi, không cấp sức mạnh hay thay đổi cấp tộc thật.

### Soulslike V2 · ứng viên kiểm thử

Giữ XP lên cấp bằng 45 × cấp, tổng 55.125 XP từ 1 đến 50. Mỗi năng lực giữ bảng 1.980 XP. Khi đang trong trận chiến dịch đầu, Mastery luyện thường tạm nhường cho quỹ 40/80/150. Sát thương năng lực 40%, né/đỡ chuẩn 10%, phá thế 10%, điểm yếu 10%, hỗ trợ/cơ chế 10%, thắng 20%. Hành động dư có thể bù trong mức trần. Lưu mức đã phát theo boss trong PlayerPersisted, khi thử lại chỉ phát phần vượt mốc. Ngoài trận, luyện hệ phụ được ×1,15/1,30/1,50/1,75 ở đỉnh 20/30/40/50, giảm dần trong 10 cấp cuối trước khi bắt kịp.
