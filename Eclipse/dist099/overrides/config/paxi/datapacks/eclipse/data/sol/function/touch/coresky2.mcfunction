execute unless entity @s[tag=wsky2] run tellraw @s {"text":"Còn thiếu cánh tây.","color":"gold"}
execute unless entity @s[tag=esky2] run tellraw @s {"text":"Còn thiếu cánh đông.","color":"gold"}
execute if entity @s[tag=wsky2,tag=esky2] unless entity @s[advancements={sol:sky2=true}] run function sol:rise/awardsky2
