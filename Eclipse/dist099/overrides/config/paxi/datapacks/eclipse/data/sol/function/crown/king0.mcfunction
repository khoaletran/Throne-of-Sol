kill @e[tag=hot0]
kill @e[tag=lane0]
kill @e[tag=cohort0]
scoreboard players set #phase0 bell 0
summon cataclysm:the_harbinger ~ ~0 ~ {Is_Act:1b,Tags:["keeper0"],PersistenceRequired:1b}
execute as @e[tag=keeper0,limit=1] run attribute @s minecraft:generic.max_health base set 400
execute as @e[tag=keeper0,limit=1] run data modify entity @s Health set value 400f
title @s title {"text":"Harbinger • Vệ tinh cháy","color":"gold"}
tellraw @s {"text":"Bám sát chân tháp để tránh tia quét. Mang theo cung khi vệ tinh lên cao.","color":"gold"}
tellraw @s {"text":"Harbinger • Tín hiệu từ Tu Viện lại mở... Ngươi tới lấy nốt lớp vỏ đồng này sao?","color":"gold"}
