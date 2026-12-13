execute if entity @s[gamemode=creative] if score #dock9 lift matches 1 run execute in minecraft:overworld at @e[type=marker,tag=hub,limit=1] run tp @s ~ ~ ~7 180 0
execute unless score #dock9 lift matches 1 run tellraw @s {"text":"Khu chưa dựng. Tới sân rồi chạm bệ trước.","color":"gold"}
