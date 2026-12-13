execute if dimension sol:thuy if score @s td matches 6 run function sol:read0_1
execute if score @s td matches 7.. run tellraw @s {"text":"Mỗi gương cần quay hai nấc.","color":"gold"}
execute if score @s td matches ..5 run tellraw @s {"text":"Còn thiếu lời phía trước.","color":"gold"}
