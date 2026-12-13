execute unless entity @s[tag=ast_sun] run return run function sol:astra/status
execute in sol:nhat at @e[type=marker,tag=sunhub,limit=1] run tp @s ~ ~ ~7 180 0
scoreboard players set @s transit 0
execute at @s run playsound minecraft:block.portal.travel ambient @s ~ ~ ~ 0.35 0.7
title @s title {"text":"Mặt Trời","color":"gold"}
tellraw @s {"text":"Đài thiêu nhật • Hắn đang đợi sau cửa bắc.","color":"gold"}
