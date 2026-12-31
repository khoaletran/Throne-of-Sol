# CHIẾN ĐẤU, EPIC FIGHT & HUẤN LUYỆN KAEL (0.9.9)

> Đọc file này khi làm nhiệm vụ về **Epic Fight (đỡ/né/thể lực), Kael, võ đài Hạ Giới, hoặc cơ chế chiến đấu boss**.

## 1. Tệp mã nguồn liên quan
- Huấn luyện Kael, võ đài, cân bằng đỡ/né: `Eclipse/TrainingGround.java`
- 8 Hộ Vệ giữ chìa (`sol_keeper`) & sóng quái phong ấn: `Eclipse/Conquest.java`
- Danh sách boss & phase chiến dịch: `Eclipse/crown99.py`
- Hook chỉ số & bảo vệ khu vực: `Eclipse/Sol.java`

## 2. Cân bằng thể lực Epic Fight (`TrainingGround.java`)
- Đăng ký qua `EpicFightEventHooks.Player.CONSUME_SKILL` và `TAKE_DAMAGE_INCOME`:
  - Tiêu hao **Né / Dodge** giảm còn **90%** (`* 0.9f`).
  - Tiêu hao **Đỡ / Guard** giảm còn **85%** (`* 0.85f`).
  - **Parry thành công** hoàn lại **25%** lượng thể lực vừa tiêu tốn cho đòn đỡ đó.

## 3. Võ đài & Huấn luyện Kael (`TrainingGround.java`)
- **Võ đài Dark-Fantasy:** Kích thước `35×35×19` (`buildDarkFantasyArena`), tự động nâng cấp cho save cũ qua `#tr_kael_built = 2`, vùng bảo vệ `±18` quanh tâm võ đài trong `Sol.java`.
- **3 Bài huấn luyện:**
  1. **Đỡ**. Mở epicfight:guard, tự bật chiến đấu và hồi thể lực. Nhìn phân thân, giữ chuột phải với kiếm tương thích để đỡ 3 đòn. Khi ở gần phân thân của chính mình, chuột phải hoặc phím dùng đồ dự phòng kích hoạt phím Guard của Epic Fight. Không gửi gói kael_down hoặc kael_up. Khi Guard đang hoạt động, đòn tập đi qua GuardSkill gốc để Epic Fight chọn tư thế, phản ứng va chạm, âm thanh và chi phí thể lực theo vũ khí. Chỉ ghi điểm kiếm khi nhận BLOCKED hoặc parry từ đúng phân thân. Khiên giữ cơ chế riêng. Đỡ hụt không đẩy lùi.
  2. **Lướt**. Khi đủ 3 lần đỡ, mở epicfight:step và hồi thể lực. Phân thân đứng yên, không đánh. Nhấn [Alt trái] cùng hướng [WASD] 3 lần. Mỗi lần bắt đầu hoạt ảnh lướt tính một lượt. Giữ nguyên kỹ năng đã học từ trước khi tập lại.
  3. **Thực chiến** chỉ yêu cầu hạ phân thân 75 HP. Khi bị đánh trực diện giữa các nhát, Kael có 35% cơ hội phòng thủ, luôn phản ứng nếu bị đánh dồn cách nhau dưới 22 tick và đã hồi phòng thủ. Kael lách khi ở gần hoặc bị ép và có chỗ đáp, nếu không thì đỡ kiếm. Sau đó quét trả rồi trở lại chuỗi cũ. Hồi phòng thủ 52 tick. Không đỡ hoặc né trong lúc lấy đà và suốt 45 tick nghỉ sau liên hoàn.

Chỉ khi máy chủ nạp datapack chiến dịch có `sol:function/learn.mcfunction` mới áp dụng hai giới hạn sau. Mod đơn giữ cơ chế gốc. Thức tỉnh cận tử và dùng Ấn Chuyển Mệnh yêu cầu td ≥ 2 của chính người chơi (hoàn thành Giữ Thế Cùng Kael). Sát thương từ sol_trainer không bao giờ kích hoạt thức tỉnh, kể cả khi tập lại.

Kael bước áp sát giữa các đòn và khóa hướng khi lấy đà. Máy chủ phát LONGSWORD_AUTO1 (chém xuống, dự kiến chạm tick 20) ở bài 1. Mỗi nhát xét một lần trong tầm 3 khối, kiểm tra độ cao và tầm nhìn. Bài 3 luân phiên chém xuống, quét ngang, liên hoàn hai nhát cùng hướng rồi nghỉ 45 tick. Người chơi canh bằng động tác, không có chữ, âm báo hay hạt báo đòn. Kael mới đứng giữa ô trên bục. Cả Kael cũ và phân thân đều kiểm tra mặt va chạm trong 5 khối dưới chân, kể cả cầu thang và phiến đá, không sửa block. Bài 2 cố định vị trí sau khi đặt chân xuống sàn. Mỗi người có một phân thân mang tên mình, ghép bằng UUID phiên tập. Chặn đánh và sát thương chéo kể cả đạn và đòn lan. Chỉ chủ được ghi nhận hoàn thành.

## 4. Tám Hộ Vệ Giữ Chìa (`Conquest.java`)
- Theo thứ tự chương, bản Conquest dùng Kobolediator, Arch-Evoker, The Prowler, Ignited Berserker, Ignited Revenant, Aptrgangr, Deepling Brute và Ender Golem. Arch-Evoker thuộc The Awakening, bảy thực thể còn lại thuộc Cataclysm. Ba tiêu chí cũ vẫn chấp nhận kẻ gác vanilla đã sinh trong save cũ nếu đúng tag và dimension.
- Các boss gắn tag `warden0..7` + `sol_keeper` có BossBar riêng, chia **2–3 phase** (chương 0–3: 2 phase; chương 4–7: 3 phase), HP từ `120` đến `450`, cảnh báo chiêu qua actionbar và 8 cơ chế riêng (sóng chuông, van đèn, húc choáng tường, vệt lửa, cung sáng, trụ ấm, xoáy nước, lõi rễ).
- *Lưu ý:* `Conquest.class` hiện nằm ở bản `--conquest`; kiểm tra `docs/build-release.md` trước khi build bản chính.


## 5. Chín Chủ Điện Hành Tinh (`crown99.py` & `Threat.java`)
- Cơ cấu **6 hành tinh 1 boss tập trung** (trong đó Ch.2 & Ch.7 có sóng vệ binh mở màn 3 quái `cohort{i}`) + **3 hành tinh cao trào 2 tầng** (Ch.5, Ch.8, Ch.9 — Tầng 1 mở ấn trước khi gọi Boss Cuối Cataclysm).
- Vẫn giữ nguyên các tag `keeper0..8` / `keyboss0..8` nên toàn bộ công thức `Eclipse/Threat.java` (`floor={3,7,12,17,23,29,35,41,50}`, độ bền cơ sở `planet={430..3300}`, scale tổ đội `1 / 2.05 / 4.15 / 6.25` và sát thương `1 / 1.10 / 1.30 / 1.50`) được bảo toàn 100%.

| Ch. | Hành tinh | Nhịp đấu | Tầng 1 (nếu có) / Mở màn | Boss Cuối (`keeper0..8`) | HP gốc |
|---|---|---|---|---|---:|
| 1 | Sao Thủy (`sol:thuy`) | 1 Boss | — | `cataclysm:the_harbinger` (Harbinger) | 400 |
| 2 | Sao Kim (`sol:kim`) | 1 Boss + Mở màn | 3 `minecraft:magma_cube` | `cataclysm:netherite_monstrosity` | 450 |
| 3 | Sao Hỏa (`sol:hoa`) | 1 Boss | — | `mowziesmobs:ferrous_wroughtnaut` | 96 |
| 4 | Sao Mộc (`sol:moc`) | 1 Boss | — | `cataclysm:ender_guardian` | 460 |
| 5 | Sao Thổ (`sol:tho`) | 2 Tầng (Hồi II) | `bosses_of_mass_destruction:obsidilith` | `cataclysm:ancient_remnant` | 500 |
| 6 | Thiên Vương (`sol:bang`) | 1 Boss | — | `cataclysm:maledictus` | 540 |
| 7 | Hải Vương (`sol:hai`) | 1 Boss + Mở màn | 3 `cataclysm:deepling` | `cataclysm:scylla` | 580 |
| 8 | Trái Đất (`minecraft:overworld`) | 2 Tầng (Chuyển Hồi III) | `bosses_of_mass_destruction:void_blossom` | `cataclysm:the_leviathan` | 620 |
| 9 | Mặt Trời (`sol:nhat`) | 2 Tầng (Kết thúc) | `mowziesmobs:umvuthi` | `cataclysm:ignis` (Sol-Aureon) | 640 |

## Bản thử Conquest · Tổ đội
`Eclipse/Threat.java` điều chỉnh sự kiện sát thương trực tiếp có nguồn Mob hoặc người chơi trong world bật Sites. Cấp hiệu dụng lấy sàn chương cộng 75% phần vượt sàn của trung bình cấp RPG đã ghi nhận, giữ đỉnh trong trận. Đếm tối đa 12 UUID trên mỗi quái trong bán kính 64 khối khi trao đổi sát thương. Reset khi đã hồi đầy và nghỉ hơn 2400 tick. Mỗi thành viên thêm tăng độ bền boss 105% và sát thương 10% (trần bonus nhóm 65%). Quái thường tăng 7% độ bền và 3% sát thương mỗi cấp sau cấp 1. Bật `-Dsol.audit=true` để ghi SOL_DMG tại bước xử lý trước sát thương. Xem [kế hoạch Anti](qa/ANTI-CONQUEST-QA.md).


## Điều kiện Epic Fight và triệu hồi V3

- **Modpack Throne of Sol** yêu cầu bật chế độ Chiến đấu Epic Fight (mặc định nhấn R) để gây sát thương. Thử cùng đòn khi tắt và bật chế độ, kể cả trường hợp tắt trước khi đạn chạm mục tiêu.
- **Mod SOL đơn lẻ** cho phép gây sát thương bình thường mà không cần nhấn R hay cài Epic Fight. Không áp điều kiện này vào mã chiến đấu dùng chung. Khi kiểm thử bản đơn lẻ, xác nhận mục tiêu mất máu ngay cả khi chưa nhấn R.

Ở cả hai bản, kiểm tra máu thực tế của mục tiêu. Hình ảnh, âm thanh và hồi chiêu chưa đủ để xác nhận sát thương.

