# QUY TẮC CỐT TRUYỆN & MỤC LỤC `COT-TRUYEN.md`

> Đọc file này khi làm nhiệm vụ liên quan tới **cốt truyện, FTB Quests (lời văn), thoại NPC, lời chứng, thư phụ, giải đố, tên boss, phase chiến đấu, lore hoặc mô tả chủng tộc**.

## 1. Nguyên tắc bất biến
- [`COT-TRUYEN.md`](../COT-TRUYEN.md) là Kinh Thánh Cốt Truyện chính thức (**Throne Of Sol / Hồ Sơ Tro Tàn** — chủ đề lõi: **Mặt Trời Đang Tắt Dần**).
- Mọi mã định danh (`[NPC-DD-C1]`, `[KEY-01]`, `[P1-CLUE-1]`, `[P1-BOSS2-P2]`, `[SIDE-01]`) phải giữ đúng tinh thần và nội dung khi ánh xạ vào code.
- Nếu đổi tình tiết, thêm NPC hoặc đổi tên boss: **cập nhật `COT-TRUYEN.md` trước**, rồi mới sửa code.

## 2. Sáu điều CẤM tuyệt đối
1. **CẤM ghi đè lời chứng kể chuyện bằng hướng dẫn bấm nút:** 3 trạm **Sổ / Bia / Giếng** hiển thị lời chứng (`[Px-CLUE-1..3]`); hướng dẫn thao tác máy đặt ở bệ điều khiển sân trước.
2. **CẤM lộ cú twist quá sớm ở Hồi I (Chương 1–3):** Hộ Vệ ở Hồi I chỉ đưa ra *vết lệch* và nghi ngờ mơ hồ, tuyệt đối không tố thẳng *"Dẫn Đường là Mặt Trời"* trước Chương 8.
3. **CẤM để câu kết mâu thuẫn nhau:** Kết thúc chuẩn là **8 chiếc chuông ngân lại cùng một nhịp** (mạng cộng hưởng tự do). Không viết câu nào bảo chuông đã "ngừng điểm".
4. **CẤM để Dẫn Đường câm lặng suốt chiến dịch:** Dẫn Đường phải có thoại riêng sau mỗi chương (ân cần ở Hồi I → gắt gỏng/né tránh ở Hồi II → trầm mặc ở Hồi III → đối chất ở Chương 9) và hỗ trợ lựa chọn đối chất từ Chương 5.
5. **CẤM tách rời Kẻ Giữ Ấn (Boss 1) và Chủ Điện (Boss 2):** Boss 1 là Vỏ Ấn / Lính Gác bị Dẫn Đường cài vào; Boss 2 là Hộ Vệ hoặc Di Chứng của hành tinh đó.
6. **CẤM đẩy lore quan trọng qua 1 dòng chat dễ trôi:** Lời chứng sau boss, 8 thư của Miên và thoại dài phải đọc lại được (qua `Hồi âm`, `Easy NPC` / `NPScenes`, `Written Book` hoặc `Patchouli`).

## 3. Mục lục số dòng `COT-TRUYEN.md` (chỉ đọc đoạn cần dùng)
Dùng `read_file` với `StartLine` / `EndLine` thay vì đọc cả file 79 KB:

| Phần / Nội dung | Dòng trong `COT-TRUYEN.md` |
|---|---|
| Phần I — Thế giới quan & Bi kịch lõi | `L10–L43` |
| Phần II — Cửu Tộc (9 Chủng tộc) & Tiến hóa 3 cấp | `L44–L81` |
| Phần III — NPC Tu Viện & Đối thoại theo giai đoạn | `L82–L140` |
| Phần IV — Hồi I (Ch.1 Sao Thủy `L159`, Ch.2 Sao Kim `L190`, Ch.3 Sao Hỏa `L222`) | `L141–L253` |
| Phần IV — Hồi II (Ch.4 Sao Mộc `L258`, Ch.5 Sao Thổ `L288`, Ch.6 Sao Thiên Vương `L319`) | `L254–L349` |
| Phần IV — Hồi III (Ch.7 Sao Hải Vương `L354`, Ch.8 Trái Đất `L386`) | `L350–L418` |
| Phần V — Ch.9 Cõi Mặt Trời, 4 Vọng âm, Boss cuối & Cái kết | `L419–L462` |
| Phần VI — Bảng tổng hợp nhanh cho Agent | `L463–hết` |

## 4. Ánh xạ sang mã nguồn hiện tại (0.9.9)
- **9 Chủng tộc & Khế ước mở đầu:** `Eclipse/Panel.java`, `Eclipse/Sol.java`, `Eclipse/forge.py` (`start`, `vow`)
- **NPC Tu viện & Đối chất:** `Eclipse/NpcScreen.java`, `Eclipse/canon99.py`, `Eclipse/forge.py` (lưu ý bản 0.9.9 đã bỏ NPC Aurelius ở Tu Viện)
- **Sách Patchouli & Cinematic Dialogue:** `Eclipse/narrative99.py`
- **Nhiệm vụ FTB Quests (3 Hồi):** `Eclipse/quests99.py`, `Eclipse/forge.py`
- **8 Phế tích, 24 Trạm, 8 Cơ chế giải đố:** `Eclipse/forge.py`, `Eclipse/trials.py`, `Eclipse/temples.py`, `Eclipse/conquest.py`
- **9 Cặp Boss & Thoại chuyển Phase:** `Eclipse/crown99.py`, `Eclipse/Conquest.java`, `Eclipse/forge.py`
