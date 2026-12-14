# THẾ GIỚI, CẢNH QUAN, PHẾ TÍCH & CONQUEST (0.9.9)

> Đọc file này khi làm nhiệm vụ về **địa hình 8 hành tinh, phế tích lấy chìa, mật độ công trình, dungeon trên trời/dưới đất, hoặc rương & loot**.

## 1. Tệp tài liệu & mã nguồn liên quan
- Cảnh quan 8 hành tinh & kiểm định QA: [`Eclipse/landscape/README.md`](../Eclipse/landscape/README.md), [`Eclipse/landscape/QA.md`](../Eclipse/landscape/QA.md), [`Eclipse/landscape/BASELINE.md`](../Eclipse/landscape/BASELINE.md)
- Định vị & bảo vệ 8 phế tích theo chương: `Eclipse/landscape/Sites.java`, `Eclipse/landscape/Relief.java`, `Eclipse/landscape/Scenery.java`, `Eclipse/landscape/PlanetSurface.java`
- Mật độ công trình, dungeon lưới 1248, 8 Hộ Vệ: `Eclipse/Conquest.java`, `Eclipse/conquest.py`
- Waystone, tuyến đền & dungeon ngẫu nhiên: `Eclipse/Routes.java`, `Eclipse/wild.py`

## 2. Quy tắc bảo vệ save & địa hình
- Thế giới mới tự tạo cờ `sol-landscape-v1` ở thư mục gốc save; **save cũ không có cờ này vẫn chạy chế độ cũ**, không tự tạo/xóa cờ trong save đang chơi.
- Tám phế tích (`r0..r7`) chỉ tìm đất và dựng khi người chơi tới đúng chương (`td = 10i+2` hoặc `10i+3`), tránh làm lag khi mới tạo world.

## 3. Conquest, Phế Tích & Loot
- **Giảm mật độ 6 cấp:** `DistrictDensity` (mixin tại `PlanetSurface.java`) gọi `Conquest.keep(...)` lọc 6 nhóm `352 → 3520` block.
- **Đảo trên trời & Hầm sâu (`fieldsky` / `fielddeep`):** Phân bố theo lưới `GRID = 1248`, chia 3 hạng (**Pháo đài / Thành trì / Huyền thoại**), khóa theo từng dimension hành tinh, có quái canh gác theo đợt (`sol_sealed`), rương theo hạng và Waystone sau khi dọn sạch.
- **8 Phế tích giữ chìa (`r0..r7`):** Đã thiết kế lại theo chuẩn **kiến trúc độc bản V2** (mỗi công trình 1 phong cách mặt bằng, dáng đứng siêu thực và **cơ chế mở khóa riêng**, bỏ khuôn mẫu sân vuông + 2 cầu ngang cũ).
- **6 Cấp rương & Loot:** `conquest.py` sinh `sol:loot_table/conquest/1..6` và 6 Global Loot Modifiers (`sol:bonus_1..6`) gắn thêm phần thưởng vào rương các mod khám phá.

## 4. Thiết kế V2 — Tám phế tích giữ chìa & Cơ chế mở khóa riêng

Mỗi phế tích có **phong cách kiến trúc riêng** và **cơ chế giải ấn khác nhau** trước khi có thể gõ trụ `Lodestone` ở tâm để đánh thức Kẻ Gác Chìa (vẫn giữ nguyên vị trí 8 ổ khóa Tu Viện ở cột cuối):

