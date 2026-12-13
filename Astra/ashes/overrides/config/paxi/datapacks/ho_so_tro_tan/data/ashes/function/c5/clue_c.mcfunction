advancement grant @s only ashes:solar/c5/c
scoreboard players set @s hs_c 1
tellraw @s {"text":"Đã khắc vào sổ • Bản lưu của người giữ ấn ghi: Kẻ bị đày tự xưng tên. Nhưng bản này bị thiếu nhịp cuối.","color":"yellow"}
playsound minecraft:block.note_block.pling master @s ~ ~ ~ 0.7 1.2
execute if score @s hs_a matches 1 if score @s hs_b matches 1 if score @s hs_c matches 1 run function ashes:c5/solve
