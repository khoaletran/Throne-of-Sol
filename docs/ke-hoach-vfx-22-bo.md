# Kế hoạch nâng cấp hiệu ứng cho 22 bộ năng lực

Đề xuất thiết kế cho 107 chiêu chính và 3 biến thể Đại Hình. Fenrir, Nemea và Roc mỗi bộ có 4 ô. Các bộ còn lại có 5 ô. Không tính bốn bộ ngoài danh sách thức tỉnh. Giữ sát thương, hồi chiêu, Mana, điều kiện kích hoạt và vùng va chạm hiện hành.

## Chọn lớp hiển thị

| Mức | Lệnh sẵn có | Lớp đề xuất |
|---|---|---|
| Nhẹ | `/solfx low` | Hình chính, hướng, vùng nguy hiểm, thời hạn và nhịp trúng. Tắt rung. |
| Trung bình | `/solfx standard` | Mặc định. Giữ toàn bộ tín hiệu Nhẹ, thêm chuyển động phụ, vệt và phản hồi tiếp xúc. |
| Cao | `/solfx cinematic` | Giữ hai lớp trước, thêm chi tiết vật liệu, hạt, phản ứng môi trường và dư ảnh có giới hạn. |

**Menu đề xuất** — Trong phần hiệu ứng, chọn mức chung và đặt giới hạn riêng cho chiêu của mình, đồng minh và người khác. Từng nhóm Vệt, Hạt, Quầng sáng và Dư ảnh có lựa chọn Theo mức chung, Tắt, Nhẹ, Trung bình, Cao. Chỉ áp dụng cho phần trang trí. Không ẩn đường đạn, tường tơ, điểm rơi, sát thương kéo dài hay dấu ngắt chiêu. Đổi mức giữa trận không khởi động lại hoạt ảnh.

**Khả năng tiếp cận** — Giữ công tắc giảm chớp, rung và thay đổi góc nhìn độc lập. Giảm chớp được ưu tiên ở cả mức Cao. Dùng hình dáng phân biệt vùng hồi và vùng gây hại. Khi camera nằm trong model lớn, làm mờ phần che tầm nhìn, giữ đường biên.

## Thứ tự thực hiện

1. **Nền tảng và mẫu thử** — Mở rộng cấu hình trong SpellMotion, dùng chung cho MagicScene, ChargeFx, SolLayers, SolVfxEngine, MicroPixelFx và các bộ vẽ riêng. Thử Hội Tụ, Nhật Viêm, Hồi Lưu, Dấu Giờ, Thập Lục Thần Giáo, Thiên La và Ưng Hóa trước. Chốt ba mức bằng ảnh cùng góc máy.
2. **Hỏa, Ánh Sáng, Thủy, Lôi, Hạt Nhân** — Ưu tiên đường ngắm, điểm rơi, vùng nước và kiểm tra texture. Nhật Viêm xuất phát trên đầu người chơi. Hội Tụ giáng từ trời xuống vùng đã khóa.
3. **Tơ Tuyến, Khe Giờ, Trọng Lực, Bóng Tối, Dịch Chuyển, Cắt Không Gian** — Đồng bộ dấu neo, đường cắt, ranh giới và thời gian tồn tại. Dấu Giờ và Đoạt Tuổi đặt ngay tại điểm ngắm. Giữ trần 2–3 model giáo tơ.
4. **Băng, Gió, Mộc, Thạch** — Bám bề mặt, hướng lực và thời điểm khôi phục địa hình. Thử trên bậc thang, nước, dốc và dưới mái.
5. **Phân Thân, Hộ Linh, Fenrir, Nemea, Roc, Cự Thể, Kiếm Linh** — Đồng bộ xương, vũ khí, tỉ lệ và trạng thái. Bao gồm ba ô thay thế khi bật Đại Hình. Thử đứng, chạy, nhảy, bay, đổi dạng và hủy chiêu.
6. **Kiểm thử và phát hành** — So sánh với JAR hiện tại trên cùng máy, cùng thế giới thử và cùng góc nhìn. Đóng gói khi không còn sai lệch cơ chế và lỗi asset.

