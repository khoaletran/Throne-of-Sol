execute unless entity @a[distance=..36,scores={hs_stage=3}] run return 0
scoreboard players add @s hs_guard_clock 1
execute if score @s hs_guard_clock matches 198 run function ashes:elite/c3/warn
execute if score @s hs_guard_clock matches 226 run function ashes:elite/c3/warn
execute if score @s hs_guard_clock matches 240.. run function ashes:elite/c3/hit
