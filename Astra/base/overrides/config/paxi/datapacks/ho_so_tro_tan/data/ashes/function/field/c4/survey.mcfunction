tellraw @s {"text":"LỘ TRÌNH · Sao Mộc","color":"gold"}
execute unless score @s hs_kit matches 4 if items entity @s inventory.* minecraft:blaze_powder run function ashes:solar/c4/kit
execute unless score @s hs_kit matches 4 if items entity @s hotbar.* minecraft:blaze_powder run function ashes:solar/c4/kit
execute unless score @s hs_kit matches 4 if items entity @s weapon.offhand minecraft:blaze_powder run function ashes:solar/c4/kit
execute unless score @s hs_kit matches 4 run tellraw @s {"text":"◇ Chuẩn bị: Bột quỷ lửa · Mang một nhúm để thử màu đuốc ở cửa ải. Không tiêu hao.","color":"yellow"}
execute if score @s hs_kit matches 4 run tellraw @s {"text":"✓ Dụng cụ: Bột quỷ lửa","color":"green"}
execute unless score @s hs_key matches 4 run tellraw @s {"text":"Lấy Chìa Cổng từ Kẻ Giữ Đuốc Xanh ở Đền rừng (Overworld).","color":"gold"}
execute unless score @s hs_key matches 4 run tellraw @s {"text":"[ Xin Ấn Dẫn Đường Overworld ]","color":"aqua","underlined":true,"clickEvent":{"action":"run_command","value":"/trigger ho_so set 8"}}
execute unless score @s hs_key matches 4 run tellraw @s {"text":"[ Gọi boss giữ chìa tại di tích ]","color":"aqua","underlined":true,"clickEvent":{"action":"run_command","value":"/trigger ho_so set 22"}}
execute unless score @s hs_key matches 4 run return 0
execute unless dimension unbound:jupiter run return run tellraw @s {"text":"[ Đã có chìa · Về Tu viện ]","color":"aqua","underlined":true,"clickEvent":{"action":"run_command","value":"/trigger ho_so set 12"}}
execute unless score @s hs_a matches 1 if predicate ashes:planet/4/native2 run function ashes:c4/clue_a
execute if score @s hs_a matches 1 run tellraw @s {"text":"✓ Làng bản địa","color":"green"}
execute unless score @s hs_a matches 1 run tellraw @s {"text":"◇ Làng bản địa","color":"yellow"}
execute unless score @s hs_b matches 1 if predicate ashes:planet/4/native1 run function ashes:c4/clue_b
execute if score @s hs_b matches 1 run tellraw @s {"text":"✓ Công trình bản địa","color":"green"}
execute unless score @s hs_b matches 1 run tellraw @s {"text":"◇ Công trình bản địa","color":"yellow"}
execute unless score @s hs_c matches 1 positioned 0 218 35 if entity @s[distance=..6] run function ashes:c4/clue_c
execute if score @s hs_c matches 1 run tellraw @s {"text":"✓ Bia gần Đài Hạ Cánh","color":"green"}
execute unless score @s hs_c matches 1 run tellraw @s {"text":"◇ Bia gần Đài Hạ Cánh","color":"yellow"}
tellraw @s {"text":"[ Xin Ấn chỉ đường trên hành tinh ]","color":"aqua","underlined":true,"clickEvent":{"action":"run_command","value":"/trigger ho_so set 16"}}
tellraw @s {"text":"[ Đọc lại dấu / Giải phong ấn ]","color":"aqua","underlined":true,"clickEvent":{"action":"run_command","value":"/trigger ho_so set 3"}}
