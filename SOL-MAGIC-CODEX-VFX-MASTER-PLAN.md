# SOL MAGIC · KẾ HOẠCH TỔNG THỂ HIỆU ỨNG VFX / SFX SIÊU CHI TIẾT (BẢN GIAO CHO CODEX)

> **Mục đích:** Tài liệu chuẩn duy nhất (Single Source of Truth cho Codex) để sửa triệt để toàn bộ hiệu ứng hình ảnh (**VFX**), âm thanh (**SFX**), chuyển động, tụ lực và tương tác môi trường của **22 bộ thức tỉnh hoạt động (107 chiêu)** trong **`solrpg.jar`** (Minecraft Java **1.21.1 / NeoForge 21.1.265**, chơi lẻ 1 mod).  
> **Trạng thái 4 bộ V3 còn lại (`sol_tu_cuc`, `sol_di_chat`, `sol_luat_an`, `sol_doi_no`):** **TẠM HOÃN / DEFERRED** (`awakeningPool: false`), không triển khai trong đợt này.

---

## 1. CHẨN ĐOÁN SAI LỆCH HIỆN TẠI & 6 LUẬT BẮT BUỘC CHO CODEX

### 1.1. Lỗi nghiêm trọng vừa gặp: Kiếm & model Blockbench bị đen sì
- **Nguyên nhân gốc:** Các file `*_emissive.png` của Dot có nền không phát sáng là **màu đen đặc (`#000000`, `alpha = 255`)**, KHÔNG phải trong suốt (`alpha = 0`). Trước đó `SolBlockModel.java` gọi `RenderType.entityTranslucentEmissive(mesh.emissive)` (blend theo `SRC_ALPHA, ONE_MINUS_SRC_ALPHA`) nên ~92% bề mặt model bị phủ một lớp đen đè kín lên Pass 1 (`*_atlas.png`).
- **Đã sửa:** `SolBlockModel.java` đã chuyển Pass 2 sang **cộng sáng `RenderType.eyes(mesh.emissive)`** (`#000000` cộng thêm `0`, giữ nguyên 100% màu thép/bạc/lam của Pass 1; chỉ vùng pixel sáng mới phát sáng `FULL_BRIGHT`).
- **Luật cho Codex:** **CẤM** đổi lại sang `entityTranslucentEmissive` hoặc `entityCutoutNoCull` cho bất kỳ file `*_emissive.png` nền đen nào.

### 1.2. 6 Luật Bắt Buộc Khi Sửa VFX / SFX
1. **CẤM vẽ đè renderer cũ lên model Blockbench mới:** Không gọi `SpellMaterials` / `Rig` tạo hình cầu sọc ngang `fire_0`, tường nước phẳng dán `prismarine`, ống sét vuông bẻ góc 90°, hay chuỗi đĩa tròn dẹt chồng lớp. Mọi chiêu đã có model trong `solmodels/*.json` **phải dùng đúng model đó**.
2. **Đúng 5 cơ chế điều khiển & không lạm dụng tụ lực:** Chỉ dùng `TAP`, `HOLD (Tụ lực)`, `HOLD (Duy trì)`, `DRAG` (giữ `C` kéo A → B rồi thả), `CHANGE` (2 pha), `ON/OFF`. **KHÔNG** ép các chiêu Lv0–Lv12 đều phải tụ lực; **CHỈ** giữ `HOLD (Tụ lực)` cho chiêu xứng đáng gồng (`Hỏa Cầu`, `Nhật Viêm`, `Thiên Lôi`, `Liên Lôi`, `Sóng Rút`, `Triều Đảo`, `Nhật Thực`, `Tách Quang`, `Xuyên Quang`, `Đêm Trắng`, `Bão Chéo`, `Ghép Cành`, `Rừng Thức`, `Địa Thành`, `Phân Tuyến`, `Lưới Rạn`, `Đoạn Giới`, `Thiên Thạch Giáng`, `Nhịp Kép`, `Tam Điểm Liên Trảm`, `Thiên La`, `Hợp Linh`, `Luân Thành`, `Phóng Đại Binh Khí`, `Quầng Xạ`, `Tâm Bạo`, `Cự Kiếm Giáng Lâm`).
3. **Quy tắc tâm khu vực & Hỏa ≠ Lava:**
   - Mọi chiêu **khu vực / lãnh địa / bão / lồng / động đất** lấy **vị trí chân caster lúc bắt đầu tung làm tâm cố định** (không đi theo người chơi, không tự gây damage lên caster). Các chiêu ngắm xa (`Hỏa Cầu`, `Thiên Thạch Giáng`, `Quầng Xạ`, `Dấu Giờ`, `Trễ Nhịp`) vẫn bám theo tâm ngắm.
   - **Hỏa (`sol_hoa`) KHÔNG dùng `magma.png` hay `lava_still.png`** (để dành riêng cho bộ Lava sau này).
4. **Không ép mọi bộ phải đổi sàn block:** Chỉ **6 bộ** được phép dùng `TempTerrainManager` (lưu snapshot & tự hoàn nguyên 100%, không đè `BlockEntity`/bedrock, không rơi đồ khi đào): **Băng, Mộc, Thạch, Bóng Tối, Thủy, Tơ Tuyến**.
5. **Chơi lẻ `solrpg.jar` & Epic Fight Optional:** Không import trực tiếp `yesman.epicfight.*` ngoài `EpicFightCompat.java` (và inner class được chắn bởi `ModList.get().isLoaded("epicfight")`).
6. **Low FX, Shader Off & Bản quyền sạch:** Tắt shader vẫn phải đọc rõ lõi/viền; bật **Low FX** giảm mật độ hạt/bụi/blur/rung màn hình (`ScreenShake` tắt hẳn) nhưng **GIỮ NGUYÊN** biên phạm vi/hitbox thật. Không sao chép code/model/texture/shader/âm thanh từ mod ngoài.

### 1.3. Chống Lỗi "Model Nhảy Hướng Lung Tung" (Luật Khóa Trục & Nội Suy Bắt Buộc)
1. **Khóa `castYaw` đúng 1 lần lúc tạo hiệu ứng:** Tính từ vector ngang `tgt - o` **chỉ khi `horizontalLength > 0.05`**, ngược lại fallback về `caster.getYRot()`. **CẤM** tính lại `atan2` mỗi frame khi điểm đầu/cuối xê dịch gây nhảy góc 180°.
2. **CẤM xoay điên cuồng hoặc random mỗi tick:** Xóa hết kiểu xoay `t * 90f`, `u * 220f`, hay `rng.nextFloat() * 360f` mỗi tick. Mọi chuyển động xoay phải dùng **`age + partialTick`** mượt và tốc độ chậm có chủ đích (`≤ 15°–35°/s` cho vật thể lớn).
3. **Khóa `pitch = 0, roll = 0` cho model đứng/bám đất:** `cot_da_bazan`, `gai_bang_cum`, `dam_lay_bong`, `re_moc_troi`, `hoa_rung_thuc`, `be_da_trong_luc`, `long_chim_to`, `cu_kiem_giang_lam`, `song_than_3_tang` phải khóa `pitch = 0, roll = 0` (trừ góc cắm cố định không đổi theo frame) và dùng `renderGrounded` / trừ `minY * scale` để đáy bám đất chuẩn xác.
4. **Cấm nhảy vòng lặp `% 1.0`:** Bỏ kiểu `(u + i * 0.08) % 1.0` trên `quang_kiem` làm kiếm dịch chuyển giật cục về đỉnh trời.
5. **Công thức hướng chuẩn 3D (Sửa lỗi model bay ngang / lệch 90°–180°):** Vì `Axis.YP.rotationDegrees(yaw)` xoay vector `(0, 0, 1)` thành `(+sin(yaw), 0, +cos(yaw))`:
   - **`yaw = Math.toDegrees(Math.atan2(fwd.x, fwd.z))`** (**KHÔNG** có dấu trừ `-fwd.x` — dấu trừ làm mọi model bay lệch/ngang!).
   - **`pitch = Math.toDegrees(Math.atan2(-fwd.y, Math.hypot(fwd.x, fwd.z)))`**.
   - Model có mũi hướng **`+Z`** (chuẩn Đợt B/C, `mui_kim_xa_to`, `hoa_cau`): truyền `(yaw, pitch, 0f)`.
   - Model có mũi dựng đứng **`+Y`** (`kiem_linh_cam_tay`, `quang_kiem`, `long_vu_roc`): truyền `(yaw, pitch + 90f, 0f)`.

### 1.4. Chuẩn Thời Lượng & Tỷ Lệ Hoành Tráng (Sửa lỗi "quá nhanh không kịp thấy" & "chiêu cuối chưa hoành tráng")
- **Tách riêng Hitbox / Damage tick (Server) và VFX Lifetime (Client):** Sát thương vẫn ra đúng nhịp combat, nhưng hiệu ứng hình ảnh ở client **bắt buộc giữ đủ lâu** để mắt người chơi thấy rõ từng pha.
- **Thời lượng VFX tối thiểu bắt buộc:**
  - Chiêu `TAP` cơ bản (Lv0–Lv12): **`18–28 tick` (`0.9s – 1.4s`)** (CẤM `< 15 tick`).
  - Chiêu trung / Chiêu 4 (Lv14–Lv22): **`36–60 tick` (`1.8s – 3.0s`)**.
  - **Chiêu Cuối / Ultimate (Lv23–Lv30):** Tổng sân khấu **`90–140 tick` (`4.5s – 7.0s`)**, bắt buộc chia đủ **3 hồi**:
    1. **Hồi 1 — Mở màn & Tụ lực (`30–50 tick` / `1.5–2.5s`):** Telegraph rõ, kết thúc bằng **`0.2s` lặng** trước đỉnh.
    2. **Hồi 2 — Bùng nổ / Giáng đòn (`25–50 tick` / `1.25–2.5s`):** Chuyển động chậm có trọng lượng, không biến mất trong chớp mắt.
    3. **Hồi 3 — Dư ảnh / Lắng đọng (`30–50 tick` / `1.5–2.5s`):** Ví dụ `cu_kiem_giang_lam` cắm sừng sững `2.0s` trên đất rồi mới tan dần thành hạt thép-lam.
- **Tỷ lệ hoành tráng bắt buộc cho Chiêu Cuối (thay các số nhỏ hiện tại):**
  - `viem_de` (**Nhật Viêm**): **`16–22 block`** *(sửa lỗi cũ đang ép nhỏ còn `5.5b`!)*.
  - `song_than_3_tang` (**Sóng Rút**): **cao `10–12 block` × 2 sóng đối xứng**, chạy uy lực trong `2.2s` + bọt biển `CLOUD`/`POOF` bốc cao `2.0s`.
  - `thien_thach_giang` (**Thiên Thạch Giáng**): **`18–24 block`**, lao từ `Y + 95` trong `2.2–3.0s` để người chơi kịp ngước nhìn thấy thiên thạch xé trời.
  - `cu_kiem_giang_lam` (**Cự Kiếm Giáng Lâm**): **`20–24 block`**, treo bóng trên trời `1.2s` → lao cắm sâu `-2.5b` xuống đất → **đứng cắm sừng sững `2.0s`** rồi mới tan thành hạt thép-lam.
  - `tam_bao_core` (**Tâm Bạo**): nén chậm `1.8s` → `0.25s` lặng → sóng bán cầu R20 nở mượt trong `1.2s` + dư ảnh `1.5s`.
  - `gai_bang_cum` (**Đêm Trắng**): cụm gai cao **`6–9 block`** mọc thành vòng tròn R15, giữ băng `8–10s`.
  - `long_chim_to` (**Thiên La**): 12 nan cao **`16–20 block`** khép chậm trong `6s`.

### 1.5. Thiết Kế Riêng Bộ Trọng Lực Theo Fujitora (One Piece)
- **Chiêu 3 · `Bước Nhẹ` (`ON/OFF` — Khối đá bay kiểu Fujitora):**
  - Bỏ 10 chấm glow phẳng ở `renderLeap`; xé **1 cụm tảng đá bay** ngay dưới chân caster: **`be_da_trong_luc`** làm bệ chính + **`4–6` tảng `manh_vo_dat` nhỏ** xoay vệ tinh siêu chậm quanh mép + **2 vòng trọng lực tím (`0x8A3FFC → 0xE2C4FF`)** phát sáng nhịp nhàng bên dưới bệ + sỏi bụi rơi nhẹ.
  - Nội suy vị trí theo `caster.getPosition(partialTick)` (`y - 0.15 + sin(t * 0.12) * 0.06`), giữ **`pitch = 0, roll = 0`**, xoay Y siêu chậm **`0.4°/tick`** để tuyệt đối không nhảy hướng.
- **Chiêu 4 · `Đảo Trọng` (`TAP` — Nhấc đá lơ lửng rồi đập sập kiểu Fujitora):**
  - Nhấc **`12–18` tảng `manh_vo_dat` thật** từ mặt đất bay chậm lên cao `3–8b`, lơ lửng xoay nhẹ **`1.2s`** giữa 2 vòng sóng tím ngang → rồi **đảo trọng lực đập sập đồng loạt** xuống sàn kèm `ImpactDebris(14)` + `shakeNear(1.5f)`.
- **Chiêu 5 · `Thiên Thạch Giáng` (`HOLD Tụ lực` — Triệu hồi thiên thạch kiểu Fujitora):**
  - **Pha 1 (`0–1.2s`):** Vòng trọng lực tím lớn dưới chân caster + **nhấc `16–24` tảng `manh_vo_dat` bay lơ lửng xoáy chậm quanh người**.
  - **Pha 2 (`1.2–3.5s`):** **`thien_thach_giang` cỡ `18–24b`** lao từ **`Y + 95`** xuống điểm ngắm với đuôi lửa/khói/mảnh thiên thạch dày đặc (tụ lực càng lâu → tốc độ bay càng nhanh, sát thương & bán kính càng lớn `R8 → R18`).
  - **Pha 3 (`3.5–6.0s`):** Nổ 3 tầng sóng chấn động + mạng `RIBBON_CRACK_DASHED` + `ImpactDebris(28)` văng parabol chậm + `shakeNear(2.8f)`.

### 1.6. Hệ Thống Nổ Tạo Hố Đất Thật & Tự Hoàn Nguyên (`TempTerrainManager.carveCrater`)
- **API chuẩn trong `TempTerrainManager.java`:**
  ```java
  public enum CraterStyle { SCORCHED, STONE, METEOR, ICE }
  public static void carveCrater(
      ServerLevel level, BlockPos center, double radius,
      int maxDepth, int restoreTicks, UUID caster, CraterStyle style
  )
  ```
