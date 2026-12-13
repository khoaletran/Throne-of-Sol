execute if entity @s[tag=ast_sun] run return 0
execute if entity @s[tag=ast5] run return 0
execute unless score @s td matches 50.. run return 0
execute unless items entity @s weapon.mainhand paper[custom_data~{hs_planet_offering:5}] run return run function sol:astra/status
execute unless function sol:astra/mark5 run return 0
execute store result score @s ast_count run clear @s paper[custom_data~{hs_planet_offering:5}] 1
execute unless score @s ast_count matches 1 run tag @s remove ast5
function sol:astra/status
execute if score @s ast_count matches 8 unless entity @s[tag=ast_sun] run function sol:astra/unlock
