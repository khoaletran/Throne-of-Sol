execute unless entity @a[distance=..36,scores={hs_stage=1}] run return 0
scoreboard players add @s hs_guard_clock 1
execute if score @s hs_guard_clock matches 218 run function ashes:elite/c1/warn
execute if score @s hs_guard_clock matches 246 run function ashes:elite/c1/warn
execute if score @s hs_guard_clock matches 260.. run function ashes:elite/c1/hit
