advancement grant @s only ashes:solar/c7/c
scoreboard players set @s hs_c 1
tellraw @s {"text":"Đã khắc vào sổ • Có ba cuống đang chờ: số 48 đề tên bạn; số 50 mang tên người giữ cầu; số 46 bị gạch.","color":"yellow"}
playsound minecraft:block.note_block.pling master @s ~ ~ ~ 0.7 1.2
execute if score @s hs_a matches 1 if score @s hs_b matches 1 if score @s hs_c matches 1 run function ashes:c7/solve
