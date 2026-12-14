# BIÊN DỊCH, ĐÓNG GÓI & ĐỒNG BỘ CURSEFORGE (0.9.9)

> Đọc file này khi **build Java, chạy `forge.py`, tạo file ZIP CurseForge hoặc đồng bộ sang profile CurseForge**.

## 1. Môi trường & Đường dẫn chuẩn (Windows PowerShell 5.1)
- **JDK 21:** `C:\Users\Hi\.jdks\ms-21.0.8\bin\javac.exe`
- **Thư mục build tạm:** `Eclipse/dist099`
- **File ZIP phát hành:** `Eclipse/Throne-Of-Sol-099/Throne-Of-Sol-0.9.9-alpha.zip`
- **Profile CurseForge đang chơi:** `C:\Users\Hi\curseforge\minecraft\Instances\Throne Of Sol\`
- **Hướng dẫn người chơi đi kèm ZIP:** [`Eclipse/Guide099.md`](../Eclipse/Guide099.md) (được `release99.py` copy thành `Huong-dan.md` trong gói — giữ nguyên vị trí file gốc).

## 2. Quy trình Build & Đóng gói an toàn
1. **Xóa `Eclipse/dist099` trước khi sinh lại** để tránh lỗi `WinError 1224` / `Errno 22` trên Windows:
   `Remove-Item -Recurse -Force Eclipse/dist099 -ErrorAction SilentlyContinue`
2. **Chạy generator:**
   `python -X utf8 Eclipse/forge.py --crown`
3. **Biên dịch Java & cập nhật `solrpg.jar` in-place** (dùng Python `zipfile` ghi đè các `.class` đã đổi để không bị lỗi khóa file của `jar.exe`).
4. **Đóng gói ZIP phát hành:**
   `python -X utf8 Eclipse/release99.py`
5. **Hot-sync sang CurseForge** (khi test trực tiếp): copy `solrpg.jar`, `config/`, `options.txt` từ `Eclipse/dist099/overrides/` sang `C:\Users\Hi\curseforge\minecraft\Instances\Throne Of Sol\`.

## 3. Conquest trong bản chính
- `Eclipse/assemble.ps1` biên dịch cả `Conquest.java`, `ShrineTrials.java` và `PlanetSurface.java`. Lệnh `forge.py --crown` sinh cả tám phế tích V2 trong bản chính.
- Sau khi đóng gói, chạy `python -X utf8 Eclipse/check_shrines.py Eclipse/Throne-Of-Sol-099/Throne-Of-Sol-0.9.9-alpha.zip` để kiểm tra mặt bằng, trụ và các đợt xây trong ZIP.
- `Eclipse/conquest.ps1` vẫn tạo bản thử riêng tại `Eclipse/Throne-Of-Sol-Conquest/`.