Trong modpack, bộ xử lý của Ritual.java kiểm tra isEpicFightMode ở phía server. Đòn tấn công sinh vật và sát thương có nguồn người chơi hoặc chủ sở hữu truy được bị hủy khi tắt chế độ chiến đấu. Nhắc phím theo keybind mỗi 40 tick. Sát thương môi trường không có chủ cần kiểm thử riêng.

Sau khi giải đố, chạm trụ và đứng trong 7 khối suốt 100 tick. Boss xuất hiện, không gây sát thương trực tiếp trong 40 tick đầu. Người có mặt trong 64 khối cùng dimension xem banner. Danh sách xét công chốt khi boss xuất hiện, chỉ nhận Survival hoặc Adventure đúng bước và đúng trạng thái ấn. Tính công theo sát thương gây ra, chịu đòn, đỡ, parry hoặc cấp Regeneration có nguồn cho đồng đội đã tham chiến. Lưu quyền nhận bằng UUID trên scoreboard, phát khi còn đúng bước và sống lại. Người đến muộn không được nhận thưởng chiến dịch. Vật phẩm rơi tự nhiên và thành tựu ngoài mod vẫn theo quy tắc riêng.

## V5 · Chặng cuối chương

Bản thử Conquest dùng Trial5.java và Ritual.java. Sau ba dấu gốc, chạm bệ để vào arc0…arc7. Tìm ba dấu hiện trường và trở lại sân điều khiển. Hai bài bổ sung mỗi hành tinh, ba ở Trái Đất. Các bệ từ tây sang đông ứng với ◆ ● ▲. Chạm một lần để xem đề, các lần tiếp theo nhập đáp án. Sau cùng vận hành cơ quan gốc. Mặt Trời dùng bốn trạm Vọng âm, ba bệ đọc ngược ở Z 58 rồi nghi lễ. Chưa có máy Create.

Giữ sáu chương một Chủ Điện, hai đợt mở màn riêng ở chương 2 và 7, chỉ chương 5, 8, 9 có Kẻ Giữ Ấn trước Chủ Điện. Cái chết trong vùng thử thách cuối khi td tận cùng bằng 8 hoặc 9 thu hồi dấu hiện trường, quyền gọi boss, ấn và trạng thái bệ. Chương 9 dùng td 80. Người chết bị gỡ khỏi danh sách nhận công của boss đang tải. Dọn nhóm gác, boss và hiệu ứng ở vùng đang tải khi không còn người sống cùng bước trong vùng. Chưa có cách ly tổ đội hoặc dọn quái ở chunk chưa tải. Không áp dụng cho phế tích giữ chìa.

## V5 · Đồng bộ lượt chơi

Bản chín điện dùng retry5 để chặn người đã chết quay lại khi đồng đội cùng chương còn trong lượt. Điểm #run5_N ở td tăng khi không còn người đang tham gia, để marker canh gọi lại quái và dọn quái lượt trước khi vùng tải lại. Người ngoài danh sách khi triệu hồi không được gây sát thương trực tiếp lên boss chương. Vòng sáng cách tâm xuất hiện 9 khối khi giao tranh, mỗi cửa sổ có một lần kích hoạt tăng lực và làm yếu đối thủ trong 120 tick.

### Sân chính 1.1.0 beta
Courts.java giới hạn Hộ Vệ theo kích thước phế tích, boss và Kẻ Giữ Ấn theo biên sân từng chương. Khi vượt biên, đưa về vị trí hợp lệ gần nhất đã ghi, dự phòng bằng điểm xuất hiện. Không kéo về tâm ở mốc 18/56. Dùng tag court6_N cho người tham gia cùng chương trong sân. Người gục khi còn đồng đội được giữ công, hồi sinh gần Waystone cửa hoặc điểm dự phòng. Không còn người chiến đấu thì đặt lại phong ấn và bệ. Không thay lớp Kael trong ZIP V6.

Trên sân hành tinh (`Courts.inCourtArea`), `Courts.install()` chặn sinh quái tự nhiên (`NATURAL`, `CHUNK_GENERATION`, `PATROL`, `REINFORCEMENT`) qua `MobSpawnEvent.PositionCheck` và `FinalizeSpawnEvent`, đồng thời `Courts.tick()` dọn mỗi 40 tick các quái thù địch tự nhiên không mang tag chiến dịch/boss/tên riêng/chủ sở hữu (`Courts.isNaturalCourtSpam`) trong vùng `±64×±32×±64` quanh người chơi.

## Võ đài 1.1.2

ArenaPlan dựng trước võ đài từ tọa độ làng Hạ Giới. Lưu tâm #arenaX/Y/Z và con trỏ #arenaStep, khoảng 600 thao tác mỗi đợt, kết thúc trọn cột móng. Chỉ công bố #tr_kael_built sau khi xong. Không thay lớp chiến đấu TrainingGround đã phát hành. Không tự trao Ấn khi dựng xong.

## Balance Test

`Threat.hit` dùng cấp sàn khu vực cho trận Tiêu chuẩn (mode 2) có một người tham gia. Giữ hệ số co-op và các độ khó khác. Trong `TrainingGround`, Người Lùn giảm thêm 10/18/25% chi phí đỡ sau hệ số chung. Kích hoạt Thuận Phong bằng sự kiện né đòn Epic Fight, Bền Bỉ Phường Đúc bằng parry. Không đổi phím R hay điều kiện cổng. Nội tại và thời gian hồi còn lại ở `Balance.java` và `Sol.java`.

## Hệ số vũ khí Balance Test

WeaponBalance.java áp dụng trước giáp. Sát thương gốc lấy trung điểm theo kiếm cùng vật liệu. Không suy đoán cấp vật liệu của đồ độc nhất. Đinh ba đâm dùng mốc kiếm kim cương. Công gốc mỗi điểm là 0,4.

| Nhóm | Gốc | Hệ số Công |
|---|---:|---:|
| Dao găm | 60% | 0,45 |
| Song kiếm | 60% mỗi nhát | 0,35 mỗi nhát |
| Kiếm | 100% | 1 |
| Trường kiếm | 115% | 1,10 |
| Đại kiếm | 147,5% | 1,30 |
| Katana | 90% | 0,75 |
| Tachi | 110% | 1 |
| Rìu một tay | 115% | 1,05 |
| Thương | 95% | 0,90 |
| Đinh ba | 100% khi đâm | 0,95 đâm hoặc 0,75 ném |
| Cung | Theo cung | 0,85 khi kéo đầy |

Song kiếm gồm twinblade, dual_sword hoặc hai tay cầm kiếm nhẹ, dao găm hay katana. Kỹ năng Epic Fight vốn dùng Stamina tốn thêm 15%. Không thêm chi phí cho động tác miễn phí. Cung ghi Công khi bắn, chia đều các tên chung lượt nhả dây. Cung không phát sự kiện nhả dây dùng vận tốc hoặc cờ chí mạng để ước tính và nhóm theo tick. Nhịp đánh, tầm và phá thế phụ thuộc bộ động tác hiện có.

## 1.1.4 Mob Balance

Ở Tiêu chuẩn trong world bật Sites, [bảng Mob Balance](plans/KE-HOACH-MOB-TIEU-CHUAN.md) thay thế công thức tăng theo cấp và số người online mô tả ở trên. Trái Đất tự nhiên giữ cấp 1, HP hiệu dụng ×1 và sát thương thường ×0,65. Quân canh dùng chương của đợt triệu hồi. Threat áp dụng một hệ số cho mỗi nguồn và chỉ tính tổ đội đã giao chiến ở gần. Ba độ khó còn lại giữ công thức cũ. Bật -Dsol.audit=true để xem SOL_DMG theo cả hai chiều, target=player là sát thương nhận bởi người chơi.

## Chọn nền Kael trong Mob Balance

ArenaPlan giữ kiểm tra chunk đã có người ở trên 100 tick trong vùng ±22 khối quanh tâm. Chỉ loại block entity trong vùng này từ Y−24 đến Y+32 để công trình sâu dưới đất không chặn toàn bộ lượt tìm. Giữ tâm và con trỏ khi đang dựng. Ở bước td=1, Routes ẩn ghim Kael khi sân chưa sẵn sàng và hiển thị trạng thái tìm nền hoặc tiến độ mỗi 5 giây. Khi hoàn tất, báo tọa độ và bật chỉ đường. Kael xuất hiện khi tới gần trong phạm vi 96 khối.

## Frontier Test 1.1.5

Khi Sites hoạt động và người chơi đã chọn chế độ, Routes tìm làng từ Tu Viện ở bước 0–1. Khi có mốc làng, Sites ưu tiên dựng sân trước phế tích nền. Chọn trong khoảng 300–500 khối, sau 12 lần tìm chưa được sẽ mở rộng dần tới 1.100 khối. Nếu không có nền an toàn, tiếp tục tìm. Hệ thống giữ mốc làng đã chọn.

Mẫu kael.nbt có 21.363 ô và 13.700 thao tác móng. Đặt tối đa 1.200 bước khi tick trung bình dưới 35 ms, còn lại 600, kết thúc hết cột móng. Giữ định dạng cũ khi #arenaStep đã chạy mà chưa gắn #arenaFormat. Không đụng sân đã hoàn tất. Chỉ báo sẵn sàng sau khi có Waystone ở cổng sân. Kael được gọi ở gần sân theo cơ chế cũ.

Nút xuống làng và nhảy khỏi Tu Viện chờ sân xong rồi tự chuyển nếu còn ở Tu Viện và đã ra khỏi giao tranh. Yêu cầu chờ chỉ tồn tại trong phiên chơi. Waystone chặn thao tác sớm từ Tu Viện về Trái Đất, người chơi chọn lại khi sân xong. Không tự trao Ấn hoặc hoàn thành nhiệm vụ.


## 1.1.5 Coop

Khi kéo cung ở góc nhìn thứ nhất trong chế độ R, Minecraft xử lý hoạt ảnh tay. Bảy cung Simply Bows đã đăng ký có cấu hình cung cho Epic Fight. Khi triệu hồi Hộ Vệ, thành viên đủ điều kiện ở bước 2 trong phạm vi 64 khối có thể cùng tham gia. Người đã được ghi nhận trong trận đủ điều kiện nhận chìa dù không trực tiếp gây sát thương.

