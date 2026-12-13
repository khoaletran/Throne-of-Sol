advancement revoke @s only sol:warden1
execute if dimension minecraft:overworld if score @s td matches 13 if entity @e[tag=ruin1,distance=..30] run function sol:won1
