advancement grant @s only ashes:solar/c8/b
scoreboard players set @s hs_b 1
tellraw @s {"text":"Đã khắc vào sổ • Phiếu giao ca: Đoàn B không mang Búa. Đoàn C dùng Mỏ Neo.","color":"yellow"}
playsound minecraft:block.note_block.pling master @s ~ ~ ~ 0.7 1.2
execute if score @s hs_a matches 1 if score @s hs_b matches 1 if score @s hs_c matches 1 run function ashes:c8/solve
