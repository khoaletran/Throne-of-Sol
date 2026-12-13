scoreboard players set @s dial 1
tellraw @s {"text":"Gương tây 0/2 • Đông 1/2","color":"gold"}
execute positioned 0 80 0 run setblock ~-11 ~0 ~-61 sea_lantern
execute positioned 0 80 0 run setblock ~-10 ~0 ~-61 obsidian
execute positioned 0 80 0 run setblock ~-9 ~0 ~-61 obsidian
execute positioned 0 80 0 run fill ~-12 ~5 ~-56 ~-8 ~5 ~-53 air
execute positioned 0 80 0 run fill ~-12 ~5 ~-56 ~-11 ~5 ~-53 tinted_glass
execute positioned 0 80 0 run setblock ~9 ~0 ~-61 obsidian
execute positioned 0 80 0 run setblock ~10 ~0 ~-61 sea_lantern
execute positioned 0 80 0 run setblock ~11 ~0 ~-61 obsidian
execute positioned 0 80 0 run fill ~8 ~5 ~-56 ~12 ~5 ~-53 air
execute positioned 0 80 0 run fill ~10 ~5 ~-56 ~11 ~5 ~-53 tinted_glass
