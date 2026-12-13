scoreboard players operation @s prevdial = @s dial
execute positioned 0 171 0 if block ~-37 ~0 ~-43 packed_ice run tellraw @s {"text":"Chưa khai thác băng cạnh bia dưới giếng.","color":"gold"}
execute positioned 0 171 0 if score @s prevdial matches 0 unless block ~-37 ~0 ~-43 packed_ice run function sol:device/2_0
execute positioned 0 171 0 if score @s prevdial matches 1 unless block ~-37 ~0 ~-43 packed_ice run function sol:device/2_1
execute positioned 0 171 0 if score @s prevdial matches 2 unless block ~-37 ~0 ~-43 packed_ice run function sol:finish/2
