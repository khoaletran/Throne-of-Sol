execute unless dimension sol:thuy run return 0
execute if entity @e[type=marker,tag=sol_sealed,tag=vault_deep0,distance=..6] run return run tellraw @s {"text": "Hãy đánh bại đội canh gác trước.", "color": "gold"}
execute unless entity @s[tag=wdeep0] run tellraw @s {"text":"Còn thiếu cánh tây.","color":"gold"}
execute unless entity @s[tag=edeep0] run tellraw @s {"text":"Còn thiếu cánh đông.","color":"gold"}
execute if entity @s[tag=wdeep0,tag=edeep0] unless entity @s[advancements={sol:deep0=true}] run function sol:rise/awarddeep0
