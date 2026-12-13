execute if items entity @s weapon.mainhand paper[custom_data~{hs_planet_offering:3}] run return run function sol:astra/deposit3
execute if items entity @s weapon.mainhand paper run return run function sol:astra/status
execute if score @s td matches 25..79 run function sol:depart2
execute if score @s td matches 24 if items entity @s weapon.mainhand tripwire_hook[custom_data~{key2:1b}] run function sol:open2
execute if score @s td matches ..24 run tellraw @s {"text":"Cổng khóa. Hãy cầm đúng chìa.","color":"gold"}
