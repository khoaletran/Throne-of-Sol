execute if entity @s[gamemode=creative] if score #sky7 lift matches -1 run execute in minecraft:overworld run function sol:rise/gosky7
execute unless score #sky7 lift matches -1 run tellraw @s {"text":"Khu chưa dựng. Tới sân rồi chạm bệ trước.","color":"gold"}
