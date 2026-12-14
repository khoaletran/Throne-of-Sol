execute unless dimension minecraft:overworld run return 0
execute unless score @s td matches 32..33 run return 0
execute if entity @s[tag=seal_a3] run return 0
tag @s add seal_a3
playsound minecraft:block.amethyst_block.chime master @s
tellraw @s {"text": "Đã mở trụ sét phía tây.", "color": "gold"}
