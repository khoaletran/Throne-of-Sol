execute unless score @s hs_open matches 1 run tellraw @s {"text":"Chưa giải phong ấn tại hành tinh.","color":"yellow"}
execute if score @s hs_open matches 1 unless dimension unbound:neptune run tellraw @s {"text":"Hãy qua cổng tới Sao Hải Vương trước.","color":"yellow"}
execute if score @s hs_open matches 1 if dimension unbound:neptune unless score #planet7 hs_wait matches 1 run tellraw @s {"text":"Đợi khu đổ bộ sẵn sàng.","color":"yellow"}
execute if score @s hs_open matches 1 if score #planet7 hs_wait matches 1 if dimension unbound:neptune positioned 0 218 0 if entity @s[distance=..7] run function ashes:c7/spawn
execute if score @s hs_open matches 1 if score #planet7 hs_wait matches 1 if dimension unbound:neptune positioned 0 218 0 unless entity @s[distance=..7] run tellraw @s {"text":"Hãy đứng sát đài giữa khu đánh boss.","color":"gray"}
