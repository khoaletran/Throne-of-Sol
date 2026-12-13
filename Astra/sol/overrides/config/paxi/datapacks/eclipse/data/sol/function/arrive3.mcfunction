execute in sol:moc at @e[type=marker,tag=port3,limit=1] run tp @s ~ ~ ~0 180 0
scoreboard players set @s transit 0
execute at @s run playsound minecraft:block.portal.travel ambient @s ~ ~ ~ 0.35 0.7
title @s title {"text":"Sao Mộc","color":"gold"}
tellraw @s {"text":"Lò sấm • Trái → phải → trái. Cửa giếng ở phía bắc.","color":"gold"}
