scoreboard players set @s dial 2
tellraw @s {"text":"Đã gieo","color":"gold"}
execute positioned 1600 88 0 run fill ~-6 ~0 ~-64 ~-6 ~0 ~-60 water
execute positioned 1600 88 0 run setblock ~-6 ~1 ~-62 lily_pad
execute positioned 1600 88 0 run fill ~6 ~0 ~-64 ~6 ~0 ~-60 water
execute positioned 1600 88 0 run setblock ~6 ~1 ~-62 lily_pad
