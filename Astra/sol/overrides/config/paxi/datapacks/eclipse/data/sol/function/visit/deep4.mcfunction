execute if entity @s[gamemode=creative] if score #deep4 lift matches -1 run execute in sol:tho run function sol:rise/godeep4
execute unless score #deep4 lift matches -1 run tellraw @s {"text":"Khu chưa dựng. Tới sân rồi chạm bệ trước.","color":"gold"}
