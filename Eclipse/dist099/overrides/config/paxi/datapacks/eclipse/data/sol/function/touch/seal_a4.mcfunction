execute unless dimension minecraft:overworld run return 0
execute unless score @s td matches 42..43 run return 0
execute if entity @s[tag=seal_a4] run return 0
tag @s add seal_a4
playsound minecraft:block.amethyst_block.chime master @s
tellraw @s {"text": "Đã mở cung đá phía tây.", "color": "gold"}