## Tiêu chí nghiệm thu

- 110 trường hợp × 3 mức × 2 góc nhìn = 660 lượt kiểm tra cơ bản. Chụp lúc bắt đầu, trúng và kết thúc. Đối chiếu vị trí, số nhịp, mục tiêu và thời gian với máy chủ. Kiểm tra thêm ngắt tụ, đổi bộ, hết hạn, rời thế giới và đổi mức giữa chiêu.
- Kiểm tra riêng đường dẫn, chữ hoa thường, PNG, model, clip xương và texture phát sáng trong JAR. Chạy trong game để phát hiện tím đen, vật liệu quá tối, model lặp và vùng che tâm.
- Thử 1, 4 và 8 người cùng tung chiêu. Ghi thời gian khung hình trung vị và phân vị 95, số model, hạt và lần vẽ. Mục tiêu ban đầu cho Nhẹ là phân vị 95 không cao hơn bản cũ cùng mức. Chốt giới hạn sau lần đo đầu tiên.
- Khi quá tải, giảm dư ảnh và hạt ở xa trước, sau đó giảm vệt phụ. Dùng chung một mốc thời gian và tọa độ cho mọi lớp. Không sinh thêm thực thể, đòn đánh hoặc gói mạng chỉ để tăng độ đẹp.
- Đối chiếu riêng Cự Thể vì cấu hình bấm và giữ của ba ô đang lệch với bài kiểm tra tổng. Giữ nguyên cách kích hoạt hiện hành trong đợt nâng hiệu ứng.

## Chi tiết từng chiêu

Các cột cộng dồn từ trái sang phải. ĐH là biến thể Đại Hình. Đây là hình ảnh đích, một số thành phần đã có sẵn.

### 1. Hỏa

| Ô | Chiêu | Nhóm | Nhẹ | Trung bình thêm | Cao thêm |
|---|---|---|---|---|---|
| 1 | Hỏa Đạn | Đạn | Đốm lửa bay đúng tâm, lóe ở điểm chạm | Đuôi lửa thuôn theo vận tốc | Tia lửa bắn ra khi va chạm |
| 2 | Hỏa Quyền | Cận chiến | Nắm đấm mở thành nón lửa | Vệt rực bám khớp tay | Tia lửa xòe sang hai bên theo cú đấm |
| 3 | Hỏa Bộ | Lướt | Vệt cháy đánh dấu đúng đoạn đường còn gây bỏng | Ngọn lửa nghiêng theo hướng lướt | Tàn lửa tắt dần từ đầu đường |
| 4 | Hỏa Cầu | Đạn | Quả cầu lửa bay đúng tâm, hiện biên nổ | Ngọn lửa cuộn quanh lõi sáng | Sóng nhiệt và tia lửa tỏa ra, giữ thoáng tâm ngắm |
| 5 | Nhật Viêm | Trên đầu | Mặt trời lớn dần trên đầu người chơi rồi lao tới điểm ngắm | Hai vành lửa nghiêng ngược chiều, đuôi cháy lúc phóng | Cột lửa lệch pha và bốn vòng nhiệt khớp bốn nhịp đốt |

### 2. Lôi

| Ô | Chiêu | Nhóm | Nhẹ | Trung bình thêm | Cao thêm |
|---|---|---|---|---|---|
| 1 | Điện Châm | Tia | Tia điện gấp khúc nối đúng hai đầu | Nhánh ngắn tắt dần | Hồ quang ôm mục tiêu vừa trúng |
| 2 | Lôi Giáng | Từ trời | Dấu sét trên nền rồi một trục sét giáng | Nhánh điện tỏa sát đất | Tàn điện phản chiếu trên mặt nước |
| 3 | Thiểm Bộ | Lướt | Đường điện còn sáng suốt thời gian gây sát thương | Bóng người tan tại điểm đi | Nhánh điện bật tại chỗ đối thủ cắt ngang |
| 4 | Liên Lôi | Chuỗi | Tia nối đúng thứ tự mục tiêu | Nút sáng nhảy qua từng mắt xích | Vòng điện nhỏ ở đích cuối, tránh tạo nhánh giả |
| 5 | Thiên Lôi | Từ trời | Báo riêng từng điểm sét sắp đánh | Mây giông mỏng và tia phân nhánh | Vòng sấm lan trên nền, gộp các vệt xa |

