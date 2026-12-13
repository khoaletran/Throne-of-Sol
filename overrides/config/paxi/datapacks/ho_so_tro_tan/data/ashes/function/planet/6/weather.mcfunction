execute if entity @s[gamemode=creative] run return 0
execute if entity @s[gamemode=spectator] run return 0
scoreboard players add @s hs_planet_env 1
execute if score @s hs_planet_env matches 120 if block ~ ~3 ~ minecraft:air unless items entity @s armor.chest minecraft:leather_chestplate run title @s actionbar {"text":"Gió lạnh trục nghiêng · Núp mái và mặc áo da để tránh cóng.","color":"yellow"}
execute if score @s hs_planet_env matches 160 if block ~ ~3 ~ minecraft:air unless items entity @s armor.chest minecraft:leather_chestplate run effect give @s minecraft:slowness 4 0 true
execute if score @s hs_planet_env matches 160.. run scoreboard players set @s hs_planet_env 0
