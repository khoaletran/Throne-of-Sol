# V4 · Rương và sinh vật

Bộ NBT trong populated dùng cùng Eclipse/habitats/sol-habitats.jar 1.1.0. Mỗi mẫu có 18 rương khám phá, 2 bí mật và 4 rương canh. Khi nạp cần giữ entities và dữ liệu block entity. Mỗi marker gọi một lần khi người chơi sol_started đến trong 16 khối ở chiều tương ứng. Hai nhóm 4 con và hai nhóm 5 con, 10 điểm hiền, 10 điểm phản công. Giao tranh có thể hoãn ở khu bảo vệ hoặc khi không đủ mặt sàn. Bảng loot dùng theo hành tinh, loài xác định theo chiều đang chơi.

Chạy từ thư mục này với Python, numpy, nbtlib, Pillow, client 1.21.1 và các mẫu V1 trong ../planet-bosses.

    python build.py
    python build.py --districts mercury mars neptune
    python populate.py

Kiểm tra dữ liệu gốc, sàn đi được, khoảng trống, đường đến từng rương, mốc tuyến, 192 block entity và 192 marker. Tệp JSON lưu tọa độ cục bộ và origin. Không chạy check.py trực tiếp lên populated vì các bản ghi có NBT dài khác nhau.

## Giới hạn chiến dịch

Đây là NBT độc lập. Giữ nguyên lõi V1. Chưa thay các hàm build của chiến dịch, chưa đưa NPC cốt truyện, câu đố và chuyển chương vào mẫu. Không dán đè save. Tọa độ cổng Z 7 khác tiền sảnh V1. Hai hầm Kim, Hải Vương chênh cao 91 khối trong chiến dịch và 40 trong mẫu. Năm vị trí còn chứa khối đặc khi căn theo sân boss:

- Kim và Hải Vương, retry (0, 6, -84).
- Hỏa, back (5, 172, 9).
- Thiên Vương, s2 (-35, 93, -43).
- Trái Đất, s2 (1565, 89, -43).
