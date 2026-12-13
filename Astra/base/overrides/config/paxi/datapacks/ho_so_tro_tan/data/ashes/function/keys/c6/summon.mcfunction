execute if score @s hs_key matches 6 run return run tellraw @s {"text":"Chìa chương này đã ghi vào Sổ.","color":"yellow"}
execute unless predicate ashes:keys/c6 run return run tellraw @s {"text":"Phải đứng bên trong Hầm mỏ bỏ hoang ở Overworld. Dùng /trigger ho_so set 8 lấy bản đồ.","color":"yellow"}
execute if entity @e[type=minecraft:zombie,tag=hs_key_6,distance=..96] run return run tellraw @s {"text":"Boss giữ chìa đã xuất hiện quanh đây.","color":"yellow"}
summon minecraft:zombie ~ ~ ~ {Tags:["hs_key_6"],CustomName:"{\"text\":\"Kẻ Đục Hầm Lệch Trục\",\"color\":\"gold\"}",CustomNameVisible:1b,IsBaby:0b,PersistenceRequired:1b,Health:96.0f,HandItems:[{id:"minecraft:iron_shovel",count:1},{}],HandDropChances:[0.0f,0.0f],attributes:[{id:"minecraft:generic.max_health",base:96.0d},{id:"minecraft:generic.attack_damage",base:8.0d},{id:"minecraft:generic.follow_range",base:32.0d}]}
tellraw @s {"text":"Kẻ Đục Hầm Lệch Trục đã xuất hiện. Hạ đúng kẻ mang tên vàng để lấy chìa.","color":"gold"}
