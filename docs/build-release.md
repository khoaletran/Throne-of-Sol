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

### Phát hành 1.0.0

Chạy python -X utf8 Eclipse/release100.py sau khi dựng ZIP Conquest V5 để tạo Core 1.0.0 và bản LOCAL. Giữ nguyên ZIP nguồn khi chờ duyệt. Sau khi tải JAR lên dự án 1874129, dùng --file-id với ID tệp thực tế để tạo ZIP tham chiếu Core qua manifest. Script đọc Project ID từ curseforge_core.json, không thay cấu hình build 0.9.9. Xem Eclipse/Throne-Of-Sol-1.0.0/CURSEFORGE.md về hai mod còn trong overrides.

### Bản LOCAL 1.1.0 beta
Từ gốc chạy python -X utf8 Eclipse/release6.py. Nguồn là ZIP LOCAL 1.0.0 đã đóng băng. Bản mới biên dịch các lớp thay đổi và addon, giữ lớp TrainingGround cũ, tạo NBT tủ máy bằng minecraft-builder-skill và chuyển đổi datapack. Không dùng release100.py để ghi đè nguồn. ZIP cho thử nghiệm nội bộ, không gửi lên CurseForge.

## LOCAL 1.1.1 beta

Chạy `python -X utf8 Eclipse/release6.py` từ gốc rồi `python Eclipse/check_courts6.py`. Cần bản LOCAL 1.0.0 gốc, JDK 23 với --release 21, Node, minecraft-builder-skill, compile.txt và các JAR từ __pycache__/habitats/client/mods. Bản này dùng Create 7963363, Create Refraction & Optics 9480984 và PneumaticCraft 9363728 theo manifest. Cài cả ZIP trên profile riêng để đồng bộ JAR và datapack. Script assemble và conquest đời trước chỉ dùng lại bước dựng tài nguyên, không xuất bản LOCAL này.

## LOCAL 1.1.2 beta

Chạy python -X utf8 Eclipse/release6.py rồi python Eclipse/check_courts6.py. Script trích riêng phần vẽ võ đài trong TrainingGround.java thành ArenaDraw.java ở thư mục tạm, giữ lớp huấn luyện gốc của bản 1.0.0. Kiểm tra thứ tự fill, setblock và summon qua các đợt nhỏ của tám phế tích và chín sân. ZIP nằm trong Eclipse/Throne-Of-Sol-1.1.2. Phải cập nhật đồng thời datapack và JAR qua bản LOCAL. Không cập nhật riêng solrpg.jar.
Bản LOCAL 1.1.3 loại Locks Neoforked (1767458) khỏi manifest và modlist khi dựng từ ZIP cũ. Giữ Lootr. Với profile cũ, tắt JAR Locks trước khi mở lại game và sao lưu thế giới trước khi nâng cấp.
Bản 1.1.4 dùng danh sách Eclipse/resources/sol/darkfantasy.tsv để chép 110 model và 110 PNG vào solrpg.jar. Gói tài nguyên độc lập Throne-of-Sol-DarkFantasy-110.zip dùng cho profile 1.21.1 đang cài.
