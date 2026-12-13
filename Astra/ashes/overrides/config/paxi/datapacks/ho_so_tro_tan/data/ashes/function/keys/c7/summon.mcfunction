execute if score @s hs_key matches 7 run return run tellraw @s {"text":"Chìa chương này đã ghi vào Sổ.","color":"yellow"}
execute unless predicate ashes:keys/c7 run return run tellraw @s {"text":"Phải đứng bên trong Dinh thự rừng ở Overworld. Dùng /trigger ho_so set 8 lấy bản đồ.","color":"yellow"}
execute if entity @e[type=minecraft:illusioner,tag=hs_key_7,distance=..96] run return run tellraw @s {"text":"Boss giữ chìa đã xuất hiện quanh đây.","color":"yellow"}
summon minecraft:illusioner ~ ~ ~ {Tags:["hs_key_7"],CustomName:"{\"text\":\"Kẻ Gieo Ảo Âm\",\"color\":\"gold\"}",CustomNameVisible:1b,IsBaby:0b,PersistenceRequired:1b,Health:105.0f,HandItems:[{id:"minecraft:bow",count:1},{}],HandDropChances:[0.0f,0.0f],attributes:[{id:"minecraft:generic.max_health",base:105.0d},{id:"minecraft:generic.attack_damage",base:8.0d},{id:"minecraft:generic.follow_range",base:32.0d}]}
tellraw @s {"text":"Kẻ Gieo Ảo Âm đã xuất hiện. Hạ đúng kẻ mang tên vàng để lấy chìa.","color":"gold"}
