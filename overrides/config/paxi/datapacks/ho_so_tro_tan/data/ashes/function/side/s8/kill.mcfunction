execute unless score @s hs_side8 matches 2.. run advancement revoke @s only ashes:side/s8_kill
execute if score @s hs_side8 matches 2 if dimension minecraft:the_end run function ashes:side/s8/defeat
execute if score @s hs_side8 matches 2 unless dimension minecraft:the_end run advancement revoke @s only ashes:side/s8_kill
