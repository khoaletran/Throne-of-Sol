execute unless entity @s[tag=ast_sun] run return run function ashes:astra/status
tag @s remove hs_in_site
tag @s add hs_tu_vien
execute unless score #helios_abbey hs_wait matches 1 in unbound:low_sun run forceload add -227 -35 -157 40
effect give @s minecraft:slow_falling 15 0 true
execute in unbound:low_sun run tp @s -191.5 226 35.5 180 0
title @s title {"text":"TU VIỆN ĐỔI CÕI","color":"gold"}
tellraw @s {"text":"Cả Tu viện đã bị cuốn sang thế giới Mặt Trời. Cửa hướng về Quang Miện đã mở.","color":"red"}
tellraw @s {"text":"[ Vào Quang Miện đối đầu Mặt Trời ]","color":"aqua","underlined":true,"clickEvent":{"action":"run_command","value":"/trigger ho_so set 2"},"hoverEvent":{"action":"show_text","contents":"Bấm để chọn"}}
