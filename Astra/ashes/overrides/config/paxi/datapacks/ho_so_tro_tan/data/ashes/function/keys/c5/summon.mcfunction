execute if score @s hs_key matches 5 run return run tellraw @s {"text":"Chìa chương này đã ghi vào Sổ.","color":"yellow"}
execute unless predicate ashes:keys/c5 run return run tellraw @s {"text":"Phải đứng bên trong Lều tuyết ở Overworld. Dùng /trigger ho_so set 8 lấy bản đồ.","color":"yellow"}
execute if entity @e[type=minecraft:stray,tag=hs_key_5,distance=..96] run return run tellraw @s {"text":"Boss giữ chìa đã xuất hiện quanh đây.","color":"yellow"}
summon minecraft:stray ~ ~ ~ {Tags:["hs_key_5"],CustomName:"{\"text\":\"Thợ Săn Tuyết Vỡ\",\"color\":\"gold\"}",CustomNameVisible:1b,IsBaby:0b,PersistenceRequired:1b,Health:88.0f,HandItems:[{id:"minecraft:bow",count:1},{}],HandDropChances:[0.0f,0.0f],attributes:[{id:"minecraft:generic.max_health",base:88.0d},{id:"minecraft:generic.attack_damage",base:7.0d},{id:"minecraft:generic.follow_range",base:32.0d}]}
tellraw @s {"text":"Thợ Săn Tuyết Vỡ đã xuất hiện. Hạ đúng kẻ mang tên vàng để lấy chìa.","color":"gold"}
