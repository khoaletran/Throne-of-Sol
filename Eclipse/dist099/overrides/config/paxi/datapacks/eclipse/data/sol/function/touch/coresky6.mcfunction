execute unless dimension sol:hai run return 0
execute if entity @e[type=marker,tag=sol_sealed,tag=vault_sky6,distance=..6] run return run tellraw @s {"text": "Hãy đánh bại đội canh gác trước.", "color": "gold"}
execute unless entity @s[tag=wsky6] run tellraw @s {"text":"Còn thiếu cánh tây.","color":"gold"}
execute unless entity @s[tag=esky6] run tellraw @s {"text":"Còn thiếu cánh đông.","color":"gold"}
execute if entity @s[tag=wsky6,tag=esky6] unless entity @s[advancements={sol:sky6=true}] run function sol:rise/awardsky6
