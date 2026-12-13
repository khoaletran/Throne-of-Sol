tellraw @s {"text":"Hãy đọc phán quyết trước Chuông Rỗng.","color":"white"}
tellraw @s {"text":"Bia Thời: GIỜ, TUYẾN và VANG đứng cùng một hàng. Có chu kỳ gia hạn cố ý, không phải một tiếng vọng.","color":"yellow"}
tellraw @s {"text":"Bia Ấn: ẤN và GIỌNG loại lời buộc tội kẻ bị đày. LỆNH chỉ đích danh người đã gia hạn lời thề.","color":"yellow"}
tellraw @s {"text":"Bia Tên: TIỀN và DÒNG CHỜ xác nhận cái giá của lời thề. Phá lệnh gia hạn để trả tên, giữ nguyên lời thề cổ.","color":"yellow"}
tellraw @s {"text":"[1] Hủy lời che chở cổ vì mọi tiếng chuông đều là một nghi lễ","color":"aqua","underlined":true,"clickEvent":{"action":"run_command","value":"/trigger ho_giai set 1"},"hoverEvent":{"action":"show_text","contents":"Bấm để chọn"}}
tellraw @s {"text":"[2] Bãi lệnh gia hạn của Trực và hoàn trả tên; giữ lời che chở cổ","color":"aqua","underlined":true,"clickEvent":{"action":"run_command","value":"/trigger ho_giai set 2"},"hoverEvent":{"action":"show_text","contents":"Bấm để chọn"}}
tellraw @s {"text":"[3] Tước tên người bị đày vì ông có một ấn sao","color":"aqua","underlined":true,"clickEvent":{"action":"run_command","value":"/trigger ho_giai set 3"},"hoverEvent":{"action":"show_text","contents":"Bấm để chọn"}}
