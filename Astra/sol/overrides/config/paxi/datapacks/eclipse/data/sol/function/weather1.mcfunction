scoreboard players add @s heat 1
execute positioned -32 75 -13 if entity @s[distance=..5] run scoreboard players set @s heat 0
execute positioned 33 75 -28 if entity @s[distance=..5] run scoreboard players set @s heat 0
execute positioned -38 69 -43 if entity @s[distance=..5] run scoreboard players set @s heat 0
execute positioned 47 75 -8 if entity @s[distance=..5] run scoreboard players set @s heat 0
execute positioned -8 75 -37 if entity @s[distance=..5] run scoreboard players set @s heat 0
execute positioned 8 75 -37 if entity @s[distance=..5] run scoreboard players set @s heat 0
execute positioned -8 75 -20 if entity @s[distance=..5] run scoreboard players set @s heat 0
execute positioned 8 75 -20 if entity @s[distance=..5] run scoreboard players set @s heat 0
execute if score @s heat matches 10.. run tellraw @s {"text":"Khí axit • tới trạm đồng hoặc bia gần nhất.","color":"gold"}
execute if score @s heat matches 20.. run damage @s 2 minecraft:magic
execute if score @s heat matches 20.. run scoreboard players set @s heat 14
