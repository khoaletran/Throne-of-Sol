execute if entity @s[gamemode=creative] if score #dock5 lift matches 1 run execute in sol:bang at @e[type=marker,tag=port5,limit=1] run tp @s ~ ~ ~0 180 0
execute unless score #dock5 lift matches 1 run tellraw @s {"text":"Khu chưa dựng. Tới sân rồi chạm bệ trước.","color":"gold"}
