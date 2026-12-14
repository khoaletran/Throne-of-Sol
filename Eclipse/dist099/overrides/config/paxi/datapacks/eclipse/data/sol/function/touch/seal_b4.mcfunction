execute unless dimension minecraft:overworld run return 0
execute unless score @s td matches 42..43 run return 0
execute if entity @s[tag=seal_b4] run return 0
tag @s add seal_b4
playsound minecraft:block.amethyst_block.chime master @s
tellraw @s {"text": "Đã mở cung đá phía đông.", "color": "gold"}
