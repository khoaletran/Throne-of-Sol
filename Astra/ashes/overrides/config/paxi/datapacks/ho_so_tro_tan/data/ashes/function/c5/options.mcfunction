execute unless score @s hs_kit matches 5 run tellraw @s {"text":"Chưa chuẩn bị Lông vũ. Mang nó theo rồi mở lộ trình.","color":"yellow"}
execute unless score @s hs_kit matches 5 run return 0
tellraw @s {"text":"Bản lưu chứng minh điều gì?","color":"white"}
tellraw @s {"text":"Bia tập xướng: Lời thề thật có ba nhịp, riêng nhịp cuối luôn là tên người nói.","color":"yellow"}
tellraw @s {"text":"Bản khắc của tu sĩ: Bản sao đọc đủ hai nhịp rồi nói tên của người khác.","color":"yellow"}
tellraw @s {"text":"Bản lưu của người giữ ấn ghi: Kẻ bị đày tự xưng tên. Nhưng bản này bị thiếu nhịp cuối.","color":"yellow"}
tellraw @s {"text":"[1] Không đủ để chứng minh người bị đày đã nói","color":"aqua","underlined":true,"clickEvent":{"action":"run_command","value":"/trigger ho_giai set 1"},"hoverEvent":{"action":"show_text","contents":"Bấm để chọn"}}
tellraw @s {"text":"[2] Người bị đày chắc chắn tự xưng","color":"aqua","underlined":true,"clickEvent":{"action":"run_command","value":"/trigger ho_giai set 2"},"hoverEvent":{"action":"show_text","contents":"Bấm để chọn"}}
tellraw @s {"text":"[3] Tiếng chuông chưa từng vang","color":"aqua","underlined":true,"clickEvent":{"action":"run_command","value":"/trigger ho_giai set 3"},"hoverEvent":{"action":"show_text","contents":"Bấm để chọn"}}
