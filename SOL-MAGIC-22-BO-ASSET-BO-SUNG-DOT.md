# SOL MAGIC · ĐẶC TẢ 48 ASSET 3D BỔ SUNG CHO TOÀN BỘ 22 BỘ THỨC TỈNH (BẢN GIAO CHO DOT)

> **Mục tiêu:** Bỏ triệt để mọi tấm **2D phẳng / billboard** và **đường thẳng đơn điệu** còn sót lại. Kết hợp **36 model Blockbench đã có** (KHÔNG làm lại) với **48 model 3D mới dưới đây** để đạt tổng cộng **84 model 3D Blockbench đồng bộ** cho toàn bộ **22 bộ hoạt động** (107 chiêu).  
> **Trạng thái 4 bộ V3 (`sol_tu_cuc`, `sol_di_chat`, `sol_luat_an`, `sol_doi_no`):** Tạm hoãn — không dựng ở gói này.

---

## 1. NGUYÊN TẮC DỰNG HÌNH BẮT BUỘC (TƯƠNG THÍCH 100% `SolBlockModel.java`)

1. **Cấm 2D phẳng, Billboard & Đường thẳng đơn điệu:**
   - Mọi **vệt chém, tia sét, roi nước, sóng chấn động, rãnh nứt, lá chắn, mây giông, cột lửa** phải là **khối 3D thực thụ** có độ dày, mặt vát (bevel / taper), nhiều lớp chồng chiều sâu — nhìn đẹp và dày dặn từ cả góc trước, góc ¾, góc ngang và góc trên cao.
   - Không dựng 1 tấm plane mỏng dính quay theo camera; không ghép ống vuông gãy góc 90°.
2. **Quy chuẩn file xuất (tương thích trực tiếp `Eclipse/magic/pack_v2_assets.py`):**
   - Mỗi asset gồm đúng **3 file bắt buộc** trong `assets/<tên>/`:
     - `<tên>.bbmodel` (hỗ trợ cả `cube` và `mesh`; `pack_v2_assets.py` tự bake ra JSON quad).
     - `<tên>_atlas.png` (pixel-nearest, phân cấp rõ **khối tối / mặt trung gian / viền sáng**).
     - `<tên>_emissive.png` (**nền không phát sáng bắt buộc là `#000000` đen đặc**, chỉ vùng lõi/viền phát sáng có màu; engine dùng `RenderType.eyes` cộng sáng nên giữ nguyên 100% màu base Pass 1).
   - Kèm ảnh duyệt 4 góc (`<tên>_kiem_4_goc.jpg`) đặt cạnh nhân vật 1.8b cho các model lớn.
3. **Luật xuyên thấu RGBA (cho lồng/vỏ/vòm nhìn xuyên):**
   - Với các model cần nhìn thấy người/mob bên trong (`mang_nuoc_bao_ve`, `cau_thoi_gian_dau_gio`, `khien_linh_che_chu`, `vom_bao_do_doan_gioi`), vẽ **vách bán trong suốt `alpha 42–68`** trực tiếp trong `_atlas.png`, còn **sườn/viền/khớp giữ đặc `alpha 255`** (giống bản vá `khoi_bang_giam`).
4. **Luật chống che tầm nhìn (giáp/vỏ quanh thân):**
   - Thiết kế dạng **chữ U**, cao **`Y = 0.45..1.30b`**, chừa **khe mở trước mặt `±40°` quanh `+Z`**, luôn thấp hơn tầm mắt `1.62b` tối thiểu `0.30b` (giống bản vá `vo_kim`).
5. **Luật Pivot & Trục:**
   - **Model đứng/bám đất:** Pivot tại `(0, 0, 0)` ở tâm đáy.
   - **Model đạn/phóng/tia ngang:** Mũi hướng **`+Z`**, pivot tại tâm thân hoặc chuôi/mắt kim.
   - **Model vòng/cầu xoay:** Pivot tại tâm đáy (hoặc tâm cầu), trục quay **`+Y`**.

---

## 2. DANH SÁCH 48 MODEL 3D BỔ SUNG CHO ĐỦ 22 BỘ + DÙNG CHUNG

> Các model trong ngoặc **[Đã có: ...]** là đã nằm sẵn trong `solmodels/` — **KHÔNG dựng lại**.

---

### DÙNG CHUNG (1 model)

| Mã & Tên `.bbmodel` | Chiêu sử dụng | Thay thế cái cũ | Cấu trúc khối 3D & Kích thước | Bảng màu Hex (Base + Emissive) & Alpha | Pivot, Trục & Lưu ý |
|---|---|---|---|---|---|
| **`#01` `song_chan_dong_3d`** | Nhật Viêm, Thiên Thạch, Cự Ảnh Nổ, Tâm Bạo, Cự Kiếm, Dội Chấn, Áp Đảo | Thay vòng phẳng 2D / quad tròn dẹt | Vòng nhẫn sóng áp suất **3D gồ ghề 2 tầng** (vành trong cao, vành ngoài răng cưa vát nhọn), `Ø4.0b × cao 0.55b` (engine tự scale `1× → 8×`) | Base: `#C8C2B8` / `#F0EAE0` · Emissive: `#FFFFFF` (nhẹ ở mép) · Alpha `190` | Pivot tâm đáy `(0,0,0)`, quay `+Y`, phẳng `Y=0` |

