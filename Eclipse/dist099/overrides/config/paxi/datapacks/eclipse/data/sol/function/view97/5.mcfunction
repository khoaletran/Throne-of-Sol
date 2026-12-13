execute if entity @s[gamemode=creative] if score #p5 td matches 1 in sol:bang run tp @s 0.5 94 -87.5 180 0
execute unless score #p5 td matches 1 run tellraw @s {"text":"Cần mở sân trước.","color":"gold"}
