kill @e[tag=hot1]
kill @e[tag=lane1]
kill @e[tag=cohort1]
scoreboard players set #phase1 bell 0
summon bosses_of_mass_destruction:gauntlet ~ ~0 ~ {Tags:["keeper1"],PersistenceRequired:1b}
execute as @e[tag=keeper1,limit=1] run attribute @s minecraft:generic.max_health base set 450
execute as @e[tag=keeper1,limit=1] run data modify entity @s Health set value 450f
title @s title {"text":"Nether Gauntlet • Quả đấm địa nhiệt","color":"gold"}
tellraw @s {"text":"Giữ lối ra phía nam trống. Khi cánh tay lao tới, né sang một bên.","color":"gold"}
tellraw @s {"text":"Nether Gauntlet • Đôi tay này từng đẩy van cứu cả thành phố. Giờ ngươi đến tháo nốt nó ra sao?","color":"gold"}
