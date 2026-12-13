execute store result score #x district run data get entity @s Pos[0]
execute store result score #z district run data get entity @s Pos[2]
scoreboard players operation #x district /= #size district
scoreboard players operation #z district /= #size district
execute store result storage sol:field arg.x int 1 run scoreboard players get #x district
execute store result storage sol:field arg.z int 1 run scoreboard players get #z district
scoreboard players operation #x district *= #size district
scoreboard players operation #z district *= #size district
function sol:wild/roll with storage sol:field arg
