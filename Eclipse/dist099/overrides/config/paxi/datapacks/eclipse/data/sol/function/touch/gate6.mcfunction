execute if score @s td matches 65..79 run function sol:depart6
execute if score @s td matches 64 if items entity @s weapon.mainhand solrpg:key_neptune[custom_data~{key6:1b}] run function sol:open6
execute if score @s td matches ..64 run tellraw @s {"text":"Cổng khóa. Hãy cầm đúng chìa.","color":"gold"}
