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


### Souls V1 — HUD boss SOL

Thanh hẹp dưới HP hiển thị tiến độ phá thế. Vàng chuyển cam đỏ từ 85%. Pha lấy từ máy chủ, mốc HP 70% và 40%. Dòng dưới hiển thị tên chiêu, loại đòn, nhịp trễ và gợi ý. Trắng cho đỡ hoặc né, vàng cho đòn nặng, đỏ cho chỉ né, tím cho cơ chế đặc biệt. Lúc vỡ thế ưu tiên nhắc phản kích. Lúc lộ điểm yếu hiện bộ phận và hướng đánh.

Dữ liệu bổ sung nằm trong insertion của tên thanh boss. Dạng cũ ba trường vẫn được đọc. Cast.hold là số tick dừng trước khi trúng. Hoạt ảnh, cảnh báo cam viền đỏ và tiếp xúc trên máy chủ đều dùng Cast.age. Cần dùng cùng JAR trên máy chủ và máy khách để đồng bộ thời gian.


### Cine40 — camera thức tỉnh và tiến hóa

CineTimeline điều khiển camera theo thời gian trò chơi ở 20 tick/giây. SpellMotion.Action là đồng hồ cho cả hiệu ứng thế giới, tư thế, âm thanh và HUD. Tất cả 22 hệ dùng 120 tick. Mốc 0/16/40/54/90/104/120 lần lượt đánh dấu mở cảnh, tụ lực, bùng nổ, trình diễn, hạ xuống, trả camera, kết thúc. CineTimeline.modelTime ánh xạ về 76 khung thời gian cũ của Reveal và AwakenFilm, giữ đúng 14 tick bùng nổ. Danh hiệu xuất hiện từ tick 52 đến 112.

Tiến hóa C2 dùng 120 tick, vỡ 24 mảnh tại tick 40, danh hiệu 46–112, trả góc 96–120. C3 dùng 150 tick, vỡ 36 mảnh tại tick 50, danh hiệu 56–140, trả góc 122–150. CineBorder sinh mảnh theo seed khi nhận gói. Reduced Flash giảm độ đậm của viền còn 35%. Chế độ Nhẹ, giảm chớp hoặc tắt camera giữ góc nhìn hiện tại.

Camera chỉ dành cho người thức tỉnh. Di chuyển, nhảy, đánh, dùng vật phẩm, nhận sát thương hoặc đổi góc nhìn trả điều khiển về camera mặc định. Camera kiểm tra khối cản giữa mắt và góc quay. Khi không có đủ khoảng trống thì bỏ góc điện ảnh. Không thay FOV cấu hình hay tọa độ người chơi.

#### Viền RGBA Cine40 và Race18

Từ Awakening V4, 22 hệ dùng base.png, flow.png, break.png và shards.png trong từng thư mục theo slug của hệ. Tộc dùng đường dẫn riêng assets/solrpg/textures/cine40/race_<1..9>/c<2..3> gồm base.png, break.png, shards.png. Có 18 bộ độc lập, mỗi atlas có 6 mảnh. Cực quang nằm trong nền Băng Tộc C3. Mỗi ảnh RGBA 512×288, lớp nền và nứt để trống vùng 420×236 giữa màn hình. CineTimelineTest kiểm tra cả kênh alpha để phát hiện viền trùng hình. Sinh lại riêng 18 bộ bằng python tools/race_frames.py.

Nền thu từ 1,18 về 1,00. Lớp nứt hiện trong 8 tick cuối trước đỉnh C2 hoặc hệ, 10 tick ở C3. Tới đỉnh tắt cả hai, tung 24/36 mảnh từ cạnh và góc trong 30 tick. Chớp chỉ trên mảnh, alpha tối đa 30%. Cả 40 cảnh ẩn HUD của người thức tỉnh trong thời gian phim hoạt động, kể cả khi góc quay bị giới hạn. Giữ lại hiệu ứng thế giới, viền và danh hiệu. Phục hồi trạng thái ẩn/hiện trước đó ở cuối từng khung hình. Người xem trong nhóm giữ HUD riêng.

| Tộc | C2 | C3 |
|---|---|---|
| Nhân | Tia nắng và sương vàng | Thái dương 16 tia, chỉ vàng, vương miện |
| Điểu | Gió cuộn và lông vũ | Cánh bão, chớp vàng |
| Người Lùn | Than hồng và tia lửa | Đe đồng, rune, dung nham |
| Băng | Mũi băng và sương | Pha lê, cực quang |
| Thạch | Đá bazan rạn | Cổ thạch lơ lửng và mạch vàng |
| Hải | Bọt biển và sóng | San hô và dòng xoáy |
| Tinh Linh | Dây leo lá non | Rễ cổ thụ và hoa |
| Ác Quỷ | Khói tím và tro | Sừng, cổ ấn, vết cào |
| Long | Lửa rồng cuộn | Vảy vàng và lửa xoắn |

