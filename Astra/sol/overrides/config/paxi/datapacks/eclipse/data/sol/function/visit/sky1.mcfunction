execute if entity @s[gamemode=creative] if score #sky1 lift matches -1 run execute in sol:kim run function sol:rise/gosky1
execute unless score #sky1 lift matches -1 run tellraw @s {"text":"Khu chưa dựng. Tới sân rồi chạm bệ trước.","color":"gold"}
