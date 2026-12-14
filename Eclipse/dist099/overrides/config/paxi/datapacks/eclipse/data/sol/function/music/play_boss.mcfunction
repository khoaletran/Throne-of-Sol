stopsound @s music
execute if score @s solbgm matches 1 run playsound sol:music.boss.seal music @s ~ ~ ~ 0.85 1.0 0.85
execute if score @s solbgm matches 2 run playsound sol:music.boss.keeper_p1 music @s ~ ~ ~ 0.85 1.0 0.85
execute if score @s solbgm matches 3 run playsound sol:music.boss.keeper_p2 music @s ~ ~ ~ 0.9 1.0 0.9
execute if score @s solbgm matches 4 run playsound sol:music.boss.sun_p1 music @s ~ ~ ~ 0.9 1.0 0.9
execute if score @s solbgm matches 5 run playsound sol:music.boss.sun_p2 music @s ~ ~ ~ 0.95 1.0 0.95
scoreboard players set @s solbgm_t 150
