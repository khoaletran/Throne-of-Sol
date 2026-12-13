tellraw @s {"text":"Bia khắc: lấy nước trước khi cân; cân xong mới được ra cổng mặt trời. Đi theo thứ tự nào?","color":"yellow"}
tellraw @s {"text":"[1] Giếng → Cân → Mặt Trời","color":"aqua","underlined":true,"clickEvent":{"action":"run_command","value":"/trigger hs_side set 24"},"hoverEvent":{"action":"show_text","contents":"Bấm để chọn"}}
tellraw @s {"text":"[2] Cân → Mặt Trời → Giếng","color":"aqua","underlined":true,"clickEvent":{"action":"run_command","value":"/trigger hs_side set 25"},"hoverEvent":{"action":"show_text","contents":"Bấm để chọn"}}
tellraw @s {"text":"[3] Mặt Trời → Giếng → Cân","color":"aqua","underlined":true,"clickEvent":{"action":"run_command","value":"/trigger hs_side set 26"},"hoverEvent":{"action":"show_text","contents":"Bấm để chọn"}}
