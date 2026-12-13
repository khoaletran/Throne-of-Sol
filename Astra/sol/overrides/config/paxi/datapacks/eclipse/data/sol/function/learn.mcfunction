scoreboard players set @s td 2
advancement grant @s only sol:q2
give @s iron_sword
give @s iron_chestplate
give @s iron_pickaxe
give @s oak_planks 48
epicfight skill add @s guard epicfight:guard
epicfight skill add @s dodge epicfight:roll
epicfight skill add @s guard epicfight:parrying
function sol:seal0
tellraw @s {"text":"Đã tập Guard, Roll và Parrying. R đổi thế. Dùng ấn tay chính khi ở thế thường.","color":"gold"}