Máy chủ chặn đánh trực tiếp và sát thương có thể truy về người chơi khác cùng đội FTB, kể cả tên, phép và thú nuôi có chủ. Kiểm tra thành viên ngay khi nhận đòn. Rời đội sẽ mất bảo vệ. Quy tắc này giữ nguyên tự sát thương, sát thương môi trường và PvP ngoài đội.


Ở bước 8 của tám hành tinh và tại Mặt Trời, hai bệ ngoài tìm sàn nối liền cách tâm ít nhất 16 khối. Di chuyển nhãn và vùng tương tác, hiển thị khối vàng ảo, giữ nguyên khối xây và máy truyền động cũ. Nếu thiếu sàn hoặc đang có đợt lính tại bệ, giữ vị trí cũ. Cộng hưởng của boss keeper đổi hướng 135° mỗi chu kỳ, thử bán kính từ 17 về 5 khối.


## Coop hành tinh

Gear kiểm tra loại item, tag và khả năng NeoForge ở hurtAndBreak. Chặn độ bền cho vũ khí chuyên chiến đấu, giáp, khiên. Cúp, xẻng, cuốc, kéo và dụng cụ vẫn hao bình thường. Rìu chỉ được miễn khi thực hiện hurtEnemy hoặc postHurtEnemy. Timber vẫn gọi đường dùng công cụ. Những mod tự ghi Damage ngoài đường chuẩn cần thử riêng.

## SOL Magic · Âm thanh và hiệu ứng thi triển

- Chạy từ gốc dự án, dùng Python với numpy và imageio-ffmpeg. `python Eclipse/magic/score107.py` tạo 107 OGG mono 48 kHz theo slug trong nhóm awakeningPool, MP3 và mốc thời gian trong SOL-107. Giữ nguyên 20 chiêu dự phòng. `synthesize.py` quản lý lớp âm theo bộ và bỏ qua âm chính của chiêu đang mở.
- Máy chủ xác nhận thi triển qua Motion. SpellMotion dùng ô 1–5, bỏ qua chỉ số hoạt ảnh ngoài danh sách chiêu của thú. Hạt tại nguồn phân theo hướng lướt, cung chém, vòng quanh thân, quạt hoặc trục ngắm. Không lấy vị trí hạt làm vùng trúng.
- Liên Hoàn Linh Quyền và Đạn Tơ Liên Thanh dùng gói NaturalVfx theo nhịp 4 tick. Đạn Tơ dùng ô 3. Giữ một lớp âm trúng theo người tung trong cùng tick. Khe Gãy phát vòng âm khi kéo, dừng khi hủy, thả, hết phiên hoặc đổi thế giới. Vệt kéo dùng cùng tầm lấy điểm 20 khối với máy chủ.
- Tâm Bạo dùng hai biên tại 22 và 44 khối theo V3BodyNuclearSwordServer. Dấu đất tồn tại trong 12 tick nén và 6 tick chờ. Âm nổ gắn với gói wave pha 2. Các thông số này thay cho dự kiến R20 trong tài liệu mỹ thuật cũ.
- Bốn PNG của Bò Sữa dùng tại Linh Trận, Linh Quyền, Tâm Bạo và Khe Gãy. Model Blockbench giữ nguyên. Các biến thể Đại Hình tiếp tục dùng ID âm của chiêu gốc.
- Chạy `python -X utf8 Eclipse/magic/verify_magic.py --sound-log SOL-107/live.log --sound-log SOL-107/retry.log` để kiểm JAR trong pack và dist099, đối chiếu hai log PlaySoundEvent đã thu. Log chỉ chứng minh client yêu cầu phát âm. Khi thay đổi mã cần thu lại log mới để kiểm tra lúc chạy.

### Model D1 của Bò Sữa

- Gói nguồn BO-SUA-SOL-MODELS-D1.zip có thể đặt trong thư mục nguồn khi chạy pack_v2_assets.py. Ba JSON đã bake nằm trong Eclipse/resources/assets/solrpg/solmodels. Atlas và mask 128×128 nằm trong textures/solmagic/models.
- Xé Mồi dùng ham_nanh_fenrir. Vuốt Nặng dùng vuot_su_tu_nemea và một vệt vàng phụ khi bật Standard hoặc cao hơn. MagicScene lấy hướng và tầm từ gói chiêu. Vồ Sườn giữ vệt vuốt băng.
- Chụp & Đập dùng ban_tay_cu_the. Máy chủ gửi catch lúc mở tay, grip khi bắt đạn, throw khi trả, slam khi Cự Hóa đập mục tiêu và cancel khi hủy. Grip kéo dài tối đa 40 tick, gồm grab rồi hold. V3PowersRenderer loại tư thế cũ theo người tung. Hoạt ảnh chỉ thể hiện hành động, không quyết định sát thương.
- Khi kiểm thử, so lần chụp hụt với lần bắt được đạn, kiểm tra ném lại trước 40 tick, sau đó dùng Cự Hóa và thử đập quái. Thử Xé Mồi và Vuốt Nặng ở góc sau và góc nghiêng. Không dùng riêng hồi chiêu để kết luận model đã hiển thị.

### Model M04–M25 của Bò Sữa

- Dùng BO-SUA-SOL-M04-M25-FULL.zip với pack_v2_assets.py. Bảng Eclipse/magic/models_m04_m25.json ghi chiêu, lớp vẽ và số tick của từng đoạn hoạt ảnh. Chạy verify_magic.py để kiểm tra JAR sau khi đóng gói.
- Kéo Chỉ gắn móc theo mục tiêu khi bắt trúng. Quay Về giữ neo tối đa 200 tick và ẩn dư ảnh khi camera ở sát trục cơ thể. Đón Gió đặt lông vũ lệch hai bên. Kiểm tra cả lúc giữ, thả và hủy chiêu. Khi thử Kiếm Đồ, để trống tay chính.
- Kiểm tra từng model trong bộ nhớ đệm sau khi tung chiêu và đối chiếu ảnh ở nhiều thời điểm. Chỉ thấy tên trong bộ nhớ đệm chưa đủ để kết luận hiệu ứng rõ ở mọi góc nhìn.
- Hiệu ứng không xử lý sát thương. Yêu cầu bật chế độ chiến đấu bằng R chỉ áp dụng cho modpack. Mod đơn lẻ không yêu cầu R.

### Cắt Không Gian

- Vết Rạch dùng DRAG. Giữ phím thi triển để khóa A, kéo tâm ngắm đến B rồi thả. Máy chủ lấy vật thể sống hoặc mặt khối gần nhất trong 18 khối. Nếu B hướng vào không khí thì dùng khoảng cách từ mắt tới A. Khi vượt giới hạn, B được rút ngắn dọc tia ngắm. Đường dài 0,2–18 khối, dung sai 0,35 khối. Chém ngay một lần trên đoạn, không phóng đạn. Đổi chiêu, mở menu hoặc giữ đủ 120 tick sẽ hủy. Đầu mút khuất hoặc đường quá ngắn không tốn Mana. Đòn hợp lệ rạch đất đá trên đoạn trong 8 giây và dừng ở khối không thể phá.
- Phân Tuyến và Khe Gãy dùng CHARGE, xuất phát từ mắt theo cả góc ngang và góc dọc khi thả phím. Chữ X chỉ trúng một lần. Khe Gãy tụ 30 tick, hình rộng 42 khối, vùng trúng rộng 25 khối.
- Thiên La Trảm giữ ID sol_luoi_ran để tương thích biểu tượng, âm thanh và save. Các nút bạc nối thành lưới. Mỗi nút chớp theo fireTick, sau đó lưới siết lại. Giữ giới hạn hai lần trúng mỗi mục tiêu. Lưới phụ và lúc siết không gây thêm sát thương.
- Đoạn Giới có bán kính 20 khối. Máy chủ và máy khách dùng chung 18 đường chém lệch pha, mỗi đường kéo dài 10 tick. Khi lưỡi chém vươn hết chiều dài, kiểm tra giao với hộp mục tiêu mở rộng 0,65 khối và tầm nhìn. Mỗi lần trúng gây 1/18 tổng sát thương, tối đa một ngân sách chiêu mỗi mục tiêu. Giảm chớp giảm độ sáng, giữ đủ đường gây sát thương. Vùng đứng yên tối đa 180 tick, bấm lại hoặc rời vùng để hủy.

### Hiệu ứng Cắt Không Gian khi giữ và thả
- Bỏ các lưỡi chém phụ quanh bàn tay khi giữ chiêu 2–5. Vết Rạch có tia lóe chạy từ A đến B sau khi thả. Phân Tuyến mở nét bạc sau nét đỏ. Thiên La Trảm báo từng nút bằng ánh đỏ.
- Khe Gãy dùng một mặt cắt trắng bạc ghép từ các đoạn liền nhau, mép tối thu nhọn hai đầu, vệt khí và vụn đá rơi sau khi mặt cắt đi qua. Hình ảnh không đặt hoặc phá khối. Giữ nguyên vùng sát thương và thời gian di chuyển.

### Cự Thể và thời gian giữ phím

- Giữ C liên tục. Máy chủ tự tung đúng một lần khi đủ thời gian. Thả sớm, đổi ô, mở menu hoặc bị ngắt tụ thì hủy. Chỉ trừ Mana và xử lý hồi chiêu khi triển khai thành công. Thu nhỏ và ném trả đạn đã bắt vẫn bấm ngay.
- Thời gian cơ bản lần lượt là 16, 12, 24, 32 và 36 tick cho Cự Hóa, Chụp & Đập, Xung Phong Thiết Giáp, Bá Quốc và Đại Hình. Cự Hóa nhân 1,30 và Đại Hình nhân 1,65, làm tròn tới tick gần nhất. Kích hoạt đủ thời gian dùng hệ số sát thương tụ 1,0. Cự Hóa và Đại Hình vẫn tiêu hao 3 và 9 Mana mỗi giây sau khi biến hình.
- Xung Phong ở ô 3 mở lối theo hộp va chạm thực, giữ nền dưới chân. Bá Quốc ở ô 4 mở lối theo kích thước dạng hiện tại, bán kính tối đa 2,8 khối. Đại Hình vẫn đổi các ô giữa thành Xả Hơi Đốt, Cự Dậm Địa Chấn và Bá Quốc Tối Thượng. Cả ba cần giữ đủ thời gian.

### Tâm ngắm và vị trí kỹ năng

