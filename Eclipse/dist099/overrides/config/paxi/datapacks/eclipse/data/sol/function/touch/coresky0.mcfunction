execute unless dimension sol:thuy run return 0
execute if entity @e[type=marker,tag=sol_sealed,tag=vault_sky0,distance=..6] run return run tellraw @s {"text": "Hãy đánh bại đội canh gác trước.", "color": "gold"}
execute unless entity @s[tag=wsky0] run tellraw @s {"text":"Còn thiếu cánh tây.","color":"gold"}
execute unless entity @s[tag=esky0] run tellraw @s {"text":"Còn thiếu cánh đông.","color":"gold"}
execute if entity @s[tag=wsky0,tag=esky0] unless entity @s[advancements={sol:sky0=true}] run function sol:rise/awardsky0
