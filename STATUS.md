# TRẠNG THÁI DỰ ÁN & KHÓA FILE — THRONE OF SOL

> Đọc file này **trước khi sửa code**, cập nhật **khi bắt đầu và khi kết thúc**.
> Không sửa file đang bị agent khác khóa trong bảng 1. Nếu cần đụng chéo vùng, ghi vào mục 3 (**Handoff**).

## 1. Đang làm & Khóa file (Active Locks)

| Agent | Nhánh / Worktree | Vùng file đang khóa | Việc đang làm | Cập nhật |
|---|---|---|---|---|
| Codex Trailer | `agent/codex/sol-film` | SolFilm/ | Quay và dựng trailer Solborne độc lập | 2026-12-27 |
| _(trống)_ | `codex/vfx-22` | — | Đã sửa & kiểm chứng toàn bộ 20 mục `/ponytail-review` | 2026-12-27 |

## 2. Mốc JAR hiện tại (Build Registry)

| Mục tiêu | Đường dẫn | Commit | SHA-256 | Ghi chú |
|---|---|---|---|---|
| **Live CurseForge (KHÔNG ĐỤNG)** | `C:\Users\Hi\curseforge\minecraft\Instances\Throne Of Sol\mods\solrpg.jar` | `1c860d2` | `0e956a3f20b5f8368e8a03332b8e29e95bd20a74c0310d0715172f5de2e89e6b` | Bản co-op đang chơi với bạn — cấm ghi đè khi chưa có lệnh trực tiếp |
| **Test JAR (staging & dist)** | dist/solrpg-TEST-standalone-party.jar | agent/codex/sol-rituals | 094cf7f4c11b33fc5a629127aeda28d5a03923e15e289813eb36a2d62fe4eee7 | 119 sources, 4/4 PASS. HUD Typhon và Gaia đã thử ở 720×480. Chưa triển khai sang CurseForge. |
| **Test JAR (CurseForge `test`)** | `C:\Users\Hi\curseforge\minecraft\Instances\test\mods\solrpg-TEST-standalone-party.jar` | `5a84a8c` + VI copy | `5a2d092f9d3c958b21c4e3eaf05438c394a5a5df7cab9432d3976b` | Chép từ `dist/` bằng cờ `--deploy-test` |

## 3. Handoff / Chờ merge

- [x] Codex · agent/codex/sol-rituals · 17 nghi thức, 20 boss, 212 VFX. Smoke test trên sân thử với mốc dựng sẵn và lệnh hạ boss đã qua khóa 78, Typhon, nhận ấn, Gaia, chuyển 80. Cần chơi trọn tuyến solo và co-op trước khi phát hành.

- [ ] _(Thấp)_ Model `viem_de_animate` trong `Eclipse/resources/assets/solrpg/solmodels/` thiếu `viem_de_animate_atlas.png` (hiện Hỏa S5 dùng `viem_de`, chưa ảnh hưởng game).
- [ ] Gợi ý tách worktree khi có nhiều agent chạy song song:
  - `git worktree add ../sol-wt-vfx -b agent/bosua/vfx`
  - `git worktree add ../sol-wt-balance -b agent/agy/balance`
