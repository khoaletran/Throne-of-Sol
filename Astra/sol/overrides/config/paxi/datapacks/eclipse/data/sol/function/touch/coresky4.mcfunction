execute unless entity @s[tag=wsky4] run tellraw @s {"text":"Còn thiếu cánh tây.","color":"gold"}
execute unless entity @s[tag=esky4] run tellraw @s {"text":"Còn thiếu cánh đông.","color":"gold"}
execute if entity @s[tag=wsky4,tag=esky4] unless entity @s[advancements={sol:sky4=true}] run function sol:rise/awardsky4
