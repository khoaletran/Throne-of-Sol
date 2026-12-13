execute in sol:kim at @e[type=marker,tag=port1,limit=1] run tp @s ~ ~ ~0 180 0
scoreboard players set @s transit 0
execute at @s run playsound minecraft:block.portal.travel ambient @s ~ ~ ~ 0.35 0.7
title @s title {"text":"Sao Kim","color":"gold"}
tellraw @s {"text":"Địa cung Hổ phách • Trái → phải → trái. Tìm bia III ở nhánh tây.","color":"gold"}
tellraw @s {"text":"Netherite Monstrosity giữ ấn của Nether Gauntlet • Quả đấm địa nhiệt. Giữ lối ra phía nam trống. Khi cánh tay lao tới, né sang một bên.","color":"gold"}
