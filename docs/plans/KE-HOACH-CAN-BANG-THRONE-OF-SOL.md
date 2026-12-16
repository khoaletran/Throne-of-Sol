# Throne of Sol: kế hoạch làm lại tiến độ RPG và cân bằng Cửu Tộc

**Trạng thái:** Kế hoạch thiết kế và kiểm thử. Bản rà soát 16/12/2026. Đã triển khai bản Balance Test, chưa nghiệm thu toàn tuyến. Chỉ chạy trên save thử riêng.
**Chuẩn cân bằng:** solo, chế độ **Tiêu chuẩn**. Khắc nghiệt và Ác mộng là thử thách tự chọn; giữ hệ số hiện tại và không dùng làm mốc cân chỉ số tộc.
**Bản đối chiếu:** solrpg 1.1.4-beta và sol-habitats 1.3.0-beta. Đã kiểm tra awakened-1.26.1-1.21.1.jar và config/awakened-rules-server.toml trong profile Throne Of Sol.

## 1. Mục tiêu và phạm vi

- Người chơi được vào đánh boss khi chưa đạt cấp khuyến nghị, miễn đã mở đúng cổng theo truyện. Thiếu cấp chỉ làm build yếu hơn vì ít điểm; không thêm debuff vì chênh cấp.
- Có thể thắng bằng cách đọc đòn, né, đỡ và làm đúng cơ chế. Nếu chưa thắng, có thể quay lại sau khi lên cấp hoặc đổi trang bị.
- Tuyến chính ở Tiêu chuẩn phải chơi được với cấp 50 và trang bị đúng chương. Cấp 51–60 là luyện thêm, không phải điều kiện ngầm để phá đảo.
- Giữ ID, thứ tự chương, điểm neo nhiệm vụ, chìa, cổng, map, boss và cơ chế mở cửa hiện có. Không đổi thao tác R dùng để chuyển góc nhìn và bật combat Epic Fight.
- Không thêm kỹ năng chủ động theo tộc. Giữ cấp tộc C1/C2/C3 riêng với cấp nhân vật.

## 2. Bỏ cấp sàn của người chơi, dùng cấp khuyến nghị

1. Bỏ việc Sol tự kéo cấp nhân vật lên theo tiến độ truyện (TD) hoặc số nhiệm vụ phụ. TD vẫn ghi nhận tiến độ và mở nội dung như cũ.
2. Cấp đề nghị chỉ hiện trong bảng nhiệm vụ hoặc trước cửa sân. Không đặt một điều kiện kiểm tra cấp mới khi vào sân. Giữ những điều kiện cốt truyện độc lập với cấp.
3. Giữ mốc cấp 15 và 28 cùng điều kiện truyện hiện có để tiến hóa C2/C3. Đây là khóa tiến hóa tộc, không phải khóa vào sân boss.
4. Thí dụ: nếu Sao Hỏa đề nghị cấp 16, người cấp 12 vẫn được vào và đánh; game không tự nâng lên 16. Người đó có thể quay lại sau khi lên cấp 16 hoặc chuẩn bị đồ tốt hơn.

Đề xuất lấy đầu khoảng làm mốc thử sớm, cuối khoảng làm mục tiêu trước trận chính. Tính từ cấp 1. Thưởng thắng trận chỉ tính vào chặng sau.

| Chương | Cấp thử | XP tích lũy ở cuối khoảng | XP cần thêm từ mốc trước |
|---|---:|---:|---:|
| Sao Thủy | 3–6 | 1000 | 1000 |
| Sao Kim | 7–11 | 3250 | 2250 |
| Sao Hỏa | 12–16 | 6750 | 3500 |
| Sao Mộc | 17–22 | 12600 | 5850 |
| Sao Thổ | 23–28 | 20250 | 7650 |
| Sao Thiên Vương | 29–34 | 29700 | 9450 |
| Sao Hải Vương | 35–40 | 40950 | 11250 |
| Trái Đất | 41–47 | 56350 | 15400 |
| Mặt Trời | 48–50 | 63700 | 7350 |

Các mốc chỉ là giả định kiểm thử. Sau playtest, chỉnh mốc đề nghị theo đồ và XP thật; không biến mốc thành rào cản.

## 3. XP RPG: một thanh, nhiều cách lên cấp

Dùng cùng XP nhân vật đang hiện trong bảng **K** và nối với The Awakening. Không dùng XP vanilla, thông thạo năng lực hoặc một thanh XP riêng của Sol để thay thế.

