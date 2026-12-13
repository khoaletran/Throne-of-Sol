execute unless score @s hs_side1 matches 2.. run advancement revoke @s only ashes:side/s1_kill
execute if score @s hs_side1 matches 2 if dimension minecraft:overworld run function ashes:side/s1/defeat
execute if score @s hs_side1 matches 2 unless dimension minecraft:overworld run advancement revoke @s only ashes:side/s1_kill
