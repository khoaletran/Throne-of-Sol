execute unless score #planet2 hs_wait matches 1 if loaded -47 209 -43 if loaded 47 209 -43 if loaded -47 209 44 if loaded 47 209 44 run function ashes:c2/build
execute unless score #planet2 hs_wait matches 1 if entity @s[y=185,dy=23] run tp @s 0.5 213 10.5 180 0
execute if score #planet2 hs_wait matches 1 if score @s hs_stage matches 2 if dimension unbound:venus positioned 0 210 0 if entity @s[distance=..85] run advancement grant @s only ashes:solar/c2/land
