effect give @s resistance 12 4 true
 effect give @s fire_resistance 30 0 true
 scoreboard players set @s heat 0
 execute unless items entity @s container.* solrpg:planet_seal_mars[custom_data~{tr_seal:3}] unless items entity @s weapon.offhand solrpg:planet_seal_mars[custom_data~{tr_seal:3}] run give @s solrpg:planet_seal_mars[custom_data={tr_seal:3},custom_name='{"text":"Ấn Hành Tinh • Cồn Đỏ","italic":false,"color":"aqua"}',lore=['{"text":"Chuột phải đổi hướng làng / đền","italic":false}']]
 tellraw @s {"text":"Cồn Đỏ • Chạm Waystone ở làng để chuyển hướng đến đền. Chuột phải với Ấn để bỏ qua làng. Mất Ấn mở [K] → Tu Viện • NPC.","color":"gold"}
execute at @s run playsound minecraft:block.portal.travel ambient @s ~ ~ ~ 0.35 0.7
title @s title {"text":"Sao Hỏa","color":"gold"}
tellraw @s {"text":"Hạm điện Sa phong • Trái → phải → trái. Tìm bia III ở nhánh tây.","color":"gold"}
tellraw @s {"text":"Varkos giữ ấn của Wroughtnaut • Thiết giáp sa mạc. Chờ cú bổ nặng ghim xuống đất rồi vòng ra sau đánh vào lưng.","color":"gold"}
