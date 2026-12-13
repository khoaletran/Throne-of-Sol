tellraw @s {"text":"SAO RƠI TRÊN THÁP XƯƠNG","color":"gold"}
tellraw @s {"text":"Tu sĩ Dạ: “Sao rơi có vệt đuôi. Thứ đứng yên trên nóc tháp đang chờ một lễ triệu gọi.”","color":"white"}
tellraw @s {"text":"Tháp Night Lich · Overworld","color":"gray"}
execute unless score @s hs_side6 matches 1.. run tellraw @s {"text":"[ Xin bản đồ ngoại truyện ]","color":"aqua","underlined":true,"clickEvent":{"action":"run_command","value":"/trigger hs_side set 16"},"hoverEvent":{"action":"show_text","contents":"Bấm để chọn"}}
execute unless score @s hs_side6 matches 1.. if predicate ashes:side/s6/site run scoreboard players set @s hs_side6 1
execute if score @s hs_side6 matches 1 run function ashes:side/s6/question
execute if score @s hs_side6 matches 2 run tellraw @s {"text":"Hộ vệ ngoài truyện đã được xác định: hãy tìm và hạ boss bản địa. Sau đó trở lại di tích để khép lời thề.","color":"yellow"}
execute if score @s hs_side6 matches 3 unless predicate ashes:side/s6/site run tellraw @s {"text":"Đã hạ boss. Quay lại một Tháp Night Lich ở đúng cõi để khép truyện.","color":"gray"}
execute if score @s hs_side6 matches 3 if predicate ashes:side/s6/site run function ashes:side/s6/reward
execute if score @s hs_side6 matches 4 run tellraw @s {"text":"Cọc đèn trên mái đã tắt; đường dưới núi không còn lạc vì thứ ánh sáng giả ấy.","color":"green"}
