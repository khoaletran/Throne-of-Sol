tellraw @s {"text":"MÙA ĐÔNG VAY MƯỢN","color":"gold"}
tellraw @s {"text":"Thợ tuyết Nhi: “Nhóm cứu hộ không bỏ đi. Họ đem chuông tới nơi thung lũng còn nghe được.”","color":"white"}
tellraw @s {"text":"Trạm băng của Frostmaw · Overworld","color":"gray"}
execute unless score @s hs_side3 matches 1.. run tellraw @s {"text":"[ Xin bản đồ ngoại truyện ]","color":"aqua","underlined":true,"clickEvent":{"action":"run_command","value":"/trigger hs_side set 13"},"hoverEvent":{"action":"show_text","contents":"Bấm để chọn"}}
execute unless score @s hs_side3 matches 1.. if predicate ashes:side/s3/site run scoreboard players set @s hs_side3 1
execute if score @s hs_side3 matches 1 run function ashes:side/s3/question
execute if score @s hs_side3 matches 2 run tellraw @s {"text":"Hộ vệ ngoài truyện đã được xác định: hãy tìm và hạ boss bản địa. Sau đó trở lại di tích để khép lời thề.","color":"yellow"}
execute if score @s hs_side3 matches 3 unless predicate ashes:side/s3/site run tellraw @s {"text":"Đã hạ boss. Quay lại một Trạm băng của Frostmaw ở đúng cõi để khép truyện.","color":"gray"}
execute if score @s hs_side3 matches 3 if predicate ashes:side/s3/site run function ashes:side/s3/reward
execute if score @s hs_side3 matches 4 run tellraw @s {"text":"Sổ đo tuyết đưa người đến đúng mái hầm. Trạm im lặng vì đội cứu hộ chuyển chuông đi cứu dân.","color":"green"}
