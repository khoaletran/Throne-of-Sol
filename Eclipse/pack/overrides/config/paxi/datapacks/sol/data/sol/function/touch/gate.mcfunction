execute if dimension minecraft:overworld if score @s td matches 5.. run function sol:travel
execute if score @s td matches ..4 unless items entity @s weapon.mainhand tripwire_hook[custom_data~{tdkey:1b}] run tellraw @s {"text": "Cửa còn khóa. Cầm chìa hầm tro.", "color": "gold"}
execute if score @s td matches 4 if items entity @s weapon.mainhand tripwire_hook[custom_data~{tdkey:1b}] run function sol:open
