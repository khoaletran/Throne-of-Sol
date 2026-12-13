execute if entity @s[gamemode=creative] if score #sky2 lift matches -1 run execute in sol:hoa run function sol:rise/gosky2
execute unless score #sky2 lift matches -1 run tellraw @s {"text":"Khu chưa dựng. Tới sân rồi chạm bệ trước.","color":"gold"}
