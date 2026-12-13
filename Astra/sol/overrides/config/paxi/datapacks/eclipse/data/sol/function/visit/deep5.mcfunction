execute if entity @s[gamemode=creative] if score #deep5 lift matches -1 run execute in sol:bang run function sol:rise/godeep5
execute unless score #deep5 lift matches -1 run tellraw @s {"text":"Khu chưa dựng. Tới sân rồi chạm bệ trước.","color":"gold"}
