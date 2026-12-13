execute if score @s hs_stage matches 4 if score @s hs_open matches 1 if dimension unbound:jupiter positioned 0 218 0 if entity @s[distance=..72] run function ashes:c4/award
execute if score @s hs_stage matches 4 run advancement revoke @s only ashes:c4_kill