- **Thuật toán hình học hố nổ hữu cơ:**
  - Duyệt mọi block `(dx, dy, dz)` trong bán cầu dẹt với `rNorm = sqrt((dx/R)^2 + (dz/R)^2)`:
    - Nếu `rNorm < 0.85`, `dy <= 0` và `-dy <= maxDepth * (1 - rNorm^2) + noise(±0.25)`: thay bằng **`Blocks.AIR`** (tạo lòng hố lõm thật có thể bước xuống).
    - Nếu `0.85 <= rNorm <= 1.15` trên lớp mặt: đổi viền thành block rạn/sém theo `CraterStyle`:
      - `SCORCHED`: `coarse_dirt` / `basalt`
      - `STONE`: `cobblestone` / `deepslate`
      - `METEOR`: `blackstone` / `basalt`
      - `ICE`: `packed_ice` / `blue_ice`
    - **Ngoại lệ `Tâm Bạo` (`sol_hat_nhan`):** Chỉ khoét **hố vòng khuyên (`rNorm` từ `0.35..0.95`)**, giữ nguyên sàn bán kính **`2.5b` dưới chân caster** để không tự rơi hố.
- **Quy tắc an toàn tuyệt đối (kế thừa `TempTerrainManager`):**
  - **CẤM** đụng `BlockEntity` (rương, lò, biển hiệu, máy), `bedrock`, cổng Nether/End, chất lỏng sâu, block hardness `< 0` hoặc `> 50` (obsidian), vùng protected.
  - Block tạm **không rơi item** khi người chơi đào (chống farm vô hạn).
  - **Hoàn nguyên mượt từ ngoài vào trong:** Hết `restoreTicks` (`6–12s`), khôi phục dần từng vòng từ **viền ngoài về tâm** trong **`20–30 tick`** kèm bụi `BlockParticleOption` bay ngược về vị trí cũ + tiếng đá khớp trầm. Tự hoàn nguyên ngay 100% khi chunk unload hoặc server shutdown/restart.

| Bộ & Chiêu tạo hố thật | Bán kính (`R`) | Độ sâu | Thời gian giữ trước khi liền lại | `CraterStyle` |
|---|---|---|---|---|
| **Hỏa · Lv17 Hỏa Cầu (Mốc II–III)** | `R2.5–3.5` | `2` | `7s` (`140t`) | `SCORCHED` |
| **Hỏa · Lv24 Nhật Viêm** | `R6.5–8.0` | `3–4` | `10s` (`200t`) | `SCORCHED` |
| **Lôi · Lv27 Thiên Lôi** *(mỗi 3 tia lớn)* | `R1.5` | `1` | `6s` (`120t`) | `SCORCHED` |
| **Thạch · Lv16 Dội Chấn / Lv24 Địa Thành** | Rãnh tia xuyên tâm | `1` | `8s` (`160t`) | `STONE` |
| **Trọng Lực · Lv28 Thiên Thạch Giáng** | **`R7.5–10.0`** | **`4`** | **`12s` (`240t`)** | `METEOR` |
| **Phân Thân · Lv0 Kích Nổ** | `R2.5–3.5` | `2` | `7s` (`140t`) | `SCORCHED` |
| **Phân Thân · Lv25 Cự Ảnh Nổ (Deidara)** | **`R6.5–8.0`** | **`3–4`** | **`10s` (`200t`)** | `SCORCHED` |
| **Cự Thể · Lv20 Phóng Đại (Búa) / Nemea · Lv16** | `R2.5–3.0` | `1–2` | `6s` (`120t`) | `STONE` |
| **Hạt Nhân · Lv29 Tâm Bạo** *(vòng khuyên)* | `R6–8` *(giữ sàn `2.5b`)* | `2` | `10s` (`200t`) | `STONE` |
| **Kiếm Linh · Lv30 Cự Kiếm Giáng Lâm** | `R4.5–5.5` | `3` | `10s` (`200t`) | `STONE` |

### 1.7. Ma Trận Điểm Xuất Phát, Độ Cao, Góc Độ Bay & Chuyển Động (7 Nhóm Chuẩn)
> Mọi chuyển động xoay/bay bắt buộc dùng **`age + partialTick`** mượt và tính hướng từ **vector vận tốc tức thời `v = pos(t+dt) - pos(t)`**:  
> `yaw = atan2(v.x, v.z)`, `pitch = atan2(-v.y, hypot(v.x, v.z))` (`0°` nếu mũi model `+Z`, `+90°` nếu mũi model `+Y`).

| Nhóm chuyển động | Điểm xuất phát & Độ cao | Quỹ đạo, Góc độ & Clip animation (`.spawn` / `.loop` / `.impact`) | Model áp dụng |
|---|---|---|---|
| **1. Đạn phóng thẳng tay/vai → tâm ngắm** | `eyePos + fwd * 1.2 + right * 0.35 - (0, 0.20, 0)` *(tránh che camera góc 1)* | Bay thẳng tới `tgt`, mũi luôn xoay trùng **vector vận tốc `v`**. Chạy `.spawn` lúc rời tay → `.loop` khi bay → `.impact` khi chạm. | `hoa_cau` (Lv0), `tia_set_zig_zag_3d`, `roi_nuoc_cong_3d`, `tia_quang_ben_3d`, `quang_kiem` (Lv9), `manh_bang_dao_3d`, `luoi_gio_cong`, `hat_gai_moc_3d`, `kim_dong_ho_tia_3d`, `mui_kim_xa_to`, `long_vu_roc`, `dan_hach_3d` |
| **2. Cầu/Khối tụ CAO trên đầu caster → lao xuống con trỏ `tgt`** | **`Hỏa Cầu`:** `casterPos + (0, 3.2 → 4.8, 0)` (cỡ **`1.8b → 4.5b`**). **`Nhật Viêm`:** `casterPos + (0, 14 → 18, 0)` (cỡ **`8b → 20b`**). *(CẤM tụ sát ngực/mặt hoặc cỡ quá nhỏ!)* | Khi giữ `C`: nâng cao dần & phình lớn trên đầu người chơi (`.spawn` → `.loop`). **Khi thả `C`, CHÍNH quả cầu đang tụ trên cao đó lao chéo xuống đúng vị trí con trỏ `tgt`** theo góc tiếp tuyến `v` → chạm đất chạy `.impact` + **khoét hố thật (`carveCrater`)** + `song_chan_dong_3d`. | `hoa_cau` (Lv17 Hỏa Cầu), `viem_de` / `viem_de_animate` (Lv24 Nhật Viêm) |
| **3. Giáng từ Bầu Trời xuống tâm ngắm `tgt` (giới hạn tầm)** | `thien_thach_giang`: `tgt + (-20, +95, -15)` · `cu_kiem_giang_lam`: `tgt + (0, +32, 0)` *(≤`22b`)* · `cot_set_giang_3d`: `Y+16` · `quang_tru_hoi_tu`: từ `vong_hao_quang_hoi_tu` ở `Y+20` · `giao_bang_luc_giac`: treo vương miện 6 mũi ở `Y+7` | Lao chéo hoặc thẳng đứng xuống đúng `tgt`, mũi hướng về điểm cắm. `cu_kiem_giang_lam` cắm sâu `-2.5b`, **đứng sừng sững `2.0s`** rồi mới tan. `quang_kiem` (Lv17 Màn Quang): 12–18 kiếm lao chéo `55°–70°` từ trên không quanh caster xuống vùng `tgt`. | `thien_thach_giang`, `cu_kiem_giang_lam`, `cot_set_giang_3d`, `quang_kiem` (Lv17), `quang_tru_hoi_tu`, `giao_bang_luc_giac` |
| **4. Mọc trồi thẳng đứng từ Mặt Đất** | `groundY - 0.8 * H` → `groundY` (khóa `pitch = 0, roll = 0`, `renderGrounded`) | `.spawn` trồi lên mạnh `0.3–0.5s` → `.loop` sống động → `.impact` rút/vỡ tan. | `cot_xoay_trieu_dao`, `cot_lua_bung_3d`, `gai_bong_toi`, `ban_tay_bong_keo`, `gai_bang_cum`, `khoi_bang_giam`, `re_moc_troi`, `hoa_rung_thuc`, `cot_da_bazan`, `dau_neo_dich_chuyen`, `khe_xe_dich_chuyen_3d`, `long_chim_to` (12 nan × `30°`) |
| **5. Bám Sàn phẳng ngang** | `y = groundY + 0.05` (khóa `pitch = 0, roll = 0`, xoay `+Y` chậm `≤20°/s`) | `.spawn` bung mở → `.loop` xoay chậm đều → `.impact` khép/tan. `vong_ep_roi_anh_tra` lật `180°` ở pha ép rơi. | `xoay_nuoc_long_3d`, `dam_lay_bong`, `ho_den_xoay_3d`, `vong_bam_dat_3d`, `ranh_nut_dat_3d` (tia xuyên tâm), `vong_trong_luc_fujitora`, `song_chan_dong_3d`, `vong_ep_roi_anh_tra`, `vong_gam_nemea`, `bui_chan_khong_lo`, `quang_xa_3d` |
| **6. Bám Thân / Tay / Dưới Chân / Sau Vai Caster** | Theo `caster.getPosition(partialTick)` *(vỏ chữ U bám `-le.yBodyRot`, ẩn góc 1)* | **Dưới chân:** `be_da_trong_luc` (`y - 0.15 + sin(t*0.12)*0.06`, xoay Y `0.4°/tick`). **Vỏ chữ U:** `Y=0.45..1.30b`, khe trước `±40°`. **Tay:** hướng `lookAngle`. **Sau vai:** `ho_linh_stand` (`2.05b` vai / `2.45b` chốt, clip `idle`/`attack`/`guard`). | `vo_kim`, `mang_nuoc_bao_ve`, `giap_vo_go_u`, `quyen_hoa_3d`, `quyen_thach_3d`, `non_han_phong_3d`, `nhanh_gai_quat_3d`, `vong_gio_ban_cau_3d`, `khien_linh_che_chu`, `cu_kiem_quat`, `cu_thuong_dam`, `cu_bua_dap`, `be_da_trong_luc`, `canh_gio_chan_3d`, `hao_quang_hop_linh`, `ho_linh_stand` |
| **7. Vết Cắt 2D Siêu Mỏng (`slashes/*.png`)** | Trước ngực / mục tiêu / đúng đoạn `A → B` (`DRAG`) | Quad 2D siêu mỏng (`RenderType.eyes` cho `_emissive.png`), nghiêng chéo `±25°..55°`. `Kiếm Khí Liên Trảm` 3 góc `-25° / +25° / 0°`; `Vuốt Fenrir / Nemea` chéo `±35°`. | `slash_cut_white`, `slash_cut_red`, `slash_sword_cyan`, `slash_wind_jade`, `slash_claw_ice`, `slash_claw_gold` |

---

## 2. TOÀN BỘ DANH MỤC ASSET SIÊU CHI TIẾT (ĐÃ CÓ + CẦN BỔ SUNG)

### 2.1. 36 Model Blockbench ĐÃ CÓ (`Eclipse/resources/assets/solrpg/solmodels/*.json`)
Mỗi model có cặp `<tên>_atlas.png` + `<tên>_emissive.png` (Pass 2 **bắt buộc dùng `RenderType.eyes`** vì nền emissive đen đặc `#000000`).