---

### 01 · Hỏa (`sol_hoa`) — **[Đã có: `hoa_cau`, `viem_de`, `viem_de_animate`]** *(CHỈ lửa thuần — CẤM màu lava/magma)*

| Mã & Tên `.bbmodel` | Chiêu sử dụng | Thay thế cái cũ | Cấu trúc khối 3D & Kích thước | Bảng màu Hex (Base + Emissive) & Alpha | Pivot, Trục & Lưu ý |
|---|---|---|---|---|---|
| **`#02` `quyen_hoa_3d`** | Lv5 Hỏa Quyền | Thay đấm lửa dẹt & sóng phẳng | **Găng nắm đấm ngọn lửa 3D** có khớp ngón vuông lớn + 4 lưỡi lửa vuốt ngược về cẳng tay, dài `2.4b` | Base: `#9E2A12` / `#E85D1A` / `#FFB84D` · Emissive: `#FFE380` (lõi khớp & đỉnh lửa) | Pivot cổ tay, đấm hướng `+Z` |
| **`#03` `tuong_lua_manh`** | Lv10 Hỏa Bộ | Thay billboard lửa dọc vết lướt | **Cụm dải lửa 3D uốn lượn 3 lớp** (thấp–cao lệch nhau), rộng `1.6b × cao 1.5b × dày 0.45b` | Base: `#8C2310` / `#F06A1E` / `#FFD15C` · Emissive: `#FFF0A8` (lõi giữa) | Pivot tâm đáy, đặt nối tiếp sau gót caster |
| **`#04` `cot_lua_bung_3d`** | Lv24 Nhật Viêm | Thay cột lửa phẳng sau vụ nổ | **Cột lửa xoắn ốc 3D vát nhọn đỉnh** (4 dải xoắn quanh lõi rỗng), `Ø2.4b × cao 12b` | Base: `#7A1D0C` / `#E55318` / `#FFAA33` · Emissive: `#FFF2B2` (đường xoắn lõi) | Pivot tâm đáy `(0,0,0)`, mọc `8` cột quanh tâm nổ |

---

### 02 · Lôi (`sol_loi`) — **[Đã có: chưa có model riêng]**

| Mã & Tên `.bbmodel` | Chiêu sử dụng | Thay thế cái cũ | Cấu trúc khối 3D & Kích thước | Bảng màu Hex (Base + Emissive) & Alpha | Pivot, Trục & Lưu ý |
|---|---|---|---|---|---|
| **`#05` `may_giong_thien_loi`** | Lv27 Thiên Lôi | Thay vùng trống / mây particle mỏng | **Cụm mây giông tối 3 tầng voxel** xếp lệch tự nhiên, `Ø16b × cao 4.5b`, đáy có khe nứt sáng | Base: `#1B1F2E` / `#2B334B` / `#404C6E` · Emissive: `#8BE4FF` (khe đáy mây) | Pivot tâm đáy, đặt `Y+14`, không xoay nhanh |
| **`#06` `tia_set_zig_zag_3d`** | Lv0 Điện Châm, Lv11 Thiểm Bộ, Lv19 Liên Lôi | Thay ống nhựa xanh vuông bẻ 90° & ribbon 2D | **Tia sét đa diện 3D cực mảnh** gãy khúc tự nhiên (nhiều đốt lệch góc + 2 nhánh phụ nhọn dần), dài `4.0b × dày 0.08–0.18b` | Base: `#3B82D6` / `#8BE8FF` · Emissive: `#FFFFFF` (lõi trong suốt đầu tia) | Pivot đầu gốc, hướng `+Z`, scale dọc Z theo tầm |
| **`#07` `cot_set_giang_3d`** | Lv4 Lôi Giáng, Lv27 Thiên Lôi | Thay cột thẳng đơn điệu | **Cột sét thẳng trời→đất 3D** có lõi trắng xoắn + 4 nhánh rẽ xéo sắc nhọn ở giữa thân, `cao 16b × dày 0.14–0.35b` | Base: `#2E6FCC` / `#7FDFFF` · Emissive: `#FFFFFF` (toàn lõi chính) | Pivot đáy chạm đất `(0,0,0)` |

---

### 03 · Thủy (`sol_thuy`) — **[Đã có: `song_than_3_tang`]**

