execute unless score @s hs_kit matches 8 run tellraw @s {"text":"Chưa chuẩn bị Cuốc sắt. Mang nó theo rồi mở lộ trình.","color":"yellow"}
execute unless score @s hs_kit matches 8 run return 0
tellraw @s {"text":"Hòm sổ nợ đóng bằng dấu nào?","color":"white"}
tellraw @s {"text":"Sổ quặng: Có ba đoàn A, B, C. Mỗi đoàn dùng một dấu: Búa, Đèn hoặc Mỏ Neo; các dấu không lặp.","color":"yellow"}
tellraw @s {"text":"Phiếu giao ca: Đoàn B không mang Búa. Đoàn C dùng Mỏ Neo.","color":"yellow"}
tellraw @s {"text":"Lời khai: Hòm sổ nợ được chuyển bởi đoàn A. Đoàn A không dùng Đèn.","color":"yellow"}
tellraw @s {"text":"[1] Búa","color":"aqua","underlined":true,"clickEvent":{"action":"run_command","value":"/trigger ho_giai set 1"},"hoverEvent":{"action":"show_text","contents":"Bấm để chọn"}}
tellraw @s {"text":"[2] Đèn","color":"aqua","underlined":true,"clickEvent":{"action":"run_command","value":"/trigger ho_giai set 2"},"hoverEvent":{"action":"show_text","contents":"Bấm để chọn"}}
tellraw @s {"text":"[3] Mỏ Neo","color":"aqua","underlined":true,"clickEvent":{"action":"run_command","value":"/trigger ho_giai set 3"},"hoverEvent":{"action":"show_text","contents":"Bấm để chọn"}}
