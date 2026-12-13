execute if entity @s[gamemode=creative] if score #deep6 lift matches -1 run execute in sol:hai run function sol:rise/godeep6
execute unless score #deep6 lift matches -1 run tellraw @s {"text":"Khu chưa dựng. Tới sân rồi chạm bệ trước.","color":"gold"}
