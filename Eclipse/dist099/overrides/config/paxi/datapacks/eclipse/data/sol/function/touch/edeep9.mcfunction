execute unless dimension minecraft:overworld run return 0
execute if entity @e[type=marker,tag=sol_sealed,tag=vault_deep9,distance=..6] run return run tellraw @s {"text": "Hãy đánh bại đội canh gác trước.", "color": "gold"}
tag @s add edeep9
playsound minecraft:block.amethyst_block.chime master @s
tellraw @s {"text":"Đã thắp cánh đông.","color":"gold"}
