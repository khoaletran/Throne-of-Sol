execute unless entity @s[tag=ast_sun] run return run function ashes:astra/status
tag @s remove hs_tu_vien
tag @s add hs_in_site
scoreboard players set @s hs_planet_env 0
effect give @s minecraft:slow_falling 16 0 true
execute unless score #planet9 hs_wait matches 1 in unbound:low_sun run forceload add -47 -43 47 44
execute unless score #planet9 hs_wait matches 1 in unbound:low_sun run tp @s 0.5 224 10.5 180 0
execute if score #planet9 hs_wait matches 1 in unbound:low_sun run tp @s 0.5 224 37.5 180 0
title @s times 12 55 15
title @s subtitle {"text":"Tòa Chuông Quang Miện","color":"aqua"}
title @s title {"text":"MẶT TRỜI","color":"gold"}
tellraw @s {"text":"Tu viện đã vượt cổng. Mặt Trời giam ngươi ở đây để thu hồi tám Tinh Cầu. Đến bệ giữa Quang Miện để ngăn hắn.","color":"white"}
tellraw @s {"text":"[ Về Tu viện ]","color":"aqua","underlined":true,"clickEvent":{"action":"run_command","value":"/trigger ho_so set 12"},"hoverEvent":{"action":"show_text","contents":"Bấm để chọn"}}
