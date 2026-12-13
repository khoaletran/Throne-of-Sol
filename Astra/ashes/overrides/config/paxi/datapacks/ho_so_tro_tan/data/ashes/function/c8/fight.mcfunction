execute unless score @s hs_open matches 1 run tellraw @s {"text":"Chưa giải phong ấn tại hành tinh.","color":"yellow"}
execute if score @s hs_open matches 1 unless dimension minecraft:overworld run tellraw @s {"text":"Hãy qua cổng tới Trái Đất trước.","color":"yellow"}
execute if score @s hs_open matches 1 if dimension minecraft:overworld unless score #planet8 hs_wait matches 1 run tellraw @s {"text":"Đợi khu đổ bộ sẵn sàng.","color":"yellow"}
execute if score @s hs_open matches 1 if score #planet8 hs_wait matches 1 if dimension minecraft:overworld positioned 32768 291 0 if entity @s[distance=..7] run function ashes:c8/spawn
execute if score @s hs_open matches 1 if score #planet8 hs_wait matches 1 if dimension minecraft:overworld positioned 32768 291 0 unless entity @s[distance=..7] run tellraw @s {"text":"Hãy đứng sát đài giữa khu đánh boss.","color":"gray"}
