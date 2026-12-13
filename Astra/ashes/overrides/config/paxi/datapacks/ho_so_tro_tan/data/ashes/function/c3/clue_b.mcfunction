advancement grant @s only ashes:solar/c3/b
scoreboard players set @s hs_b 1
tellraw @s {"text":"Đã khắc vào sổ • Mục lục: Hồ sơ 31 ghi trước hồ sơ 78. Hồ sơ 44 ghi sau cả hai.","color":"yellow"}
playsound minecraft:block.note_block.pling master @s ~ ~ ~ 0.7 1.2
execute if score @s hs_a matches 1 if score @s hs_b matches 1 if score @s hs_c matches 1 run function ashes:c3/solve

execute if score @s hn_id matches 23 run scoreboard players set @s hn_id 0
