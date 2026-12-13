function ashes:solar/sync
tellraw @s {"text":"SỔ HÀNH HƯƠNG • Boss giữ chìa ở Overworld → qua cổng → ghi dấu và giải mã → đánh Hộ Vệ lấy Tinh Cầu.","color":"gold"}
execute if score @s hs_stage matches 1 run tellraw @s {"text":"Chương 1 • BẾN ĐÒ KHÔNG CHUYẾN","color":"white"}
execute if score @s hs_stage matches 2 run tellraw @s {"text":"Chương 2 • KHO MUỐI NGẬP","color":"white"}
execute if score @s hs_stage matches 3 run tellraw @s {"text":"Chương 3 • THƯ KHỐ LẬT MẶT","color":"white"}
execute if score @s hs_stage matches 4 run tellraw @s {"text":"Chương 4 • QUAN ẢI TRO HỒNG","color":"white"}
execute if score @s hs_stage matches 5 run tellraw @s {"text":"Chương 5 • TU VIỆN TRÊN MÂY","color":"white"}
execute if score @s hs_stage matches 6 run tellraw @s {"text":"Chương 6 • THÁNH ĐIỆN VỌNG ÂM","color":"white"}
execute if score @s hs_stage matches 7 run tellraw @s {"text":"Chương 7 • RÌA ĐẢO VÔ DANH","color":"white"}
execute if score @s hs_stage matches 8 run tellraw @s {"text":"Chương 8 • MỎ NỢ ĐỎ","color":"white"}
execute if score @s hs_stage matches 9 run tellraw @s {"text":"Chương 9 • MẶT TRỜI • KẺ GIỮ LỜI","color":"white"}
execute if score @s hs_stage matches 10 run tellraw @s {"text":"Vụ án đã khép lại. Mở lại hồ sơ để xem kết luận.","color":"green"}
tellraw @s {"text":"[ Lộ trình hành hương ]","color":"aqua","underlined":true,"clickEvent":{"action":"run_command","value":"/trigger ho_so set 7"},"hoverEvent":{"action":"show_text","contents":"Bấm để chọn"}}
tellraw @s {"text":"[ Ấn Dẫn Đường tới boss giữ chìa · Overworld ]","color":"aqua","underlined":true,"clickEvent":{"action":"run_command","value":"/trigger ho_so set 8"},"hoverEvent":{"action":"show_text","contents":"Bấm để chọn"}}
tellraw @s {"text":"[ Đi tới Cổng Hành Tinh ]","color":"aqua","underlined":true,"clickEvent":{"action":"run_command","value":"/trigger ho_so set 2"},"hoverEvent":{"action":"show_text","contents":"Bấm để chọn"}}
tellraw @s {"text":"[ Ngoại truyện ]","color":"aqua","underlined":true,"clickEvent":{"action":"run_command","value":"/trigger ho_so set 11"},"hoverEvent":{"action":"show_text","contents":"Bấm để chọn"}}
tellraw @s {"text":"[ Nộp lời giải ]","color":"aqua","underlined":true,"clickEvent":{"action":"run_command","value":"/trigger ho_so set 3"},"hoverEvent":{"action":"show_text","contents":"Bấm để chọn"}}
tellraw @s {"text":"[ Mở trận boss ]","color":"aqua","underlined":true,"clickEvent":{"action":"run_command","value":"/trigger ho_so set 4"},"hoverEvent":{"action":"show_text","contents":"Bấm để chọn"}}
tellraw @s {"text":"[ Rời khu điều tra ]","color":"aqua","underlined":true,"clickEvent":{"action":"run_command","value":"/trigger ho_so set 5"},"hoverEvent":{"action":"show_text","contents":"Bấm để chọn"}}
tellraw @s {"text":"[ Đọc bằng chứng đã có ]","color":"aqua","underlined":true,"clickEvent":{"action":"run_command","value":"/trigger ho_so set 6"},"hoverEvent":{"action":"show_text","contents":"Bấm để chọn"}}
tellraw @s {"text":"[ Về Tu viện ]","color":"aqua","underlined":true,"clickEvent":{"action":"run_command","value":"/trigger ho_so set 12"},"hoverEvent":{"action":"show_text","contents":"Bấm để chọn"}}
tellraw @s {"text":"[ Từ địa hình bản địa về Đài Hạ Cánh ]","color":"aqua","underlined":true,"clickEvent":{"action":"run_command","value":"/trigger ho_so set 20"},"hoverEvent":{"action":"show_text","contents":"Bấm để chọn"}}
tellraw @s {"text":"[ Gọi boss giữ chìa tại di tích Overworld ]","color":"aqua","underlined":true,"clickEvent":{"action":"run_command","value":"/trigger ho_so set 22"}}
tellraw @s {"text":"[ Ấn chỉ làng và công trình sau khi qua cổng ]","color":"aqua","underlined":true,"clickEvent":{"action":"run_command","value":"/trigger ho_so set 16"}}
