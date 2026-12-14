execute unless dimension minecraft:overworld run return 0
execute unless score @s td matches 62..63 run return 0
execute if entity @s[tag=seal_b6] run return 0
tag @s add seal_b6
playsound minecraft:block.amethyst_block.chime master @s
tellraw @s {"text": "Đã mở van nước phía đông.", "color": "gold"}