| # | Tên model | Bộ & Chiêu sử dụng | Kích thước chuẩn | Pivot & Trục khóa | `translucent` & Ghi chú bắt buộc |
|---|---|---|---|---|---|
| 1 | `hoa_cau` | Hỏa · Lv0, Lv10, Lv17 | `0.45b` / `0.8→3.2b` | Tâm cầu | `false`, xoay chậm `≤25°/s` |
| 2 | `viem_de` | Hỏa · Lv24 Nhật Viêm | **`16–22b`** | Tâm cầu | `false`, cấm ép nhỏ còn `5.5b` |
| 3 | `viem_de_animate` | Hỏa · Lv24 (bản động) | **`16–22b`** | Tâm cầu | `false`, thay thế/nối frame cho `viem_de` |
| 4 | `ho_linh_stand` | Hộ Linh · Lv0, Lv5, Lv10, Lv27 | **`2.05b` (vai) / `2.45b` (chốt)** | Chân | `false`, lệch sau vai chủ nhân |
| 5 | `kiem_linh_cam_tay` | Kiếm Linh · Lv0, Item cầm tay | `~2.0b` | Chuôi tay | `false`, đồng bộ **Epic Fight `tachi`** + trail `[115,220,255]` |
| 6 | `cu_kiem_giang_lam` | Kiếm Linh · Lv30 | **`20–24b`** | Mũi/thân cắm | `false`, cắm sâu `-2.5b`, đứng **`2.0s`** rồi mới tan |
| 7 | `song_than_3_tang` | Thủy · Lv23 Sóng Rút | **cao `10–12b` × 2 sóng** | Đáy sóng | `true`, đặt đối xứng hướng vào tâm, `pitch=0, roll=0` |
| 8 | `thien_thach_giang` | Trọng Lực · Lv28 | **`18–24b`** | Tâm đá | `false`, lao từ `Y+95` |
| 9 | `gai_bang_cum` | Băng · Lv0 (nhỏ), Lv27 (lớn) | **`6–9b`** (ulti) | Đáy cụm | `false`, `pitch=0, roll=0`, `renderGrounded` |
| 10 | `khoi_bang_giam` | Băng · Lv18, Lv27 | `~2.2–2.6b` | Đáy | **`true`, `alpha=0.96f`** (vách alpha `42/52/64` trong PNG) |
| 11 | `vong_thoi_gian_julius` | Khe Giờ · Lv0, Lv6, Lv21, Lv30 | `R2.5→5.5` / đại vòng | Tâm vòng | `true`, xoay chậm trục Z/Y |
| 12 | `vo_kim` | Hạt Nhân · Lv6 Vỏ Kìm | `1.0×` (`Y=0.45..1.30b`) | Chân caster | **`true`, bám `-le.yBodyRot`, khe mở `±40°` trước `+Z`, ẩn ở góc 1** |
| 13 | `tam_bao_core` | Hạt Nhân · Lv0, Lv20, Lv29 | `0.35b` / sóng R20 | Tâm | `true`, nén chậm `1.8s` → lặng `0.25s` → bung |
| 14 | `lang_kinh_quang` | Ánh Sáng · Lv4, Lv25 | `0.4→1.4b` / lớn | Tâm | `true`, xoay chậm trên tay / trên trời |
| 15 | `quang_kiem` | Ánh Sáng · Lv9, Lv17 | `2.2→5.0b` (Lv9) | Chuôi | `true`, **cấm dùng `% 1.0`** gây giật vòng lặp |
| 16 | `luoi_gio_cong` | Gió · Lv0, Lv4, Lv23 | `1.2–3.0b` | Tâm cung | `true`, quay quanh trục tiến |
| 17 | `mat_xoay_vong` | Gió · Lv15, Lv23 / Roc · Lv8 | `R4→R14` | Tâm đáy | `true`, `pitch=0, roll=0`, tâm cố định |
| 18 | `re_moc_troi` | Mộc · Lv5, Lv26 | `2.5–5.0b` | Đáy rễ | `false`, `pitch=0, roll=0`, `renderGrounded` |
| 19 | `hoa_rung_thuc` | Mộc · Lv26 | `3.5–5.5b` | Đáy | `false`, `pitch=0, roll=0`, trung tâm thảm cỏ |
| 20 | `cot_da_bazan` | Thạch · Lv5, Lv24 | `4–8b` | Đáy cột | `false`, `pitch=0, roll=0`, `renderGrounded` |
| 21 | `manh_vo_dat` | Debris chung + Trọng Lực (Fujitora) | 4 cỡ (`0.2–1.2b`) | Tâm mảnh | `false`, dùng cho `ImpactDebris` & đá bay |
| 22 | `dam_lay_bong` | Bóng Tối · Lv0, Lv6, Lv13, Lv29 | `R2.5→R15` | Tâm sàn | `true`, `pitch=0, roll=0`, bám sát `y+0.05` |
| 23 | `gai_bong_toi` | Bóng Tối · Lv21, Lv29 | `2.5–5.5b` | Đáy gai | `false`, `pitch=0, roll=0`, `renderGrounded` |
| 24 | `be_da_trong_luc` | Trọng Lực · Lv11 Bước Nhẹ | `~2.0×0.4b` | Đáy bệ | `false`, `pitch=0, roll=0`, xoay Y `0.4°/tick` |
| 25 | `dau_neo_dich_chuyen` | Dịch Chuyển · Lv0, Lv5, Lv29 | `1.0–1.5b` | Đáy | `false`, xoay Y chậm tại neo |
| 26 | `long_chim_to` | Tơ Tuyến · Lv28 Thiên La | **cao `16–20b` × 12 nan** | Tâm sàn | `false`, lặp **12 bản × `30°`** quanh `+Y` |
| 27 | `mui_kim_xa_to` | Tơ Tuyến · Lv0, Lv7 | `1.0–1.3b` | Mắt kim | `false`, trục phóng **`+Z`**, tách riêng Xạ Tơ |
| 28 | `fenrir` | Fenrir · Lv25 Lang Hóa | `~1.0×` | Chân | `false`, `BeastModel` |
| 29 | `nemea` | Nemea · Lv27 Sư Hóa | `~1.0×` | Chân | `false`, `BeastModel` |
| 30 | `roc` | Roc · Lv30 Ưng Hóa | `~1.0×` | Thân | `false`, `BeastModel`, vỗ cánh bay thật |
| 31 | `vuot_bang_fenrir` | Fenrir · Lv6, Lv14 | `1.3–1.8b` | Tâm vệt | `true`, 3 vệt vuốt cong 3D |
| 32 | `long_vu_roc` | Roc · Lv0, Lv30 | `0.8–1.2b` | Tâm | `false`, phóng xoay trục dọc |
| 33 | `cu_kiem_quat` | Cự Thể · Lv20 (Kiếm) | `~8b` | Chuôi | `false`, quét 1 nhịp rồi hồi cỡ |
| 34 | `cu_thuong_dam` | Cự Thể · Lv20 (Thương) | `~8b` | Cán | `false`, đâm hành lang hẹp |
| 35 | `cu_bua_dap` | Cự Thể · Lv20 (Búa/Rìu) | `~6–8b` | Cán | `false`, đập dập đất tạo hố `R2.5–3` |
| 36 | `phan_than_du_than` | Phân Thân / Khe Giờ Lv13 | `~1.8b` / **`3.5–4b`** (ulti) | Chân | `true`/`false`, fallback cho `SolCloneEntity` |

### 2.2. ĐÃ ĐỦ 100% TRỌN BỘ ASSET 22 HỆ (Đợt A + Đợt B + Đợt C + 42 Hạt + 6 Vết Cắt 2D)
| Gói ZIP | Đường dẫn tuyệt đối trong `.user_uploaded/` | Nội dung đã nghiệm thu |
|---|---|---|
| **Gốc (35 model)** | `media_1797789163975_95593c5b.zip` | 35 `.bbmodel` gốc + 4 ribbon cơ bản *(đã bake)* |
| **Bản vá 3 model + Kim** | `media_1797790379648_85135865.zip` | `vo_kim` (chữ U), `khoi_bang_giam` (RGBA alpha), `long_chim_to` (12 nan), `mui_kim_xa_to` *(đã bake)* |
| **7 Cánh trang trí** | `media_1797820166896_79413651.zip` | `dieu_c1..c3`, `ac_quy_c2..c3`, `long_c2..c3` *(đã gắn vào `RaceAssets.java`)* |
| **Đợt A + 42 Hạt** | `media_1797819982373_197626a1.zip` | **15 model cũ nâng cấp + 16 model mới Đợt A** (mỗi file 3 clip `spawn`/`loop`/`impact`; `ho_linh_stand`: `idle`/`attack`/`guard`) + **42 texture hạt** (`particles/*.png`, 8 strip × 4 frame) |
| **Đợt B + 6 Vết Cắt 2D** | `media_1797820613170_2ae98526.zip` | **16 model mới Đợt B** (48 clip) + **6 cặp texture vết cắt 2D siêu mỏng** (`slashes/slash_cut_white`, `slash_cut_red`, `slash_sword_cyan`, `slash_wind_jade`, `slash_claw_ice`, `slash_claw_gold` + `*_emissive.png` nền đen `#000000`) |
| **Đợt C (Chốt cuối)** | `media_1797821103012_346e4513.zip` | **14 model cuối Đợt C** (42 clip) — chốt đủ trọn bộ 22 hệ *(bỏ `vuot_nang_nemea` và `kiem_khi_luoi_3d` vì dùng `slash_claw_gold` & `slash_sword_cyan` ở Đợt B)* |
| **Beast Animations (3 thú)** | `media_1797822905499_474796b0.zip` | **19 clip chiến đấu & di chuyển** trực tiếp trong `fenrir` (7 clip), `nemea` (6 clip), `roc` (6 clip), giữ nguyên 100% khối/UV/PNG gốc |
| **Cự Nhân (4 model mới)** | `media_1797823168251_59615e70.zip` | **4 model 3D + 12 clip** (`xung_phong_thiet_giap`, `song_ba_quoc_3d`, `xa_hoi_dot_dai_hinh`, `cu_dam_dia_chan`) — chốt 100% toàn bộ gói asset 22 hệ |

> **Hướng dẫn kỹ thuật cho Codex khi nâng cấp pipeline:**
> 1. **Nâng cấp `Eclipse/magic/pack_v2_assets.py`:** Thêm 3 ZIP Đợt A/B/C vào `PATCH_ZIPS` theo đúng thứ tự `A → B → C`; đọc thêm `groups/outliner` + `animations` trong `.bbmodel` để bake xương & keyframe clip (`spawn`/`loop`/`impact`), đồng thời copy `particles/*.png` → `textures/solmagic/particles/` và `slashes/*.png` → `textures/solmagic/slashes/`.
> 2. **Riêng mọi vết cắt (Slashes):** Render bằng **6 cặp texture 2D siêu mỏng** (`slashes/*.png` + `*_emissive.png` qua `RenderType.eyes`), KHÔNG ép khối 3D dày.

### 2.3. 8 Texture Ribbon & Decal (`Eclipse/resources/assets/solrpg/textures/solmagic/ribbons/`)
| Trạng thái | Tên file | Kích thước | Màu & Quy tắc Alpha | Dùng cho |
|---|---|---|---|---|
| **Đã có** | `slash_white_core.png` | Strip ngang | Lõi đen, viền trắng sắc, alpha fade 2 đầu | Cắt KG, Kiếm Linh, Gió |
| **Đã có** | `slash_red_core.png` | Strip ngang | Lõi đen, viền đỏ bén, alpha fade 2 đầu | Đoạn Giới, Lưới Rạn, Nemea |
| **Đã có** | `lightning_core.png` | Strip ngang | Lõi trắng cực mảnh `0.04–0.08b`, viền lam | Lôi (mọi chiêu), Roc |
| **Đã có** | `crack_dashed.png` | Strip ngang | Vết nứt **nét đứt** bám sàn | Thạch, Trọng Lực, Cự Kiếm |
| **Cần thêm** | `water_wave_ribbon.png` | `256×64` | Lam đậm → ngọc → bọt trắng, alpha mềm | Roi Triều, Hồi Lưu, Màng Nước, Triều Đảo |
| **Cần thêm** | `gravity_ring_purple.png` | `256×256` | Tím `0x8A3FFC → 0xE2C4FF` nhiều vòng khấc | Fujitora (Bước Nhẹ, Đảo Trọng, Thiên Thạch) |
| **Cần thêm** | `shockwave_ring.png` | `256×256` | Vòng áp suất trắng-ngà mỏng, viền ngoài sắc | Tâm Bạo, Nhật Viêm, Thiên Thạch, Cự Ảnh Nổ |
| **Cần thêm** | `fire_flame_ribbon.png` | `256×64` | Trắng-vàng → cam → đỏ, đuôi tàn mảnh | Hỏa Bộ, Hỏa Quyền, đuôi Nhật Viêm |

### 2.4. Danh Mục SFX Nguyên Bản (`Eclipse/resources/assets/solrpg/sounds/magic/`)
- **Khung 3 nhịp sẵn có:** `rise_*` (tụ lực, nâng pitch `0.70→1.60`), `release_*` (phát động), `impact_*` (va chạm), `tail_*` (dư âm).
- **9 SFX đặc trưng cần bổ sung (`.ogg` mono, giảm âm theo khoảng cách):**
  1. `crater_blast.ogg` — Âm nổ trầm xé đất (khi gọi `carveCrater`)
  2. `crater_restore.ogg` — Âm đá khớp liền lại nhẹ nhàng (khi hoàn nguyên hố)
  3. `gravity_hum_fujitora.ogg` — Âm ù trọng lực tần số thấp (Bước Nhẹ / Đảo Trọng)
  4. `meteor_whistle.ogg` — Tiếng thiên thạch rít từ siêu xa lao xuống
  5. `giant_sword_plunge.ogg` — Tiếng kiếm khổng lồ cắm sâu xuống đá + ngân thép
  6. `tsunami_roar.ogg` — Tiếng biển gầm đôi đổ ập
  7. `thunder_barrage.ogg` — Loạt sấm rền liên hồi từ tầng mây
  8. `ice_shatter_domain.ogg` — Tiếng kết tinh lan tròn rồi vỡ băng đồng loạt
  9. `silence_drop.ogg` — Âm hút tắt tiếng `0.2s` tạo khoảng lặng trước khi bung Ultimate

### 2.5. Công cụ dựng sẵn trong `Eclipse/magic/`
- `SolBlockModel.java` — Dual-pass renderer (Pass 1 albedo + Pass 2 additive `RenderType.eyes` FULL_BRIGHT).
- `SolVfxEngine.java` — `SteeredMote`, `ImpactDebris`, `drawRibbon`, `spawnElementBurst`, `shakeNear`.
- `MicroPixelFx.java` — Hạt vuông siêu mịn `0.03–0.12b`, gom 1 draw call, trần `1.200` hạt, cull `48m`, Low FX giảm `65%`.
- `TempTerrainManager.java` — Đổi block tạm & **hố nổ `carveCrater`**, snapshot tự hoàn nguyên 100%.
- `ChargeSystem.java` & `ChargeFx.java` — Đồng bộ `chargeTicks / maxChargeTicks / tier (0..3)`.
- `SolCloneEntity.java` & `SolSpiritEntity.java` & `BeastModel.java` — Thực thể thật có AI.

---

## 3. KIẾN TRÚC VFX 4 LỚP & SFX 3 NHỊP CHUẨN

Mọi chiêu (đặc biệt chiêu 4 và chiêu cuối) phải tách đúng **4 lớp thị giác** + **3 nhịp âm thanh**:

| Lớp | Vai trò | Triển khai chuẩn trong `solrpg` |
|---|---|---|
| **Lớp 0 · Báo chiêu / Tụ lực** | Đọc trước vùng ảnh hưởng & độ gồng | Vòng chỉ báo mảnh sát sàn + **hình khối tụ lực 3D riêng biệt** (`ChargeFx`) lớn dần theo công thức `shapeScale = 0.35 + 2.25 * (1 - (1 - progress)^2.1)` + `SteeredMote` hút về tâm. |
| **Lớp 1 · Hình khối chính** | Nhận diện ngay bộ năng lực cả khi tắt shader | Model `SolBlockModel` (base + additive emissive) / dải ribbon `SolVfxEngine.drawRibbon` / thực thể sống (`SolCloneEntity`, `SolSpiritEntity`, `BeastModel`). |
| **Lớp 2 · Hạt phụ & Môi trường** | Độ dày, bọt sóng, sương, tro, đất đá | Combo **particle Minecraft** (`CLOUD`/`POOF` bọt sóng & sương, `FLAME`, `CAMPFIRE_COSY_SMOKE`, `ELECTRIC_SPARK`, `SNOWFLAKE`, `SQUID_INK`, `CRIT`, `END_ROD`) + **`MicroPixelFx` `0.04–0.12b`** + **`TempTerrainManager`** (chỉ 6 bộ cho phép). |
| **Lớp 3 · Va chạm & Dư ảnh** | Cảm giác "nặng tay" khi chạm đất/trúng địch | **`ImpactDebris`** (mảnh `manh_vo_dat` bật lên + xoay + rơi nảy) + **`shakeNear`** (tắt ở Low FX) + vết nứt `crack_dashed` / dư ảnh mờ dần 0.4–1.0s. |

