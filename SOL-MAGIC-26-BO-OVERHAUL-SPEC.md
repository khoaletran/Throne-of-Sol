# SOL Magic — Đặc Tả Cải Tổ Toàn Diện 26 Bộ Thức Tỉnh (127 Chiêu & 26 Nội Tại)

> **Phiên bản tài liệu:** Overhaul Spec V1 (Hold-to-Charge + Progressive Growing Orbs + Real Entities + Hybrid Vanilla/Sharp VFX)  
> **Nền tảng đích:** Minecraft Java **1.21.1 / NeoForge 21.1.265** (chơi lẻ `solrpg.jar` 1 mod, không phụ thuộc `The Awakening`)  
> **Nguồn dữ liệu khớp 100%:** `Eclipse/resources/data/solrpg/solmagic/registry.json` (`26 powers, 127 skills, 26 passives`)

---

## 1. Kiến Trúc Cốt Lõi Chung Cho Toàn Bộ 26 Bộ

### 1.1. Hệ thống Giữ Phím Tụ Lực (`Hold-to-Charge C`) & Hình Khối Tụ Lực Đặc Trưng (`Signature Charge Shapes`)
Bỏ cơ chế *"bấm `C` bắn thẳng ngay lập tức"* và **cấm lặp lại mô-típ "quả cầu trên tay" cho nhiều bộ**. Toàn game chỉ giữ **3 chiêu dạng cầu/thiên thạch thật** (`Hỏa Cầu`, `Nhật Viêm`, `Thiên Thạch Giáng`); 23 bộ còn lại đều có **hình khối tụ lực 3D riêng biệt** theo đúng bản sắc nguyên tố/vũ khí (gai băng bọc tay, thương ánh sáng, roi sét giữa hai tay, khe rách dọc, mặt phẳng ép trọng lực, đĩa đồng hồ, rễ cây quấn tay, phễu xoáy nước, vòm nén tại chân, 6 mũi giáo băng lơ lửng, v.v.).

Mỗi chiêu thuộc đúng 1 trong **5 kiểu điều khiển chuẩn (`TAP` / `HOLD` / `DRAG` / `CHANGE` / `ON/OFF`)**:
- **`TAP` (Nhấn nhanh):** Bấm `C` ra đòn tức thời (chém nhanh, né, parry, bắn gọn).
- **`HOLD` (Giữ phím `C`):** Gồm 2 dạng:
  - **`HOLD (Tụ lực)`:** Giữ `C` qua **3 mốc rõ rệt**, hình khối đặc trưng của chiêu **phình to / dài ra / mở rộng / xếp tầng dần ngay trong thế giới 3D** theo thời gian giữ:
    - **Mốc 0 (Thả sớm `< 0.4s` / `8 tick`):** Quy mô `0.55×` — ra chiêu nhanh, tầm ngắn, ít sát thương.
    - **Mốc I (`0.4s` / `8 tick`):** Quy mô **`1.0×`** — hình khối hiện rõ đường viền, mảnh phụ xoay quanh.
    - **Mốc II (`1.0s` / `20 tick`):** Quy mô **`1.85×`** — tầng phụ thứ hai bật quanh tay/chân/đích ngắm, tiếng nén nâng cao độ rõ rệt, hình dạng/số tia chiêu nâng cấp.
    - **Mốc III (`1.8s` / `36 tick` — tối đa):** Quy mô **`2.6×`** — viền sáng căng nhẹ (không chớp trắng màn hình), vòng đất nứt/sóng kéo hạt co về tâm; **thả phím hoặc tự xả** ở `2.5s` (`50 tick`).
  - **`HOLD (Duy trì)`:** Giữ `C` xả tia/luồng/trận liên tục (tốn Mana theo tick), thả phím hoặc hết Mana thì ngắt mượt.
- **`DRAG` (Giữ `C` kéo từ điểm A → B rồi thả):** Bấm giữ `C` khóa **điểm A** tại vị trí tâm ngắm → lia chuột kéo **đường xem trước mảnh A → B** trong không gian 3D → thả `C` để **chém / kẻ ranh / căng dây / nối hai cực đúng đoạn A → B** (server kiểm giới hạn độ dài & tầm nhìn, không xuyên tường ngoài quy định).
- **`CHANGE` (Đổi pha / Tái kích hoạt 2 bước):** Bấm lần 1 tạo/đặt/bắt/chọn pha A → bấm lần 2 để chuyển pha B, kích nổ, ném trả, thu hồi, hoặc đổi luật/cực/vật liệu.
- **`ON/OFF` (Bật / Tắt duy trì):** Bấm `C` để bật trạng thái/vỏ/hóa thú/cự hóa (hao Mana duy trì nhẹ hoặc có thời hạn tối đa), bấm lại để tắt sớm an toàn (**không reset hồi chiêu**).

**Công thức nội suy độ lớn hình khối tụ lực (Client & Server đồng bộ):**
```text
progress   = clamp(chargeTicks / maxChargeTicks, 0.0, 1.0)
shapeScale = 0.35 + 2.25 * (1.0 - (1.0 - progress)^2.1)   // nở nhanh đầu, đầm dần về đỉnh
orbitSpeed = 1.0 + 3.5 * progress                          // mảnh phụ quay/dâng nhanh dần
sfxPitch   = 0.70 + 0.90 * progress                        // âm thanh nén vút cao dần
```

**Gói mạng bổ sung (`SolMagicNet.java`):**
| Payload | Hướng | Trường dữ liệu | Chức năng |
|---|---|---|---|
| `MagicChargeStartPayload` | C→S | `int slot` | Bắt đầu tụ lực; server kiểm level, cooldown, mana tối thiểu rồi mở `chargeSession`. |
| `MagicChargeStatePayload` | S→C (broadcast ≤96m) | `int caster, String powerId, byte slot, int chargeTicks, int maxTicks, byte tier, double ox, oy, oz` | Đồng bộ độ lớn quả cầu/vật thể đang tụ cho cả bản thân lẫn đồng đội nhìn thấy. |
| `MagicChargeReleasePayload` | C→S | `int slot` | Thả phím `C`; **server tự tính `tier` & `chargeTicks`** (không tin số do client gửi), trừ Mana và xả chiêu đúng quy mô. |
| `MagicChargeCancelPayload` | C↔S | `int caster, byte reason` | Hủy tụ lực khi bị ngắt/đổi slot/hết Mana/chết/mở GUI; hoàn 0 cooldown (trừ khi đã vào active). |
| `MagicDragReleasePayload` | C→S | `int slot, double ax, double ay, double az, double bx, double by, double bz` | Thả phím `C` cho chiêu **`DRAG`**; server kẹp độ dài tối đa, kiểm tầm nhìn và thực thi đòn đánh/kẻ ranh/nối cực dọc đoạn A → B. |
| `MagicCastPayload` (dùng sẵn cho `TAP` / `CHANGE` / `ON/OFF`) | C→S | `int slot` | Máy trạng thái phía **server** tự quyết định kích hoạt `TAP`, chuyển pha `CHANGE` (pha A ↔ pha B), hoặc bật/tắt `ON/OFF` (không reset cooldown). |

**Hiển thị tụ lực:**
- Quả cầu/hình khối tụ lực 3D **mọc trực tiếp ở bàn tay phải hoặc trên đầu** (nếu là ulti lớn), xoay liên tục, hút hạt từ mặt đất bay lên.
- Vòng cung mảnh quanh crosshair hiển thị đúng 3 khấc `Mốc I / II / III`.
- Tư thế tay (`SpellPose`) giơ lên/kéo về sau đúng động tác nén lực.
- **Bị ngắt khi tụ:** nhận đòn nặng ≥8 HP (trừ chiêu có giáp trụ), chết, đổi Dimension, hoặc tự bấm `Hủy` → quả cầu vỡ vụn tại chỗ thành bụi nhẹ.

---

### 1.2. Chính Sách Texture & Chuẩn VFX Đẹp (KHÔNG Ép Dùng Texture Block Vanilla)
> **Bài học từ 7 ảnh chụp bản Codex (CẤM lặp lại):**
> - **Lửa:** ép `fire_0` lên hình cầu → trông như **cái lồng sọt mây / bánh tầng sọc ngang** rất gớm.
> - **Sét:** thanh xanh dày bẻ góc 90° → trông như **ống nhựa xanh** chứ không phải tia sét.
> - **Nước:** tường phẳng xanh dán cục `prismarine` trên nóc → không ra dáng sóng nước.
> - **Vòng/vệt:** xếp hàng loạt đĩa tròn dẹt chồng lên nhau → lộ rõ đường cắt giả.
> - **Hộ Linh:** bị thu nhỏ quá mức (bé xíu trên đầu / sau lưng).

**Quy chuẩn mới (cái nào hợp mới dùng):**
| Nhóm | Texture / Cách dựng chuẩn | CẤM tuyệt đối |
|---|---|---|
| **Hiệu ứng phép thuật & năng lượng** (Lửa, Sét, Nước, Gió, Chém, Thời gian, Hạt Nhân, Kiếm Linh) | **Custom Smooth-Alpha Gradient / Custom Sharp Edge** kết hợp **`MicroPixelFx` siêu mịn (`0.04–0.12b`)** | **CẤM** bọc texture block vanilla lên cầu lửa, tia sét, sóng nước hay vòng chém. |
| **Lửa (`Hỏa`)** | Lõi sáng mềm **trắng-vàng → cam → đỏ** + dải lửa xoắn alpha mượt + hạt tàn hồng bay lên | Cấm xếp tầng block vuông thành "bánh kem" hay sọt mây. |
| **Sét (`Lôi`)** | Lõi trắng **cực mảnh `0.04–0.08b`** + hào quang xanh dịu + nhánh phụ nhọn tự nhiên | Cấm ống trụ vuông dày gãy khúc 90°. |
| **Nước (`Thủy`)** | **Phân tầng sóng cong 3D chữ C (3 lớp):** Chân sóng đậm sát đất (`0x164E8A`) → Thân sóng uốn cong 2–3 lớp lệch độ sâu (`0x2A82D6`) → Ngọn sóng cuộn đổ (`0x68D4F8 → 0xF0FAFF`) + **khói trắng (`CLOUD`/`POOF`) làm bọt biển** + giọt `MicroPixelFx` | Cấm dựng tường phẳng 90° hay dán cục `prismarine` vuông lên đỉnh sóng. |
| **Vòng & dải chém** | **Ribbon mesh liên tục** có fade alpha mượt hai đầu | Cấm xếp chuỗi hình tròn dẹt rời rạc chồng lên nhau. |
| **Địa hình thật (`TempTerrainManager`)** | **Chỉ dùng block vanilla** cho địa hình tạm thật (băng `packed_ice`, cỏ `grass_block`/cây `oak_log`, cột đá `deepslate`, thảm `sculk`, mạng `cobweb`) | Cấm kéo UV `0..1` cho quad lớn. |

**Công Thức Kết Hợp Đa Lớp (Custom Texture + Hạt Minecraft + `MicroPixelFx`):**
| Hệ | Lớp Custom / Hình Khối | Lớp Hạt Minecraft kết hợp | Lớp `MicroPixelFx` |
|---|---|---|---|
| **Thủy** | Dải sóng cong alpha mượt | **Khói trắng (`CLOUD` / `POOF`) làm bọt sóng** + `SPLASH` bắn tung | Giọt nước 3 sắc độ `0.05–0.11b` |
| **Hỏa** | Lõi gradient trắng-vàng → cam → đỏ | `FLAME` + khói nhẹ (`CAMPFIRE_COSY_SMOKE` / `LARGE_SMOKE` khi nổ) | Tàn hồng & tro bay xoắn ốc |
| **Băng** | Mũi giáo băng / gai băng thật | **Sương trắng (`CLOUD` sát sàn)** + `SNOWFLAKE` bay dày | Tinh thể sương `0.04–0.09b` |
| **Lôi** | Lõi sét trắng cực mảnh + nhánh phụ | `ELECTRIC_SPARK` + khói xém nhẹ điểm đánh | Tia tĩnh điện `3–5 tick` |
| **Gió** | Dải ribbon mỏng bán trong suốt | `GUST` + `CLOUD` cuộn vòng xoáy | Vệt bụi khí đọc hướng gió |
| **Bóng Tối** | Đầm lầy đen + thảm `sculk` | `SQUID_INK` + `SCULK_SOUL` sủi bọt kéo chìm | Hạt mực đen `0.05–0.10b` |
| **Cắt KG / Kiếm Linh** | Lưỡi chém sắc lõi đen viền trắng/đỏ | `CRIT` + `END_ROD` tóe dọc mép cắt | Mảnh không gian/thép `0.03–0.08b` |
| **Ánh Sáng / Khe Giờ** | Lăng kính / **dải số La Mã xanh ngọc** | `GLOW` + `END_ROD` trôi chậm | Bụi quang siêu mảnh |
| **Thạch / Trọng Lực** | Vết nứt **nét đứt** / thiên thạch đa diện | `BlockParticleOption` (bụi đúng loại đá) + `DUST_PLUME` | Mảnh sỏi nảy đất |
| **Phân Thân (Deidara)** | `SolCloneEntity` thật (skin/giáp/kiếm) | `EXPLOSION` + khói trắng/cam dày khi kích nổ | **Pixel Dissolve** vỡ đúng dáng người |

