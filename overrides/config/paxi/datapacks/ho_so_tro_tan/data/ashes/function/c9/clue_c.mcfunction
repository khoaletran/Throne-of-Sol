scoreboard players set @s hs_c 1
tellraw @s {"text":"Đã ghi • Bia Tên: TIỀN và DÒNG CHỜ xác nhận cái giá của lời thề. Phá lệnh gia hạn để trả tên, giữ nguyên lời thề cổ.","color":"yellow"}
playsound minecraft:block.note_block.pling master @s ~ ~ ~ 0.7 1.2
execute if score @s hs_a matches 1 if score @s hs_b matches 1 if score @s hs_c matches 1 run function ashes:c9/solve
