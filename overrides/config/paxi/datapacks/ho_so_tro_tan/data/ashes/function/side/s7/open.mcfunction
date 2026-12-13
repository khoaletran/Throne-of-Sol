tellraw @s {"text":"THÁNH LỄ CỐT TRO","color":"gold"}
tellraw @s {"text":"Tu sĩ Dạ: “Hài cốt ở đây không xứng làm thánh. Đem chúng khỏi hành lang trước khi dựng hình.”","color":"white"}
tellraw @s {"text":"Pháo đài Nether · Nether","color":"gray"}
execute unless score @s hs_side7 matches 1.. run tellraw @s {"text":"[ Xin bản đồ ngoại truyện ]","color":"aqua","underlined":true,"clickEvent":{"action":"run_command","value":"/trigger hs_side set 17"},"hoverEvent":{"action":"show_text","contents":"Bấm để chọn"}}
execute unless score @s hs_side7 matches 1.. if predicate ashes:side/s7/site run scoreboard players set @s hs_side7 1
execute if score @s hs_side7 matches 1 run function ashes:side/s7/question
execute if score @s hs_side7 matches 2 run tellraw @s {"text":"Hộ vệ ngoài truyện đã được xác định: hãy tìm và hạ boss bản địa. Sau đó trở lại di tích để khép lời thề.","color":"yellow"}
execute if score @s hs_side7 matches 3 unless predicate ashes:side/s7/site run tellraw @s {"text":"Đã hạ boss. Quay lại một Pháo đài Nether ở đúng cõi để khép truyện.","color":"gray"}
execute if score @s hs_side7 matches 3 if predicate ashes:side/s7/site run function ashes:side/s7/reward
execute if score @s hs_side7 matches 4 run tellraw @s {"text":"Wither đã bị hạ trong Nether. Hóa thân của sử thi này dùng bản vá chiến đấu từ Epic Fight.","color":"green"}
