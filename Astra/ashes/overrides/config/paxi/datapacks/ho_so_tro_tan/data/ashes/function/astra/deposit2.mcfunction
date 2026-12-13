execute if entity @s[tag=ast_sun] run return 0
execute if entity @s[tag=ast2] run return 0
execute unless score @s hs_stage matches 3.. run return 0
execute unless items entity @s weapon.mainhand paper[custom_data~{hs_planet_offering:2}] run return run function ashes:astra/status
execute unless function ashes:astra/mark2 run return 0
execute store result score @s ast_count run clear @s paper[custom_data~{hs_planet_offering:2}] 1
execute unless score @s ast_count matches 1 run tag @s remove ast2
function ashes:astra/status
execute if score @s ast_count matches 8 unless entity @s[tag=ast_sun] run function ashes:astra/unlock
