# GIAO DIỆN, FANCYMENU, HUD, GÓC NHÌN & PHÍM TẮT (0.9.9)

> Đọc file này khi sửa **FancyMenu, ảnh nền, logo, màn hình loading chuyển dimension, HUD, GUI nhân vật/NPC, phím tắt hoặc shader**.

## 1. Tệp cấu hình & mã nguồn liên quan
- FancyMenu layouts & assets: `Eclipse/rpg99/config/fancymenu/` (`customizablemenus.txt`, `customization/*.txt`, `assets/`)
- HUD & màn hình GUI Java: `Eclipse/EclipseHud.java`, `Eclipse/Panel.java`, `Eclipse/NpcScreen.java`, `Eclipse/Choice.java`
- Phím tắt mặc định & đồ họa: `Eclipse/rpg99/options.txt`

## 2. Quy tắc FancyMenu v3.11.2 (1.21.1)
- Bắt buộc liệt kê tên các màn hình cần tùy biến trong `customizablemenus.txt` (`TitleScreen`, `LevelLoadingScreen`, `ReceivingLevelScreen`, `ProgressScreen`, `GenericMessageScreen`, `SelectWorldScreen`, `CreateWorldScreen`).
- Mỗi block `[loading_requirement_container_meta:...]` **phải viết trên 1 dòng duy nhất** dạng `[groups:][instances:]`.
- Ẩn widget vanilla ở TitleScreen bằng đúng ID của 1.21.1: `minecraft_logo_widget`, `minecraft_splash_widget`, `minecraft_branding_widget`, `title_screen_copyright`, `minecraft_realms_notification_icons_widget`.
- Ảnh nền chuẩn **4K (`3840×2160`)**: `bg_sol_abbey.png` (Title), `bg_loading_eclipse.png` (Loading / chuyển thế giới).

- Logo và năm nút chính dùng neo `mid-centered` để chừa hai bên cho nhân vật và các nút Essential. Màn tải ẩn widget `chunks` của FancyMenu, giữ `percentage` trên nhật thực. Cả màn tải và màn chuyển cõi dùng lời dẫn ngắn.
- Khi cập nhật thủ công, chép cả ba layout Title, Level Loading và Receiving Level vào `config/fancymenu/customization` cùng với bản mới của `mods/solrpg.jar`.

## 3. Góc nhìn, Phím tắt & Shader
- **Góc nhìn:** Bình thường ở góc nhìn thứ nhất (kết hợp *Punchy!*); khi chuyển sang chế độ chiến đấu Epic Fight (`[R]`) dùng góc nhìn thứ ba.
- **Phím tắt:** Đã gỡ bỏ *Just Zoom* (không thêm lại). Các hướng dẫn phím cơ bản hiển thị tại `sol:start` (`quests99.py`), gợi ý theo chặng tại `NpcScreen.java`, và thông báo Thức Tỉnh toàn server kèm hướng dẫn `[C]`/`[K]`/Mana trong `Sol.java`.
- **Shader:** Dùng *Iris* + *Photon*.


## Nhật ký khám phá Conquest

K → Cài đặt → Nhật ký khám phá mở cùng giao diện với Bia Cổ Ngữ. Nhật ký hiển thị lời khắc, số điểm đã giải phóng và nút Gợi ý. Các mức mở sau 90, 180 và 300 giây theo tick thế giới kể từ lần đọc đầu của mỗi chặng. Tên banner co theo bề rộng màn hình. Banner vàng hiện 4 giây khi triệu hồi thành công.

Trong `Panel.Tablet`, khung đồng, màu chữ và đá ngọc dùng chung với menu K. Mỗi đoạn ngọc biểu thị một phong ấn đã phá. Nút Gợi ý chuyển qua ba mức rồi trở về Cách kích hoạt. Viên ngọc vàng chỉ mức đang xem, xanh chỉ mức đã mở. Chừa phần trên màn hình cho thông báo hướng dẫn của Minecraft.

## Thanh máu giao tranh

`Conquest` gửi ID và UUID khi máy khách bắt đầu theo dõi Hộ Vệ hoặc boss nhiệm vụ. `EclipseHud` đọc máu đồng bộ của thực thể gần nhất trong 40 khối. Nếu thanh gốc đang hiển thị tên hoặc loại thực thể, bỏ qua thanh bổ sung. Thanh có sẵn qua lớp BOSS_OVERLAY giữ hình gốc, co tối đa còn 84% và dịch vào khoảng trống giữa HUD người chơi và minimap. Thanh tự vẽ ngoài lớp này cần kiểm tra riêng. Mỗi Hộ Vệ có hai dải máu đối xứng thu về tâm khi mất máu. Boss nhiệm vụ còn lại chưa có thanh riêng dùng các vạch 25%. Khi khoảng trống dưới 116 đơn vị GUI, thanh dịch xuống dưới cụm chỉ số nhân vật.

