execute if items entity @s weapon.mainhand paper[custom_data~{hs_planet_offering:6}] run return run function sol:astra/deposit6
execute if items entity @s weapon.mainhand paper run return run function sol:astra/status
execute if score @s td matches 55..79 run function sol:depart5
execute if score @s td matches 54 if items entity @s weapon.mainhand tripwire_hook[custom_data~{key5:1b}] run function sol:open5
execute if score @s td matches ..54 run tellraw @s {"text":"Cổng khóa. Hãy cầm đúng chìa.","color":"gold"}
