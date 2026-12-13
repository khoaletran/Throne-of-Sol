execute if entity @s[gamemode=creative] if score #p7 td matches 1 in minecraft:overworld run tp @s 1600.5 90 -87.5 180 0
execute unless score #p7 td matches 1 run tellraw @s {"text":"Cần mở sân trước.","color":"gold"}
