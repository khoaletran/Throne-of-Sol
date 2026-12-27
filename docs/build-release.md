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
5. **Đồng bộ sang CurseForge** khi Minecraft đã thoát hẳn. Chép riêng các tệp cần cập nhật từ `Eclipse/dist099/overrides/` sang `C:\Users\Hi\curseforge\minecraft\Instances\Throne Of Sol\`. Với `mods/solrpg.jar`, chép sang tệp tạm cùng thư mục, đối chiếu SHA-256 rồi thay thế nguyên tệp. Ghi đè khi Java còn mở JAR có thể gây `ZipException` và texture tím đen dù tệp trên đĩa đã đủ.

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

## 1.1.4 Balance Test

Gói CurseForge dùng `Eclipse/balance_pack.py`, `starter_bow.py` và `release6.py`. Bốn JAR dùng để biên dịch nằm trong `Eclipse/__pycache__/xp/mods`, tải theo fileID trong balance_pack.MODS. Phân phối bằng manifest. Loại cả JAR và cấu hình Simple Vein Miner ra khỏi bản này. Không thêm Epicfied. Dùng The Awakening 1.26.1, file 10282228. Nhập ZIP vào profile mới và giữ riêng save chính.
Giữ ZIP 1.1.4 XP-test, Balance-test và Mob-Balance làm đầu vào và bản đối chứng.

## 1.1.5 Frontier Test

Chạy `python -X utf8 Eclipse/build_balance.py` từ gốc. Đầu vào là bản 1.1.4 XP-test cùng các gói trong Eclipse/resources/sol. Script kiểm tra mã băm hàm dựng Tu Viện, chạy CampaignXpTest, MobBalanceTest, kiểm tra bytecode và ZIP, ghi bản LOCAL cùng SHA-256 vào Eclipse/Throne-Of-Sol-1.1.5. Cài cả ZIP vào profile riêng để JAR và datapack cùng phiên bản. Dùng bản sao save khi thử.

Khi thay hình học, tái tạo đúng tài nguyên trước khi đóng gói. Các script Python đọc nbtlib từ môi trường hoặc Eclipse/__pycache__/landscape/lib.

- `python -X utf8 Eclipse/export_arena.py` dùng JDK 23 và lớp ArenaDraw trích từ TrainingGround để tạo kael.nbt, gồm bảng móng riêng. Đầu vào là JAR trong Mob-Balance.
- `python -X utf8 Eclipse/abbey_templates.py` chuyển phần hình học từ build/hub trong XP-test thành abbey.zip. Giữ lệnh điều kiện, NPC và các socket tại chỗ.
- `node .agents/skills/minecraft-builder-skill/scripts/run-build.mjs minecraft-builds/sol-worldgen/plaza.mjs --name plaza --out-dir minecraft-builds/sol-worldgen --data-version 3955` dựng quảng trường. Chạy `python -X utf8 Eclipse/frontier.py` để ghép mẫu này với nhà trong Balance-test và tạo frontier.zip.

## 1.1.5 Frontier MP fix

build_balance.py chạy thêm RaceFormsTest và xuất Throne-Of-Sol-1.1.5-Frontier-MP-fix-LOCAL.zip. Kiểm tra bằng python -X utf8 Eclipse/check_frontier.py. Với profile đã dùng Frontier Test 1.1.5, đóng game và thay đúng mods/solrpg.jar trên cả hai máy bằng bản trong overrides/mods của ZIP mới. Không cài hai bản SolRPG cùng lúc.


## 1.1.5 Coop

Dựng bằng `python -X utf8 Eclipse/build_balance.py`, kiểm tra bằng `python -X utf8 Eclipse/check_frontier.py`. Với profile Frontier MP fix, thoát game và thay mods/solrpg.jar trên máy chủ và các máy khách. Khi Activate đang trống, mod đọc phím đơn của vòng chọn cũ từ options.txt để chuyển sang Activate.

Cấp bù theo từng thế giới bằng serverconfig/sol-key-recovery.properties với mỗi dòng dạng UUID=0 (0 là Sao Thủy, chỉ số chương từ 0 đến 7). Khi người chơi ở bước 2 của chương tương ứng, cấp chìa một lần và đưa đến bước 4 để tự mở cổng. Không đưa cấu hình cá nhân vào gói phát hành.


Bản Coop dùng thêm hai file NeoForge 1.21.1 trong thư mục Coop (Controlling 19.0.7 và Searchables 1.0.2). Chạy python -X utf8 Eclipse/check_stations.py sau build để mô phỏng mặt sàn của 9 khu vực.


## Coop hành tinh

Coop hành tinh giữ project Artifacts 312353, file 8791899, loại Relics và Unbound khỏi manifest. Trước khi cập nhật save cũ cần sao lưu thế giới, kiểm tra vật phẩm/chiều không gian của người chơi và chuẩn bị bù đồ riêng. Khi thay thủ công phải đồng bộ cả solrpg.jar và tám JSON trong config/paxi/datapacks/eclipse/data/sol/worldgen/biome, gỡ Relics và Unbound trên các máy chơi cùng. Tài nguyên cloud1–8 do cloud_fields.py tạo và lưu trong resources/sol/sky. Test geometry chạy cùng build.


Thư mục Extras của phiên bản 1.1.5 chứa ba JAR NeoForge và resource pack Shrimp 0.4. Gói đầy đủ dùng manifest CurseForge cho ba mod và overrides/resourcepacks cho pack. Bản vá thủ công Planets-update.zip chứa các tệp thay đổi và hướng dẫn.

### Kiểm tra tài nguyên SOL
- Chạy `python -X utf8 Eclipse/magic/verify_magic.py --assets-only` để đối chiếu tài nguyên trong hai JAR với nguồn, kiểm tra xương cánh, model, âm thanh và icon. Bỏ tùy chọn này để kiểm tra thêm các chế độ thi triển. Khi thử trong game, kiểm tra log sau khi dùng chiêu và tìm `Failed to load texture: solrpg:`, `ZipException` hoặc `Failed to load solmodel`.

### Bản Thánh Vật
Dùng ZIP 1.1.5 Kael làm nền cho gói 1.1.5-Relics. Giữ manifest và các mod phụ thuộc. Biên dịch Sol, SolItems, Panel, RelicRecipes và RelicCrafting cùng nhau. JAR chứa solhub.mixins.json và data/solrpg/recipe. Khi đóng gói, đồng bộ công thức trùng ID trong Paxi, hướng dẫn trong patchouli_books và bản dịch config/ftbquests/quests/lang/en_us.snbt. Khi cập nhật gói cũ có Paxi, cần đồng bộ các JSON trùng tên để tránh ghi đè công thức vanilla.

### Relics MP Fix
Biên dịch cả RaceForms, RaceVisualLayer và Panel. Chạy RaceFormsTest với java -ea, sau đó thử RemotePlayer có dữ liệu 0|1, dữ liệu hỏng và trạng thái hợp lệ kế tiếp. Eclipse/package_relics.py kiểm tra liên kết của Panel và RaceVisualLayer với RaceForms trong JAR trước khi đóng gói. Từ 1.1.5-Relics chỉ cần thay mods/solrpg.jar trên các máy khách.

### Relics MP Gear
Bản này khôi phục sol/mixin/Gear.class giống bản Kael và đăng ký Gear trong solhub.mixins.json. Eclipse/package_relics.py kiểm tra cả hai trước khi đóng gói. Với profile Relics MP Fix, thay mods/solrpg.jar trên máy chủ hoặc máy mở LAN và các máy khách. Chặn hao bền mới, giữ số hao mòn cũ.

## 1.1.6

Chạy python -X utf8 Eclipse/release116.py từ gốc với bản Mob Skills 1.1.5, classpath mobskill/compile.args và ba JAR theo inputs trong Eclipse/__pycache__/v116. Sau kiểm thử chạy lại với đối số package để xuất JAR, ZIP cập nhật, ZIP CurseForge và SHA256.

## 1.1.7

Từ thư mục gốc, chạy python -X utf8 Eclipse/release117.py với gói 1.1.6, ba JAR công trình của 1.1.6 và bộ mod của profile Throne Of Sol. Kiểm tra JAR trong Eclipse/__pycache__/v117, sau đó chạy python -X utf8 Eclipse/release117.py package. Gói Update giữ các tệp công trình và nhiệm vụ của 1.1.6. Người đã có 1.1.6 chỉ cần thay solrpg.jar.

## 1.1.8

Dùng gói 1.1.7 và classpath của 1.1.6. Chạy python -X utf8 Eclipse/release118.py để biên dịch và tạo JAR thử. Sau kiểm thử chạy python -X utf8 Eclipse/release118.py package để đóng gói mod đơn, bản Update và gói CurseForge. Không cần trộn lại sáu finds cũ.

## 1.1.9

Chạy python -X utf8 Eclipse/release119.py dùng bản 1.1.8 và classpath v116. JAR dùng ChestRoll sau bước sinh loot và bỏ bộ chỉnh loot expedition_gear cũ để không quay hai lần. Sau kiểm thử chạy python -X utf8 Eclipse/release119.py package. Từ 1.1.8 có thể cập nhật bằng cách thay solrpg.jar ở cả hai phía.

## Nhánh agent/codex/sol-rituals

Tài nguyên đã chuyển đổi nằm trong Eclipse/resources. Đặt hai tệp SOL-V11-ALL-20-SOURCE-1.zip và SOL-V11-ALL-20-SOURCE-2.zip cùng thư mục. Chạy `python -B -X utf8 tools/import_sol_boss.py "<thư mục chứa hai ZIP V11>"`. Hiệu ứng vẫn đọc từ art/sol-boss/SOL_VFX_212_ASTRA_SOURCE.zip. Chỉ cần nhập lại khi thay nguồn. Bản build dùng tài nguyên đã chuyển đổi. Biên dịch bằng `python tools/build_mod.py`. Với bản chiến dịch dùng Paxi, chạy `python -X utf8 tools/ritual_overlay.py "<thư mục config của bản chiến dịch>"` để tạo dist/SOL-Rituals-campaign-overlay.zip. Script đọc chương và bản dịch hiện hữu, chỉ ghi gói trong dist. Dùng overlay cùng JAR trên bản sao đúng profile, không tự chép vào live. Đây là nâng cấp cho chiến dịch có sẵn, JAR độc lập không chứa đủ map, FTB hay hàm datapack.
