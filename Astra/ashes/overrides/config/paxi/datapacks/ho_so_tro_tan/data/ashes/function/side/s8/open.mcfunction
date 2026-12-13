tellraw @s {"text":"NGỌN LỬA SAU CÙNG CỦA RỒNG","color":"gold"}
tellraw @s {"text":"Người vận sao: “Trận đầu mở đường. Hẹn ước này gọi Rồng trở lại khi ngươi đã thấy bờ bên kia.”","color":"white"}
tellraw @s {"text":"Thành phố End · End","color":"gray"}
execute unless score @s hs_side8 matches 1.. run tellraw @s {"text":"[ Xin bản đồ ngoại truyện ]","color":"aqua","underlined":true,"clickEvent":{"action":"run_command","value":"/trigger hs_side set 18"},"hoverEvent":{"action":"show_text","contents":"Bấm để chọn"}}
execute unless score @s hs_side8 matches 1.. if predicate ashes:side/s8/site run scoreboard players set @s hs_side8 1
execute if score @s hs_side8 matches 1 run function ashes:side/s8/question
execute if score @s hs_side8 matches 2 run tellraw @s {"text":"Hộ vệ ngoài truyện đã được xác định: hãy tìm và hạ boss bản địa. Sau đó trở lại di tích để khép lời thề.","color":"yellow"}
execute if score @s hs_side8 matches 3 unless predicate ashes:side/s8/site run tellraw @s {"text":"Đã hạ boss. Quay lại một Thành phố End ở đúng cõi để khép truyện.","color":"gray"}
execute if score @s hs_side8 matches 3 if predicate ashes:side/s8/site run function ashes:side/s8/reward
execute if score @s hs_side8 matches 4 run tellraw @s {"text":"Rồng đã kết thúc hẹn ước. Lượt này dùng bản vá Ender Dragon của Epic Fight, không cấp ấn hành tinh.","color":"green"}
