tellraw @s {"text":"VƯỜN THỀ ĐÃ QUÊN","color":"gold"}
tellraw @s {"text":"Tu sĩ Dạ: “Bờ tường vỡ ở phía trong. Người giữ vườn đang giữ một lời thề cũ, không săn người qua đường.”","color":"white"}
tellraw @s {"text":"Sân Naga · Twilight Forest","color":"gray"}
execute unless score @s hs_side4 matches 1.. run tellraw @s {"text":"[ Xin bản đồ ngoại truyện ]","color":"aqua","underlined":true,"clickEvent":{"action":"run_command","value":"/trigger hs_side set 14"},"hoverEvent":{"action":"show_text","contents":"Bấm để chọn"}}
execute unless score @s hs_side4 matches 1.. if predicate ashes:side/s4/site run scoreboard players set @s hs_side4 1
execute if score @s hs_side4 matches 1 run function ashes:side/s4/question
execute if score @s hs_side4 matches 2 run tellraw @s {"text":"Hộ vệ ngoài truyện đã được xác định: hãy tìm và hạ boss bản địa. Sau đó trở lại di tích để khép lời thề.","color":"yellow"}
execute if score @s hs_side4 matches 3 unless predicate ashes:side/s4/site run tellraw @s {"text":"Đã hạ boss. Quay lại một Sân Naga ở đúng cõi để khép truyện.","color":"gray"}
execute if score @s hs_side4 matches 3 if predicate ashes:side/s4/site run function ashes:side/s4/reward
execute if score @s hs_side4 matches 4 run tellraw @s {"text":"Tên người coi vườn trở lại bia. Naga không giữ một trong tám ấn của Vĩnh Triều.","color":"green"}
