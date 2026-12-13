advancement grant @s only ashes:solar/c1/c
scoreboard players set @s hs_c 1
tellraw @s {"text":"Đã khắc vào sổ • Sổ tuần: Người mang hồ sơ đi trong khoảng giữa hồi hai và hồi ba. Hai lối duy nhất là đò Đông và cửa xả Nam.","color":"yellow"}
playsound minecraft:block.note_block.pling master @s ~ ~ ~ 0.7 1.2
execute if score @s hs_a matches 1 if score @s hs_b matches 1 if score @s hs_c matches 1 run function ashes:c1/solve
