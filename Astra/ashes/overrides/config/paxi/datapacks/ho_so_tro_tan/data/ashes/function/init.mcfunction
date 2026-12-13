scoreboard players set @s hs_stage 1
scoreboard players set @s hs_a 0
scoreboard players set @s hs_b 0
scoreboard players set @s hs_c 0
scoreboard players set @s hs_open 0
scoreboard players set @s hs_wait 0
scoreboard players set @s hs_attempt 0
tellraw @s {"text":"HỒ SƠ TRO TÀN","color":"gold"}
tellraw @s {"text":"Chuông làng reo lần thứ mười ba. Sáng ra, bốn cái tên biến mất khỏi bia làng. Trong túi ngươi có một biên nhận đề ngày mai, ký bằng chính tên mình.","color":"white"}
tellraw @s {"text":"Mặt Trời tự xưng là Hộ Vệ Dẫn Đường. Hắn trao Sổ Hành Hương và nhờ ngươi thu Tinh Cầu từ tám Hộ Vệ.","color":"gray"}
tellraw @s {"text":"[ Mở sổ ]","color":"aqua","underlined":true,"clickEvent":{"action":"run_command","value":"/trigger ho_so set 1"},"hoverEvent":{"action":"show_text","contents":"Bấm để chọn"}}
give @s minecraft:written_book[minecraft:written_book_content={title:"Sổ Hành Hương",author:"Mặt Trời",pages:["{\"text\":\"TÁM TINH CẦU\\n\\nChuông Vĩnh Triều đã reo thừa một tiếng. Rune cổ chỉ nơi tìm ba dấu. Mở sổ trong chat: /trigger ho_so set 1\\n\\nTrước mỗi trận, đọc dấu vết và giải ấn. Tám di vật dẫn đến Tòa Chuông.\"}"]}]
scoreboard players set @s hs_key 0
