execute if score @s td matches 45..79 run function sol:depart4
execute if score @s td matches 44 if items entity @s weapon.mainhand solrpg:key_saturn[custom_data~{key4:1b}] run function sol:open4
execute if score @s td matches ..44 run tellraw @s {"text":"Cổng khóa. Hãy cầm đúng chìa.","color":"gold"}
