execute if entity @s[gamemode=creative] if score #deep2 lift matches -1 run execute in sol:hoa run function sol:rise/godeep2
execute unless score #deep2 lift matches -1 run tellraw @s {"text":"Khu chưa dựng. Tới sân rồi chạm bệ trước.","color":"gold"}
