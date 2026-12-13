tellraw @s {"text":"NGƯỜI GÕ Ở TẦNG SÂU","color":"gold"}
tellraw @s {"text":"Quản thủ Hà: “Ta gõ hai, đáp ba. Trong điện không có ma; có người dùng đường ống gửi lời cầu cứu.”","color":"white"}
tellraw @s {"text":"Điện Chesed · Overworld","color":"gray"}
execute unless score @s hs_side5 matches 1.. run tellraw @s {"text":"[ Xin bản đồ ngoại truyện ]","color":"aqua","underlined":true,"clickEvent":{"action":"run_command","value":"/trigger hs_side set 15"},"hoverEvent":{"action":"show_text","contents":"Bấm để chọn"}}
execute unless score @s hs_side5 matches 1.. if predicate ashes:side/s5/site run scoreboard players set @s hs_side5 1
execute if score @s hs_side5 matches 1 run function ashes:side/s5/question
execute if score @s hs_side5 matches 2 run tellraw @s {"text":"Hộ vệ ngoài truyện đã được xác định: hãy tìm và hạ boss bản địa. Sau đó trở lại di tích để khép lời thề.","color":"yellow"}
execute if score @s hs_side5 matches 3 unless predicate ashes:side/s5/site run tellraw @s {"text":"Đã hạ boss. Quay lại một Điện Chesed ở đúng cõi để khép truyện.","color":"gray"}
execute if score @s hs_side5 matches 3 if predicate ashes:side/s5/site run function ashes:side/s5/reward
execute if score @s hs_side5 matches 4 run tellraw @s {"text":"Người ở tầng sâu được nghe tên mình trở lại. Căn điện không phải nguồn mất tên của tám hành tinh.","color":"green"}