**SFX 3 nhịp bắt buộc (người ngoài vùng không nghe full volume):**
1. **Nhịp 1 — Âm báo / Tụ lực:** `sfxPitch = 0.70 + 0.90 * progress` tăng dần cao độ khi giữ `C`.
2. **Nhịp 2 — Đỉnh / Va chạm:** Một khoảnh khắc lặng `0.15–0.25s` trước đại chiêu → âm nổ/xé/đóng băng giòn, rõ trọng lượng.
3. **Nhịp 3 — Đuôi / Dư âm:** Tàn lửa rơi, bọt sóng lặng, dư âm thép/chuông nhỏ dần.

---

## 4. ĐẶC TẢ SIÊU CHI TIẾT TOÀN BỘ 22 BỘ HOẠT ĐỘNG (107 CHIÊU)

> **Quy tắc tâm điểm Mastery `0→50`:** Mọi chiêu đều hưởng `+0% → +45%` sát thương, `+0% → +50%` kích thước/tầm/bán kính, `+0% → +40%` thời gian hiệu lực theo Mastery (KHÔNG khóa mở chiêu).

### 01 · Hỏa (`sol_hoa`) — Nội tại: **Da Tro** *(CHỈ lửa thuần, CẤM `magma`/`lava`)*
| Chiêu | Điều khiển | Tụ lực / Telegraph | Model 3D / Ribbon / Entity | Particle + MicroPixel + Môi trường | Va chạm / Debris / Shake | SFX 3 nhịp |
|---|---|---|---|---|---|---|
| **Lv0 Hỏa Đạn** | `TAP` | Ra ngay. | `hoa_cau` cỡ nhỏ (`0.45b`) bay cong nhẹ theo ngắm, xoay trục dọc. | `FLAME` + `SMALL_FLAME` đuôi + tàn hồng `MicroPixelFx` (`0.05–0.09b`). | Nổ R2, bật `FLAME` + khói mỏng `SMOKE`, không shake. | Xẹt lửa → Bụp cháy → Xì khói. |
| **Lv5 Hỏa Quyền** | `TAP` | Khóa găng lửa nhanh quanh nắm đấm (`0.15s`). | 2 vòng `hoa_cau` dẹt ép dọc cánh tay + nón xung lửa `0.6–3.5b` đẩy lùi `5m`. | `FLAME` dày + `CAMPFIRE_COSY_SMOKE` + tia than xoắn. | `shakeNear(0.5f)` khi trúng. | Hú gió nóng → Nện trầm nổ → Rào rạt than. |
| **Lv10 Hỏa Bộ** | `TAP` | Ra ngay. | Lướt `7m` để lại dải tường lửa mảnh 3D cao `1.2b` (3s) bằng chuỗi `hoa_cau` thấp mờ dần. | `FLAME` dọc dấu chân + `LARGE_SMOKE` loãng. | Không debris đất. | Phực cháy → Rít gió → Lửa liếm nền. |
| **Lv17 Hỏa Cầu** | `HOLD (Tụ lực)` | Giữ `0.4–1.8s`: **`hoa_cau` nâng cao dần trên đầu caster (`Y + 3.2 → 4.8b`) & phình lớn `1.8b → 4.5b`** (KHÔNG tụ sát ngực/nhỏ), kèm 2 vòng nhiệt + `SteeredMote` hút lên. | **Thả `C`:** **CHÍNH quả cầu trên cao đó** lao chéo theo đường cung xuống **đúng vị trí con trỏ ngắm `tgt`** (mũi nghiêng theo vận tốc `v`) rồi nổ (Mốc I R3.5 / II R5 / III R6.8). | `FLAME` + `CAMPFIRE_COSY_SMOKE` + tàn hồng xoắn ốc `MicroPixelFx`. | `ImpactDebris(8..14)` + **`R2.5–3.5` sâu `2` (`7s`)** + `shakeNear(1.2f)`. | Ù nhiệt sâu dần → Nổ ầm → Rơi tàn hồng. |
| **Lv24 Nhật Viêm** | `HOLD (Tụ lực)` | **Sân khấu bầu trời `2.8s` (tụ CAO `Y + 14 → 18b` trên đầu caster):** **`viem_de` nở `8b → 20b`** (hoặc `viem_de_animate`), `SteeredMote` cam-vàng hút dồn lên. | **Thả `C`:** **CHÍNH khối `viem_de` đó lao chéo xuống điểm con trỏ `tgt`** → nổ **2 tầng `song_chan_dong_3d` + 8 `cot_lua_bung_3d`** vút lên. | `FLAME` + `DUST_PLUME` + `LAVA` (tia rơi) + bốc hơi nước trên mặt. | `ImpactDebris(20)` + **`R6.5–8` sâu `3–4` (`10s`)** + `shakeNear(2.4f)`. | Chuông nhiệt trầm → Đại bùng → Rừng tro rơi. |

### 02 · Lôi (`sol_loi`) — Nội tại: **Tiếp Địa**
| Chiêu | Điều khiển | Tụ lực / Telegraph | Model 3D / Ribbon / Entity | Particle + MicroPixel + Môi trường | Va chạm / Debris / Shake | SFX 3 nhịp |
|---|---|---|---|---|---|---|
| **Lv0 Điện Châm** | `TAP` | Ra ngay. | **`RIBBON_LIGHTNING`** (`0.05–0.08b`) zig-zag 3D 3 nhánh phụ (CẤM ống vuông 90°). | `ELECTRIC_SPARK` tại đầu/cuối + tĩnh điện `MicroPixelFx` `3–5 tick`. | Chớp nhẹ 1 frame, không shake. | Tách điện → Bụp sét → Rè tĩnh điện. |
| **Lv4 Lôi Giáng** | `TAP` | Vòng dấu ngắm mảnh `0.25s`. | Cột `RIBBON_LIGHTNING` thẳng trời→đất + 4 nhánh rẽ ngang. | `ELECTRIC_SPARK` + `CLOUD` mỏng sát chân + khói xém. | `ImpactDebris(6)` + `shakeNear(0.9f)`. | Rè điện → Sấm gầm → Ù tai ngắn. |
| **Lv11 Thiểm Bộ** | `TAP` | Ra ngay. | Lướt chớp `8m` để lại vệt **`RIBBON_LIGHTNING`** tồn tại `0.6s`. | `ELECTRIC_SPARK` văng ngược chiều lướt. | Không debris. | Vút chớp → Tách → Rè tan. |
| **Lv19 Liên Lôi** | `HOLD (Tụ lực)` | Giữ `0.4–1.6s`: **roi sét `RIBBON_LIGHTNING`** nhảy lách tách giữa 2 bàn tay mở rộng dần. | Nối chuỗi tia sét thật giữa `3 / 5 / 7` mob trong `10m` (tối đa 2 lần nhảy/mob). | `ELECTRIC_SPARK` liên tục dọc cung sét + `MicroPixelFx` lam-trắng. | `shakeNear(0.8f)` ở cú nhảy cuối. | Tích điện → Tách-tách liên thanh → Tắt lụi. |
| **Lv27 Thiên Lôi** | `HOLD (Tụ lực)` | **Sân khấu bầu trời `2.6s` (tâm tại caster, không trải sàn):** tầng mây giông tối R16 trên cao (`Y+14`), chớp nhá bên trong mây. | **5s mưa sét:** `14–22` tia `RIBBON_LIGHTNING` đa nhánh giáng ngẫu nhiên/ưu tiên mob trong R16. | `ELECTRIC_SPARK` + `CLOUD` tối + dẫn điện ×2 tầm nếu mob ướt/trời mưa. | `ImpactDebris(6)` mỗi 2 tia + `shakeNear(1.6f)`. | Gầm mây xa → Sấm rền liên hồi → Mưa tĩnh điện. |

### 03 · Thủy (`sol_thuy`) — Nội tại: **Thuận Dòng**
| Chiêu | Điều khiển | Tụ lực / Telegraph | Model 3D / Ribbon / Entity | Particle + MicroPixel + Môi trường | Va chạm / Debris / Shake | SFX 3 nhịp |
|---|---|---|---|---|---|---|
| **Lv0 Roi Triều** | `TAP` | Ra ngay. | Ribbon nước cong 3D (xanh lam→ngọc→bọt trắng) uốn sóng; **không dùng mũi tên thẳng**. | `SPLASH` + **`CLOUD`/`POOF` bọt sóng** + `MicroPixelFx` 3 sắc độ (`0.05–0.11b`). | Đẩy lệch mục tiêu, không shake. | Xối nước → Quất bộp → Giọt rơi. |
| **Lv4 Hồi Lưu** | `TAP` | Ra ngay. | Vòng xoáy phẳng 3D nhiều dải `drawRibbon` tại điểm ngắm (R4→R6). | `SPLASH` + `BUBBLE_POP` xoáy vào tâm. | Kéo gom nhẹ, không debris. | Ục nước xoay → Hút xoáy → Sóng lặng. |
| **Lv9 Màng Nước** | `ON/OFF` | Bật/tắt (`10s`). | Dải ribbon nước mảnh xoay quanh thân (thấp hơn mắt, ẩn bớt ở góc 1). | `SPLASH` + `DRIPPING_WATER` nhẹ, **dập lửa tức thì**. | Giảm 35% sát thương đạn. | Nước dâng → Óng ánh → Vỡ bọt. |
| **Lv16 Triều Đảo** | `HOLD (Tụ lực)` | Giữ `0.4–1.6s`: vết nứt mặt đất sủi bọt trắng phồng nhẹ. | Cột xoáy nước 3D cao `6–10b` bằng 3 lớp `drawRibbon` xoắn lên. | `CLOUD`/`POOF` dày quanh đỉnh + `SPLASH` rơi mưa. | Hất tung mob + `shakeNear(1.1f)`. | Ù lòng đất → Ào phun trào → Rơi mưa. |
| **Lv23 Sóng Rút** | `HOLD (Tụ lực)` | **Nhịp hoành tráng `2.4s`:** sủi bọt 2 bên trái/phải caster, 2 sóng thần dâng lên từ mặt đất. | **2 bản `song_than_3_tang` đối xứng** (xoay `±90°`, `yaw` đối mặt) **lao từ 2 phía đập thẳng về tâm caster**. | **`CLOUD`/`POOF` trắng dày làm bọt đầu ngọn** + `SPLASH` + mưa `MicroPixelFx` + **dập lửa thật (`TempTerrainManager`)**. | `ImpactDebris(14)` + `shakeNear(2.1f)` lúc 2 sóng va chạm (caster miễn bị cuốn). | Biển gầm đôi → Đổ ập va chạm → Bọt trắng tung. |

### 04 · Bóng Tối (`sol_bong_toi`) — Nội tại: **Ẩn Dạ**
| Chiêu | Điều khiển | Tụ lực / Telegraph | Model 3D / Ribbon / Entity | Particle + MicroPixel + Môi trường | Va chạm / Debris / Shake | SFX 3 nhịp |
|---|---|---|---|---|---|---|
| **Lv0 Mực Đêm** | `TAP` | Ra ngay. | `dam_lay_bong` cỡ nhỏ bám sàn điểm ngắm. | `SQUID_INK` + `SCULK_SOUL` + hạt mực `MicroPixelFx` (`0.05–0.10b`). | Làm chậm & lún nhẹ. | Hút khí → Lún ẩm → Khẽ rít. |
| **Lv6 Bóng Mồi** | `TAP` | Ra ngay. | `dam_lay_bong` xoáy hút vào tâm rồi sập. | `SQUID_INK` xoáy tâm + `PORTAL` ngược. | Kéo gom 2s → nổ nhẹ. | Lục bục tối → Hút sập → Tan. |
| **Lv13 Lẩn Bóng** | `ON/OFF` | Bật/tắt (`10s` hoặc hết Mana). | Hạ mô hình nửa thân sát `dam_lay_bong` mỏng dưới chân. | `SQUID_INK` mảnh sau gót chân. | Giảm 40% damage, tăng tốc, trượt qua quái nhỏ. | Chìm ẩm → Rít tối → Trồi lên. |
| **Lv21 Đoạt Ảnh** | `TAP` | Ra ngay. | `gai_bong_toi` trồi dưới chân địch giữ cứng 2s. | `SQUID_INK` + `SCULK_SOUL` kéo xuống. | `shakeNear(0.9f)` lúc ghim. | Rì rầm trầm → Kéo sập → Co rút. |
| **Lv29 Nhật Thực** | `HOLD (Tụ lực)` | **Nhịp `2.5s` (tâm cố định tại caster):** vòng đen-tím lan R15. | **`dam_lay_bong` lớn R15** + **6 cụm `gai_bong_toi`** trồi quanh biên. | **`TempTerrainManager`:** thảm `sculk` tạm R15 (7s, tự hoàn nguyên) + `SQUID_INK` + `SCULK_SOUL`. | Mọi địch lún dần & nhận damage mỗi `0.5s`; `shakeNear(1.5f)`. | Chuông tối → Đầm lầy rền → Lặng dần. |

