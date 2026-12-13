function ashes:keys/starter
execute if score @s hs_stage matches 1 run function ashes:field/c1/survey
execute if score @s hs_stage matches 2 run function ashes:field/c2/survey
execute if score @s hs_stage matches 3 run function ashes:field/c3/survey
execute if score @s hs_stage matches 4 run function ashes:field/c4/survey
execute if score @s hs_stage matches 5 run function ashes:field/c5/survey
execute if score @s hs_stage matches 6 run function ashes:field/c6/survey
execute if score @s hs_stage matches 7 run function ashes:field/c7/survey
execute if score @s hs_stage matches 8 run function ashes:field/c8/survey
execute if score @s hs_stage matches 9 run tellraw @s {"text":"Đã đủ tám hành tinh. Về Tu viện, chọn Cổng Hành Tinh để sang Quang Miện.","color":"gold"}
