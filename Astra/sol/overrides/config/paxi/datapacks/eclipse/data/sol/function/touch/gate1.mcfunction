execute if items entity @s weapon.mainhand paper[custom_data~{hs_planet_offering:2}] run return run function sol:astra/deposit2
execute if items entity @s weapon.mainhand paper run return run function sol:astra/status
execute if score @s td matches 15..79 run function sol:depart1
execute if score @s td matches 14 if items entity @s weapon.mainhand tripwire_hook[custom_data~{key1:1b}] run function sol:open1
execute if score @s td matches ..14 run tellraw @s {"text":"Cổng khóa. Hãy cầm đúng chìa.","color":"gold"}
