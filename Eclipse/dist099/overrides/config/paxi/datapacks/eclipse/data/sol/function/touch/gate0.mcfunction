execute if score @s td matches 5..79 run function sol:depart0
execute if score @s td matches 4 if items entity @s weapon.mainhand tripwire_hook[custom_data~{key0:1b}] run function sol:open0
execute if score @s td matches ..4 run tellraw @s {"text":"Cổng khóa. Hãy cầm đúng chìa.","color":"gold"}
