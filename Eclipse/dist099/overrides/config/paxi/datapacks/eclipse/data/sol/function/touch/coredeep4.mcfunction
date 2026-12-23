execute unless entity @s[tag=wdeep4] run tellraw @s {"text":"Còn thiếu cánh tây.","color":"gold"}
execute unless entity @s[tag=edeep4] run tellraw @s {"text":"Còn thiếu cánh đông.","color":"gold"}
execute if entity @s[tag=wdeep4,tag=edeep4] unless entity @s[advancements={sol:deep4=true}] run function sol:rise/awarddeep4
