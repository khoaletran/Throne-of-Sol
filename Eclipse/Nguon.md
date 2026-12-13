# Mã nguồn Nhật thực 0.9.1

Chạy từ thư mục chứa manifest.json gốc. Dùng Python 3.11 trở lên. Để dựng lại dữ liệu bằng JAR đi kèm, chạy `python Eclipse/forge.py`. Kết quả ở Eclipse/dist. Nén nội dung dist sao cho manifest.json nằm ở gốc ZIP.

Muốn sửa mod Java, dùng JDK có thể biên dịch với --release 21. Tạo Eclipse/compile.txt theo mẫu Eclipse/compile.example.txt và thay đường dẫn đến JAR Minecraft, NeoForge và các thư viện mod trên máy. Sửa đường dẫn JDK trong Eclipse/assemble.ps1 cho phù hợp trước khi chạy. Không phân phối lại các thư viện ngoài.

Các hàm hình học dùng chung ngữ cảnh Python từ forge.py. hall.py dựng sân và bệ, monuments.py dựng tháp, vista.py dựng mái kính, hầm, cầu, tiền đồn và màu vật liệu. land.py định cao độ, địa hình, mặt đứng và phòng Hộ Vệ. relief.py dựng các lớp mái, hốc kính, chỉ vòm và phối vật liệu theo độ cao. Thứ tự gọi ảnh hưởng các vùng giao nhau.

Để kiểm tra đường, cài numpy và nbtlib. Chạy `python Eclipse/sim.py` cho mô hình khối hoặc giải nén WorldEdit.zip vào Eclipse/Test/config/worldedit/schematics rồi chạy `python Eclipse/check09.py 094`. Kiểm tra coi bước cao một khối là đi được, có thể đánh giá sai cầu thang, kính, hàng rào, chất lỏng và các khối va chạm không đủ chiều cao.

