tellraw @s {"text":"LỘ TRÌNH · Sao Thiên Vương","color":"gold"}
execute unless score @s hs_kit matches 6 if items entity @s inventory.* minecraft:echo_shard run function ashes:solar/c6/kit
execute unless score @s hs_kit matches 6 if items entity @s hotbar.* minecraft:echo_shard run function ashes:solar/c6/kit
execute unless score @s hs_kit matches 6 if items entity @s weapon.offhand minecraft:echo_shard run function ashes:solar/c6/kit
execute unless score @s hs_kit matches 6 run tellraw @s {"text":"◇ Chuẩn bị: Mảnh vang vọng · Dùng cùng mảnh này tại Điện Vọng Băng Nghiêng. Không tiêu hao.","color":"yellow"}
execute if score @s hs_kit matches 6 run tellraw @s {"text":"✓ Dụng cụ: Mảnh vang vọng","color":"green"}
execute unless score @s hs_key matches 6 run tellraw @s {"text":"Lấy Chìa Cổng từ Kẻ Đục Hầm Lệch Trục ở Hầm mỏ bỏ hoang (Overworld).","color":"gold"}
execute unless score @s hs_key matches 6 run tellraw @s {"text":"[ Xin Ấn Dẫn Đường Overworld ]","color":"aqua","underlined":true,"clickEvent":{"action":"run_command","value":"/trigger ho_so set 8"}}
execute unless score @s hs_key matches 6 run tellraw @s {"text":"[ Gọi boss giữ chìa tại di tích ]","color":"aqua","underlined":true,"clickEvent":{"action":"run_command","value":"/trigger ho_so set 22"}}
execute unless score @s hs_key matches 6 run return 0
execute unless dimension unbound:uranus run return run tellraw @s {"text":"[ Đã có chìa · Về Tu viện ]","color":"aqua","underlined":true,"clickEvent":{"action":"run_command","value":"/trigger ho_so set 12"}}
execute unless score @s hs_a matches 1 if predicate ashes:planet/6/native2 run function ashes:c6/clue_a
execute if score @s hs_a matches 1 run tellraw @s {"text":"✓ Làng bản địa","color":"green"}
execute unless score @s hs_a matches 1 run tellraw @s {"text":"◇ Làng bản địa","color":"yellow"}
execute unless score @s hs_b matches 1 if predicate ashes:planet/6/native1 run function ashes:c6/clue_b
execute if score @s hs_b matches 1 run tellraw @s {"text":"✓ Công trình bản địa","color":"green"}
execute unless score @s hs_b matches 1 run tellraw @s {"text":"◇ Công trình bản địa","color":"yellow"}
execute unless score @s hs_c matches 1 positioned 0 218 35 if entity @s[distance=..6] run function ashes:c6/clue_c
execute if score @s hs_c matches 1 run tellraw @s {"text":"✓ Bia gần Đài Hạ Cánh","color":"green"}
execute unless score @s hs_c matches 1 run tellraw @s {"text":"◇ Bia gần Đài Hạ Cánh","color":"yellow"}
tellraw @s {"text":"[ Xin Ấn chỉ đường trên hành tinh ]","color":"aqua","underlined":true,"clickEvent":{"action":"run_command","value":"/trigger ho_so set 16"}}
tellraw @s {"text":"[ Đọc lại dấu / Giải phong ấn ]","color":"aqua","underlined":true,"clickEvent":{"action":"run_command","value":"/trigger ho_so set 3"}}
