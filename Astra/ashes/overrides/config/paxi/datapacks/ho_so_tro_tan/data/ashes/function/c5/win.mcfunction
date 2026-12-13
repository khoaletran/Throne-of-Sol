execute if score @s hs_stage matches 5 if score @s hs_open matches 1 if dimension unbound:saturn positioned 0 218 0 if entity @s[distance=..72] run function ashes:c5/award
execute if score @s hs_stage matches 5 run advancement revoke @s only ashes:c5_kill
