scoreboard players set @s dial 1
tellraw @s {"text":"Có nước","color":"gold"}
execute positioned 1600 80 0 run fill ~-6 ~0 ~-64 ~-6 ~0 ~-60 water
execute positioned 1600 80 0 run fill ~6 ~0 ~-64 ~6 ~0 ~-60 water
