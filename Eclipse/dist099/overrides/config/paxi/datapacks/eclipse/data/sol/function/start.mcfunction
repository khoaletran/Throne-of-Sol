function sol:abbey97
execute in sol:tuvien run spawnpoint @s 0 121 7 180
tag @s add abbey_born
scoreboard players set @s td 0
scoreboard players set @s race 0
scoreboard players set @s nav 0
scoreboard players enable @s tdmenu
advancement grant @s only sol:spawn_abbey
execute unless entity @s[tag=starter_kit] run function sol:starter_kit
tellraw @s {"text":"Chào mừng tới Tu Viện Quang Miện. Mở Sổ Hành Hương (FTB Quests), chốt Khế Ước tộc rồi chạm Hộ Vệ Dẫn Đường.","color":"gold"}
