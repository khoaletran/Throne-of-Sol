execute unless score @s step97 matches 2 run tellraw @s {"text":"Đọc chỉ dẫn và hoàn thành hai trạm trước.","color":"gold"}
execute if dimension sol:hai if score @s td matches 69.. if score @s depth97 matches 0 if score @s step97 matches 2 run function sol:shaft/pass6_0
execute if score @s depth97 matches 1.. run tellraw @s {"text":"Thang đã mở ở X3 Z−128.","color":"gold"}
