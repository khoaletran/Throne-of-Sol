# HỒ SƠ TRO TÀN: NGAI MẶT TRỜI (THRONE OF SOL) • 0.9.9-alpha

> **Nền tảng:** Minecraft Java Edition `1.21.1` • NeoForge `21.1.265` • Java `21`  
> **Thể loại:** RPG Cốt Truyện · Khám Phá 9 Cõi · Chiến Đấu Epic Fight · Cửu Tộc Tiến Hóa 3 Cấp

---

## 1. Cách cài đặt qua CurseForge App
1. Mở **CurseForge App** → chọn **Minecraft** → bấm **Create Custom Profile** (hoặc nút **Import**).
2. Chọn **Import** và trỏ tới tệp `Throne-Of-Sol-0.9.9-alpha.zip`.
3. Chờ CurseForge tải đủ 92 mod và thư viện trong `manifest.json` rồi bấm **Play**.
4. Khi vào thế giới mới, bạn sẽ **tỉnh dậy ngay bên trong Tu Viện Quang Miện (`sol:tuvien`)** cùng Bộ Trang Bị Khởi Đầu.

---

## 2. Khởi đầu & Hệ thống phím tắt
- **Sổ Hành Hương (FTB Quests):** Mở mục **`00 • Tu Viện Quang Miện`** để chọn **1 trong 6 vũ khí khởi đầu Epic Fight** (Trường Kiếm, Thái Đao, Đại Kiếm, Trường Thương, Đoản Đao hoặc Uchigatana).
- **Phím `K` (Bảng Nhân Vật):**
  - Trong profile mới, bảng quản trị Cinematic Dialogue không gán phím mặc định để dành K cho bảng nhân vật.
  - **Chỉ số:** Cộng điểm Sinh lực, Sức mạnh, Giáp, Trí lực (`+3` điểm mỗi cấp).
  - **Cửu Tộc & Tiến Hóa:** Xem thông tin, chọn trực tiếp 1 trong **9 Chủng Tộc** sau khi xem nhân vật và phụ kiện. Kéo mô hình để xoay. Chỉ nút xác nhận mới ghi lựa chọn. Nhân vật mới được đổi thêm hai lần ngoài giao tranh qua **K → Cửu Tộc → Đổi tộc**. **Tiến hóa 3 cấp (Cơ bản → Trung cấp → Cao cấp)** với **ngoại hình 3D riêng** (tai dài Tinh Linh, cánh Điểu Tộc, sừng & cánh dơi Ác Quỷ, sừng & cánh rồng Long Tộc, râu Người Lùn...).
  - **Passive & Awakening:** Nâng cấp hiệu ứng Parry/Né chuẩn và mở bảng Awakening.
- **Chủng tộc** có đặc tính bị động theo cấp tiến hóa. Thánh Vật ghi nhận cấp huyết thống. Hồi lực dùng cho hồi máu trong bảng K.
- **Alt + 1–5** chọn kỹ năng The Awakening. Nhấn hoặc giữ **R** để sử dụng. Thanh xanh dương hiển thị Mana của The Awakening. Phím dấu huyền dưới Esc đổi chế độ Epic Fight.
- **B** mở balô Netherite 144 ô và 10 ô nâng cấp. Nếu túi đầy, để trống một ô. Phím **]** tạo điểm đánh dấu bản đồ.
- **Độ khó** do chủ thế giới hoặc quản trị viên chọn một lần qua bảng Khế ước hoặc lệnh `/astra 1` đến `/astra 4`. Máu và sát thương quái điều chỉnh theo số người chơi.
- **Tám hành tinh** có bãi đáp cách đền 1.500–3.000 block. Chuột phải với Ấn Hành Tinh để chuyển hướng làng hoặc đền. Chạm Waystone để ghi dấu. Mất Ấn dùng `/trigger tdmenu set 9` trên hành tinh. Lệnh số 8 vẫn cấp lại sách.

---

## 3. Điều kiện Tiến Hóa Cửu Tộc
- **Cấp 1 → Cấp 2 (Trung cấp):** Cần `4 Tinh Chất Huyết Thống` (hoặc `1 Vật Phẩm Nâng Cấp Tộc C2`, hoặc `Kết Tinh Quang Miện + 2 Tinh Chất`) + đã qua Hồi I (`td >= 30`) hoặc đạt `Cấp >= 12`.
- **Cấp 2 → Cấp 3 (Cao cấp):** Cần `8 Tinh Chất Huyết Thống` (hoặc `1 Vật Phẩm Nâng Cấp Tộc C3`, hoặc `Lõi Bình Minh Cổ Đại + 4 Tinh Chất`) + đã qua Hồi II (`td >= 60`) hoặc đạt `Cấp >= 25`.
- **Tiện ích mới:** Dùng **Sổ Hồi Âm**, **Chuông Hồi Tu Viện**, **Khế Ước Cải Huyết**, **Chén Tro Tẩy Tủy** và đọc lại **Thư của Miên** trực tiếp bằng chuột phải!

---

## 4. Cốt truyện & Hệ thống Sách Hồ Sơ
- **Cuốn *Hồ Sơ Tro Tàn* (Patchouli):** Tự động mở khóa từng trang biên niên, lời chứng ở các phế tích, hồ sơ Cửu Tộc và **8 bức thư của Miên** theo tiến trình phiêu lưu (có thể lấy lại qua `/trigger tdmenu set 8`).
- **Traveler's Titles & Cinematic Dialogue:** Hiển thị tên vùng đất khi bước chân tới Tu Viện và 8 hành tinh; thoại NPC và thoại chuyển Phase boss hiển thị trực quan kèm nút `[Đối chất]` Dẫn Đường & `[Hỏi kín]` Aurelius từ khi hoàn thành Sao Mộc.
- **13 Chương FTB Quests:** Bao gồm Khởi đầu Tu Viện, 8 Hành Tinh (Sao Thủy → Trái Đất), Cõi Mặt Trời (`sol:nhat`), Chương Trang Bị Chế Tạo và 17 Boss Ngoại Truyện.

Ở Tu Viện, chạm bệ trước Dẫn Đường để nói chuyện. Bấm T để chọn câu hỏi. Dùng `/trigger solstory set 6` ở bất kỳ đâu để mở Hồi Âm và đọc lại từng đoạn đã mở. Tại sân trước, đến gần ba bộ điều khiển để nhận gợi ý.