#### 1.2.1. Hệ Thống Hạt Micro-Pixel / Micro-Voxel Siêu Nhỏ (`MicroPixelFx.java`)
Học theo cảm giác chi tiết sắc nét của hiệu ứng nước dạng hạt nhỏ li ti (tự viết mới 100%, không sao chép code/asset từ `The Awakening`):
- **Bản chất:** Thay vì vẽ 1 tấm quad khổng lồ mờ nhòe, dựng dòng **hạt micro-cube / pixel vuông siêu nhỏ `0.04 – 0.12 block`** gom chung trong **1 draw call (`BufferBuilder`)** để mượt FPS.
- **Giới hạn hiệu năng:** Tối đa `1.200` hạt sống cùng lúc, cull ngoài `48m`, tự giảm `65%` mật độ ở **Low FX** nhưng **không đổi biên vùng hit**.
- **Chuyển động vật lý nhẹ:** Có trọng lực, lực kéo hướng tâm (khi tụ lực), xoắn ốc (lốc/xoáy nước) và nảy nhẹ mặt đất (bọt nước/vụn đá).

| Nguyên tố | Công thức Micro-Pixel siêu nhỏ (`0.03 – 0.12 block`) |
|---|---|
| **Thủy** | Chùm **3 sắc độ giọt nước** (lam đậm `0x1F66B8` → xanh ngọc `0x4EB8F0` → bọt trắng `0xE8F8FF`, cỡ `0.05–0.11b`) bắn cuộn dọc `Roi Triều`, `Hồi Lưu`, `Sóng Rút`, rơi theo trọng lực và nảy nhẹ mặt đất. |
| **Băng** | Tinh thể sương `0.04–0.09b` lơ lửng dày quanh các **cột gai băng `packed_ice`** và mob bị đóng băng trong `Đêm Trắng`. |
| **Hỏa** | Tia than hồng & tro `0.04–0.10b` xoắn ốc bay ngược lên quanh `Hỏa Cầu`, `Hỏa Quyền` và `Nhật Viêm`. |
| **Lôi** | Tia chớp tĩnh điện siêu mảnh sống ngắn `3–5 tick` nhấp nháy dọc theo các nhánh sét zig-zag. |
| **Gió** | Vệt bụi khí mảnh chạy xoắn ốc theo luồng gió của `Mắt Xoáy` / `Bão Chéo` (giúp đọc hướng gió rõ mà không che màn). |
| **Cắt Không Gian / Kiếm Linh** | Mảnh không gian & vụn thép siêu bén `0.03–0.08b` bắn dọc theo mép mỗi đường chém cong. |
| **Phân Thân / Hộ Linh** | **Hiệu ứng Tan Rã Pixel (`Pixel Dissolve`):** clone & hộ linh kết tụ từ đám mây micro-pixel và vỡ tan thành từng hạt vuông nhỏ đúng dáng người khi hết giờ/bị hạ. |

---

### 1.3. Thực Thể Sống Thật (Thay thế "tọa độ vô hình")
1. **`SolCloneEntity` (dành cho `sol_phan_than`):**
   - Kế thừa `PathfinderMob`, lưu `ownerUuid`, `cloneSlot`, `ttlTicks`, `mode` (`ATTACK` / `FLANK` / `ORBIT` / `DECOY`).
   - **Render:** Dùng chính **skin (`AbstractClientPlayer.getSkin()`), giáp đang mặc và vũ khí trên tay** của chủ nhân, phủ một lớp rim bán trong suốt màu bạc-lam (`0x88B8D8FF`) để phân biệt đồng đội/kẻ địch không bị nhầm.
   - **AI thật:** Tự đuổi mục tiêu gần nhất / mục tiêu chủ nhân đang đánh, vung tay chém cận chiến gây sát thương thật (theo `abilityPower`), hút aggro quái trong 8m, nổ khói + mảnh kính/băng khi hết HP hoặc bị chủ nhân kích nổ.
   - **An toàn:** Không rơi đồ, tự biến mất khi chủ nhân chết/thoát/đổi dimension, giới hạn tối đa **6 phân thân/người chơi** để tránh lag.
2. **`SolSpiritEntity` (dành cho `sol_ho_linh`):**
   - Thực thể hộ vệ **tỷ lệ lớn uy nghiêm ngang tầm Stand**: cao **`1.8 – 2.2 block`** khi bay cạnh vai chủ nhân (`Gọi Linh`), và **`2.2 – 2.6 block`** khi đứng giữ vị trí (`Giữ Chốt`). **CẤM thu nhỏ thành mô hình bé xíu trên đầu hay sau lưng.**
   - Tự lao ra đánh phụ, giữ chốt vùng, chắn đòn trước ngực chủ nhân, đổi vị trí (`Hoán Linh`) và tan vào thân chủ nhân (`Hợp Linh`).

### 1.4. Hệ Thống Tác Động Môi Trường Thật Tự Hoàn Nguyên (`TempTerrainManager`)
Thay vì hiệu ứng chỉ trôi lơ lửng như hình chiếu ảo, nhiều chiêu sẽ **tương tác trực tiếp lên địa hình & môi trường Minecraft** thông qua `TempTerrainManager.java` (server-authoritative):
- **Lưu snapshot nguyên bản:** Mỗi block bị đổi sẽ lưu `(ResourceKey<Level>, BlockPos, originalState, expireTick, casterId)`.
- **An toàn tuyệt đối:**
  - **Không bao giờ** đè `BlockEntity` (rương, lò, biển hiệu, máy), `bedrock`, cổng Nether/End, block có hardness `< 0`, hoặc vùng protected.
  - **Không rơi đồ** nếu người chơi đào block tạm (chống farm vô hạn tài nguyên).
  - **Tự hoàn nguyên 100%** khi hết hạn (`5–10s`), chunk unload, hoặc khi server tắt/restart.

**Bảng tương tác môi trường có chọn lọc (CHỈ áp dụng cho các hệ tự nhiên gắn liền mặt đất — không ép mọi bộ phải đổi sàn):**
| Bộ | Chiêu áp dụng | Tác động môi trường thật (Tự hoàn nguyên) |
|---|---|---|
| **Băng** | `Lv27 Đêm Trắng` | **Lấy nhân vật làm tâm**, đóng băng mặt đất thành vòng tròn R15 bằng `packed_ice` / `blue_ice` / `snow`, mọc **các cột gai băng 3D nhiều block** và **đóng băng mọi sinh vật trong vùng** rồi tự trả về nguyên trạng sau 8–10s. |
| **Mộc** | `Lv5 Rễ Neo`, `Lv26 Rừng Thức` | Trải **thảm cỏ/rêu (`grass_block` + `moss_block` + `flowering_azalea`)** & mọc **trụ `oak_log`, tán `oak_leaves` thật** — **vừa trói/đánh địch vừa hồi HP cho đồng đội** trong 8s rồi thu về đất. |
| **Thạch** | `Lv5 Trụ Bazan`, `Lv24 Địa Thành` | Đẩy **trụ `deepslate`/`basalt` & tường đá thật** (đứng lên được, chắn tên/đòn) tạm 7s rồi ép sập hoàn nguyên. |
| **Bóng Tối** | `Lv29 Nhật Thực` | Lan **thảm `sculk` thật** bám sàn R14 trong 7s để caster lướt bóng xuất hiện sau lưng địch, rồi rút sạch. |
| **Thủy** | `Lv23 Sóng Rút` | **Dập tắt lửa thật** trên đường sóng đi qua, để lại vũng nước nông tạm rồi rút về. |
| **Tơ Tuyến** | `Lv11 Lưới Tơ`, `Lv28 Thiên La` | Đặt **mạng `cobweb` thật** giữa không trung giữ chân quái rồi tự tan sau 5s. |

*(Các bộ còn lại như **Hỏa, Lôi, Ánh Sáng, Gió, Cắt Không Gian, Trọng Lực, Khe Giờ, Dịch Chuyển, Phân Thân, Hộ Linh, 3 Hóa Thú, và 7 bộ V3** KHÔNG ép đổi sàn block — tập trung hoàn toàn vào cơ chế chiến đấu độc bản của riêng mình.)*

### 1.5. Cơ Chế Độc Bản & Nhịp Hoành Tráng Chiêu Cuối (`1.8s – 3.5s`)
> **Nguyên tắc thiết kế (học tinh thần sáng tạo của anime, tự thiết kế 100% nguyên bản):** Không lặp công thức "một vòng tròn + một lớp sàn + một cú nổ". Mỗi bộ có **luật chơi riêng**:
> **Quy tắc tâm khu vực:** Mọi **chiêu khu vực / lãnh địa / bão / lồng / vòng ảnh hưởng** đều lấy **vị trí người dùng lúc tung làm tâm cố định** (không tự gây sát thương lên bản thân; không đi theo người chơi trừ khi chiêu ghi rõ). Các chiêu **ném/giáng tầm xa có chủ đích** (`Hỏa Cầu`, `Thiên Thạch Giáng`, `Quầng Xạ`) vẫn ngắm theo điểm nhìn.

- **Hỏa (`Nhật Viêm`):** Tụ đại cầu lửa/mặt trời trên cao trong `2.8s` rồi lao chéo xuống nổ áp suất.
- **Lôi (`Thiên Lôi`):** Kéo **bầu trời mây giông tối** rộng R16 trên cao, **sấm sét đa nhánh đánh liên tục suốt `5s`** (địch trong nước/mưa dẫn điện gấp đôi tầm).
- **Thủy (`Sóng Rút`):** Sóng 2 chiều — đẩy phăng ra xa rồi **dòng nước rút ngược** kéo gom về giữa.
- **Ánh Sáng (`Hội Tụ`):** **Bắn bật gương** (`Tách Quang` phản xạ qua `Màn Quang`) + cột quang trụ từ 3 vòng hào quang trên trời xóa debuff đồng đội.
- **Gió (`Bão Chéo`):** Vừa hất cắt địch bằng 2 lưỡi gió chữ X vừa nâng đồng đội lướt nhẹ trên không.
- **Cắt Không Gian (`Đoạn Giới`):** **Kéo chuột `DRAG` A→B để chém** (`Khe Gãy`), mưa vết cắt sắc rời từ trời (`Lưới Rạn`), và vòm bão đỏ 36 nhát cắt giao nhau (`Đoạn Giới`).
- **Trọng Lực (`Thiên Thạch Giáng`):** Đĩa ép phẳng, hút gom, đảo chiều rơi đập đất, và thiên thạch đa diện `Ø14` lao từ trời.
- **Khe Giờ (`Nhịp Kép`):** **Đóng băng đạn**, tua ngược vị trí cá nhân (`Quay Về`), và **cộng dồn lặp lại toàn bộ sát thương 5s** thành 1 đợt vang dội thứ hai.
- **Dịch Chuyển (`Tam Điểm Liên Trảm`):** **Vỗ tay hoán vị** (`Ảnh Trả`), bóng xem trước điểm đáp (`Nháy Bước`), và chớp 3 nhát chữ Z liên hoàn.
- **Phân Thân (`Bách Ảnh`):** **6 thực thể clone thật** (skin/giáp/vũ khí chủ nhân), tự đánh gọng kìm, đổi vị trí, kích nổ.
- **Hộ Linh (`Hợp Linh`):** **Linh thể đồng hành thật** (kể cả tự đánh phụ, chắn đòn trước ngực, hoán vị, và hợp thể cường hóa).
- **7 Bộ V3:** Cự hóa người thật (`Cự Thể`), nén–lặng–sóng bán cầu cố định tại chân (`Hạt Nhân`), 1 thanh kiếm thật duy nhất + mưa kiếm ảnh (`Kiếm Linh`), bẻ đường kim qua 2 cực (`Từ Cực`), đổi chất Gỗ/Sắt/Kính (`Dị Chất`), sân 3 cửa luật + 1 cửa an toàn (`Luật Ấn`), hoãn nợ HP lưu NBT (`Dời Nợ`).

