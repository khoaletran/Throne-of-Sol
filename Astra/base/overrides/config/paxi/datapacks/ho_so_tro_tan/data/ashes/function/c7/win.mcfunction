execute if score @s hs_stage matches 7 if score @s hs_open matches 1 if dimension unbound:neptune positioned 0 218 0 if entity @s[distance=..72] run function ashes:c7/award
execute if score @s hs_stage matches 7 run advancement revoke @s only ashes:c7_kill
