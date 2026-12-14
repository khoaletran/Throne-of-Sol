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
