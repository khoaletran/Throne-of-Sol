effect give @s resistance 12 4 true
 effect give @s fire_resistance 30 0 true
 scoreboard players set @s heat 0
 execute unless items entity @s container.* carrot_on_a_stick[custom_data~{tr_seal:8}] unless items entity @s weapon.offhand carrot_on_a_stick[custom_data~{tr_seal:8}] run give @s carrot_on_a_stick[custom_data={tr_seal:8},custom_model_data=63819,custom_name='{"text":"Ấn Hành Tinh • Vườn Rễ","italic":false,"color":"aqua"}',lore=['{"text":"Chuột phải đổi hướng làng / đền","italic":false}']]
 tellraw @s {"text":"Vườn Rễ • Chạm Waystone ở làng để chuyển hướng đến đền. Chuột phải với Ấn để bỏ qua làng. Mất Ấn dùng /trigger tdmenu set 9.","color":"gold"}
execute at @s run playsound minecraft:block.portal.travel ambient @s ~ ~ ~ 0.35 0.7
title @s title {"text":"Trái Đất","color":"gold"}
tellraw @s {"text":"Thánh đường Mộc tâm • Trái → phải → trái. Tìm bia III ở nhánh tây.","color":"gold"}
tellraw @s {"text":"Arbiter giữ ấn của Void Blossom • Đóa hoa ký sinh. Phá chồi hồi máu, sau đó tập trung vào hoa mẹ. Đừng đứng yên giữa bào tử.","color":"gold"}
execute if score @s race matches 1 run tellraw @s {"text":"Tiếng vọng • Ngươi sinh ra dưới tán cây này, sao lại mang đèn của kẻ thiêu rừng trở về?","color":"aqua"}
execute if score @s race matches 7 run tellraw @s {"text":"Tiếng vọng • Tai ngươi vẫn nghe thấy tiếng nhựa cây khóc chứ? Vậy tại sao còn đưa tay về phía lò lửa?","color":"aqua"}
