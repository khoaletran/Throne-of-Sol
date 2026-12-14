execute unless dimension sol:kim run return 0
execute if entity @e[type=marker,tag=sol_sealed,tag=vault_deep1,distance=..6] run return run tellraw @s {"text": "Hãy đánh bại đội canh gác trước.", "color": "gold"}
execute unless entity @s[tag=wdeep1] run tellraw @s {"text":"Còn thiếu cánh tây.","color":"gold"}
execute unless entity @s[tag=edeep1] run tellraw @s {"text":"Còn thiếu cánh đông.","color":"gold"}
execute if entity @s[tag=wdeep1,tag=edeep1] unless entity @s[advancements={sol:deep1=true}] run function sol:rise/awarddeep1
