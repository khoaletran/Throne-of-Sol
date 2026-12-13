execute unless score @s hs_key matches 8 run return run tellraw @s {"text":"Chưa có chìa từ boss Overworld.","color":"yellow"}
execute unless dimension minecraft:overworld run return run tellraw @s {"text":"Phải giải mã ở Trái Đất.","color":"yellow"}
execute unless entity @s[tag=hs_in_site] run return run tellraw @s {"text":"Phải đi cổng tới Vành Rừng Vĩnh Triều.","color":"yellow"}
execute positioned 32768 291 0 unless entity @s[distance=..85] run return run tellraw @s {"text":"Hãy giải mã bên trong Vành Rừng Vĩnh Triều.","color":"yellow"}
execute unless score @s hs_kit matches 8 run tellraw @s {"text":"Chưa chuẩn bị Cuốc sắt. Mang nó theo rồi mở lộ trình.","color":"yellow"}
execute unless score @s hs_kit matches 8 run return 0
execute if score @s hs_a matches 1 if score @s hs_b matches 1 if score @s hs_c matches 1 if score @s ho_giai matches 1 run function ashes:c8/unlock
execute if score @s hs_a matches 1 if score @s hs_b matches 1 if score @s hs_c matches 1 unless score @s ho_giai matches 1 run tellraw @s {"text":"Giả thuyết không khớp cả ba chứng cứ. Mở hồ sơ để đối chiếu và chọn lại.","color":"red"}
