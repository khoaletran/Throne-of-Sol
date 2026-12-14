execute unless dimension minecraft:overworld run return 0
execute if entity @e[type=marker,tag=sol_sealed,tag=vault_deep7,distance=..6] run return run tellraw @s {"text": "Hãy đánh bại đội canh gác trước.", "color": "gold"}
execute unless entity @s[tag=wdeep7] run tellraw @s {"text":"Còn thiếu cánh tây.","color":"gold"}
execute unless entity @s[tag=edeep7] run tellraw @s {"text":"Còn thiếu cánh đông.","color":"gold"}
execute if entity @s[tag=wdeep7,tag=edeep7] unless entity @s[advancements={sol:deep7=true}] run function sol:rise/awarddeep7
