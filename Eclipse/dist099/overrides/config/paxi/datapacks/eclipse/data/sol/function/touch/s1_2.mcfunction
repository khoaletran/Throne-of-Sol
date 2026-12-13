execute if dimension sol:kim if score @s td matches 17 run function sol:read1_2
execute if score @s td matches 18.. run tellraw @s {"text":"Xả đúng lúc đủ hai vạch.","color":"gold"}
execute if score @s td matches ..16 run tellraw @s {"text":"Còn thiếu lời phía trước.","color":"gold"}
