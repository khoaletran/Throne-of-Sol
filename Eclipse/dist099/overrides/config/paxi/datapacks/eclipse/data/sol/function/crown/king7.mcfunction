kill @e[tag=hot7]
kill @e[tag=lane7]
kill @e[tag=cohort7]
scoreboard players set #phase7 bell 0
summon bosses_of_mass_destruction:void_blossom ~ ~0 ~ {Tags:["keeper7"],PersistenceRequired:1b}
execute as @e[tag=keeper7,limit=1] run attribute @s minecraft:generic.max_health base set 620
execute as @e[tag=keeper7,limit=1] run data modify entity @s Health set value 620f
title @s title {"text":"Void Blossom • Đóa hoa ký sinh","color":"gold"}
tellraw @s {"text":"Phá chồi hồi máu, sau đó tập trung vào hoa mẹ. Đừng đứng yên giữa bào tử.","color":"gold"}
tellraw @s {"text":"Hộ Vệ Trái Đất • Nó đang bám trên tim ta, hút cạn nhựa sống gửi về Mặt Trời! Chặt đứt các chồi hồi máu của nó đi, lữ hành!","color":"gold"}