### 1.6. Hệ Thống Mastery (0 → 50), Cắt Giảm Tụ Lực & Tăng Thời Lượng Bảo Vệ
1. **Mastery (0 → 50, lưu NBT theo từng bộ trong `SolPlayerMagic`, KHÔNG khóa mở chiêu):**
   - Tăng điểm Mastery khi dùng chiêu trúng đích và hạ mục tiêu bằng bộ đang trang bị.
   - Mastery cao tăng thực chất **sức mạnh & cảm giác chiêu**:
     - **Sát thương:** `+0%` (Lv0) → **`+45%`** (Lv50)
     - **Kích thước / Bán kính / Tầm lướt:** `+0%` (Lv0) → **`+50%`** (Lv50) *(ví dụ `Khe Giờ · Dấu Giờ` vòng to hơn rõ rệt; `Dịch Chuyển · Nháy Bước` nhảy `6m → 18m`)*
     - **Thời gian hiệu lực:** `+0%` (Lv0) → **`+40%`** (Lv50)
2. **Giảm mạnh số chiêu `HOLD (Tụ lực)` (cắt bớt tụ lực dư thừa ở các chiêu 1–3):**
   - **Chỉ giữ `HOLD (Tụ lực)`** cho những chiêu thật sự đáng gồng (chủ yếu chiêu 4/5 như `Hỏa Cầu`, `Nhật Viêm`, `Thiên Lôi`, `Sóng Rút`, `Nhật Thực`, `Đêm Trắng`, `Đoạn Giới`, `Thiên Thạch Giáng`, `Tâm Bạo`, `Kiếm Trận`, `Thiên La`...).
   - Các chiêu cơ bản & combo chuyển về **`TAP` nhanh gọn**, **`HOLD (Duy trì)`**, **`ON/OFF`**, **`CHANGE`** hoặc **`DRAG`**.
3. **Tăng thời lượng chiêu bảo vệ:**
   - Nâng các chiêu khiên/vỏ/phòng thủ (`Màng Nước`, `Vỏ Gỗ`, `Bám Đất`, `Che Chủ`, `Vỏ Kìm`, `Vành Từ`, `Đổi Vỏ`) từ `2–4s` lên **`8s – 12s`** (hoặc **`ON/OFF` hao Mana/giây**).

---

## 2. Đặc Tả Chi Tiết Toàn Bộ 26 Bộ (127 Chiêu & 26 Nội Tại)

---

### 01 · Hỏa (`sol_hoa`) — Nội tại: **Da Tro** *(CHỈ dùng Lửa — tách hẳn khỏi bộ Dung Nham/Lava sau này)*
*Texture chính:* **Vanilla** `block/fire_0.png`, `block/fire_1.png` (lấy đúng frame từ `BLOCK_ATLAS`) + **Custom Sharp** lõi lửa trắng-cam & hạt tàn lửa micro-pixel. *(**CẤM** dùng `block/magma.png` và `block/lava_still.png` cho Hỏa — để dành riêng cho bộ **Lava / Dung Nham** tương lai.)*

| Cấp / Chiêu | Kiểu | Mana / CD | Tụ lực & Độ lớn quả cầu (`scale`) | Cơ chế, Giới hạn & VFX 3D 4 tầng | SFX 3 nhịp |
|---|---|---|---|---|---|
| **Lv0 Hỏa Đạn** | `TAP` | `12` / `45t` | Ra ngay (đốm lửa dẹt kéo đuôi). | Bắn nhanh đốm lửa bay cong nhẹ, nổ tia lửa & tàn hồng micro-pixel R2 + cháy ngắn 1.5s. | Xẹt lửa → Bụp cháy → Xì khói. |
| **Lv5 Hỏa Quyền** | `TAP` | `20` / `90t` | Ra ngay (găng ngọn lửa `fire_0`/`fire_1` khóa nhanh quanh nắm đấm). | Đấm thẳng tạo sóng lửa hình nón 3D đẩy lùi `5m` + cháy 2s. | Hú gió nóng → Nện trầm nổ lửa → Rào rạt than. |
| **Lv10 Hỏa Bộ** | `TAP` | `28` / `140t` | Ra ngay. | Lướt nhanh 7m về trước, để lại dải tường lửa mảnh 3D cao 1.2b dưới chân trong 3s đốt kẻ đuổi theo. | Phực cháy → Rít gió → Lửa liếm nền. |
| **Lv17 Hỏa Cầu** | `HOLD (Tụ lực)` | `40` / `220t` | Giữ `0.4–1.8s`: **đại hỏa cầu lửa thuần (`fire_0`/`fire_1` + lõi cam-trắng, `0.8 → 3.2b`)** nổi trên lòng bàn tay, có vòng nhiệt xoay quanh. | Bay vòng cung nảy đất 1 nhịp rồi nổ lớn (Mốc I R3.5 → Mốc II R5 → Mốc III R6.8). Không phá block, không dùng `magma`. | Ù nhiệt sâu dần → Nổ ầm → Rơi tàn hồng. |
| **Lv24 Nhật Viêm** | `HOLD (Tụ lực)` | `55` / `480t` | **Sân khấu Bầu Trời `2.8s` (không trải sàn giả lúc gồng):** tụ **đại cầu lửa / mặt trời lửa thuần (`fire_0`/`fire_1` + lõi trắng-cam, `1.5 → 6.5b`)** lớn dần trên đầu rồi kéo vệt lửa lao xuống điểm ngắm. | **Chỉ nổ tại điểm va chạm:** 2 tầng sóng áp suất + 8 cột lửa mảnh vút lên, bốc hơi nước bề mặt & để lại vết sém nhỏ tại đúng tâm nổ (tự tan sau 5s). Không tự trúng, không phá block thật. | Chuông nhiệt trầm → Đại bùng → Rừng tro rơi. |

---

### 02 · Lôi (`sol_loi`) — Nội tại: **Tiếp Địa**
*Texture chính:* **Custom Sharp** tia sét zig-zag lõi trắng viền xanh điện + **Vanilla** `block/light_blue_stained_glass.png`.

| Cấp / Chiêu | Kiểu | Mana / CD | Tụ lực & Độ lớn quả cầu (`scale`) | Cơ chế, Giới hạn & VFX 3D 4 tầng | SFX 3 nhịp |
|---|---|---|---|---|---|
| **Lv0 Điện Châm** | `TAP` | `12` / `45t` | Ra ngay. | Phóng **tia sét gãy khúc zig-zag 3D nhiều nhánh** (bỏ đường thẳng đơn điệu), giật khựng ngắn 0.2s. | Tách điện → Bụp sét ngắn → Rè tĩnh điện. |
| **Lv4 Lôi Giáng** | `TAP` | `20` / `90t` | Ra ngay. | Đánh dấu nhanh rồi giáng 1 cột sét đa nhánh từ trời xuống điểm ngắm (kích hoạt dẫn điện nếu địch ướt). | Rè điện → Sấm gầm → Ù tai ngắn. |
| **Lv11 Thiểm Bộ** | `TAP` | `28` / `140t` | Ra ngay. | Lướt chớp 8m để lại vệt tia điện zig-zag 3D tồn tại 0.6s gây sát thương kẻ cắt ngang. | Vút chớp → Tách → Rè tan. |
| **Lv19 Liên Lôi** | `HOLD (Tụ lực)` | `40` / `220t` | Giữ `0.4–1.6s`: **roi sét zig-zag nhảy lách tách giữa hai bàn tay** đang kéo rộng dần. | Sét nhảy chuỗi qua mục tiêu (Mốc I: 3 mục tiêu / Mốc II: 5 / Mốc III: 7 mục tiêu trong 10m), mỗi nhịp vẽ nhánh sét nối thật giữa 2 mob. | Tích điện → Liên thanh tách-tách → Tắt lụi. |
| **Lv27 Thiên Lôi** | `HOLD (Tụ lực)` | `55` / `480t` | **Sân khấu Bầu Trời `2.6s` (lấy người dùng làm tâm, không trải sàn giả):** kéo kín **bầu trời mây giông tối rộng lớn (`R16`)** trên đầu người dùng, chớp nhá liên hồi bên trong đáy mây. | **Sấm đánh liên tục `5s`:** trút mưa **14–22 tia sét zig-zag đa nhánh** đánh dồn dập xuống vùng quanh tâm; mục tiêu đứng trong nước hoặc trời mưa bị **dẫn điện nhảy sét gấp đôi tầm**. | Gầm mây xa → Loạt sấm rền liên hồi → Mưa tĩnh điện. |

---

### 03 · Thủy (`sol_thuy`) — Nội tại: **Thuận Dòng**
*Texture chính:* **Vanilla** `block/water_still.png`, `block/prismarine.png`, `block/snow.png` (bọt sóng).

| Cấp / Chiêu | Kiểu | Mana / CD | Tụ lực & Độ lớn quả cầu (`scale`) | Cơ chế, Giới hạn & VFX 3D 4 tầng | SFX 3 nhịp |
|---|---|---|---|---|---|
| **Lv0 Roi Triều** | `TAP` | `12` / `45t` | Ra ngay. | Quất **dải roi nước cong uốn lượn 3D** (không còn mũi tên thẳng), vẩy bọt `snow` và đẩy lệch mục tiêu. | Xối nước → Quất bộp → Giọt rơi. |
| **Lv4 Hồi Lưu** | `TAP` | `20` / `90t` | Ra ngay. | Đặt xoáy nước 3D phẳng nhiều vòng tại điểm ngắm kéo gom quái nhẹ về tâm (R4 → R6 theo Mastery). | Ục nước xoay → Hút xoáy → Sóng lặng. |
| **Lv9 Màng Nước** | `ON/OFF` | `28` / `140t` | Bật/tắt (kéo dài **`10s`**). | Bọc vòm nước `water_still` xoay quanh thân: giảm 35% sát thương đạn + dập lửa tức thì. | Nước dâng → Óng ánh → Vỡ bọt. |
| **Lv16 Triều Đảo** | `HOLD (Tụ lực)` | `40` / `220t` | Giữ `0.4–1.6s`: **vết nứt mặt đất sủi bọt nước nén** phồng nhẹ tại điểm ngắm. | Phụt **cột xoáy nước 3D cao 6–10b** hất tung quái lên trời kèm vòng bọt sóng bung rộng. | Ù lòng đất → Ào phun trào → Rơi mưa. |
| **Lv23 Sóng Rút** | `HOLD (Tụ lực)` | `55` / `480t` | **Nhịp hoành tráng `2.4s`:** mặt nước sủi bọt hai bên trái/phải dâng cao thành **2 sóng thần cong chữ C phân 3 tầng (phong cách Râu Trắng):** chân đậm sát đất → thân uốn cong nhiều lớp → ngọn cuộn đổ phủ **khói trắng (`CLOUD`/`POOF`) làm bọt biển** + mưa giọt `MicroPixelFx`. | **2 sóng thần đổ ập từ hai phía về phía bản thân/tâm**, va chạm dữ dội nghiền nát, hất tung toàn bộ địch ở giữa & dập tắt lửa thật (bản thân miễn bị cuốn). | Biển gầm đôi → Đổ ập va chạm → Bọt trắng tung. |

