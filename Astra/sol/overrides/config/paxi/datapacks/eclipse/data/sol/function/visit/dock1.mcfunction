execute if entity @s[gamemode=creative] if score #dock1 lift matches 1 run execute in sol:kim at @e[type=marker,tag=port1,limit=1] run tp @s ~ ~ ~0 180 0
execute unless score #dock1 lift matches 1 run tellraw @s {"text":"Khu chưa dựng. Tới sân rồi chạm bệ trước.","color":"gold"}
