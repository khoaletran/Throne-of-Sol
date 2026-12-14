execute if score @s td matches 25..79 run function sol:depart2
execute if score @s td matches 24 if items entity @s weapon.mainhand solrpg:key_mars[custom_data~{key2:1b}] run function sol:open2
execute if score @s td matches ..24 run tellraw @s {"text":"Cổng khóa. Hãy cầm đúng chìa.","color":"gold"}