- Hỏa Đạn, Hỏa Cầu và Hạt Gai phóng theo tia nhìn từ mắt, tầm lần lượt là 14, 24 và 13 khối. Máy chủ lấy giao điểm đầu tiên với hộp va chạm của mục tiêu hợp lệ hoặc khối chắn. Khi ngắm vào trời, đạn đi hết tầm.
- Nhật Viêm tụ trên đầu, cao 14 đến 18 khối, đường kính tăng từ 8 lên 20 khối. Thả chiêu để phóng từ vị trí tụ tới điểm ngắm trong tầm 24 khối.
- Dấu Giờ và Đoạt Tuổi dùng một lần bấm, tạo một vùng cố định ngay tại điểm ngắm trong tầm 16 và 24 khối. Dấu Giờ giữ vùng 30 tick. Đoạt Tuổi áp dụng ngay.
- Dấu Neo lưu vị trí chân trong 240 tick. Bấm lại trong cùng chiều để về điểm an toàn đã đánh dấu. Hồi chiêu bắt đầu khi trở về hoặc hết hạn. Chỉ Quay Về của Thời Gian mới khôi phục máu.
- Tia Sớm và Xuyên Quang đi theo đường ngắm, dừng ở vật cản. Tách Quang tạo lăng kính trong tầm 16 khối, tách tia tới 2, 3 hoặc 4 mục tiêu nhìn thấy trong bán kính 6 khối tùy mức tụ, thêm một khi có gương. Mỗi mục tiêu trúng một lần. Màn Quang giữ tối đa 50 tick, thả một kiếm mỗi 5 tick. Mỗi kiếm khóa nền dưới tâm ngắm trong tầm 48 khối khi phóng, rơi 8 tick và đánh trong bán kính 5 khối. Mỗi mục tiêu nhận 1/10 tổng sát thương mỗi kiếm sau khi áp giới hạn boss. Khi kết thúc, gương xuất hiện tại vùng vừa ngắm trong 4 giây. Hội Tụ khóa nền dưới điểm ngắm khi thả chiêu, tầm ngắm 48 khối. Khi ngắm ngang hoặc lên trời mà không trúng mục tiêu, dò nền cách 24 khối về phía trước. Cột sáng giáng thẳng từ độ cao 24 khối trong 6 tick. Trong bán kính 4,5 khối, sáu nhịp cách nhau 6 tick gây sát thương lên địch và xóa độc, yếu, chậm cho đồng minh.
- Thập Lục Thần Giáo hiển thị 2 hoặc 3 model tùy chất lượng, giữ 5 nhịp sát thương. Thiên La chỉ gây sát thương khi hộp va chạm cắt thành hoặc mái vòm tơ đang co. Đứng hẳn bên trong không mất máu theo nhịp hoặc khi lồng biến mất.
- Hồi Lưu, Triều Đảo, Mắt Xoáy, Kéo Tâm và các vùng đặt trên địa hình dùng `NaturalPowersServer.groundPoint`. Khi ngắm vào tường, máy chủ dò thẳng xuống phía ngoài mặt tường. Khi ngắm trượt, máy chủ dò theo hướng ngang tối đa 12 khối trong tầm chiêu rồi dò xuống. Nhật Thực và các vùng lấy người tung chiêu làm tâm dò ngay dưới chân. Dùng độ cao mặt va chạm hoặc mặt chất lỏng, kể cả bậc nửa khối. Nếu không tìm được nền thì hủy đặt vùng. Tâm sát thương và hiệu ứng lấy cùng tọa độ.
- Các đòn định hướng Hỏa, Lôi, Thủy, Băng, Gió, Ánh Sáng, Thạch và tia Hạt Nhân lấy trục nhìn từ mắt. Lưới Tơ kiểm tra giao điểm trên đường ngắm để tránh kéo lệch sang quái đứng bên cạnh. Chiêu lướt và vùng đặt dưới đất giữ cách xác định hướng riêng.

### Hộ Linh và vùng nổ

- Hộ Linh bay sau vai, đánh theo đòn cận chiến trúng đích tối đa một lần mỗi tick. Sát thương phép phụ không kích hoạt đòn cận chiến mới. Khi giữ trận, Hộ Linh đứng tại neo và tự đánh bật địch ở gần.
- Chiêu 3 cần Hộ Linh đã triệu hồi. C đặt trận trong 16 khối, tiêu 34 Mana và bắt đầu hồi chiêu. Trận tồn tại 10 giây, giảm 40% sát thương nhận trong bán kính 7 khối. Bấm C lần nữa gọi linh về sau vai. Shift + C dịch chuyển người chơi đến linh trong phạm vi 48 khối. Cả hai thao tác đều kết thúc trận, dùng được trong lúc hồi và không tiêu thêm Mana. Nếu vị trí bị chặn thì giữ neo đến khi hết hạn.
- Hỏa Cầu bấm C nổ bán kính 6 khối. Nhật Viêm xuất phát trên đầu, bán kính thiêu đốt cơ bản 24 khối. Thiên Thạch Giáng nổ theo ba mức 10, 16 và 22 khối. Cự Ảnh nổ bán kính 28 khối.
- Hố tạm có bán kính tối đa 11 khối với Nhật Viêm, 13 với thiên thạch và Cự Ảnh, 14 với Tâm Bạo. Mép đổi vật liệu tới 115% bán kính. Giữ giới hạn 4.096 ô tạm mỗi chiều và chờ sinh vật rời ô trống trước khi lấp.

### Băng Toái

- Chiêu 4 của Băng nhắm nền hoặc vị trí dưới mục tiêu trong tầm 20 khối. Vùng bán kính 5 khối gây 30% sát thương cơ bản ngay khi kết tinh và 70% khi vỡ sau 28 tick. Tổng cơ bản 36. Mỗi nhịp kiểm tra lại đối thủ trong vùng và vật cản.
- Kẻ địch trúng nhịp đầu bị làm chậm trong 30 tick, mức chậm thấp hơn với boss. Hiển thị tối đa 6 khối băng giam cùng lúc, không giới hạn số mục tiêu nhận sát thương.

### Cơ chế chiêu và Mastery

- Dịch Chuyển mở Đột Kích Khe ở ô 2 tại Mastery 5, Dấu Neo ở ô 3 tại Mastery 12. Hoàn hồi chiêu khi kết liễu áp dụng cho ô đột kích.
- Gió 5 gây sáu nhịp ở tick 20–120, cách nhau 20 tick. Năm nhịp đầu gây 14% mỗi nhịp, nhịp cuối 30%. Quái thường nhận lực hút, xoay, nâng rồi hất ra theo nhịp. Boss miễn lực kéo và hất.
- Mộc 4 gom quái ở tick 5 và 12. Gai đánh 20% trong bán kính 5, khép 50% ở bán kính 3 tại tick 20 rồi trồi lên 30% ở bán kính 5 tại tick 26. Đòn khép hồi 18% máu thực mất, tối đa 4 HP. Boss chỉ bị làm chậm nhẹ.
- Thạch 3 tích tối đa 20 sát thương trong thời gian giáp. Bấm lại hoặc hết hạn sẽ phát ba sóng cách nhau 6 tick, bán kính 4–6 khối. Mỗi sóng chạm một lần mỗi mục tiêu, phân bổ 25%, 25%, 50% trên tổng 9–18 sát thương cơ bản. Vòng cuối hất quái thường.
- Cắt 5 dùng cùng đường, thời điểm vươn hết và độ rộng vết chém với client. Mỗi lần giao hộp va chạm gây 1/18 tổng sát thương, giới hạn riêng cho từng mục tiêu. Tia thẳng xét hộp va chạm dọc đoạn tia, đòn quạt kiểm tra hướng và tầm nhìn.
- Mastery riêng từng bộ, tối đa 50. Các khoảng cấp [0,5), [5,12), [12,20), [20,30), [30,40), [40,50) cần lần lượt 15, 20, 30, 40, 55, 75 XP mỗi cấp. Tổng 2.155 XP. Điểm tích lũy masteryV2 được tính lại theo ngưỡng mới, giới hạn ở cấp 50. Dữ liệu trước masteryV2 chuyển một lần theo cấp và tỷ lệ XP, làm tròn xuống.
- Dùng chiêu trúng động vật trưởng thành chưa có chủ +1 Mastery, kết liễu bằng chiêu +2 thay cho điểm trúng. Đánh thường không cho Mastery.
- Kỹ năng trúng quái thường +1 XP, trúng boss +3 XP, tối đa một lần mỗi 20 tick trên mỗi mục tiêu. Kết liễu bằng kỹ năng nhận một mức duy nhất thay cho điểm trúng. Quái thường +5, mini boss (keyboss0–8, sol_chief, boss có thẻ c:bosses, Wither, Ender Dragon) +40, Hộ Vệ (warden0–7 hoặc sol_keeper) +80, Chủ Điện (keeper0–8) +150. Ưu tiên hạng cao nhất, không dựa riêng vào máu tối đa. Bỏ qua người chơi, thú có chủ và sol_trainer.
- Nhảy Bước và trở về bằng Dấu Neo hoặc Quay Về +1 khi thực sự di chuyển. Đặt neo không cộng. Phong Bộ +2 mỗi lượt. Băng Bộ +1 mỗi 20 khối di chuyển. Các chiêu hỗ trợ được chọn trong Mastery.castXp cộng 2 khi kích hoạt thành công có tiêu Mana hoặc bắt đầu hồi. Không cộng khi tắt hoặc hủy chiêu.

- Bản 1.1.5 RPG Mastery chỉ luyện bằng kỹ năng. Đòn thường, sát thương phụ từ đòn thường của Hộ Linh và Sư Tử, XP nhân vật và nhiệm vụ không cộng Mastery.
- Cự Thể cộng 2 khi hoàn tất Cự Hóa hoặc 4 khi hoàn tất Đại Hình. Trong mỗi lần biến hình, đi trên đất đủ 20 khối cộng 1, tối đa 6 điểm di chuyển. Không tính cưỡi, bay hay lăn. Bắt được đạn bằng Chụp Trời cộng 3. Hóa thú thành công cộng 2. Xem gợi ý theo chiêu trong bảng K.

### Chiêu đánh mob nhiều bộ phận (1.1.5 Mob Skills)

