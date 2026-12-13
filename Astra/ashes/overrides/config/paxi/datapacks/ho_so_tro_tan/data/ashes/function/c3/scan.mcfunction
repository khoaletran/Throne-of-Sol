execute unless score #planet3 hs_wait matches 1 if loaded -47 197 -43 if loaded 47 197 -43 if loaded -47 197 44 if loaded 47 197 44 run function ashes:c3/build
execute unless score #planet3 hs_wait matches 1 if entity @s[y=173,dy=23] run tp @s 0.5 201 10.5 180 0
execute if score #planet3 hs_wait matches 1 if score @s hs_stage matches 3 if dimension unbound:mars positioned 0 198 0 if entity @s[distance=..85] run advancement grant @s only ashes:solar/c3/land