| Mã & Tên `.bbmodel` | Chiêu sử dụng | Thay thế cái cũ | Cấu trúc khối 3D & Kích thước | Bảng màu Hex (Base + Emissive) & Alpha | Pivot, Trục & Lưu ý |
|---|---|---|---|---|---|
| **`#08` `roi_nuoc_cong_3d`** | Lv0 Roi Triều | Thay mũi tên thẳng & ribbon 2D | **Dải roi nước chữ S 3D** (3 sắc độ từ gốc đậm tới ngọn bọt trắng, vuốt nhọn đầu roi), dài `6.0b` | Base: `#144C88` / `#2B8AD8` / `#9EE4FF` / `#F0FAFF` · Emissive: `#7FE0FF` (gờ bọt nhẹ) | Pivot tay cầm, phóng hướng `+Z` |
| **`#09` `xoay_nuoc_long_3d`** | Lv4 Hồi Lưu | Thay vòng tròn phẳng dưới sàn | **Phễu xoáy nước 3D thấp** gồm 3 dải cong xoắn ốc từ ngoài tụ vào hố giữa, `Ø6.0b × cao 1.1b` | Base: `#12457A` / `#267EC9` / `#7CD8FA` · Alpha vách `140–210` | Pivot tâm đáy `(0,0,0)`, quay `+Y` |
| **`#10` `mang_nuoc_bao_ve`** | Lv9 Màng Nước | Thay quả cầu nước che mặt | **Vòm màng nước chữ U 3D** gồm 6 dải nước uốn lượn thấp quanh thân, **hở khe trước `±40°`**, `Y=0.4..1.28b` | Base: `#1C6AB8` / `#5AC2F2` · Alpha vách `60–90`, gờ bọt `220` | Pivot chân caster, bám `-le.yBodyRot`, ẩn góc 1 |
| **`#11` `cot_xoay_trieu_dao`** | Lv16 Triều Đảo | Thay cột nước vuông | **Cột xoáy nước bùng lên 3D** (đáy hẹp → đỉnh xòe 4 lưỡi sóng cuộn đổ + bọt trắng), `Ø3.2b × cao 8.0b` | Base: `#164E8A` / `#2E8FE0` / `#D8F5FF` · Alpha `160–240` | Pivot tâm đáy `(0,0,0)` |

---

### 04 · Bóng Tối (`sol_bong_toi`) — **[Đã có: `dam_lay_bong`, `gai_bong_toi`]**

| Mã & Tên `.bbmodel` | Chiêu sử dụng | Thay thế cái cũ | Cấu trúc khối 3D & Kích thước | Bảng màu Hex (Base + Emissive) & Alpha | Pivot, Trục & Lưu ý |
|---|---|---|---|---|---|
| **`#12` `ho_den_xoay_3d`** | Lv6 Bóng Mồi | Thay hình tròn đen phẳng | **Lòng phễu hố đen 3D lõm sâu** + 3 dải bóng tối rách xoắn quanh miệng phễu, `Ø4.5b × sâu/cao 1.2b` | Base: `#0B0712` / `#201133` / `#492170` · Emissive: `#9A4DFF` (viền rìa mỏng) | Pivot tâm miệng, quay `+Y` |
| **`#13` `ban_tay_bong_keo`** | Lv21 Đoạt Ảnh | Thay vòng tím đơn điệu | **Cặp bàn tay/móng bóng tối 3D** trồi nghiêng từ sàn chụp vào trong (không ngón nhỏ vụn, dùng khối vát góc cạnh), `cao 2.6b` | Base: `#0D0915` / `#291642` · Emissive: `#8C3FFF` (vân mu bàn tay) | Pivot tâm đáy `(0,0,0)` |

---

### 05 · Ánh Sáng (`sol_anh_sang`) — **[Đã có: `lang_kinh_quang`, `quang_kiem`]**

| Mã & Tên `.bbmodel` | Chiêu sử dụng | Thay thế cái cũ | Cấu trúc khối 3D & Kích thước | Bảng màu Hex (Base + Emissive) & Alpha | Pivot, Trục & Lưu ý |
|---|---|---|---|---|---|
| **`#14` `tia_quang_ben_3d`** | Lv0 Tia Sớm, Lv4 Tách Quang | Thay line/ribbon 2D phẳng | **Mũi thương ánh sáng 3D thuôn 2 đầu** (lõi lăng trụ lục giác + 2 cánh tia nhỏ), dài `2.6b × dày 0.16b` | Base: `#D9A426` / `#FFE27A` · Emissive: `#FFFBE0` (lõi giữa) | Pivot tâm, hướng `+Z` |
| **`#15` `vong_hao_quang_hoi_tu`** | Lv25 Hội Tụ | Thay đĩa phẳng đơn điệu | **3 vòng nhẫn cổ tự 3D đồng tâm** (có khấc hình học sắc nét, rỗng tâm), `Ø12b × dày 0.45b` | Base: `#C9931E` / `#FFE066` · Emissive: `#FFF9CC` (mép khấc) | Pivot tâm vòng, đặt ngang trên trời `Y+20` |
| **`#16` `quang_tru_hoi_tu`** | Lv25 Hội Tụ | Thay ống sáng mờ | **Cột quang trụ đa giác 3D** (lõi trụ 8 cạnh + 4 dải xoắn vàng bao quanh), `Ø4.0b × cao 28b` | Base: `#E6B83A` / `#FFF3B0` · Emissive: `#FFFFFF` (lõi) · Alpha `110–210` | Pivot tâm đáy `(0,0,0)` |

---

### 06 · Băng (`sol_bang`) — **[Đã có: `gai_bang_cum`, `khoi_bang_giam`]**

