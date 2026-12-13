kill @e[tag=hot2]
kill @e[tag=lane2]
kill @e[tag=cohort2]
scoreboard players set #phase2 bell 0
summon mowziesmobs:ferrous_wroughtnaut ~ ~0 ~ {active:1b,alwaysActive:1b,Tags:["keeper2"],PersistenceRequired:1b}
execute as @e[tag=keeper2,limit=1] run attribute @s minecraft:generic.max_health base set 96
execute as @e[tag=keeper2,limit=1] run data modify entity @s Health set value 96f
title @s title {"text":"Wroughtnaut • Thiết giáp sa mạc","color":"gold"}
tellraw @s {"text":"Chờ cú bổ nặng ghim xuống đất rồi vòng ra sau đánh vào lưng.","color":"gold"}
tellraw @s {"text":"Wroughtnaut • Không ai được phép xoay lại lá cờ trên thành này!","color":"gold"}
