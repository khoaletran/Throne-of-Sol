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
  1. **Đỡ** một đòn của phân thân bằng kiếm trong chế độ chiến đấu. Đỡ thường hoặc đỡ chuẩn đều được tính.
  2. **Né** ba lần bằng [Left Alt]. Tính mỗi lần kỹ năng né hợp lệ, kể cả khi không bị đánh. Kael đứng chờ. Hai bài đầu không gây mất máu.
  3. **Thực chiến** chỉ yêu cầu hạ phân thân 75 HP. Không khóa kết liễu, không tăng tốc hoặc phản kích khi chém liên tiếp.

Kael vào thế lấy đà 20 tick trước đòn đánh. Người chơi canh bằng động tác, không có chữ, âm báo hay hạt báo đòn. Phân thân xuất hiện trên sàn gần tầm chân và vẫn rơi xuống nếu trượt khỏi mép. Mỗi người có một phân thân mang tên mình, ghép bằng UUID phiên tập. Chặn đánh và sát thương chéo kể cả đạn và đòn lan. Chỉ chủ được ghi nhận hoàn thành.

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
- Tâm Bạo dùng hai biên tại 18 và 36 khối theo V3BodyNuclearSwordServer. Dấu đất tồn tại trong 12 tick nén và 6 tick chờ. Âm nổ gắn với gói wave pha 2. Các thông số này thay cho dự kiến R20 trong tài liệu mỹ thuật cũ.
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

- Vết Rạch dùng DRAG. Giữ phím thi triển để khóa A, kéo tâm ngắm đến B rồi thả. Máy chủ lấy vật thể sống hoặc mặt khối gần nhất trong 18 khối. Nếu B hướng vào không khí thì dùng khoảng cách từ mắt tới A. Đường dài 0,2–18 khối, dung sai 0,35 khối. Chém ngay một lần trên đoạn, không phóng đạn. Đổi chiêu, mở menu hoặc giữ đủ 120 tick sẽ hủy. Đầu mút khuất hoặc đường quá ngắn không tốn Mana. Đòn hợp lệ rạch đất đá trên đoạn trong 8 giây và dừng ở khối không thể phá.
- Phân Tuyến và Khe Gãy dùng CHARGE, phóng ngang theo yaw. Chữ X chỉ trúng một lần. Khe Gãy tụ 30 tick, hình rộng 42 khối, vùng trúng rộng 25 khối.
- Thiên La Trảm giữ ID sol_luoi_ran để tương thích biểu tượng, âm thanh và save. Các nút bạc nối thành lưới. Mỗi nút chớp theo fireTick, sau đó lưới siết lại. Giữ giới hạn hai lần trúng mỗi mục tiêu. Lưới phụ và lúc siết không gây thêm sát thương.
- Đoạn Giới mở bằng bốn vết đỏ, phủ sắc đỏ trong bán kính 28 khối. Mỗi vệt kéo dài 10 tick và lệch pha. Giảm chớp giới hạn 20 thay vì 42 vết. Vùng đứng yên tối đa 180 tick, bấm lại hoặc rời vùng để hủy.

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
- Tia Sớm và Xuyên Quang đi theo đường ngắm, dừng ở vật cản. Tách Quang tạo lăng kính trong tầm 16 khối, tách tia tới 2, 3 hoặc 4 mục tiêu nhìn thấy trong bán kính 6 khối tùy mức tụ, thêm một khi có gương. Mỗi mục tiêu trúng một lần. Màn Quang đánh từ trên xuống. Hội Tụ khóa nền dưới điểm ngắm khi thả chiêu, tầm ngắm 48 khối. Khi ngắm ngang hoặc lên trời mà không trúng mục tiêu, dò nền cách 24 khối về phía trước. Cột sáng giáng thẳng từ độ cao 24 khối trong 6 tick. Trong bán kính 4,5 khối, sáu nhịp cách nhau 6 tick gây sát thương lên địch và xóa độc, yếu, chậm cho đồng minh.
- Thập Lục Thần Giáo hiển thị 2 hoặc 3 model tùy chất lượng, giữ 5 nhịp sát thương. Thiên La chỉ gây sát thương khi hộp va chạm cắt thành hoặc mái vòm tơ đang co. Đứng hẳn bên trong không mất máu theo nhịp hoặc khi lồng biến mất.
- Hồi Lưu, Triều Đảo, Mắt Xoáy, Kéo Tâm và các vùng đặt trên địa hình dùng `NaturalPowersServer.groundPoint`. Khi ngắm vào tường, máy chủ dò thẳng xuống phía ngoài mặt tường. Khi ngắm trượt, máy chủ dò theo hướng ngang tối đa 12 khối trong tầm chiêu rồi dò xuống. Nhật Thực và các vùng lấy người tung chiêu làm tâm dò ngay dưới chân. Dùng độ cao mặt va chạm hoặc mặt chất lỏng, kể cả bậc nửa khối. Nếu không tìm được nền thì hủy đặt vùng. Tâm sát thương và hiệu ứng lấy cùng tọa độ.
- Các đòn định hướng Hỏa, Lôi, Thủy, Băng, Gió, Ánh Sáng, Thạch và tia Hạt Nhân lấy trục nhìn từ mắt. Lưới Tơ kiểm tra giao điểm trên đường ngắm để tránh kéo lệch sang quái đứng bên cạnh. Chiêu lướt và vùng đặt dưới đất giữ cách xác định hướng riêng.
