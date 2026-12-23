execute unless entity @s[tag=wsky3] run tellraw @s {"text":"Còn thiếu cánh tây.","color":"gold"}
execute unless entity @s[tag=esky3] run tellraw @s {"text":"Còn thiếu cánh đông.","color":"gold"}
execute if entity @s[tag=wsky3,tag=esky3] unless entity @s[advancements={sol:sky3=true}] run function sol:rise/awardsky3
