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
`Eclipse/Threat.java` điều chỉnh sự kiện sát thương trực tiếp có nguồn Mob hoặc người chơi trong world bật Sites. Cấp hiệu dụng lấy sàn chương cộng 75% phần vượt sàn của trung bình cấp RPG đã ghi nhận, giữ đỉnh trong trận. Đếm tối đa 12 UUID trên mỗi quái trong bán kính 64 khối khi trao đổi sát thương. Reset khi đã hồi đầy và nghỉ hơn 2400 tick. Mỗi thành viên thêm tăng độ bền boss 105% và sát thương 10% (trần bonus nhóm 65%). Quái thường tăng 7% độ bền và 3% sát thương mỗi cấp sau cấp 1. Bật `-Dsol.audit=true` để ghi SOL_DMG tại bước xử lý trước sát thương. Xem [kế hoạch Anti](ANTI-CONQUEST-QA.md).


## Điều kiện Epic Fight và triệu hồi V3

Ritual.java kiểm tra isEpicFightMode ở phía server. Đòn tấn công sinh vật và sát thương có nguồn người chơi hoặc chủ sở hữu truy được bị hủy khi tắt chế độ chiến đấu. Nhắc phím theo keybind mỗi 40 tick. Sát thương môi trường không có chủ cần kiểm thử riêng.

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