| Hộ Vệ | Họa tiết | Màu |
|---|---|---|
| Người Đóng Cửa | Chuông và thanh âm | Đồng nung |
| Kẻ Đếm Hơi Thở | Van áp suất | Vàng lưu huỳnh |
| Chiến Thú Cờ Rách | Chiến kỳ rách | Đỏ son |
| Kẻ Cuồng Hỏa | Tia sét | Tím điện |
| Vệ Binh Lửa Tàn | Vành quỹ đạo | Cát hổ phách |
| Kẻ Quên Bình Minh | Hoa tuyết và băng rủ | Lam băng |
| Kẻ Gác Triều Đen | Sóng cuộn | Xanh biển |
| Cổ Tượng Giữ Rễ | Cây và rễ | Xanh lá |

Khi kiểm tra, thử mở bia có 2, 3 và 4 phong ấn. Đổi kích thước cửa sổ khi đang mở, kiểm tra nút bằng chuột và Tab. Trong trận, kiểm tra khi chuyển pha, ra khỏi 40 khối, quay lại, đổi dimension và khi boss chết. Với mod dùng tên thanh khác hẳn tên thực thể, kiểm tra trùng thanh riêng.

## V5 · Hai sảnh

halo5.py dựng tám chuông treo, phù điêu mặt sàn và vòm đồng ở Tu Viện và sảnh Mặt Trời lúc sinh mới. EclipseHud.java vẽ tên sảnh với đường viền đồng, chữ ngà và hai vầng khuyết ở gần tâm. Ẩn trong menu, khi tắt HUD hoặc khi GUI nhỏ hơn 420 × 240. Tông đỏ đồng đánh dấu sảnh cuối. Các bệ thử thách dùng actionbar và biểu tượng có thể phân biệt bằng hình dạng.

### Sân chính II 1.1.0 beta
Dùng chỉ đường @pin của Routes tới bệ chưa mở, máy khoan hoặc trụ Thiên bàn. Khi chưa tiến triển, Courts dùng hạt và dòng hành động sau 30/60/120/180 giây. Giữ trình bày @ritual hiện tại.

## Balance Test

Bảng K hiển thị năm nhánh Máu, Công, Sức bền, Mana và Ma lực, giới hạn 60 mỗi nhánh. Hàng hồi Mana tính cả hệ số Người. Nút hoàn điểm hiện chi phí theo lượt miễn phí sau Kael. Mức đề nghị nằm ở nhiệm vụ đầu của từng chương hành tinh, không khóa vào sân.
FTB Quests dùng SolRewardTitle trong HubMana.java và RewardTitle.java để hiện tên dự phòng cho thưởng Bubbleveil và XP khi tiêu đề SNBT cũ bị bỏ. Các lệnh khác giữ nguyên.

## Vòng kỹ năng Awakening

C dùng Activate của Awakened, hỗ trợ cả nhấn và giữ. Giữ Caps Lock để xem danh sách người chơi. Giữ Tab (Thái Dương → Awakening • Vòng chọn) để đổi chiêu, rê chuột rồi thả để chọn. Thả ở tâm, trên ô thiếu Mastery hoặc nhấn Esc để hủy. Có thể chọn ô đang hồi. HUD trái hiển thị tối đa năm ô với thời gian hồi riêng tính bằng giây. Viền vàng, mũi tên và nhãn phím C đánh dấu ô đang chọn. G gọi chức năng phụ của năng lực, gồm Soul Menu khi được hỗ trợ.

Năm phím Slot của Awakening mặc định chưa gán. Bật quickKeyMode để các phím này dùng trực tiếp và hỗ trợ giữ chiêu. Giữ abilityWheel gốc tắt vì vòng gốc thi triển khi thả. Alt trái dành cho né và 1–9 giữ chức năng hotbar.

## 1.1.5 Frontier MP fix

Khi nhận @form, Panel dùng RaceForms để xóa ngoại hình cũ nếu người chơi chưa chọn tộc hoặc dữ liệu thiếu. RaceVisualLayer kiểm tra lại tộc 1–9 và cấp 1–3 trước khi vẽ cho cả Minecraft và Epic Fight. Trong lúc chờ, giữ skin cơ bản. Gói đồng bộ hợp lệ tiếp theo tự khôi phục ngoại hình. Kiểm tra bằng RaceFormsTest và thử hai máy vào phòng trước khi chọn tộc.

