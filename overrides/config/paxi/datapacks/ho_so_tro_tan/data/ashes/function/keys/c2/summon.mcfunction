execute if score @s hs_key matches 2 run return run tellraw @s {"text":"Chìa chương này đã ghi vào Sổ.","color":"yellow"}
execute unless predicate ashes:keys/c2 run return run tellraw @s {"text":"Phải đứng bên trong Tàn tích dưới nước ở Overworld. Dùng /trigger ho_so set 8 lấy bản đồ.","color":"yellow"}
execute if entity @e[type=minecraft:drowned,tag=hs_key_2,distance=..96] run return run tellraw @s {"text":"Boss giữ chìa đã xuất hiện quanh đây.","color":"yellow"}
summon minecraft:drowned ~ ~ ~ {Tags:["hs_key_2"],CustomName:"{\"text\":\"Kẻ Chìm Trong Muối\",\"color\":\"gold\"}",CustomNameVisible:1b,IsBaby:0b,PersistenceRequired:1b,Health:52.0f,HandItems:[{id:"minecraft:trident",count:1},{}],HandDropChances:[0.0f,0.0f],attributes:[{id:"minecraft:generic.max_health",base:52.0d},{id:"minecraft:generic.attack_damage",base:5.0d},{id:"minecraft:generic.follow_range",base:32.0d}]}
tellraw @s {"text":"Kẻ Chìm Trong Muối đã xuất hiện. Hạ đúng kẻ mang tên vàng để lấy chìa.","color":"gold"}
