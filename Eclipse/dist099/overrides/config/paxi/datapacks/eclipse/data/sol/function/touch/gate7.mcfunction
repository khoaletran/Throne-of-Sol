execute if score @s td matches 75..79 run function sol:depart7
execute if score @s td matches 74 if items entity @s weapon.mainhand solrpg:key_earth[custom_data~{key7:1b}] run function sol:open7
execute if score @s td matches ..74 run tellraw @s {"text":"Cổng khóa. Hãy cầm đúng chìa.","color":"gold"}
