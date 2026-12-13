execute if entity @s[gamemode=creative] run return 0
execute if entity @s[gamemode=spectator] run return 0
scoreboard players add @s hs_planet_env 1
execute if score @s hs_planet_env matches 120 unless predicate ashes:planet/8/outside run title @s actionbar {"text":"Đất báo động · Hộ Vệ nghe bước nặng; cúi người để tránh bị lộ.","color":"yellow"}
execute if score @s hs_planet_env matches 160 unless predicate ashes:planet/8/outside run effect give @s minecraft:glowing 5 0 true
execute if score @s hs_planet_env matches 160.. run scoreboard players set @s hs_planet_env 0