### 3. Thủy

| Ô | Chiêu | Nhóm | Nhẹ | Trung bình thêm | Cao thêm |
|---|---|---|---|---|---|
| 1 | Roi Triều | Dải | Roi nước cong từ tay đến điểm quất | Bọt văng tại đầu roi | Màng nước kéo giãn rồi đứt thành giọt |
| 2 | Hồi Lưu | Mặt đất | Xoáy phẳng bám nền, mũi dòng hướng vào tâm | Hai dải bọt xoay khác tốc độ | Giọt nước trượt xoắn vào lõi rỗng |
| 3 | Màng Nước | Bám thân | Viền nước ôm người, tâm nhìn trong | Gợn khi đỡ đạn | Hơi nước bốc khi dập lửa |
| 4 | Triều Đảo | Mặt đất | Chân xoáy cố định, cột nước dựng lên | Vành bọt mở theo nhịp hất | Thân cột tách dải rồi rơi thành mưa |
| 5 | Sóng Rút | Hội tụ | Hai mặt sóng ép vào đúng tâm đã khóa | Bờm sóng cuộn và đường va chạm | Màn bụi nước bắn lên ở giao tuyến rồi rút |

### 4. Bóng Tối

| Ô | Chiêu | Nhóm | Nhẹ | Trung bình thêm | Cao thêm |
|---|---|---|---|---|---|
| 1 | Mực Đêm | Mặt đất | Vũng mực có biên rõ, bám mặt nền | Gợn mực dưới chân nạn nhân | Sợi khói thấp tan vào rìa |
| 2 | Bóng Mồi | Mặt đất | Hố tối nằm ngang, vòng hút co trước lúc sập | Dòng tím chảy vào tâm | Mảnh bóng gập vào lõi khi kết thúc |
| 3 | Lẩn Bóng | Bám thân | Bóng chân trượt sát sàn, giữ quy tắc ẩn thân | Vạt tối sau gót chỉ cho người được phép thấy | Gợn khói khi trở lại hình dạng thường |
| 4 | Đoạt Ảnh | Mặt đất | Bàn tay trồi từ nền, khép lúc ghim | Dây bóng siết quanh chân | Vết ngón tay rạn ra rồi tan |
| 5 | Nhật Thực | Mặt đất | Biên đầm lầy và điểm gai sắp trồi | Vệt tối lún quanh mục tiêu | Đĩa nhật thực phía trên, vành sáng tàn khi vùng khép |

### 5. Ánh Sáng

| Ô | Chiêu | Nhóm | Nhẹ | Trung bình thêm | Cao thêm |
|---|---|---|---|---|---|
| 1 | Tia Sớm | Tia | Tia vàng mảnh dừng ở khối chắn | Lõi trắng chạy tới đích | Sao nhỏ lóe ở đầu tia |
| 2 | Tách Quang | Chuỗi | Lăng kính và nhánh nối đúng mục tiêu | Mỗi nhánh mang một sắc riêng | Mặt cắt lăng kính xoay rồi tan thành phổ sáng |
| 3 | Xuyên Quang | Tia | Mũi kiếm sáng dọc trục xuyên | Vòng nhỏ ở từng mục tiêu trúng | Hai vệt sáng xoắn ôm đường kiếm |
| 4 | Màn Quang | Từ trời | Đánh dấu vùng Màn Quang và đường kiếm giáng | Gương phản quang theo nhịp duy trì | Mảnh kính sáng tách khỏi viền lúc kết thúc |
| 5 | Hội Tụ | Từ trời | Vòng báo nền, hào quang trên cao, cột sáng và sáu nhịp | Ba vòng xoay thu dần, tia dẫn và sóng chân cột | Dải vàng lam, bụi sao và quầng dịu khi chạm nền |

### 6. Băng

