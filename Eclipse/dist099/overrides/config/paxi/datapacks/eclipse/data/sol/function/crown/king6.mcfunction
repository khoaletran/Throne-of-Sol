kill @e[tag=hot6]
kill @e[tag=lane6]
kill @e[tag=cohort6]
scoreboard players set #phase6 bell 0
summon cataclysm:scylla ~ ~0 ~ {Act:1b,Tags:["keeper6"],PersistenceRequired:1b}
execute as @e[tag=keeper6,limit=1] run attribute @s minecraft:generic.max_health base set 580
execute as @e[tag=keeper6,limit=1] run data modify entity @s Health set value 580f
title @s title {"text":"Scylla • Nữ chúa vực sâu","color":"gold"}
tellraw @s {"text":"Di chuyển chéo qua sóng. Chừa khoảng trống phía sau khi sét đánh.","color":"gold"}