| Nguồn | Quy tắc |
|---|---|
| Nhiệm vụ chính, Hộ Vệ, Chúa Tể | XP RPG thật, trao một lần theo mốc. Nếu boss và nhiệm vụ cùng báo xong một mốc, chỉ phát một gói XP. |
| Nhiệm vụ phụ, đền, khám phá | Thưởng lần đầu. Đây là đường bù cấp cho người không muốn farm một bãi quái. |
| Quái, tinh anh, đấu trường có thể lặp lại | Cho luyện thêm ở nhịp vừa phải. Không để quái quá yếu, quái do người chơi triệu hồi hoặc spawn vô hạn thành nguồn tốt nhất. Nếu chia XP co-op, tính người đóng góp chứ không chỉ người ra đòn cuối; cân co-op riêng. |
| Nhân Tộc | C1/C2/C3 được **+5/8/10% XP RPG hợp lệ**. Bỏ bonus XP vanilla. Lưu phần lẻ để tích lũy; không làm tròn lên từng lượt và không nhân lệnh admin, XP chuyển save hay điểm lúc lên cấp. |

### Tính thưởng nhiệm vụ

Trong JAR đã kiểm tra, `SkillFormula.xpForNext(L)` trả về `100 + 50 × (L − 1)`. Từ cấp 1 đến cấp L cần `25 × (L − 1) × (L + 2)` XP. Mốc cấp 15 cần 5.950 XP, cấp 28 cần 20.250 XP. Tiến hóa vẫn cần đủ điều kiện truyện và vật phẩm. Từ 50 đến 60 cần thêm 27.750 XP, đạt tổng 91.450 XP.

`SkillSystem.award` nhân đầu vào với `ServerRules.xpGain()` một lần. Profile đặt `gainMultiplier = 1.0`. Bảng tính XP thực nhận của tộc thường. XP dùng kiểu double, giữ phần lẻ khi nhân thưởng Người. Thử 20 lượt × 1 XP ở C1 phải được 21 XP khi hệ số bằng 1.

1. Chạy tuyến chính bằng tộc thường, ghi riêng XP tự động của Awakened, XP quái và thưởng mốc. Loại lượt farm, nhiệm vụ phụ và khoản trùng nguồn.
2. Lấy XP cần thêm trừ XP tự nhiên và thưởng đã có. Chỉ chia phần thiếu dương cho các mốc bắt buộc trước trận. Ví dụ Sao Hỏa từ 11 lên 16 cần 3.500 XP. Nếu đo được 1.200 XP tự nhiên và chưa có thưởng khác thì còn 2.300 XP để chia.
3. Thử lại trên đường ít giao tranh và đường thông thường. Ghi cấp trước khi vào sân. Nếu thiếu, chỉnh thưởng cố định. Nếu thừa, kiểm tra phát trùng trước khi giảm thưởng. Không tự bù theo cấp từng người.

### Phân bổ XP đã duyệt để thử nghiệm

Mỗi chặng dự kiến dành 30% cho nhiệm vụ chính, 15% cho Hộ Vệ, 25% cho boss và 30% cho mob. Nhiệm vụ phụ và khám phá thưởng thêm. Để giữ nguyên thưởng từng boss và đạt mục tiêu **trước trận**, bảng dưới chuyển XP boss sang chặng kế rồi cân phần chênh lệch vào nhiệm vụ chính. Nếu chặng thiếu Hộ Vệ, chuyển khoản đó sang nhiệm vụ bắt buộc trước trận. Các cột đã bao gồm XP tự động cùng nguồn.

| Trước boss | Nhiệm vụ chính | Hộ Vệ | Boss trước | Mob dự kiến | Tổng chặng | Thưởng khi thắng, tính sau trận |
|---|---:|---:|---:|---:|---:|---:|
| Sao Thủy | 550 | 150 | 0 | 300 | 1000 | 250 |
| Sao Kim | 987 | 338 | 250 | 675 | 2250 | 562 |
| Sao Hỏa | 1363 | 525 | 562 | 1050 | 3500 | 875 |
| Sao Mộc | 2342 | 878 | 875 | 1755 | 5850 | 1462 |
| Sao Thổ | 2745 | 1148 | 1462 | 2295 | 7650 | 1912 |
| Sao Thiên Vương | 3285 | 1418 | 1912 | 2835 | 9450 | 2362 |
| Sao Hải Vương | 3825 | 1688 | 2362 | 3375 | 11250 | 2812 |
| Trái Đất | 5658 | 2310 | 2812 | 4620 | 15400 | 3850 |
| Mặt Trời | 192 | 1103 | 3850 | 2205 | 7350 | 1837 |

