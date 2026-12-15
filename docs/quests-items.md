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
- **Chính sách Balo:** Chỉ thưởng duy nhất **1 Balo Vàng (`gold_backpack`)** tại Chương 1 (`ch01` `q_a3`, sau khi hạ Kẻ Giữ Chìa và đặt chân tới hành tinh đầu tiên). **Cấm** thêm phần thưởng balo ở các chương khác hoặc ngay từ đầu.
- **Thưởng XP:** Mọi phần thưởng XP trong FTB Quests dùng lệnh `/solxp @p <số_xp>` để cộng vào **XP RPG của mod The Awakening**, không phát `experience_bottle`.

## 3. Lưu ý kỹ thuật quan trọng
- `Eclipse/canon99.py` có xử lý `vow.mcfunction`: tuyệt đối **không ghi đè làm mất lời gọi `sol:starter_kit`** (đã có fallback trong `second.mcfunction` và kiểm tra trong `release99.py`).
- Khi chạy lại generator nhiệm vụ, kiểm tra `Eclipse/dist099/overrides/config/ftbquests/quests/chapters/` được cập nhật đầy đủ trước khi đóng gói.


## Ghi nhận trận chiến Conquest V3

Các thực thể mang sol_managed không cấp tiến trình bằng advancement kết liễu cũ. Ritual xử lý cho từng UUID đủ điều kiện và gọi won, crown/key hoặc victory tương ứng. Thử lại với hai người có mặt từ đầu, một người vào sau và một người đã chết rồi hồi sinh. Đối chiếu chìa, seal, huy hiệu và bước td sau khi vào lại.

## V5 · Nhiệm vụ chín điện

v5sites.quests nối chỉ dẫn vào nhiệm vụ mở điện và hạ Chủ Điện. FTB Quests lưu mốc dài hạn. HUD và dữ liệu người chơi quản lý bài đang giải. Không thu hồi thành tựu FTB khi chết.
