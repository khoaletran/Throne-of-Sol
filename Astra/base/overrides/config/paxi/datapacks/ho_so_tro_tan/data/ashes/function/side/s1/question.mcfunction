tellraw @s {"text":"Vết muội ở hầm dầu có trước vảy rồng. Hai đèn: đèn trắng chỉ bờ an toàn, đèn đỏ lùa khách vào tháp. Giữ đèn nào?","color":"yellow"}
tellraw @s {"text":"[1] Đèn đỏ","color":"aqua","underlined":true,"clickEvent":{"action":"run_command","value":"/trigger hs_side set 21"},"hoverEvent":{"action":"show_text","contents":"Bấm để chọn"}}
tellraw @s {"text":"[2] Đèn trắng","color":"aqua","underlined":true,"clickEvent":{"action":"run_command","value":"/trigger hs_side set 22"},"hoverEvent":{"action":"show_text","contents":"Bấm để chọn"}}
tellraw @s {"text":"[3] Cả hai phải tắt","color":"aqua","underlined":true,"clickEvent":{"action":"run_command","value":"/trigger hs_side set 23"},"hoverEvent":{"action":"show_text","contents":"Bấm để chọn"}}
