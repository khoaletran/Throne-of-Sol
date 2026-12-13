execute in sol:thuy at @e[type=marker,tag=port0,limit=1] run tp @s ~ ~ ~0 180 0
scoreboard players set @s transit 0
execute at @s run playsound minecraft:block.portal.travel ambient @s ~ ~ ~ 0.35 0.7
title @s title {"text":"Sao Thủy","color":"gold"}
tellraw @s {"text":"Thành Nhật thực • Trái → phải → trái. Tìm bia III ở nhánh tây.","color":"gold"}
tellraw @s {"text":"Overseer giữ ấn của Harbinger • Vệ tinh cháy. Bám sát chân tháp để tránh tia quét. Mang theo cung khi vệ tinh lên cao.","color":"gold"}
