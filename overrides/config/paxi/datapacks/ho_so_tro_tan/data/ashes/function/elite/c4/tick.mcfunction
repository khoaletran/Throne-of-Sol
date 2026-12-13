execute unless entity @a[distance=..36,scores={hs_stage=4}] run return 0
scoreboard players add @s hs_guard_clock 1
execute if score @s hs_guard_clock matches 188 run function ashes:elite/c4/warn
execute if score @s hs_guard_clock matches 216 run function ashes:elite/c4/warn
execute if score @s hs_guard_clock matches 230.. run function ashes:elite/c4/hit