| Ô | Chiêu | Nhóm | Nhẹ | Trung bình thêm | Cao thêm |
|---|---|---|---|---|---|
| 1 | Mảnh Sương | Đạn | Ba mảnh sương đúng góc quạt | Đuôi băng xoay theo mảnh | Tinh thể vỡ theo hướng va chạm |
| 2 | Hàn Phong | Duy trì | Nón lạnh và dấu tích lạnh | Sương cuốn dọc mép nón | Hoa băng lớn dần rồi nứt khi ngắt |
| 3 | Trượt Băng | Lướt | Vệt trượt mảnh dưới gót | Cạnh băng sáng lúc rẽ | Bụi tuyết nghiêng theo quán tính |
| 4 | Băng Toái | Khóa đích | Khối băng ôm mục tiêu, vết nứt báo vỡ | Mạng nứt lan từ lõi | Mảnh băng văng thấp, tan nhanh |
| 5 | Đêm Trắng | Mặt đất | Biên vùng đóng băng và chân cột | Mặt băng lan theo nhịp lạnh | Tuyết xoắn và cực quang thấp ở rìa xa |

### 7. Gió

| Ô | Chiêu | Nhóm | Nhẹ | Trung bình thêm | Cao thêm |
|---|---|---|---|---|---|
| 1 | Lưỡi Gió | Đạn | Lưỡi liềm trong có cạnh sắc | Đường gió song song sau lưỡi | Bụi khí cuộn ở hai đầu |
| 2 | Đổi Luồng | Phòng thủ | Mặt quạt bật ra phía trước | Vệt cong tại điểm đổi hướng đạn | Sóng nén mỏng tan theo hướng đẩy |
| 3 | Phong Bộ | Bám thân | Dải nâng dưới chân và vai | Vệt gió đổi hướng theo vận tốc | Vòng khí bung khi tiếp đất |
| 4 | Mắt Xoáy | Mặt đất | Chân lốc cố định, phễu kéo lên | Dải xoắn phân tầng theo độ cao | Bụi địa hình bay vòng rồi rơi lúc tan |
| 5 | Bão Chéo | Mặt đất | Ranh giới bão cố định, hai dòng gió chéo | Vành cuốn chạy dọc biên | Lá và bụi có quỹ đạo, giữ tâm trong |

### 8. Mộc

| Ô | Chiêu | Nhóm | Nhẹ | Trung bình thêm | Cao thêm |
|---|---|---|---|---|---|
| 1 | Hạt Gai | Đạn | Ba hạt gai và điểm bén rễ | Chồi bật ra lúc chạm | Lá non bung rồi héo theo thời gian tồn tại |
| 2 | Rễ Neo | Mặt đất | Rễ trồi dưới chân mục tiêu | Nhánh quấn đúng vị trí trói | Đất vỡ nhỏ và rễ rút xuống khi hết trói |
| 3 | Vỏ Gỗ | Bám thân | Mảng vỏ gỗ ôm vai | Lá xoay theo nhịp hồi | Vân gỗ phát sáng từ trong ra ngoài |
| 4 | Ghép Cành | Quét | Cành quét ngang thành cung | Lá chỉ chiều gom mục tiêu | Nhánh nhỏ uốn theo lực rồi bật về |
| 5 | Rừng Thức | Mặt đất | Biên rừng, dấu rễ địch và dấu hồi đồng minh khác hình | Nhựa cây chạy theo từng nhịp | Tán lá thưa ở rìa, cánh hoa bay vào vùng hồi |

### 9. Thạch

| Ô | Chiêu | Nhóm | Nhẹ | Trung bình thêm | Cao thêm |
|---|---|---|---|---|---|
| 1 | Thạch Quyền | Cận chiến | Găng đá và hướng nón đấm | Mảnh đá bật theo lực | Vệt bụi bám chất liệu nền |
| 2 | Trụ Bazan | Mặt đất | Chân trụ báo trước khi đá xiên lên | Các tầng bazan trồi nối nhau | Mảnh cạnh trượt xuống sườn trụ |
| 3 | Bám Đất | Bám thân | Vòng đá sát gót | Phiến khóa vào nhau khi trụ | Vết rung nhỏ lúc chịu đẩy |
| 4 | Dội Chấn | Mặt đất | Ba đường chấn động lan đúng nhịp | Khe nứt nối từng vòng | Bụi và đá vụn bật theo mặt sóng |
| 5 | Địa Thành | Mặt đất | Trụ nâng và biên địa chấn | Các đợt nứt lan từ chân trụ | Đá nổi quanh rìa rồi rơi khi nền ổn định |