| STT | Phế tích *(Hành tinh)* | Phong cách kiến trúc V2 (Mặt bằng & Điểm nhấn siêu thực) | Cơ chế mở khóa Hộ Vệ riêng | Ổ khóa Tu Viện (X, Z), Y 124 |
|---:|---|---|---|---|
| **01** | **Lò Chuông Câm** *(Sao Thủy)* | **Gothic Bell Foundry:** Thập giá + 2 buồng bát giác `(±15, -6)`, tháp chuông nhọn `Y+28` treo Chuông Đồng 4 xích | **Nghi lễ nhóm lửa + gõ chuông:** Nhóm lại 2 lò đúc bát giác rồi gõ thẳng vào Quả Chuông Đồng ở tâm | `-16, -20` |
| **02** | **Thánh Đường Hơi Độc** *(Sao Kim)* | **Steampunk Refinery:** Sân tròn 2 tầng + 3 nhánh chữ Y `(±19, ±8)` & `(0, -20)`, 3 ống khói lệch cao `Y+18..25` | **Giải đố thứ tự 1 → 2 → 3:** Vặn 3 van hơi theo đúng thứ tự áp suất Thấp → Trung → Cao; sai sẽ phụt hơi đẩy lùi & reset | `16, -20` |
| **03** | **Thành Lũy Cờ Rách** *(Sao Hỏa)* | **Fractured War Bastion:** Hình thoi bị vết nứt thiên thạch cắt chéo, 2 chòi lệch tầng `(-22,+6)` / `(+20,-10)`, tháp nghiêng & 3 cờ đỏ rách | **Kéo cờ + phá vây phục kích:** Kéo lại 3 cột cờ chiến; mỗi lần chạm sẽ gọi 1 toán lính cát đỏ phục kích, dọn sạch mới mở | `25, -6` |
| **04** | **Điện Tro Sấm** *(Sao Mộc)* | **Faraday Observatory:** Đài bát giác nâng `Y+3` + 2 đảo chéo `(±24, ±10)`, cầu kính tím, 4 trụ chụm đỉnh `Y+28` phóng sét pha lê | **Chạy đua nối mạch (25 giây):** Chạm đảo trụ sét 1 mở đếm ngược 25s → chạy qua cầu kính sang đảo 2 rồi về tâm để khép mạch | `21, 17` |
| **05** | **Lăng Vành Khuyết** *(Sao Thổ)* | **Orbital Necropolis:** Mặt đồng hồ tròn + hành lang lưỡi liềm `(±24, -14)`, 2 vòng đá nghiêng `25°` lơ lửng `Y+11..26` | **Xoay đồng hồ thiên văn:** Chạm 2 bệ xoay (Vòng Ngoài & Vòng Trong) sao cho 2 tia sáng cùng khớp về hướng Đông (vành khuyết) | `11, 28` |
| **06** | **Tu Viện Đêm Trắng** *(Thiên Vương)* | **Twin-Axis Glacial Cloister:** Ngôi sao 6 cánh chia đôi cực Băng/Calcite `(±26, 0)`, mũi băng xiên `30°` + dải Cực Quang | **Vận chuyển 2 cực Lạnh / Ấm:** Lấy Lửa Lam ở cực Băng (Tây) thắp Đài Lam, rồi lấy Lửa Ấm ở cực Calcite (Đông) thắp Đài Bình Minh | `-13, 28` |
| **07** | **Thánh Điện Triều Đen** *(Hải Vương)* | **Inverted Abyssal Vortex:** Hố xoáy ốc chìm `Y-5` + 2 tay xoắn `(±25, ±12)`, 4 thác nước + 6 xương sườn thủy quái | **Biến đổi địa hình (Xả nước):** Hố ban đầu khô cạn; mở 4 cửa xả triều làm 4 thác nước thật đổ xuống ngập đáy hố & sáng đèn biển | `-24, 14` |
| **08** | **Đại Điện Rễ Tù** *(Trái Đất)* | **Hollow World-Tree:** Thân cây rỗng hữu cơ + 5 rễ sao biển `(±28, ±14)`, thân xoắn `Y+32`, tán đỗ quyên rộng & lõi rễ xuyên đỉnh | **Đánh phá 3 Lõi Rễ:** Trụ tâm bị lồng rễ quấn kín; lần theo 5 nhánh rễ tìm & chém vỡ 3 Lõi Rễ phát sáng để phá lồng | `-25, -7` |

Ở Tu Viện, đặt chìa bằng tay chính vào khối lodestone trên bậc vàng có tên hành tinh. Chạm lần hai để khởi hành. Quyền sử dụng được lưu theo tiến trình từng người. Dùng sai chìa không tiêu hao vật phẩm.

### Triển khai và tương thích save

- Tám phế tích lấy chìa nằm ở Overworld. Khi một người chơi đến chặng nhận Ấn, `Sites.java` chọn vị trí theo seed, khảo sát vùng 63 × 63 khối và tìm nền khô phía nam (+Z). Phế tích đã dựng giữ nguyên vị trí và cách mở cũ.
- `Eclipse/shrines.py` tạo từng mặt bằng. Mỗi tick dựng tối đa 210 lệnh xây, sau đó lưu số đợt kế tiếp vào `#v2batch`. Chỉ bật mốc dẫn đường khi đã đặt trụ và điểm tương tác. Dấu `sol_v2` phân biệt công trình mới với sân hai cánh cũ.
- Sau khi dùng Ấn tại phế tích, dùng tay chính bấm vào khối có nhãn. Riêng Lõi Rễ dùng chuột trái. Mỗi cờ Sao Hỏa gọi ba Koboleton của Cataclysm, gồm một tinh anh. Đồng hồ Sao Mộc chạy 500 tick tính cả đường quay về trụ.
- `Eclipse/ShrineTrials.java` lưu tiến độ riêng cho từng người. Nước, lửa và lồng rễ thay đổi chung trong world. Người chơi đến sau vẫn tương tác được tại các vị trí đã thay đổi và phải tự giải ấn để gọi Hộ Vệ.
- Chạy `python -X utf8 Eclipse/check_shrines.py` để đối chiếu vị trí với Java, kiểm tra đường đi từ phía nam, khoảng trống gọi Hộ Vệ và bốn dòng nước. Phép kiểm tra này chỉ xét hình học của bản dựng.