- MagicDamage.targets tìm cả thực thể sống lẫn phần phụ NeoForge nằm trong vùng chiêu. Bộ lọc áp dụng cho chủ thể. Mỗi lần quét chỉ trả về mỗi chủ thể một lần. Chiêu dạng đường kiểm tra từng hộp va chạm riêng, giữ điểm chạm đầu tiên. Không gộp các phần thành một hộp lớn qua khoảng trống.
- Cắt Không Gian kiểm tra từng vết trên thân và phần phụ. Giới hạn sát thương và thời gian chờ Mastery vẫn dùng UUID của chủ thể. Chiêu dạng quạt và vùng tròn tính tới bề mặt mục tiêu. Giữ các pha miễn nhiễm của mod gốc, gồm Kobolediator đang ngủ và Leviathan ở ngoài nước khi cấu hình tương ứng bật.
- Sea Serpent của Ice and Fire kế thừa Animal. Xếp riêng vào quái cho XP. Kỹ năng gây sát thương chủ động của hệ Luật dùng nguồn phép có người thi triển để ghi công.

## 1.1.6

Băng Bộ S3 bật/tắt, tăng tốc 20%, tạo băng tạm trong 120 tick. Cự Thần S2 đánh trước mặt ở dạng thường và vẫn bắt đạn. Đỡ ưu tiên hoạt ảnh Epic Fight có sẵn, sau đó chọn theo nhóm vũ khí. Hộ vệ phóng lớn ×3 hoặc ×4, tăng tầm cận chiến và có sóng chấn động báo trước.

Chỉ Leviathan có thẻ keeper7 được nhận đòn trên đấu trường khô. Leviathan hoang dã giữ điều kiện môi trường của Cataclysm.

Chiêu chọn mặt đất dùng groundPoint chiếu xuống từ hitbox mục tiêu nhìn thấy trên đường ngắm, tránh rơi ra phía sau quái.

## 1.1.10 RC4 · Kiếm Hồn và bay

Đại kiếm C1–C3 và kiếm giáng dùng bốn model V5 hai mặt. Giữ nguyên hitbox, tầm đánh và kích thước boss. Ngự Kiếm, Bước Nhẹ, Thiên Võng, Phong Bộ và Màn Quang dùng chung chi phí bay 3 mana/giây, tăng 2 mỗi 100 tick, xóa mệt sau 200 tick trên đất. Roc dùng cơ chế riêng. Xem quy tắc nhận XP trong rpg-stats-races.md.

## SOL Magic • Sáu model Bò Sữa ngày 26/12/2026

SkillMarks giữ dấu riêng theo người tung, mục tiêu và loại hiệu ứng. MarkFx gửi thay đổi cho client gần đó. MarkRenderer dùng clip spawn, loop và impact, giới hạn 96 lượt dựng mỗi khung hình. Hủy và hết hạn thông thường không phát hiệu ứng đánh trúng. Thông số sau là mốc thử cân bằng.

| Chiêu | Model | Hành vi |
|---|---|---|
| Hỏa Đạn | dau_than_hong | Dấu tồn tại 5 giây. Hỏa Quyền, Hỏa Cầu hoặc đợt chính Nhật Viêm kích nổ thêm sát thương trên mục tiêu. |
| Điện Châm | dau_tinh_dien | Lôi Giáng tiêu dấu trong 5 giây, phóng một nhánh sang địch gần nhất trong 5 khối nếu có. |
| Hàn Phong | bang_nut_bam | Tích tối đa 3 tầng trong luồng lạnh. Băng Toái phá dấu ở nhịp vỡ nếu còn trong hạn 4 giây. |
| Đoạt Ảnh | dot_day_bong | Ngắm trong 16 khối, chọn một địch gần điểm ngắm. Dây tồn tại 5 giây, gây sát thương khi vượt 18 khối. |
| Đoạt Tuổi | vach_no_thoi_gian | Sau 5 giây kết toán sát thương. Mỗi tick có đòn gây sát thương của mục tiêu tính một tầng, tối đa 5 tầng, mỗi tầng +20%. Đòn hụt chưa tính. |
| Kim Thân | giap_bom_kim | Giữ ID sol_uy_gam của Nemea S2. Giáp 4 giây, giảm 25% ở dạng người và 55% ở dạng thú, thay thế mức giảm nền trong thời gian hiệu lực. |

Bản standalone party 22 bộ thay thế registry 26 bộ, 127 ô trong profile test. Model mới bake bằng pack_v2_assets.bake_bbmodel và được kiểm tra riêng với verify_skill_assets.py.

## Bản standalone party • 22 bộ và 110 ô

- Giữ ID và vị trí 107 ô đang mở. Các ID cũ như bong_moi, uy_gam và xe_moi vẫn là khóa lưu trữ. Tên hiển thị, nội tại và mô tả lấy từ Eclipse/resources/data/solrpg/solmagic/registry.json. Trảm Giới giữ nguyên. S5 Địa Mạch mở và khép vết nứt theo chu kỳ 15 tick.
- SolCasts quản lý năm cửa sổ bấm lại của Hỏa Cầu, Mắt Xoáy, Rễ Neo, Áp Trọng và Ảnh Trả. Thiên Lôi trả về mưa sét trong 5 giây, Triều Đảo dựng cột nước hất tung, Đảo Trọng tự hất rồi đẩy, Thập Lục Thần Giáo hội tụ ba nhịp có thiêu đốt. Thiểm Bộ quét đoạn lướt ngay và giữ vệt điện 12 tick, chỉ trúng mỗi mục tiêu một lần.
- Hạt Gai bay từ mắt theo hướng ngắm. Trúng trực tiếp dùng 60% ngân sách sát thương. Hạt nằm tại điểm rơi và nảy mầm sau 160 tick hoặc sớm khi có chiêu Mộc tác động. Mỗi mục tiêu chịu tối đa một ngân sách. Rễ Neo trói tại điểm đặt, lần hai tính hướng từ rễ đến điểm ngắm mới và dò nền từng bước.
- Thiên La dùng độ cao mặt va chạm tại từng chân lưới trong phạm vi 8 khối lên và 24 khối xuống so với tâm. Máy chủ xét va chạm theo cùng đáy và đỉnh với hình lưới.
- Bóng Trói chỉ kéo quái thường. Đòn trói, kéo, đập và khiêu khích phải xét boss và đồng minh trước. Tia Sớm và Xuyên Quang kiểm tra mặt gương của Màn Quang. Một mục tiêu trúng tối đa một lần qua đường phản xạ. Đạn Tơ nối các điểm bắn. Tam Ảnh ưu tiên phân thân đã có. Liên Hoàn Linh Quyền đánh từ vị trí đóng quân nếu đã đặt Linh Trận.
- Thú dùng S4 để bật và thu dạng, không hồi miễn phí hay đặt lại hồi chiêu S1–S3, S5. S5 Thôn Nhật, Kim Sư Chấn Thế, Thiên Bằng Ngự Bão yêu cầu dạng thú và Mastery 34. Roc giữ nhảy để vỗ cánh, thả để lượn và giữ cúi để bổ nhanh. Mốc thử dùng 55 mana, hồi cơ bản 520 tick. Cập nhật 2026-12-31 (`BeastRideRules`): Sói và sư tử duy trì `3.5 mana/giây` (`0.175/t`), đại bàng Roc đi/đậu trên đất `3.5 mana/giây`, bay trên không `5.5 mana/giây` (`0.275/t`); khi chở thêm 1 đồng đội cộng `+1.0 mana/giây` (`0.05/t`). Hoàn dạng trên không hỗ trợ rơi chậm tối đa 5 giây. Đồng đội cùng Party (`SolParty.sameParty`) chuột phải tay trống hoặc **Shift + chuột phải** để cưỡi lên lưng thú (`BeastRideSeat` mixin đặt đúng vị trí lưng theo 3 loài, đồng bộ `ClientboundSetPassengersPacket`, chặn đánh nhầm thú/người cưỡi, miễn sát thương rơi khi bay cùng Roc và cấp Slow Falling 5 giây nếu tách ra giữa không trung, tự thả an toàn khi thu dạng/hết mana/gục trong `BossRevive`/đổi chiều/đăng xuất).
- Cự Hóa và Đại Hình duy trì 3 và 9 mana/giây. Cập nhật 2026-12-31: 5 chiêu biến hình thuần duy trì không gây sát thương nổ lúc bật (`sol_lang_hoa`, `sol_su_hoa`, `sol_ung_hoa`, `sol_cu_hoa`, `sol_hop_linh`) có `manaCost = 0` khi bật (chỉ yêu cầu tối thiểu `10` Ma lực trong bình trừ khi bật vô hạn Ma lực, và chỉ trừ mana duy trì/giây); riêng `sol_dai_hinh` giữ `110` mana bật vì có sát thương diện rộng lớn lúc kích hoạt. Thay đổi tỷ lệ máu tối đa theo dạng giữ phần trăm máu hiện có. S3 thường giữ để chọn độ dài, thả để lao và hãm trước vật cản. Đòn thường của hai dạng tăng 15% và 35%. Giữ hai pha Kiếm Hồn S5 với 60% và 40% ngân sách, có giới hạn riêng theo mục tiêu.
- Để kiểm tra riêng JAR standalone dùng Eclipse/magic/verify_standalone22.py và verify_skill_assets.py. Bộ verify_magic.py đời RC4 vẫn giả định 127 ô và toàn bộ asset của modpack.

## Boss chiến dịch • nhánh sol-rituals

20 rig dùng chung bộ khung va chạm Husk được chỉnh tỉ lệ, tắt AI, gắn sol_ritual_v2 và nhãn warden/keyboss/keeper. Chỉ thay lượt triệu hồi mới qua Ritual, giữ xử lý cũ cho thực thể tồn tại. BossCombat ghi mốc bắt đầu, khóa, va chạm, kết thúc theo gameTime. BossPattern tạo hình va chạm dùng chung hai phía. BossRenderer phát clip, decal và vật thể 3D từ BossArt. Tại Thổ, Trái Đất và Mặt Trời lần lượt đánh Anulus, Typhon, Aethon rồi gọi Chúa Tể, không làm lại nghi thức. Hình học, nhịp và pose mới cần thử với người chơi thật để cân bằng.

### Model và chuyển động V11

Hai gói nguồn của Bò Sữa cung cấp 318 clip nhân vật, 10 clip cho tượng và bệ. 91 chiêu dùng clip đúng tên trong nguồn. BossRenderer chọn chu kỳ chuyển động theo bộ xương. SolBlockModel.Motion chuyển tư thế trong 3 tick lúc ra chiêu và 5 tick khi đổi trạng thái thường, chia sẻ tư thế với điểm gắn VFX.

