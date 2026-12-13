scoreboard players set @s hs_surface 1
effect give @s minecraft:slow_falling 25 0 true
tp @s ~0.5 ~1 ~0.5
tellraw @s {"text":"Đã xuống địa hình bản địa. Khi muốn về đoạn đổ bộ, bấm nút Triệu hồi về Đài Hạ Cánh.","color":"green"}
tellraw @s {"text":"[ Về Đài Hạ Cánh ]","color":"aqua","underlined":true,"clickEvent":{"action":"run_command","value":"/trigger ho_so set 20"},"hoverEvent":{"action":"show_text","contents":"Bấm để chọn"}}
