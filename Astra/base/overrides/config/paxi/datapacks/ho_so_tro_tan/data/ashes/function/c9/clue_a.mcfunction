scoreboard players set @s hs_a 1
tellraw @s {"text":"Đã ghi • Bia Thời: GIỜ, TUYẾN và VANG đứng cùng một hàng. Có chu kỳ gia hạn cố ý, không phải một tiếng vọng.","color":"yellow"}
playsound minecraft:block.note_block.pling master @s ~ ~ ~ 0.7 1.2
execute if score @s hs_a matches 1 if score @s hs_b matches 1 if score @s hs_c matches 1 run function ashes:c9/solve
