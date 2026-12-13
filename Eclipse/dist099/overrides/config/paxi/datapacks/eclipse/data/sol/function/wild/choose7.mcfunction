execute store result score @s district run data get entity @s Pos[1]
execute unless score @s district matches 24..198 run return run kill @s
tag @s add field98
forceload add ~-56 ~-46 ~56 ~46
execute store result score @s district run random value 0..3
execute if score @s district matches 0 run tag @s add fieldsky7
execute if score @s district matches 1 run tag @s add fielddeep7
execute if score @s district matches 2 run tag @s add fieldsky9
execute if score @s district matches 3 run tag @s add fielddeep9
scoreboard players set @s district 1
