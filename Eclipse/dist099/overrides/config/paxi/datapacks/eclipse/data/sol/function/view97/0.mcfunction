execute if entity @s[gamemode=creative] if score #p0 td matches 1 in sol:thuy run tp @s 0.5 82 -87.5 180 0
execute unless score #p0 td matches 1 run tellraw @s {"text":"Cần mở sân trước.","color":"gold"}
