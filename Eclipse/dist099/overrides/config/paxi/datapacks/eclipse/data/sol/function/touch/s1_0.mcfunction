execute if dimension sol:kim if score @s td matches 15 run function sol:read1_0
execute if score @s td matches 16.. run tellraw @s {"text":"Nối ống trước khi nạp lọc.","color":"gold"}
execute if score @s td matches ..14 run tellraw @s {"text":"Còn thiếu lời phía trước.","color":"gold"}
