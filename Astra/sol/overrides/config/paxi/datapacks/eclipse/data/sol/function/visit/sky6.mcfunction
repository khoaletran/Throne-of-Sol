execute if entity @s[gamemode=creative] if score #sky6 lift matches -1 run execute in sol:hai run function sol:rise/gosky6
execute unless score #sky6 lift matches -1 run tellraw @s {"text":"Khu chưa dựng. Tới sân rồi chạm bệ trước.","color":"gold"}
