execute unless score @s hs_kit matches 3 run tellraw @s {"text":"Chưa chuẩn bị Sách và bút. Mang nó theo rồi mở lộ trình.","color":"yellow"}
execute unless score @s hs_kit matches 3 run return 0
tellraw @s {"text":"Hồ sơ nào là bản gốc?","color":"white"}
tellraw @s {"text":"Quy ước lưu trữ: Bản gốc phải ghi mã trước bản sao, dùng mực đen và không được thêm tên sau khi đóng dấu.","color":"yellow"}
tellraw @s {"text":"Mục lục: Hồ sơ 31 ghi trước hồ sơ 78. Hồ sơ 44 ghi sau cả hai.","color":"yellow"}
tellraw @s {"text":"Soi đèn: 31 viết mực đen, không thêm tên. 78 viết mực tím. 44 có tên chèn đè lên dấu.","color":"yellow"}
tellraw @s {"text":"[1] 78","color":"aqua","underlined":true,"clickEvent":{"action":"run_command","value":"/trigger ho_giai set 1"},"hoverEvent":{"action":"show_text","contents":"Bấm để chọn"}}
tellraw @s {"text":"[2] 44","color":"aqua","underlined":true,"clickEvent":{"action":"run_command","value":"/trigger ho_giai set 2"},"hoverEvent":{"action":"show_text","contents":"Bấm để chọn"}}
tellraw @s {"text":"[3] 31","color":"aqua","underlined":true,"clickEvent":{"action":"run_command","value":"/trigger ho_giai set 3"},"hoverEvent":{"action":"show_text","contents":"Bấm để chọn"}}
