execute if entity @s[gamemode=creative] if score #p3 td matches 1 in sol:moc run tp @s 0.5 88 -87.5 180 0
execute unless score #p3 td matches 1 run tellraw @s {"text":"Cần mở sân trước.","color":"gold"}
