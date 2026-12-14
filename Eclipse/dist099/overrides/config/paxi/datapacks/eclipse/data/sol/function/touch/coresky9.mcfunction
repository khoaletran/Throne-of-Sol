execute unless dimension minecraft:overworld run return 0
execute if entity @e[type=marker,tag=sol_sealed,tag=vault_sky9,distance=..6] run return run tellraw @s {"text": "Hãy đánh bại đội canh gác trước.", "color": "gold"}
execute unless entity @s[tag=wsky9] run tellraw @s {"text":"Còn thiếu cánh tây.","color":"gold"}
execute unless entity @s[tag=esky9] run tellraw @s {"text":"Còn thiếu cánh đông.","color":"gold"}
execute if entity @s[tag=wsky9,tag=esky9] unless entity @s[advancements={sol:sky9=true}] run function sol:rise/awardsky9
