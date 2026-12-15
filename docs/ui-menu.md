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
