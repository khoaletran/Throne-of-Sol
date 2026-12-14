execute unless dimension minecraft:overworld run return 0
execute if entity @e[type=marker,tag=sol_sealed,tag=vault_deep9,distance=..6] run return run tellraw @s {"text": "Hãy đánh bại đội canh gác trước.", "color": "gold"}
execute unless entity @s[tag=wdeep9] run tellraw @s {"text":"Còn thiếu cánh tây.","color":"gold"}
execute unless entity @s[tag=edeep9] run tellraw @s {"text":"Còn thiếu cánh đông.","color":"gold"}
execute if entity @s[tag=wdeep9,tag=edeep9] unless entity @s[advancements={sol:deep9=true}] run function sol:rise/awarddeep9
