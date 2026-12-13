execute unless score @s hs_open matches 1 run tellraw @s {"text":"Chưa giải phong ấn tại hành tinh.","color":"yellow"}
execute if score @s hs_open matches 1 unless dimension unbound:uranus run tellraw @s {"text":"Hãy qua cổng tới Sao Thiên Vương trước.","color":"yellow"}
execute if score @s hs_open matches 1 if dimension unbound:uranus unless score #planet6 hs_wait matches 1 run tellraw @s {"text":"Đợi khu đổ bộ sẵn sàng.","color":"yellow"}
execute if score @s hs_open matches 1 if score #planet6 hs_wait matches 1 if dimension unbound:uranus positioned 0 218 0 if entity @s[distance=..7] run function ashes:c6/spawn
execute if score @s hs_open matches 1 if score #planet6 hs_wait matches 1 if dimension unbound:uranus positioned 0 218 0 unless entity @s[distance=..7] run tellraw @s {"text":"Hãy đứng sát đài giữa khu đánh boss.","color":"gray"}
