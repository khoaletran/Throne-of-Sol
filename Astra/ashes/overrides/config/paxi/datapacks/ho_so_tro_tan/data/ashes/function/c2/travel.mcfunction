execute if dimension ashes:archive unless items entity @s weapon.mainhand tripwire_hook[custom_data~{hs_planet_key:2}] run return run tellraw @s {"text":"Cầm đúng Chìa Cổng. Mất chìa? /trigger nap set 22","color":"yellow"}
tag @s remove hs_tu_vien
tag @s add hs_in_site
scoreboard players set @s hs_planet_env 0
effect give @s minecraft:slow_falling 16 0 true
execute unless score #planet2 hs_wait matches 1 in unbound:venus run forceload add -47 -43 47 44
execute unless score #planet2 hs_wait matches 1 in unbound:venus run tp @s 0.5 210 10.5 180 0
execute if score #planet2 hs_wait matches 1 in unbound:venus run tp @s 0.5 210 37.5 180 0
title @s times 12 55 15
title @s subtitle {"text":"Biển Mây Hổ Phách","color":"aqua"}
title @s title {"text":"SAO KIM","color":"gold"}
tellraw @s {"text":"Dưới tầng mây là kho muối cũ. Các bồn hổ phách lưu dấu hòm đựng Gương Ấn.","color":"white"}
tellraw @s {"text":"[ Về Tu viện ]","color":"aqua","underlined":true,"clickEvent":{"action":"run_command","value":"/trigger ho_so set 12"},"hoverEvent":{"action":"show_text","contents":"Bấm để chọn"}}
tellraw @s {"text":"[ Đường đến làng và công trình bản địa ]","color":"aqua","underlined":true,"clickEvent":{"action":"run_command","value":"/trigger ho_so set 16"},"hoverEvent":{"action":"show_text","contents":"Bấm để chọn"}}
tellraw @s {"text":"VƯỢT ĐỊA HÌNH • Mưa axit đọng ngoài mái: Tìm mái che; đừng băng sân lúc mưa rít.","color":"yellow"}
tellraw @s {"text":"[ Vượt xuống mặt đất bản địa ]","color":"aqua","underlined":true,"clickEvent":{"action":"run_command","value":"/trigger ho_so set 19"},"hoverEvent":{"action":"show_text","contents":"Bấm để chọn"}}
tellraw @s {"text":"Chìa đã mở cổng. Ghi dấu tại hành tinh trước khi mở trận Hộ Vệ.","color":"gold"}
tellraw @s {"text":"[ Ghi dấu / Lộ trình ]","color":"aqua","underlined":true,"clickEvent":{"action":"run_command","value":"/trigger ho_so set 7"}}
