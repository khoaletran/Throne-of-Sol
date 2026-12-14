execute unless dimension sol:hai run return 0
execute if entity @e[type=marker,tag=sol_sealed,tag=vault_deep6,distance=..6] run return run tellraw @s {"text": "Hãy đánh bại đội canh gác trước.", "color": "gold"}
execute unless entity @s[tag=wdeep6] run tellraw @s {"text":"Còn thiếu cánh tây.","color":"gold"}
execute unless entity @s[tag=edeep6] run tellraw @s {"text":"Còn thiếu cánh đông.","color":"gold"}
execute if entity @s[tag=wdeep6,tag=edeep6] unless entity @s[advancements={sol:deep6=true}] run function sol:rise/awarddeep6