### 05 · Ánh Sáng (`sol_anh_sang`) — Nội tại: **Rạng Mắt**
| Chiêu | Điều khiển | Tụ lực / Telegraph | Model 3D / Ribbon / Entity | Particle + MicroPixel + Môi trường | Va chạm / Debris / Shake | SFX 3 nhịp |
|---|---|---|---|---|---|---|
| **Lv0 Tia Sớm** | `TAP` | Ra ngay. | Tia ribbon vàng-trắng bén + vòng sáng nhỏ tại điểm chạm. | `END_ROD` + `GLOW` mảnh. | Không shake. | Chime ngắn → Vút → Lấp lánh. |
| **Lv4 Tách Quang** | `HOLD (Tụ lực)` | Giữ `0.4–1.4s`: **`lang_kinh_quang` xoay & nở `0.4 → 1.4b`** trên tay. | Phóng quạt `3 / 5 / 7` tia quang bén phản xạ nhẹ tường. | `END_ROD` + `MicroPixelFx` vàng ngà. | Tia nảy tường sáng lóe nhỏ. | Kính ngân → Tách chùm → Rung chuông. |
| **Lv9 Xuyên Quang** | `HOLD (Tụ lực)` | Giữ `0.4–1.6s`: **`quang_kiem` / thương sáng kéo dài `2.2 → 5.0b`** cạnh vai. | Phóng thẳng xuyên hàng quái kèm `4–6` nhẫn sáng nở dọc thân. | `END_ROD` + `CRIT` lướt sau. | `shakeNear(0.8f)`. | Vút sáng → Xuyên giòn → Vọng. |
| **Lv17 Màn Quang** | `HOLD (Duy trì)` | Nhảy vút lên không (tối đa `2.5s`, kiểu Kizaru / Patry). | Rải mưa hàng chục **`quang_kiem`** cỡ nhỏ lao chéo xuống quanh tâm ngắm. | `END_ROD` dày + `GLOW` bùng điểm rơi. | `shakeNear(0.6f)` nhẹ theo nhịp. | Vút sáng → Mưa quang liên thanh → Vọng. |
| **Lv25 Hội Tụ** | `HOLD (Duy trì)` | **Nhịp `2.2s` + giữ `C` ≤4s:** 3 vòng hào quang đồng tâm xoay trên trời thu hẹp. | Cột quang trụ Ø4 giáng từ 3 vòng trời; **tương tác `Tách Quang` bắn trúng `Màn Quang` sẽ tách tia**. | `END_ROD` + `GLOW` + xóa debuff cho đồng đội trong tia. | `shakeNear(1.5f)`. | Ngân cao → Gầm quang → Hồi âm. |

### 06 · Băng (`sol_bang`) — Nội tại: **Máu Sương**
| Chiêu | Điều khiển | Tụ lực / Telegraph | Model 3D / Ribbon / Entity | Particle + MicroPixel + Môi trường | Va chạm / Debris / Shake | SFX 3 nhịp |
|---|---|---|---|---|---|---|
| **Lv0 Mảnh Sương** | `TAP` | Ra ngay. | Quạt 3 mảnh từ `gai_bang_cum` cỡ nhỏ xoay bay nhanh. | `SNOWFLAKE` + tinh thể `MicroPixelFx` (`0.04–0.09b`). | Không shake. | Kết tinh → Vút → Lanh canh. |
| **Lv6 Hàn Phong** | `HOLD (Duy trì)` | Giữ `C` ≤3s. | Nón khí lạnh mỏng hướng trước. | `SNOWFLAKE` + **`CLOUD` sương trắng** + tích chậm tới 60%. | Nổ vụn băng nhẹ cuối luồng. | Gió rít → Lách tách đóng băng → Lắng. |
| **Lv10 Trượt Băng** | `HOLD (Duy trì)` | Giữ `C` để lướt tới khi thả hoặc hết Mana. | Vệt băng mảnh sát gót chân. | **`TempTerrainManager`:** vệt `packed_ice` mỏng dưới chân (3s) + `SNOWFLAKE` + hiệu ứng chân lạnh. | Đi qua mob làm chậm nhẹ. | Kéo băng → Lướt mượt → Dừng vụn. |
| **Lv18 Băng Toái** | `TAP` | Khóa 1 mục tiêu đang ngắm. | **`khoi_bang_giam` (`translucent=true`, `alpha=0.96f`)** bọc mob `1.4s` (vẫn nhìn rõ mob bên trong!) → **vỡ tung**. | `SNOWFLAKE` + mảnh vỡ `MicroPixelFx` lam-trắng bắn tỏa. | `shakeNear(1.0f)` lúc vỡ. | Kết tinh keng → Nứt rạn → Vỡ ầm. |
| **Lv27 Đêm Trắng** | `HOLD (Tụ lực)` | **Nhịp `2.4s` (tâm tại caster):** sàn băng lan R15 → 6 mũi `gai_bang_cum` lơ lửng → **`0.2s` lặng**. | **6–8 cụm `gai_bang_cum` lớn** mọc thành vòng quanh R15 + `khoi_bang_giam` bọc từng mob trong vùng. | **`TempTerrainManager`:** `packed_ice` / `blue_ice` / `snow` R15 (8–10s, tự hoàn nguyên) + **`CLOUD` sát sàn** + `SNOWFLAKE`. | `ImpactDebris(10)` + `shakeNear(1.8f)`; caster trượt băng nhanh hơn. | Gió rít cao → **Lặng** → Rầm đóng băng. |

### 07 · Gió (`sol_gio`) — Nội tại: **Nhẹ Gót**
| Chiêu | Điều khiển | Tụ lực / Telegraph | Model 3D / Ribbon / Entity | Particle + MicroPixel + Môi trường | Va chạm / Debris / Shake | SFX 3 nhịp |
|---|---|---|---|---|---|---|
| **Lv0 Lưỡi Gió** | `TAP` | Ra ngay. | **`luoi_gio_cong`** xoay bay nhanh + viền `slash_white_core`. | `CLOUD` mỏng + bụi khí `MicroPixelFx`. | Không shake. | Xé gió → Vút → Tan. |
| **Lv4 Đổi Luồng** | `TAP` | Ra ngay. | Quạt sóng khí `luoi_gio_cong` bán cầu trước ngực. | `GUST` + `CLOUD` bẻ đạn & đẩy mob. | Không debris. | Hút vào → Bung khí → Hết. |
| **Lv8 Phong Bộ** | `HOLD (Duy trì)` | Giữ `C` để **BAY liên tục** (hao Mana/s). | Vòng gió nhỏ xoay dưới gót chân. | `GUST` + `CLOUD` nhẹ, miễn sát thương rơi. | Đáp êm, không shake. | Vụt gió → Bay rít → Đáp êm. |
| **Lv15 Mắt Xoáy** | `TAP` | Ra ngay. | **`mat_xoay_vong`** đứng thẳng hút & nâng mob tại điểm ngắm. | `CLOUD` xoắn ốc + `GUST`. | Thả rơi mob khi hết xoáy. | Rít gió → Lốc gào → Lắng. |
| **Lv23 Bão Chéo** | `HOLD (Tụ lực)` | **Nhịp `2.0s` (khóa tâm cố định tại caster, KHÔNG đi theo người chơi).** | **`mat_xoay_vong` khổng lồ R14** xoay liên tục `6s` + nhiều `luoi_gio_cong` quay dọc thành bão. | `GUST` + `CLOUD` cuộn vòng + bụi khí `MicroPixelFx` đọc rõ hướng xoáy. | Cuốn xoay mọi mob bên trong + `shakeNear(1.4f)`. | Hút bão → Bão gào xoáy tròn → Tan bụi. |

### 08 · Mộc (`sol_moc`) — Nội tại: **Dịu Gai**
| Chiêu | Điều khiển | Tụ lực / Telegraph | Model 3D / Ribbon / Entity | Particle + MicroPixel + Môi trường | Va chạm / Debris / Shake | SFX 3 nhịp |
|---|---|---|---|---|---|---|
| **Lv0 Hạt Gai** | `TAP` | Ra ngay. | 3 gai nhỏ bắn quạt; chạm đất nảy bụi gai mini. | `HAPPY_VILLAGER` / `CRIT` + lá `MicroPixelFx`. | Làm chậm ngắn. | Lách tách → Bụp → Rào rạt. |
| **Lv5 Rễ Neo** | `TAP` | Ra ngay. | **`re_moc_troi`** trồi lên từ đất trói chân mob. | `BlockParticleOption(OAK_LOG)` + lá rơi. | `ImpactDebris(6)` + `shakeNear(0.5f)`. | Rắc rễ → Quấn chặt → Thì thào lá. |
| **Lv10 Vỏ Gỗ** | `ON/OFF` | Bật/tắt (`10s`). | Mảng vỏ gỗ mỏng quanh vai (thấp hơn mắt). | Lá xanh xoay nhẹ quanh thân. | +giáp nhẹ + hồi HP theo nhịp. | Gỗ khớp → Êm dịu → Rụng lá. |
| **Lv18 Ghép Cành** | `HOLD (Tụ lực)` | Giữ `0.4–1.5s`: nhành gai vươn dài trên cẳng tay phải. | Quất vòng cung ngang 180° hất gom mob. | Lá văng theo đường quất + `CRIT`. | `shakeNear(0.7f)`. | Cót két → Quất vụt → Va lá. |
| **Lv26 Rừng Thức** | `HOLD (Tụ lực)` | **Nhịp `2.4s` (tâm tại caster):** thảm cỏ/rêu lan R15 trong `0.9s` → cây & hoa vươn cao (`1.5s`). | **`hoa_rung_thuc`** ở trung tâm + **4–6 `re_moc_troi`** bao quanh. | **`TempTerrainManager`:** `grass_block` + `moss_block` + `flowering_azalea` + trụ `oak_log`/tán `oak_leaves` (8s, tự hoàn nguyên). | **Vừa trói/đánh địch vừa hồi HP + xóa độc nhẹ cho đồng đội**; `shakeNear(1.2f)`. | Rầm đất → Hoa lá bung nở → Gió rừng êm. |

### 09 · Thạch (`sol_thach`) — Nội tại: **Bám Nền**
| Chiêu | Điều khiển | Tụ lực / Telegraph | Model 3D / Ribbon / Entity | Particle + MicroPixel + Môi trường | Va chạm / Debris / Shake | SFX 3 nhịp |
|---|---|---|---|---|---|---|
| **Lv0 Thạch Quyền** | `TAP` | Ra ngay. | Găng đá ngắn + mảnh `manh_vo_dat` bắn nón. | `BlockParticleOption(COBBLESTONE)`. | `ImpactDebris(5)`. | Đá cạ → Nện → Vụn rơi. |
| **Lv5 Trụ Bazan** | `TAP` | Ra ngay. | **`cot_da_bazan`** trồi xiên hất tung mob. | **`TempTerrainManager`:** cột `deepslate`/`basalt` tạm 7s + bụi đá. | `ImpactDebris(10)` + `shakeNear(1.0f)`. | Rung nền → Rầm trồi → Đá lăn. |
| **Lv9 Bám Đất** | `ON/OFF` | Bật/tắt (`10s`). | Vòng đá thấp quanh gót chân. | Bụi đá nhẹ dưới chân. | Kháng đẩy lùi 70% + giảm sát thương. | Dậm chắc → Keng trầm → Tan. |
| **Lv16 Dội Chấn** | `TAP` | **Giữ nguyên chiêu 4 cũ.** | 3 vòng sóng nứt đồng tâm **`RIBBON_CRACK_DASHED`** (`R5 → R9.5`). | `DUST_PLUME` + bụi đá văng theo sóng. | `ImpactDebris(12)` + `shakeNear(1.5f)`. | Rơi nặng → Oành → Đất rung. |
| **Lv24 Địa Thành** | `HOLD (Tụ lực)` | **Nhịp `2.4s` (tâm cố định tại caster).** | **`cot_da_bazan` lớn** nâng caster vọt lên `5–8b` + **mạng `RIBBON_CRACK_DASHED` nét đứt** tỏa khắp R16. | **`TempTerrainManager`:** cột đá thật dưới chân (hoàn nguyên khi hết giờ) + `DUST_PLUME` + `BlockParticleOption`. | **Động đất liên tục 6s:** `ImpactDebris(16)` + `shakeNear(2.0f)` theo nhịp rung. | Rền đá → Nâng cột → Động đất liên hoàn. |

### 10 · Cắt Không Gian (`sol_cat_khong_gian`) — Nội tại: **Vết Rách Nông**
| Chiêu | Điều khiển | Tụ lực / Telegraph | Model 3D / Ribbon / Entity | Particle + MicroPixel + Môi trường | Va chạm / Debris / Shake | SFX 3 nhịp |
|---|---|---|---|---|---|---|
| **Lv0 Vết Rạch** | `TAP` | Ra ngay. | **`RIBBON_SLASH_WHITE`** cong 3D cực sắc (lõi đen viền trắng). | `CRIT` + `END_ROD` tóe dọc mép + mảnh `MicroPixelFx` (`0.03–0.08b`). | Không shake. | Kẽ nứt → Xoẹt bén → Khô. |
| **Lv7 Phân Tuyến** | `HOLD (Tụ lực)` | Giữ `0.4–1.5s`: khe cắt mảnh kéo dài `6m → 16m`. | Tường rạch dọc **`RIBBON_SLASH_WHITE`** xẻ đôi đường ngắm. | `END_ROD` sắc + mảnh không gian rơi. | `shakeNear(0.7f)`. | Rít căng → Xé toạc → Tĩnh. |
| **Lv14 Khe Gãy** | `DRAG` | **Giữ `C` khóa điểm A → kéo sang điểm B** (hiện đường xem trước mảnh, ≤`14m`) → thả `C`. | **1 nhát `RIBBON_SLASH_WHITE` + `RIBBON_SLASH_RED`** cắt đúng đường A→B do người chơi vẽ. | Mảnh vụn không gian `MicroPixelFx` rơi dọc đường cắt. | `shakeNear(1.0f)` khô giòn. | Khóa điểm A → Kéo rít → Xoẹt toạc khô. |
| **Lv22 Lưới Rạn** | `HOLD (Tụ lực)` | Giữ `0.5–1.8s`: đánh dấu vòng điểm rơi trên trời (`R5 → R10`). | **10–14 nhát `RIBBON_SLASH_WHITE` / `RED` rời rạc giáng từ trên trời** (giống chiêu 1, **CẤM vẽ dải mờ chảy như nước**). | `CRIT` + `END_ROD` bật tại điểm cắm. | `ImpactDebris(6)` + `shakeNear(1.1f)`. | Khóa vùng → Loạt xoẹt-xoẹt rơi → Mảnh lạnh. |
| **Lv30 Đoạn Giới** | `HOLD (Tụ lực)` | **Nhịp `3.0s`:** vòm bão đỏ & 2 vòng chém ngược chiều → **`0.25s` lặng**. | Vòm bão đỏ 2 tầng + **36 lưỡi cắt `RIBBON_SLASH_RED` / `WHITE` giao nhau 3D** trong 6s. | `MicroPixelFx` đen-đỏ-trắng sắc lẹm toàn vòm. | `shakeNear(2.2f)` lúc bung + `ImpactDebris(10)`. | Tim trầm nén → **Lặng** → Xé không gian. |

