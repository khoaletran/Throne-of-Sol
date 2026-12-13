execute unless entity @a[distance=..36,scores={hs_stage=6}] run return 0
scoreboard players add @s hs_guard_clock 1
execute if score @s hs_guard_clock matches 168 run function ashes:elite/c6/warn
execute if score @s hs_guard_clock matches 196 run function ashes:elite/c6/warn
execute if score @s hs_guard_clock matches 210.. run function ashes:elite/c6/hit