---

### 04 · Bóng Tối (`sol_bong_toi`) — Nội tại: **Ẩn Dạ**
*Texture chính:* **Vanilla** `block/sculk.png`, `block/black_concrete.png` + **Custom Sharp** viền tím sẫm.

| Cấp / Chiêu | Kiểu | Mana / CD | Tụ lực & Độ lớn quả cầu (`scale`) | Cơ chế, Giới hạn & VFX 3D 4 tầng | SFX 3 nhịp |
|---|---|---|---|---|---|
| **Lv0 Mực Đêm** | `TAP` | `12` / `45t` | Ra ngay. | Tạo **vũng bóng tối nhỏ** tại điểm ngắm làm mob **lún nhẹ & chậm** + rút sát thương ngắn. | Hút khí → Lún ẩm → Khẽ rít. |
| **Lv6 Bóng Mồi** | `TAP` | `20` / `90t` | Ra ngay. | Mở **hố đen nhỏ** dưới chân mob kéo gom quái vào giữa trong 2s rồi sập gây sát thương. | Lục bục tối → Hút sập → Tan. |
| **Lv13 Lẩn Bóng** | `ON/OFF` | `28` / `140t` | Bật/tắt (**`10s`** hoặc hết Mana). | Chìm nửa thân xuống bóng tối trên sàn: tăng tốc chạy, giảm 40% sát thương nhận & trượt qua quái nhỏ. | Chìm ẩm → Rít tối → Trồi lên. |
| **Lv21 Đoạt Ảnh** | `TAP` | `40` / `220t` | Ra ngay. | Bóng dưới chân kéo sập mạnh kẻ địch trong vùng **lún sâu xuống đất** (ghim cứng 2s + gây sát thương xuyên nhẹ). | Rì rầm trầm → Kéo sập → Co rút. |
| **Lv29 Nhật Thực** | `HOLD (Tụ lực)` | `55` / `480t` | **Nhịp hoành tráng `2.5s` (lấy người dùng làm tâm cố định):** thảm **`sculk` / đầm lầy đen** lan rộng R15 quanh chân caster. | **Vùng Lún Bóng 8s:** mọi sinh vật địch bên trong **bị lún dần xuống đất & nhận sát thương liên tục mỗi 0.5s** (boss chỉ lún chậm mạnh, không khóa phase). | Chuông tối → Đầm lầy rền → Lặng dần. |

---

### 05 · Ánh Sáng (`sol_anh_sang`) — Nội tại: **Rạng Mắt**
*Texture chính:* **Vanilla** `block/glowstone.png`, `block/gold_block.png` + **Custom Sharp** tia quang & lăng kính.

| Cấp / Chiêu | Kiểu | Mana / CD | Tụ lực & Độ lớn quả cầu (`scale`) | Cơ chế, Giới hạn & VFX 3D 4 tầng | SFX 3 nhịp |
|---|---|---|---|---|---|
| **Lv0 Tia Sớm** | `TAP` | `12` / `45t` | Ra ngay. | Bắn tia quang bén có vòng sáng nhỏ nở tại điểm chạm. | Chime ngắn → Vút → Lấp lánh. |
| **Lv4 Tách Quang** | `HOLD (Tụ lực)` | `20` / `90t` | Giữ `0.4–1.4s`: **lăng kính sáng 3D** xoay + nở dần trên tay (`0.4 → 1.4b`). | Thả bắn quạt tia sáng bén (Mốc I: 3 tia / Mốc II: 5 tia / Mốc III: 7 tia kèm phản xạ nhẹ tường). | Kính ngân → Tách chùm → Rung chuông. |
| **Lv9 Xuyên Quang** | `HOLD (Tụ lực)` | `28` / `140t` | Giữ `0.4–1.6s`: **thương ánh sáng thuôn dài 3D** kéo dài dần như giáo ném cạnh vai (`2.2b → 5.0b`). | Phóng **thương quang bén xuyên thẳng** hàng quái, dọc thân có 4–6 vòng nhẫn nở tuần tự. | Vút sáng → Xuyên giòn → Vọng. |
| **Lv17 Màn Quang** | `HOLD (Duy trì)` | `40` / `220t` | Giữ `C` (tối đa `2.5s`, **học Kizaru / Patry**). | **Mưa Ngọc Quang / Quang Kiếm:** nhảy vút lên không trung, hai tay rải **mưa hàng chục tia/lưỡi sáng bén diện rộng** xuống mặt đất quanh tâm ngắm. | Vút sáng → Mưa quang liên thanh → Vọng. |
| **Lv25 Hội Tụ** | `HOLD (Duy trì)` | `55` / `480t` | **Nhịp mở màn `2.2s` + giữ `C` (tối đa 4s):** **3 vòng hào quang đồng tâm xoay trên trời** thu hẹp dần rồi giáng cột quang trụ xuống điểm ngắm. | **Cơ chế phản chiếu & thanh tẩy:** `Tách Quang` bắn trúng `Màn Quang` sẽ **tách tia nảy tiếp**; cột quang trụ Ø4 vừa thiêu quái vừa **xóa hiệu ứng xấu (độc/chậm/yếu)** cho đồng đội trúng tia. | Ngân cao → Gầm quang → Hồi âm. |

---

### 06 · Băng (`sol_bang`) — Nội tại: **Máu Sương**
*Texture chính:* **Vanilla** `block/packed_ice.png`, `block/blue_ice.png`, `block/snow.png` + **Custom Sharp** mảnh băng sắc.

| Cấp / Chiêu | Kiểu | Mana / CD | Tụ lực & Độ lớn quả cầu (`scale`) | Cơ chế, Giới hạn & VFX 3D 4 tầng | SFX 3 nhịp |
|---|---|---|---|---|---|
| **Lv0 Mảnh Sương** | `TAP` | `12` / `45t` | Ra ngay. | Phóng quạt 3 **mảnh băng `blue_ice` 3D sắc cạnh** xoay bay nhanh. | Kết tinh → Vút → Lanh canh. |
| **Lv6 Hàn Phong** | `HOLD (Duy trì)` | `20` / `90t` | Giữ `C` (tối đa 3s): **luồng khí lạnh** + tinh thể tuyết phụt liên tục hình nón. | Tích lạnh dần trên mục tiêu (làm chậm tăng dần đến 60%), kết thúc nổ mảnh băng nhẹ. | Gió rít → Lách tách đóng băng → Lắng. |
| **Lv10 Trượt Băng** | `HOLD (Duy trì)` | `28` / `140t` | **Giữ `C` để lướt băng liên tục cho tới khi thả phím hoặc hết Mana.** | Có **hiệu ứng chân lạnh** (tinh thể sương micro-pixel & vệt `packed_ice` hiện dưới gót chân); lướt nhanh gấp đôi, đi qua quái làm chậm nhẹ. | Kéo băng → Lướt mượt liên tục → Dừng vụn. |
| **Lv18 Băng Toái** | `TAP` | `40` / `220t` | Ra ngay (khóa 1 mục tiêu đang ngắm). | **Đóng băng cứng 1 kẻ địch trong khối băng thật 1.4s → khối băng vỡ tung gây sát thương lớn** + bắn mảnh băng lan nhẹ xung quanh (boss bị bọc chậm mạnh rồi nổ vỡ). | Kết tinh keng → Nứt rạn → Vỡ ầm. |
| **Lv27 Đêm Trắng** | `HOLD (Tụ lực)` | `55` / `480t` | **Nhịp hoành tráng `2.4s` (lấy nhân vật làm tâm):** sàn băng `packed_ice`/`blue_ice`/`snow` lan tròn R15 trong `0.9s` → **6 mũi giáo băng lục giác** trồi lơ lửng thành vương miện → **0.2s tĩnh lặng** rồi đóng băng đồng loạt. | **Tác động môi trường thật (8–10s):** đóng băng mặt đất tròn R15 quanh người, **mọc các cột gai băng 3D nhiều block**, **đóng băng mọi sinh vật trong vùng** (bọc khối `ice` tạm + giữ chân/làm chậm mạnh; boss không bị khóa phase), và **caster được tăng tốc trượt băng trên sân nhà**. Tự tan hoàn nguyên sau 8–10s. | Gió rít cao → **Lặng** → Rầm đóng băng đồng loạt. |

---

### 07 · Gió (`sol_gio`) — Nội tại: **Nhẹ Gót**
*Texture chính:* **Custom Sharp** lưỡi liềm gió sắc + **Vanilla** `block/white_stained_glass.png`, `block/snow.png`.

| Cấp / Chiêu | Kiểu | Mana / CD | Tụ lực & Độ lớn quả cầu (`scale`) | Cơ chế, Giới hạn & VFX 3D 4 tầng | SFX 3 nhịp |
|---|---|---|---|---|---|
| **Lv0 Lưỡi Gió** | `TAP` | `12` / `45t` | Ra ngay. | Chém **lưỡi liềm gió cong 3D sắc** bay xoay nhanh về trước. | Xé gió → Vút → Tan. |
| **Lv4 Đổi Luồng** | `TAP` | `20` / `90t` | Ra ngay. | Quạt sóng khí 3D bán cầu bẻ hướng projectile đơn giản + đẩy bật quái áp sát. | Hút vào → Bung khí → Hết. |
| **Lv8 Phong Bộ** | `HOLD (Duy trì)` | `28` / `140t` | **Giữ `C` để BAY liên tục trên không** (hao Mana/giây, thả ra hạ cánh êm). | Luồng gió nâng dưới chân & hai vai, miễn sát thương rơi khi đang giữ hoặc vừa hạ cánh. | Vụt gió → Bay rít → Đáp êm. |
| **Lv15 Mắt Xoáy** | `TAP` | `40` / `220t` | Ra ngay. | Dựng **lốc xoáy 3D nhiều vòng xoắn** tại điểm ngắm hút & nâng quái lên không rồi thả rơi. | Rít gió → Lốc gào → Lắng. |
| **Lv23 Bão Chéo** | `HOLD (Tụ lực)` | `55` / `480t` | **Nhịp hoành tráng `2.0s`:** khóa tâm tại vị trí caster lúc tung (**KHÔNG đi theo người chơi**). | Tạo **1 vòng bão gió khổng lồ R14 cố định tại tâm** trong 6s — mọi mob bên trong bị **cuốn xoay vòng như trong bão** & nhận sát thương liên tục. | Hút bão → Bão gào xoáy tròn → Tan bụi. |

---

### 08 · Mộc (`sol_moc`) — Nội tại: **Dịu Gai**
*Texture chính:* **Vanilla** `block/oak_log.png`, `block/oak_leaves.png` + **Custom Sharp** gai gỗ.

| Cấp / Chiêu | Kiểu | Mana / CD | Tụ lực & Độ lớn quả cầu (`scale`) | Cơ chế, Giới hạn & VFX 3D 4 tầng | SFX 3 nhịp |
|---|---|---|---|---|---|
| **Lv0 Hạt Gai** | `TAP` | `12` / `45t` | Ra ngay. | Bắn 3 hạt gai bay nhẹ, chạm đất mọc bụi gai nhỏ làm chậm ngắn. | Lách tách → Bụp → Rào rạt. |
| **Lv5 Rễ Neo** | `TAP` | `20` / `90t` | Ra ngay. | **Rễ cây `oak_log` uốn lượn trồi từ đất** trói chân mob quanh điểm ngắm (tầm tăng theo Mastery). | Rắc rễ → Quấn chặt → Thì thào lá. |
| **Lv10 Vỏ Gỗ** | `ON/OFF` | `28` / `140t` | Bật/tắt (**`10s`**). | Bọc mảng vỏ gỗ quanh vai (+giáp nhẹ + hồi nhẹ HP theo từng nhịp lá xoay). | Gỗ khớp → Êm dịu → Rụng lá. |
| **Lv18 Ghép Cành** | `HOLD (Tụ lực)` | `40` / `220t` | Giữ `0.4–1.5s`: **nhành gai dài** vươn lớn dần trên cẳng tay phải. | Quất vòng cung ngang 180° hất gom quái về một phía. | Cót két → Quất vụt → Va lá. |
| **Lv26 Rừng Thức** | `HOLD (Tụ lực)` | `55` / `480t` | **Nhịp hoành tráng `2.4s`:** **thảm cỏ & rêu xanh (`grass_block` + `moss_block` + hoa `flowering_azalea`)** trải rộng dần từ chân caster ra vòng tròn R15 trong `0.9s` → trụ cây non & tán `oak_leaves` vươn cao dần (`1.5s`). | **Vùng 2 tác dụng (Vừa Đánh Địch Vừa Hồi Máu, 8s):** kẻ địch bước vào thảm cỏ bị **rễ cây `oak_log` & gai trồi lên trói chân + gây sát thương theo nhịp**; đồng thời **caster và đồng đội đứng trên thảm cỏ được hồi HP liên tục theo từng nhịp lá sáng + xóa độc nhẹ**. Tự hoàn nguyên sàn sau 8s. | Rầm đất → Hoa lá bung nở → Gió rừng êm dịu. |

