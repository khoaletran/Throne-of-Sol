execute unless score #planet4 hs_wait matches 1 if loaded -47 217 -43 if loaded 47 217 -43 if loaded -47 217 44 if loaded 47 217 44 run function ashes:c4/build
execute unless score #planet4 hs_wait matches 1 if entity @s[y=193,dy=23] run tp @s 0.5 221 10.5 180 0
execute if score #planet4 hs_wait matches 1 if score @s hs_stage matches 4 if dimension unbound:jupiter positioned 0 218 0 if entity @s[distance=..85] run advancement grant @s only ashes:solar/c4/land
