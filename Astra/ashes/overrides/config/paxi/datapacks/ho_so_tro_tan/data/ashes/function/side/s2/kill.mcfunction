execute unless score @s hs_side2 matches 2.. run advancement revoke @s only ashes:side/s2_kill
execute if score @s hs_side2 matches 2 if dimension minecraft:overworld run function ashes:side/s2/defeat
execute if score @s hs_side2 matches 2 unless dimension minecraft:overworld run advancement revoke @s only ashes:side/s2_kill
