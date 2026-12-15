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

## Đóng gói sinh cảnh

Chạy Eclipse/assemble.ps1 từ gốc để tạo mẫu bằng minecraft-builder-skill, biên dịch Eclipse/habitats/make.py rồi tạo pack. Cần JDK 21, classpath Eclipse/compile.txt và môi trường Node của skill. Kiểm tra 96 mẫu bằng python -X utf8 Eclipse/habitats/review.py. Bản CurseForge chứa overrides/mods/sol-habitats.jar và khai báo Nether Depths Upgrade 670011 / 8940364 trong manifest (102 mục khi solrpg.jar nằm trong overrides). Không nhúng thêm JAR Nether Depths Upgrade vào ZIP. Cài cùng phiên bản ở client và server. qa.py chỉ dành cho bản sao thử nghiệm.

Trong minecraft-builds/planet-bosses-v4, chạy python build.py --districts mercury mars neptune rồi python check.py --districts mercury mars neptune. Thư mục districts tách khỏi nbt gốc.
Chạy populate.py trong thư mục V4 sau khi tạo cả bộ gốc và districts. Dùng solhab 1.1 với 72 bảng loot. Nếu thiếu skill, assemble.ps1 dùng JAR đã biên dịch trong Eclipse/habitats.

## V5 · Bản thử

Dùng Python có numpy và nbtlib. Tạo lại sol-habitats.jar bằng houses.mjs và make.py rồi chạy Eclipse/conquest.ps1. Cần giữ đủ tám cặp NBT/JSON trong minecraft-builds/planet-bosses-v4/populated. Dùng profile thử riêng, giữ nguyên phiên bản 0.9.9-alpha đến khi qua kiểm tra chiến dịch. Không chép đè profile đang chơi.

## V5 · Dựng cả chín điện

Chạy Eclipse/conquest.ps1 từ gốc với JDK, Python numpy và nbtlib, Node và minecraft-builder-skill. v5assets.ps1 dựng Đài Thiêu Nhật, nhà và addon solhab 1.2.0. Gói cần 107 mục CurseForge khi solrpg được đóng trong overrides và có 99 bảng loot solhab. Redstone Pen 1.11.42 khai báo Minecraft [1.21] nên loại khỏi manifest. Sau đóng gói dùng python Eclipse/check_v5.py để đếm cấu trúc và sinh dữ liệu dựng ảnh.