Công cụ tools/cine_textures.py tái tạo riêng viền 22 hệ từ bảng màu và seed cố định (Pillow, NumPy). PNG đã đóng gói sẵn. CineTimelineTest kiểm tra kênh alpha, tâm, góc, số biến thể, đường camera và thời điểm các lớp. Build JAR qua python tools/build_mod.py.

### Awakening V4 — chuyển động viền 22 hệ

Nền hiện từ tick 8 đến 32. Lớp flow tăng dần từ tick 16 đến 26 và dao động riêng bằng độ sáng, tỷ lệ. Lớp break hiện từ tick 32 đến 40. Đúng tick 40 tắt cả ba lớp, tung 24 mảnh từ sáu sprite trong 30 tick. CineBorder điều khiển quỹ đạo theo slug. Không thêm phím hay thay đổi thiết lập F1 đã lưu.

- Hỏa xoáy lên, Lôi giật ngang, Thủy bắn cung, Bóng tối hút vào tâm, Ánh sáng tỏa tia.
- Băng xoay rơi, Gió cuốn lệch, Mộc bay nhẹ, Thạch rơi nặng.
- Cắt không gian trượt chéo, Trọng lực hút rồi đẩy, Khe gió phóng ngang, Dịch chuyển đổi cạnh, Phân thân để ảnh dư, Tơ tuyến co về điểm neo.
- Hồ linh bay lượn, Fenrir bật mở, Roc cuộn lên, Nemea tỏa rộng, Cự thể kéo xuống.
- Hạt nhân phát ba đợt, Kiếm linh rút kiếm khỏi cạnh.

Kiểm tra bản đóng gói bằng CineTimelineTest và kiểm tra sự khác nhau của kênh alpha giữa các bộ. Bản web chỉ mô phỏng lớp viền. Các ảnh từ phiên QA duy nhất được chụp trước khi bật hòa trộn alpha tường minh và chỉnh nhịp nền.

### Cảnh báo máu thấp

K → Cài đặt → Máu thấp. Nút duy nhất bật hoặc tắt cả viền và tiếng tim cảnh báo, mặc định bật. Lưu riêng từng máy bằng lowHealth trong config/sol-magic-fx.properties. Không thay đổi âm thanh của kỹ năng hay hồi sinh.

Dùng HP hiện tại chia HP tối đa, bỏ qua tim hấp thụ. Viền đỏ xuất hiện dưới 30%, tăng dần theo mức thiếu máu. Dưới 20% có nhịp đập nhẹ, dưới 10% thêm mạch máu và âm thanh tim, dưới 5% thêm bóng tối sát mép. Khi giảm HP chuyển trong 3 tick, hồi máu trong 12 tick. Giảm chớp sáng giữ viền tĩnh. Không phát cảnh báo khi chết, chờ cứu, xem cinematic, ở chế độ sáng tạo hoặc khán giả. Lớp cảnh báo nằm dưới HUD.

### Soulslike V2 · ứng viên kiểm thử

K → Cài đặt → Tổng kết. Tùy chọn victory lưu cùng file sol-magic-fx.properties. Chiến thắng đầu tiên hiện tên boss, thời gian, mức RPG cơ bản, Mastery đã phát trong lượt và đóng góp trong 96 tick. Giữ phím cúi để ẩn. Không khóa thao tác.

### Loot & Mythic V2 · bản thử fcd4fca2

K có công tắc phim mở rương 70 tick và kiếm 120 tick. Space bỏ qua từng đoạn. Hai ô cạnh khi kết quả dưới Legendary có 60% cơ hội mỗi bên dùng vật phẩm hiếm minh họa. Máy chủ chọn kết quả trước. Viền dùng tài nguyên cine40 có sẵn.

### Mythic V3 · nhận bảo kiếm hành tinh

Sau khi vòng quay dừng 350 ms, nếu trúng một trong tám bảo kiếm Mythic và bật phim kiếm trong menu K, CaseSpinScreen chạy cảnh 240 tick (12 giây) thay cho đoạn 120 tick của V2. Space bỏ qua từng đoạn. Khi bị thương hoặc chết, màn hình đóng. Thời gian chờ phía máy chủ tăng lên 500 tick để đủ cho phim rương, vòng quay và cảnh nhận kiếm. Giữ nguyên xác suất và cách chọn ô minh họa cạnh phần thưởng.

