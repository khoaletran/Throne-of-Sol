execute unless dimension minecraft:overworld run return 0
execute unless score @s td matches 12..13 run return 0
execute if entity @s[tag=seal_b1] run return 0
tag @s add seal_b1
playsound minecraft:block.amethyst_block.chime master @s
tellraw @s {"text": "Đã mở van phía đông.", "color": "gold"}