### 10. Cắt Không Gian

| Ô | Chiêu | Nhóm | Nhẹ | Trung bình thêm | Cao thêm |
|---|---|---|---|---|---|
| 1 | Vết Rạch | Kéo vẽ | Đường xem trước và vết cắt trùng thao tác kéo | Hai mép sáng tách ra | Mảnh không gian khép theo thời điểm phục hồi |
| 2 | Phân Tuyến | Đạn | Chữ X có một giao điểm rõ | Viền đôi lệch sắc | Giao điểm lóe một lần rồi tắt |
| 3 | Khe Gãy | Quét | Tay tụ sáng rồi quét ngang | Sóng rách theo mép chém | Mảnh kính trượt ra sau mặt cắt |
| 4 | Thiên La Trảm | Không gian | Vạch báo trước từng đường chém | Nhát chém hiện đúng thứ tự | Vết cắt cũ mờ nhanh để nhường nhát kế |
| 5 | Đoạn Giới | Không gian | Vòm giới hạn và dấu sắp rời vùng | Các mặt cắt chạy theo nhịp | Vòm tách thành phiến khi ngắt, không che tầm nhìn |

### 11. Trọng Lực

| Ô | Chiêu | Nhóm | Nhẹ | Trung bình thêm | Cao thêm |
|---|---|---|---|---|---|
| 1 | Áp Trọng | Mặt đất | Mặt phẳng ép và bóng chân vùng | Vạch dọc chỉ chiều ép xuống | Bụi nén tỏa ngang khi chạm |
| 2 | Kéo Tâm | Mặt đất | Đĩa ngang có lõi rỗng và chiều hút | Vành quỹ đạo tím co dần | Đá vụn xoắn vào tâm, không nâng đĩa |
| 3 | Bước Nhẹ | Bám thân | Bệ dưới chân đúng vật liệu | Vành lực dưới bệ | Mảnh cùng chất liệu lơ lửng quanh mép |
| 4 | Đảo Trọng | Mặt đất | Dấu nâng và chỉ báo đảo chiều | Vệt ngược theo mục tiêu | Vòng va đập hiện khi chạm sàn |
| 5 | Thiên Thạch Giáng | Từ trời | Một thiên thạch và bóng báo điểm rơi | Đuôi lửa xé mây | Vành khí nén trên đường rơi và mảnh đá khi chạm |

### 12. Khe Giờ

| Ô | Chiêu | Nhóm | Nhẹ | Trung bình thêm | Cao thêm |
|---|---|---|---|---|---|
| 1 | Dấu Giờ | Không gian | Một mặt số cố định ngay tâm ngắm, kim báo thời điểm vỡ | Vòng khắc co theo thời gian | Mảnh số dừng giữa không trung rồi rã |
| 2 | Đoạt Tuổi | Không gian | Một ấn cố định hiện ngay tại điểm ngắm | Kim quay ngược một nhịp | Cát thời gian rút khỏi mục tiêu trúng |
| 3 | Quay Về | Neo | Dấu chân lưu và vòng đếm hạn | Mũi kim đảo khi quay về | Dư ảnh chạy ngược về dấu cũ |
| 4 | Cầm Tù Khoảnh Khắc | Không gian | Biên cầu và dấu ngưng trên vật bị giữ | Hạt đứng yên trong cầu | Vết rạn lan khi giải phóng sát thương |
| 5 | Đại Đồng Hồ Nghịch Chuyển | Trên cao | Đồng hồ lớn trên vùng và biên tác động | Kim ngược, viền tăng tốc đồng minh | Bánh răng lệch trục và đuôi đạn đảo chiều |