---

### 09 · Thạch (`sol_thach`) — Nội tại: **Bám Nền**
*Texture chính:* **Vanilla** `block/stone.png`, `block/cobblestone.png`, `block/deepslate.png`.

| Cấp / Chiêu | Kiểu | Mana / CD | Tụ lực & Độ lớn quả cầu (`scale`) | Cơ chế, Giới hạn & VFX 3D 4 tầng | SFX 3 nhịp |
|---|---|---|---|---|---|
| **Lv0 Thạch Quyền** | `TAP` | `12` / `45t` | Ra ngay. | Đấm găng đá bắn tung mảnh `cobblestone` hình nón ngắn. | Đá cạ → Nện → Vụn rơi. |
| **Lv5 Trụ Bazan** | `TAP` | `20` / `90t` | Ra ngay. | Đẩy **trụ đá `deepslate` xiên** hất tung mob đứng gần điểm ngắm. | Rung nền → Rầm trồi → Đá lăn. |
| **Lv9 Bám Đất** | `ON/OFF` | `28` / `140t` | Bật/tắt (**`10s`**). | Trụ chân kháng đẩy lùi 70% + giảm sát thương ngắn kèm vòng đá quanh gót. | Dậm chắc → Keng trầm → Tan. |
| **Lv16 Dội Chấn** | `TAP` | `40` / `220t` | **Giữ nguyên chiêu 4 cũ.** | Dậm mạnh xuống sàn tạo **3 vòng sóng nứt đồng tâm** lan rộng (`R5 → R9.5`). | Rơi nặng → Oành → Đất rung. |
| **Lv24 Địa Thành** | `HOLD (Tụ lực)` | `55` / `480t` | **Nhịp hoành tráng `2.4s` (lấy người dùng làm tâm cố định).** | **Tạo 1 cột đá `deepslate` thật nâng bản thân vọt lên cao** (`5–8b`), sau đó tạo **ĐỘNG ĐẤT LIÊN TỤC 6s** gây sát thương lớn + **hiệu ứng vết nứt NÉT ĐỨT lan khắp khu vực R16** (tự hoàn nguyên cột đá khi hết giờ). | Rền đá → Nâng cột → Động đất liên hoàn. |

---

### 10 · Cắt Không Gian (`sol_cat_khong_gian`) — Nội tại: **Vết Rách Nông**
*Texture chính:* **Custom Sharp** `cut_v8` cực sắc (lõi đen tuyền + viền trắng/đỏ bén).

| Cấp / Chiêu | Kiểu | Mana / CD | Tụ lực & Độ lớn quả cầu (`scale`) | Cơ chế, Giới hạn & VFX 3D 4 tầng | SFX 3 nhịp |
|---|---|---|---|---|---|
| **Lv0 Vết Rạch** | `TAP` | `12` / `50t` | Ra ngay. | Chém cong 3D lõi đen viền trắng sắc lẹm + tia lạnh văng. | Kẽ nứt → Xoẹt bén → Khô. |
| **Lv7 Phân Tuyến** | `HOLD (Tụ lực)` | `22` / `100t` | Giữ `0.4–1.5s`: **khe cắt mảnh kéo dài dần** dọc đường ngắm (`6m → 16m`). | Thả ra bật tường rạch dọc sắc bén xẻ đôi mọi mục tiêu đứng trên tuyến. | Rít căng → Xé toạc → Tĩnh. |
| **Lv14 Khe Gãy** | `DRAG` | `38` / `180t` | **Giữ `C` khóa điểm A → kéo chuột sang điểm B** (hiện chỉ cắt trắng-đen mảnh dọc đường kéo, tối đa `14m`) → **thả `C`**. | **Chém toạc một nhát không gian cực sắc đúng đường A → B** mà người chơi tự vẽ, lõi đen tuyền viền trắng/đỏ sắc bén, đẩy lệch nhẹ & rơi mảnh vụn không gian micro-pixel. | Khóa điểm A → Kéo căng tiếng rít → Xoẹt toạc khô giòn. |
| **Lv22 Lưới Rạn** | `HOLD (Tụ lực)` | `50` / `260t` | Giữ `0.5–1.8s`: đánh dấu dần vòng điểm rơi trên trời (`R5 → R10`), hiện các đường chỉ báo mảnh dọc thẳng. | **Mưa 10–14 vết chém cực sắc giáng từ trên trời xuống giống hệt chiêu 1 (`Vết Rạch`)** — mỗi nhát là 1 lưỡi cắt rời rạc lõi đen viền trắng/đỏ bén ngót, dứt khoát kèm tia lạnh bắn ra (**TUYỆT ĐỐI không làm dải mờ chảy như nước**). | Khóa vùng → Loạt xoẹt-xoẹt rơi dứt khoát → Rơi mảnh lạnh. |
| **Lv30 Đoạn Giới** | `HOLD (Tụ lực)` | `30` / `560t` | **Nhịp hoành tráng `3.0s`:** **vòm bão đỏ & vòng ấn `domain_boundary`** đóng kín kèm 2 vòng chém ngược chiều → **0.25s lặng**. | Bung vòm bão đỏ 2 tầng + **36 lưỡi cắt 3D lõi đen viền trắng/đỏ giao nhau sắc lẹm** trong không trung + 16 khe nứt; giữ áp lực vùng 6s rồi tan sạch. | Tim trầm nén → **Lặng** → Xé không gian. |

---

### 11 · Trọng Lực (`sol_trong_luc`) — Nội tại: **Trọng Tâm**
*Texture chính:* **Vanilla** `block/crying_obsidian.png`, `block/cobblestone.png`, `block/magma.png` + **Custom Sharp** vòng áp suất.

| Cấp / Chiêu | Kiểu | Mana / CD | Tụ lực & Độ lớn quả cầu (`scale`) | Cơ chế, Giới hạn & VFX 3D 4 tầng | SFX 3 nhịp |
|---|---|---|---|---|---|
| **Lv0 Áp Trọng** | `TAP` | `12` / `45t` | Ra ngay. | Hạ nhanh tấm mặt phẳng ép ngang đè mục tiêu xuống đất (choáng ngắn khi Mastery cao). | Ù nặng → Nện trầm → Rạn. |
| **Lv6 Kéo Tâm** | `TAP` | `20` / `110t` | Ra ngay. | Mở vành đĩa phẳng xoáy ngang tại điểm ngắm giật gom mob về tâm (R5 → R9 theo Mastery). | Hút sâu → Bụp gom → Thả. |
| **Lv11 Bước Nhẹ** | `ON/OFF` | `18` / `80t` | **Bật/tắt (hao Mana/s).** | Tạo **1 bệ đất/đá thật lấy đúng chất liệu môi trường dưới chân** (cỏ/đá/cát/tuyết) nâng bản thân **bay lơ lửng**. | Nâng đá → Lơ lửng → Hạ êm. |
| **Lv20 Đảo Trọng** | `TAP` | `36` / `180t` | Ra ngay. | Hất vọt mob trong vùng lên 5–8b rồi đảo chiều đập sập xuống sàn. | Nâng rền → Đảo chiều → Rầm. |
| **Lv28 Thiên Thạch Giáng** | `HOLD (Tụ lực)` | `65` / `520t` | **Giữ `C` tụ lực càng lâu → TỐC ĐỘ bay xuống càng cao → SÁT THƯƠNG & VÙNG ẢNH HƯỞNG càng LỚN (`R8 → R18`).** | **Thả `C` ra mới có 1 quả thiên thạch (`crying_obsidian` + viền lửa `fire_0`) ở SIÊU XA trên trời lao xé gió xuống** điểm ngắm, nổ vòng sóng chấn động 3 tầng + hố đá nứt tạm (không phá block vĩnh viễn). | Rít trời siêu xa → Đại địa chấn → Tro rơi. |

---

### 12 · Khe Giờ (`sol_khe_gio`) — Nội tại: **Nhịp Sớm** *(Phong cách Julius Novachrono — Xanh ngọc + dải chữ số La Mã `XII · IV · X`)*
*Texture chính:* **Custom Sharp** dải số La Mã xoay + vòng thời gian xanh ngọc phát sáng nhẹ (như ảnh tham chiếu).

| Cấp / Chiêu | Kiểu | Mana / CD | Tụ lực & Độ lớn quả cầu (`scale`) | Cơ chế, Giới hạn & VFX 3D 4 tầng | SFX 3 nhịp |
|---|---|---|---|---|---|
| **Lv0 Dấu Giờ** | `TAP` | `12` / `45t` | Ra ngay (**theo tâm ngắm**). | Tạo **1 vòng thời gian nhỏ xanh ngọc tại TÂM NGẮM** (bán kính & thời lượng tăng theo Mastery, `R2.5 → R5.5`) nhốt chậm & ăn mòn sát thương bên trong. | Tích → Tắc → Ngân. |
| **Lv6 Trễ Nhịp** | `TAP` | `20` / `90t` | Ra ngay (**theo tâm ngắm**). | Bắn **tia thời gian ăn mòn** dọc tâm ngắm gây sát thương lão hóa nhanh & đóng băng mọi đạn bay ngang đường. | Vút ngọc → Khóa đạn → Tan. |
| **Lv13 Quay Về** | `CHANGE` | `28` / `140t` | **GIỮ NGUYÊN.** Pha 1 đặt neo / Pha 2 quay về. | Bấm 1 đặt mỏ neo thời gian (bóng mờ đứng lại); bấm 2 tua ngược về điểm neo & hồi nhẹ HP vừa mất trong 10s. | Khóa neo → Tua ngược → Khớp. |
| **Lv21 Khoảnh Ngưng** | `TAP` | `40` / `220t` | Ra ngay. | **Tăng tốc bản thân + đóng băng đạn bay xung quanh** trong 5s (địch áp sát bị làm chậm mạnh, **không khóa phase boss**). | Hút tiếng → Lặng 1 nhịp → Bung lại. |
| **Lv30 Nhịp Kép** | `HOLD (Tụ lực)` | `55` / `480t` | **Nhịp hoành tráng `2.4s`:** **đại vòng số La Mã xanh ngọc** bung rộng trên bầu trời quanh người dùng. | Làm chậm cực mạnh địch & đạn, hồi nhẹ HP/CD cho bản thân & đồng đội, kết thúc **lặp lại toàn bộ sát thương đã gây trong 5s**. | Chuông lớn → Tích tắc dồn → Hồi vang. |

---

### 13 · Dịch Chuyển (`sol_dich_chuyen`) — Nội tại: **Lệch Bước**
*Texture chính:* **Vanilla** `block/amethyst_block.png` + **Custom Sharp** vết xé lam-tím sắc.