| Mã & Tên `.bbmodel` | Chiêu sử dụng | Thay thế cái cũ | Cấu trúc khối 3D & Kích thước | Bảng màu Hex (Base + Emissive) & Alpha | Pivot, Trục & Lưu ý |
|---|---|---|---|---|---|
| **`#17` `manh_bang_dao_3d`** | Lv0 Mảnh Sương | Thay sprite băng phẳng | **Lưỡi tinh thể băng vát 3D** (mũi nhọn sắc, gờ sống lệch), dài `1.4b × dày 0.22b` | Base: `#3B85C4` / `#8AD8FF` / `#E6F9FF` · Emissive: `#B8F0FF` (viền cạnh) | Pivot tâm, hướng `+Z` |
| **`#18` `non_han_phong_3d`** | Lv6 Hàn Phong | Thay luồng hạt rời rạc | **Chùm 5 mũi gió-sương xoắn 3D hình nón** nở rộng dần từ tay ra trước, dài `5.0b` | Base: `#5AAEE0` / `#C4EEFF` · Alpha vách `70–130` | Pivot đỉnh nón (cầm tay), hướng `+Z` |
| **`#19` `giao_bang_luc_giac`** | Lv27 Đêm Trắng | Thay gai rời trước khi đóng băng | **Mũi giáo băng lục giác 3D** thân thon dài + 2 ngạnh tinh thể gần đầu, dài `5.5b × dày 0.45b` | Base: `#2B6EA8` / `#7AD0F8` / `#FFFFFF` · Emissive: `#A6EBFF` (cạnh sắc) | Pivot tâm, treo `6` mũi thành vương miện trước lúc giáng |

---

### 07 · Gió (`sol_gio`) — **[Đã có: `luoi_gio_cong`, `mat_xoay_vong`]**

| Mã & Tên `.bbmodel` | Chiêu sử dụng | Thay thế cái cũ | Cấu trúc khối 3D & Kích thước | Bảng màu Hex (Base + Emissive) & Alpha | Pivot, Trục & Lưu ý |
|---|---|---|---|---|---|
| **`#20` `canh_gio_chan_3d`** | Lv8 Phong Bộ | Thay vòng gió phẳng dưới chân | **2 dải lốc gió 3D xoắn nâng dưới gót** + 2 luồng nhỏ lệch hai bên hông, `Ø1.8b × cao 1.1b` | Base: `#6EA89C` / `#BFEAE0` / `#F0FFFB` · Alpha `90–160` | Pivot chân caster, quay `+Y` |
| **`#21` `vong_gio_ban_cau_3d`** | Lv4 Đổi Luồng | Thay quạt phẳng 2D | **Khiên sóng khí bán cầu vát cạnh 3D** (3 lớp sườn cong đẩy ra trước), rộng `3.2b × cao 2.0b` | Base: `#5C998E` / `#B5E6DA` · Alpha `75–145` | Pivot tâm đáy, hướng `+Z` |

---

### 08 · Mộc (`sol_moc`) — **[Đã có: `re_moc_troi`, `hoa_rung_thuc`]**

| Mã & Tên `.bbmodel` | Chiêu sử dụng | Thay thế cái cũ | Cấu trúc khối 3D & Kích thước | Bảng màu Hex (Base + Emissive) & Alpha | Pivot, Trục & Lưu ý |
|---|---|---|---|---|---|
| **`#22` `hat_gai_moc_3d`** | Lv0 Hạt Gai | Thay hạt bắn đơn điệu | **Củ gai gỗ 3D** có 6 gai nhọn vát cạnh tủa quanh thân, `Ø0.6b` | Base: `#4B3520` / `#4E7A2E` / `#8FC24B` · Emissive: `#9BE85D` (đầu gai nhẹ) | Pivot tâm, hướng `+Z` |
| **`#23` `giap_vo_go_u`** | Lv10 Vỏ Gỗ | Thay giáp khối che kín mặt | **Lớp vỏ gỗ thớ chéo chữ U 3D** bọc vai/ngực/lưng + 2 mầm lá nhỏ ở vai sau, `Y=0.45..1.28b` | Base: `#4A331D` / `#6E4E2E` / `#5D8F36` · Khe mở trước `±40°` | Pivot chân caster, bám `-le.yBodyRot`, ẩn góc 1 |
| **`#24` `nhanh_gai_quat_3d`** | Lv18 Ghép Cành | Thay vệt quất phẳng | **Nhành roi gai cong 3D** (nhiều đốt gỗ nối nhau + gai bên rìa vươn nhọn), dài `6.0b` | Base: `#3D2916` / `#5C3E22` / `#7FB342` | Pivot gốc cầm tay, quét cung 180° |

---

### 09 · Thạch (`sol_thach`) — **[Đã có: `cot_da_bazan`, `manh_vo_dat`]**

