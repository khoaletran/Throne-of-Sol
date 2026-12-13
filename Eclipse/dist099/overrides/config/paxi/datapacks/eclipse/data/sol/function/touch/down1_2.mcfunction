execute unless score @s step97 matches 3 run tellraw @s {"text":"Đọc chỉ dẫn và hoàn thành hai trạm trước.","color":"gold"}
execute if dimension sol:kim if score @s td matches 19.. if score @s depth97 matches 2 if score @s step97 matches 3 run function sol:shaft/pass1_2
execute if score @s depth97 matches 3.. run tellraw @s {"text":"Thang đã mở ở X3 Z−128.","color":"gold"}
