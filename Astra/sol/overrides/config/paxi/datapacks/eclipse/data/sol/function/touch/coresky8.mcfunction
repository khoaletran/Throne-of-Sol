execute unless entity @s[tag=wsky8] run tellraw @s {"text":"Còn thiếu cánh tây.","color":"gold"}
execute unless entity @s[tag=esky8] run tellraw @s {"text":"Còn thiếu cánh đông.","color":"gold"}
execute if entity @s[tag=wsky8,tag=esky8] unless entity @s[advancements={sol:sky8=true}] run function sol:rise/awardsky8
