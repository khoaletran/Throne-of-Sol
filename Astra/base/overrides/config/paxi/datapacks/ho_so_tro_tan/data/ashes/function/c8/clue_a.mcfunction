advancement grant @s only ashes:solar/c8/a
scoreboard players set @s hs_a 1
tellraw @s {"text":"Đã khắc vào sổ • Sổ quặng: Có ba đoàn A, B, C. Mỗi đoàn dùng một dấu: Búa, Đèn hoặc Mỏ Neo; các dấu không lặp.","color":"yellow"}
playsound minecraft:block.note_block.pling master @s ~ ~ ~ 0.7 1.2
execute if score @s hs_a matches 1 if score @s hs_b matches 1 if score @s hs_c matches 1 run function ashes:c8/solve
