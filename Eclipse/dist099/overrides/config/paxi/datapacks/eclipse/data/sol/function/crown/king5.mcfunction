kill @e[tag=hot5]
kill @e[tag=lane5]
kill @e[tag=cohort5]
scoreboard players set #phase5 bell 0
summon mowziesmobs:frostmaw ~ ~0 ~ {active:1b,has_crystal:1b,Tags:["keeper5"],PersistenceRequired:1b}
execute as @e[tag=keeper5,limit=1] run attribute @s minecraft:generic.max_health base set 540
execute as @e[tag=keeper5,limit=1] run data modify entity @s Health set value 540f
title @s title {"text":"Frostmaw • Hàm băng","color":"gold"}
tellraw @s {"text":"Tránh đứng thẳng trước luồng băng. Dùng cột đá cắt đường ngắm của xạ thủ.","color":"gold"}
tellraw @s {"text":"Frostmaw • Tiếng gầm xé băng — Kẻ mang hơi ấm ăn cắp! Ta sẽ đông cứng ngươi tại đây!","color":"gold"}
