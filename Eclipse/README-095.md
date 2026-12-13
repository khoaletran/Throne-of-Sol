# Thái Dương • Nhật thực 0.9.5 alpha

Bản nhập CurseForge, hướng dẫn, ảnh thật, kết quả thử và bộ WorldEdit nằm trong [Ban-giao-095](Ban-giao-095/). Dùng world mới. Các thư mục Test và Test095 là môi trường kiểm thử cục bộ, không phân phối.

## Dựng lại trong workspace

Chạy từ thư mục cha của Eclipse. Dùng Python 3 với numpy và nbtlib trong .deps để đọc schematic.

1. `python Eclipse/forge.py` sinh datapack, nhiệm vụ FTB và manifest trong dist095. Cần có jar SolRPG đã biên dịch trong pack, cấu hình Cataclysm trong dist và manifest ở thư mục cha.
2. `python Eclipse/sim95.py` dựng lưới khối trong bộ nhớ và tìm đường. `python Eclipse/audit95.py` kiểm tra thêm schematic WorldEdit, JSON, số giai đoạn dựng và đồ thị chuyển trạng thái. Kết quả không bao gồm kiểm tra hitbox thực trong Survival.
3. `python Eclipse/release095.py` đóng gói từ dist095 và bộ minh chứng đã chụp của phiên Test095. Nếu thay công trình cần thu lại ảnh và schematic tương ứng. Các script tour95, verify95, walk95 dùng Probe cho world thử tách riêng, có thay đổi tiến độ. Không chạy trong save đang chơi.

## Tổ chức mã

- forge.py điều phối dựng theo lô và tạo các hàm sol. Tọa độ tính từ trục giữa, mặt trước hướng nam.
- land.py tạo địa hình và mặt đứng. district.py dựng hành lang, sân, vòm, công trình vệ tinh, khu sinh vật và các chi tiết riêng.
- trials.py định nghĩa cặp sinh vật, gợi ý, thiết bị, khí hậu và kỹ năng bổ sung của Hộ Vệ. Mỗi lần tương tác chụp trạng thái trước khi chuyển để tránh chạy xuyên nhiều nấc.
- Tham khảo [cách tổ chức hình khối](https://www.minecraft.net/en-us/article/how-structure-your-build) và [phối vật liệu, chiều sâu và khoảng trống](https://www.minecraft.net/nb-no/article/raeyzeus-top-5-building-tips) trên Minecraft.net. Hình mẫu gồm bảy hành tinh và Tu viện. Sao Hỏa dựa trên mô tả hẻm vực của người chơi.

