execute if score @s hs_stage matches 6 if score @s hs_open matches 1 if dimension unbound:uranus positioned 0 218 0 if entity @s[distance=..72] run function ashes:c6/award
execute if score @s hs_stage matches 6 run advancement revoke @s only ashes:c6_kill
