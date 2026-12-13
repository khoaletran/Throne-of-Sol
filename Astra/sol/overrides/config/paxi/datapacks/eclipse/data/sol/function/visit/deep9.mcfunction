execute if entity @s[gamemode=creative] if score #deep9 lift matches -1 run execute in minecraft:overworld run function sol:rise/godeep9
execute unless score #deep9 lift matches -1 run tellraw @s {"text":"Khu chưa dựng. Tới sân rồi chạm bệ trước.","color":"gold"}
