execute unless entity @s[tag=wdeep0] run tellraw @s {"text":"Còn thiếu cánh tây.","color":"gold"}
execute unless entity @s[tag=edeep0] run tellraw @s {"text":"Còn thiếu cánh đông.","color":"gold"}
execute if entity @s[tag=wdeep0,tag=edeep0] unless entity @s[advancements={sol:deep0=true}] run function sol:rise/awarddeep0
