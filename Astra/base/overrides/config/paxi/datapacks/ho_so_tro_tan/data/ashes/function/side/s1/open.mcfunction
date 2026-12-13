tellraw @s {"text":"ĐÈN BÃO KHÔNG TẮT","color":"gold"}
tellraw @s {"text":"Người dẫn đò An: “Lửa bò từ chân tháp lên. Đèn bị quay sai hướng, còn kẻ bẻ hướng lại đổ cho rồng.”","color":"white"}
tellraw @s {"text":"Hang hoặc tổ rồng lửa · Overworld","color":"gray"}
execute unless score @s hs_side1 matches 1.. run tellraw @s {"text":"[ Xin bản đồ ngoại truyện ]","color":"aqua","underlined":true,"clickEvent":{"action":"run_command","value":"/trigger hs_side set 11"},"hoverEvent":{"action":"show_text","contents":"Bấm để chọn"}}
execute unless score @s hs_side1 matches 1.. if predicate ashes:side/s1/site run scoreboard players set @s hs_side1 1
execute if score @s hs_side1 matches 1 run function ashes:side/s1/question
execute if score @s hs_side1 matches 2 run tellraw @s {"text":"Hộ vệ ngoài truyện đã được xác định: hãy tìm và hạ boss bản địa. Sau đó trở lại di tích để khép lời thề.","color":"yellow"}
execute if score @s hs_side1 matches 3 unless predicate ashes:side/s1/site run tellraw @s {"text":"Đã hạ boss. Quay lại một Hang hoặc tổ rồng lửa ở đúng cõi để khép truyện.","color":"gray"}
execute if score @s hs_side1 matches 3 if predicate ashes:side/s1/site run function ashes:side/s1/reward
execute if score @s hs_side1 matches 4 run tellraw @s {"text":"Lối đò đã sáng. Vảy rồng là chiến lợi phẩm, không phải bằng chứng buộc tội cả bầy.","color":"green"}
