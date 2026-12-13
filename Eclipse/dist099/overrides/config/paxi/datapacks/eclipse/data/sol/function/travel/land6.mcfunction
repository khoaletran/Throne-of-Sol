effect give @s resistance 12 4 true
 effect give @s fire_resistance 30 0 true
 scoreboard players set @s heat 0
 execute unless items entity @s container.* carrot_on_a_stick[custom_data~{tr_seal:7}] unless items entity @s weapon.offhand carrot_on_a_stick[custom_data~{tr_seal:7}] run give @s carrot_on_a_stick[custom_data={tr_seal:7},custom_model_data=63819,custom_name='{"text":"Ấn Hành Tinh • Bến Triều","italic":false,"color":"aqua"}',lore=['{"text":"Chuột phải đổi hướng làng / đền","italic":false}']]
 tellraw @s {"text":"Bến Triều • Chạm Waystone ở làng để chuyển hướng đến đền. Chuột phải với Ấn để bỏ qua làng. Mất Ấn dùng /trigger tdmenu set 9.","color":"gold"}
execute at @s run playsound minecraft:block.portal.travel ambient @s ~ ~ ~ 0.35 0.7
title @s title {"text":"Sao Hải Vương","color":"gold"}
tellraw @s {"text":"Điện Triều thẳm • Trái → phải → trái. Tìm bia III ở nhánh tây.","color":"gold"}
tellraw @s {"text":"Leviathan giữ ấn của Scylla • Nữ chúa vực sâu. Di chuyển chéo qua sóng. Chừa khoảng trống phía sau khi sét đánh.","color":"gold"}
execute if score @s race matches 6 run tellraw @s {"text":"Tiếng vọng • Con của vực sâu... Ngươi nghe thấy không? Bảy tiếng chuông đã chìm, đừng để tiếng thứ tám theo cùng.","color":"aqua"}
