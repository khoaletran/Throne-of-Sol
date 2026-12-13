execute unless score @s hs_side7 matches 2.. run advancement revoke @s only ashes:side/s7_kill
execute if score @s hs_side7 matches 2 if dimension minecraft:the_nether run function ashes:side/s7/defeat
execute if score @s hs_side7 matches 2 unless dimension minecraft:the_nether run advancement revoke @s only ashes:side/s7_kill
