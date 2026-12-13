execute unless score @s hs_kit matches 2 run tellraw @s {"text":"Chưa chuẩn bị Tảo bẹ. Mang nó theo rồi mở lộ trình.","color":"yellow"}
execute unless score @s hs_kit matches 2 run return 0
tellraw @s {"text":"Gương ấn nằm trong hòm nào?","color":"white"}
tellraw @s {"text":"Phiếu cân 03: Gương ấn đi từ kho khô, khối lượng 8 cân khi niêm phong.","color":"yellow"}
tellraw @s {"text":"Sổ ẩm: Một hòm ngập nước nặng thêm đúng 2 cân.","color":"yellow"}
tellraw @s {"text":"Ba hòm vừa vớt: Mỏ Neo 8 cân; Cá Trắng 10 cân; Vỏ Sò 12 cân. Cả ba đã ngập.","color":"yellow"}
tellraw @s {"text":"[1] Mỏ Neo","color":"aqua","underlined":true,"clickEvent":{"action":"run_command","value":"/trigger ho_giai set 1"},"hoverEvent":{"action":"show_text","contents":"Bấm để chọn"}}
tellraw @s {"text":"[2] Cá Trắng","color":"aqua","underlined":true,"clickEvent":{"action":"run_command","value":"/trigger ho_giai set 2"},"hoverEvent":{"action":"show_text","contents":"Bấm để chọn"}}
tellraw @s {"text":"[3] Vỏ Sò","color":"aqua","underlined":true,"clickEvent":{"action":"run_command","value":"/trigger ho_giai set 3"},"hoverEvent":{"action":"show_text","contents":"Bấm để chọn"}}
