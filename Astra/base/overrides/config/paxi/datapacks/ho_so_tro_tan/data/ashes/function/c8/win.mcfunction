execute if score @s hs_stage matches 8 if score @s hs_open matches 1 if dimension minecraft:overworld positioned 32768 291 0 if entity @s[distance=..72] run function ashes:c8/award
execute if score @s hs_stage matches 8 run advancement revoke @s only ashes:c8_kill
