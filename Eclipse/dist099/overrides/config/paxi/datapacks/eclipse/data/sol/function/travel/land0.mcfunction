effect give @s resistance 12 4 true
 effect give @s fire_resistance 30 0 true
 scoreboard players set @s heat 0
 execute unless items entity @s container.* carrot_on_a_stick[custom_data~{tr_seal:1}] unless items entity @s weapon.offhand carrot_on_a_stick[custom_data~{tr_seal:1}] run give @s carrot_on_a_stick[custom_data={tr_seal:1},custom_model_data=63819,custom_name='{"text":"Ấn Hành Tinh • Lò Chuông","italic":false,"color":"aqua"}',lore=['{"text":"Chuột phải đổi hướng làng / đền","italic":false}']]
 tellraw @s {"text":"Lò Chuông • Chạm Waystone ở làng để chuyển hướng đến đền. Chuột phải với Ấn để bỏ qua làng. Mất Ấn dùng /trigger tdmenu set 9.","color":"gold"}
execute at @s run playsound minecraft:block.portal.travel ambient @s ~ ~ ~ 0.35 0.7
title @s title {"text":"Sao Thủy","color":"gold"}
tellraw @s {"text":"Thành Nhật thực • Trái → phải → trái. Tìm bia III ở nhánh tây.","color":"gold"}
tellraw @s {"text":"Overseer giữ ấn của Harbinger • Vệ tinh cháy. Bám sát chân tháp để tránh tia quét. Mang theo cung khi vệ tinh lên cao.","color":"gold"}
execute if score @s race matches 3 run tellraw @s {"text":"Tiếng vọng • Bàn tay dính muội lò... Ngươi nhận ra vết nứt trên khuôn chuông này chứ?","color":"aqua"}