Khi triệu hồi, BossCombat đếm người đủ điều kiện trong 64 khối. Hộ Vệ tăng 3 lần, kẻ giữ ấn 3,5 lần, Chúa Tể 4 lần so với thân cũ. Hệ số nhóm tăng đến 1,70 ở 8 người, giới hạn scale thân 16. Nếu không đủ chỗ, thử quanh bệ rồi hạ từng nấc đến kích thước cũ. Thân va chạm là một khối của Husk. Tầm chiêu và VFX tăng theo căn bậc hai của tỉ lệ thân thực tế để giữ lối né. Không đổi quy mô trong trận. Các boss đã lưu giữ kích thước cũ.


### Souls V1 — giao tranh với boss SOL

Áp dụng trong trận có boss gắn sol_ritual_v2. Trạng thái trận nằm trong bộ nhớ của máy chủ, giải phóng khi hết người tham gia. Không thêm tải trọng, Poise, tích lũy trạng thái, Hỏa Điểm, bình hồi phục hay đường tắt.

- Đòn combo Epic Fight khóa đánh tiếp và né trong 2–6 tick tùy nhóm vũ khí. Nếu combo chưa dùng tài nguyên stamina, trừ 1,5–3,5 điểm. Giữ hoạt ảnh và bộ đòn của Epic Fight.
- Né thành công trong 3 tick đầu tính từ lúc trả phí được hoàn 20% và tăng 30% phá thế cho lần đánh kế tiếp trong 30 tick. Đỡ cho phép phản công trong 14 tick, đỡ chuẩn trong 24 tick. Parry Epic Fight tiếp tục nhận 25% qua TrainingGround. Khiên thường được tính chuẩn nếu đã chặn thật trong 8 tick đầu sử dụng.
- Ngưỡng phá thế 100. Khi có Epic Fight Posture, lấy mức cao hơn giữa hai nguồn và bắt sự kiện chuyển sang vỡ thế. Điểm SOL chia theo số người và số lần đã phá. Sau 5 giây ngừng gây áp lực, giảm 0,5 điểm mỗi tick. Mỗi ô kỹ năng chỉ cộng một lần mỗi lượt thi triển, tối đa 22 điểm cơ bản mỗi người trong 20 tick. Hiệu lực tùy nhóm thức tỉnh và chỉ áp dụng khi có sự kiện sát thương hợp lệ.
- Vỡ thế ngắt chiêu trong 30–40 tick. Cả đội dùng chung một lần phản kích cận chiến trong 7 block. Sát thương cộng thêm tối đa 5,5% HP tối đa của boss. Chống phá thế liên tiếp tới 40 tick sau thời gian choáng ban đầu.
- Pha II và III có thể giữ nhịp 5–6 tick trước lúc trúng. Sau hai parry trong 100 tick, boss có thể giữ 7 tick sau khi quan sát thêm 6 tick. Phản ứng uống thuốc sau 5 tick. Thời gian hồi phụ thuộc độ dài chiêu, chuỗi và lao hụt.
- Điểm yếu mở khi hết chiêu. Đánh đúng hướng trong thời hạn cho một đòn x1,35 và ít nhất 26 điểm phá thế cơ bản. Giảm ưu tiên chiêu tương ứng trong 100 tick. Typhon bị ngắt hiệu ứng riêng. Ares mất khả năng gọi quân trong 160 tick khi cờ bị phá, quân sẵn có bị suy yếu. Dẫn Ares lao vào cờ hoặc đánh cờ 2–3 lần. Dẫn sét Jovian vào một trong ba cột sáng.

| Boss | Chiêu | Điều kiện | Điểm yếu | Tick |
|---|---|---|---|---|
| mercury_door_keeper | 2 · Quét chìa | Né hoặc đỡ chuẩn | Chuông khóa | 32 |
| mercurios | 9 · Lướt nhật | Lao hụt hoặc đâm tường | Khớp cánh | 34 |
| venus_breath_counter | 17 · Hương độc | Đánh sau lưng | Bình hương | 36 |
| vespera | 23 · Lụa mê | Đánh sườn | Tuyến tơ | 36 |
| mars_war_boar | 31 · Húc thành | Lao hụt hoặc đâm tường | Nanh nứt | 36 |
| ares_varkhan | 42 · Dựng chiến kỳ | Phá chiến kỳ | Ấn chỉ huy | 38 |
| jupiter_cyclops | 46 · Búa đe | Đánh hụt | Mắt bão | 32 |
| jovian | 53 · Sét truy kích | Quá tải cột | Lõi quá tải | 38 |
| saturn_ember_guard | 63 · Giậm tro | Hồi thế | Khe giáp | 30 |
| anulus | 72 · Lõi vàng | Hồi thế | Nhân vàng | 34 |
| kronar | 77 · Xiềng thời gian | Né hoặc đỡ chuẩn | Mắt xích | 38 |
| uranus_dawnless_stag | 85 · Phi băng | Lao hụt hoặc đâm tường | Gạc băng | 34 |
| ourion | 94 · Mưa sao | Đánh hụt | Tinh thể | 40 |
| neptune_black_tide_guard | 100 · Kẹp nghiền | Đánh sườn | Khớp càng | 34 |
| nereion | 105 · Đâm đinh ba | Né hoặc đỡ chuẩn | Ngạnh đinh ba | 34 |
| earth_root_guard | 115 · Chấn địa | Đánh sau lưng | Rễ trụ | 38 |
| typhon | 121 · Tam ngoạm | Đánh hụt | Nụ sinh mệnh | 40 |
| gaia | 136 · Thế Giới Nở Hoa | Hồi thế | Nhụy hoa | 40 |
| aethon | 137 · Bổ nhào | Đánh hụt | Lông lửa | 34 |
| sol_aureon | 147 · Lao kiếm | Lao hụt hoặc đâm tường | Quang miện | 36 |

### Soulslike V2 · ứng viên kiểm thử (agent/codex/souls)

Nhánh Eclipse/__pycache__/souls tiếp nối LowHP. Phase 70% và 35%. SoulScale tính riêng 7 hạng, Chủ Điện 1/2/3/4/5/6/8/10/12 người có độ bền ×1/2,30/3,80/5,50/7,20/9/12,60/16,20/19,80 và hệ số tấn công ×1/1,12/1,22/1,32/1,40/1,48/1,60/1,70/1,80 trước phòng thủ. Kích thước dừng tăng sau 8 người. Boss chiến dịch giữ đỉnh trong trận. WorldRules áp độ khó thế giới, Threat.partyHit chỉ tính người giao tranh gần quái ngoài chiến dịch. Không cộng hai lần. Phá thế 100/165/240 rồi +70 mỗi người, tối đa 870. Giữ thời gian báo, rút hồi thế tối đa 15%. Hai chiêu giậm 63 và 115 có thể nhảy.

Phá bộ phận làm giảm ưu tiên và sát thương chiêu liên quan. Ares tối đa ba cờ, phá hết sẽ mất quân. Jovian dùng ba cột riêng, quá tải cả ba ngắt sét bổ sung. Sau phase I tổ đội có vòng nguy hiểm, cứu người bị xiềng Kronar bằng cách vào vòng, tránh rễ Gaia và vùng nhật thực. Quân Ares chia mục tiêu. Không thay đổi cấu hình thần khí/nguyên liệu.

### Loot & Mythic V2 · bản thử fcd4fca2

8 Bảo Kiếm Mythic giữ ID cũ. Sát thương nền 13/15/19/17/16/18/17/16, độ bền 4500–6000. Xích Chiến và Tinh Sương tăng phá thế. Thời Hoàn và Linh Mộc có hiệu ứng né hoặc đỡ chuẩn.

### Ngân Tốc · Z · Mythic V5.1

Bấm Z vung tay và áp lực lướt một lần trong cùng tick. Không chạy BATTOJUTSU_DASH hoặc lên lịch nhát thứ hai. Sát thương cơ bản 24 một lần mỗi mục tiêu trên đoạn kiếm dài 10 block theo hướng nhìn, xét hộp mục tiêu nới 2 block. Tầm kiếm khác quãng đường cơ thể di chuyển. Tiêu hao 45 mana, hồi 320 tick. Một vệt chém 9 tick dùng chung cho chiêu thật và xem thử. Hải Uyên giữ đợt sóng trễ.

### Mythic V6 · Codex test

MythicCombat xử lý Z. Khóa chung 100 tick trừ lần hai của Thời Hoàn. Thứ tự hành tinh có chi phí 45/55/65/60/70/65/65/75 mana, hồi 16/24/28/22/40/28/28/40 giây. Ngân Tốc né 4 tick, hoàn 30% nếu né trúng. Mộng Hương 6 kiếm trong 8s. Xích Chiến vận 13 tick, bị ngắt nếu trúng đòn. Lôi Thiên ưu tiên ngắm, tối đa 4 mục tiêu, hoặc 3 nhịp đơn. Thời Hoàn cho về trong 5s, kiểm tra địa hình, cùng chiều và đấu trường, giới hạn 32 block. Tinh Sương phá băng, boss có dấu 5s. Hải Uyên gom 7 block rồi nổ sau 16 tick. Linh Mộc hồi 8% và bốn nhịp 3%, giới hạn một lần hồi vùng mỗi 40 tick trên người nhận. Đổi kiếm hủy kiếm hoa, vận Xích Chiến và mốc Thời Hoàn.

### Mythic V7.2 · Bản thử

V7.2 thay thông số V6. Đánh thường được cộng 0,25 × Power × hệ số của vũ khí tay chính. Sol.apply cấp phần cơ bản, MythicCombat chỉ bù chênh lệch bằng thuộc tính tạm thời. Đổi kiếm hoặc bỏ kiếm sẽ tính lại. Z và sát thương kỹ năng trang bị boss nhân với 1 + 0,015 × min(Power,50), không dùng Magic, Mastery hay slot thức tỉnh. Chiêu Z chốt hệ số khi tung. Mastery tiếp tục dùng cho hệ thức tỉnh. Các đòn gọi từ bộ xử lý Z và kỹ năng boss được tính vật lý trong chiến dịch, không gửi vào Training như đòn biến hình.

