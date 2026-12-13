execute if entity @s[gamemode=creative] run return 0
execute if entity @s[gamemode=spectator] run return 0
scoreboard players add @s hs_planet_env 1
execute if score @s hs_planet_env matches 120 run title @s actionbar {"text":"Trọng lực ép · Đi đất phẳng, đừng nhảy qua đảo khi có giông.","color":"yellow"}
execute if score @s hs_planet_env matches 160 run effect give @s minecraft:slowness 4 0 true
execute if score @s hs_planet_env matches 160.. run scoreboard players set @s hs_planet_env 0
