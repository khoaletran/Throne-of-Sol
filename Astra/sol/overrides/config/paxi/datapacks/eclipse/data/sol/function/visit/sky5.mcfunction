execute if entity @s[gamemode=creative] if score #sky5 lift matches -1 run execute in sol:bang run function sol:rise/gosky5
execute unless score #sky5 lift matches -1 run tellraw @s {"text":"Khu chưa dựng. Tới sân rồi chạm bệ trước.","color":"gold"}
