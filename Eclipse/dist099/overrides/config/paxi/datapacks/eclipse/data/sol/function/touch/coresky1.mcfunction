execute unless dimension sol:kim run return 0
execute if entity @e[type=marker,tag=sol_sealed,tag=vault_sky1,distance=..6] run return run tellraw @s {"text": "Hãy đánh bại đội canh gác trước.", "color": "gold"}
execute unless entity @s[tag=wsky1] run tellraw @s {"text":"Còn thiếu cánh tây.","color":"gold"}
execute unless entity @s[tag=esky1] run tellraw @s {"text":"Còn thiếu cánh đông.","color":"gold"}
execute if entity @s[tag=wsky1,tag=esky1] unless entity @s[advancements={sol:sky1=true}] run function sol:rise/awardsky1