### 11 · Trọng Lực (`sol_trong_luc`) — Nội tại: **Trọng Tâm** *(Phong cách Fujitora — One Piece)*
| Chiêu | Điều khiển | Tụ lực / Telegraph | Model 3D / Ribbon / Entity | Particle + MicroPixel + Môi trường | Va chạm / Debris / Shake | SFX 3 nhịp |
|---|---|---|---|---|---|---|
| **Lv0 Áp Trọng** | `TAP` | Ra ngay (`18–26t`). | Mặt phẳng ép ngang màu tím-đen đập xuống mục tiêu (khóa `pitch=0, roll=0`). | Bụi đất bật ngang khi ép + `MicroPixelFx` sỏi. | `shakeNear(0.6f)`. | Ù nặng → Nện trầm → Rạn. |
| **Lv6 Kéo Tâm** | `TAP` | Ra ngay (`28–40t`). | Đĩa xoáy phẳng ngang màu tím (`0x8A3FFC → 0xE2C4FF`) hút gom mob (R5→R9). | `PORTAL` + bụi đất kéo về tâm. | Gom mob, không debris. | Hút sâu → Bụp gom → Thả. |
| **Lv11 Bước Nhẹ** | `ON/OFF` | Bật/tắt (hao Mana/s, kiểu Fujitora). | **`be_da_trong_luc`** làm bệ chính + **`4–6` `manh_vo_dat`** xoay vệ tinh siêu chậm quanh mép + **2 vòng trọng lực tím** bên dưới; bám `caster.getPosition(partialTick)` (`y-0.15+sin(t*0.12)*0.06`), `pitch=0, roll=0`, xoay Y `0.4°/tick`. | Sỏi bụi rơi nhẹ từ đáy bệ đá (bỏ 10 chấm glow phẳng cũ). | Bay ổn định, không nhảy hướng. | Nâng đá → Lơ lửng → Hạ êm. |
| **Lv20 Đảo Trọng** | `TAP` | Ra ngay (`48–60t`, kiểu Fujitora). | **Nhấc `12–18` tảng `manh_vo_dat` thật** từ mặt đất bay chậm lên cao `3–8b`, lơ lửng `1.2s` giữa 2 vòng sóng tím ngang → đập sập đồng loạt. | `DUST_PLUME` khi đá và mob đập đất. | `ImpactDebris(14)` + `shakeNear(1.5f)`. | Nâng rền → Đảo chiều → Rầm. |
| **Lv28 Thiên Thạch Giáng** | `HOLD (Tụ lực)` | **3 pha `120t` (`6.0s`, kiểu Fujitora):** Pha 1 (`0–1.2s`) vòng trọng lực tím + **nhấc `16–24` `manh_vo_dat` xoáy quanh caster**. Tụ lực càng lâu → tốc độ lao càng nhanh, damage & R càng lớn (`R8 → R18`). | Pha 2 (`1.2–3.5s`): **`thien_thach_giang` cỡ `18–24b`** lao từ **`Y + 95`** xuống điểm ngắm kèm đuôi lửa/khói/mảnh dày đặc. | Pha 3 (`3.5–6.0s`): `FLAME` + `DUST_PLUME` + `CAMPFIRE_COSY_SMOKE` + 3 tầng sóng chấn động + mạng `RIBBON_CRACK_DASHED`. | **`ImpactDebris(28)`** văng parabol chậm + **`shakeNear(2.8f)`**. | Rít trời siêu xa → Đại địa chấn → Tro rơi. |

### 12 · Khe Giờ (`sol_khe_gio`) — Nội tại: **Nhịp Sớm** *(Xanh ngọc + số La Mã kiểu Julius)*
| Chiêu | Điều khiển | Tụ lực / Telegraph | Model 3D / Ribbon / Entity | Particle + MicroPixel + Môi trường | Va chạm / Debris / Shake | SFX 3 nhịp |
|---|---|---|---|---|---|---|
| **Lv0 Dấu Giờ** | `TAP` | Ra ngay tại **tâm ngắm**. | **`vong_thoi_gian_julius`** xanh ngọc xoay nhỏ (`R2.5 → R5.5` theo Mastery). | `GLOW` + `END_ROD` xanh ngọc trôi chậm. | Nhốt chậm & rút sát thương. | Tích → Tắc → Ngân. |
| **Lv6 Trễ Nhịp** | `TAP` | Ra ngay theo tâm ngắm. | Tia thời gian mảnh + `vong_thoi_gian_julius` mini đầu đạn. | `END_ROD` đóng băng đạn cắt ngang. | Không shake. | Vút ngọc → Khóa đạn → Tan. |
| **Lv13 Quay Về** | `CHANGE` | **Giữ nguyên.** Pha 1 đặt neo / Pha 2 quay về. | **`phan_than_du_than`** mờ xanh ngọc đứng ở điểm neo. | Tua ngược hạt `MicroPixelFx` về neo. | Hồi nhẹ HP vừa mất (10s). | Khóa neo → Tua ngược → Khớp. |
| **Lv21 Khoảnh Ngưng** | `TAP` | Ra ngay. | `vong_thoi_gian_julius` rộng mỏng quanh người 5s. | `GLOW` + đứng hình hạt/đạn quanh vùng. | Tăng tốc caster, không khóa phase boss. | Hút tiếng → Lặng 1 nhịp → Bung lại. |
| **Lv30 Nhịp Kép** | `HOLD (Tụ lực)` | **Nhịp `2.4s`:** đại vòng số La Mã bung trên trời quanh caster. | **`vong_thoi_gian_julius` khổng lồ** nằm ngang trên cao (`Y+4.5`). | `END_ROD` + `GLOW` xanh ngọc toàn sân. | Kết thúc lặp lại toàn bộ sát thương 5s; `shakeNear(1.4f)`. | Chuông lớn → Tích tắc dồn → Hồi vang. |

### 13 · Dịch Chuyển (`sol_dich_chuyen`) — Nội tại: **Lệch Bước**
| Chiêu | Điều khiển | Tụ lực / Telegraph | Model 3D / Ribbon / Entity | Particle + MicroPixel + Môi trường | Va chạm / Debris / Shake | SFX 3 nhịp |
|---|---|---|---|---|---|---|
| **Lv0 Nháy Bước** | `TAP` | Ra ngay (`6m → 18m` theo Mastery). | Bóng mờ `dau_neo_dich_chuyen` mini nháy tại điểm đi & điểm đến. | `PORTAL` + tia lam-tím sắc `MicroPixelFx`. | `+25%` damage đòn kế (2s). | Ngân lệch → Bụp → Khép khe. |
| **Lv5 Dấu Neo** | `CHANGE` | Pha 1 đặt neo (≤3) / Pha 2 về neo. | **`dau_neo_dich_chuyen`** xoay chậm trên mặt đất tại mỗi neo. | `PORTAL` + sóng tím lúc biến về. | Nổ sóng cả điểm đi lẫn điểm đến (`shakeNear(0.8f)`). | Cắm pha lê → Vút nổ → Tan. |
| **Lv12 Đột Kích Khe** | `TAP` | Ra ngay. | Vết xé **`RIBBON_SLASH_WHITE`** sau lưng mục tiêu (≤18m). | `PORTAL` + `CRIT`. | Nổ dấu trễ sau `0.8s`. | Xé khe → Xoẹt → Bụp trễ. |
| **Lv20 Ảnh Trả** | `TAP` | Ra ngay. | Vòng tím dưới chân mob R3 → **biến thẳng lên trời `14–22b`** rồi ép rơi đập sàn. | `DUST_PLUME` khi đập đất. | **`ImpactDebris(12)`** + `shakeNear(1.4f)`. | Bụp lên → Rít ép rơi → Rầm đất. |
| **Lv29 Tam Điểm Liên Trảm** | `HOLD (Tụ lực)` | Giữ `0.5–1.5s`: khóa ≤5 mục tiêu trong R16. | Chớp `dau_neo_dich_chuyen` + 5 vệt **`RIBBON_SLASH_WHITE` / `RED`** nối liên hoàn. | `END_ROD` + `PORTAL` dứt khoát. | Đại trảm hạ đồng loạt + `shakeNear(1.6f)`. | Tích pha → Xoẹt ×5 → Đại trảm. |

### 14 · Phân Thân (`sol_phan_than`) — Nội tại: **Dư Âm** *(Deidara — mở sẵn Ô 1 & Ô 2 ở Lv0)*
| Chiêu | Điều khiển | Tụ lực / Telegraph | Model 3D / Ribbon / Entity | Particle + MicroPixel + Môi trường | Va chạm / Debris / Shake | SFX 3 nhịp |
|---|---|---|---|---|---|---|
| **Lv0 Kích Nổ (Ô 1)** | `TAP` | Mở sẵn từ Lv0. | Toàn bộ `SolCloneEntity` nháy viền cam-đỏ `0.2s` trước khi nổ dây chuyền. | `EXPLOSION` + `CAMPFIRE_COSY_SMOKE` + **Pixel Dissolve** vỡ đúng dáng người. | `ImpactDebris(10)` + `shakeNear(1.2f)`. | Chốt tay → Bùm-Bùm → Khói tan. |
| **Lv0 Dư Thân (Ô 2)** | `TAP` | Mở sẵn từ Lv0. | **`SolCloneEntity`** thật (skin/giáp/vũ khí chủ nhân, ≤3 clone thường) hoặc fallback `phan_than_du_than`. | Khói trắng nhỏ khi tách thân. | Tự đuổi đánh & hút aggro. | Tách thân → Bước đôi → Tan. |
| **Lv9 Giả Thế (Ô 3)** | `TAP` | Ra ngay. | Đổi chỗ tức thời với clone gần nhất; clone tại chỗ cũ nổ nhẹ. | `POOF` + `EXPLOSION`. | `shakeNear(0.8f)`. | Lệch ảnh → Bụp khói → Đổi. |
| **Lv17 Tam Ảnh (Ô 4)** | `TAP` | Ra ngay. | Gọi 3 `SolCloneEntity` dàn vòng cung quanh mục tiêu. | `CLOUD` trắng + Pixel xuất hiện. | Đánh gọng kìm. | Xoay ảnh → Hiện thân ×3 → Lao vào. |
| **Lv25 Cự Ảnh Nổ (Ô 5)** | `TAP` | **CD chỉ đếm sau khi nó nổ/biến mất.** | **1 Phân Thân Khổng Lồ (`~3.5–4b` cao)** từ `SolCloneEntity` / `phan_than_du_than`, máu trâu, hút aggro rộng. | Nổ R12: `EXPLOSION_EMITTER` + khói dày + Pixel Dissolve lớn. | **`ImpactDebris(18)`** + **`shakeNear(2.2f)`**. | Gầm trầm → Khổng lồ hiện thân → Đại nổ. |

### 15 · Tơ Tuyến (`sol_to_tuyen`) — Nội tại: **Bám Sợi** *(Doflamingo)*
| Chiêu | Điều khiển | Tụ lực / Telegraph | Model 3D / Ribbon / Entity | Particle + MicroPixel + Môi trường | Va chạm / Debris / Shake | SFX 3 nhịp |
|---|---|---|---|---|---|---|
| **Lv0 Xạ Tơ** | `TAP` | Ra ngay. | **`mui_kim_xa_to`** bay thẳng trục `+Z` từ đầu ngón tay (KHÔNG dùng `long_chim_to`). | Vệt tơ trắng mảnh phía sau + `CRIT`. | Làm chậm ngắn. | Búng ngón → Xoẹt → Cắm. |
| **Lv7 Kéo Chỉ** | `CHANGE` | Pha 1 bắn móc / Pha 2 đu hoặc giật. | `mui_kim_xa_to` + dây `drawRibbon` trắng căng thẳng tới điểm bám. | Tia bụi nhỏ tại điểm cắm. | Đu bay hoặc kéo mob. | Căng dây → Đu vút → Phập. |
| **Lv11 Lưới Tơ** | `TAP` | Ra ngay. | 5 dải ribbon trắng sắc quét quạt ngang. | **`TempTerrainManager`:** mạng `cobweb` tạm 5s (nếu chạm mob/đất). | Giữ chân nhẹ. | Kéo tay → Xoẹt ×5 → Tan. |
| **Lv19 Đan Chéo** | `DRAG` | **Giữ `C` kéo A → B (≤`14m`).** | Dây tơ trắng cực bén căng dọc A→B. | Tia tơ lóe khi cắt ngang. | Cắt đồng loạt + chậm ngắn. | Căng đàn → Xoẹt dây → Rung. |
| **Lv28 Thiên La** | `HOLD (Tụ lực)` | **Tâm cố định tại caster (`12–14s`, tăng tới `~18s` theo Mastery):** dựng **12 nan `long_chim_to` (`16–20b` × `30°`)** từ đỉnh trời xuống tạo Lồng Chim `R16`. | **Thu hẹp bán kính từ từ đều đặn `R16 → R4`:** **kẻ địch bên trong KHÔNG thể ra khỏi vòng** — chạm mép `curR` bị **kéo/đẩy ngược vào trong + nhận sát thương cắt tơ** (ICD `12t`; boss không khóa phase). | **BỎ `cobweb` dày gây vướng chân**; caster & đồng đội di chuyển/đánh tự do bên trong. | Cắt sát thương mép + siết chốt tại `R4` rồi tan; `shakeNear(1.2f)`. | Rung lồng → Xoẹt siết từ từ → Đứt tơ lắng. |

### 16 · Hộ Linh (`sol_ho_linh`) — Nội tại: **Vệ Chủ**
| Chiêu | Điều khiển | Tụ lực / Telegraph | Model 3D / Ribbon / Entity | Particle + MicroPixel + Môi trường | Va chạm / Debris / Shake | SFX 3 nhịp |
|---|---|---|---|---|---|---|
| **Lv0 Gọi Linh** | `ON/OFF` | **Duy trì theo Mana/s (KHÔNG hết giờ).** | **`ho_linh_stand` (cao `2.05b`, lệch sau vai chủ nhân)** trên `SolSpiritEntity`. | `GLOW` lam-ngọc + `MicroPixelFx` khi hiện/tan. | Tự đánh phụ; hết Mana mới hủy. | Ngân nước → Hiện thân → Reo nhẹ. |
| **Lv5 Giữ Chốt** | `CHANGE` | Đổi theo vai ↔ giữ chốt. | **`ho_linh_stand` phóng lên `2.45b`** đứng uy nghiêm tại chốt. | Vòng sáng mảnh dưới chân chốt. | Tự đánh bật mob lại gần. | Đóng ấn → Đẩy bật → Ngân. |
| **Lv10 Che Chủ** | `TAP` | Ra ngay (`8s`). | `ho_linh_stand` lướt ra trước ngực dựng khiên lam sáng. | `END_ROD` khi chặn đòn. | Giảm 45% damage + phản nhẹ. | Lướt tới → Keng chắn → Hồi. |
| **Lv18 Hoán Linh** | `TAP` | Ra ngay. | Đổi chỗ với `SolSpiritEntity` **cả khi theo vai lẫn khi đang `Giữ Chốt` (tầm tới `48m`)**; sau khi đổi chỗ, Hộ Linh tự chuyển chốt về đúng vị trí cũ của caster, kèm sóng đẩy lùi tại cả 2 điểm. | `SPLASH` + `GLOW`. | `shakeNear(0.6f)`. | Lệch sáng → Đổi → Vọng. |
| **Lv27 Hợp Linh** | `HOLD (Tụ lực)` | **Nhịp `2.0s`:** `ho_linh_stand` bay xoáy siết vào ngực caster. | Hào quang `prismarine` quanh vai `12s`; mỗi đòn cận chiến sinh vệt chém linh thể theo sau. | `END_ROD` + `GLOW` dọc đường chém. | `shakeNear(0.9f)` lúc nhập thể. | Hút quang → Ngân vang → Bền bỉ. |

