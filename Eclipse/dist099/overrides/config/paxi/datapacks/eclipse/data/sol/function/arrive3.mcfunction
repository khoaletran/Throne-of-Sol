execute in sol:moc at @e[type=marker,tag=port3,limit=1] run tp @s ~ ~ ~0 180 0
scoreboard players set @s transit 0
execute at @s run playsound minecraft:block.portal.travel ambient @s ~ ~ ~ 0.35 0.7
title @s title {"text":"Sao Mộc","color":"gold"}
tellraw @s {"text":"Pháo đài Lôi tích • Trái → phải → trái. Tìm bia III ở nhánh tây.","color":"gold"}
tellraw @s {"text":"Ender Guardian giữ ấn của Night Lich • Chủ nhân mắt bão. Mang cung và nhiều tên. Dịch chuyển ngang khi thấy sao chổi.","color":"gold"}
