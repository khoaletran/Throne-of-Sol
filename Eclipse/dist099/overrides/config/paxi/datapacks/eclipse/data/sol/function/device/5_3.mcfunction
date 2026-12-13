scoreboard players set @s dial 3
tellraw @s {"text":"Đã xoay","color":"gold"}
execute positioned 0 92 0 run fill ~-4 ~1 ~-62 ~-4 ~4 ~-62 air
execute positioned 0 92 0 run fill ~4 ~1 ~-62 ~4 ~4 ~-62 air
