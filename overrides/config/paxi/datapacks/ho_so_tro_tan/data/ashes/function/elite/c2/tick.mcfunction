execute unless entity @a[distance=..36,scores={hs_stage=2}] run return 0
scoreboard players add @s hs_guard_clock 1
execute if score @s hs_guard_clock matches 208 run function ashes:elite/c2/warn
execute if score @s hs_guard_clock matches 236 run function ashes:elite/c2/warn
execute if score @s hs_guard_clock matches 250.. run function ashes:elite/c2/hit
