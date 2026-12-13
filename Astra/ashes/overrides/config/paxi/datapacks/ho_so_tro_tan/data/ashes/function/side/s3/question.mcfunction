tellraw @s {"text":"Dấu băng tan dồn phía gió. Cửa hầm an toàn phải khuất gió; cọc xanh nằm khuất, cọc nâu nằm phơi. Chọn cọc nào?","color":"yellow"}
tellraw @s {"text":"[1] Nâu","color":"aqua","underlined":true,"clickEvent":{"action":"run_command","value":"/trigger hs_side set 27"},"hoverEvent":{"action":"show_text","contents":"Bấm để chọn"}}
tellraw @s {"text":"[2] Không có cọc nào","color":"aqua","underlined":true,"clickEvent":{"action":"run_command","value":"/trigger hs_side set 28"},"hoverEvent":{"action":"show_text","contents":"Bấm để chọn"}}
tellraw @s {"text":"[3] Xanh","color":"aqua","underlined":true,"clickEvent":{"action":"run_command","value":"/trigger hs_side set 29"},"hoverEvent":{"action":"show_text","contents":"Bấm để chọn"}}
