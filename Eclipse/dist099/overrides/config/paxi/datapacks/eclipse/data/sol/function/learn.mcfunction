scoreboard players set @s td 2
advancement grant @s only sol:q2
give @s minecraft:golden_apple 2
give @s minecraft:iron_chestplate
give @s minecraft:oak_planks 48
epicfight skill add @s guard epicfight:guard
epicfight skill add @s dodge epicfight:roll
epicfight skill add @s guard epicfight:parrying
function sol:seal0
tellraw @s {"text":"Kael • Đã tập Guard, Roll và Parrying. Nhấn phím dấu huyền dưới Esc để đổi thế chiến đấu. Nhận Áo Giáp Sắt, Táo Vàng và Ấn Sao Thủy.","color":"gold"}
