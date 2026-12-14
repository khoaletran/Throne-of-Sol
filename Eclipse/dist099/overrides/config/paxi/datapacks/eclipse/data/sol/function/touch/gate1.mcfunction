execute if score @s td matches 15..79 run function sol:depart1
execute if score @s td matches 14 if items entity @s weapon.mainhand solrpg:key_venus[custom_data~{key1:1b}] run function sol:open1
execute if score @s td matches ..14 run tellraw @s {"text":"Cổng khóa. Hãy cầm đúng chìa.","color":"gold"}