| Kiếm | DMG | Tốc | Hệ số Power | Z cơ bản | Mana | CD giây | Tầm khối |
|---|---:|---:|---:|---|---:|---:|---|
| Ngân Tốc | 10 | 2,2 | 0,70 | 22 / 28 | 50 | 22 | 9 / 12 |
| Mộng Hương | 11 | 1,95 | 0,80 | 6 × 3 + 6 | 60 | 30 | Nổ 2,5 |
| Xích Chiến | 15 | 1,4 | 1,10 | 22/26/32/38 | 70 | 35 | 7 |
| Lôi Thiên | 12 | 1,75 | 0,90 | 26 đơn hoặc 42 tổng | 70 | 32 | 8, truyền 5 |
| Thời Hoàn | 11 | 1,75 | 0,85 | Quay về trong 4 giây | 75 | 50 | 6 |
| Tinh Sương | 14 | 1,65 | 1 | 18 + 8 | 65 | 32 | 8 |
| Hải Uyên | 12 | 1,6 | 0,90 | 8 + 12 | 70 | 36 | Đặt 6, vùng 5 |
| Linh Mộc | 11 | 1,85 | 0,85 | 14 | 80 | 45 | 6 |

Khóa chung 160 tick trừ lần quay về. Giới hạn DMG Z trước các hiệu ứng khác theo từng người chơi, lần tung và UUID boss. Ngân Tốc 4%, Mộng Hương 5%, Xích Chiến 5% hoặc 7% khi dưới 25% HP, Linh Mộc 2%, còn lại 4%. Không tính đòn thường hay nội tại vào trần Z. Ngân Tốc chém trễ 5 tick sau khi xuyên mục tiêu. Mộng Hương có 8 giây dùng 6 kiếm. Xích Chiến vận 15 tick. Thời Hoàn hồi 60% lượng mất, tối đa 20% HP. Tinh Sương đóng băng quái 30 tick. Hải Uyên tạo khiên 6–10%. Linh Mộc hồi 4% rồi bốn nhịp 2%, khiên 6%.

Công thức chế tạo và vật phẩm rơi dùng cùng ID. Bảng dưới ghi DMG / tốc / hệ số Power của đòn thường. Chùy 9 / 1,55 / 1,05, búa 11 / 1,4 / 1,1, đĩa 9 / 1,95 / 0,75, giáo 12 / 1,5 / 1,05, liềm 11 / 1,65 / 0,95, đinh ba 11 / 1,6 / 0,9, kiếm nhật thực 12 / 1,7 / 0,9, chuông 7 / 1,5 / 0,65, bốn sách 8 / 1,5 / 0,65. Khiên giữ thuộc tính phòng thủ. Không thay tỷ lệ rơi, nguyên liệu hay CD/mana trang bị boss.

### Mythic V8 · Thời Hoàn

Thời Hoàn thay thông số V7.2. Đặt mốc 100 tick, 75 mana, CD 800 tick, làm chậm trong 7 khối. Bấm lại khi đường về hợp lệ để quay về, hồi 70% HP mất so với mốc, tối đa 25% HP tối đa, miễn đòn có thể né 8 tick. Nổ ở chỗ vừa rời với 12 × hệ số Power + min(16, 30% sát thương nhận). Hết giờ tự nổ tại mốc chỉ có 12 × hệ số Power, không dịch chuyển hay hồi máu. Giới hạn Z trên boss 4%. Đổi kiếm hủy mốc.

### Mythic V8.2

Thay cơ chế Thời Hoàn V8. Z không gây sát thương khi quay lại hoặc hết hạn. Mốc 5 giây vẫn cho bấm lại. Khi quái đánh và HP dự kiến sau đòn dưới 20%, kể cả đòn chí tử, tự quay lại nếu vẫn cầm kiếm, đường về hợp lệ và đòn không xuyên miễn thương. Hồi 70% HP đã mất so với mốc (trần 25% HP tối đa), miễn đòn 8 tick. Hết hạn hoặc đổi kiếm thì mất mốc.

### Ngân Tốc V8.3 · Nhất Thiểm

Z dịch chuyển ngang một lần đến điểm đáp an toàn xa nhất, tối đa 9 khối. Không có chỗ đáp hợp lệ thì không mất mana và không hồi chiêu. Xác định mục tiêu dọc đường đi khi bấm Z (bán kính 1,5), miễn sát thương thường 2 tick và chém một lần mỗi UUID sau 5 tick. Sát thương gốc 22, tiêu hao 50 mana, hồi 22 giây, khóa chung 8 giây. Khi đang có bổ trợ tốc độ từ 3 lông vũ, Z tiêu hao bổ trợ để tăng tầm lên 12, sát thương 28 và hệ số phá thế 1,5. Trần mỗi boss 4%. Bỏ hoàn hồi chiêu khi né.

## Cân bằng Co-op, Over-level, Overworld & 4 cơ chế Soulsborne (2026-12-31)

- **Sửa 2 lỗi nền Boss co-op (`Ritual.java`, `Threat.java`):**
  - Chuyển `Threat::observeBoss` sang `EventPriority.LOW` để các cộng thêm sát thương phẳng/% của người chơi chạy trước khi nén theo bể HP boss.
  - Tính `dealtNow` / `burstPressUntil` / aggro từ sát thương **chưa nén** (`unscaledRaw * behaviorMult`) trước khi chia theo tỷ lệ `pool / maxHealth`. Ngưỡng dồn sát thương `burstThresh` tăng `+15%` mỗi đồng đội (tối đa `+60%`).
- **Tăng độ khó Co-op 2–12 người (`SoulScale.java`, `SoulRules.java`, `SoulRaid.java`, giữ nguyên 100% Solo 1P):**
  - `SoulScale.POOL`: Chủ Điện (hạng 5) `1 / 2,60 / 4,50 / 6,60 / 8,80 / 11,00 / 15,40 / 19,80 / 24,20` (mốc `1/2/3/4/5/6/8/10/12` người); `attack` `1,00 / 1,18 / 1,35 / 1,50 / 1,62 / 1,72 / 1,80 / 1,88 / 1,95 / 2,02 / 2,09 / 2,15`.
  - Ngưỡng phá thế `SoulScale.posture`: `100 / 210 / 340` rồi `+140` mỗi người (12P = `1600`). Thời gian nghỉ `SoulScale.rest`: `×1,00 / 0,90 / 0,80 / 0,72 / 0,65` (tối thiểu `3` tick).
  - Trần sát thương phản kích (`SoulRules.Meter.riposte`): Solo `5,5%` HP tối đa, giảm theo đội `0,055 / (1 + 0,15 × (n - 1))`, sàn `3,0%`.
  - `SoulRaid`: Kích hoạt từ **Pha 1** khi có `>= 3` người (Pha 2 khi 2 người), nhịp `210 / 152 / 116` tick (P1/P2/P3), số vòng đánh dấu `min(n, n<=2 ? 1 : n-1)` (trừ Kronar 1 vòng), chuyển sang công thức sát thương Elden (`BossCombat.hurtWithEldenDamage`, `0,90×`).
- **Chống vượt cấp (Over-level Scaling — `BossBalance.java`, `BossCombat.java`, `MobBalance.java`, `Threat.java`):**
  - 20 boss chiến dịch tính cấp hiệu dụng tổ đội `effLv = round(0,60 × maxLv + 0,40 × avgLv)` (giữ đỉnh trong `partyLv19`). Đệm an toàn `2` cấp so với `baseLevel(id)` (`LORD_LEVEL = {6,11,16,22,28,34,40,47,50}`, Kẻ giữ ấn `-1`, Hộ vệ `-2`).
  - Vượt `ex` cấp: HP `1 + 0,08·ex + 0,0025·ex²` (trần `4,0×`), Công `1 + 0,045·ex` (trần `2,10×`), Phá thế `+2%·ex` (trần `1,40×`).
  - Boss mod ngoài & quái ngoài chiến dịch trong `Threat.partyHit` dùng `MobBalance.overLevelRatio` (bổ sung fallback chủ đạn `Projectile.getOwner()`, lưu `solPartyLv`) kết hợp cùng `SoulScale`.
- **Quái Overworld thích ứng (`MobBalance.java`, `Threat.java`, `Campaign116.java`):**
  - Áp dụng cho quái thù địch (`grade <= 1`) tại `minecraft:overworld` ngoài vùng an toàn 128 khối (`!Campaign116.safe(m)`):
    - HP mục tiêu (`overworldTargetHp`): `60%` công nền theo cấp + `40%` công trang bị/phép thực tế × số đòn mục tiêu (`4,2` / `6,0` / `9,0` / `14,0` theo bậc; `×1,15` khi dưới `Y < 0` hoặc ban đêm).
    - Sàn sát thương sau giáp (`overworldDamageFloor`): tỉ lệ theo `player.getMaxHealth()` (`16% / 19% / 23% / 28%`; `×1,20` khi `Y < 0` hoặc ban đêm), giảm tối đa `38%` nhờ giáp và độ cứng giáp.
    - Tốc độ di chuyển (`Campaign116.applyEarth`): cộng `+5%..+12%` (`+2%` nếu `Y < 0` hoặc ban đêm) ngay cả khi `stage == 0` ngoài vùng an toàn.
- **Hồi sinh Co-op (`BossReviveRules.java`, `BossRevive.java`):**
  - Giữ nguyên bộ hẹn giờ cũ (`DOWN=400`, `SAVE=80`, `GIVE_UP=40`, `RESET=6000`, `SHIELD=60`, `waitTicks = 200/300/400` tick, không giới hạn số lần hồi sinh).
  - **Cứu bằng tay (`stand(q, true, false)`):** **KHÔNG dính debuff.**
  - **Tự hồi sinh hết giờ (`spawnNear(p, q, true)`):** Dính **Chậm I + Yếu I trong 5 giây** (`100` tick). Cả đội ngã (`fallback`) và thắng boss (`won`) không dính debuff.
  - **Boss hồi máu khi có người gục (co-op, không wipe):** `2P: 3%`, `3P: 4%`, `4P: 5%`, `5P: 6%`, `6P: 7%`, `7P+: 8%` HP tối đa (gửi thông báo cả actionbar lẫn chat để không bị đè bởi `solrpg.revive.alert`).
