execute if score @s td matches 55..79 run function sol:depart5
execute if score @s td matches 54 if items entity @s weapon.mainhand solrpg:key_uranus[custom_data~{key5:1b}] run function sol:open5
execute if score @s td matches ..54 run tellraw @s {"text":"Cổng khóa. Hãy cầm đúng chìa.","color":"gold"}
