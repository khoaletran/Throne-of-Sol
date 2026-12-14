execute unless dimension minecraft:overworld run return 0
execute unless score @s td matches 72..73 run return 0
execute if entity @s[tag=seal_a7] run return 0
tag @s add seal_a7
playsound minecraft:block.amethyst_block.chime master @s
tellraw @s {"text": "Đã mở mạch rễ phía tây.", "color": "gold"}
