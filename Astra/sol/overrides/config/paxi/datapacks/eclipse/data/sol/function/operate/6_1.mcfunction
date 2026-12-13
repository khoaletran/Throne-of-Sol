scoreboard players operation @s prevdial = @s dial
execute unless score #gust bell matches 11..15 run tellraw @s {"text":"Sai nhịp gió. Đợi tín hiệu tiếp theo.","color":"gold"}
execute positioned 0 80 0 if score @s prevdial matches 0 if score #gust bell matches 11..15 run function sol:device/6_0
execute positioned 0 80 0 if score @s prevdial matches 1 if score #gust bell matches 11..15 run function sol:device/6_1
execute positioned 0 80 0 if score @s prevdial matches 2 if score #gust bell matches 11..15 run function sol:finish/6