### 13. Dịch Chuyển

| Ô | Chiêu | Nhóm | Nhẹ | Trung bình thêm | Cao thêm |
|---|---|---|---|---|---|
| 1 | Nháy Bước | Dịch chuyển | Cặp dấu vào và ra | Viền cổng gập theo hướng nhìn | Dư ảnh vỡ ở điểm đi, tụ ở điểm đến |
| 2 | Dấu Neo | Neo | Neo đặt dưới chân, báo còn hạn hoặc bị chắn | Viền thu dần theo thời hạn | Hai vòng khép đồng thời lúc quay về |
| 3 | Đột Kích Khe | Dịch chuyển | Khe sau lưng đích và dấu nổ trễ | Vệt chém tách khỏi dấu đếm | Mảnh khe hút vào rồi nổ tại đích |
| 4 | Ảnh Trả | Dịch chuyển | Hai vệt cắt chéo tách nhịp | Bóng mờ ở lần đổi hướng | Hai vết khép tại giao điểm |
| 5 | Tam Điểm Liên Trảm | Chuỗi | Năm nhát chớp quanh tâm đã khóa | Ba mốc và vệt nối theo nhịp | Đường dư ảnh ngắn, nhát cuối tỏa sao |

### 14. Phân Thân

| Ô | Chiêu | Nhóm | Nhẹ | Trung bình thêm | Cao thêm |
|---|---|---|---|---|---|
| 1 | Katsu! Kích Nổ | Triệu hồi | Dấu nổ trên từng bản sao thật | Sáng lần lượt theo chuỗi kích nổ | Mảnh bóng thu về sau mỗi vụ nổ |
| 2 | Dư Thân (Ô 2) | Triệu hồi | Dấu chân riêng cho phân thân của mình | Dải khói khi xuất hiện | Viền mờ báo sắp biến mất |
| 3 | Giả Thế (Ô 3) | Dịch chuyển | Hai dấu đổi chỗ và điểm nổ ở vị trí cũ | Bóng thế thân gập lại | Khói phân đôi theo hai hướng |
| 4 | Tam Ảnh (Ô 4) | Triệu hồi | Ba điểm xuất hiện xếp cung | Ba luồng khói nối nhịp | Cung mờ tan khi đội hình hoàn tất |
| 5 | Phân Thân Khổng Lồ | Triệu hồi | Bóng chân và thân bản sao khổng lồ | Dải sáng ráp hình từ chân lên | Bụi khi bước và tan lớp khi bị hạ |

### 15. Tơ Tuyến

| Ô | Chiêu | Nhóm | Nhẹ | Trung bình thêm | Cao thêm |
|---|---|---|---|---|---|
| 1 | Ngũ Sắc Tuyến | Quét | Năm sợi phân màu và ấn trên mục tiêu | Vệt cong theo tay | Lóe ở đầu sợi khi ấn được tiêu thụ |
| 2 | Mây Tơ / Kéo Rối | Neo | Đường móc đúng điểm bám hoặc nạn nhân | Móc mở ngạnh, dây căng khi kéo | Gợn mây khi đu và dao động tắt dần trên dây |
| 3 | Đạn Tơ Liên Thanh | Duy trì | Tia tơ liền theo đường ngắm | Xung sáng chạy theo nhịp bắn | Vệt chỉ cuộn ở đầu bắn, gộp các hạt xa |
| 4 | Thập Lục Thần Giáo | Đạn | Hai model giáo hội tụ, đủ năm nhịp trúng | Tăng lên ba model và vệt chỉ chéo | Giữ ba model, thêm vòng xuyên và tàn chỉ tại đích |
| 5 | Thiên La | Lồng | Giữ rõ thành và mái vòm đang co, lóe đúng nơi chạm | Vòng ngang mô tả độ cong và tốc độ co | Sợi rung cục bộ ở va chạm, không thêm lồng hay báo sát thương ở tâm |

### 16. Hộ Linh

