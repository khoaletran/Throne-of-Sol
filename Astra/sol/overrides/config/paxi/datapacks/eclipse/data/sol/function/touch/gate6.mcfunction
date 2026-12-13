execute if items entity @s weapon.mainhand paper[custom_data~{hs_planet_offering:7}] run return run function sol:astra/deposit7
execute if items entity @s weapon.mainhand paper run return run function sol:astra/status
execute if score @s td matches 65..79 run function sol:depart6
execute if score @s td matches 64 if items entity @s weapon.mainhand tripwire_hook[custom_data~{key6:1b}] run function sol:open6
execute if score @s td matches ..64 run tellraw @s {"text":"Cổng khóa. Hãy cầm đúng chìa.","color":"gold"}
