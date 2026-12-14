execute unless dimension minecraft:overworld run return 0
execute unless score @s td matches 22..23 run return 0
execute if entity @s[tag=seal_b2] run return 0
tag @s add seal_b2
playsound minecraft:block.amethyst_block.chime master @s
tellraw @s {"text": "Đã mở cờ phía đông.", "color": "gold"}