| Ô | Chiêu | Nhóm | Nhẹ | Trung bình thêm | Cao thêm |
|---|---|---|---|---|---|
| 1 | Triệu Hồi Linh Tướng | Triệu hồi | Linh tướng sau vai, dấu chặn đạn | Viền tay lóe theo cú đánh | Mảnh khiên hội tụ khi chặn thành công |
| 2 | Liên Hoàn Linh Quyền | Duy trì | Nắm đấm bám trục ngắm | Vệt đấm luân phiên hai tay | Sóng khí nhỏ bật ở từng điểm trúng |
| 3 | Linh Trận & Hoán Vị | Neo | Biên trận và vị trí linh tướng | Đường nối khi hoán vị | Vành trận dội sáng lúc đẩy địch |
| 4 | Linh Phá Trảm | Quét | Đại kích bổ dọc theo tâm | Lưỡi sáng theo xương vũ khí | Vết nứt dọc tại điểm kết liễu |
| 5 | Hợp Linh · Thần Giáp | Bám thân | Giáp và hai tay bám khớp nhân vật | Đường sáng nối giáp | Linh khí thoát khỏi khe giáp khi ra đòn |

### 17. Fenrir

| Ô | Chiêu | Nhóm | Nhẹ | Trung bình thêm | Cao thêm |
|---|---|---|---|---|---|
| 1 | Truy Dấu | Khóa đích | Ấn nanh trên con mồi còn hiệu lực | Vòng hạn quanh dấu | Hơi lạnh mỏng tan khi mất dấu |
| 2 | Vồ Sườn | Lướt | Cung vồ và ba vệt vuốt | Sương lạnh bám đầu vuốt | Mảnh băng kéo ngược theo quán tính |
| 3 | Xé Mồi | Cận chiến | Hai hàm khép ở điểm cắn | Dấu nanh sáng nếu trúng con mồi | Băng vỡ theo hướng giật đầu |
| 4 | Lang Hóa | Biến hình | Dáng sói và khớp chạy rõ | Vệt lạnh ở bàn chân khi tăng tốc | Hơi thở và đuôi sương theo nhịp nhảy |

### 18. Nemea

| Ô | Chiêu | Nhóm | Nhẹ | Trung bình thêm | Cao thêm |
|---|---|---|---|---|---|
| 1 | Vuốt Nặng | Cận chiến | Quạt vuốt vàng đỏ | Đường lực theo cổ tay | Tàn lửa văng theo hướng đẩy |
| 2 | Uy Gầm | Bám thân | Ba vòng áp lực từ miệng | Bờm sáng theo nhịp gầm | Bụi nền dạt khỏi chân |
| 3 | Áp Đảo | Lướt | Bóng báo nơi tiếp đất và vòng va | Vệt nhiệt bám cú nhảy | Mảnh đất bật ra theo vành sóng |
| 4 | Sư Hóa | Biến hình | Dáng sư tử và báo đòn thứ ba | Bờm sáng khi húc | Dư sóng Nộ Sư tan sau cú đánh |

### 19. Roc

| Ô | Chiêu | Nhóm | Nhẹ | Trung bình thêm | Cao thêm |
|---|---|---|---|---|---|
| 1 | Mắt Săn | Đạn | Ba lông vũ đúng góc quạt | Vệt cắt sau từng lông | Ánh óng theo góc xoay |
| 2 | Đón Gió | Bám thân | Cánh đập và vòng đẩy dưới chân | Hai luồng nâng từ đầu cánh | Lông vũ rơi theo xoáy khí |
| 3 | Bổ Xuống | Lướt | Trục bổ chéo và vòng đáp | Đuôi khí ép sát hai cánh | Sóng cắt xòe ngang khi chạm |
| 4 | Ưng Hóa | Biến hình | Dáng ưng đổi giữa vỗ và lượn | Vệt khí ở đầu cánh theo vận tốc | Luồng xoáy khi đổi góc, làm mượt theo xương |

### 20. Cự Thể

