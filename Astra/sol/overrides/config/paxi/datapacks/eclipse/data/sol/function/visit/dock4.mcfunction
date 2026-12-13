execute if entity @s[gamemode=creative] if score #dock4 lift matches 1 run execute in sol:tho at @e[type=marker,tag=port4,limit=1] run tp @s ~ ~ ~0 180 0
execute unless score #dock4 lift matches 1 run tellraw @s {"text":"Khu chưa dựng. Tới sân rồi chạm bệ trước.","color":"gold"}
