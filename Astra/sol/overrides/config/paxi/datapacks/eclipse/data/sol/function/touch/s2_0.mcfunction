execute if dimension sol:hoa if score @s td matches 25 run function sol:read2_0
execute if score @s td matches 26.. run tellraw @s {"text":"Chạm máy khoan cạnh bia giếng sau khi đọc đủ ba dấu.","color":"gold"}
execute if score @s td matches ..24 run tellraw @s {"text":"Còn thiếu lời phía trước.","color":"gold"}
