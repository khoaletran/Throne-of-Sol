scoreboard players set @s hs_stage 9
scoreboard players set @s hs_a 0
scoreboard players set @s hs_b 0
scoreboard players set @s hs_c 0
scoreboard players set @s hs_open 0
tag @s remove hs_in_site
tellraw @s {"text":"TRÁI ĐẤT • Mặt Trời sắp hủy các hành tinh để độc chiếm bầu trời. Giữ huy hiệu thứ tám, đừng giao cho hắn.","color":"gold"}
give @s minecraft:paper[minecraft:custom_name="{\"text\":\"Huy hiệu Trái Đất\",\"color\":\"gold\"}",minecraft:lore=["{\"text\":\"Di vật Sổ Hành Hương\",\"color\":\"gray\",\"italic\":false}"]]
tellraw @s {"text":"[ Hồ sơ tiếp theo ]","color":"aqua","underlined":true,"clickEvent":{"action":"run_command","value":"/trigger ho_so set 1"},"hoverEvent":{"action":"show_text","contents":"Bấm để chọn"}}
scoreboard players set @s hs_open 1
tellraw @s {"text":"Đã đủ tám hành tinh. Mặt Trời mở ngay; không cần giải thêm ấn nào.","color":"gold"}
tellraw @s {"text":"QUỸ ĐẠO THỨC TỈNH • Trái Đất","color":"aqua"}
execute unless entity @s[tag=hs_epic_8] run function ashes:epic/gift/8
tellraw @s {"text":"[ Mang Ấn về Tu viện ]","color":"aqua","underlined":true,"clickEvent":{"action":"run_command","value":"/trigger ho_so set 12"},"hoverEvent":{"action":"show_text","contents":"Bấm để chọn"}}
tellraw @s {"text":"LỜI TRĂNG TRỐI CỦA HỘ VỆ TRÁI ĐẤT","color":"gold"}
tellraw @s {"text":"“Ngươi đã mở đường cho hắn. Hãy cầm huy hiệu của ta: thứ tám không phải chìa dâng lễ. Nó là quyền cắt mệnh lệnh của Mặt Trời.”","color":"white"}
tellraw @s {"text":"Huy hiệu thứ tám rung lên. Hình bóng Mặt Trời biến mất khỏi ban thờ. Toàn bộ Tu viện bị kéo về Quang Miện.","color":"red"}
function ashes:helios/abbey
