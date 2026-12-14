execute unless dimension sol:moc run return 0
execute if entity @e[type=marker,tag=sol_sealed,tag=vault_sky3,distance=..6] run return run tellraw @s {"text": "Hãy đánh bại đội canh gác trước.", "color": "gold"}
execute unless entity @s[tag=wsky3] run tellraw @s {"text":"Còn thiếu cánh tây.","color":"gold"}
execute unless entity @s[tag=esky3] run tellraw @s {"text":"Còn thiếu cánh đông.","color":"gold"}
execute if entity @s[tag=wsky3,tag=esky3] unless entity @s[advancements={sol:sky3=true}] run function sol:rise/awardsky3
