execute unless entity @s[tag=wsky1] run tellraw @s {"text":"Còn thiếu cánh tây.","color":"gold"}
execute unless entity @s[tag=esky1] run tellraw @s {"text":"Còn thiếu cánh đông.","color":"gold"}
execute if entity @s[tag=wsky1,tag=esky1] unless entity @s[advancements={sol:sky1=true}] run function sol:rise/awardsky1
