execute unless score @s step97 matches 3 run tellraw @s {"text":"Đọc chỉ dẫn và hoàn thành hai trạm trước.","color":"gold"}
execute if dimension sol:hai if score @s td matches 69.. if score @s depth97 matches 1 if score @s step97 matches 3 run function sol:shaft/pass6_1
execute if score @s depth97 matches 2.. run tellraw @s {"text":"Thang đã mở ở X-3 Z−128.","color":"gold"}
