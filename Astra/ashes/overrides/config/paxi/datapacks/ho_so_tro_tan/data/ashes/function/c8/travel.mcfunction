execute if dimension ashes:archive unless items entity @s weapon.mainhand tripwire_hook[custom_data~{hs_planet_key:8}] run return run tellraw @s {"text":"Cầm đúng Chìa Cổng. Mất chìa? /trigger nap set 28","color":"yellow"}
tag @s remove hs_tu_vien
tag @s add hs_in_site
scoreboard players set @s hs_planet_env 0
effect give @s minecraft:slow_falling 16 0 true
execute unless score #planet8 hs_wait matches 1 in minecraft:overworld run forceload add 32721 -43 32815 44
execute unless score #planet8 hs_wait matches 1 in minecraft:overworld run tp @s 32768.5 291 10.5 180 0
execute if score #planet8 hs_wait matches 1 in minecraft:overworld run tp @s 32768.5 291 37.5 180 0
title @s times 12 55 15
title @s subtitle {"text":"Vành Rừng Vĩnh Triều","color":"aqua"}
title @s title {"text":"TRÁI ĐẤT","color":"gold"}
tellraw @s {"text":"Đây là Overworld, nơi Hộ Vệ cuối cùng giữ Tinh Cầu thứ tám. Tàn tích quanh mỏ đã bị đánh dấu bằng ánh sáng ban ngày.","color":"white"}
tellraw @s {"text":"[ Về Tu viện ]","color":"aqua","underlined":true,"clickEvent":{"action":"run_command","value":"/trigger ho_so set 12"},"hoverEvent":{"action":"show_text","contents":"Bấm để chọn"}}
tellraw @s {"text":"VƯỢT ĐỊA HÌNH • Đất báo động: Hộ Vệ nghe bước nặng; cúi người để tránh bị lộ.","color":"yellow"}
tellraw @s {"text":"Chìa đã mở cổng. Ghi dấu tại hành tinh trước khi mở trận Hộ Vệ.","color":"gold"}
tellraw @s {"text":"[ Ghi dấu / Lộ trình ]","color":"aqua","underlined":true,"clickEvent":{"action":"run_command","value":"/trigger ho_so set 7"}}