Nếu vào trận cuối vừa đủ cấp 50, thưởng 1.837 XP của Mặt Trời còn để lại 25.913 XP cần kiếm để lên 60 đối với tộc thường ở hệ số 1.

### XP mỗi lần hạ mob

| Vùng | Thường | Mạnh | Tinh anh | Mini boss |
|---|---:|---:|---:|---:|
| Hạ Giới khởi đầu | 3 | 6 | 15 | 40 |
| Sao Thủy | 5 | 10 | 25 | 60 |
| Sao Kim | 8 | 16 | 40 | 100 |
| Sao Hỏa | 12 | 24 | 60 | 150 |
| Sao Mộc | 18 | 36 | 90 | 225 |
| Sao Thổ | 24 | 48 | 120 | 300 |
| Sao Thiên Vương | 30 | 60 | 150 | 375 |
| Sao Hải Vương | 36 | 72 | 180 | 450 |
| Trái Đất | 45 | 90 | 225 | 560 |
| Mặt Trời | 55 | 110 | 275 | 690 |

XP mob đưa vào `award` = XP gốc × hệ số chênh cấp × hệ số nguồn sinh × hệ số tộc. Đặt Δ = cấp người chơi − cấp mob.

| Δ | ≤ −6 | −5 đến −3 | −2 đến 2 | 3 đến 5 | 6 đến 10 | 11 đến 15 | ≥ 16 |
|---|---:|---:|---:|---:|---:|---:|---:|
| XP | 125% | 110% | 100% | 80% | 50% | 25% | 10% |

- Mob tự nhiên nhận 100%, spawner 30%, động vật thụ động và mob do người chơi triệu hồi 0%. Không giới hạn XP ngày.
- Thưởng mốc lần đầu không giảm theo cấp và không cộng thêm XP mob cho cùng boss. Tái đấu hợp lệ chỉ nhận 15% thưởng boss, không phát lại nhiệm vụ.
- Kiểm thử Người C2 cấp 16 hạ tinh anh tự nhiên Sao Mộc cấp 22 ở hệ số máy chủ 1. Kết quả phải là 90 × 1,25 × 1,08 = 121,5 XP.
- Trước triển khai, xác định cấp tham chiếu cho mob thiếu cấp và đo số mob thực gặp từng vùng để kiểm tra ngân sách.

## 4. Cấp 1–60 và năm nhánh cộng điểm

**Mỗi cấp lên thật sự nhận đúng 3 điểm.** Cấp 1 có 0 điểm từ lên cấp. Cấp 15 có **42**, cấp 28 có **81**, cấp 50 có **147**, cấp 60 có **177**. Điểm Sao và nâng kỹ năng là quỹ riêng.

Mỗi lần cộng tiêu 1 điểm; giá trị mỗi điểm cố định, không giảm về cuối. Không chia điểm tự động, không khóa nhánh theo tộc. **Trần chung thử nghiệm: 60 điểm mỗi nhánh.**

| Nhánh | Thưởng mỗi điểm | Thưởng nếu cộng đủ 60 |
|---|---|---|
| Máu | +0,75 HP tối đa | +45 HP |
| Công | +0,40 sát thương vũ khí vật lý (cận chiến và cung) | +24 sát thương |
| Sức Bền | +0,50 Stamina và +0,5% tốc hồi gốc | +30 Stamina và +30% tốc hồi |
| Mana | +1,25 mana tối đa và +0,05 mana/giây | +75 mana và +3 mana/giây |
| Ma Lực | +0,75 điểm phần trăm Ma Lực | +45 điểm phần trăm Ma Lực |

- Không cộng giáp từ nhánh Máu; Sức Bền tăng tốc hồi Stamina theo bảng, không hồi tức thời khi cộng điểm. Trang bị và đặc tính tộc vẫn có thể thưởng các giá trị đó.
- Không cộng Công cho phần sát thương phép. Phân biệt phần vật lý và phần phép của đòn lai. Một lần đánh không lấy lại cùng khoản bonus Công nhiều lần trên cùng mục tiêu do nhiều sự kiện hoặc nhiều tia của cùng đòn.
- Bảng K hiện số **trước → sau** đúng với máy chủ; thống nhất tên Mana và Stamina. Một chỉ số chỉ có một nguồn cộng điểm nhân vật. Kiểm tra Sol và Awakened không cùng ghi trùng HP, Mana hoặc Stamina.
- Cho một lần hoàn điểm miễn phí sau Kael; những lần sau dùng cơ chế hoàn hiện tại. Hoàn điểm không đổi cấp, tộc hay tiến độ.
- Cấp thật 51–60 có thể kiếm qua XP, nhưng không đẩy đường sức mạnh quái/boss solo Tiêu chuẩn lên.

