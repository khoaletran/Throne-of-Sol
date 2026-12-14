execute unless dimension sol:hoa run return 0
execute if entity @e[type=marker,tag=sol_sealed,tag=vault_sky2,distance=..6] run return run tellraw @s {"text": "Hãy đánh bại đội canh gác trước.", "color": "gold"}
execute unless entity @s[tag=wsky2] run tellraw @s {"text":"Còn thiếu cánh tây.","color":"gold"}
execute unless entity @s[tag=esky2] run tellraw @s {"text":"Còn thiếu cánh đông.","color":"gold"}
execute if entity @s[tag=wsky2,tag=esky2] unless entity @s[advancements={sol:sky2=true}] run function sol:rise/awardsky2
