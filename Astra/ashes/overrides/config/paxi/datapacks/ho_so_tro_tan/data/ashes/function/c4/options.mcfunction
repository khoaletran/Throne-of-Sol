execute unless score @s hs_kit matches 4 run tellraw @s {"text":"Chưa chuẩn bị Bột quỷ lửa. Mang nó theo rồi mở lộ trình.","color":"yellow"}
execute unless score @s hs_kit matches 4 run return 0
tellraw @s {"text":"Muốn lần theo đoàn quặng, qua cổng nào?","color":"white"}
tellraw @s {"text":"Bảng thông hành: Đoàn chở quặng năm đó đi theo đuốc xanh đến cổng phía đông.","color":"yellow"}
tellraw @s {"text":"Tấm biển bị cháy: Đuốc đỏ ở cổng bắc, đuốc xanh ở cổng đông.","color":"yellow"}
tellraw @s {"text":"Bùa xuất kho: mỗi lần chuông lỡ nhịp, cửa phía đúng màu mới mở.","color":"yellow"}
tellraw @s {"text":"[1] Bắc","color":"aqua","underlined":true,"clickEvent":{"action":"run_command","value":"/trigger ho_giai set 1"},"hoverEvent":{"action":"show_text","contents":"Bấm để chọn"}}
tellraw @s {"text":"[2] Đông","color":"aqua","underlined":true,"clickEvent":{"action":"run_command","value":"/trigger ho_giai set 2"},"hoverEvent":{"action":"show_text","contents":"Bấm để chọn"}}
tellraw @s {"text":"[3] Tây","color":"aqua","underlined":true,"clickEvent":{"action":"run_command","value":"/trigger ho_giai set 3"},"hoverEvent":{"action":"show_text","contents":"Bấm để chọn"}}
