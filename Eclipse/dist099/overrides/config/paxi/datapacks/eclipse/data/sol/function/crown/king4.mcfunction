kill @e[tag=hot4]
kill @e[tag=lane4]
kill @e[tag=cohort4]
scoreboard players set #phase4 bell 0
summon bosses_of_mass_destruction:obsidilith ~ ~0 ~ {Tags:["keeper4"],PersistenceRequired:1b}
execute as @e[tag=keeper4,limit=1] run attribute @s minecraft:generic.max_health base set 500
execute as @e[tag=keeper4,limit=1] run data modify entity @s Health set value 500f
title @s title {"text":"Obsidilith • Trụ vành đai","color":"gold"}
tellraw @s {"text":"Khi lõi khép lại, phá các trụ phụ trước. Để ý mặt sàn phát sáng.","color":"gold"}
tellraw @s {"text":"Obsidilith • Mảnh khuyết của ta đang cháy trong sảnh của hắn! Ngươi còn định lấy nốt phần lõi này sao?","color":"gold"}
