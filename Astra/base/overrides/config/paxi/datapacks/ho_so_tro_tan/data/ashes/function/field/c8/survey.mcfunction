tellraw @s {"text":"LỘ TRÌNH · Trái Đất","color":"gold"}
execute unless score @s hs_kit matches 8 if items entity @s inventory.* minecraft:iron_pickaxe run function ashes:solar/c8/kit
execute unless score @s hs_kit matches 8 if items entity @s hotbar.* minecraft:iron_pickaxe run function ashes:solar/c8/kit
execute unless score @s hs_kit matches 8 if items entity @s weapon.offhand minecraft:iron_pickaxe run function ashes:solar/c8/kit
execute unless score @s hs_kit matches 8 run tellraw @s {"text":"◇ Chuẩn bị: Cuốc sắt · Chuẩn bị đồ đi mỏ và đối chiếu niêm phong của đoàn thợ. Không tiêu hao.","color":"yellow"}
execute if score @s hs_kit matches 8 run tellraw @s {"text":"✓ Dụng cụ: Cuốc sắt","color":"green"}
execute unless score @s hs_key matches 8 run tellraw @s {"text":"Lấy Chìa Cổng từ Quái Thú Giữ Vành ở Vọng gác Pillager (Overworld).","color":"gold"}
execute unless score @s hs_key matches 8 run tellraw @s {"text":"[ Xin Ấn Dẫn Đường Overworld ]","color":"aqua","underlined":true,"clickEvent":{"action":"run_command","value":"/trigger ho_so set 8"}}
execute unless score @s hs_key matches 8 run tellraw @s {"text":"[ Gọi boss giữ chìa tại di tích ]","color":"aqua","underlined":true,"clickEvent":{"action":"run_command","value":"/trigger ho_so set 22"}}
execute unless score @s hs_key matches 8 run return 0
execute unless dimension minecraft:overworld run return run tellraw @s {"text":"[ Đã có chìa · Về Tu viện ]","color":"aqua","underlined":true,"clickEvent":{"action":"run_command","value":"/trigger ho_so set 12"}}
execute unless entity @s[tag=hs_in_site] run return run tellraw @s {"text":"[ Qua cổng Trái Đất từ Tu viện ]","color":"aqua","underlined":true,"clickEvent":{"action":"run_command","value":"/trigger ho_so set 2"}}
execute positioned 32768 291 0 unless entity @s[distance=..85] run return run tellraw @s {"text":"[ Về Tu viện ]","color":"aqua","underlined":true,"clickEvent":{"action":"run_command","value":"/trigger ho_so set 12"}}
execute unless score @s hs_a matches 1 positioned 32768 291 35 if entity @s[distance=..5] run function ashes:c8/clue_a
execute if score @s hs_a matches 1 run tellraw @s {"text":"✓ Bia cửa rừng","color":"green"}
execute unless score @s hs_a matches 1 run tellraw @s {"text":"◇ Bia cửa rừng","color":"yellow"}
execute unless score @s hs_b matches 1 positioned 32746 291 18 if entity @s[distance=..5] run function ashes:c8/clue_b
execute if score @s hs_b matches 1 run tellraw @s {"text":"✓ Bia lối tây","color":"green"}
execute unless score @s hs_b matches 1 run tellraw @s {"text":"◇ Bia lối tây","color":"yellow"}
execute unless score @s hs_c matches 1 positioned 32790 291 18 if entity @s[distance=..5] run function ashes:c8/clue_c
execute if score @s hs_c matches 1 run tellraw @s {"text":"✓ Bia lối đông","color":"green"}
execute unless score @s hs_c matches 1 run tellraw @s {"text":"◇ Bia lối đông","color":"yellow"}
tellraw @s {"text":"Bia I tại lối vào. Bia II/III ở hai cột đèn bên tây và đông.","color":"gray"}
tellraw @s {"text":"[ Đọc lại dấu / Giải phong ấn ]","color":"aqua","underlined":true,"clickEvent":{"action":"run_command","value":"/trigger ho_so set 3"}}
