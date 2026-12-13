execute if entity @s[gamemode=creative] if score #sky3 lift matches -1 run execute in sol:moc run function sol:rise/gosky3
execute unless score #sky3 lift matches -1 run tellraw @s {"text":"Khu chưa dựng. Tới sân rồi chạm bệ trước.","color":"gold"}