**Ba build cấp 50 để đối chiếu — thứ tự Máu / Công / Sức Bền / Mana / Ma Lực:**

- Võ sĩ: 32 / 60 / 45 / 10 / 0 → +22,5% tốc hồi Stamina, +24 HP, +24 Công, +22,5 Stamina (và +12,5 mana, +0,5 mana/giây).
- Hộ vệ: 60 / 35 / 52 / 0 / 0 → +26% tốc hồi Stamina, +45 HP, +14 Công, +26 Stamina.
- Pháp sư: 35 / 0 / 12 / 40 / 60 → +6% tốc hồi Stamina, +26,25 HP, +6 Stamina, +50 mana, +2 mana/giây, +45 điểm % Ma Lực.

Đây là ví dụ thử, không phải mẫu áp đặt.

## 5. Chỉ số và đặc tính Cửu Tộc

Các bộ ba số lần lượt là **C1 / C2 / C3**, không cộng dồn từng cấp. Số cộng sát thương theo họ vũ khí là số cộng thẳng. Giữ tùy chọn vũ khí chung cho mọi tộc.

| Tộc | Thưởng và đặc tính | Điểm yếu |
|---|---|---|
| Người | +2/4/6 HP; +2/4/6 Stamina; +5/8/10% XP RPG | Hồi mana −5%. Không thưởng họ vũ khí riêng. |
| Điểu | +8/14/18% tốc chạy; giảm 25/50/65% sát thương rơi; lướt ngắn, không bay tự do | −4/−3/−2 HP, −15% kháng đẩy. Giáp nặng giảm 35% quãng lướt, không xóa lướt hay giảm chống rơi. |
| Người Lùn | +1,6/2,8/4 sát thương cận chiến; +1/2/3 giáp; giảm 10/18/25% Stamina tốn khi đỡ; kháng độc 20/35/50% | −15% mana tối đa, cỡ 0,85×, −0,4 block tầm đánh cận chiến. Không bonus đào nhanh. |
| Tộc Băng | +2/3/4 giáp; kháng băng 30/45/60%; miễn đóng băng do tuyết bột. Riêng C2: hai đòn liên tiếp lên một mục tiêu gây Chậm I trong 1 giây, hồi riêng 6 giây/mục tiêu. C3 thay bằng Hàn Sương. | Nhận thêm 35/25/20% sát thương lửa. |
| Thạch | +3/6/9 HP; +2/4/6 giáp; +25/40/60% kháng đẩy | Tốc chạy −8/−7/−6%; tốc đánh −8%; cỡ 1,06/1,12/1,18×. |
| Triều | +2/3/4 HP; +40/70/100% tốc bơi; +25/50/75% tốc đào dưới nước so với tộc thường cùng điều kiện; thở dưới nước | Chạy trên cạn −5/−3/0%; nhận thêm 20% sát thương lửa. Mưa không tính là đang bơi. |
| Tinh Linh | +15/22/30% mana tối đa tính trên mana gốc; +1,2/2,4/3,6 sát thương cung; +4/7/10 điểm % Ma Lực | −4 HP, −10% sát thương cận chiến. Bonus mana không nhân lên số mana đã cộng từ điểm. |
| Ác Quỷ | Kháng lửa 35/55/75%; hút máu cận chiến 5/8/10% trên sát thương thực gây ra, tối đa 2 HP mỗi lượt đánh | −6 HP; nắng trực tiếp −2 giáp, vào bóng râm hết phạt. Một nhát quét không nhân trần hồi theo số mục tiêu. |
| Long | +2/4/6 HP; +2/4/6 sát thương đại kiếm; kháng lửa 15/30/45%; cỡ 1,03/1,07/1,12× | +20% hao đói đối với hoạt động vốn tiêu hao, không tự hao lúc đứng yên, bỏ phụ phí theo đòn trúng. Nhận thêm 20% sát thương băng. |

Tỉ lệ model, hitbox và tầm đánh phải xác minh riêng. Giảm tầm tương tác khối không tự giảm tầm đánh Epic Fight. Kích thước hitbox không được kẹt đường làm nhiệm vụ.

