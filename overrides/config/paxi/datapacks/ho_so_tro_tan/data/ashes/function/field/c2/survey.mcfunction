tellraw @s {"text":"LỘ TRÌNH · Sao Kim","color":"gold"}
execute unless score @s hs_kit matches 2 if items entity @s inventory.* minecraft:kelp run function ashes:solar/c2/kit
execute unless score @s hs_kit matches 2 if items entity @s hotbar.* minecraft:kelp run function ashes:solar/c2/kit
execute unless score @s hs_kit matches 2 if items entity @s weapon.offhand minecraft:kelp run function ashes:solar/c2/kit
execute unless score @s hs_kit matches 2 run tellraw @s {"text":"◇ Chuẩn bị: Tảo bẹ · Lấy mẫu ở vùng nước trước khi giải ấn kho muối. Không tiêu hao.","color":"yellow"}
execute if score @s hs_kit matches 2 run tellraw @s {"text":"✓ Dụng cụ: Tảo bẹ","color":"green"}
execute unless score @s hs_key matches 2 run tellraw @s {"text":"Lấy Chìa Cổng từ Kẻ Chìm Trong Muối ở Tàn tích dưới nước (Overworld).","color":"gold"}
execute unless score @s hs_key matches 2 run tellraw @s {"text":"[ Xin Ấn Dẫn Đường Overworld ]","color":"aqua","underlined":true,"clickEvent":{"action":"run_command","value":"/trigger ho_so set 8"}}
execute unless score @s hs_key matches 2 run tellraw @s {"text":"[ Gọi boss giữ chìa tại di tích ]","color":"aqua","underlined":true,"clickEvent":{"action":"run_command","value":"/trigger ho_so set 22"}}
execute unless score @s hs_key matches 2 run return 0
execute unless dimension unbound:venus run return run tellraw @s {"text":"[ Đã có chìa · Về Tu viện ]","color":"aqua","underlined":true,"clickEvent":{"action":"run_command","value":"/trigger ho_so set 12"}}
execute unless score @s hs_a matches 1 if predicate ashes:planet/2/native2 run function ashes:c2/clue_a
execute if score @s hs_a matches 1 run tellraw @s {"text":"✓ Làng bản địa","color":"green"}
execute unless score @s hs_a matches 1 run tellraw @s {"text":"◇ Làng bản địa","color":"yellow"}
execute unless score @s hs_b matches 1 if predicate ashes:planet/2/native1 run function ashes:c2/clue_b
execute if score @s hs_b matches 1 run tellraw @s {"text":"✓ Công trình bản địa","color":"green"}
execute unless score @s hs_b matches 1 run tellraw @s {"text":"◇ Công trình bản địa","color":"yellow"}
execute unless score @s hs_c matches 1 positioned 0 210 35 if entity @s[distance=..6] run function ashes:c2/clue_c
execute if score @s hs_c matches 1 run tellraw @s {"text":"✓ Bia gần Đài Hạ Cánh","color":"green"}
execute unless score @s hs_c matches 1 run tellraw @s {"text":"◇ Bia gần Đài Hạ Cánh","color":"yellow"}
tellraw @s {"text":"[ Xin Ấn chỉ đường trên hành tinh ]","color":"aqua","underlined":true,"clickEvent":{"action":"run_command","value":"/trigger ho_so set 16"}}
tellraw @s {"text":"[ Đọc lại dấu / Giải phong ấn ]","color":"aqua","underlined":true,"clickEvent":{"action":"run_command","value":"/trigger ho_so set 3"}}
