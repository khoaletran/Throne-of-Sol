execute unless entity @s[tag=wdeep7] run tellraw @s {"text":"Còn thiếu cánh tây.","color":"gold"}
execute unless entity @s[tag=edeep7] run tellraw @s {"text":"Còn thiếu cánh đông.","color":"gold"}
execute if entity @s[tag=wdeep7,tag=edeep7] unless entity @s[advancements={sol:deep7=true}] run function sol:rise/awarddeep7
