execute if score @s hs_stage matches 1 if score @s hs_open matches 1 if dimension unbound:mercury positioned 0 210 0 if entity @s[distance=..72] run function ashes:c1/award
execute if score @s hs_stage matches 1 run advancement revoke @s only ashes:c1_kill
