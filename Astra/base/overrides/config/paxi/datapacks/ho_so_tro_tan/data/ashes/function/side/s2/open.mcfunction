tellraw @s {"text":"ĐỒNG TIỀN DƯỚI CÁT","color":"gold"}
tellraw @s {"text":"Lái buôn Dực: “Khế ước đòi bồi thường cho người mất tích, nhưng thẻ hành trình lại có chữ ĐÃ VỀ.”","color":"white"}
tellraw @s {"text":"Kim tự tháp bị nguyền · Overworld","color":"gray"}
execute unless score @s hs_side2 matches 1.. run tellraw @s {"text":"[ Xin bản đồ ngoại truyện ]","color":"aqua","underlined":true,"clickEvent":{"action":"run_command","value":"/trigger hs_side set 12"},"hoverEvent":{"action":"show_text","contents":"Bấm để chọn"}}
execute unless score @s hs_side2 matches 1.. if predicate ashes:side/s2/site run scoreboard players set @s hs_side2 1
execute if score @s hs_side2 matches 1 run function ashes:side/s2/question
execute if score @s hs_side2 matches 2 run tellraw @s {"text":"Hộ vệ ngoài truyện đã được xác định: hãy tìm và hạ boss bản địa. Sau đó trở lại di tích để khép lời thề.","color":"yellow"}
execute if score @s hs_side2 matches 3 unless predicate ashes:side/s2/site run tellraw @s {"text":"Đã hạ boss. Quay lại một Kim tự tháp bị nguyền ở đúng cõi để khép truyện.","color":"gray"}
execute if score @s hs_side2 matches 3 if predicate ashes:side/s2/site run function ashes:side/s2/reward
execute if score @s hs_side2 matches 4 run tellraw @s {"text":"Đoàn xe giấu khoản phải trả. Họ đã tìm được người cứu nạn đang ở trạm giếng.","color":"green"}
