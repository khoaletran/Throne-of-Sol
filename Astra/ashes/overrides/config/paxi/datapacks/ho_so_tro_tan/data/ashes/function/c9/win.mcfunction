execute if score @s hs_stage matches 9 if score @s hs_open matches 1 if dimension unbound:low_sun positioned 0 224 0 if entity @s[distance=..72] run function ashes:c9/award
execute if score @s hs_stage matches 9 run advancement revoke @s only ashes:c9_kill
