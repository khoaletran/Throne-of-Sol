scoreboard players operation @s prevdial = @s dial
execute positioned 0 96 0 if score @s prevdial matches 0 run function sol:device/1_1
execute positioned 0 96 0 if score @s prevdial matches 1 run function sol:device/1_1
execute positioned 0 96 0 if score @s prevdial matches 2 run function sol:device/1_2
execute positioned 0 96 0 if score @s prevdial matches 3 run function sol:device/1_3
