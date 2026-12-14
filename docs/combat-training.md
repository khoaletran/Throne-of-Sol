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
  1. **Bài 1 (Đỡ đòn):** Chuyển sang Chiến đấu `[R]`, giữ `[Chuột Phải]` đỡ 3 đòn (0 sát thương).
  2. **Bài 2 (Dash / Lách):** Nhấn `[Left Alt] + [WASD]` né 3 đòn (0 sát thương).
  3. **Bài 3 (Thực chiến):** Phân thân Kael **75 HP**; tự tăng tốc khi `≤ 50% HP`; nếu người chơi spam chém liên tục sẽ **tự đỡ và phản kích**; bắt buộc hoàn thành cả **Đỡ + Né + Phản công trong cửa sổ 1.6 giây** mới kết liễu được.

## 4. Tám Hộ Vệ Giữ Chìa (`Conquest.java`)
- Theo thứ tự chương, bản Conquest dùng Kobolediator, Arch-Evoker, The Prowler, Ignited Berserker, Ignited Revenant, Aptrgangr, Deepling Brute và Ender Golem. Arch-Evoker thuộc The Awakening, bảy thực thể còn lại thuộc Cataclysm. Ba tiêu chí cũ vẫn chấp nhận kẻ gác vanilla đã sinh trong save cũ nếu đúng tag và dimension.
- Các boss gắn tag `warden0..7` + `sol_keeper` có BossBar riêng, chia **2–3 phase** (chương 0–3: 2 phase; chương 4–7: 3 phase), HP từ `120` đến `450`, cảnh báo chiêu qua actionbar và 8 cơ chế riêng (sóng chuông, van đèn, húc choáng tường, vệt lửa, cung sáng, trụ ấm, xoáy nước, lõi rễ).
- *Lưu ý:* `Conquest.class` hiện nằm ở bản `--conquest`; kiểm tra `docs/build-release.md` trước khi build bản chính.
