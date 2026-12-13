scoreboard players set @s dial 3
tellraw @s {"text":"Nở hoa","color":"gold"}
execute positioned 1600 80 0 run fill ~-6 ~0 ~-64 ~-6 ~0 ~-60 water
execute positioned 1600 80 0 run setblock ~-6 ~1 ~-62 lily_pad
execute positioned 1600 80 0 run fill ~-5 ~1 ~-62 ~-5 ~4 ~-62 cherry_log
execute positioned 1600 80 0 run fill ~-7 ~5 ~-64 ~-3 ~6 ~-60 cherry_leaves[persistent=true]
execute positioned 1600 80 0 run fill ~6 ~0 ~-64 ~6 ~0 ~-60 water
execute positioned 1600 80 0 run setblock ~6 ~1 ~-62 lily_pad
execute positioned 1600 80 0 run fill ~7 ~1 ~-62 ~7 ~4 ~-62 cherry_log
execute positioned 1600 80 0 run fill ~5 ~5 ~-64 ~9 ~6 ~-60 cherry_leaves[persistent=true]
