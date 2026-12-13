execute unless entity @a[distance=..36,scores={hs_stage=8}] run return 0
scoreboard players add @s hs_guard_clock 1
execute if score @s hs_guard_clock matches 148 run function ashes:elite/c8/warn
execute if score @s hs_guard_clock matches 176 run function ashes:elite/c8/warn
execute if score @s hs_guard_clock matches 190.. run function ashes:elite/c8/hit
