scoreboard players operation @s prevdial = @s dial
execute positioned 0 158 0 if score @s prevdial matches 0 run function sol:device/3_3
execute positioned 0 158 0 if score @s prevdial matches 1 run function sol:device/3_2
execute positioned 0 158 0 if score @s prevdial matches 2 run function sol:device/3_1
execute positioned 0 158 0 if score @s prevdial matches 3 run function sol:device/3_0
execute positioned 0 158 0 if score @s prevdial matches 4 run function sol:finish/3
execute positioned 0 158 0 if score @s prevdial matches 5 run function sol:device/3_6
execute positioned 0 158 0 if score @s prevdial matches 6 run function sol:device/3_5
