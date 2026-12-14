execute if score @s td matches 35..79 run function sol:depart3
execute if score @s td matches 34 if items entity @s weapon.mainhand solrpg:key_jupiter[custom_data~{key3:1b}] run function sol:open3
execute if score @s td matches ..34 run tellraw @s {"text":"Cổng khóa. Hãy cầm đúng chìa.","color":"gold"}