MythicStage dựng nhân vật với skin và giáp trong lớp 3D toàn màn hình che HUD. MythicStageTrack điều khiển máy quay ngang, dáng đi và vị trí chuôi kiếm theo tay. MythicStageSet dựng tám bối cảnh riêng phía client. Cảnh không di chuyển nhân vật thật hoặc thay block trong thế giới. MythicStageTest kiểm tra tọa độ ở ba tỷ lệ cơ thể. Cần kiểm tra trực quan trong Minecraft với giáp, minimap và shader.

### Mythic V3.1 · QA tám kiếm

Một lần chạy client QA với kết quả giả lập, lấy mẫu mỗi 2 tick và lưu 28 ảnh mỗi kiếm, gồm màn nhận thưởng. Sau khi xem ảnh đã tách độ sâu của nền, nhân vật và tiêu đề, sửa góc máy và cụm băng, điều chỉnh vị trí chuôi kiếm, bỏ lớp phụ kiện tộc trong phim vì bị lệch. Giữ skin và giáp. Bản sau sửa chỉ kiểm thử offline.

### Mythic V4 · Rương SOL và xem thử bảo kiếm

/sol mythic all phát 8 phim liên tiếp trên client. Thay all bằng mercury, venus, mars, jupiter, saturn, uranus, neptune hoặc earth để xem riêng. Space chuyển tiếp, Esc thoát. Lệnh xem trực tiếp kể cả khi tắt phim tự động trong K, không gửi yêu cầu nhận đồ. Khi quay thưởng hiển thị 3%+ và ẩn bộ đếm bảo hiểm.

### Mythic V5 · hiệu ứng bảo kiếm

K → Cài đặt → VFX Mythic. Bảy công tắc điều khiển aura nhân vật, aura kiếm, vệt chém, va chạm, nội tại, chiêu Z và rút/thu. Mật độ mặc định 60%, độ đậm hiệu ứng người khác 50%, mỗi lần bấm thay đổi 10%. Chất lượng dùng chung với hiệu ứng phép. Các tùy chọn lưu cục bộ trong sol-magic-fx.properties. Mức thấp lược bớt aura và hiệu ứng phụ. Không thay chỉ số hoặc bảng thưởng.

Lệnh client /sol mythic vfx all xem 8 kiếm, mỗi kiếm 144 tick, tại vị trí phía trước người chơi khi bắt đầu mỗi lượt. Dùng ở bãi trống, nhìn ngang và tránh đứng dưới mái. Thay all bằng mercury, venus, mars, jupiter, saturn, uranus, neptune, earth để xem riêng, hoặc stop để dừng. Lệnh không gây sát thương, phát đồ hay trừ mana. /sol mythic all vẫn là phim nhận kiếm.

MythicFx dùng sprite PNG có sẵn, mesh và chuyển động riêng, BladeTrace lấy mẫu tư thế Epic Fight, va chạm dùng LivingDamageEvent.Post. Khi đổi bản multiplayer cần đồng bộ client và server để nhận tín hiệu va chạm. QA một phiên chụp 128 ảnh xem thử trong khu vực có mái và cột che. Sau phiên này đã chỉnh model xem thử, hiệu ứng đổi kiếm, nội tại Sao Hỏa và bỏ các hạt chiêu trùng từ server. Chưa xác nhận sau sửa trong game, chưa test multiplayer.

### Mythic V6 · Codex test

HUD8 trên bản thử Dot80 dùng textures/mythic_hud/<planet>/, đặt giữa và cách thanh XP 6 đơn vị GUI. Khung 60×10 đến 108×18 tùy chiều rộng GUI, thông thường 72×12. Chỉ hiện khung và biểu tượng khi cầm kiếm tay chính. Sao Kim có 4 hoa theo dấu trên mục tiêu, Sao Hỏa đỏ dần tới 10% HP. Ẩn chữ, thời gian và thanh hồi Z. Bật tắt trong K → Cài đặt → VFX Mythic → HUD kiếm. Nội suy từng biểu tượng qua ba ảnh empty, partial, full trong 6 tick, giảm theo chiều ngược lại. Đổi kiếm đặt lại theo trạng thái hiện tại.

### Mythic V6 · Dot80

