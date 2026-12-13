execute if entity @s[gamemode=creative] if score #p2 td matches 1 in sol:hoa run tp @s 0.5 173 -87.5 180 0
execute unless score #p2 td matches 1 run tellraw @s {"text":"Cần mở sân trước.","color":"gold"}
