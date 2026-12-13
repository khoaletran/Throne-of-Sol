execute if entity @s[gamemode=creative] if score #sky0 lift matches -1 run execute in sol:thuy run function sol:rise/gosky0
execute unless score #sky0 lift matches -1 run tellraw @s {"text":"Khu chưa dựng. Tới sân rồi chạm bệ trước.","color":"gold"}
