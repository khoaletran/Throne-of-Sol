execute if entity @s[gamemode=creative] if score #deep3 lift matches -1 run execute in sol:moc run function sol:rise/godeep3
execute unless score #deep3 lift matches -1 run tellraw @s {"text":"Khu chưa dựng. Tới sân rồi chạm bệ trước.","color":"gold"}
