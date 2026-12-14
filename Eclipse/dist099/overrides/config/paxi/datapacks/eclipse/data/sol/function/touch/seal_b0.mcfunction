execute unless dimension minecraft:overworld run return 0
execute unless score @s td matches 2..3 run return 0
execute if entity @s[tag=seal_b0] run return 0
tag @s add seal_b0
playsound minecraft:block.amethyst_block.chime master @s
tellraw @s {"text": "Đã mở lò đúc phía đông.", "color": "gold"}