| Mã & Tên `.bbmodel` | Chiêu sử dụng | Thay thế cái cũ | Cấu trúc khối 3D & Kích thước | Bảng màu Hex (Base + Emissive) & Alpha | Pivot, Trục & Lưu ý |
|---|---|---|---|---|---|
| **`#25` `quyen_thach_3d`** | Lv0 Thạch Quyền | Thay nắm đấm đá vuông trơn | **Găng đá bazan góc cạnh 3D** (mặt đá nứt chéo + các khấc đốt tay nặng), dài `1.9b` | Base: `#353338` / `#59555E` / `#8A837E` · Emissive: `#E8A85C` (vết rạn nhỏ) | Pivot cổ tay, đấm `+Z` |
| **`#26` `vong_bam_dat_3d`** | Lv9 Bám Đất | Thay vòng phẳng quanh chân | **6 tảng đá vát góc thấp 3D** xếp vòng tròn quanh gót chân, `Ø2.2b × cao 0.45b` | Base: `#2F2D33` / `#575359` / `#7A736E` | Pivot tâm đáy `(0,0,0)` |
| **`#27` `ranh_nut_dat_3d`** | Lv16 Dội Chấn, Lv24 Địa Thành | Thay decal nét đứt 2D phẳng | **Mảng rãnh nứt đá 3D dạng NÉT ĐỨT** (3 đoạn đá tách nhau trồi mép nghiêng dọc tia), dài `6.0b × cao 0.25b` | Base: `#262429` / `#4A464C` · Emissive: `#D8A86C` (khe nứt mờ) | Pivot đầu gốc, xếp tia xuyên tâm quanh caster |

---

### 10 · Cắt Không Gian (`sol_cat_khong_gian`) — **[Đã có: chưa có model riêng, trước chỉ dùng ribbon 2D]**

| Mã & Tên `.bbmodel` | Chiêu sử dụng | Thay thế cái cũ | Cấu trúc khối 3D & Kích thước | Bảng màu Hex (Base + Emissive) & Alpha | Pivot, Trục & Lưu ý |
|---|---|---|---|---|---|
| **`#28` `luoi_cat_cong_3d`** | Lv0 Vết Rạch, Lv14 Khe Gãy, Lv22 Lưới Rạn | Thay hoàn toàn ribbon 2D phẳng | **Lưỡi chém không gian cong 3D cực sắc** (lõi đen đặc vát 2 mép lưỡi dao + viền trắng/đỏ nhọn hai đầu), dài `4.5b × dày 0.08–0.22b` | Base: `#09090D` · Emissive: `#FFFFFF` (mép trong) & `#FF2A3C` (biến thể đỏ) | Pivot tâm cung; `Khe Gãy` scale theo đoạn A→B |
| **`#29` `tuong_rach_doc_3d`** | Lv7 Phân Tuyến | Thay đường thẳng phẳng | **Tường khe nứt dọc không gian 3D** (hai mép rạn so le mở hé khe tối giữa), dài `8.0b × cao 3.2b × dày 0.28b` | Base: `#08070B` / `#2E1418` · Emissive: `#FFFFFF` / `#FF3344` (rìa xé) | Pivot tâm đáy, kéo dài dọc hướng ngắm |
| **`#30` `vom_bao_do_doan_gioi`** | Lv30 Đoạn Giới | Thay khung vòm đơn điệu | **Vòm bão đỏ rách không gian 2 tầng 3D** gồm 8 sườn cung nứt chéo **chừa khe thoáng lớn** (không che kín màn), `Ø32b × cao 16b` | Base: `#1A080A` / `#4A0D14` · Emissive: `#FF2438` (gờ nứt) · Alpha `130–200` | Pivot tâm đáy, `pitch=0, roll=0`, tâm cố định |

---

### 11 · Trọng Lực (`sol_trong_luc`) — **[Đã có: `be_da_trong_luc`, `thien_thach_giang`, `manh_vo_dat`]** *(Phong cách Fujitora)*

| Mã & Tên `.bbmodel` | Chiêu sử dụng | Thay thế cái cũ | Cấu trúc khối 3D & Kích thước | Bảng màu Hex (Base + Emissive) & Alpha | Pivot, Trục & Lưu ý |
|---|---|---|---|---|---|
| **`#31` `vong_trong_luc_fujitora`** | Lv6 Kéo Tâm, Lv11 Bước Nhẹ, Lv20 Đảo Trọng, Lv28 Thiên Thạch | Thay 10 chấm glow & đĩa phẳng 2D | **Đĩa vòng trọng lực tím 3 tầng 3D** (nhiều vòng khấc đồng tâm có độ dày & rãnh hở sắc nét), `Ø5.0b × cao 0.22b` | Base: `#2B144A` / `#6E2FE0` · Emissive: `#D7A8FF` (cạnh khấc) · Alpha `185` | Pivot tâm đáy, xoay Y siêu chậm `0.4°–1°/tick` |
| **`#32` `tam_ep_trong_luc_3d`** | Lv0 Áp Trọng | Thay mặt phẳng tím mờ | **Khối khung ép trọng lực ngang 3D** (4 cạnh dầm năng lượng dày + mặt gân chéo rỗng giữa), `Ø4.0b × cao 0.35b` | Base: `#220F3B` / `#7C3AED` · Emissive: `#E2C4FF` · Alpha `140–210` | Pivot tâm, đập thẳng xuống sàn |

---

### 12 · Khe Giờ (`sol_khe_gio`) — **[Đã có: `vong_thoi_gian_julius`, `phan_than_du_than`]**

