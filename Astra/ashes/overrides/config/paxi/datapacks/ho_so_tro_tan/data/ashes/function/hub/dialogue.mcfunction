execute if score @s hs_stage matches 1..8 run tellraw @s {"text":"MẶT TRỜI · HỘ VỆ DẪN ĐƯỜNG","color":"gold"}
execute if score @s hs_stage matches 1 run tellraw @s {"text":"“Bảy cõi đã đóng cửa. Hãy mang Tinh Cầu của họ về. Không mất hành tinh nào khi còn ánh sáng của ta.”","color":"white"}
execute if score @s hs_stage matches 2..4 run tellraw @s {"text":"“Các Hộ Vệ bám chặt lấy quyền mở cổng. Khi họ ngã, việc cứu thế giới sẽ dễ hơn.”","color":"white"}
execute if score @s hs_stage matches 5..7 run tellraw @s {"text":"“Ngươi không cần nghe họ gọi những Tinh Cầu là khóa. Hãy lấy phần còn lại cho ta.”","color":"white"}
execute if score @s hs_stage matches 8 run tellraw @s {"text":"“Đến Trái Đất. Hộ Vệ đó là kẻ cuối cùng còn cản đường ánh sáng.”","color":"white"}
execute if score @s hs_stage matches 9 run tellraw @s {"text":"“Ngươi đã mở đủ tám đường. Ta không cần người chứng kiến mặt trời duy nhất.”","color":"red"}
execute if score @s hs_stage matches 10 run tellraw @s {"text":"Ánh sáng đã trở về các hành tinh. Đài Quan Tinh giữ cả tám cái tên, không ai bị xóa khỏi quỹ đạo.","color":"green"}
tellraw @s {"text":"[ Xem lộ trình ]","color":"aqua","underlined":true,"clickEvent":{"action":"run_command","value":"/trigger ho_so set 7"},"hoverEvent":{"action":"show_text","contents":"Bấm để chọn"}}
tellraw @s {"text":"[ Học Guard và Roll ]","color":"aqua","underlined":true,"clickEvent":{"action":"run_command","value":"/trigger ho_so set 14"},"hoverEvent":{"action":"show_text","contents":"Bấm để chọn"}}
tellraw @s {"text":"[ Qua cổng của chương ]","color":"aqua","underlined":true,"clickEvent":{"action":"run_command","value":"/trigger ho_so set 2"},"hoverEvent":{"action":"show_text","contents":"Bấm để chọn"}}
