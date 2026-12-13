advancement grant @s only ashes:solar/c8/c
scoreboard players set @s hs_c 1
tellraw @s {"text":"Đã khắc vào sổ • Lời khai: Hòm sổ nợ được chuyển bởi đoàn A. Đoàn A không dùng Đèn.","color":"yellow"}
playsound minecraft:block.note_block.pling master @s ~ ~ ~ 0.7 1.2
execute if score @s hs_a matches 1 if score @s hs_b matches 1 if score @s hs_c matches 1 run function ashes:c8/solve
