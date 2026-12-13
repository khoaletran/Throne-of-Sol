execute unless entity @a[distance=..36,scores={hs_stage=7}] run return 0
scoreboard players add @s hs_guard_clock 1
execute if score @s hs_guard_clock matches 158 run function ashes:elite/c7/warn
execute if score @s hs_guard_clock matches 186 run function ashes:elite/c7/warn
execute if score @s hs_guard_clock matches 200.. run function ashes:elite/c7/hit
