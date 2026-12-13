advancement revoke @s only sol:keywarden
execute if dimension minecraft:overworld if score @s td matches 3 if entity @e[type=marker,tag=ruin,distance=..28] run function sol:win3
