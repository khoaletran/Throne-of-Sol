scoreboard players set @s hs_stage 10
scoreboard players set @s hs_a 0
scoreboard players set @s hs_b 0
scoreboard players set @s hs_c 0
scoreboard players set @s hs_open 0
tag @s remove hs_in_site
tellraw @s {"text":"KẾT • Mặt Trời đã ngã. Tám Tinh Cầu giữ các quỹ đạo nguyên vẹn; Tu viện trở thành chứng tích, không còn là cổng để hắn khóa tên.","color":"gold"}
tellraw @s {"text":"[ Đọc kết án ]","color":"aqua","underlined":true,"clickEvent":{"action":"run_command","value":"/trigger ho_so set 6"},"hoverEvent":{"action":"show_text","contents":"Bấm để chọn"}}

execute unless entity @s[tag=ast_core] run give @s echo_shard[custom_model_data=63809,custom_data={hs_sun_core:1b},custom_name='{"text":"Lõi Mặt Trời","color":"gold"}']
tag @s add ast_core
