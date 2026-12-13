execute if items entity @s weapon.mainhand paper[custom_data~{hs_planet_offering:5}] run return run function sol:astra/deposit5
execute if items entity @s weapon.mainhand paper run return run function sol:astra/status
execute if score @s td matches 45..79 run function sol:depart4
execute if score @s td matches 44 if items entity @s weapon.mainhand tripwire_hook[custom_data~{key4:1b}] run function sol:open4
execute if score @s td matches ..44 run tellraw @s {"text":"Cổng khóa. Hãy cầm đúng chìa.","color":"gold"}
