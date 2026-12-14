execute unless dimension sol:bang run return 0
execute if entity @e[type=marker,tag=sol_sealed,tag=vault_sky5,distance=..6] run return run tellraw @s {"text": "Hãy đánh bại đội canh gác trước.", "color": "gold"}
execute unless entity @s[tag=wsky5] run tellraw @s {"text":"Còn thiếu cánh tây.","color":"gold"}
execute unless entity @s[tag=esky5] run tellraw @s {"text":"Còn thiếu cánh đông.","color":"gold"}
execute if entity @s[tag=wsky5,tag=esky5] unless entity @s[advancements={sol:sky5=true}] run function sol:rise/awardsky5
