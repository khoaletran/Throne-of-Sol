execute unless entity @s[tag=wsky7] run tellraw @s {"text":"Còn thiếu cánh tây.","color":"gold"}
execute unless entity @s[tag=esky7] run tellraw @s {"text":"Còn thiếu cánh đông.","color":"gold"}
execute if entity @s[tag=wsky7,tag=esky7] unless entity @s[advancements={sol:sky7=true}] run function sol:rise/awardsky7
