effect give @s resistance 12 4 true
 effect give @s fire_resistance 30 0 true
 scoreboard players set @s heat 0
 execute unless items entity @s container.* solrpg:planet_seal_jupiter[custom_data~{tr_seal:4}] unless items entity @s weapon.offhand solrpg:planet_seal_jupiter[custom_data~{tr_seal:4}] run give @s solrpg:planet_seal_jupiter[custom_data={tr_seal:4},custom_name='{"text":"Ấn Hành Tinh • Đỉnh Sét","italic":false,"color":"aqua"}',lore=['{"text":"Chuột phải đổi hướng làng / đền","italic":false}']]
 tellraw @s {"text":"Đỉnh Sét • Chạm Waystone ở làng để chuyển hướng đến đền. Chuột phải với Ấn để bỏ qua làng. Mất Ấn mở [K] → Tu Viện • NPC.","color":"gold"}
execute at @s run playsound minecraft:block.portal.travel ambient @s ~ ~ ~ 0.35 0.7
title @s title {"text":"Sao Mộc","color":"gold"}
tellraw @s {"text":"Pháo đài Lôi tích • Trái → phải → trái. Tìm bia III ở nhánh tây.","color":"gold"}
tellraw @s {"text":"Ender Guardian giữ ấn của Night Lich • Chủ nhân mắt bão. Mang cung và nhiều tên. Dịch chuyển ngang khi thấy sao chổi.","color":"gold"}
execute if score @s race matches 2 run tellraw @s {"text":"Tiếng vọng • Con chim nhỏ của tầng gió cũ... Ngươi vẫn nhớ đường bay qua mắt bão sao?","color":"aqua"}