| Mã & Tên `.bbmodel` | Chiêu sử dụng | Thay thế cái cũ | Cấu trúc khối 3D & Kích thước | Bảng màu Hex (Base + Emissive) & Alpha | Pivot, Trục & Lưu ý |
|---|---|---|---|---|---|
| **`#33` `cau_thoi_gian_dau_gio`** | Lv0 Dấu Giờ, Lv21 Khoảnh Ngưng | Thay vòng đơn điệu | **Lồng cầu thời gian chữ thập 3D** (2 vòng kinh tuyến vát mỏng + lõi số La Mã bán trong suốt, kiểu Julius), `Ø5.0b` | Base: `#145E6E` / `#38C6D9` · Emissive: `#B6FAFF` · Alpha vách `48–75` | Pivot tâm cầu, đặt theo tâm ngắm |
| **`#34` `kim_dong_ho_tia_3d`** | Lv6 Trễ Nhịp | Thay tia thẳng phẳng | **Mũi kim đồng hồ 3D sắc lẹm** (đuôi hình khoen tròn + thân vát nhọn như kim phút cổ), dài `2.8b × dày 0.14b` | Base: `#166B7A` / `#4EDAE8` · Emissive: `#C8FCFF` | Pivot đuôi khoen, phóng hướng `+Z` |

---

### 13 · Dịch Chuyển (`sol_dich_chuyen`) — **[Đã có: `dau_neo_dich_chuyen`]**

| Mã & Tên `.bbmodel` | Chiêu sử dụng | Thay thế cái cũ | Cấu trúc khối 3D & Kích thước | Bảng màu Hex (Base + Emissive) & Alpha | Pivot, Trục & Lưu ý |
|---|---|---|---|---|---|
| **`#35` `khe_xe_dich_chuyen_3d`** | Lv0 Nháy Bước, Lv12 Đột Kích Khe | Thay vết xé 2D phẳng | **Cổng vết rách dọc 3D hình thoi** (4 mảnh pha lê tím tách quanh khe tối), `rộng 1.2b × cao 2.4b × dày 0.35b` | Base: `#1A0E2E` / `#6F3CE8` · Emissive: `#C9A8FF` (cạnh trong) | Pivot tâm đáy `(0,0,0)` |
| **`#36` `vong_ep_roi_anh_tra`** | Lv20 Ảnh Trả | Thay vòng tím đơn điệu | **Vòng ấn ném/ép dọc 3D** có 4 mũi tên hướng thẳng lên (hoặc lật xuống lúc ép rơi), `Ø4.0b × cao 0.8b` | Base: `#2E1452` / `#8C52FF` · Emissive: `#E6CFFF` | Pivot tâm, lật `180°` lúc ép rơi |

---

### 14 · Phân Thân (`sol_phan_than`) — **[Đã có: `phan_than_du_than`]** *(Deidara)*

| Mã & Tên `.bbmodel` | Chiêu sử dụng | Thay thế cái cũ | Cấu trúc khối 3D & Kích thước | Bảng màu Hex (Base + Emissive) & Alpha | Pivot, Trục & Lưu ý |
|---|---|---|---|---|---|
| **`#37` `loi_no_deidara`** | Lv0 Kích Nổ, Lv25 Cự Ảnh Nổ | Thay vụ nổ particle đơn điệu | **Khối lõi nổ C4 đa tầng 3D** (nhân cầu sáng gồ ghề + 6 gai áp suất ngang bung đều), `Ø4.0b` (scale `1× → 4×`) | Base: `#D95C1A` / `#FFD24C` · Emissive: `#FFFFFF` (nhân sáng rực) | Pivot tâm nổ, nở nhanh `0.3s` rồi tan khói |

---

### 15 · Tơ Tuyến (`sol_to_tuyen`) — **[Đã có: `long_chim_to`, `mui_kim_xa_to`]** *(Doflamingo)*

| Mã & Tên `.bbmodel` | Chiêu sử dụng | Thay thế cái cũ | Cấu trúc khối 3D & Kích thước | Bảng màu Hex (Base + Emissive) & Alpha | Pivot, Trục & Lưu ý |
|---|---|---|---|---|---|
| **`#38` `cum_to_dan_cheo_3d`** | Lv11 Lưới Tơ, Lv19 Đan Chéo | Thay đường kẻ thẳng mảnh 2D | **Bó 3 sợi tơ bện xoắn 3D sắc cạnh** có khớp nút bạc giữa các đoạn, dài `6.0b × dày 0.08–0.14b` | Base: `#B8C2CC` / `#EDF2F7` · Emissive: `#FFFFFF` (mép sắc nhẹ) | Pivot đầu gốc, kéo giãn dọc `+Z` theo A→B |

---

### 16 · Hộ Linh (`sol_ho_linh`) — **[Đã có: `ho_linh_stand`]**

| Mã & Tên `.bbmodel` | Chiêu sử dụng | Thay thế cái cũ | Cấu trúc khối 3D & Kích thước | Bảng màu Hex (Base + Emissive) & Alpha | Pivot, Trục & Lưu ý |
|---|---|---|---|---|---|
| **`#39` `khien_linh_che_chu`** | Lv10 Che Chủ | Thay khung phẳng che ngực | **Khiên lục giác 3D phân tầng** (viền đặc prismarine, mặt kính xanh bán trong suốt), `rộng 1.8b × cao 1.6b` | Base: `#1B5C6B` / `#49B6C9` · Emissive: `#9FF7FF` · Alpha mặt `65` | Pivot tâm, dựng trước ngực khi kích |
| **`#40` `hao_quang_hop_linh`** | Lv27 Hợp Linh | Thay vòng sáng phẳng | **Cặp cánh ấn linh thể 3D nhỏ sau lưng** (gắn 2 bên vai, gọn không che màn), `rộng 2.4b × cao 1.3b` | Base: `#18505E` / `#42B8CC` · Emissive: `#A8FCFF` | Pivot giữa 2 vai, bám thân caster |

