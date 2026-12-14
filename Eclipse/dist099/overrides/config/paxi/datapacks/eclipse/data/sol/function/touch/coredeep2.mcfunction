execute unless dimension sol:hoa run return 0
execute if entity @e[type=marker,tag=sol_sealed,tag=vault_deep2,distance=..6] run return run tellraw @s {"text": "Hãy đánh bại đội canh gác trước.", "color": "gold"}
execute unless entity @s[tag=wdeep2] run tellraw @s {"text":"Còn thiếu cánh tây.","color":"gold"}
execute unless entity @s[tag=edeep2] run tellraw @s {"text":"Còn thiếu cánh đông.","color":"gold"}
execute if entity @s[tag=wdeep2,tag=edeep2] unless entity @s[advancements={sol:deep2=true}] run function sol:rise/awarddeep2
