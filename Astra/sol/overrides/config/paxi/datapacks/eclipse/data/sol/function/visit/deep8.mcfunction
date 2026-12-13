execute if entity @s[gamemode=creative] if score #deep8 lift matches -1 run execute in sol:nhat run function sol:rise/godeep8
execute unless score #deep8 lift matches -1 run tellraw @s {"text":"Khu chưa dựng. Tới sân rồi chạm bệ trước.","color":"gold"}