---

### 17 · Fenrir (`sol_fenrir`) — **[Đã có: `fenrir`, `vuot_bang_fenrir`]**

| Mã & Tên `.bbmodel` | Chiêu sử dụng | Thay thế cái cũ | Cấu trúc khối 3D & Kích thước | Bảng màu Hex (Base + Emissive) & Alpha | Pivot, Trục & Lưu ý |
|---|---|---|---|---|---|
| **`#41` `dau_nanh_truy_dau`** | Lv0 Truy Dấu | Thay icon 2D trên đầu quái | **Dấu cặp nanh sói băng 3D nhỏ** lơ lửng trên đầu con mồi, `rộng 0.9b × cao 0.6b` | Base: `#2B6291` / `#7AD0FF` · Emissive: `#C4F0FF` | Pivot tâm đáy, xoay Y chậm |

---

### 18 · Nemea (`sol_nemea`) — **[Đã có: `nemea`]**

| Mã & Tên `.bbmodel` | Chiêu sử dụng | Thay thế cái cũ | Cấu trúc khối 3D & Kích thước | Bảng màu Hex (Base + Emissive) & Alpha | Pivot, Trục & Lưu ý |
|---|---|---|---|---|---|
| **`#42` `vuot_nang_nemea`** | Lv0 Vuốt Nặng | Thay vệt quét đỏ 2D | **3 vệt vuốt sư tử vàng-đỏ cong 3D** dày dặn hơn vuốt Fenrir, rộng `2.4b × dài 2.8b` | Base: `#8A3412` / `#E08B28` / `#FFD86B` · Emissive: `#FFF0A6` | Pivot gốc vuốt, hướng `+Z` |
| **`#43` `vong_gam_nemea`** | Lv7 Uy Gầm | Thay vòng tròn phẳng 2D | **Vòng sóng gầm 3D răng cưa hướng ngoài** (khối dày 3D nở từ miệng sư tử), `Ø3.5b × cao 0.9b` | Base: `#9E4814` / `#F0A632` · Emissive: `#FFE899` · Alpha `185` | Pivot tâm đáy, scale `1× → 4×` |

---

### 19 · Roc (`sol_roc`) — **[Đã có: `roc`, `long_vu_roc`]**

| Mã & Tên `.bbmodel` | Chiêu sử dụng | Thay thế cái cũ | Cấu trúc khối 3D & Kích thước | Bảng màu Hex (Base + Emissive) & Alpha | Pivot, Trục & Lưu ý |
|---|---|---|---|---|---|
| **`#44` `bao_long_vu_3d`** | Lv30 Ưng Hóa | Thay hạt rơi lẻ tẻ | **Cụm 6 lông vũ sắc xếp xoắn 3D** theo luồng gió bay vòng quanh sải cánh khi bổ nhào, `Ø3.8b × cao 1.8b` | Base: `#2B4666` / `#7DA3C7` / `#E6F2FF` · Emissive: `#9ED8FF` (cạnh lông) | Pivot tâm, xoay `+Y` |

---

### 20 · Cự Thể (`sol_cu_the`) — **[Đã có: `cu_kiem_quat`, `cu_thuong_dam`, `cu_bua_dap`]**

| Mã & Tên `.bbmodel` | Chiêu sử dụng | Thay thế cái cũ | Cấu trúc khối 3D & Kích thước | Bảng màu Hex (Base + Emissive) & Alpha | Pivot, Trục & Lưu ý |
|---|---|---|---|---|---|
| **`#45` `bui_chan_khong_lo`** | Lv0 Cự Hóa, Lv12 Luân Thành, Lv28 Đại Hình | Thay bụi particle quá nhỏ | **Vòng sóng bụi-đá chữ C 3D** bật thấp sát đất từ gót chân người khổng lồ, `Ø3.2b × cao 0.7b` | Base: `#574C42` / `#857566` / `#BFB1A3` · Không emissive | Pivot tâm đáy `(0,0,0)` |

---

### 21 · Hạt Nhân (`sol_hat_nhan`) — **[Đã có: `vo_kim`, `tam_bao_core`]**

| Mã & Tên `.bbmodel` | Chiêu sử dụng | Thay thế cái cũ | Cấu trúc khối 3D & Kích thước | Bảng màu Hex (Base + Emissive) & Alpha | Pivot, Trục & Lưu ý |
|---|---|---|---|---|---|
| **`#46` `dan_hach_3d`** | Lv0 Đạn Hạch | Thay đốm nhỏ mượn từ `tam_bao_core` | **Lõi năng lượng trắng ngà 3D** bọc **2 mảnh vành lam đứt xoay ngược nhau**, `Ø0.75b` | Base: `#1D4B6E` / `#6AC8F0` · Emissive: `#F5FBFF` (lõi ngà) | Pivot tâm cầu, hướng `+Z` |
| **`#47` `quang_xa_3d`** | Lv20 Quầng Xạ | Thay vòng tròn phẳng 2D trên đất | **Đĩa sóng bung 2 tầng 3D** (lõi trắng nhô thấp ở giữa + vành lam sắc gồ mép ngoài), `Ø6.0b × cao 0.9b` | Base: `#1C4866` / `#58C2F0` · Emissive: `#EDF8FF` · Alpha `195` | Pivot tâm đáy `(0,0,0)` |

