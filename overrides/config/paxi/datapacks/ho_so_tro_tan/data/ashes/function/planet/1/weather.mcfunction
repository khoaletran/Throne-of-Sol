execute if entity @s[gamemode=creative] run return 0
execute if entity @s[gamemode=spectator] run return 0
scoreboard players add @s hs_planet_env 1
execute if score @s hs_planet_env matches 120 if block ~ ~3 ~ minecraft:air unless entity @s[nbt={active_effects:[{id:"minecraft:fire_resistance"}]}] run title @s actionbar {"text":"Nhật quang thiêu nóng · Núp dưới mái hoặc uống Kháng lửa.","color":"yellow"}
execute if score @s hs_planet_env matches 160 if block ~ ~3 ~ minecraft:air unless entity @s[nbt={active_effects:[{id:"minecraft:fire_resistance"}]}] run effect give @s minecraft:weakness 4 0 true
execute if score @s hs_planet_env matches 160.. run scoreboard players set @s hs_planet_env 0
