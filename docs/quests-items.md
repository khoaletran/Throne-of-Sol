# NHIỆM VỤ FTB QUESTS, QUÀ TÂN THỦ & THƯỞNG XP (0.9.9)

> Đọc file này khi sửa **FTB Quests, quà mở đầu, balo, phần thưởng XP hoặc sách Patchouli**. Chỉ đọc thêm phần tương ứng trong `COT-TRUYEN.md` nếu sửa nội dung cốt truyện/lời thoại.

## 1. Tệp mã nguồn liên quan
- Sinh toàn bộ chapter FTB Quests (`ch00..ch12`): `Eclipse/quests99.py`
- Đồng bộ lời thoại/văn bản từ `COT-TRUYEN.md` & `vow.mcfunction`: `Eclipse/canon99.py`
- Sách *Hồ Sơ Tro Tàn* (Patchouli) & Cinematic Dialogue: `Eclipse/narrative99.py`
- Lệnh XP RPG: `Eclipse/Sol.java` (`/solxp`)

## 2. Quy tắc quà tặng & tiến trình (0.9.9)
- **Khi mới vào world:** Không cấp sẵn đồ hay balo trong túi.
- **Sau khi nhận Khế ước (`sol:starter_kit`):** Chỉ cấp `16 cooked_beef` + `1 warp_stone` (đá dịch chuyển, hồi chiêu **15 giây**). Vũ khí lấy qua nhiệm vụ chọn vũ khí.
- **Vũ khí tân thủ** chọn 1 trong 7 tại nhiệm vụ đầu. Lựa chọn cung gọi `sol:starter_bow` để trao 1 cung thường (`minecraft:bow`) và 64 mũi tên cho người nhận. Sáu lựa chọn cũ không nhận tên. Dữ liệu dùng chung nằm trong `Eclipse/starter_bow.py`.
- **Chính sách Balo:** Chỉ thưởng duy nhất **1 Balo Vàng (`gold_backpack`)** tại Chương 1 (`ch01` `q_a3`, sau khi hạ Kẻ Giữ Chìa và đặt chân tới hành tinh đầu tiên). **Cấm** thêm phần thưởng balo ở các chương khác hoặc ngay từ đầu.
- **Thưởng XP SOL 1.1.5** dùng advancement q1–q81 và enter_sun cho tuyến chính. Ấn cuối dùng `solreward seal8 1103`. FTB phụ dùng `/solreward <ID thưởng> <XP>` theo người nhận, giữ ID cũ. Mỗi khóa chỉ phát một lần trong PlayerPersisted. Hộ Vệ và Chủ Điện dùng chung khóa với advancement tương ứng để tránh nhận hai lần. Lệnh quản trị `/solxp` không nhân thưởng Người.

## 3. Lưu ý kỹ thuật quan trọng
- `Eclipse/canon99.py` có xử lý `vow.mcfunction`: tuyệt đối **không ghi đè làm mất lời gọi `sol:starter_kit`** (đã có fallback trong `second.mcfunction` và kiểm tra trong `release99.py`).
- Khi chạy lại generator nhiệm vụ, kiểm tra `Eclipse/dist099/overrides/config/ftbquests/quests/chapters/` được cập nhật đầy đủ trước khi đóng gói.


## Ghi nhận trận chiến Conquest V3

Các thực thể mang sol_managed không cấp tiến trình bằng advancement kết liễu cũ. Ritual xử lý cho từng UUID đủ điều kiện và gọi won, crown/key hoặc victory tương ứng. Thử lại với hai người có mặt từ đầu, một người vào sau và một người đã chết rồi hồi sinh. Đối chiếu chìa, seal, huy hiệu và bước td sau khi vào lại.

## V5 · Nhiệm vụ chín điện

v5sites.quests nối chỉ dẫn vào nhiệm vụ mở điện và hạ Chủ Điện. FTB Quests lưu mốc dài hạn. HUD và dữ liệu người chơi quản lý bài đang giải. Không thu hồi thành tựu FTB khi chết.

### Sân chính II 1.1.0 beta
Bỏ chuyển qua Điện Ký Ức. 24 đoạn ký ức gắn vào lượt đọc 3 dấu của mỗi hành tinh. Tại Z -59 mở bệ, kiểm tra bánh răng Create, dùng logic cơ quan của trials.py. Tại Cõi Mặt Trời tìm 4 Vọng âm rồi nhập ngược chuỗi tại Z 58. Giữ các tầng riêng Sao Kim và Hải Vương.

## Cơ quan sân chính 1.1.1

Tám chương đầu chuyển từ `finish/N` sang yêu cầu kiểm tra `check6`. Chỉ khi nhận tín hiệu, `Mechanisms.tick` mới gọi `main6/grantN`. Thiên bàn dùng `solar5` sau khi đọc ngược chuỗi. Máy kiểm tra lại mỗi 5 tick, hết 400 tick thì cho thử lại. Cả đội gục sẽ đặt lại cơ quan.

| Sân | Tín hiệu cần có |
|---|---|
| Sao Thủy | Hai tia phản xạ qua hai gương đến hai cảm biến |
| Sao Kim | Hai đầu ống cùng đạt 2 bar, sai số dưới 0,15 bar |
| Sao Hỏa | Khoan đã phá băng, bơm quay và bồn nhận đủ 1.000 mB |
| Sao Mộc | Cả ba đèn redstone sáng |
| Sao Thổ | Hai trục quay ngược chiều, từng trục đi qua vạch chuẩn ±26° |
| Thiên Vương | Hai cảm biến nhận sáng qua lăng kính sau khi gỡ băng |
| Hải Vương | Bơm quay và bồn nhận đủ 2.000 mB |
| Trái Đất | Bồn nhận đủ 2.000 mB, đất ẩm và lúa mì chín |
| Mặt Trời | Bốn ký hiệu đúng thứ tự ngược và trục thiên bàn quay qua vạch chuẩn |

