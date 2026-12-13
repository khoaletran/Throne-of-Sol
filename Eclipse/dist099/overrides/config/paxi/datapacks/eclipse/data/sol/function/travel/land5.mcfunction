effect give @s resistance 12 4 true
 effect give @s fire_resistance 30 0 true
 scoreboard players set @s heat 0
 execute unless items entity @s container.* carrot_on_a_stick[custom_data~{tr_seal:6}] unless items entity @s weapon.offhand carrot_on_a_stick[custom_data~{tr_seal:6}] run give @s carrot_on_a_stick[custom_data={tr_seal:6},custom_model_data=63819,custom_name='{"text":"Ấn Hành Tinh • Trạm Sương","italic":false,"color":"aqua"}',lore=['{"text":"Chuột phải đổi hướng làng / đền","italic":false}']]
 tellraw @s {"text":"Trạm Sương • Chạm Waystone ở làng để chuyển hướng đến đền. Chuột phải với Ấn để bỏ qua làng. Mất Ấn dùng /trigger tdmenu set 9.","color":"gold"}
execute at @s run playsound minecraft:block.portal.travel ambient @s ~ ~ ~ 0.35 0.7
title @s title {"text":"Sao Thiên Vương","color":"gold"}
tellraw @s {"text":"Cung Tuyết tâm • Trái → phải → trái. Tìm bia III ở nhánh tây.","color":"gold"}
tellraw @s {"text":"Maledictus giữ ấn của Frostmaw • Hàm băng. Tránh đứng thẳng trước luồng băng. Dùng cột đá cắt đường ngắm của xạ thủ.","color":"gold"}
execute if score @s race matches 4 run tellraw @s {"text":"Tiếng vọng • Kẻ mang hơi lạnh quê nhà mà lại đi gom củi cho Mặt Trời... Thật nực cười.","color":"aqua"}
