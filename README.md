# Throne of Sol

Bản thử hiện tại là [1.1.5 Coop LOCAL](Eclipse/Throne-Of-Sol-1.1.5/Throne-Of-Sol-1.1.5-Coop-LOCAL.zip). Xem [bảng HP và sát thương](docs/plans/KE-HOACH-MOB-TIEU-CHUAN.md) và [hướng dẫn đóng gói](docs/build-release.md).

## Tra cứu theo công việc

| Nội dung | Tài liệu |
|---|---|
| Cốt truyện và thoại | [Mục lục theo chương](docs/story-rules.md) |
| Chỉ số, XP và chủng tộc | [RPG](docs/rpg-stats-races.md) |
| Chiến đấu, Kael, Hộ Vệ và Boss | [Combat](docs/combat-training.md) |
| Nhiệm vụ và vật phẩm | [Quests](docs/quests-items.md) |
| Hành tinh, công trình và loot | [Thế giới](docs/world-conquest.md) |
| Giao diện và phím tắt | [UI](docs/ui-menu.md) |
| Kế hoạch thay đổi | [Các đề xuất và bảng cân bằng](docs/plans/) |
| Kiểm thử | [Quy trình](docs/qa/ANTI-CONQUEST-QA.md) · [Danh sách kiểm tra](docs/qa/ANTI-checklist.csv) · [Kết quả từng lượt](docs/qa/ANTI-results.csv) |

## Thư mục dự án

- [Eclipse](Eclipse/) chứa mã nguồn, script và tài nguyên. Dựng bản Coop từ thư mục gốc bằng `python -X utf8 Eclipse/build_balance.py`.
- [Bản 1.1.4](Eclipse/Throne-Of-Sol-1.1.4/) chứa gói thử và ZIP XP-test dùng để dựng lại. Giữ [bản 1.0.0](Eclipse/Throne-Of-Sol-1.0.0/) vì release6.py đọc trực tiếp.
- [minecraft-builds](minecraft-builds/) chứa thiết kế công trình và kết quả kiểm tra.
- [Kho bản phát hành](Eclipse/archive/) giữ các bản 1.1.0 đến 1.1.3. [Kho tài liệu](docs/archive/) giữ tài liệu cũ và bản sao trước chỉnh sửa.
- [AGENTS.md](AGENTS.md) hướng dẫn chọn tài liệu theo nhiệm vụ. Giữ nguyên đường dẫn COT-TRUYEN.md, Eclipse/Guide099.md và các tài liệu trong Eclipse/landscape.
