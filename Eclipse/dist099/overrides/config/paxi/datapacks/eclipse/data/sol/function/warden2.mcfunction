advancement revoke @s only sol:warden2
execute if dimension minecraft:overworld if score @s td matches 23 if entity @e[tag=ruin2,distance=..30] run function sol:won2
