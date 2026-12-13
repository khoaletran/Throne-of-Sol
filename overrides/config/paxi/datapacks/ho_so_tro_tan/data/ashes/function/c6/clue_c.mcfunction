advancement grant @s only ashes:solar/c6/c
scoreboard players set @s hs_c 1
tellraw @s {"text":"Đã khắc vào sổ • Nhật tụng đã sửa: Họ gọi tiếng thứ mười ba là tiếng vọng, mặc dù dấu mới còn in trên sáp.","color":"yellow"}
playsound minecraft:block.note_block.pling master @s ~ ~ ~ 0.7 1.2
execute if score @s hs_a matches 1 if score @s hs_b matches 1 if score @s hs_c matches 1 run function ashes:c6/solve
