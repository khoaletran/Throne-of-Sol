# TRẠNG THÁI DỰ ÁN & KHÓA FILE — THRONE OF SOL

> Đọc file này **trước khi sửa code**, cập nhật **khi bắt đầu và khi kết thúc**.
> Không sửa file đang bị agent khác khóa trong bảng 1. Nếu cần đụng chéo vùng, ghi vào mục 3 (**Handoff**).

## 1. Đang làm & Khóa file (Active Locks)

| Agent | Nhánh / Worktree | Vùng file đang khóa | Việc đang làm | Cập nhật |
|---|---|---|---|---|
| _(trống)_ | `codex/vfx-22` | — | Đã chốt mốc `af2a946`, sẵn sàng tách worktree cho từng agent | 2026-12-27 |

## 2. Mốc JAR hiện tại (Build Registry)

| Mục tiêu | Đường dẫn | Commit | SHA-256 | Ghi chú |
|---|---|---|---|---|
| **Live CurseForge (KHÔNG ĐỤNG)** | `C:\Users\Hi\curseforge\minecraft\Instances\Throne Of Sol\mods\solrpg.jar` | `1c860d2` | `0e956a3f20b5f8368e8a03332b8e29e95bd20a74c0310d0715172f5de2e89e6b` | Bản co-op đang chơi với bạn — cấm ghi đè khi chưa có lệnh trực tiếp |
| **Test JAR (staging & dist)** | `dist/solrpg-TEST-standalone-party.jar` & `Eclipse/RC4-staging/solrpg-1.1.10-RC4-mastery.jar` | `af2a946` | `3223a1cf76710ef087bedc766dfe36841998240ee12d8a843d2e1814b2b73ad4` | Bản test standalone + party + cân bằng 22 bộ + worldgen (76 sources, 3/3 tests PASS, 1514 resources) |
| **Test JAR (CurseForge `test`)** | `C:\Users\Hi\curseforge\minecraft\Instances\test\mods\solrpg-TEST-standalone-party.jar` | `af2a946` | `3223a1cf76710ef087bedc766dfe36841998240ee12d8a843d2e1814b2b73ad4` | Chép từ `dist/` bằng cờ `--deploy-test` |

## 3. Handoff / Chờ merge

- [ ] _(Thấp)_ Model `viem_de_animate` trong `Eclipse/resources/assets/solrpg/solmodels/` thiếu `viem_de_animate_atlas.png` (hiện Hỏa S5 dùng `viem_de`, chưa ảnh hưởng game).
- [ ] Gợi ý tách worktree khi có nhiều agent chạy song song:
  - `git worktree add ../sol-wt-vfx -b agent/bosua/vfx`
  - `git worktree add ../sol-wt-balance -b agent/agy/balance`
