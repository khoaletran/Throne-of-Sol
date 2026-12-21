# Sinh cảnh hành tinh · kiểm tra bản thử 0.9.9

Minecraft 1.21.1 NeoForge, một người chơi, bản sao QA 18321. Bản chạy đầu đo số lượng dưới đây trước khi chỉnh chi tiết mặt đứng, hỗ trợ nền cao thêm một khối và sửa nhận dạng Lootr. Đặt làng bằng hàm travel/town trên nền đá thử phẳng tại (600, 230, 600). Dùng hàm begin của chiến dịch cho quần thể. Số đếm từ máy chủ khi đặt rương, chưa trừ các vị trí có thể bị thay bởi sự kiện khác.

| Vùng | Lô phụ | Tiếp tế | Khám phá | Có canh | Bí mật | Loài canh |
|---|---:|---:|---:|---:|---:|---|
| Sao Thủy | 6 | 4 | 10 | 3 | 2 | Magma Cube |
| Sao Kim | 6 | 4 | 11 | 3 | 2 | Cave Spider |
| Sao Hỏa | 6 | 5 | 10 | 3 | 2 | Husk |
| Sao Mộc | 6 | 5 | 9 | 3 | 2 | Breeze |
| Sao Thổ | 6 | 5 | 11 | 3 | 2 | The Watcher |
| Thiên Vương | 6 | 4 | 10 | 3 | 2 | Stray |
| Hải Vương | 6 | 4 | 9 | 4 | 2 | Drowned |
| Trái Đất | 6 | 5 | 12 | 4 | 2 | Zombie |
| Tổng | 48 | 36 | 82 | 26 | 16 | |

- Đọc lại NBT bằng review.py. Sáu mặt bằng khác nhau trong từng hành tinh, hai bộ nội thất khác nhau trên từng cặp, 96 trục giữa thông cao 3 khối. Dùng chung 12 dạng nền cơ sở giữa các hành tinh. Lần hai đã dựng đủ sáu lô trên nền thử có một phần cao hơn một khối tại (800, 230, 800). Không đảm bảo đủ sáu lô trong địa hình tự nhiên.
- Thử lệnh loot bảng guard của Trái Đất trả ba vật phẩm. Đọc được bảng supply ở nhà An. Lootr đổi loại khối sang lootr_chest, vẫn giữ bảng guard. Sửa điều kiện kiểm tra khối ở Wildlife.watch.
- Tạo lợn có tag phản công và gây sát thương bằng nguồn player_attack. Sau 25 tick có UUID mục tiêu, sau 230 tick đã có dấu đánh trả và mất UUID mục tiêu.
- Đã triệu hồi được Obsidianfish. Loại Deep Blue sau khi lỗi thuộc tính thực thể. Không đưa Xenofall vào gói. Các loài phản công dùng hình có sẵn, tên vùng và hành vi mới. Chưa kiểm chứng cân bằng đồ câu hay thay đổi ở Nether.
- V4 riêng trong [districts](../../minecraft-builds/planet-bosses-v4/districts). Sao Thủy có nhà hẹp, sân than, xưởng và nhà góc. Sao Hỏa mở phòng thông nhau. Hải Vương có hiên và ngõ xuyên nhà. check.py kiểm tra khối V1 và tuyến, đạt lần lượt 95.899 / 52.544 / 65.165 vị trí đi được, không mất mốc. Các NBT này không thay thế công trình chiến dịch đang chạy.
- Chưa đạt đủ bộ kiểm định phát hành gồm ba seed tự nhiên, hai người chơi, đạn bắn, nghề và giường sau khi mở rộng, đối chiếu loot modifiers và đo p95 MSPT, FPS. Lần khởi động thứ ba hết heap 6 GB lúc đọc thế giới. Không tự đổi bộ nhớ profile thật.
- Chạy lại với heap 9 GB thành công. Sau khi sửa Lootr và tải lại save, kiểm tra bằng bộ chọn giới hạn khoảng cách trong đúng chiều không gian. Điểm có sẵn ở Sao Hỏa gọi 5 Husk, Thiên Vương gọi 4 Stray. Marker thử đặt lại tại rương Lootr trên Trái Đất gọi 5 Zombie. Đã đối chiếu SHA-256 hai JAR sau khi cài profile. Bản sao QA có solrpg.jar khác hash với profile chính.

## 1.1.0 · Lô phụ và V4

- review.py kiểm tra 96 mẫu với 1/2/3/2/4/2 vị trí rương, thông lối giữa. Minecraft thử lại làng Sao Hỏa trên nền đá (1200, 230, 1200) có 18 rương, 6 thú hiền và bảng study ở hai rương cùng nhà. Marker phản công mẫu sinh đúng một cá thể.
- 72 bảng loot. Xem [giới hạn V4](../../minecraft-builds/planet-bosses-v4/POPULATED.md). Đã kiểm tra NBT ngoại tuyến và marker trong Minecraft, chưa chơi xuyên cả tám chương trên cấu trúc mới.
