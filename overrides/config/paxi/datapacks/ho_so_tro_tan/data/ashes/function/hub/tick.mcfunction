execute if entity @s[y=-64,dy=157] run tp @s -1535.5 101 35.5 180 0
execute unless score #solar_ready hs_wait matches 1 if loaded -1571 100 -35 if loaded -1501 100 -35 if loaded -1571 100 40 if loaded -1501 100 40 run function ashes:hub/build
execute if score #solar_ready hs_wait matches 1 unless score #solar_stage hs_wait = @s hs_stage if loaded -1571 100 -35 if loaded -1501 100 -35 if loaded -1571 100 40 if loaded -1501 100 40 run function ashes:hub/restore_altar
