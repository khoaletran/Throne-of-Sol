execute store result score @s district run data get entity @s Pos[1]
execute unless score @s district matches 24..198 run return run kill @s
tag @s add field98
forceload add ~-56 ~-46 ~56 ~46
execute store result score @s district run random value 0..1
execute if score @s district matches 0 run tag @s add fieldsky4
execute if score @s district matches 1 run tag @s add fielddeep4
scoreboard players set @s district 1