---

### 22 · Kiếm Linh (`sol_kiem_linh`) — **[Đã có: `kiem_linh_cam_tay`, `cu_kiem_giang_lam`]**

| Mã & Tên `.bbmodel` | Chiêu sử dụng | Thay thế cái cũ | Cấu trúc khối 3D & Kích thước | Bảng màu Hex (Base + Emissive) & Alpha | Pivot, Trục & Lưu ý |
|---|---|---|---|---|---|
| **`#48` `kiem_khi_luoi_3d`** | Lv5 Kiếm Khí Liên Trảm, Lv11 Lướt Chém, Lv19 Trảm Trực Tâm | Thay ribbon 2D phẳng | **Lưỡi sóng kiếm khí cong 3D cực bén** (sống thép tối vát nhọn ra mép lam-bạc sáng, 2 đầu vuốt mảnh), rộng `3.2b × dày 0.12b` | Base: `#1E2D3B` / `#5E9AB8` · Emissive: `#C4F2FF` (mép cắt) | Pivot tâm cung, hướng `+Z` |

---

## 3. CHIA 3 ĐỢT SẢN XUẤT ƯU TIÊN CHO DOT (48 = 16 + 16 + 16)

- **Đợt A (16 model — Làm trước để Chiêu Cuối & các bộ thiếu 3D lột xác ngay):**
  `#01 song_chan_dong_3d`, `#02 quyen_hoa_3d`, `#03 tuong_lua_manh`, `#04 cot_lua_bung_3d`, `#05 may_giong_thien_loi`, `#06 tia_set_zig_zag_3d`, `#07 cot_set_giang_3d`, `#08 roi_nuoc_cong_3d`, `#11 cot_xoay_trieu_dao`, `#15 vong_hao_quang_hoi_tu`, `#16 quang_tru_hoi_tu`, `#28 luoi_cat_cong_3d`, `#29 tuong_rach_doc_3d`, `#30 vom_bao_do_doan_gioi`, `#31 vong_trong_luc_fujitora`, `#32 tam_ep_trong_luc_3d`.
- **Đợt B (16 model — Nguyên tố & phòng thủ 3D):**
  `#09 xoay_nuoc_long_3d`, `#10 mang_nuoc_bao_ve`, `#12 ho_den_xoay_3d`, `#13 ban_tay_bong_keo`, `#14 tia_quang_ben_3d`, `#17 manh_bang_dao_3d`, `#18 non_han_phong_3d`, `#19 giao_bang_luc_giac`, `#20 canh_gio_chan_3d`, `#21 vong_gio_ban_cau_3d`, `#22 hat_gai_moc_3d`, `#23 giap_vo_go_u`, `#24 nhanh_gai_quat_3d`, `#25 quyen_thach_3d`, `#26 vong_bam_dat_3d`, `#27 ranh_nut_dat_3d`.
- **Đợt C (16 model — Siêu nhiên, Hóa Thú & 3 bộ V3):**
  `#33 cau_thoi_gian_dau_gio`, `#34 kim_dong_ho_tia_3d`, `#35 khe_xe_dich_chuyen_3d`, `#36 vong_ep_roi_anh_tra`, `#37 loi_no_deidara`, `#38 cum_to_dan_cheo_3d`, `#39 khien_linh_che_chu`, `#40 hao_quang_hop_linh`, `#41 dau_nanh_truy_dau`, `#42 vuot_nang_nemea`, `#43 vong_gam_nemea`, `#44 bao_long_vu_3d`, `#45 bui_chan_khong_lo`, `#46 dan_hach_3d`, `#47 quang_xa_3d`, `#48 kiem_khi_luoi_3d`.

---

## 4. QUY CÁCH ĐÓNG GÓI ZIP BÀN GIAO CHO DỄ GẮN GAME

```text
SOL-Magic-Patch-48-Asset/
├── DOC-BAN-VA.md
├── SOL-Magic-Xem-Truoc.jpg
└── assets/
    ├── song_chan_dong_3d/
    │   ├── song_chan_dong_3d.bbmodel
    │   ├── song_chan_dong_3d_atlas.png
    │   ├── song_chan_dong_3d_emissive.png
    │   └── song_chan_dong_3d_kiem_4_goc.jpg
    └── ... (đủ từng thư mục)
```

Chỉ cần giao ZIP đúng cấu trúc trên, bên code thêm đường dẫn ZIP vào `PATCH_ZIPS` trong `Eclipse/magic/pack_v2_assets.py` là tự động bake toàn bộ thành `solmodels/*.json` và đóng thẳng vào `solrpg.jar` (không cần chỉnh tay từng model).
