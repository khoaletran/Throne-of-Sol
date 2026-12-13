execute in sol:kim at @e[type=marker,tag=port1,limit=1] run tp @s ~ ~ ~0 180 0
scoreboard players set @s transit 0
execute at @s run playsound minecraft:block.portal.travel ambient @s ~ ~ ~ 0.35 0.7
title @s title {"text":"Sao Kim","color":"gold"}
tellraw @s {"text":"Thành phố hơi đồng • Trái → phải → trái. Cửa giếng ở phía bắc.","color":"gold"}
