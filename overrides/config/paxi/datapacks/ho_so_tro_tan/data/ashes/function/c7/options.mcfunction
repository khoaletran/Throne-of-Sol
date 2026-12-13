execute unless score @s hs_kit matches 7 run tellraw @s {"text":"Chưa chuẩn bị Quả điệp khúc. Mang nó theo rồi mở lộ trình.","color":"yellow"}
execute unless score @s hs_kit matches 7 run return 0
tellraw @s {"text":"Cuống nào sẽ được xử lý đầu tiên sáng mai?","color":"white"}
tellraw @s {"text":"Tấm mốc dẫn đường: Hàng chờ sáng mai dùng số tiếp ngay sau bản giao hôm nay.","color":"yellow"}
tellraw @s {"text":"Cuống thẻ cuối hôm nay mang số 47. Số 46 đã giao từ hôm qua.","color":"yellow"}
tellraw @s {"text":"Có ba cuống đang chờ: số 48 đề tên bạn; số 50 mang tên người giữ cầu; số 46 bị gạch.","color":"yellow"}
tellraw @s {"text":"[1] 50","color":"aqua","underlined":true,"clickEvent":{"action":"run_command","value":"/trigger ho_giai set 1"},"hoverEvent":{"action":"show_text","contents":"Bấm để chọn"}}
tellraw @s {"text":"[2] 46","color":"aqua","underlined":true,"clickEvent":{"action":"run_command","value":"/trigger ho_giai set 2"},"hoverEvent":{"action":"show_text","contents":"Bấm để chọn"}}
tellraw @s {"text":"[3] 48","color":"aqua","underlined":true,"clickEvent":{"action":"run_command","value":"/trigger ho_giai set 3"},"hoverEvent":{"action":"show_text","contents":"Bấm để chọn"}}
