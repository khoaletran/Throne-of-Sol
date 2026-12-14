# Biên bản QA · cảnh quan 0.9.9

**Cập nhật dựng theo chương.** Các lượt Minecraft và mã băm bên dưới thuộc bản trước khi tách #ready khỏi tám đền. Bản mới chỉ dựng phế tích của chặng lấy chìa đang mở, đã biên dịch và kiểm tra đóng gói, chưa chơi lại trong Minecraft.

## Điều kiện đo

Minecraft 1.21.1, NeoForge 21.1.265, Java 21, RAM tối đa 6 GiB, render 4 chunk, simulation 5 chunk. Profile QA độc lập sao chép tập mod đang cài, gồm Terralith 2.6.2. Không phải cài sạch toàn bộ manifest. Dựng thế giới bằng metadata level.dat của **bản sao**, đổi seed, bỏ Player, đặt thời gian 0 và Survival, không dùng chunk, scoreboard hay tiến trình cũ. Giữ registry dimension. Dùng Probe cục bộ riêng, không đưa Probe vào gói. Không dùng bay hay lệnh dịch chuyển nhân vật trong kịch bản QA.

Bản đối chứng dùng profile trước patch. Trong lúc QA, JAR dự án có cập nhật riêng ở phần hướng dẫn Kael. Bản thử được ghép vào JAR dist099 sau cập nhật. Audit kiểm tra từng entry để phát hiện thay đổi ngoài các lớp cảnh quan và danh sách mixin. Không giả định hai JAR nền giống nhau hoàn toàn.

- SHA-256 JAR nền 3a5eb050ab58269512e651865422f8353b2e36b72c1fdaac11ba33cf40862a2b
- SHA-256 JAR thử 5cdcac26aaec3bae2f0cdf76310b89dba793802911966ee5ba5f1597c13040a5
- SHA-256 ZIP delta 9daa5a527374da8b74440855618f728860ec32a3b561432307f960ac75e8f7e2

## Phạm vi

- Kiểm tra tĩnh qua audit.py trên 8 chương, 24 trạm, 24 thao tác, hậu tố chìa, hàm chuyển cõi, medal, giới hạn khối đặt bởi build, tệp quest và Patchouli. Không đổi mã cũ trong JAR. Geometry kiểm tra 10.000 bố cục đề xuất trước khi lọc địa hình, không tương đương tạo 10.000 world.
- Mỗi seed mỗi bản nạp 9 chunk × 8 nơi. Tọa độ tương đối so với O, chunk cổng X0..15 Z0..15, sườn đông X160..191 Z48..79 và tây X−192..−161 Z−80..−49. Kiểm tra Anvil trạng thái full, tên khối theo cột. Mẫu cổng kiểm tra nền tự nhiên trước khi người chơi dựng đền bằng chìa. Không đồng nghĩa đã mở cổng và đi hết nội thất.
- Trong world thử dùng trạng thái td và vật phẩm dựng riêng để chạy hàm locate, đọc #k và #l của nav, thử sai chìa ở touch/gate. Đây là kiểm tra lệnh trên server tích hợp. Không mô phỏng việc tự kiếm chìa, dùng chuột phải trên GateKey hoặc nhận thưởng qua FTB.
- Bản lọc đầu bị loại. Seed 18321 chỉ dựng 7/8 phế tích trong thời gian đợi của Probe. Thay phép đo tính cỏ thấp bằng MOTION_BLOCKING_NO_LEAVES và kiểm tra 3 khối trống phía trên lối thang.

## Kết quả đã xác nhận khi bàn giao

Seed 91873 đã bật #ready. Cả 8 cặp tọa độ nav khớp marker và lodestone, 8/8 thử nghiệm Ấn thành công, 8/8 trường hợp sai chìa bị chặn. Cặp đền gần nhất cách 853,29 m. Đền gần gốc nhất cách 2.458,80 m. Bốn đèn linh hồn và Waystone Tu Viện đúng vị trí. Thời gian từ chọn độ khó đến kiểm tra #ready khoảng 146 giây, gồm tải mẫu QA. Không thấy lỗi tạo chunk trong lượt này.

|Đích|Đền chìa X Y Z, Y là sàn|Số cột thay đổi ở hai sườn trên 2.048|Cột đổi ở chunk cổng trên 256|
|---|---|---:|---:|
|Thủy|−1536 91 1920|2048|0|
|Kim|382 64 3070|1081|0|
|Hỏa|−382 65 2690|1931|0|
|Mộc|−4224 72 0|1985|0|
|Thổ|−4608 78 −4992|1319|0|
|Thiên Vương|−3456 71 384|1567|0|
|Hải Vương|−2688 71 1536|2048|0|
|Trái Đất|−1154 63 −3842|498|0|

Seed 18321 đã kết thúc lượt chạy với bộ lọc mới. Nhật ký ghi nhận đủ 8 đền, #ready = 1, 8 lần chọn đúng Ấn và 8 lần từ chối sai chìa qua lệnh. Chưa so lại từng khối của seed này sau khi đổi bộ lọc. Lần so sơ bộ trước khi thay bộ lọc ghi nhận khác biệt trong hang ở Overworld Y−44..−32, dưới móng đền Y56.

Bản sao save cũ đã mở và lưu lại bằng bản thử. Tám vùng phế tích 21×23×22 và vùng 7×9×7 quanh Waystone Tu Viện không đổi tên khối. 4 Waystone cũ giữ ID và vị trí. File FTB của đội cũ khớp từng byte, tài khoản QA sinh thêm file riêng. Save chưa có đền hành tinh đã dựng để kiểm tra nội thất. Không ghi vào save chính.

Commit 01ad706 trong workspace đã thu cả bản thử cũ. Bản phát hành mới dùng JAR thử đã xác nhận ở đầu biên bản và giữ Distant Horizons trong manifest. SHA-256 bộ cài đầy đủ ở ../Throne-Of-Sol-099/SHA256.txt.

## Chưa kiểm chứng

Chưa đi Survival từ từng bãi đáp qua làng tới đền rồi trở ra, chưa đo độ thông thoáng của toàn bộ tuyến ngẫu nhiên, đánh boss, kích hoạt trọn bộ câu đố, mở bằng chìa đúng trong tay, nhận đủ vật phẩm hay kiểm thử phá khối dây chuyền ở biên. Chưa xác nhận hình ảnh cự ly xa với Distant Horizons và Photon. Iris ghi lỗi thiếu photon_v1.4.zip trong profile QA vì chỉ có bản gốc chứa file đó, sau đó dùng kết xuất thường. Không xem đây là kết luận về khả năng tương thích shader. Các cảnh báo resource pack, công thức tích hợp mod và thời gian tick không phải một lần khởi động sạch lỗi. Đã gộp vào dist099 theo yêu cầu sau QA. Không cài lên profile chính.
