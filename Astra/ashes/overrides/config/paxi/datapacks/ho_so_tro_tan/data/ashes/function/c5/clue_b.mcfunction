advancement grant @s only ashes:solar/c5/b
scoreboard players set @s hs_b 1
tellraw @s {"text":"Đã khắc vào sổ • Bản khắc của tu sĩ: Bản sao đọc đủ hai nhịp rồi nói tên của người khác.","color":"yellow"}
playsound minecraft:block.note_block.pling master @s ~ ~ ~ 0.7 1.2
execute if score @s hs_a matches 1 if score @s hs_b matches 1 if score @s hs_c matches 1 run function ashes:c5/solve

execute if score @s hn_id matches 25 run scoreboard players set @s hn_id 0
