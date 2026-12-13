execute if items entity @s weapon.mainhand paper[custom_data~{hs_planet_offering:4}] run return run function sol:astra/deposit4
execute if items entity @s weapon.mainhand paper run return run function sol:astra/status
execute if score @s td matches 35..79 run function sol:depart3
execute if score @s td matches 34 if items entity @s weapon.mainhand tripwire_hook[custom_data~{key3:1b}] run function sol:open3
execute if score @s td matches ..34 run tellraw @s {"text":"Cổng khóa. Hãy cầm đúng chìa.","color":"gold"}