| Cấp / Chiêu | Kiểu | Mana / CD | Tụ lực & Độ lớn quả cầu (`scale`) | Cơ chế, Giới hạn & VFX 3D 4 tầng | SFX 3 nhịp |
|---|---|---|---|---|---|
| **Lv0 Nháy Bước** | `TAP` | `12` / `45t` | **Ra ngay (`TAP`).** | Dịch chuyển tức thời theo hướng ngắm (**`6m → 18m` theo Mastery**) + **`+25%` sát thương đòn kế tiếp trong 2s**, không chui tường/lỗ trống. | Ngân lệch → Bụp → Khép khe. |
| **Lv5 Dấu Neo** | `CHANGE` | `20` / `90t` | Pha 1 đặt neo (tối đa 3 neo) / Pha 2 về neo. | Đặt ấn neo `amethyst`; khi biến về neo **nổ sóng không gian gây sát thương tại cả điểm đi và điểm đến**. | Cắm pha lê → Vút nổ → Tan. |
| **Lv12 Đột Kích Khe** | `TAP` | `28` / `140t` | Ra ngay. | Biến ra sau lưng mục tiêu (≤18m), **chém xuyên giáp + gài dấu nổ không gian trễ 0.8s**. | Xé khe → Xoẹt → Bụp trễ. |
| **Lv20 Ảnh Trả** | `TAP` | `40` / `220t` | Ra ngay (làm lại mạnh hơn). | **Dịch chuyển mục tiêu & mob trong R3 vút thẳng lên trời cao** (`14–22b`) rồi **ép rơi tăng tốc đập sàn nổ sóng va chạm lớn** (boss nặng hất thấp hơn). | Bụp lên → Rít ép rơi → Rầm đất. |
| **Lv29 Tam Điểm Liên Trảm** | `HOLD (Tụ lực)` | `55` / `480t` | Giữ `0.5–1.5s`: khóa tối đa 5 mục tiêu trong R16. | Chớp liên hoàn **5 nhát cắt không gian cực tốc**, kết thúc bằng **1 cú chém hạ đồng loạt sát thương cao** rồi đáp an toàn. | Tích pha → Xoẹt ×5 → Đại trảm. |

---

### 14 · Phân Thân (`sol_phan_than`) — Nội tại: **Dư Âm** *(Phong cách Deidara — Mở sẵn 2 chiêu ở Lv0)*
*Thực thể thật:* **`SolCloneEntity`** (mang **skin, giáp & vũ khí thật** của người chơi + viền sáng cam-đỏ khi sắp nổ).

| Cấp / Chiêu | Kiểu | Mana / CD | Tụ lực & Độ lớn quả cầu (`scale`) | Cơ chế, Giới hạn & VFX 3D 4 tầng | SFX 3 nhịp |
|---|---|---|---|---|---|
| **Lv0 Kích Nổ (Ô 1)** | `TAP` | `8` / `40t` | **Mở sẵn từ Lv0.** | **Kích nổ toàn bộ phân thân đang tồn tại** (bao gồm cả Phân Thân Khổng Lồ) kèm chuỗi nổ dây chuyền cách 0.2s & Pixel Dissolve siêu mịn. | Chốt tay → Bùm-Bùm → Khói tan. |
| **Lv0 Dư Thân (Ô 2)** | `TAP` | `12` / `45t` | **Mở sẵn từ Lv0.** | Gọi **1 phân thân thật** (tối đa 3 phân thân thường, cách camera ≥2.5m) tự chạy áp sát đánh cận chiến & hút aggro quái. | Tách thân → Bước đôi → Tan. |
| **Lv9 Giả Thế (Ô 3)** | `TAP` | `28` / `140t` | Ra ngay. | **Đổi vị trí thật** với phân thân gần nhất; **phân thân ở vị trí cũ tự phát nổ nhẹ**. | Lệch ảnh → Bụp khói → Đổi. |
| **Lv17 Tam Ảnh (Ô 4)** | `TAP` | `40` / `220t` | Ra ngay. | Gọi đồng loạt **3 phân thân thật** dàn vòng cung bao vây mục tiêu. | Xoay ảnh → Hiện thân ×3 → Lao vào. |
| **Lv25 Cự Ảnh Nổ (Ô 5)** | `TAP` | `55` / `480t` | **KHÔNG hồi chiêu khi phân thân còn sống.** | Tạo **1 Phân Thân Khổng Lồ** (`~3.5–4b` cao, **máu cực trâu, thu hút aggro quái diện rộng, nổ siêu to R12** khi bị hạ hoặc kích nổ bằng Ô 1). **CD chỉ bắt đầu đếm sau khi nó nổ/biến mất.** | Gầm trầm → Khổng lồ hiện thân → Đại nổ. |

---

### 15 · Tơ Tuyến (`sol_to_tuyen`) — Nội tại: **Bám Sợi** *(Phong cách Doflamingo)*
*Texture chính:* **Vanilla** `block/cobweb.png` + **Custom Sharp** sợi tơ trắng bén.

| Cấp / Chiêu | Kiểu | Mana / CD | Tụ lực & Độ lớn quả cầu (`scale`) | Cơ chế, Giới hạn & VFX 3D 4 tầng | SFX 3 nhịp |
|---|---|---|---|---|---|
| **Lv0 Xạ Tơ** | `TAP` | `12` / `45t` | Ra ngay (đạn tơ từ đầu ngón tay). | Bắn chùm đạn tơ sắc xuyên thẳng tốc độ cao (làm chậm ngắn). | Búng ngón → Xoẹt → Cắm. |
| **Lv7 Kéo Chỉ** | `CHANGE` | `20` / `90t` | Pha 1 bắn móc / Pha 2 đu hoặc giật. | Bắn tơ bám trời/tường để **đu bay trên không** hoặc **giật kéo kẻ địch** về trước mặt. | Căng dây → Đu vút → Phập. |
| **Lv11 Lưới Tơ** | `TAP` | `28` / `140t` | Ra ngay. | Quất **5 sợi tơ dài sắc** quét ngang hình quạt cắt xuyên quái (giữ chân nhẹ). | Kéo tay → Xoẹt ×5 → Tan. |
| **Lv19 Đan Chéo** | `DRAG` | `40` / `220t` | **Giữ `C` khóa điểm A → kéo sang điểm B** căng dây tơ sắc (tối đa `14m`) → thả `C`. | Bật sợi tơ sắc căng ngang đoạn A → B cắt đồng loạt mục tiêu cắt ngang + làm chậm ngắn. | Căng đàn → Xoẹt dây → Rung. |
| **Lv28 Thiên La** | `HOLD (Tụ lực)` | `55` / `480t` | **Nhịp hoành tráng `2.4s` (lấy người dùng làm tâm cố định):** dựng **Lồng Chim tơ khổng lồ R16** từ đỉnh trời tỏa xuống bao quanh vị trí lúc tung. | **Lồng Chim khép kín dần trong 6s:** cắt sát thương liên tục kẻ địch chạm viền lồng & giữ quái trong phạm vi (không khóa phase boss). | Rung lồng → Xoẹt hàng loạt → Lắng. |

---

### 16 · Hộ Linh (`sol_ho_linh`) — Nội tại: **Vệ Chủ**
*Thực thể thật:* **`SolSpiritEntity`** (`prismarine` + lõi `sea_lantern` xoay).

| Cấp / Chiêu | Kiểu | Mana / CD | Tụ lực & Độ lớn quả cầu (`scale`) | Cơ chế, Giới hạn & VFX 3D 4 tầng | SFX 3 nhịp |
|---|---|---|---|---|---|
| **Lv0 Gọi Linh** | `ON/OFF` | `2.5/s` / `45t` | **Duy trì theo Mana/s (KHÔNG giới hạn thời gian).** | Triệu hồi **Hộ Linh thật (`1.8–2.2 block` cao, uy nghiêm cạnh vai)** tự đánh phụ; **hết Mana hoặc bấm lại mới hủy Hộ Linh**. | Ngân nước → Hiện thân → Reo nhẹ. |
| **Lv5 Giữ Chốt** | `CHANGE` | `20` / `90t` | Đổi chế độ: theo vai ↔ giữ chốt. | Ra lệnh Hộ Linh giữ 1 khu vực (**phóng to `2.2–2.6 block` cao**, rõ ràng nổi bật), tự đánh bật quái lại gần. | Đóng ấn → Đẩy bật → Ngân. |
| **Lv10 Che Chủ** | `TAP` | `28` / `140t` | Ra ngay (**tăng lên `8s`**). | Hộ Linh dựng khiên sáng trước ngực giảm 45% sát thương nhận & phản nhẹ đòn đầu. | Lướt tới → Keng chắn → Hồi. |
| **Lv18 Hoán Linh** | `TAP` | `40` / `220t` | Ra ngay. | Đổi vị trí với Hộ Linh kèm sóng đẩy lùi tại cả hai điểm. | Lệch sáng → Đổi → Vọng. |
| **Lv27 Hợp Linh** | `HOLD (Tụ lực)` | `55` / `480t` | **Nhịp hoành tráng `2.0s`:** **Hộ Linh bay xoáy siết dần vào ngực** chủ nhân, bật hào quang `prismarine` quanh vai như hộ thần hợp thể. | Hợp thể **12s**: tăng tốc đánh, **mỗi đòn chém cận chiến tự gọi vệt chém linh thể đồng bộ theo sau**, giảm nhẹ sát thương nhận. | Hút quang → Ngân vang → Bền bỉ. |

---

### 17 · Fenrir (`sol_fenrir`) — Nội tại: **Mũi Săn**
*Model 3D:* `BeastModel` giữ nguyên + **đổi hoàn toàn lối chơi khi hóa sói** (chạy nhanh, nhảy vọt xa, chuỗi cào băng liên hoàn).

| Cấp / Chiêu | Kiểu | Mana / CD | Tụ lực & Độ lớn quả cầu (`scale`) | Cơ chế, Giới hạn & VFX 3D 4 tầng | SFX 3 nhịp |
|---|---|---|---|---|---|
| **Lv0 Truy Dấu** | `TAP` | `12` / `45t` | Ra ngay. | Đánh dấu con mồi 8s (+tốc chạy khi lao về phía mục tiêu, dấu nanh lạnh trên đầu). | Gầm thấp → Khóa mùi → Rít. |
| **Lv6 Vồ Sườn** | `TAP` | `20` / `90t` | Ra ngay. | Bật vồ xa (8m, xa hơn khi hóa sói) cào **3 vệt vuốt băng cong 3D** sắc. | Hít sâu → Lao vút → Xé băng. |
| **Lv14 Xé Mồi** | `TAP` | `28` / `140t` | Ra ngay. | Cắn xé cận chiến; sát thương +35% lên mục tiêu đang bị Truy Dấu. | Nghiến → Xé → Vụn băng. |
| **Lv25 Lang Hóa** | `ON/OFF` | `40` / `220t` | Bật/tắt hóa sói (đổi lối chơi tốc độ). | Hóa sói Fenrir 3D: **tăng mạnh tốc chạy + bước nhảy dài + đòn đánh thường kèm vuốt băng & hồi nhanh CD `Vồ Sườn`**. | Hú dâng → Bùng tuyết → Gầm trầm. |

---

### 18 · Nemea (`sol_nemea`) — Nội tại: **Chân Trụ**
*Model 3D:* `BeastModel` giữ nguyên + **đổi hoàn toàn lối chơi khi hóa sư tử** (húc tông xuyên đám quái, gầm chấn động địa hình).

| Cấp / Chiêu | Kiểu | Mana / CD | Tụ lực & Độ lớn quả cầu (`scale`) | Cơ chế, Giới hạn & VFX 3D 4 tầng | SFX 3 nhịp |
|---|---|---|---|---|---|
| **Lv0 Vuốt Nặng** | `TAP` | `12` / `45t` | Ra ngay. | Vả vuốt nặng quét quạt có vệt vàng-đỏ sắc đẩy lùi mạnh. | Vút nặng → Nện → Tia lửa. |
| **Lv7 Uy Gầm** | `TAP` | `20` / `90t` | Ra ngay. | Gầm tỏa **3 vòng sóng áp lực** làm chậm & đẩy bật quái xung quanh. | Hít sâu → Gầm vang → Rung. |
| **Lv16 Áp Đảo** | `TAP` | `28` / `140t` | Ra ngay. | Nhảy dập đất nổ vòng sóng nhiệt vàng-đỏ hất tung địch quanh tâm. | Vút lên → Oành đất → Vụn nóng. |
| **Lv27 Sư Hóa** | `ON/OFF` | `40` / `220t` | Bật/tắt hóa sư tử (đổi lối chơi đấu sĩ). | Hóa sư tử Nemea 3D: **miễn đẩy lùi nhẹ, chạy thẳng tự húc bật quái nhỏ, mỗi đòn nặng gây sóng chấn động đất**. | Gầm dồn → Bùng lửa → Uy nghiêm. |

