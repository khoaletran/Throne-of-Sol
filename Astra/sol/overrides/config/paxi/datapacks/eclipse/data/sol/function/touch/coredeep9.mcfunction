execute unless entity @s[tag=wdeep9] run tellraw @s {"text":"Còn thiếu cánh tây.","color":"gold"}
execute unless entity @s[tag=edeep9] run tellraw @s {"text":"Còn thiếu cánh đông.","color":"gold"}
execute if entity @s[tag=wdeep9,tag=edeep9] unless entity @s[advancements={sol:deep9=true}] run function sol:rise/awarddeep9
