execute if dimension sol:kim if score @s td matches 16 run function sol:read1_1
execute if score @s td matches 17.. run tellraw @s {"text":"Nạp lọc hai lần, áp suất tăng mỗi lần.","color":"gold"}
execute if score @s td matches ..15 run tellraw @s {"text":"Còn thiếu lời phía trước.","color":"gold"}