| Ô | Chiêu | Nhóm | Nhẹ | Trung bình thêm | Cao thêm |
|---|---|---|---|---|---|
| 1 | Cự Hóa | Biến hình | Đường viền theo kích thước thực | Vòng chân nở khi lớn lên | Hơi nóng thoát ở vai khi thu nhỏ |
| 2 | Chụp & Đập | Cận chiến | Dấu đạn đang giữ hoặc vị trí quái bị chụp | Vệt ném trả hoặc bóng điểm đập | Vòng nén ở lòng bàn tay và bụi va chạm |
| 3 | Xung Phong Thiết Giáp | Lướt | Bề rộng xung phong khớp thân | Vệt bụi hai sườn | Mảnh nền văng theo lối mở thực |
| 4 | Bá Quốc | Tia | Sóng áp lực khớp độ rộng đường xuyên | Vành khí nối tiếp nhau | Vết rạn sáng trên mép địa hình bị xuyên |
| 5 | Đại Hình | Biến hình | Thân khổng lồ và báo đổi bộ chiêu | Hơi nước cuộn dọc chân | Sóng bụi mở theo bước, giảm khi đứng yên |
| ĐH 2 | Xả Hơi Đốt | Bám thân | Vành đẩy quanh chân | Các vòi hơi ngắn hướng ra ngoài | Tàn lửa ở rìa dòng khí |
| ĐH 3 | Cự Dậm Địa Chấn | Mặt đất | Bóng chân và biên nứt | Mạng nứt lan từ gót | Đất vụn sụp theo mép hố rồi tan |
| ĐH 4 | Bá Quốc Tối Thượng | Tia | Đường xuyên đúng bề rộng khi gồng đủ | Vành nén nối tiếp | Cạnh sóng kép, bụi chạy dọc lối mở |

### 21. Hạt Nhân

| Ô | Chiêu | Nhóm | Nhẹ | Trung bình thêm | Cao thêm |
|---|---|---|---|---|---|
| 1 | Tia Gamma | Tia | Lõi gamma thẳng và ấn nhiễm trên đích | Vệt lục lam tách lớp | Hạt ion hút về lõi khi kích hoạt phản ứng |
| 2 | Lò Phản Ứng | Neo | Lõi cố định, biên vùng và dấu tái kích hoạt | Quỹ đạo hút đạn | Vòng điện co nhanh trước lúc lõi nổ |
| 3 | Vỏ Kìm & Xả Áp | Bám thân | Vỏ trong và vòng xả áp | Vết sáng tại nơi hấp thụ | Mảnh kính tan theo sóng xả |
| 4 | Cột Phân Hạch | Từ trời | Biên nền và trụ phân hạch giáng thẳng | Các vòng nén chạy dọc trụ | Hạt ion bốc từ vùng còn tác dụng |
| 5 | Tâm Bạo · Đại Nổ | Đại vùng | Biên lõi, dấu gồng bị ngắt và hình nấm khi nổ | Sóng xung kích, thân và mũ nấm tách lớp | Bụi cuộn chân nấm và tro rơi, không phủ trắng màn hình |

### 22. Kiếm Linh

| Ô | Chiêu | Nhóm | Nhẹ | Trung bình thêm | Cao thêm |
|---|---|---|---|---|---|
| 1 | Khai Kiếm | Bám thân | Kiếm hiện đúng tay, đúng một bản | Sáng chạy từ chuôi tới mũi | Hạt thép tụ khi rút, tan khi cất |
| 2 | Kiếm Khí Liên Trảm | Đạn | Ba lưỡi kiếm tách đúng nhịp | Đuôi bạc lam mỗi lưỡi | Đốm thép bật ở các điểm xuyên |
| 3 | Lướt Chém Xuyên Tâm | Lướt | Vệt cắt theo đoạn lướt thật | Đường bạc tách đôi | Dư ảnh khép từ điểm xuất phát |
| 4 | Trảm Trực Tâm | Tia | Vạch báo trước rồi đường chém thẳng | Ánh sáng dồn vào mũi kiếm | Vệt mảnh lưu ngắn sau nhát chém |
| 5 | Cự Kiếm Giáng Lâm | Từ trời | Dấu nền, kiếm rơi thẳng và một lần nổ | Vòng triệu kiếm và đuôi sáng dọc sống kiếm | Mảnh thép và sóng xuyên tâm khi cắm đất |
