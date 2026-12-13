effect give @s resistance 12 4 true
 effect give @s fire_resistance 30 0 true
 scoreboard players set @s heat 0
 execute unless items entity @s container.* carrot_on_a_stick[custom_data~{tr_seal:5}] unless items entity @s weapon.offhand carrot_on_a_stick[custom_data~{tr_seal:5}] run give @s carrot_on_a_stick[custom_data={tr_seal:5},custom_model_data=63819,custom_name='{"text":"Ấn Hành Tinh • Vành Cát","italic":false,"color":"aqua"}',lore=['{"text":"Chuột phải đổi hướng làng / đền","italic":false}']]
 tellraw @s {"text":"Vành Cát • Chạm Waystone ở làng để chuyển hướng đến đền. Chuột phải với Ấn để bỏ qua làng. Mất Ấn dùng /trigger tdmenu set 9.","color":"gold"}
execute at @s run playsound minecraft:block.portal.travel ambient @s ~ ~ ~ 0.35 0.7
title @s title {"text":"Sao Thổ","color":"gold"}
tellraw @s {"text":"Vương điện Vành đai • Trái → phải → trái. Tìm bia III ở nhánh tây.","color":"gold"}
tellraw @s {"text":"Ancient Remnant giữ ấn của Obsidilith • Trụ vành đai. Khi lõi khép lại, phá các trụ phụ trước. Để ý mặt sàn phát sáng.","color":"gold"}
execute if score @s race matches 5 run tellraw @s {"text":"Tiếng vọng • Lớp đá trên vai ngươi nặng bằng bụi của cả vành đai. Sao ngươi chịu cõng thêm lời nói dối của hắn?","color":"aqua"}
