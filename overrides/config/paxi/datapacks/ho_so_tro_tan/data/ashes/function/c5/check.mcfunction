execute unless score @s hs_key matches 5 run return run tellraw @s {"text":"Chưa có chìa từ boss Overworld.","color":"yellow"}
execute unless dimension unbound:saturn run return run tellraw @s {"text":"Phải giải mã ở Sao Thổ.","color":"yellow"}
execute unless score @s hs_kit matches 5 run tellraw @s {"text":"Chưa chuẩn bị Lông vũ. Mang nó theo rồi mở lộ trình.","color":"yellow"}
execute unless score @s hs_kit matches 5 run return 0
execute if score @s hs_a matches 1 if score @s hs_b matches 1 if score @s hs_c matches 1 if score @s ho_giai matches 1 run function ashes:c5/unlock
execute if score @s hs_a matches 1 if score @s hs_b matches 1 if score @s hs_c matches 1 unless score @s ho_giai matches 1 run tellraw @s {"text":"Giả thuyết không khớp cả ba chứng cứ. Mở hồ sơ để đối chiếu và chọn lại.","color":"red"}
