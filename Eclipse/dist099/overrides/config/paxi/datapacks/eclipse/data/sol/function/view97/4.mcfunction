execute if entity @s[gamemode=creative] if score #p4 td matches 1 in sol:tho run tp @s 0.5 164 -87.5 180 0
execute unless score #p4 td matches 1 run tellraw @s {"text":"Cần mở sân trước.","color":"gold"}
