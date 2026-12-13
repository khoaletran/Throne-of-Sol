advancement grant @s only ashes:solar/c2/c
scoreboard players set @s hs_c 1
tellraw @s {"text":"Đã khắc vào sổ • Ba hòm vừa vớt: Mỏ Neo 8 cân; Cá Trắng 10 cân; Vỏ Sò 12 cân. Cả ba đã ngập.","color":"yellow"}
playsound minecraft:block.note_block.pling master @s ~ ~ ~ 0.7 1.2
execute if score @s hs_a matches 1 if score @s hs_b matches 1 if score @s hs_c matches 1 run function ashes:c2/solve
