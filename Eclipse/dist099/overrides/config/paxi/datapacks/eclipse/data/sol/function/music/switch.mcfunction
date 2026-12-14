stopsound @s music
scoreboard players operation @s solbgm = #want solbgm
execute if score @s solbgm matches 0 run scoreboard players set @s solbgm_t 90
execute if score @s solbgm matches 1..5 run function sol:music/play_boss
