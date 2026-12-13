execute if score @s hs_stage matches 2 if score @s hs_open matches 1 if dimension unbound:venus positioned 0 210 0 if entity @s[distance=..72] run function ashes:c2/award
execute if score @s hs_stage matches 2 run advancement revoke @s only ashes:c2_kill
