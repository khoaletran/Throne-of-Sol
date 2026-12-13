execute if score @s hs_key matches 1 run return run tellraw @s {"text":"Chìa chương này đã ghi vào Sổ.","color":"yellow"}
execute unless predicate ashes:keys/c1 run return run tellraw @s {"text":"Phải đứng bên trong Vọng gác Pillager ở Overworld. Dùng /trigger ho_so set 8 lấy bản đồ.","color":"yellow"}
execute if entity @e[type=minecraft:pillager,tag=hs_key_1,distance=..96] run return run tellraw @s {"text":"Boss giữ chìa đã xuất hiện quanh đây.","color":"yellow"}
summon minecraft:pillager ~ ~ ~ {Tags:["hs_key_1"],CustomName:"{\"text\":\"Đội Trưởng Vọng Gác\",\"color\":\"gold\"}",CustomNameVisible:1b,IsBaby:0b,PersistenceRequired:1b,Health:36.0f,HandItems:[{id:"minecraft:crossbow",count:1},{}],HandDropChances:[0.0f,0.0f],attributes:[{id:"minecraft:generic.max_health",base:36.0d},{id:"minecraft:generic.attack_damage",base:4.0d},{id:"minecraft:generic.follow_range",base:32.0d}]}
tellraw @s {"text":"Đội Trưởng Vọng Gác đã xuất hiện. Hạ đúng kẻ mang tên vàng để lấy chìa.","color":"gold"}
