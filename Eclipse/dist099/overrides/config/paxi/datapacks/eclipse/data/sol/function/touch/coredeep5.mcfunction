execute unless entity @s[tag=wdeep5] run tellraw @s {"text":"Còn thiếu cánh tây.","color":"gold"}
execute unless entity @s[tag=edeep5] run tellraw @s {"text":"Còn thiếu cánh đông.","color":"gold"}
execute if entity @s[tag=wdeep5,tag=edeep5] unless entity @s[advancements={sol:deep5=true}] run function sol:rise/awarddeep5