### Passive C3

| Tộc | Điều kiện và hiệu ứng | Hồi |
|---|---|---|
| Người – Ý Chí Quang Miện | Đòn địch kéo máu từ ≥30% xuống dưới 30%: nhận 4 HP hấp thụ trong 8 giây; không cứu đòn chí tử. | 30 giây |
| Điểu – Thuận Phong | Né tránh được đòn: đòn cận chiến kế trong 4 giây +15%. Né trên đất cũng tính; lăn không có đòn không kích. | 10 giây |
| Người Lùn – Bền Bỉ Phường Đúc | Parry thật: hồi 2 HP; đòn kế trong 4 giây lên mục tiêu có ít nhất 6 giáp thêm 2 sát thương. Không bắt buộc cầm búa. | 12 giây |
| Băng – Hàn Sương | Ba đòn lên cùng mục tiêu trong 5 giây: Chậm II trong 2 giây. Nếu miễn Chậm, giảm 10% đúng một đòn tiếp theo nó đánh trúng chính người chơi Tộc Băng trong 4 giây, không chồng dấu. | 10 giây/mục tiêu |
| Thạch – Bức Tường Bazan | Đòn vật lý từ địch có ít nhất 6 sát thương trước giáp: giảm 25% phần còn lại sau giáp trên chính đòn đó. Không cần đứng yên; không tính rơi, lửa và đòn đỡ hoàn toàn. | 12 giây |
| Triều – Hồi Triều | Stamina dưới 40% và đòn trực tiếp trúng địch: hồi 5 trên cạn hoặc 9 khi đang bơi. | 12 giây |
| Tinh Linh – Mạch Rừng Cổ | Trong 5 giây đánh trúng bằng cung và phép có tốn mana: hồi 6% mana gốc. Một mũi tên phép không tính cả hai lượt. | 15 giây |
| Ác Quỷ – Khát Máu Nhật Thực | Tự hạ quái thù địch: hồi 2 HP và 8 Stamina. Không tính vật nuôi hay quái tự triệu hồi. | 10 giây |
| Long – Huyết Mạch Cổ Long | Dưới 50% máu và đánh cận chiến trúng: Cuồng Long 6 giây, +15% tốc đánh, đốt 3 giây. Cháy chỉ làm mới thời gian. | 25 giây |

## 6. Boss và quái: thay phần tăng theo người chơi, giữ cơ chế trận

- Ở Tiêu chuẩn solo, bỏ phần tăng sức địch chỉ vì người chơi lên cấp. **Giữ sức địch theo chương**, bao gồm mốc cấp vùng của địch; không nhầm phần này với cấp sàn người chơi đã bỏ. Không làm quái yếu đi vì người chơi cố tình vào sân ở cấp thấp.
- Chưa giảm toàn bộ máu boss. Đo máu hiển thị và sát thương trước/sau lớp scaling. Ví dụ bản đang đọc có Hộ Vệ Sao Hỏa 200 HP gốc, khoảng 520 HP tương đương tại mốc chuẩn; hai số mô tả hai thứ khác nhau.
- Nếu các build đúng chương đều đánh quá lâu dù làm đúng cơ chế, kiểm tra **máu tương đương, thời gian mở cửa phản công và sức mạnh vũ khí thưởng**. Không lấy buff tộc để che lỗi này.
- Giữ các cửa né, đỡ, choáng, giáp pha và điều kiện thắng. Không chỉnh hệ số Khắc nghiệt/Ác mộng trong đợt này. Không dùng kết quả co-op làm chuẩn solo.

## 7. Chuyển save, thứ tự làm và checklist nghiệm thu

### Những điểm cần xử lý trong mã hiện tại

