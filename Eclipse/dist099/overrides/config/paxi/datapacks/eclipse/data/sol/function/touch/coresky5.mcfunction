execute unless entity @s[tag=wsky5] run tellraw @s {"text":"Còn thiếu cánh tây.","color":"gold"}
execute unless entity @s[tag=esky5] run tellraw @s {"text":"Còn thiếu cánh đông.","color":"gold"}
execute if entity @s[tag=wsky5,tag=esky5] unless entity @s[advancements={sol:sky5=true}] run function sol:rise/awardsky5