SolRPG cấp khí, cấp nước đầu vào, điều khiển động cơ và thúc lúa chín. Máy dùng nguồn quay sáng tạo của Create. Người chơi dùng bệ có sẵn, không cần chế tạo hoặc tiếp nhiên liệu.


## 1.1.5 Coop

FTB Quests lưu tiến độ và lượt nhận theo UUID. Gia nhập hoặc rời nhóm không sao chép tiến độ. Khi đăng nhập, hệ thống đọc lại lượt đã nhận của chính người chơi trong nhóm hiện tại. Nhiệm vụ cũ chỉ hoàn thành chung có thể cần làm lại.

Vật phẩm solrpg được trao qua lệnh give sẽ chờ trong PlayerPersisted khi túi đầy. Hệ thống thử giao lại mỗi 20 tick, mỗi lần một chồng. Chìa cùng loại đang chờ chỉ xếp hàng một lần.


## Coop hành tinh

Giữ Artifacts 13.2.5. Không thêm Mending hoặc Unbreaking vào thưởng dành riêng cho đồ chiến đấu. Dụng cụ vẫn có thể dùng hai enchant này. Máy chủ có thể cấp bù một lần khi chuyển khỏi Relics bằng serverconfig/sol-artifacts.properties trong từng save. Mỗi dòng là UUID=danh_sách_id_cách_nhau_bằng_dấu_phẩy, bỏ tiền tố artifacts. Cờ PlayerPersisted.solArtifacts13 chống nhận lại, đồ dư chờ trong hộp nhận. Không đóng gói UUID cá nhân.

VeinMiner ưu tiên nhóm sẵn có. Nếu tra cứu không trả nhóm, dùng mã block cho quặng ngoài Minecraft thuộc tag c:ores hoặc có tên theo dạng *_ore, ore_* hoặc ores/*. Giữ điều kiện công cụ, độ bền, cúi và giới hạn 16 khối.

### Thánh Vật Tộc
Các nhiệm vụ pledge, evolve_t2 và evolve_t3 hướng dẫn tự chế từ khi chốt tộc. Người chơi bấm K để nâng sau khi đủ mốc. Không thưởng Thánh Vật trực tiếp. 27 công thức Thánh Vật nằm trong JAR. Vật phẩm nâng C2 và C3 dùng nguyên liệu vanilla, được đồng bộ giữa JAR và Paxi. Mục Cửu Tộc trong Patchouli ghi sơ đồ và nguyên liệu của từng tộc.

## 1.1.6

33 mục khám phá tự chọn trong FTB Quests gồm 9 ở Trái Đất và 3 mỗi hành tinh còn lại. Advancement kiểm tra vị trí trong công trình và đúng chiều không gian.

## 1.1.8

Phẩm chất SOL có sáu mức Thường, Tinh xảo, Hiếm, Sử thi, Huyền thoại, Thần thoại. Finds.grade ưu tiên mã vật phẩm trong sol/gear118.txt, sau đó xét loại trang bị, chất liệu, độ hiếm mặc định và độ bền tối đa. Phẩm chất theo loại vật phẩm, không tăng chỉ số hoặc sửa dữ liệu riêng của mod. Nhãn màu trong tooltip áp dụng cả đồ cũ, đồ chế tạo và đồ rơi. Các dòng fixed chỉ để xếp hạng, không đưa vào vòng quay rương.

## 1.1.9

Phẩm chất và danh mục 128 món giữ nguyên. Chỉ thay phân phối ở rương khám phá. Không thêm trang bị vào quà tân thủ hoặc thay đổi phần thưởng FTB Quests. Xem world-conquest.md cho bảng cơ hội.

## Nghi thức • sol-rituals

tools/ritual_overlay.py giữ khóa nhiệm vụ, phụ thuộc và thưởng, đổi văn bản FTB và hàm gợi ý cho datapack chiến dịch có sẵn. Gói riêng cho profile thử dùng định dạng lang/en_us.snbt tách khỏi chapters. Mỗi dấu tích là chứng cứ tại chỗ, không xóa thư Miên, trang bị hoặc di vật của người chơi. Không dùng ba console cũ để mở ấn.

### Soulslike V2 · ứng viên kiểm thử

Khi server khởi động, SoulBudget dùng các mốc cấp cuối chương 6, 11, 16, 22, 28, 34, 40, 47, 50. Dành 20% mỗi chương cho Chủ Điện, 10% cho Hộ Vệ và 20% tuyến chính ở chương 1–8. Chương cuối dùng hai thưởng hiện hữu vào Mặt Trời và ấn. Khám phá tối đa 10% mỗi vùng trước bonus tộc. Các nguồn còn lại phụ thuộc hành trình, không giới hạn cứng XP diệt quái. Thưởng boss và advancement dùng chung khóa. Không đổi bảng rơi, thần khí, nguyên liệu hoặc công thức.

### Loot & Mythic V2 · bản thử fcd4fca2

Tỷ lệ cơ sở 1% Bảo Kiếm, 1% jackpot mod, 4% thần khí, 16% Hộ Vệ, 31% trang bị và phụ kiện, 30% nguyên liệu và RPG, 17% khoáng. Bảo hiểm 5/15/30 không đổi Mythic. Chọn lại tối đa ba lần trong cùng nhóm khi trùng. Cúi để mở chồng, dừng ở Mythic hoặc khi không còn ô trống. 13 công thức thay đổi, dùng vật liệu nén và phôi, phân giải hoàn một vật liệu. Giữ BossLoot.