- `Eclipse/Sol.java` tính cấp sàn từ TD và nhiệm vụ phụ rồi ghi ngược vào Awakened. Sau bước chuyển save một lần, lấy cấp từ Awakened. Giữ việc cấp Điểm Sao khi vượt mốc.
- `SkillFormula.pointsForLevel` trả 1 điểm mỗi cấp tăng. Sol đang cấp 3. Dùng Sol quản lý quỹ phân bổ và kiểm tra cả yêu cầu cộng điểm từ giao diện Awakened để tránh tiêu hai lần. Với nhân vật mới, tổng đã tiêu và còn dư phải bằng `3 × (L − 1)`. Kiểm tra giới hạn API khi có prestige trước khi áp trần 60 mỗi nhánh.
- `Sol.apply` dùng v[9] cho Stamina Epic Fight. `syncSkills` dùng v[18] cho Mana qua MAX_STAMINA và STAMINA_REGEN của Awakened. Tách hai phép tính và dùng chung công thức với phần xem trước trong `Panel.java`. Thử cộng một điểm từng nhánh rồi hoàn, kiểm tra cả hai thanh về đúng trị số ban đầu.
- `Eclipse/Threat.java` lưu mức cao nhất qua solLevel và danh sách solParty. Thử cả trận mới lẫn trận tiếp tục từ save cũ. Cùng mục tiêu, trang bị, pha và loại đòn, cấp 50 và 60 phải cho cùng hệ số địch khi solo Tiêu chuẩn. Thử riêng khi đồng đội rời trận.
- Thử nhận XP vượt cấp 60 trong một lượt. Không chặn riêng thao tác tăng cấp trong vòng lặp trừ XP của Awakened. Chốt cách xử lý XP dư và prestige trước khi phát hành.

### Chuyển save

- Giữ cấp, XP và điểm hợp lệ của nhân vật đang có; không hạ cấp vì bỏ cấp sàn. Sao lưu trước khi chuyển.
- Không phát XP hồi tố lần hai cho mốc truyện đã được hưởng cơ chế cũ; đánh dấu thưởng theo người chơi và ID mốc, bảo đảm chạy lại hoặc reconnect không phát trùng.
- Đề xuất hoàn miễn phí khi chuyển phiên bản, độc lập với lượt sau Kael. Với save ở v[37] = 3, lưu tổng điểm trước khi đổi và đánh dấu phiên bản mới sau khi đối soát. Đăng nhập lại hai lần, tổng điểm và số lượt hoàn phải giữ nguyên. Nếu cấp cũ vượt 60, giữ nguyên dữ liệu và kiểm tra riêng trước khi áp trần. Tách XP thật, thông thạo, Điểm Sao, tộc và tiến độ nhiệm vụ. Không sửa save chính để thử.

### Thứ tự triển khai

1. Xác định đúng dependency Awakened, các cổng thưởng XP, công thức lên cấp và thứ tự tính sát thương. Lập baseline solo Tiêu chuẩn ở Sao Thủy, Sao Hỏa, Trái Đất, Mặt Trời.
2. Bỏ cấp sàn, thêm XP truyện và cấp khuyến nghị; chuẩn hóa cấp thật 1–60 và +3 điểm/cấp.
3. Đồng bộ năm chỉ số, tooltip K và hoàn điểm. Kiểm các đòn nhiều nhịp, mũi tên và phép lai.
4. Áp chỉ số tộc và passive giấy trước khi đổi HP boss; test kích đúng, sai điều kiện, hồi chiêu và tag nguồn sát thương.
5. Bỏ phần solo Tiêu chuẩn tăng theo cấp người chơi; giữ mốc sức mạnh theo chương. Đo lại và chỉ sửa trang bị hoặc từng boss có vấn đề.

### Kiểm thử chấp nhận

- [ ] Thấp hơn khuyến nghị: vẫn vào nếu đủ chìa/nhiệm vụ, không tự lên cấp hoặc bị phạt riêng, có thể thắng nhờ xử lý đúng cơ chế.
- [ ] Đúng cấp và đồ đúng chương: chơi được tuyến chính ở Tiêu chuẩn mà không bị buộc farm.
- [ ] Luyện thêm rồi quay lại: thắng dễ hơn; cấp 51–60 không làm boss mạnh lên.
- [ ] XP nhiệm vụ phát một lần, Nhân Tộc chỉ nhân XP RPG hợp lệ, lên nhiều cấp cùng lúc vẫn cấp đúng 3 điểm mỗi cấp.
- [ ] Số hiển thị trong K khớp máy chủ, không cộng trùng từ Sol và Awakened.
- [ ] Ba build ở cấp 50 khác nhau trong thực chiến; Quỷ C1 không chết quá dễ và Long C3 đại kiếm không vượt xa mọi build cận chiến.
- [ ] Khó/Ác mộng không đổi hệ số; cổng, nhiệm vụ, loot, map, khóa boss và phím R không bị thay đổi ngoài phạm vi.

**Chỉ số cần ghi:** thời gian hạ boss, sát thương từng đòn trước/sau scaling, số đòn có thể chịu, số lần passive thực sự kích, lượng thức ăn/mana/Stamina tiêu thụ. Nếu chỉ số xấu ở mọi tộc, sửa đường tiến độ hay boss trước, không xóa bản sắc tộc.
