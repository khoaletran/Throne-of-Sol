# ĐIỀU HƯỚNG TÀI LIỆU CHO AGENT — THRONE OF SOL (0.9.9)

> **NGUYÊN TẮC VÀNG:** **CHỈ đọc file tài liệu khớp với loại nhiệm vụ đang được giao.**
> **KHÔNG đọc toàn bộ [`COT-TRUYEN.md`](./COT-TRUYEN.md)** (79 KB) nếu nhiệm vụ chỉ là sửa chỉ số, cân bằng combat, sửa UI, tối ưu hiệu năng hoặc đóng gói. Nếu cần tra cứu lore/thoại của một chương cụ thể, xem mục lục số dòng trong [`docs/story-rules.md`](./docs/story-rules.md) và dùng `read_file` với `StartLine`/`EndLine`.

## Bảng điều hướng theo nhiệm vụ

| Loại nhiệm vụ được yêu cầu | Đọc file này | Bỏ qua |
|---|---|---|
| Cốt truyện, lời văn FTB Quests, thoại NPC, lời chứng, thư phụ, tên boss, lore | [`docs/story-rules.md`](./docs/story-rules.md) (+ đúng đoạn cần dùng trong `COT-TRUYEN.md`) | Các file kỹ thuật khác không liên quan |
| Chỉ số RPG, thể lực Epic Fight, cân bằng 9 tộc, tiến hóa 3 cấp, công thức nâng tộc, scale, `/sol` | [`docs/rpg-stats-races.md`](./docs/rpg-stats-races.md) | `COT-TRUYEN.md` (trừ khi sửa lore mô tả tộc) |
| Combat Epic Fight (đỡ/né/stamina), Kael, võ đài Hạ Giới, cơ chế Hộ Vệ/Boss | [`docs/combat-training.md`](./docs/combat-training.md) | `COT-TRUYEN.md`, `ui-menu.md` |
| Nhiệm vụ FTB Quests (cấu trúc/phần thưởng), quà tân thủ, balo, thưởng XP, Patchouli | [`docs/quests-items.md`](./docs/quests-items.md) | `COT-TRUYEN.md` (nếu không sửa lời thoại) |
| Địa hình 8 hành tinh, phế tích lấy chìa, mật độ công trình, dungeon, rương & loot | [`docs/world-conquest.md`](./docs/world-conquest.md) | `COT-TRUYEN.md`, `rpg-stats-races.md` |
| FancyMenu, ảnh nền, logo, màn hình loading, HUD, GUI nhân vật/NPC, phím tắt, shader | [`docs/ui-menu.md`](./docs/ui-menu.md) | `COT-TRUYEN.md`, `world-conquest.md` |
| Biên dịch Java, chạy `forge.py`, đóng gói ZIP CurseForge, đồng bộ profile | [`docs/build-release.md`](./docs/build-release.md) | `COT-TRUYEN.md` |

## Quy tắc bất biến
1. **Giữ nguyên vị trí file đang được script 0.9.9 đọc trực tiếp:** `COT-TRUYEN.md` (gốc), `Eclipse/Guide099.md`, `Eclipse/landscape/*.md`. Tài liệu đời cũ được lưu tại `docs/archive/`.
2. **Không làm hỏng save cũ:** Không tự ý xóa hoặc ghi đè cờ `sol-landscape-v1` / tiến trình save người chơi đang có.
3. **Cập nhật đúng nguồn:** Khi thay đổi cơ chế hoặc thiết kế thuộc mảng nào, cập nhật lại file `docs/*.md` tương ứng (hoặc `COT-TRUYEN.md` nếu đổi cốt truyện).

## Quy tắc phối hợp nhiều agent (Bắt buộc)
1. **Khóa việc qua [`STATUS.md`](./STATUS.md):** Đọc `STATUS.md` trước khi sửa file, ghi tên agent / nhánh / vùng file đang khóa khi bắt đầu, gỡ khóa và cập nhật lại khi xong. **Cấm sửa file đang bị agent khác khóa.**
2. **Cách ly khi làm song song:** Dùng `git worktree` + nhánh riêng (`agent/<tên>/<việc>`). Không nhiều agent cùng sửa trực tiếp trên một nhánh làm việc; chỉ merge về nhánh tích hợp rồi mới build JAR.
3. **Phân vùng sở hữu mặc định:**
   - **Asset / VFX / Model (Bò Sữa / Codex):** `Eclipse/resources/assets/`, `BeastModel`, `MagicScene`, `SkillLayers`, `MarkRenderer`, `V3PowersRenderer`, `NaturalPowersRenderer`, `CutSpaceRenderer`, `GravityRenderer`, `CompanionRenderer`.
   - **Logic / Cân bằng / Hệ thống (Antigravity):** `*Server.java`, `Eclipse/resources/data/solrpg/solmagic/registry.json`, `Mastery`, `Training`, `SolParty`, `Conquest`, `Panel`, `SolMixinPlugin`, `FtbCompat`, `Sol.java`.
   - Khi cần sửa chéo sang vùng bên kia: ghi yêu cầu vào mục **Handoff** trong `STATUS.md` thay vì tự sửa trực tiếp.
4. **Build duy nhất qua [`tools/build_mod.py`](./tools/build_mod.py):** Chạy `python tools/build_mod.py` (thêm `--deploy-test` để chép sang bản test). **Tuyệt đối không ghi đè `C:\Users\Hi\curseforge\minecraft\Instances\Throne Of Sol\mods\solrpg.jar`** nếu chưa có yêu cầu trực tiếp của người dùng.
