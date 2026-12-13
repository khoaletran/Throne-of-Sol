scoreboard players set @s hs_stage 10
scoreboard players set @s hs_a 0
scoreboard players set @s hs_b 0
scoreboard players set @s hs_c 0
scoreboard players set @s hs_open 0
tag @s remove hs_in_site
tellraw @s {"text":"KẾT • Mặt Trời đã ngã. Tám Huy hiệu giữ các quỹ đạo nguyên vẹn; Tu viện trở thành chứng tích, không còn là cổng để hắn khóa tên.","color":"gold"}
tellraw @s {"text":"[ Đọc kết án ]","color":"aqua","underlined":true,"clickEvent":{"action":"run_command","value":"/trigger ho_so set 6"},"hoverEvent":{"action":"show_text","contents":"Bấm để chọn"}}
