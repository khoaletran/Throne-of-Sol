execute unless entity @s[tag=wdeep8] run tellraw @s {"text":"Còn thiếu cánh tây.","color":"gold"}
execute unless entity @s[tag=edeep8] run tellraw @s {"text":"Còn thiếu cánh đông.","color":"gold"}
execute if entity @s[tag=wdeep8,tag=edeep8] unless entity @s[advancements={sol:deep8=true}] run function sol:rise/awarddeep8
