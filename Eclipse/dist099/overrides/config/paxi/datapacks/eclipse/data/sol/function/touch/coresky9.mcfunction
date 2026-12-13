execute unless entity @s[tag=wsky9] run tellraw @s {"text":"Còn thiếu cánh tây.","color":"gold"}
execute unless entity @s[tag=esky9] run tellraw @s {"text":"Còn thiếu cánh đông.","color":"gold"}
execute if entity @s[tag=wsky9,tag=esky9] unless entity @s[advancements={sol:sky9=true}] run function sol:rise/awardsky9