Nhập 8 gói CANDIDATE của Dot, mỗi gói 10 JSON, 10 atlas và 10 emissive. MythicStageSet dùng bệ và 5 đạo cụ mỗi phim. MythicFx dùng model chính và phụ cho Z, giữ tỷ lệ theo chiều dài đối với kiếm Sao Thủy và Sao Kim. Chiến thần đã có đại kiếm gắn xương, bản war_blade riêng nằm trong JAR dự phòng. Chọn mức Tiêu chuẩn hoặc Cinematic trong K để xem model chính. Dùng /sol mythic all và /sol mythic vfx all. Chưa ghép HUD mini. Chưa kiểm tra trực quan gói Dot80 trong Minecraft.

### Mythic V8 · Thời Hoàn

K → Cài đặt → VFX Mythic cho bật riêng HUD kiếm, Viền Z và chỉnh độ đậm. Các lớp textures/mythic8 bổ sung cho nội tại HUD8. Hồi chiêu dùng mask theo thời gian chờ riêng và khóa chung. Thời Hoàn có đồng hồ quay ngược, viền đếm 100 tick, cảnh báo 20 tick cuối, bốn nấc vết nứt nội suy theo sát thương đã nhận. Đồng bộ gói my6hud 16 trường, yêu cầu cùng bản client và server.

### Mythic V8.1 · Combat HUD

Đồng bộ 22 trường my6hud, cần cập nhật cùng bản cho client và server. Trong K → Cài đặt → VFX Mythic, Khiên bạc thay vạch vàng bằng lớp hấp thụ trên thanh HP. Dấu sét hiển thị tối đa bốn mục tiêu khi Lôi Thiên sẵn sàng. Viền Z điều khiển lửa Cuồng Chiến và cánh né chuẩn. HUD kiếm điều khiển sáu kiếm hoa rút xen kẽ từ trong ra ngoài, bốn lá của Linh Mộc và dấu sét. Mộng Hương và Tinh Sương ưu tiên mục tiêu Epic Fight hợp lệ, tiếp đến tâm ngắm trong 12 khối và mục tiêu có dấu gần nhất trong 20 khối. Không thêm HUD trên đầu cho hai kiếm này. Asset bổ sung ở textures/mythic81.

### Mythic V8.2

Khung bảo kiếm chuẩn rộng 80% hotbar (145,6 × 24,27 đơn vị GUI), giữ tỉ lệ 6:1. Thanh bạc dùng lượng hấp thụ ở lần nhận hoặc tăng gần nhất làm mốc đầy thanh, không dùng HP tối đa. Vết nứt Thời Hoàn báo mức gần ngưỡng 20% HP.

### Menu K V2 và Mythic V8.3

K → Cài đặt có sáu thẻ theo hai cột. Đồ họa mở video và shader. Hiệu ứng quản lý chất lượng và các lớp VFX. Giao diện chứa cảnh báo máu thấp, HUD bảo kiếm (rộng 40/60/80/100% hotbar, mặc định 80%), khiên bạc và dấu sét. Cinematic có tùy chọn phim, camera và giảm chớp. Bảo kiếm quản lý từng lớp hiệu ứng, mật độ và xem thử. Điều khiển mở hướng dẫn và đổi phím. Nhật ký khám phá ở cuối cột phải. Cuộn hoặc bấm mũi tên cho danh sách dài, Esc quay lại. Sáu icon RGBA 64×64 tại assets/solrpg/textures/gui/menu_k/icons. Ngân Tốc để lại vệt bạc hoặc vàng với 3 hoặc 5 dư ảnh, lóe ở tick thứ 5.

### V8.4 · Cinematic mở rương SOL

K → Cài đặt → Cinematic → Mở rương. Phim dài 70 tick (3,5 giây). BladeItem ghi lại tâm và kích thước rương chiếu lên màn hình từ tay vừa sử dụng trước khi máy chủ trừ vật phẩm. Nếu đang ở góc thứ ba hoặc thiếu dữ liệu hợp lệ, dùng vị trí tay trái/phải ước tính ở góc nhìn thứ nhất. Tạm ẩn tay và HUD trong phim. Khôi phục góc nhìn khi kết thúc, nhấn Space hoặc đóng màn hình.

0–6 tick nâng rương, 6–20 bay vào giữa, 20–28 ổn định, 28–40 tích sáng. Từ tick 20 tâm ngang cố định ở 50%, góc xoay cả ba trục bằng 0. Tâm thân khi đứng yên ở 50% chiều cao, tính từ đáy cộng nửa chiều cao model 0,3746875. Nắp bật ở tick 40, cột sáng từ socket y=0,23125 ở tick 42, chuyển sang vòng quay từ tick 58. Giảm chớp sáng tắt rung, hạt đuôi, vòng sóng và chớp toàn màn hình. Không thay đổi phần thưởng.
