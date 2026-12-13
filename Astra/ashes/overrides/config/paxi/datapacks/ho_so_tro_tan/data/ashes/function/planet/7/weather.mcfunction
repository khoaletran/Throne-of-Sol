execute if entity @s[gamemode=creative] run return 0
execute if entity @s[gamemode=spectator] run return 0
scoreboard players add @s hs_planet_env 1
execute if score @s hs_planet_env matches 120 if block ~ ~3 ~ minecraft:air run title @s actionbar {"text":"Gió áp suất · Tìm công trình có mái hoặc tránh tiến khi nghe còi.","color":"yellow"}
execute if score @s hs_planet_env matches 160 if block ~ ~3 ~ minecraft:air run effect give @s minecraft:mining_fatigue 4 0 true
execute if score @s hs_planet_env matches 160.. run scoreboard players set @s hs_planet_env 0
