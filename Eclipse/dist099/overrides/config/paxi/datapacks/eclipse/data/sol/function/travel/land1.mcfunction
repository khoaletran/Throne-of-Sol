effect give @s resistance 12 4 true
 effect give @s fire_resistance 30 0 true
 scoreboard players set @s heat 0
 execute unless items entity @s container.* carrot_on_a_stick[custom_data~{tr_seal:2}] unless items entity @s weapon.offhand carrot_on_a_stick[custom_data~{tr_seal:2}] run give @s carrot_on_a_stick[custom_data={tr_seal:2},custom_model_data=63819,custom_name='{"text":"Ấn Hành Tinh • Bến Hổ Phách","italic":false,"color":"aqua"}',lore=['{"text":"Chuột phải đổi hướng làng / đền","italic":false}']]
 tellraw @s {"text":"Bến Hổ Phách • Chạm Waystone ở làng để chuyển hướng đến đền. Chuột phải với Ấn để bỏ qua làng. Mất Ấn dùng /trigger tdmenu set 9.","color":"gold"}
execute at @s run playsound minecraft:block.portal.travel ambient @s ~ ~ ~ 0.35 0.7
title @s title {"text":"Sao Kim","color":"gold"}
tellraw @s {"text":"Địa cung Hổ phách • Trái → phải → trái. Tìm bia III ở nhánh tây.","color":"gold"}
tellraw @s {"text":"Netherite Monstrosity giữ ấn của Nether Gauntlet • Quả đấm địa nhiệt. Giữ lối ra phía nam trống. Khi cánh tay lao tới, né sang một bên.","color":"gold"}
execute if score @s race matches 8 run tellraw @s {"text":"Tiếng vọng • Mùi lưu huỳnh trên sừng ngươi... Ngươi cũng từng thở chung bầu khí độc này sao?","color":"aqua"}
