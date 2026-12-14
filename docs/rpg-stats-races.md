# CHỈ SỐ RPG, 9 CHỦNG TỘC & TIẾN HÓA (0.9.9)

> Đọc file này khi làm nhiệm vụ về **chỉ số nhân vật, thể lực Epic Fight, cân bằng 9 tộc, tiến hóa 3 cấp, công thức nâng tộc, kích thước nhân vật, lệnh `/sol`**. Không cần đọc `COT-TRUYEN.md` trừ khi sửa lore mô tả tộc.

## 1. Tệp mã nguồn liên quan
- Logic chỉ số, tiến hóa, kích thước, lệnh: `Eclipse/Sol.java`, `Eclipse/SolItems.java`
- Giao diện Hub, chọn tộc, nâng cấp: `Eclipse/Panel.java`, `Eclipse/Choice.java`
- Ngoại hình 3D 3 cấp theo tộc: `Eclipse/RaceVisualLayer.java`, `Eclipse/race/R1T1Layer.java` .. `R9T3Layer.java`, `Eclipse/race/RaceAssets.java`
- Công thức chế tạo vật phẩm nâng tộc: `Eclipse/dist099/overrides/config/paxi/datapacks/eclipse/data/solrpg/recipe/*.json`

## 2. Hệ thống 9 Chủng Tộc & Tiến Hóa
- **9 Tộc:** Người, Điểu Tộc, Người Lùn, Tộc Băng, Thạch Tộc, Triều Tộc, Tinh Linh, Ác Quỷ, Long Tộc.
- **Cân bằng & Nội tại Cấp 3:** Mỗi tộc có ưu/nhược điểm rõ ràng, tổng ngân sách sức mạnh ngang nhau. **Cấp 3 là nội tại tự cường hóa kiểu tộc Người** (tự buff/tương tác chỉ số), **không dùng phép AoE spam**.
- **Điều kiện tiến hóa (bắt buộc đủ CẢ HAI):**
  - **Cấp 2:** Đạt mốc **Hồi I** VÀ **Cấp RPG ≥ 15**, kèm vật phẩm nâng tộc `upg_<slug>_t2`.
  - **Cấp 3:** Đạt mốc **Hồi II** VÀ **Cấp RPG ≥ 28**, kèm vật phẩm nâng tộc `upg_<slug>_t3`.
- **20 Công thức nâng tộc:** Dùng 4 Tinh Chất Huyết Thống ở 4 góc + xúc tác & nguyên liệu đặc trưng từng tộc trong `data/solrpg/recipe/`. Khi sửa nguyên liệu, phải cập nhật cả hướng dẫn tìm kiếm trong Patchouli (`Eclipse/narrative99.py`) và FTB Quests (`Eclipse/quests99.py`).

## 3. Kích thước & Thể lực Epic Fight
- **Scale nhân vật:** `Sol.modScale` dùng modifier `solrpg:race_scale` với `AttributeModifier.Operation.ADD_MULTIPLIED_TOTAL` + `p.refreshDimensions()` để nhân sạch với `awakened:scaler_scale` của mod *The Awakening*.
- **Combat Mode (`R`):** `Panel.java` (`PREPARE_MODEL_TO_RENDER`) render theo `player.getScale()`, không nhân đôi scale.
- **Thể lực Epic Fight:** Nối trực tiếp `EpicFightAttributes.MAX_STAMINA` (`25 + v[9]`) và `EpicFightAttributes.STAMINA_REGEN` trong `Sol.java`.

## 4. Lệnh quản trị RPG
- `/solxp <targets> <amount>`: Cộng thẳng RPG EXP của *The Awakening*.
- `/sol race <set|reset> ...`, `/sol tier ...`, `/sol xp ...`, `/sol level ...`, `/sol essence ...`, `/sol upgrade ...`, `/sol stage ...`, `/sol tp <abbey|village|arena>`, `/sol arena rebuild`, `/sol status`.
