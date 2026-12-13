execute if score @s td matches ..7 run tellraw @s {"text": "Thiếu dấu. Hãy xem sổ, khuôn và giếng.", "color": "gold"}
execute if dimension sol:thuy if score @s td matches 8..9 unless entity @e[tag=keeper,distance=..90] run tellraw @s {"text": "Âm rỗng. Kim loại ấy đã treo lúc rót vàng chưa?", "color": "gold"}
