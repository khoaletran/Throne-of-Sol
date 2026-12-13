execute if dimension sol:hoa if score @s td matches 26 run function sol:read2_1
execute if score @s td matches 27.. run tellraw @s {"text":"Bão đến từ đông, theo cờ trắng rồi cờ đỏ.","color":"gold"}
execute if score @s td matches ..25 run tellraw @s {"text":"Còn thiếu lời phía trước.","color":"gold"}
