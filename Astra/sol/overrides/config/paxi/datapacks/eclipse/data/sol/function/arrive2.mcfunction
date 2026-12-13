execute in sol:hoa at @e[type=marker,tag=port2,limit=1] run tp @s ~ ~ ~0 180 0
scoreboard players set @s transit 0
execute at @s run playsound minecraft:block.portal.travel ambient @s ~ ~ ~ 0.35 0.7
title @s title {"text":"Sao Hỏa","color":"gold"}
tellraw @s {"text":"Hào thành Gió đỏ • Trái → phải → trái. Cửa giếng ở phía bắc.","color":"gold"}
