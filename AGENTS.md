# QUY TẮC BẮT BUỘC CHO MỌI AGENT — HỒ SƠ TRO TÀN: NGAI MẶT TRỜI (THRONE OF SOL)

> **BẮT BUỘC ĐỌC ĐẦU TIÊN:** Trước khi viết, sửa, tạo mới hoặc kiểm thử bất kỳ nội dung nào liên quan đến nhiệm vụ (FTB Quests), thoại NPC, lời chứng, thư phụ, giải đố, tên boss, phase chiến đấu, vật phẩm lore, tên công trình hay mô tả chủng tộc, **MỌI AGENT PHẢI ĐỌC TOÀN BỘ FILE [`COT-TRUYEN.md`](./COT-TRUYEN.md)**.

## 1. Nguồn sự thật duy nhất (Single Source of Truth)
- **`COT-TRUYEN.md`** là Kinh Thánh Cốt Truyện (Story Bible) chính thức của dự án **Throne Of Sol / Hồ Sơ Tro Tàn** (chủ đề lõi: **Mặt Trời Đang Tắt Dần**).
- Mọi mã định danh trong `COT-TRUYEN.md` (như `[NPC-DD-C1]`, `[KEY-01]`, `[P1-CLUE-1]`, `[P1-BOSS2-P2]`, `[SIDE-01]`) phải được giữ đúng tinh thần và nội dung khi ánh xạ vào code.
- Nếu cần thay đổi tình tiết, thêm NPC hoặc đổi tên boss, **phải cập nhật `COT-TRUYEN.md` trước**, sau đó mới sửa code.

## 2. Sáu điều CẤM tuyệt đối khi làm game từ cốt truyện này
1. **CẤM ghi đè lời chứng kể chuyện bằng hướng dẫn bấm nút:** Lỗi cũ ở `Eclipse/trials.py` (`stories[n] = (*hints, ...)`) đã xóa sạch 24 mảnh lời kể. Phải tách rạch ròi: **3 trạm Sổ / Bia / Giếng** hiển thị lời chứng kể chuyện (`[Px-CLUE-1..3]`), còn hướng dẫn thao tác máy đặt ở **bệ điều khiển sân trước**.
2. **CẤM lộ cú twist quá sớm ở Hồi I (Chương 1–3):** Hộ Vệ Chương 1–3 chỉ đưa ra *vết lệch* và sự nghi ngờ mơ hồ, tuyệt đối không tố thẳng *"Dẫn Đường là Mặt Trời"* trước Chương 8.
3. **CẤM để câu kết mâu thuẫn nhau:** Kết thúc chuẩn là **8 chiếc chuông ngân lại cùng một nhịp** (mạng cộng hưởng tự do, không còn ai độc quyền giữ hộ). Không viết câu nào bảo chuông đã "ngừng điểm" ở đoạn kết.
4. **CẤM để Dẫn Đường câm lặng suốt chiến dịch:** Dẫn Đường phải có thoại riêng sau mỗi chương (từ ân cần ở Hồi I → gắt gỏng/né tránh ở Hồi II → trầm mặc ở Hồi III → đối chất trực diện ở Chương 9) và hỗ trợ lựa chọn đối chất từ Chương 5 trở đi.
5. **CẤM tách rời Kẻ Giữ Ấn (Boss 1) và Chủ Điện (Boss 2) khỏi cốt truyện:** Theo `COT-TRUYEN.md`, Boss 1 là **Vỏ Ấn / Lính Gác bị Dẫn Đường cài vào** (khớp câu *"đêm qua có kẻ khắc thêm tên"* của Aurelius), Boss 2 là **Hộ Vệ hoặc Di Chứng của hành tinh đó**.
6. **CẤM chỉ đẩy lore quan trọng qua 1 dòng chat dễ trôi:** Lời chứng sau boss, 8 bức thư của Miên và các đoạn đối thoại dài phải được đọc lại được (qua `Hồi âm`, `Easy NPC` / `NPScenes`, hoặc `Written Book`).

## 3. Bản đồ ánh xạ từ `COT-TRUYEN.md` sang mã nguồn hiện tại
| Thành phần cốt truyện | Tệp mã nguồn đích |
|---|---|
| 6 Chủng tộc & Khế ước mở đầu | `Eclipse/Panel.java`, `Eclipse/Sol.java`, `Eclipse/forge.py` (`start`, `vow`) |
| 3 NPC Tu viện (Dẫn Đường, Aurelius, Kael) & nhánh Đối chất | `Eclipse/story99.py`, `Eclipse/forge.py` (`touch/guide`, `touch/archive`), `Easy NPC` |
| 8 Phế tích lấy Chìa ở Overworld | `Eclipse/forge.py` (`ruins`, `call0..7`, `won0..7`, `key0..7`) |
| 24 Trạm Sổ / Bia / Giếng & 8 Cơ chế giải đố sân trước | `Eclipse/forge.py` (`stories`, `s0_0..s7_2`), `Eclipse/trials.py` (`devices`, `trial95`), `Eclipse/temples.py` (hầm 3 tầng Sao Kim & Sao Hải Vương) |
| 8 Thư phụ (Tuyến Miên) & 4 Vọng âm Mặt Trời | `Eclipse/forge.py` (`side0..7`, `s8_0..s8_3`, `touch/ghost`) |
| 9 Cặp Boss & Thoại chuyển Phase (P1 / P2 / P3) | `Eclipse/crown99.py` (`roster`, `crown/mini`, `crown/king`, `crown/wave`), `Eclipse/forge.py` (`pulse0..8`, `victory0..8`) |
| Mô tả nhiệm vụ theo 3 Hồi | `Eclipse/forge.py` (sinh `eclip.snbt`) |
