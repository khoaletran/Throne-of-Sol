execute unless entity @s[tag=wdeep6] run tellraw @s {"text":"Còn thiếu cánh tây.","color":"gold"}
execute unless entity @s[tag=edeep6] run tellraw @s {"text":"Còn thiếu cánh đông.","color":"gold"}
execute if entity @s[tag=wdeep6,tag=edeep6] unless entity @s[advancements={sol:deep6=true}] run function sol:rise/awarddeep6
