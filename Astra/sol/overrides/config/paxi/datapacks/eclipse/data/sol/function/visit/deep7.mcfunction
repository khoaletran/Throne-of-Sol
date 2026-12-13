execute if entity @s[gamemode=creative] if score #deep7 lift matches -1 run execute in minecraft:overworld run function sol:rise/godeep7
execute unless score #deep7 lift matches -1 run tellraw @s {"text":"Khu chưa dựng. Tới sân rồi chạm bệ trước.","color":"gold"}
