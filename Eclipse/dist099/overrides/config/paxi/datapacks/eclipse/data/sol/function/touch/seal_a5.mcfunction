execute unless dimension minecraft:overworld run return 0
execute unless score @s td matches 52..53 run return 0
execute if entity @s[tag=seal_a5] run return 0
tag @s add seal_a5
playsound minecraft:block.amethyst_block.chime master @s
tellraw @s {"text": "Đã mở đèn phía tây.", "color": "gold"}
