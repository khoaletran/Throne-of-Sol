execute unless score @s hs_open matches 1 run tellraw @s {"text":"Chưa giải phong ấn tại hành tinh.","color":"yellow"}
execute if score @s hs_open matches 1 unless dimension unbound:venus run tellraw @s {"text":"Hãy qua cổng tới Sao Kim trước.","color":"yellow"}
execute if score @s hs_open matches 1 if dimension unbound:venus unless score #planet2 hs_wait matches 1 run tellraw @s {"text":"Đợi khu đổ bộ sẵn sàng.","color":"yellow"}
execute if score @s hs_open matches 1 if score #planet2 hs_wait matches 1 if dimension unbound:venus positioned 0 210 0 if entity @s[distance=..7] run function ashes:c2/spawn
execute if score @s hs_open matches 1 if score #planet2 hs_wait matches 1 if dimension unbound:venus positioned 0 210 0 unless entity @s[distance=..7] run tellraw @s {"text":"Hãy đứng sát đài giữa khu đánh boss.","color":"gray"}
