scoreboard players add @s heat 1
execute positioned -26 97 -12 if entity @s[distance=..7] run scoreboard players set @s heat 0
execute positioned 27 97 -27 if entity @s[distance=..7] run scoreboard players set @s heat 0
execute positioned -35 97 -43 if entity @s[distance=..7] run scoreboard players set @s heat 0
execute positioned 44 97 -8 if entity @s[distance=..7] run scoreboard players set @s heat 0
execute positioned 0 97 -59 if entity @s[distance=..7] run scoreboard players set @s heat 0
execute if entity @s[y=-64,dy=155] run scoreboard players set @s heat 0
execute if score @s heat matches 10.. run title @s actionbar {"text":"Khí axit • tìm bệ lọc gần bia","color":"yellow"}
execute if score @s heat matches 20.. run damage @s 2 minecraft:magic
execute if score @s heat matches 20.. run scoreboard players set @s heat 14