## 1.1.5 Coop – Shader và Essential

Trong Tùy chọn, nút Shader mở trực tiếp danh sách gói Iris. Trong game, F12 mở danh sách và [ bật/tắt shader. Đổi phím trong Điều khiển → Phím tắt → Iris. Essential dùng bố cục thu gọn (1), đặt sát mép ngoài để tránh menu FancyMenu.


Trong Điều khiển → Phím tắt, Controlling 19.0.7 và Searchables 1.0.2 bổ sung tìm kiếm. Cấu hình mặc định 10 chunk hiển thị, 6 chunk mô phỏng, Distant Horizons sử dụng 3 luồng với tỷ lệ chạy 0,65.

## Bầu trời hành tinh

PlanetSky, Firmament và LocalWeather vẽ bầu trời SOL và áp dụng sương, âm thanh, hạt cục bộ. Tại các vùng này, getCloudHeight trả NaN để Sodium bỏ qua mây mặc định. Vườn Rễ dùng trời Minecraft và lớp mây riêng. Tạo lại họa tiết bằng python Eclipse/cloud_fields.py khi thay đổi trường mây, sau đó dựng lại JAR. Tỉ lệ mây tính trên trường nhiễu trước khi chiếu lên trời, thay đổi theo góc nhìn.


Inventory Essentials 21.1.16 dùng chuột giữa để sắp xếp túi. Đeo đèn ở ô Belt của Curios với Traveler’s Lantern 0.4.30, bật tắt bằng phím `\`, giữ B cho ba lô. Visual Workbench 21.1.2 giữ và hiển thị vật liệu trên bàn. Shrimp’s Immersive Interfaces 0.4 bật trong resourcePacks. Tắt mây LOD của Distant Horizons để tránh lớp mây xám phủ lên bầu trời SOL.

### HUD khi dùng Cắt Không Gian
- Lớp màu Đoạn Giới vẽ tại RenderGuiEvent.Pre, phía sau giao diện. Bỏ chớp toàn màn hình và dải màu trên dưới của SpellMotion cho năm chiêu này. Thanh cấp tụ vẫn nằm dưới tâm ngắm, Vết Rạch vẫn hiện chỉ A → B.
- Tab đổi chiêu, giữ Tab mở vòng chọn. Client gửi ô được chọn trước gói bắt đầu tụ trong cùng tick. Không tự đổi ô khi mở Đoạn Giới. Chọn lại ô 5 và bấm C để thu hồi.
- Khi thử, bật HUD, kiểm tra thanh máu, Mana và các ô chiêu lúc giữ, lúc nhả và 8 tick sau khi nhả. Mở vùng rồi dùng các ô 1–4 trước khi vùng tự hết. F1 vẫn ẩn HUD theo lựa chọn của người chơi.

### Bảng K và cánh nhân vật

- Khi xuất lại cánh từ `SOL-Canh-Trang-Tri-7-Mau.zip`, giữ cây 5 xương của từng mẫu. Mỗi bên có một khớp gốc và một khớp ngọn kế thừa chuyển động gốc, vỗ trễ 0,62 radian. Dùng vị trí trục X của khớp để xác định chiều xoay vì quy ước trái/phải của Điểu khác Long và Ác Quỷ. Cả hai lượt vẽ dùng chung tư thế.

- Bảy mẫu cánh Điểu C1–C3, Ác Quỷ C2–C3 và Long Tộc C2–C3 dùng mặt nạ phát sáng có nền đen đục. `SolBlockModel.glowBuffer` dùng `RenderType.eyes` để cộng ánh sáng, giữ màu gốc ở vùng đen. Phụ kiện tộc `race_parts` vẫn dùng độ trong suốt. Kiểm tra từ sau lưng bằng F5 và mở lại bảng K.
- Khi giữ kỹ năng, `MagicScene.charge` vẽ `luoi_bang_got` ở hai chân, `dem_gio_phong_bo` dưới người và `kiem_mua_quang` theo hướng mưa kiếm. Danh sách model tương ứng nằm trong `Eclipse/magic/models_m04_m25.json`.

- Khi dựng nhân vật trong Panel.profile, SolBlockModel.renderWingPair vẽ xong phần giữa và hai cánh bằng lớp nền trước khi xin bộ đệm phát sáng. Không dùng lại bộ đệm cũ sau khi đổi RenderType. Kiểm thử bằng cách mở, đóng và mở lại K khi nhân vật Long Tộc cấp 3 có cánh, bật Epic Fight và Sodium.
- Cự Thể hiển thị phần trăm khi giữ C. Đủ 100% thì tự tung, thả sớm thì hủy.

### Hiệu ứng theo tâm ngắm và mặt đất

- Ở góc nhìn thứ nhất của người tung chiêu, giới hạn kích thước hiển thị của quả cầu lửa theo khoảng cách tới camera để thấy tâm ngắm. Tầm bay, kích thước ở góc nhìn khác và bán kính sát thương giữ nguyên.
- Với hiệu ứng đã có điểm đặt trên nền từ máy chủ, dùng `MagicScene.onSurface` để bù độ cao đáy model. Dò lại từ trên xuống có thể kéo xoáy nước hoặc hố đen lên mái nhà. Hồi Lưu và Triều Đảo phát hạt tại điểm đặt, Roi Triều giữ dải nước từ người tung chiêu.
- Phân loại vị trí hiệu ứng bằng SolMagicRegistry.Placement, tách khỏi cách bấm phím. Đạn, tia, chiêu trên cao, vùng cố định trong không gian, mặt đất, điểm neo, hiệu ứng bám người, lồng và lướt dùng vị trí riêng. Hội Tụ hiện ba vòng hào quang thu dần trên trời, các tia dẫn tới vòng báo dưới đất và cột sáng giáng xuống với sáu nhịp phát sáng. Giảm độ đục của lõi khi camera nằm trong cột. Nhật Viêm tụ trên đầu và phóng đi. Chỉ giới hạn kích thước biểu kiến với người tung ở góc nhìn thứ nhất, kể cả vành lửa.
- Cánh dùng chuyển động xương riêng cho mỗi người chơi. Tích lũy góc vỗ theo thời gian giữa các khung hình, làm mượt tốc độ, biên độ, độ mở và độ nghiêng khi chuyển trạng thái. Vẽ lại cùng thời điểm không làm cánh vỗ thêm.


### Chất lượng kỹ năng trong bảng K

- Chỉ K → Cài đặt có các nút Nhẹ, Trung bình, Cao. Ba nút dùng chung giá trị 0, 1, 2 với lệnh `/solfx low`, `/solfx standard` và `/solfx cinematic`. Mặc định là Trung bình. Giữ lựa chọn cũ khi nâng cấp.
- Chọn Chỉnh từng lớp trong K → Cài đặt để chuyển qua các mức riêng cho bản thân, đồng minh và người khác. Vệt, Hạt, Quầng sáng và Dư ảnh là giới hạn cho lớp trang trí. Chung kế thừa mức nguồn. Theo mức chung xóa các lựa chọn riêng.
- Lưu ngay tại `config/sol-magic-fx.properties` trên máy người chơi. Dấu nguy hiểm và model chính vẫn hiện khi tắt các lớp phụ. Những gói Cắt Không Gian và Trọng Lực không mang mã người tung dùng mức chung. Phân loại đồng minh theo quan hệ cùng phe trong Minecraft.
- SkillLayers vẽ thêm dải, chấm sáng và hạt trên tọa độ có sẵn. Giới hạn theo khoảng cách và số điểm mỗi khung hình. Hỏa dùng lửa, tia lửa và sóng nhiệt. Tơ 4 giữ hai model ở Nhẹ và ba ở hai mức còn lại. Thiên La dùng sợi hướng mặt về camera trên cùng vòm va chạm ở mọi mức.

### Mastery và CD trong K

- K → Kỹ năng hiển thị cấp, thanh 10 ô và XP hiện có trên số XP cần cho cấp kế tiếp. Chọn chiêu để thấy thưởng trúng địch, hạ địch và XP sử dụng nếu có. Rê chuột lên thanh Mastery để xem thưởng theo hạng boss. Dịch chuyển thành công hiện +1 XP. Mức 50 hiển thị đầy. EXP nhân vật ở cột trái.
- CD là thời lượng đầy đủ đã tính giảm theo Mastery. HUD chiến đấu vẫn đếm ngược. Chiêu 3 Hộ Linh dùng C đặt trận, C lần hai gọi linh về và Shift + C dịch chuyển tới linh.
- Gió chỉ có vệt khí hai bên khi di chuyển. Hợp Linh dùng một lớp giáp bám theo hướng thân người. Mức hiệu ứng chỉ chỉnh trong K → Cài đặt.
- Gói trạng thái phép và gói bắt đầu thi triển dùng phiên bản 5 để đồng bộ XP lẻ và phím Shift lúc bấm C. Cài cùng bản mod cho máy chủ và máy khách.

### Tương thích Iris và Photon

Khi Iris đang dùng shader, hiệu ứng thế giới vẽ ở AFTER_ENTITIES với bộ đệm riêng, bỏ lượt bóng đổ và lớp phủ mặt nạ phát sáng nền đen. Cánh dùng ánh sáng môi trường. Khi tắt shader, mod dùng lại AFTER_PARTICLES và lớp phát sáng riêng. Thử với Iris 1.8.12 và Photon 1.4.

### Thánh Vật trong K
Tab Chủng tộc hiển thị hai thành phần ghép và món tạo ra. Chế được ngay khi chọn tộc. Nút Tiến hóa chỉ khả dụng khi đủ cả tiến trình, cấp RPG, Thánh Vật phù hợp và ở ngoài giao tranh. Đã bỏ nút nhận lại và thao tác 42 trên máy chủ.

## SOL Magic • Icon theo trạng thái chiêu (26/12/2026)

- EclipseHud và SolSkillWheel.WheelScreen cùng gọi SkillIcons.texture. MagicStatePayload phiên bản 6 gửi trạng thái từ server. Client và server phải dùng cùng bản. Năm bit thấp biểu diễn ô đang hoạt động, các cờ khác phân biệt Đại Kiếm, Kiếm Tâm, nhịp 2/3 và giới hạn phân thân. Đổi ảnh không xóa hồi chiêu. Chỉ bỏ lớp che khi thực sự có thao tác miễn phí.
- Gói 21 PNG đồng màu dùng hậu tố _on và _2/_3. Ghép theo thao tác, ưu tiên trước V1.6. Chỉ Đại Kiếm có ba nhịp S3. Katana giữ một nhát. Nghịch Thời và Hư Hành chỉ đổi hình S3. Giữ icon gốc cho hành động chưa có trạng thái server.
- Hai gói cung cấp 88 đường dẫn PNG riêng. Không phải tất cả đều là biến thể được bật. Khi thêm chiêu, kiểm cả lúc hủy, hết thời gian, đổi bộ, đổi chiều và chết. Kiểm tài nguyên bằng python -X utf8 Eclipse/magic/verify_skill_assets.py SOL-110-Bo-Sua/solrpg.jar với ba ZIP nguồn trong Downloads.

### Bản 22 bộ trong profile test

SkillIcons dùng thêm bit 10–14 cho năm trạng thái bấm lần hai do SolCasts xác nhận. Ảnh riêng mang hậu tố _recast.png, kèm số 2 trên HUD. Ba ảnh chiêu cuối của thú theo ID mới. Mười một PNG này là pixel art bổ sung cho bản thử. Không đặt lại cooldown khi chuyển icon. Vòng chọn, HUD và bảng nhân vật cùng kiểm tra dạng thú trước khi mở ô S5. Khi về người từ S5, server trả con trỏ về S1.

### Điều chỉnh hiệu ứng bản test 22 bộ

Roc dùng walk_talon khi bước và Nemea dùng run_gallop khi chạy nước rút. Hai vòng hoạt ảnh được dựng trên xương model khi tải. Thiên La chiếu chân từng sợi xuống mặt đất. Cự Kiếm Giáng Lâm dùng cùng tỷ lệ kiếm khi rơi và khi cắm xuống. Ba lần đánh cường hóa Kiếm Tâm có góc chém lần lượt 38°, −38° và 86°. Hạt Gai chuyển từ đạn thành hạt nằm trên đất có vòng thu nhỏ, sau đó bung gai.

## Nghi thức • sol-rituals

K → Cài đặt → Nhật ký khám phá gửi mục tiêu và số dấu tích vào trò chuyện. Khi xuất hiện, Hộ Vệ, Kẻ Giữ Ấn và Chúa Tể có tiêu đề riêng. Cảnh báo sàn dùng hình học chung với phía server.

## Thanh máu boss chiến dịch

BossHud nhận sự kiện BossEventProgress từ NeoForge. BossCombat gắn mã model và tên chiêu vào style của tên boss. Chỉ thay giao diện khi mã trùng một trong 20 mẫu. Những boss khác tiếp tục dùng thanh máu của chúng. Máy chủ và máy khách cần cùng bản mod để hiện đầy đủ.

Huy hiệu lấy từ textures/boss/<model>_seal.png. Mỗi mẫu có màu máu, ánh sáng và màu viền riêng. Giai đoạn I, II, III đổi tại 66% và 33% máu. Dòng tên chiêu hiện trong thời gian thi triển. Bố cục chừa khoảng cho EclipseHud bên trái và minimap mặc định bên phải. Khi thêm boss, cập nhật bảng màu trong Eclipse/BossHud.java và kiểm tra cả giao diện thu gọn.
