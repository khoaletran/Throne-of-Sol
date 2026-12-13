execute unless score @s hs_kit matches 6 run tellraw @s {"text":"Chưa chuẩn bị Mảnh vang vọng. Mang nó theo rồi mở lộ trình.","color":"yellow"}
execute unless score @s hs_kit matches 6 run return 0
tellraw @s {"text":"Tiếng thứ mười ba là gì?","color":"white"}
tellraw @s {"text":"Bia cổ: Nghi lễ che chở gọi đủ mười hai tiếng rồi dừng trước bình minh.","color":"yellow"}
tellraw @s {"text":"Ấn trong điện: Nếu có tiếng thứ mười ba, đó là lệnh mới do người giữ ấn ký.","color":"yellow"}
tellraw @s {"text":"Nhật tụng đã sửa: Họ gọi tiếng thứ mười ba là tiếng vọng, mặc dù dấu mới còn in trên sáp.","color":"yellow"}
tellraw @s {"text":"[1] Tự sinh từ nghi lễ cũ","color":"aqua","underlined":true,"clickEvent":{"action":"run_command","value":"/trigger ho_giai set 1"},"hoverEvent":{"action":"show_text","contents":"Bấm để chọn"}}
tellraw @s {"text":"[2] Lệnh gia hạn có chủ ý","color":"aqua","underlined":true,"clickEvent":{"action":"run_command","value":"/trigger ho_giai set 2"},"hoverEvent":{"action":"show_text","contents":"Bấm để chọn"}}
tellraw @s {"text":"[3] Tiếng từ một nhân chứng bên ngoài","color":"aqua","underlined":true,"clickEvent":{"action":"run_command","value":"/trigger ho_giai set 3"},"hoverEvent":{"action":"show_text","contents":"Bấm để chọn"}}
