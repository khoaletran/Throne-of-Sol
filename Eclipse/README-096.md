# Hai tầng khám phá • 0.9.6

Chạy `python Eclipse/forge.py --vertical` từ thư mục gốc. Tham số này xuất vào dist096, giữ riêng luồng dựng 095. Bản phát hành và ảnh thực tế nằm trong [Ban-giao-096](Ban-giao-096/).

- vertical.py dựng 10 cặp khu, bệ tại các sân, lệnh tham quan và 20 nhiệm vụ phụ. Tọa độ trong từng khu tính từ trục giữa, sàn chuẩn Y232 hoặc Y−38. Mỗi đợt chạy tối đa 420 dòng hình học. Trạng thái lift có giá trị dương trong lúc dựng, −1 khi sẵn sàng.
- audit96.py đọc các lệnh sinh khối, dựng lại lưới ô và kiểm tra bốn đích từ bến. Khi đã có schematic, chương trình chạy thêm một lượt trên khối sao từ WorldEdit. Kết quả không thay thế kiểm tra va chạm trong game.
- test096.py dùng profile kiểm thử cục bộ. tour96.py và exports96.py điều khiển Probe trong bản thử. Các script này có thể thay đổi world và tiến độ. Chỉ chạy trên bản sao phục vụ kiểm thử.
- release096.py dùng bộ ảnh và bản sao Strata của phiên thử. Tham số pack chỉ đóng gói CurseForge. Khi thay công trình, cần chụp và xuất lại minh chứng trước khi tạo bộ phát hành. checksave96.py xác nhận đủ bệ tương tác trong bản ZIP Creative.
- World đã phát hành lưu 20 khu dựng sẵn, bỏ dữ liệu nhân vật và tiến độ cá nhân. Lệnh `/function sol:tour` chỉ cho phép di chuyển khi ở Creative. Bản WorldEdit gồm riêng 20 khối kiến trúc và địa hình.

