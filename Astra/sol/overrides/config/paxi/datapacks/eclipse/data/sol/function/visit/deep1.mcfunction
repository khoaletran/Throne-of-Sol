execute if entity @s[gamemode=creative] if score #deep1 lift matches -1 run execute in sol:kim run function sol:rise/godeep1
execute unless score #deep1 lift matches -1 run tellraw @s {"text":"Khu chưa dựng. Tới sân rồi chạm bệ trước.","color":"gold"}
