stopsound @s music
execute if score #gust bell matches 1..3 run playsound sol:music.vocal music @s ~ ~ ~ 0.7 1.0 0.7
execute if score #gust bell matches 4..15 if dimension sol:tuvien run playsound sol:music.ambient.abbey music @s ~ ~ ~ 0.65 1.0 0.65
execute if score #gust bell matches 4..15 if dimension sol:thuy run playsound sol:music.ambient.inner music @s ~ ~ ~ 0.65 1.0 0.65
execute if score #gust bell matches 4..15 if dimension sol:kim run playsound sol:music.ambient.inner music @s ~ ~ ~ 0.65 1.0 0.65
execute if score #gust bell matches 4..15 if dimension sol:hoa run playsound sol:music.ambient.inner music @s ~ ~ ~ 0.65 1.0 0.65
execute if score #gust bell matches 4..15 if dimension sol:moc run playsound sol:music.ambient.outer music @s ~ ~ ~ 0.65 1.0 0.65
execute if score #gust bell matches 4..15 if dimension sol:tho run playsound sol:music.ambient.outer music @s ~ ~ ~ 0.65 1.0 0.65
execute if score #gust bell matches 4..15 if dimension sol:bang run playsound sol:music.ambient.outer music @s ~ ~ ~ 0.65 1.0 0.65
execute if score #gust bell matches 4..15 if dimension sol:hai run playsound sol:music.ambient.outer music @s ~ ~ ~ 0.65 1.0 0.65
execute if score #gust bell matches 4..15 if dimension minecraft:overworld run playsound sol:music.ambient.earth music @s ~ ~ ~ 0.65 1.0 0.65
execute if score #gust bell matches 4..15 if dimension sol:nhat run playsound sol:music.ambient.sun music @s ~ ~ ~ 0.7 1.0 0.7
scoreboard players set @s solbgm_t 210
scoreboard players operation #mjit solbgm = #gust bell
scoreboard players set #m6 solbgm 6
scoreboard players operation #mjit solbgm *= #m6 solbgm
scoreboard players operation @s solbgm_t += #mjit solbgm
