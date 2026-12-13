advancement grant @s only ashes:solar/c3/c
scoreboard players set @s hs_c 1
tellraw @s {"text":"Đã khắc vào sổ • Soi đèn: 31 viết mực đen, không thêm tên. 78 viết mực tím. 44 có tên chèn đè lên dấu.","color":"yellow"}
playsound minecraft:block.note_block.pling master @s ~ ~ ~ 0.7 1.2
execute if score @s hs_a matches 1 if score @s hs_b matches 1 if score @s hs_c matches 1 run function ashes:c3/solve
