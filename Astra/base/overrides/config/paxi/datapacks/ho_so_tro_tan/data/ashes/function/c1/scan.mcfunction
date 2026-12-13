execute unless score #planet1 hs_wait matches 1 if loaded -47 209 -43 if loaded 47 209 -43 if loaded -47 209 44 if loaded 47 209 44 run function ashes:c1/build
execute unless score #planet1 hs_wait matches 1 if entity @s[y=185,dy=23] run tp @s 0.5 213 10.5 180 0
execute if score #planet1 hs_wait matches 1 if score @s hs_stage matches 1 if dimension unbound:mercury positioned 0 210 0 if entity @s[distance=..85] run advancement grant @s only ashes:solar/c1/land
