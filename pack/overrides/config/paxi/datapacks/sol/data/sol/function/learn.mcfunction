scoreboard players set @s td 2
advancement grant @s only sol:q1
give @s iron_sword
give @s iron_chestplate
give @s iron_pickaxe
give @s oak_planks 48
give @s epicfight:skillbook[epicfight:skill="epicfight:guard"]
give @s epicfight:skillbook[epicfight:skill="epicfight:roll"]
give @s epicfight:skillbook[epicfight:skill="epicfight:parrying"]
function sol:seal
tellraw @s {"text": "Đọc sách kỹ năng. Cầm ấn tay chính rồi nhấp phải.", "color": "gold"}
