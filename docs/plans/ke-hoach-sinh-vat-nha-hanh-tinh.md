# Throne of Sol · Kế hoạch đa dạng sinh vật và nhà ở

Thiết kế ban đầu cho Minecraft 1.21.1 NeoForge. Xem [kết quả triển khai](../../Eclipse/habitats/QA.md) và [luật hiện hành](../world-conquest.md) để đối chiếu các thay đổi sau thử nghiệm.

## Những chỗ gây lặp

- [rpg99.py](../../Eclipse/rpg99.py#L66) đặt bốn nhà 5 × 5 quanh tâm làng tại ±4. Cùng mặt bằng, vị trí cửa, giường và đèn. Nghề khác nhưng không gian làm việc hầu như giống nhau.
- [forge.py](../../Eclipse/forge.py#L82) khởi tạo một mục monster cho mỗi biome hành tinh. Mod khác có thể bổ sung bảng này khi nạp. Kiểm tra bảng sau khi nạp trước khi chốt số lượng. Trái Đất sử dụng Overworld.
- [V4](../../minecraft-builds/planet-bosses-v4/build.py) có dãy nhà thợ, phòng tạc vách, kho và nhà ven vực lặp trong từng khu. Chỉnh mẫu khu cuối chương riêng với làng Waystone. Không sửa lõi V1 và mốc nhiệm vụ.

## Mod cần thử trên profile riêng

| Ứng viên | Mục đích | Điều kiện giữ lại |
|---|---|---|
| [Nether Depths Upgrade](https://www.curseforge.com/minecraft/mc-mods/nether-depths-upgrade) | Cá dung nham cho Sao Thủy, thử Obsidianfish và Magma Cube Fish. | Thử được trong hồ dung nham của sol:thuy. Kiểm tra nguồn quặng, đồ câu, phụ thuộc và thay đổi ở Nether. |
| [Deep Blue](https://www.curseforge.com/minecraft/mc-mods/deep-blue) | Kỳ lân biển, cá mặt trăng, cá voi lưng gù và mực lớn cho vùng nước phù hợp. | Đo độ sâu, thể tích nước thật và khoảng quay đầu. Không đặt cá voi trong bể, không thả loài săn mồi vào đường nhiệm vụ. |
| [Xenofall](https://www.curseforge.com/minecraft/mc-mods/xenofall) | Thử Probe Drone trên đảo xa và Skitterling ở ống bỏ hoang. | Cần GeckoLib. Mod còn có 7 dungeon và boss. Chỉ giữ nếu tách được phần đó cùng loot ngoài tiến trình. |
| [In Control!](https://www.curseforge.com/minecraft/mc-mods/in-control/files/9321501) | Phương án dự phòng nếu cấu hình mod và biome modifier chưa đủ lọc vùng. | Thử luật trên mob sinh tự nhiên. Không chặn summon của nhiệm vụ, NPC, lính gác, thú nuôi hoặc đợt boss. |

Các dự án có bản NeoForge 1.21.1. Chưa kiểm tra tương thích tổ hợp. Bỏ qua [Stellix](https://www.curseforge.com/minecraft/mc-mods/stellix-beyond-the-sky) ở vòng này vì thêm sáu thế giới và tuyến nhiệm vụ song song. [Alex’s Mobs Neo](https://www.curseforge.com/minecraft/mc-mods/alexs-mobs-neo) là lựa chọn dự phòng nếu thiếu động vật tự nhiên, bản port không chính thức, cần [Citadel](https://www.curseforge.com/minecraft/mc-mods/alexs-mobs-neo/relations/dependencies).

## Thiết kế từng hành tinh

Mỗi hàng là một kho mẫu để chọn theo vị trí, không phải xây đủ sáu nhà trong làng 15 × 15. Sinh vật là ứng viên thử nghiệm. Với loài từ mod hiện có vẫn phải kiểm tra điều kiện sống, AI và vật phẩm rơi ngoài dimension gốc.

| Hành tinh | Sáu mặt bằng và chức năng | Phân bố đề xuất |
|---|---|---|
| Sao Thủy | Nhà thợ liền vách, nhà góc có sân than, xưởng thông tầng, kho sàn nâng, quầy ăn dưới cầu, phòng trực chân trụ | Grottol ven quặng, Strider bãi nóng, cá obsidian và cá magma ở hồ xa khu ở. |
| Sao Kim | Nhà lọc mái thấp, phòng van chữ L, nhà bể lõm, nhà máy ống dài, nhà nghỉ quanh giếng trời, trạm gió trục đứng | Lantern trong vườn lọc, Magma Cube nhỏ ở khe nóng, Skitterling thử trong đường ống. Không tạo hệ cá nước thường ở chiều ultrawarm. |
| Sao Hỏa | Nhà hang lệch cửa, trại giường tầng, kho nhiều hốc, vọng gác treo, chợ khe đá, trạm đổi bờ | Armadillo ở bãi đá, thỏ ven trại, Death Worm hiếm tại bãi cát tương thích cách xa làng. |
| Sao Mộc | Nhà bậc dốc, trạm cáp, xưởng dầm xiên, nhà gác cổng, kho áp sườn, trạm thu sét | Sheepuff trên thềm cỏ, Hippogryph ở mỏm cao, Zephyr ngoài tuyến leo. |
| Sao Thổ | Nhà bến dài, vườn kính, phòng bản đồ, xưởng thấu kính, nhà trọ hai cánh, chòi quan trắc | Aerbunny trong vườn, Moa trên đảo rộng, Aerwhale ngoài cung. Drone hiếm nếu Xenofall đạt thử nghiệm. |
| Thiên Vương | Nhà tuyết bán âm, phòng calcite có hiên, trạm sưởi, kho lạnh, nhà cầu gỗ, hốc thợ băng | Dê trên sống núi, cáo tuyết ở chân núi, gấu trắng ngoài băng. Chỉ thử kỳ lân biển ở vùng nước đủ sâu. |
| Hải Vương | Nhà cọc, nhà ngõ có gác, thư viện hai cánh, phòng quan sát dưới kính, trạm bơm, kho neo thuyền | Hippocampus ở vịnh, cá mặt trăng ngoài bến, mực lớn dưới vực và cá voi xa bờ nếu có biển sâu. Không thêm nước vào tầng khô. |
| Trái Đất | Hốc rễ, sàn chạc cây, nhà vườn rủ, hiệu thuốc thân rỗng, lán cầu dây, phế tích có rễ ôm | Pixie trong tán, ong ở vườn, Foliaath ở rìa rừng, Amphithere trên cao. Giới hạn thay đổi ở vùng chiến dịch vì dùng chung Overworld. |

## Cách tạo khác biệt trong một làng

1. Duy trì trụ trung tâm, bốn cửa ±7 và thang. Giữ bốn NPC, nghề, trạm việc, lối tới giường và lính gác. Làng hiện tại không đủ chỗ cho bốn nhà lớn. Dùng lõi làm quảng trường và hai quầy nhỏ, nối thêm cụm nhà trên các lô đã khảo sát địa hình.
2. Dự kiến 6 mẫu gốc mỗi hành tinh, tổng 48 mẫu. Mỗi khu chọn ít nhất 4 công năng khác nhau. Mẫu mới phải khác ít nhất hai yếu tố trong mặt bằng, kết cấu đỡ, cao độ sử dụng và cách vào. Xoay, đổi vật liệu, đổi mái hoặc thêm đồ chỉ tính là biến thể.
3. Chuẩn bị hai cách bố trí nội thất mỗi mẫu. Phòng ở có góc nghỉ, xưởng có luồng nhập liệu và bàn nghề, kho có lối dỡ hàng. Giữ tầm nhìn đường chính. Hàng xóm không lấy trùng mặt bằng. Mỗi nhóm 6 lô có tối đa 2 bản cùng mẫu, cách nhau ít nhất 2 lô.
4. Chọn ổn định bằng seed, hành tinh và tọa độ. Khảo sát dốc, nước, chiều cao thông thủy, va chạm và đường đi trước khi chọn lô. Nếu thiếu đất, dùng mẫu nhỏ phù hợp, không san bằng cả khu. Không thay nhà ở save cũ hoặc ghi đè cờ sol-landscape-v1.
5. Với V4, giữ tuyến và vùng đánh, chia lại nhịp dãy nhà. Ví dụ phố thợ Sao Thủy xen hai nhà hẹp, một sân than, một xưởng rộng và một nhà góc. Ở Sao Hỏa, một số cửa dẫn vào nhiều phòng chung phía sau vách. Ở Hải Vương, ngõ dẫn xuyên khối nhà tới hiên nhìn xuống tầng dưới.

## Thứ tự thử và tiêu chí duyệt

- Đợt 1 · Sao Thủy và Hải Vương. Chụp hiện trạng ở ba seed. Dựng 12 mẫu nhà và thử từng mod sinh vật riêng, sau đó thử kết hợp. Ưu tiên kiểm tra hồ dung nham và vùng nước có thật.
- Đợt 2 · Sao Mộc, Sao Thổ và Thiên Vương. Thử loài bay, đường chuyển tầng, mép vực và tìm đường của NPC.
- Đợt 3 · Sao Kim, Sao Hỏa và Trái Đất. Kiểm tra vùng nóng, nền cát và phạm vi Overworld. Chỉ thêm Xenofall nếu kiểm soát được dungeon.
- Mỗi nơi ghi tần suất gặp loài, số thực thể hoạt động, thời gian tick và FPS ở cùng cấu hình. Mục tiêu ban đầu là có loài thường gặp, loài theo địa hình và loài hiếm. Không ép đồng loạt khi môi trường không phù hợp. Không sinh tự nhiên trong vùng đánh, trong nhà kín hoặc ngay điểm đáp. Kiểm tra cả khi tải lại chunk và khi hai người chơi đứng gần nhau.
- So sánh ảnh mặt bằng bỏ mái, bóng xám, góc đi bộ và nội thất. Duyệt khi nhận được ít nhất bốn công năng trong cùng khu mà không cần nhìn màu, NPC dùng được giường và bàn nghề, trụ và đường nhiệm vụ thông, không nhân đôi sau khi tải lại. Mục tiêu hiệu năng thử nghiệm là p95 MSPT tăng không quá 10% so với cùng cảnh trước thay đổi và vẫn dưới 50 ms.

## Rương và hành vi sinh vật · Đề xuất thử nghiệm

Conquest đã có sáu hạng loot trong conquest.py và rương theo hạng ở Conquest.java. V4 có thùng trang trí chưa gắn loot. Giữ riêng phần thưởng Conquest, phế tích chìa và boss. Không tự động biến mọi thùng trang trí thành rương thưởng.

| Hành tinh | Rương tiếp tế / rương khám phá | Chủ động tấn công | Chỉ phản công khi bị đánh |
|---|---|---|---|
| Sao Thủy | Quầy ăn / sàn cầu trục trên kho quặng | Magma Cube ngoài lò | Bọ giáp quặng ven mỏ |
| Sao Kim | Trạm nghỉ / sau gối đỡ ống nén | Skitterling ở ống bỏ hoang | Cua đồng trong sân ngưng tụ |
| Sao Hỏa | Trạm đổi bờ / hốc kho sau cầu sửa | Husk trong trại bỏ hoang | Thằn lằn đá ở chân vách |
| Sao Mộc | Nhà gác / hiên bảo trì máng dẫn | Zephyr ở sườn ngoài | Dê sừng đá trên thềm cỏ |
| Sao Thổ | Bến / dưới bậc đọc góc | Drone ở đảo quan trắc xa | Bọ kính trong vườn |
| Thiên Vương | Trạm sưởi / hốc sau gân băng phía tây | Stray ở hang ngoài | Thú lông tuyết ở bờ băng |
| Hải Vương | Bến / phòng bơm bên tuyến khô | Drowned ở vịnh ngập | Cua giáp ở kè nước |
| Trái Đất | Lán thuốc / ban công chạc cây | Foliaath ở rìa rừng | Bọ rễ trong hốc cây |

Tên loài phản công là ý tưởng thiết kế, chưa phải ID mob đã xác minh. Ưu tiên tìm loài có AI phù hợp trong mod đã cài. Nếu không có, thử biến thể riêng theo vùng. Drone và Skitterling phụ thuộc việc duyệt Xenofall. Không đổi AI toàn cục của loài gốc.

- Mỗi làng chọn 4–5 rương tiếp tế ở các công năng khác nhau. Mỗi quần thể cuối chương thử 8–12 rương khám phá ở nhánh phụ, 3–4 rương có lính canh và 2 rương bí mật, tổng 13–18 rương. Giữ tổng giá trị đồ hiếm theo chương, chia nhỏ vật tư thường giữa nhiều điểm. Vị trí bí mật phải có dấu hiệu và đường về. Không tính rương sự kiện có sẵn. Không đặt rương trong vùng né hoặc chắn mốc nhiệm vụ.
- Chọn điểm theo seed và ID công trình. Gắn loot table khi đặt lần đầu. Không đặt lại rương đã mở hoặc bị phá khi tải lại chunk. Kiểm tra mở nắp, mặt đứng, chống thưởng trùng từ Global Loot Modifiers và không rơi chìa, ấn hay đồ vượt chương.
- Rương tiếp tế có thức ăn, đuốc và vật liệu sửa chữa. Rương khám phá có nguyên liệu địa phương. Rương canh và bí mật dùng mức thưởng theo chương, kiểm tra tương quan với Conquest trước khi chọn hạng. Không bắt người chơi đánh loài phản công để lấy vật phẩm bắt buộc.
- Tách loài hiền, phản công và chủ động. Độ hiếm là thuộc tính độc lập. Thử tỷ lệ cá thể 40/30/30 ngoài khu an toàn, giữ tổng mật độ sinh vật tự nhiên để tăng gấp đôi số cá thể chủ động dự kiến, tối đa 5% tổng số cá thể là hiếm. Loài hiền bỏ chạy. Loài phản công không nổi giận khi đến gần hoặc mở rương, chỉ nhắm người gây sát thương trực tiếp hoặc chủ mũi tên. Thử ngừng truy đuổi sau 10 giây không bị đánh hoặc khi mục tiêu cách trên 24 khối.
- Loài chủ động tuần tra vùng nguy hiểm, có thể phát hiện người chơi trước khi bị đánh. Thử 4–5 con chủ động ở một điểm canh, mỗi nhóm bảo vệ một rương. Đặt các nhóm ngoài tầm phát hiện lẫn nhau, không cộng dồn với đợt Conquest. Tránh đường hẹp bắt buộc, mép cầu, bãi đáp và Waystone. Không kéo giao tranh vào làng hoặc sân boss.
- QA hai người chơi. A đi ngang và mở rương, B đánh sinh vật trung lập bằng cận chiến rồi thử lại bằng cung. Chỉ B bị phản công. Kiểm tra mất mục tiêu, quay về, sát thương môi trường, NPC, thú nuôi, tải lại save và rương không tái sinh.