---

### 19 · Roc (`sol_roc`) — Nội tại: **Bắt Gió**
*Model 3D:* `BeastModel` giữ nguyên + **đổi hoàn toàn lối chơi khi hóa đại bàng** (**vỗ cánh bay lượn thật trên không**, không chiến bổ nhào).

| Cấp / Chiêu | Kiểu | Mana / CD | Tụ lực & Độ lớn quả cầu (`scale`) | Cơ chế, Giới hạn & VFX 3D 4 tầng | SFX 3 nhịp |
|---|---|---|---|---|---|
| **Lv0 Mắt Săn** | `TAP` | `12` / `45t` | Ra ngay. | Khóa tầm ngắm ngắn, bắn quạt 3 lông vũ sắc xoay bay. | Kêu ưng → Phóng → Cắm. |
| **Lv8 Đón Gió** | `TAP` | `20` / `90t` | Ra ngay. | Đập cánh bật lên không trung kèm vòng khí đẩy lùi kẻ dưới chân. | Vỗ cánh → Vút lên → Lắng. |
| **Lv17 Bổ Xuống** | `TAP` | `28` / `140t` | Ra ngay. | Lao chéo xuống điểm ngắm nổ vòng khí cắt rộng 3D. | Rít cao → Đập bổ → Bung gió. |
| **Lv30 Ưng Hóa** | `ON/OFF` | `40` / `220t` | Bật/tắt hóa đại bàng (đổi lối chơi không chiến). | Hóa đại bàng Roc 3D: **vỗ cánh bay lượn thật trên không (giữ Space), bổ nhào tăng sát thương theo độ cao & vỗ cánh rải bão lông vũ**. | Tiếng ưng → Bão cánh → Ngân. |

---

### 20 · Cự Thể (`sol_cu_the`) — Nội tại đề xuất: **Trụ Chân**
*Texture chính:* **Vanilla** `block/tuff.png`, `block/cobblestone.png` + **Custom Sharp** vệt quét vũ khí khổng lồ.

| Cấp / Chiêu | Kiểu | Mana / CD | Tụ lực & Độ lớn quả cầu (`scale`) | Cơ chế, Giới hạn & VFX 3D 4 tầng | SFX 3 nhịp |
|---|---|---|---|---|---|
| **Lv0 Cự Hóa** | `ON/OFF` | `14` / `220t` | Bật/tắt (nở 0.45s, giữ 8s). | Biến toàn thân ~3.2b trong 8s (tự hạ ~2.4b nếu trần thấp; hủy không tốn Mana nếu kẹt). | Kéo vải → 2 bước chân trầm → Rơi bụi. |
| **Lv6 Chụp Trời** | `CHANGE` | `12` / `120t` | Pha 1 đón bắt / Pha 2 ném trả. | Đón 1 projectile đơn giản trong 0.25s, bấm lại trong 2s trả theo góc ngắm. | Đóng tay → Keng bắt → Ném vút. |
| **Lv12 Luân Thành** | `HOLD (Tụ lực)` | `20` / `160t` | Giữ `0.3–1.2s`: **cụm đá `cobblestone`** tụ xoắn hai bên chân. | Lăn thấp 10–13b (tụ đầy lăn xa hơn), 1 hit mỗi mục tiêu, đụng tường dừng. | Co người → Lăn rầm → Dừng khựng. |
| **Lv20 Phóng Đại Binh Khí** | `HOLD (Tụ lực)` | `28` / `220t` | Giữ `0.4–1.5s`: **hình vũ khí đang cầm phóng to dần thực tế** (`1.5× → 4.0×`). | Vung 1 nhịp cực mạnh (Kiếm quạt / Đinh ba hành lang / Rìu-Búa dập đất) kèm vệt chém sắc; hồi cỡ ngay sau đỉnh. | Kim loại căng → Quét ầm → Hồi. |
| **Lv28 Đại Hình** | `ON/OFF` | `45` / `560t` | Bật/tắt (gồng 1s, hao Mana duy trì). | Trực tiếp hóa ~8b trong 7s, hơi áp mở màn, hao Mana duy trì, tự thu nếu trần hẹp. | Gồng trầm → Gầm hơi → Bước nặng. |

---

### 21 · Hạt Nhân (`sol_hat_nhan`) — Nội tại đề xuất: **Hấp Lực**
*Texture chính:* **Custom Sharp** lõi ngà + vành lam sắc + **Vanilla** `block/tinted_glass.png`, `block/basalt_top.png`, `block/packed_ice.png`.

| Cấp / Chiêu | Kiểu | Mana / CD | Tụ lực & Độ lớn quả cầu (`scale`) | Cơ chế, Giới hạn & VFX 3D 4 tầng | SFX 3 nhịp |
|---|---|---|---|---|---|
| **Lv0 Đạn Hạch** | `TAP` | `10` / `45t` | Ra ngay (đốm năng lượng gọn có vành lam đứt xoay). | Bắn thẳng tầm 18m; chạm mục tiêu/tường bật quầng R2 sắc gọn. | Xẹt nén → Bụp hạch → Tro tan. |
| **Lv6 Vỏ Kìm** | `ON/OFF` | `16` / `140t` | Bật/tắt (**tăng lên `8s`**). | Bọc mảng kính tối `tinted_glass` 3D quanh thân hấp thụ đòn tới giới hạn. | Đóng kính → Keng nứt → Vụn rơi. |
| **Lv12 Thoát Áp** | `TAP` | `18` / `120t` | Ra ngay. | Xả quạt áp lực 2 dải khí trước ngực + lùi an toàn ≤3m (không xuyên tường, không i-frame). | Kéo khuỷu → Phụt khí → Đáp. |
| **Lv20 Quầng Xạ** | `HOLD (Tụ lực)` | `30` / `200t` | Giữ `0.4–1.5s`: **hai vòng tròn mảnh đồng tâm nằm phẳng trên mặt đất** thu hẹp và sáng dần tại điểm ngắm (`R4 → R7`). | Bung 2 nhịp tách biệt cách 0.4s; tro ngoài mép không gây sát thương. | Ngân lạnh → Bung ×2 → Lặng. |
| **Lv29 Tâm Bạo** | `HOLD (Tụ lực)` | `55` / `580t` | **Nhịp hoành tráng `2.6s` (khóa tâm tại chân caster):** vòng viền báo R20 mảnh rõ + **vòm nén hút hạt về ngực** → **0.25s lặng tuyệt đối**. | **Đúng 1 sóng bán cầu 360° R20** sắc lạnh (lõi trắng ngà + vành lam rõ mép + tro `basalt` ngoài biên). Không tự trúng, không phá map, không có nhịp damage thứ 2. | Co hạt dâng → **Lặng** → Đại bùng. |

---

### 22 · Kiếm Linh (`sol_kiem_linh`) — Nội tại đề xuất: **Thu Phong**
*Vật thể thật:* **`solrpg:kiem_linh_sword`** + **Custom Sharp** vệt bạc-lam cực sắc.

| Cấp / Chiêu | Kiểu | Mana / CD | Tụ lực & Độ lớn quả cầu (`scale`) | Cơ chế, Giới hạn & VFX 3D 4 tầng | SFX 3 nhịp |
|---|---|---|---|---|---|
| **Lv0 Khai Kiếm** | `CHANGE` | `8` / `50t` | Pha 1 gọi kiếm / Pha 2 thu hồi. | Gọi 1 thanh Kiếm Linh duy nhất vào tay trống (không đè đồ) hoặc thu về. | Kết thép → Keng chốt → Tan. |
| **Lv5 Phi Kiếm → Kiếm Khí Liên Trảm** | `TAP` | `14` / `80t` | Ra ngay (đổi mới). | Vung kiếm phóng **3 lưỡi kiếm khí sắc bén liên tiếp** xuyên mục tiêu theo hướng ngắm (giữ nguyên kiếm trên tay, không mất đồ). | Rút khí → Xoẹt ×3 → Vọng. |
| **Lv11 Bước Theo Lưỡi → Lướt Chém Xuyên Tâm** | `TAP` | `18` / `110t` | Ra ngay (đổi mới). | **Lướt nhanh `8m` xuyên qua hàng kẻ địch**, để lại vệt bạc-lam sắc cắt toàn bộ mục tiêu trên đường đi (kiểm điểm đáp an toàn). | Vút bước → Xoẹt xuyên → Keng. |
| **Lv19 Kiếm Đỡ → Trảm Trực Tâm** | `TAP` | `14` / `130t` | Ra ngay (đổi mới). | **Chém 1 vết thẳng xuyên trực tiếp vào HP** (bỏ qua giáp thay vì chỉ trừ giáp; có trần sát thương hợp lý khi gặp boss). | Nín khí → Xoẹt khô sắc → Ngân lạnh. |
| **Lv30 Kiếm Trận → Cự Kiếm Giáng Lâm** | `HOLD (Tụ lực)` | `52` / `560t` | **Nhịp hoành tráng `2.4s`:** bóng & vòng báo R16 dưới đất + **1 thanh kiếm khổng lồ sắc bén** hiện dần trên đỉnh trời. | **Cắm thẳng 1 thanh kiếm khổng lồ xuống đất**, gây **sát thương vùng cực lớn đúng 1 lần** kèm sóng chấn động thép-lam (không phá block vĩnh viễn). | Rít trời nặng → Rầm cắm đất → Vọng thép. |

---

> **[TẠM THỜI BỎ QUA — DEFERRED]**  
> 4 bộ dưới đây (**`23 · Từ Cực`**, **`24 · Dị Chất`**, **`25 · Luật Ấn`**, **`26 · Dời Nợ`**) **tạm hoãn chưa làm ở đợt cải tổ này** theo yêu cầu của đại ca.  
> **Phạm vi triển khai hiện tại:** **22 bộ** (`19` bộ gốc + `3` bộ V3: **Cự Thể, Hạt Nhân, Kiếm Linh**).

### 23 · Từ Cực (`sol_tu_cuc`) — Nội tại đề xuất: **Hồi Mảnh** *(TẠM HOÃN)*
*Texture chính:* **Vanilla** `block/copper_block.png` (Cực A), `block/oxidized_copper.png` (Cực B) + **Custom Sharp** tia kim & cung từ.

| Cấp / Chiêu | Kiểu | Mana / CD | Tụ lực & Độ lớn quả cầu (`scale`) | Cơ chế, Giới hạn & VFX 3D 4 tầng | SFX 3 nhịp |
|---|---|---|---|---|---|
| **Lv0 Kim Châm** | `TAP` | `10` / `45t` | Ra ngay. | Bắn bó 3 mảnh kim sắc dừng tại tường + tùy chọn đặt 1 cực tạm (tối đa 2 cực, 7s). | Bật kim → Phập → Keng nhẹ. |
| **Lv6 Đảo Cực** | `CHANGE` | `15` / `90t` | Đổi cực / bẻ tuyến mảnh kim qua cực. | Không cực: quạt mảnh kim ngắn. Có cực: bẻ cong đường kim theo cực đổi dấu (2 nét cong báo trước). | Đảo từ → Rít cong → Va. |
| **Lv12 Vành Từ** | `ON/OFF` | `18` / `150t` | Bật/tắt (**tăng lên `8s`** hoặc đủ 4 đạn). | Vành kim loại 3D xoay quanh cẳng tay chặn tối đa 4 đạn (rụng từng mảnh nhìn thấy rõ). | Khớp vành → Keng rụng → Tắt. |
| **Lv20 Cầu Cực** | `DRAG` | `28` / `180t` | **Giữ `C` đặt Cực A → kéo chuột đặt Cực B** (tối đa `14m`, hiện mũi tên trục dọc nối 2 cực) → thả `C`. | Dựng 2 trụ cực `copper_block` / `oxidized_copper` tạm rồi phóng bó mảnh kim lao dọc đoạn A → B. | Nén từ → Phóng rít → Lắng. |
| **Lv29 Thiết Triều** | `HOLD (Tụ lực)` | `50` / `520t` | Giữ `0.6–1.8s`: **2 cột cực đồng/xanh** dựng lớn hai bên tâm R17, bụi kim lơ lửng dần. | Xả 3 dòng mảnh kim tuần tự xen khoảng rỗng né được 2–3m (không kéo mob như Trọng Lực). | Cực dựng → Tràn kim ×3 → Rơi lắng. |

