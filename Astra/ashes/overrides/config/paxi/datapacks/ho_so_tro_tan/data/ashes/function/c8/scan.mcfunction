execute unless score #planet8 hs_wait matches 1 if loaded 32721 290 -43 if loaded 32815 290 -43 if loaded 32721 290 44 if loaded 32815 290 44 run function ashes:c8/build
execute unless score #planet8 hs_wait matches 1 if entity @s[y=266,dy=23] run tp @s 32768.5 294 10.5 180 0
execute if score #planet8 hs_wait matches 1 if score @s hs_stage matches 8 if dimension minecraft:overworld positioned 32768 291 0 if entity @s[distance=..85] run advancement grant @s only ashes:solar/c8/land
