execute in sol:bang at @e[type=marker,tag=port5,limit=1] run tp @s ~ ~ ~0 180 0
scoreboard players set @s transit 0
execute at @s run playsound minecraft:block.portal.travel ambient @s ~ ~ ~ 0.35 0.7
title @s title {"text":"Sao Thiên Vương","color":"gold"}
tellraw @s {"text":"Cung Tuyết tâm • Trái → phải → trái. Tìm bia III ở nhánh tây.","color":"gold"}
tellraw @s {"text":"Maledictus giữ ấn của Frostmaw • Hàm băng. Tránh đứng thẳng trước luồng băng. Dùng cột đá cắt đường ngắm của xạ thủ.","color":"gold"}
