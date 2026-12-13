kill @e[tag=hot3]
kill @e[tag=lane3]
kill @e[tag=cohort3]
scoreboard players set #phase3 bell 0
summon bosses_of_mass_destruction:lich ~ ~4 ~ {Tags:["keeper3"],PersistenceRequired:1b}
execute as @e[tag=keeper3,limit=1] run attribute @s minecraft:generic.max_health base set 460
execute as @e[tag=keeper3,limit=1] run data modify entity @s Health set value 460f
title @s title {"text":"Night Lich • Chủ nhân mắt bão","color":"gold"}
tellraw @s {"text":"Mang cung và nhiều tên. Dịch chuyển ngang khi thấy sao chổi.","color":"gold"}
tellraw @s {"text":"Night Lich • Một kẻ cầm đèn giả lại dám bước vào bầu trời của ta? Hãy xem ngươi né sao chổi thế nào!","color":"gold"}