---

### 24 · Dị Chất (`sol_di_chat`) — Nội tại đề xuất: **Lưu Mẫu** *(TẠM HOÃN)*
*Texture chính:* **Vanilla** `block/oak_planks.png` (Gỗ), `block/iron_block.png` (Sắt), `block/glass.png` (Kính).

| Cấp / Chiêu | Kiểu | Mana / CD | Tụ lực & Độ lớn quả cầu (`scale`) | Cơ chế, Giới hạn & VFX 3D 4 tầng | SFX 3 nhịp |
|---|---|---|---|---|---|
| **Lv0 Lấy Mẫu** | `CHANGE` | `8` / `40t` | Quét đổi mẫu Gỗ ↔ Sắt ↔ Kính. | Ghi mẫu Gỗ/Sắt/Kính từ block hợp lệ trong 4m (không phá block), vân leo lên cẳng tay. | Gõ chất → Hút vân → Chốt. |
| **Lv7 Tống Vỏ** | `HOLD (Tụ lực)` | `16` / `110t` | Giữ `0.3–1.2s`: **cụm mảnh vật liệu** phồng quanh nắm tay trước khi bung. | Xả vỏ đang mặc (tự tạo Gỗ tạm nếu không mặc): Gỗ đẩy rộng / Sắt đâm nặng / Kính nón mảnh 3D. | Rạn nứt → Vỡ bung → Mảnh tan. |
| **Lv13 Đổi Vỏ** | `ON/OFF` | `18` / `140t` | Bật/tắt lớp vỏ đang chọn (10s). | Mặc lớp giáp khối 3D theo mẫu 10s (đúng 1 lớp/lúc với đánh đổi riêng). | Bọc từng mảng → Chốt → Bền. |
| **Lv20 Truyền Vỏ** | `TAP` | `22` / `180t` | Ra ngay. | 3 cụm mảnh bay sang bọc 1 lớp đỡ đòn cho đồng đội ≤8m (solo tự bọc). | Tách mảnh → Bay tới → Khớp. |
| **Lv30 Song Chất** | `HOLD (Tụ lực)` | `48` / `500t` | Giữ `0.5–1.6s`: **2 vòng vật liệu xen kẽ** xoay quanh thân. | Luân phiên 2 vật liệu trong 8s (báo trước 0.5s mỗi pha); chuyển pha nổ vòng mảnh R11. | Đổi chất → Vỡ pha → Lắng. |

---

### 25 · Luật Ấn (`sol_luat_an`) — Nội tại đề xuất: **Nhận Ấn** *(TẠM HOÃN)*
*Texture chính:* **Custom Sharp** phấn ngà sắc + **Vanilla** `block/amethyst_block.png`, `block/emerald_block.png`.

| Cấp / Chiêu | Kiểu | Mana / CD | Tụ lực & Độ lớn quả cầu (`scale`) | Cơ chế, Giới hạn & VFX 3D 4 tầng | SFX 3 nhịp |
|---|---|---|---|---|---|
| **Lv0 Ấn Qua Ranh** | `DRAG` | `12` / `80t` | **Giữ `C` kéo thẳng vạch ranh phấn ngà từ A → B** theo đúng góc muốn đặt (nhấn nhanh đặt ngang 6m mặc định). | Vạch phấn ngà sắc 6m (báo 0.5s); địch tự băng qua chịu phạt theo ICD riêng. | Kẻ phấn → Khóa → Đóng dấu. |
| **Lv6 Ấn Ra Đòn** | `TAP` | `16` / `110t` | Ra ngay. | Đặt vòng ấn khấc R4; địch bắt đầu đòn hợp lệ trong vòng chịu phạt (không hủy động tác). | Nở vòng → Đóng dấu → Tan. |
| **Lv12 Ấn Đổi Nấc** | `CHANGE` | `14` / `100t` | Đổi Qua Ranh ↔ Ra Đòn (giữ ICD). | Đổi ấn đang có giữa Qua Ranh ↔ Ra Đòn (4 góc tách rồi đóng, giữ nguyên ICD). | Tách ấn → Khớp mới → Lắng. |
| **Lv20 Giao Luật** | `HOLD (Tụ lực)` | `28` / `200t` | Giữ `0.4–1.4s`: **2 ký hiệu ấn** quay tách rộng dần trước khi hạ xuống sàn. | Đặt đồng thời 2 vùng độc lập (phần giao không phạt đúp 1 sự kiện). | Kẻ kép → Khóa → Ngân. |
| **Lv29 Bàn Luật Ba Cửa** | `HOLD (Tụ lực)` | `52` / `560t` | **Nhịp hoành tráng `2.5s`:** vạch phấn ngà khép vòng R18 + **3 khung cửa ánh sáng 3D** dâng cao trên biên sân. | Mở sân R18 gồm **2 cửa luật + 1 cửa luôn an toàn** (viền `emerald_block` + hình cửa mở). Ngừng nếu mất niệm; boss không bị khóa phase. | Dựng cổng → Đóng chốt → Vọng. |

---

### 26 · Dời Nợ (`sol_doi_no`) — Nội tại đề xuất: **Sổ Nợ** *(TẠM HOÃN)*
*Texture chính:* **Custom Sharp** vòng nứt đồng đỏ sắc + **Vanilla** `block/exposed_copper.png`, `block/red_nether_bricks.png`.

| Cấp / Chiêu | Kiểu | Mana / CD | Tụ lực & Độ lớn quả cầu (`scale`) | Cơ chế, Giới hạn & VFX 3D 4 tầng | SFX 3 nhịp |
|---|---|---|---|---|---|
| **Lv0 Khất Đòn** | `TAP` | `12` / `120t` | Ra ngay. | Mở thế thủ ~1s hoãn 50% sát thương qua giáp vào 3 nhịp nợ lưu NBT; hiện đốt sáng sau lưng. | Chốt sổ → Cộc-cộc → Trả đốt. |
| **Lv7 Trả Dần** | `CHANGE` | `14` / `140t` | Đổi nhịp trả 3 ↔ 6 nhịp ngắn. | Có nợ: chia thành 6 nhịp nhỏ (không giảm tổng). Nợ = 0: thế trụ ngắn (không tạo nợ ảo). | Lật trang → Chia nhỏ → Đều. |
| **Lv13 Bù Nợ** | `HOLD (Tụ lực)` | `18` / `150t` | Giữ `0.3–1.2s`: **vết rạn đồng đỏ** chạy sáng dần từ vai tới vũ khí. | Đỡ–phản kích tầm 4m; trúng đúng nguồn gây nợ hoàn 1 phần nhỏ có trần (không hồi HP). | Gồng vai → Chém trả → Khớp nợ. |
| **Lv21 Chia Gánh** | `TAP` | `26` / `220t` | Ra ngay. | Co-op hoãn hộ 40% đòn đồng đội ≤8m thành nợ mình; solo mở 2 cửa sổ nối tiếp chung trần nợ. | Nối vạch → Nhận gánh → Ổn. |
| **Lv30 Đáo Hạn** | `HOLD (Tụ lực)` | `48` / `520t` | Giữ `0.5–1.8s`: **vòng nứt đồng đỏ** phồng lớn & rạn sáng quanh caster (`R8 → R17`). | Phát xung R17 dùng được **kể cả khi nợ = 0**; nợ đang giữ cộng bonus nhỏ có trần (không xóa nợ, không hồi HP). | Chuông đồng → Nứt bung → Dư âm. |

---

## 3. Lộ Trình Triển Khai & Tệp Mã Nguồn Đích

| Đợt | Phạm vi | Tệp code chính cần tạo/cập nhật | Kiểm tra bắt buộc |
|---|---|---|---|
| **Đợt 1 (Ưu tiên)** | **Hệ thống `Hold-to-Charge C` + Hình khối tụ lực đặc trưng** + **`TempTerrainManager.java` (môi trường thật tự hoàn nguyên)** + **Sửa UV Tiling `1 block = 1 UV`** + **`MicroPixelFx.java` (hạt siêu nhỏ `0.04–0.12b`)** + **`SolCloneEntity` thật** + nâng cấp 4 bộ: **Phân Thân, Cắt Không Gian, Trọng Lực, Băng (`Đêm Trắng` đóng băng vùng tròn quanh người + gai băng mọc thật)** | `SolMagicNet.java`, `SolMagicClient.java`, `ChargeSystem.java` (mới), `TempTerrainManager.java` (mới), `MicroPixelFx.java` (mới), `SolCloneEntity.java` (mới), `CutSpaceRenderer.java`, `GravityRenderer.java`, `NaturalPowersRenderer.java`, `SupernaturalPowersServer.java` | Test giữ `C` thấy hình khối riêng từng bộ nở dần, test **không kéo dãn texture**, test hạt **micro-pixel nước/băng/cắt** mượt FPS, test 6 clone mang skin/giáp/vũ khí thật, test `Đêm Trắng` đóng băng vùng tròn R15 + gai băng mọc + mob đóng băng + tự hoàn nguyên 8–10s. |
| **Đợt 2** | 8 bộ Tự nhiên: **Hỏa, Lôi, Thủy, Bóng Tối, Ánh Sáng, Gió, Mộc, Thạch** | `NaturalPowersServer.java`, `NaturalPowersRenderer.java` | Test tụ `Hỏa Cầu`/`Nhật Viêm`, sét zig-zag nhảy chuỗi, bức tường `Sóng Rút`, lốc xoáy `Mắt Xoáy`, rễ cây `Rừng Thức`. |
| **Đợt 3** | 4 bộ Siêu nhiên (**Khe Giờ, Dịch Chuyển, Tơ Tuyến, Hộ Linh + `SolSpiritEntity`**) + 3 bộ Hóa Thú (**Fenrir, Nemea, Roc**) | `SolSpiritEntity.java` (mới), `SupernaturalPowersServer.java`, `BeastPowersServer.java` | Test bóng xem trước `Nháy Bước`, `SolSpiritEntity` chắn đòn/hợp thể, vệt vuốt cong 3D Hóa Thú. |
| **Đợt 4** | 3 bộ V3 ưu tiên: **Cự Thể, Hạt Nhân, Kiếm Linh** *(tạm bỏ qua Từ Cực, Dị Chất, Luật Ấn, Dời Nợ)* | `V3BodyNuclearSwordServer.java`, `V3PowersRenderer.java` | Test `Tâm Bạo` tâm cố định tại chân có vòm hút, vũ khí phóng to `Cự Thể`, `Kiếm Linh` chém xuyên HP + **Cự Kiếm khổng lồ cắm đất 1 lần**. |
| **Đợt 5** | QA Sandbox toàn bộ **22 bộ hoạt động** & quyết định mở pool Thức Tỉnh cho 3 bộ V3 | `registry.json` (`awakeningPool`), báo cáo ảnh chụp ban ngày | Không crash, không phá block vĩnh viễn, không khóa phase boss, đọc rõ cả khi tắt shader & bật Low FX. |

---

## 4. Ràng Buộc An Toàn Bắt Buộc
- **Không** phụ thuộc `The Awakening`; giữ chơi lẻ 1 mod `solrpg.jar`.
- **Không** phá block vĩnh viễn của bản đồ.
- **Không** khóa phase boss / bất tử vô hạn.
- **Không** tự sửa save gốc hay CurseForge instance chính của người chơi khi QA.
- Mọi tính toán `chargeTicks`, `tier`, sát thương, Mana, cooldown và sở hữu `SolCloneEntity` / `SolSpiritEntity` **đều do Server quyết định**; Client chỉ lo hiển thị quả cầu lớn dần, hiệu ứng và âm thanh.