### 17 · Fenrir (`sol_fenrir`) — Nội tại: **Mũi Săn** *(Sát thủ tốc độ cao)*
- **Lv0 Truy Dấu (`TAP`):** Gắn **`dau_nanh_truy_dau`** 3D trên đầu con mồi `8s` + `SNOWFLAKE`. SFX: Gầm thấp → Khóa mùi → Rít.
- **Lv6 Vồ Sườn (`TAP`):** Lao `8m` *(xa hơn khi Lang Hóa)* + vệt 2D **`slash_claw_ice`** sắc + `SNOWFLAKE` + `CRIT`. SFX: Hít sâu → Lao vút → Xé băng.
- **Lv14 Xé Mồi (`TAP`):** Chém cận chiến + vệt `slash_claw_ice` (`+35%` damage lên mục tiêu bị Truy Dấu). SFX: Nghiến → Xé → Vụn băng.
- **Lv25 Lang Hóa (`ON/OFF`):** Hóa model **`fenrir`**, **`+65%` tốc độ chạy nước rút**, nhảy cao `+2.5b`, auto-step, **`-40%` CD `Vồ Sườn`**, mọi đòn đánh thường kèm vệt **`slash_claw_ice`** & làm chậm nhẹ. SFX: Hú dâng → Bùng tuyết → Gầm trầm.

### 18 · Nemea (`sol_nemea`) — Nội tại: **Chân Trụ** *(Chiến thần Hoàng Kim — Tank / Húc tông / Nộ Sư 3 nhịp)*
- **Lv0 Vuốt Nặng (`TAP`):** Quét quạt vàng-đỏ **`slash_claw_gold`** + `FLAME` nhỏ. SFX: Vút nặng → Nện → Tia lửa.
- **Lv7 Uy Gầm (`TAP`):** **`vong_gam_nemea`** 3 tầng vàng-đỏ nở quanh thân + `DUST_PLUME` + `shakeNear(1.0f)` đẩy bật & làm choáng nhẹ. SFX: Hít sâu → Gầm vang → Rung.
- **Lv16 Áp Đảo (`TAP`):** Nhảy dập đất → **`song_chan_dong_3d`** + hố **`R2.5–3.0` sâu `1–2` (`6s`)** + `ImpactDebris(12)` + `shakeNear(1.5f)`. SFX: Vút lên → Oành đất → Vụn nóng.
- **Lv27 Sư Hóa (`ON/OFF`):** Hóa model **`nemea`**, kích hoạt **3 cơ chế riêng biệt**:
  1. **Lông Giáp Hoàng Kim:** **`-40%` sát thương nhận**, **miễn `100%` đẩy lùi & chống khựng đòn**.
  2. **Húc Tông:** khi chạy nước rút tự tông hất tung quái nhỏ trên đường chạy kèm sóng bụi.
  3. **Nộ Sư 3 Nhịp:** mỗi **đòn đánh thường thứ 3** tự bung **`vong_gam_nemea` + `slash_claw_gold`** gây sóng chấn động quanh mặt trước. SFX: Gầm dồn → Bùng lửa → Uy nghiêm.

### 19 · Roc (`sol_roc`) — Nội tại: **Bắt Gió** *(Không chiến bay lượn thật)*
- **Lv0 Mắt Săn (`TAP`):** Phóng quạt 3 **`long_vu_roc`** xoay bay + `CLOUD` mỏng. SFX: Kêu ưng → Phóng → Cắm.
- **Lv8 Đón Gió (`TAP`):** Đập cánh bật cao lên không trung + vòng khí `mat_xoay_vong` mini dưới chân + `GUST`. SFX: Vỗ cánh → Vút lên → Lắng.
- **Lv17 Bổ Xuống (`TAP`):** Lao chéo từ trên cao xuống điểm ngắm → **damage tăng tối đa `+80%` theo độ cao rơi** + `bao_long_vu_3d` + `song_chan_dong_3d` + `ImpactDebris(8)` + `shakeNear(1.2f)`. SFX: Rít cao → Đập bổ → Bung gió.
- **Lv30 Ưng Hóa (`ON/OFF`):** Hóa model **`roc`**, **BAY THẬT trên không** (**giữ `Space` để vỗ cánh bay lên**, `Shift` lượn nhanh, **miễn sát thương rơi**), bổ nhào tăng mạnh damage & rải bão **`bao_long_vu_3d`** quanh sải cánh. SFX: Tiếng ưng → Bão cánh → Ngân.

### 20 · Cự Thể (`sol_cu_the`) — Nội tại: **Trọng Khối** *(Titan + One Piece Elbaf · Lên `Đại Hình` ĐỔI HẲN 3 chiêu Ô 2–3–4)*
- **Cơ chế lõi `Trọng Khối`:**
  - **`Cự Hóa` (`~3.2b`):** **`+20%` giáp/bền**, **`+35%` sát thương cận chiến & chiêu**, **`+1.5b` tầm đánh**, **`60%` kháng đẩy lùi**.
  - **`Đại Hình` (`~8.0b`):** **`-30%` sát thương nhận**, **`+85%` sát thương cận chiến & chiêu**, **`+3.0b` tầm đánh**, **mỗi bước chân phát sóng `bui_chan_khong_lo` nhỏ** và **tự động đổi 3 chiêu Ô 2–3–4**.

#### A. Dạng thường & `Cự Hóa` (`~3.2b`)
| Chiêu | Điều khiển | Mana / CD | Tụ lực / Cơ chế | Model 3D / Particle / Hố nổ / Shake | SFX 3 nhịp |
|---|---|---|---|---|---|
| **Lv0 Cự Hóa** | `ON/OFF` | `M32 / 15s` | Nở `0.45s`, giữ `8s` (tự hạ `2.4b` nếu trần thấp). | Phóng đại chính skin/giáp `~3.2b` + **`bui_chan_khong_lo`** dưới gót · `shakeNear(0.6f)`. | Kéo vải → 2 bước trầm → Bụi rơi. |
| **Lv6 Chụp & Đập** | `CHANGE` | `M22 / 6.5s` | Thường: bắt projectile trả lại. **`Cự Hóa`:** chụp/hất quái thường đập sập sàn nổ `R2.5`. | Vệt bụi vuông + **`song_chan_dong_3d`** + `ImpactDebris(8)` · `shakeNear(1.0f)`. | Đóng tay → Keng bắt → Đập rầm. |
| **Lv12 Xung Phong Thiết Giáp** | `HOLD` | `M36 / 9.5s` | *Armored Titan:* cúi vai lao húc `12–15b` xuyên đám quái, **`-40%` sát thương lúc lao**. | **`xung_phong_thiet_giap`** bọc vai/ngực + **`bui_chan_khong_lo`** + `ImpactDebris(10)` · `shakeNear(1.2f)`. | Gồng vai → Rầm lao xuyên → Dừng bụi. |
| **Lv20 Bá Quốc** | `HOLD (Tụ lực)` | `M56 / 14s` | *Elbaf Hakoku:* gồng 2 tay vung ngang bắn cột sóng xung kích **`22–28b`** *(dùng mọi vũ khí/tay không)*. `Cự Hóa`: rộng `1.35×` & **gia hạn `+2.0s`**. | **`song_ba_quoc_3d`** + chuỗi `song_chan_dong_3d` + `CLOUD` cày sàn · `shakeNear(1.6f)`. | Hút khí → Oành vung ngang → Rít gió xa. |
| **Lv28 Đại Hình** | `ON/OFF` | `M100+8/s / 42s` | *Colossal Titan:* biến trực tiếp `~8.0b` (`8–10s`) kèm **vụ nổ hơi nóng `360°`** hất văng quái quanh chân + đổi 3 chiêu Ô 2–3–4. | Phóng đại `~8.0b` + **`xa_hoi_dot_dai_hinh`** + `DUST_PLUME` · `shakeNear(2.0f)`. | Gồng trầm → Nổ hơi lớn → Bước nặng. |

#### B. Khi đang ở trạng thái **`Đại Hình` (`~8.0b`) → Tự đổi 3 chiêu Ô 2–3–4**
| Ô chiêu | Tên mới | Điều khiển / Mana / CD | Cơ chế & VFX / Hố nổ |
|---|---|---|---|
| **Ô 2** | **Xả Hơi Đốt** *(Colossal Steam)* | `TAP` · `M28 / 6s` | Phụt luồng hơi nước trắng nóng `360°` bằng **`xa_hoi_dot_dai_hinh`**, thổi bay sạch quái & đạn bu dưới chân + đốt nhẹ. |
| **Ô 3** | **Cự Dậm Địa Chấn** *(Rumbling Stomp)* | `TAP` · `M40 / 8s` | Nhấc chân dậm sập xuống đất bằng **`cu_dam_dia_chan`** → **khoét hố thật `R5–6` sâu `2–3` (`8s`)** + sóng nứt `R12` hất tung toàn bộ quái quanh chân. |
| **Ô 4** | **Bá Quốc Tối Thượng** *(Elbaf Sovereign)* | `HOLD` · `M64 / 12s` | Phiên bản khổng lồ của **`song_ba_quoc_3d`** (`Ø7b × dài 32b`), **cày rãnh đất lõm tạm dọc đường bay**, sát thương cực đại. |

### 21 · Hạt Nhân (`sol_hat_nhan`) — Nội tại đề xuất: **Hấp Lực**
| Chiêu | Điều khiển | Tụ lực / Telegraph | Model 3D / Ribbon / Entity | Particle + MicroPixel + Môi trường | Va chạm / Debris / Shake | SFX 3 nhịp |
|---|---|---|---|---|---|---|
| **Lv0 Đạn Hạch** | `TAP` | Ra ngay. | Đốm trắng ngà-lam từ `tam_bao_core` mini (`0.35b`) bay thẳng `18m`. | `END_ROD` + tro vuông nhỏ kéo sau. | Bùng R2 gọn, không shake. | Xẹt nén → Bụp hạch → Tro tan. |
| **Lv6 Vỏ Kìm** | `ON/OFF` | Bật/tắt (`8s`). | **`vo_kim` bản vá chữ U (`Y=0.45..1.30b`, khe mở `±40°` trước `+Z`, bám `-le.yBodyRot`, KHÔNG xoay tròn, ẩn ở góc 1).** | Mảnh kính rơi khi vỡ. | Hấp thụ đòn tới giới hạn. | Đóng kính → Keng nứt → Vụn rơi. |
| **Lv12 Thoát Áp** | `TAP` | Khuỷu tay kéo về báo ngắn. | 2 dải khí trắng-lam tách hai bên thân + lùi an toàn `≤3m`. | `CLOUD` mở quạt trước ngực. | `shakeNear(0.6f)`. | Kéo khuỷu → Phụt khí → Đáp. |
| **Lv20 Quầng Xạ** | `HOLD (Tụ lực)` | Giữ `0.4–1.5s`: 2 vòng mảnh phẳng nằm trên mặt đất điểm ngắm (`R4 → R7`). | 2 nhịp bung tách biệt cách `0.4s` từ `tam_bao_core` dẹt sát đất. | `END_ROD` + tro `MicroPixelFx` ngoài biên (không gây damage). | `shakeNear(1.1f)`. | Ngân lạnh → Bung ×2 → Lặng. |
| **Lv29 Tâm Bạo** | `HOLD (Tụ lực)` | **Nhịp `2.6s` (khóa tâm cố định tại chân caster):** vòng viền báo R20 + **`SteeredMote` hút về ngực → `0.25s` lặng**. | **`tam_bao_core`** nén rồi bung **đúng 1 sóng bán cầu 360° R20** (lõi trắng ngà + vành lam sắc). | Tro ngoài biên chỉ trang trí; không tự trúng, không phá map, không nhịp damage thứ 2. | `ImpactDebris(14)` + **`shakeNear(2.4f)`**. | Co hạt dâng → **Lặng** → Đại bùng. |

