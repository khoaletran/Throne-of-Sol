execute unless score @s hs_key matches 1 run return run tellraw @s {"text":"Chưa có chìa từ boss Overworld.","color":"yellow"}
execute unless dimension unbound:mercury run return run tellraw @s {"text":"Phải giải mã ở Sao Thủy.","color":"yellow"}
execute if score @s hs_a matches 0 run tellraw @s {"text":"Chưa ghi hết 3 trạm chứng cứ.","color":"gray"}
execute if score @s hs_a matches 1 if score @s hs_b matches 1 if score @s hs_c matches 1 run function ashes:c1/options
execute if score @s hs_a matches 1 if score @s hs_b matches 0 run tellraw @s {"text":"Còn trạm chứng cứ chưa ghi.","color":"gray"}
execute if score @s hs_a matches 1 if score @s hs_b matches 1 if score @s hs_c matches 0 run tellraw @s {"text":"Còn trạm chứng cứ chưa ghi.","color":"gray"}
