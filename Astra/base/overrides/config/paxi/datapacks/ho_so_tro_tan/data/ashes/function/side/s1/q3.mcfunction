execute unless score @s hs_side1 matches 1 run tellraw @s {"text":"Hãy đọc lời dẫn trong đúng di tích trước khi chọn.","color":"gray"}
execute if score @s hs_side1 matches 1 run tellraw @s {"text":"Chưa khớp với lời khắc. Đọc lại ngoại truyện.","color":"red"}