- **4 cơ chế Soulsborne (`BossBalance.java`, `BossMind.java`, `BossCombat.java`, `SoulFight.java`, `Sol.java`):**
  1. **Mệt mỏi Estus & Đọc hành động uống thuốc:** Trong trận boss (`SoulFight.engaged` trong 40 tick), hồi máu từ thức ăn giảm dần `100% / 70% / 45% / 25%` (tự phai sau `25s` / `500` tick, xóa khi hồi sinh). Boss tăng ưu tiên nhắm người đang ăn/uống (`5 → 14`), cộng `+42` điểm chọn chiêu truy kích/lướt (`16 → 42`) và cắt ngắn nghỉ hồi thế còn tối đa `4` tick.
  2. **Đổi mục tiêu giữa combo & Sóng phá vây chống hội đồng:** Trong co-op (`chain > 0`, `party >= 2`), boss có `55%` xác suất chuyển hướng mục tiêu trong `40` tick (`solSwitchFocus`/`solSwitchUntil`) sang người đang uống thuốc, đánh xa hoặc gây sát thương vượt trội (`> 1,15×`). Khi `>= 2` người đứng trong `5,5` khối và `>= 2` người vừa gây sát thương trong `50` tick: cảnh báo `18` tick (vòng lửa đỏ + tiếng gầm) rồi nổ sóng `r=6,2` (`0,72×` ATK, có thể nhảy né nếu `!onGround && dy > 1,1`), hồi chiêu `320` tick.
  3. **Chuyển pha Siêu giáp, Sóng chấn động & Cuồng nộ Pha 3:** Khi chuyển Pha 2/3, boss nhận giảm `-65%` sát thương nhận trong `35` tick (`PHASE_ARMOR_MULT = 0,35`), xóa `50%` thanh phá thế hiện có (nếu chưa vỡ thế), cảnh báo vòng lan rộng `22` tick rồi nổ `r=7,0` (`0,65×` ATK + hất văng). Pha 3 cắt thêm `×0,88` thời gian nghỉ hồi thế (tối thiểu `3` tick).
  4. **Vỡ Thế khi đỡ thụ động (`Guard Break`):** Đỡ thường (không phải parry chuẩn) trước chiêu nặng (`hit >= 30`) rút `max(6, 30% maxStamina)` qua `EpicFightCompat`; nếu thể lực chạm `<= 0,05` (hoặc đỡ bằng khiên vanilla khi không có Epic Fight) thì vỡ thế: khóa vật phẩm `40` tick, Chậm II `24` tick và đánh dấu `solGuardBreakUntil` (`+60` tick) khiến đòn kế tiếp của boss gây thêm `+25%` sát thương.
- **Tùy chỉnh trong `config/astra.properties` (`WorldRules.java`):** `coop.hp`, `coop.damage`, `overlevel.hp`, `overlevel.damage` (mặc định `1.0`, giới hạn `[0.25, 4.0]`).

### Hiệu ứng 3 trạng thái Đỡ thường / Đỡ chuẩn / Vỡ Thế (dịu mắt, chống bloom)

- **Phạm vi:** Áp dụng cho **cả 20 boss chiến dịch** (`BossCombat`, `SoulFight`), boss mod ngoài, quái thường và Kael sparring, trên **cả Epic Fight lẫn khiên vanilla** (`EpicFightCompat.TAKE_DAMAGE_INCOME` + `BossSpecialEffects.LivingShieldBlockEvent` + nhánh ôm khiên phá thế `> 8` tick ở `BossCombat.java`).
- **Tài nguyên & chống chói (`GuardFxRules.java`, `GuardFxClient.java`):**
  - Không thêm texture/asset mới, **bỏ hoàn toàn** nháy viền HUD, sao trắng additive và phản sáng sàn.
  - Vẽ 3D bằng `RenderType.entityTranslucent` (tránh bloom gắt khi bật shader Photon/Iris), mặt phẳng 2 chiều thấy rõ cả từ góc nhìn đồng đội, tự làm dịu ở góc nhìn F1 qua `Ultra.clarity`.
- **Phân biệt 3 trạng thái:**
  - **Đỡ bình thường (`BLOCK`):** Cung thép mảnh nhỏ (`0.16 → 0.34b`, `4t`, `#8FA4B8`, alpha `0.40`) + `4–5` tia ngắn tạt ngang/rơi xuống + rung nhẹ (`0.20`, `3t`) + `SHIELD_BLOCK` trầm.
  - **Đỡ chuẩn (`PARRY`):** Vòng vàng đồng mảnh (`0.18 → 0.72b`, `6t`, `#D9A441`, alpha `0.68`) + dấu xẹt `X` gọn (`#EBD28C`, `2.6t`) + `11–12` tia lửa tỏa 360° rơi xuống + rung gọn (`0.38`, `4t`) + nhịp FOV nhẹ (`-0.9° → +1.2°`, `4t`, tôn trọng `zoom`/`reducedFlash`) + âm "Keng!" 3 lớp (`ANVIL_LAND` + `AMETHYST_BLOCK_CHIME` + `PLAYER_ATTACK_CRIT`).
  - **Vỡ Thế (`BREAK`):** Vòng đỏ gạch nứt làm **4 mảnh cung rời** (`0.22 → 0.62b`, `7t`, `#C94438`, alpha `0.65`) + `7` tia rơi xuống + rung đầm (`0.65`, `6t`) + `SHIELD_BREAK` + `GLASS_BREAK`. Nhánh ôm khiên `> 8` tick trước đòn nặng (`Cue.HEAVY`, gồm cả `hit >= 30` và chiêu lao `rush`) ở `BossCombat.java` giờ cũng áp đủ Chậm II `24t` + `solGuardBreakUntil` (`+60t`, `+25%` sát thương đòn kế) đồng nhất với `SoulFight`.
- **Mạng & đồng bộ co-op (`SolMagicNet.GuardFxPayload`):** Broadcast bán kính `48` block, bảo vệ Dedicated Server bằng `FMLEnvironment.dist.isClient()`, chống phát trùng cùng 1 tick theo ưu tiên `BREAK > PARRY > BLOCK`, dọn sạch map khi `ServerStoppedEvent` và reset client khi đổi chiều/thoát world. Giảm số tia lửa xuống `45%` (tối thiểu `2`) khi `Low FX` hoặc `reducedFlash`.

### Nâng cấp AI, Chống kẹt góc, Tempo & 3 Chiêu Chiến Thuật theo bản sắc (2026-12-31)

- **Chống kẹt góc (`BossCombat.java`, `BossMind.java`):** Quét 6 hướng mở rộng (`±45°, ±90°, ±135°`), bỏ lỗi tự lùi vào góc khi `dist < 4` (trượt ngang khi bị chặn sau lưng), leo bậc `2.05` block khi `stuckTicks >= 12`, và Shadow-Step thoát góc (`stuckTicks >= 32` hoặc mất tầm nhìn `>= 40t`) ra ô sàn hợp lệ cách mục tiêu `4.5–7.0` block (có hiệu ứng khói/âm thanh rõ ràng).
- **AI thông minh & Tracking công bằng (`BossBalance.trackingEnd`, `BossMind.java`, `BossCombat.java`):**
  - Xoay bám mỗi `2` tick (`0.55–0.65 rad`), kéo dài cửa sổ bám `+35%` đoạn `lock → hit` nhưng **luôn khóa hướng trước `hit` tối thiểu `5` tick** để người chơi căn nhịp né/parry công bằng; nâng trần `lead()` lên `2.5` block và thêm bước rướn cận chiến (Forward Lunge `0.42b/t`) trong 4 tick cuối trước khi khóa hướng.
  - Phản xạ uống máu cắt `rest` xuống `3` tick; P3 tăng biến hóa `hold` bắt né sớm (`SoulRules.hold`); rút ngắn nghỉ combo (`SoulRules.rest`).
  - Co-op: tỉ lệ đảo mục tiêu giữa combo `70%` ưu tiên người đang cứu tay (`BossRevive.rescuing`, `+60` điểm) / uống máu / bắn xa; Sóng Phá Vây hồi chiêu `220t`, cảnh báo `16t`, sát thương `0.85×` và phá khiên nếu ôm khiên chịu đòn.
- **3 Chiêu Chiến Thuật gán đúng 1 chiêu theo bản sắc boss (`BossBalance.Tactic`, tuân thủ nguyên tắc chết có lý do & đọc được):**
  - `AFTERSHOCK` (`ares_varkhan`, `jupiter_cyclops`, `saturn_ember_guard`, `nereion`, `earth_root_guard`): P2+ sau đòn nặng (`hit >= 35`), cảnh báo vòng lửa `14t` rồi nổ dư chấn (`0.70×`, **nhảy cao > 0.7b né được**).
  - `SPLIT_MARK` (`vespera`, `jovian`, `anulus`, `kronar`, `ourion`, `gaia`): Co-op `>= 2P` hoặc P3 gắn ấn tối đa `min(3, số người)` với vòng đỏ thu hẹp `28t` + âm thanh đếm nhịp (trừ người đang có khiên hồi sinh; trần sát thương chồng chéo `1.35×` chống one-shot).
  - `GAP_DASH` (`mercurios`, `mars_war_boar`, `uranus_dawnless_stag`, `typhon`, `aethon`): khi mục tiêu thả diều `> 11b` liên tục `2.5s`, cảnh báo gầm + vệt sáng `12t` rồi lướt tới cách `3.2–4.8b` và dừng `6t` trước khi ra đòn.
  - Giữ sạch 3 Hộ Vệ dạy cơ bản / cơ chế riêng (`mercury_door_keeper`, `venus_breath_counter`, `neptune_black_tide_guard`). Trùm cuối `sol_aureon` (`SOVEREIGN`) luân phiên `AFTERSHOCK` và `SPLIT_MARK` với cooldown chung (không chồng chiêu).
- **Tempo đồng bộ (`BossArt.Cast.tempo`), Máu & Sát thương (`BossBalance.java`, `SoulScale.java`, `BossReviveRules.java`):**
  - `Cast.tempo` đồng bộ cả server (`BossCombat`, vá check `prevT < target && t >= target`) lẫn client (`BossRenderer`): Hộ Vệ `1.08 / 1.16 / 1.24×`, Chúa Tể & Á Thần `1.12 / 1.22 / 1.32×`, Co-op `+0.03×/người`, trần `1.42×`.
  - Tăng HP nền `SOLO` (`+45%` Ch.1–4, `+30%` Ch.5–9), HP Co-op Chúa Tể (`2.85× / 5.00× / 7.40×` ở 2/3/4P), boss hồi máu khi đồng đội gục `4%–10%` (`BossReviveRules`), tăng ATK nền `+25%`, `moveMotionValue` (`0.85 / 1.28 / 1.85`), hạ trần `negation` từ `72% → 65%`, và tăng `SoulScale.attack` (`1.00 → 2.40`).
