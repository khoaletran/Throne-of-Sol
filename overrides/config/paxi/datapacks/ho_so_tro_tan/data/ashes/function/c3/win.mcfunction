execute if score @s hs_stage matches 3 if score @s hs_open matches 1 if dimension unbound:mars positioned 0 198 0 if entity @s[distance=..72] run function ashes:c3/award
execute if score @s hs_stage matches 3 run advancement revoke @s only ashes:c3_kill
