execute if score @s hs_key matches 3 run return run tellraw @s {"text":"Chìa chương này đã ghi vào Sổ.","color":"yellow"}
execute unless predicate ashes:keys/c3 run return run tellraw @s {"text":"Phải đứng bên trong Đền sa mạc ở Overworld. Dùng /trigger ho_so set 8 lấy bản đồ.","color":"yellow"}
execute if entity @e[type=minecraft:husk,tag=hs_key_3,distance=..96] run return run tellraw @s {"text":"Boss giữ chìa đã xuất hiện quanh đây.","color":"yellow"}
summon minecraft:husk ~ ~ ~ {Tags:["hs_key_3"],CustomName:"{\"text\":\"Vua Cát Trắng\",\"color\":\"gold\"}",CustomNameVisible:1b,IsBaby:0b,PersistenceRequired:1b,Health:65.0f,HandItems:[{id:"minecraft:stone_sword",count:1},{}],HandDropChances:[0.0f,0.0f],attributes:[{id:"minecraft:generic.max_health",base:65.0d},{id:"minecraft:generic.attack_damage",base:6.0d},{id:"minecraft:generic.follow_range",base:32.0d}]}
tellraw @s {"text":"Vua Cát Trắng đã xuất hiện. Hạ đúng kẻ mang tên vàng để lấy chìa.","color":"gold"}
