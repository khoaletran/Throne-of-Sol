execute if items entity @s weapon.mainhand paper[custom_data~{hs_planet_offering:8}] run return run function sol:astra/deposit8
execute if items entity @s weapon.mainhand paper run return run function sol:astra/status
execute if score @s td matches 75..79 run function sol:depart7
execute if score @s td matches 74 if items entity @s weapon.mainhand tripwire_hook[custom_data~{key7:1b}] run function sol:open7
execute if score @s td matches ..74 run tellraw @s {"text":"Cổng khóa. Hãy cầm đúng chìa.","color":"gold"}
