execute in ashes:archive run tp @s -1535.5 101 35.5 180 0
tag @s remove hs_in_site
tag @s add hs_tu_vien
tellraw @s {"text":"ĐÀI QUAN TINH · Mặt Trời chờ ở sảnh.","color":"gold"}
tellraw @s {"text":"[ Nghe Mặt Trời ]","color":"aqua","underlined":true,"clickEvent":{"action":"run_command","value":"/trigger ho_so set 13"},"hoverEvent":{"action":"show_text","contents":"Bấm để chọn"}}
tellraw @s {"text":"[ Qua cổng của chương ]","color":"aqua","underlined":true,"clickEvent":{"action":"run_command","value":"/trigger ho_so set 2"},"hoverEvent":{"action":"show_text","contents":"Bấm để chọn"}}
