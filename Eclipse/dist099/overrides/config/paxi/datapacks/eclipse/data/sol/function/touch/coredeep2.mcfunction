execute unless entity @s[tag=wdeep2] run tellraw @s {"text":"Còn thiếu cánh tây.","color":"gold"}
execute unless entity @s[tag=edeep2] run tellraw @s {"text":"Còn thiếu cánh đông.","color":"gold"}
execute if entity @s[tag=wdeep2,tag=edeep2] unless entity @s[advancements={sol:deep2=true}] run function sol:rise/awarddeep2
