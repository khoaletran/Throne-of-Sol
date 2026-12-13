execute if dimension minecraft:overworld if score @s td matches 75 run function sol:read7_0
execute if score @s td matches 76.. run tellraw @s {"text":"Mở dòng nước trước mùa gieo.","color":"gold"}
execute if score @s td matches ..74 run tellraw @s {"text":"Còn thiếu lời phía trước.","color":"gold"}
