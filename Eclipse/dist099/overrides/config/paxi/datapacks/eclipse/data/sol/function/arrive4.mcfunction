execute in sol:tho at @e[type=marker,tag=port4,limit=1] run tp @s ~ ~ ~0 180 0
scoreboard players set @s transit 0
execute at @s run playsound minecraft:block.portal.travel ambient @s ~ ~ ~ 0.35 0.7
title @s title {"text":"Sao Thổ","color":"gold"}
tellraw @s {"text":"Vương điện Vành đai • Trái → phải → trái. Tìm bia III ở nhánh tây.","color":"gold"}
tellraw @s {"text":"Ancient Remnant giữ ấn của Obsidilith • Trụ vành đai. Khi lõi khép lại, phá các trụ phụ trước. Để ý mặt sàn phát sáng.","color":"gold"}
