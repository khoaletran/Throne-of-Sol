scoreboard players set @s hs_b 1
tellraw @s {"text":"Đã ghi • Bia Ấn: ẤN và GIỌNG loại lời buộc tội kẻ bị đày. LỆNH chỉ đích danh người đã gia hạn lời thề.","color":"yellow"}
playsound minecraft:block.note_block.pling master @s ~ ~ ~ 0.7 1.2
execute if score @s hs_a matches 1 if score @s hs_b matches 1 if score @s hs_c matches 1 run function ashes:c9/solve
