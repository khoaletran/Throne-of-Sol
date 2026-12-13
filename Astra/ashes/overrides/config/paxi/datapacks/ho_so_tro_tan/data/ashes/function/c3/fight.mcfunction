execute unless score @s hs_open matches 1 run tellraw @s {"text":"Chưa giải phong ấn tại hành tinh.","color":"yellow"}
execute if score @s hs_open matches 1 unless dimension unbound:mars run tellraw @s {"text":"Hãy qua cổng tới Sao Hỏa trước.","color":"yellow"}
execute if score @s hs_open matches 1 if dimension unbound:mars unless score #planet3 hs_wait matches 1 run tellraw @s {"text":"Đợi khu đổ bộ sẵn sàng.","color":"yellow"}
execute if score @s hs_open matches 1 if score #planet3 hs_wait matches 1 if dimension unbound:mars positioned 0 198 0 if entity @s[distance=..7] run function ashes:c3/spawn
execute if score @s hs_open matches 1 if score #planet3 hs_wait matches 1 if dimension unbound:mars positioned 0 198 0 unless entity @s[distance=..7] run tellraw @s {"text":"Hãy đứng sát đài giữa khu đánh boss.","color":"gray"}
