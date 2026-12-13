execute unless score @s hs_side6 matches 2.. run advancement revoke @s only ashes:side/s6_kill
execute if score @s hs_side6 matches 2 if dimension minecraft:overworld run function ashes:side/s6/defeat
execute if score @s hs_side6 matches 2 unless dimension minecraft:overworld run advancement revoke @s only ashes:side/s6_kill
