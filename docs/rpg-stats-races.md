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

## XP chiến dịch bản thử

- Xem [ngân sách XP](plans/KE-HOACH-CAN-BANG-THRONE-OF-SOL.md). Cấp dựa trên Awakened, không nâng theo TD hay đếm thư phụ. Giữ cấp cũ, cộng 3 điểm mỗi cấp mới. HubSkills chặn phần XP vượt cấp 60 trong award sau hệ số máy chủ.
- Người nhận thêm 5/8/10% cho thưởng Sol, không tăng XP vanilla. XP nội bộ từ các mod khác giữ công thức riêng.
- Mob dùng cấp vùng Threat.floor, Hạ Giới cấp 1. Overworld dùng vùng khởi đầu trước TD 2, sau đó dùng chương hiện tại, tối đa Trái Đất. Tạm phân hạng theo HP tối đa tại 30, 50, 100. sol_force ít nhất hạng mạnh, sol_raider ít nhất tinh anh.
- Chỉ người hạ nhận XP mob. Spawner và trial spawner nhân 0,3. Dùng nguồn FinalizeSpawnEvent và chủ sở hữu để loại mob triệu hồi. Mob cũ thiếu dữ liệu nguồn được tính như tự nhiên.

## Bản Balance Test

Công thức ở `Sol.apply`, `HubMana.java`, `Balance.java` và phần xem trước trong `Panel.java`. Nhân vật dùng 3 điểm mỗi cấp, trần 60 mỗi nhánh. Mỗi điểm cho 0,75 HP, 0,40 Công, 0,5 Stamina kèm 0,5% hồi, 1,25 Mana kèm 0,05/s hoặc 0,75 điểm % Ma lực. Máu do Sol quản lý, điểm HP Awakened được đặt về 0 để tránh cộng hai lần. Mỗi đơn vị Ma lực nội bộ ứng với 0,25 điểm %. Stamina cơ bản là 25 cộng thưởng tộc và điểm. Giữ 15% hồi nền của pack.

Khi chuyển hubVersion 3 sang 4, trả lại tổng điểm đã cộng đúng một lần. Cấp và XP cũ được giữ. Sau Kael (TD ≥ 2) có một lần hoàn điểm miễn phí khi ngoài giao tranh, sau đó mỗi lần tốn một mảnh thạch anh tím. Không dùng bản thử trên save chính chưa sao lưu.

Chỉ số chín tộc theo kế hoạch trong docs/plans/KE-HOACH-CAN-BANG-THRONE-OF-SOL.md. Điểu cúi khi rơi để lướt ngắn, ngưỡng giáp nặng thử nghiệm là 15. Mạch Rừng Cổ nhận biết đòn phép qua nguồn sát thương và Mana giảm trong 40 tick gần nhất. Hút máu và thưởng Công cho nhóm tên cùng đích dùng tick làm ranh giới lượt đánh. Cần xác minh riêng các đòn lai và kỹ năng nhiều nhịp.


## 1.1.5 Coop

Tăng 35% sát thương phép trực tiếp được nhận diện trong Balance.spell khi người chơi đánh quái thù địch. Không áp dụng cho PvP. Các nguồn này không cộng thêm hệ số vật lý.
