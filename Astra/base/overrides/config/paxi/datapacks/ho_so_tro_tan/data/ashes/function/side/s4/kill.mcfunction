execute unless score @s hs_side4 matches 2.. run advancement revoke @s only ashes:side/s4_kill
execute if score @s hs_side4 matches 2 if dimension twilightforest:twilight_forest run function ashes:side/s4/defeat
execute if score @s hs_side4 matches 2 unless dimension twilightforest:twilight_forest run advancement revoke @s only ashes:side/s4_kill