### 22 · Kiếm Linh (`sol_kiem_linh`) — Nội tại đề xuất: **Thu Phong**
| Chiêu | Điều khiển | Tụ lực / Telegraph | Model 3D / Ribbon / Entity | Particle + MicroPixel + Môi trường | Va chạm / Debris / Shake | SFX 3 nhịp |
|---|---|---|---|---|---|---|
| **Lv0 Khai Kiếm** | `CHANGE` | Pha 1 gọi / Pha 2 thu hồi. | **`kiem_linh_cam_tay`** (Pass 1 + Pass 2 `RenderType.eyes`, đồng bộ **Epic Fight `epicfight:tachi`** + trail `[115, 220, 255]`). | `END_ROD` nhẹ khi kết thép. | Không đè đồ cũ trong túi. | Kết thép → Keng chốt → Tan. |
| **Lv5 Kiếm Khí Liên Trảm** | `TAP` | Ra ngay (giữ kiếm trên tay). | Phóng **3 lưỡi kiếm khí `RIBBON_SLASH_WHITE`** sắc liên tiếp xuyên mục tiêu. | `CRIT` + vụn thép `MicroPixelFx`. | Không shake. | Rút khí → Xoẹt ×3 → Vọng. |
| **Lv11 Lướt Chém Xuyên Tâm** | `TAP` | Ra ngay. | Lướt `8m` xuyên hàng mob để lại vệt **`RIBBON_SLASH_WHITE`** bạc-lam dài sắc. | `END_ROD` dọc đường lướt. | `shakeNear(0.7f)`. | Vút bước → Xoẹt xuyên → Keng. |
| **Lv19 Trảm Trực Tâm** | `TAP` | Ra ngay. | 1 vết chém thẳng **`RIBBON_SLASH_WHITE`** cực sắc **xuyên thẳng vào HP (bỏ qua giáp)**. | `CRIT` sắc lạnh tại vết cắt. | `shakeNear(1.0f)`. | Nín khí → Xoẹt khô sắc → Ngân lạnh. |
| **Lv30 Cự Kiếm Giáng Lâm** | `HOLD (Tụ lực)` | **Tâm ngắm bám đất có giới hạn `≤ 22 block` (KHÔNG cắm lên đầu caster):** bóng & vòng báo R16 dưới đất + bóng kiếm trên đỉnh trời. | **`cu_kiem_giang_lam` (`~20–24b`) lao từ `Y+28` cắm SÂU xuống đất (`Y-2.4`) tại tâm ngắm**, gây **sát thương vùng đúng 1 lần**, đứng cắm **`2.0s`** rồi mới tan. | `CRIT` + `DUST_PLUME` + `RIBBON_CRACK_DASHED` lan nhẹ quanh lưỡi cắm. | **`ImpactDebris(20)`** + **`R4.5–5.5` sâu `3` (`10s`)** + **`shakeNear(2.3f)`**. | Rít trời nặng → Rầm cắm đất → Vọng thép. |

### 4.1. Kịch Bản 3 Hồi Siêu Chi Tiết Cho 10 Chiêu Cuối Tiêu Biểu (Ultimate Storyboard)

| Chiêu Cuối | Tổng thời lượng | Hồi 1 — Mở màn & Lặng (`0→t1`) | Hồi 2 — Đỉnh & Giáng đòn (`t1→t2`) | Hồi 3 — Dư ảnh & Hoàn nguyên (`t2→end`) | Hố nổ / Shake |
|---|---|---|---|---|---|
| **Nhật Viêm** (`sol_hoa`) | `120t` (`6.0s`) | `0–45t`: `viem_de` nở `6→20b` trên trời + `SteeredMote` cam; `45–50t`: `silence_drop` | `50–80t`: lao chéo xuống điểm ngắm, đuôi `FLAME` + `fire_flame_ribbon` | `80–120t`: 2 tầng `shockwave_ring` + 8 cột lửa mảnh + tro rơi | **`R6.5–8`, sâu `3–4`, liền `10s`** · `shake(2.4f)` |
| **Thiên Lôi** (`sol_loi`) | `140t` (`7.0s`) | `0–35t`: `may_giong_thien_loi` R16 dâng tối ở `Y+14`, chớp nhá đáy mây | `35–115t`: `14–22` tia `lightning_core` giáng dồn dập (`ELECTRIC_SPARK`) | `115–140t`: mây tan dần, tĩnh điện rơi chậm | Lõm `R1.5` sâu `1` mỗi 3 tia (`6s`) · `shake(1.6f)` |
| **Sóng Rút** (`sol_thuy`) | `110t` (`5.5s`) | `0–30t`: mặt đất sủi bọt 2 bên, 2 `song_than_3_tang` cao `10–12b` nhô lên | `30–74t`: 2 sóng lao đối xứng đập mạnh vào tâm caster + **`CLOUD`/`POOF` bọt biển** | `74–110t`: nước tan + dập lửa thật + bọt rơi | Không đào hố (`TempTerrain` dập lửa) · `shake(2.1f)` |
| **Đêm Trắng** (`sol_bang`) | `120t` (`6.0s`) | `0–44t`: sàn `packed_ice` lan R15 + 6 mũi `giao_bang_luc_giac` lơ lửng; `44–48t`: **lặng** | `48–80t`: **gai băng `6–9b` mọc đồng loạt** + `khoi_bang_giam` bọc từng mob | `80–120t`: sương `CLOUD` sát sàn + `SNOWFLAKE`; giữ băng `8–10s` rồi tan | Đóng băng R15 (`8–10s`) · `shake(1.8f)` |
| **Đoạn Giới** (`sol_cat_khong_gian`) | `140t` (`7.0s`) | `0–46t`: `vom_bao_do_doan_gioi` R16 khép lại; `46–52t`: `silence_drop` | `52–110t`: **36 lưỡi 2D `slash_cut_red` / `slash_cut_white` giao nhau 3D** trong vòm | `110–140t`: vòm nứt tan thành `MicroPixelFx` đỏ-đen-trắng | Không đào hố lớn · `shake(2.2f)` |
| **Thiên Thạch Giáng** (`sol_trong_luc`) | `120t` (`6.0s`) | `0–24t`: `vong_trong_luc_fujitora` + **nhấc `16–24` `manh_vo_dat` xoáy quanh caster** | `24–70t`: **`thien_thach_giang` `18–24b` lao từ `Y+95`** kéo đuôi lửa/khói dày | `70–120t`: 3 tầng `shockwave_ring` + `crack_dashed` + `ImpactDebris(28)` | **`R7.5–10`, sâu `4`, liền `12s`** · `shake(2.8f)` |
| **Cự Ảnh Nổ** (`sol_phan_than`) | `110t` (`5.5s`) | `0–30t`: clone khổng lồ `3.5–4b` phồng sáng cam-đỏ nhấp nháy | `30–60t`: **`loi_no_deidara`** bung đại cầu C4 + `EXPLOSION_EMITTER` + Pixel Dissolve | `60–110t`: cột khói trắng-cam bốc cao tan chậm | **`R6.5–8`, sâu `3–4`, liền `10s`** · `shake(2.2f)` |
| **Thiên La** (`sol_to_tuyen`) | `260t` (`13s`) | `0–32t`: 12 nan `long_chim_to` (`16–20b` × `30°`) dựng vòm `R16` từ đỉnh trời | `32–230t`: **thu hẹp từ từ `R16 → R4`**, chặn địch ra ngoài + đẩy ngược vào trong & cắt mép (`ICD 12t`, **không rải `cobweb`**) | `230–260t`: siết chốt ở `R4` rồi 12 nan tan thành tơ trắng | Không vướng `cobweb` · `shake(1.2f)` |
| **Tâm Bạo** (`sol_hat_nhan`) | `110t` (`5.5s`) | `0–42t`: vòng R20 + **`SteeredMote` hút về ngực**; `42–48t`: **`silence_drop` tuyệt đối** | `48–76t`: `tam_bao_core` bung **1 sóng bán cầu 360° R20** (`shockwave_ring`) | `76–110t`: tro lam-bạc ngoài biên rơi chậm (không gây damage thứ 2) | **Vòng khuyên `R6–8` (giữ sàn `2.5b`), sâu `2`, liền `10s`** · `shake(2.4f)` |
| **Cự Kiếm Giáng Lâm** (`sol_kiem_linh`) | `110t` (`5.5s`) | `0–28t`: vòng báo R16 + bóng `cu_kiem_giang_lam` trên đỉnh trời (`Y+28`) **tại tâm ngắm `≤22b`** | `28–50t`: **kiếm `20–24b` lao cắm sâu `-2.5b` xuống đất** + `ImpactDebris(20)` | `50–110t`: **đứng cắm sừng sững `2.0s`** rồi tan dần thành hạt thép-lam | **`R4.5–5.5`, sâu `3`, liền `10s`** · `shake(2.3f)` |

---

## 5. ĐẶC TẢ THỨC TỈNH CẬN TỬ (`AwakenClientFx.java`)
- **4 pha gọn ~1 giây (KHÔNG khóa điều khiển, KHÔNG chớp trắng toàn màn, KHÔNG hộp xám HUD trống, KHÔNG sticker 2D hoạt hình):**
  1. **0.00–0.20s:** Âm thanh quanh tai hụt xuống.
  2. **0.20–0.50s:** 1 nhịp tim trầm + vignette tối nhẹ ở mép màn hình.
  3. **0.50–0.85s:** **`SteeredMote`** xoáy hút hạt quanh chân vào ngực theo màu chủ đạo của bộ vừa nhận + hiện thoáng model đại diện `SolBlockModel` ngay sau vai/trước mặt (đủ nhỏ, không che tâm ngắm).
  4. **0.85–1.00s:** Tiếng bật riêng đặc trưng của bộ vừa nhận → tên bộ hiện nhỏ gọn phía dưới sau khi nhịp bộc phát kết thúc.
- **Model đại diện thức tỉnh của `sol_to_tuyen`:** dùng `mui_kim_xa_to` (đã cập nhật).

---

## 6. BẢN ĐỒ TỆP MÃ NGUỒN & CHECKLIST NGHIỆM THU CHO CODEX

| Việc cần làm | Tệp mã nguồn đích |
|---|---|
| Render dual-pass Blockbench (giữ `RenderType.eyes`) | `Eclipse/magic/SolBlockModel.java` |
| Engine Ribbon / Debris / SteeredMote / Shake / ElementBurst | `Eclipse/magic/SolVfxEngine.java` |
| Render 8 bộ Tự nhiên + Siêu nhiên + 3 Hóa Thú | `Eclipse/magic/NaturalPowersRenderer.java` |
| Render Cắt Không Gian (`DRAG`, `Lưới Rạn`, `Đoạn Giới`) | `Eclipse/magic/CutSpaceRenderer.java` |
| Render Trọng Lực (`Thiên Thạch Giáng`, `Bệ Đá`) | `Eclipse/magic/GravityRenderer.java` |
| Render 3 bộ V3 (`Cự Thể`, `Hạt Nhân`, `Kiếm Linh`) | `Eclipse/magic/V3PowersRenderer.java` |
| Render `SolCloneEntity` & `SolSpiritEntity` (`2.05b`/`2.45b`) | `Eclipse/magic/CompanionRenderer.java` |
| Render Kiếm Linh cầm tay + đồng bộ Epic Fight `tachi` | `Eclipse/magic/BladeItem.java`, `Eclipse/resources/data/solrpg/capabilities/weapons/kiem_linh_sword.json`, `Eclipse/resources/assets/solrpg/item_skins/kiem_linh_sword.json` |
| Render Thức Tỉnh Cận Tử | `Eclipse/magic/AwakenClientFx.java` |
| Pipeline đóng gói 36 model + 4 ribbon | `Eclipse/magic/pack_v2_assets.py` |

**Checklist nghiệm thu 5 bước (CHỈ chạy trên sandbox `Eclipse/__pycache__/solmagic_v8_test/`, KHÔNG đụng save/profile chính):**
1. **Kiểm màu & emissive:** `kiem_linh_cam_tay`, `ho_linh_stand`, `hoa_cau`, `viem_de`, `cu_kiem_giang_lam` phải giữ nguyên màu thép/bạc/lam/cam sắc nét (KHÔNG đen sì cả ban ngày lẫn ban đêm).
2. **Kiểm 3 bản vá:** `vo_kim` thấp hơn tầm mắt + khe trước mặt ±40° + ẩn ở góc 1; `khoi_bang_giam` nhìn rõ mob bên trong; `long_chim_to` đủ 12 nan đều 30° & `Xạ Tơ` bắn `mui_kim_xa_to`.
3. **Kiểm 4 mod học hỏi:** Sóng thần `song_than_3_tang` có bọt `CLOUD`/`POOF`, `cu_kiem_giang_lam`/`thien_thach_giang`/`cot_da_bazan` có `ImpactDebris` đất đá văng lên + `ScreenShake`, `Lôi`/`Cắt KG` dùng ribbon mảnh sắc.
4. **Kiểm `Epic Fight` & Standalone:** Chơi lẻ không Epic Fight không crash; bật Epic Fight thì `kiem_linh_sword` dùng moveset `tachi` + trail lam-bạc.
5. **Kiểm `Low FX` & `Shader Off`:** Giảm hạt/tắt shake đúng quy định, biên hitbox thật không đổi, không phá block vĩnh viễn sau khi `TempTerrainManager` hoàn nguyên.


---

### 6.5. Kinh Tế Mana & Bảng Cân Bằng DMG / Mana / CD (Đã Chốt & Áp Vào Code)
- **Công thức `SolPlayerMagic.java`:**
  - `manaMax = 150 + (rpgLevel × 3) + (mindPoints × 8) + raceBonus` *(Lv1 ≈ `153`, Lv15 + 10 Mind ≈ `275`, Lv30 + 20 Mind ≈ `400+`; Lv30 không cộng Mind vẫn có `240`)*
  - `manaRegenPerSec = (9 + mindPoints × 0.5) × (raceBonus >= 55 ? 1.5 : 1.0)`
  - `REGEN_DELAY_TICKS = 30` (`1.5s`)
- **Khung `Base DMG | Mana | CD` (áp trong `registry.json` — KHÔNG tự ý hạ về giá cũ):**
  - **Ô 1 (`Lv0`):** **`7–9 DMG`** · **`M14–18`** · `1.8–2.5s`
  - **Ô 2 (`Lv4–7`):** **`11–15 DMG`** · **`M24–34`** · `4.5–6.5s`
  - **Ô 3 (`Lv8–14`):** **`15–21 DMG`** *(chiêu gây DMG/`DRAG`)* hoặc cơ động/khiên `8–10s` · **`M36–48`** *(duy trì/bay: `M20–24 + 10–12/s`)* · `6–10s` *(khiên `14–16s`)*
  - **Ô 4 (`Lv15–22`):** **`22–32 DMG`** *(Trảm Trực Tâm: `14 True DMG`, trần `12%` HP Boss)* · **`M54–68`** · `12–16s`
  - **Ô 5 (`Lv23–30`, Ultimate):** **`42–54 DMG`** *(Mốc III tụ đầy: **`68–85 DMG`**, thực tế Lv30 `105–155` / M3 `170–210` trước giáp, **trần tối đa `18%` Max HP Boss**)* · **`M95–120`** · `35–48s`
  - **Hóa Thú (`ON/OFF`):** **`M50 + 6–8/s`** · `20s` *(sau khi tắt)*
- **Điểm neo kiểm chứng:** `Đoạn Giới: M115 / 900t (45s)` · `Thiên Thạch Giáng: M120 / 960t (48s)` · `Tâm Bạo: M120 / 960t (48s)` · `Cự Kiếm Giáng Lâm: M115 / 900t (45s)` · `Trảm Trực Tâm: M45 / 220t (11s)`.
