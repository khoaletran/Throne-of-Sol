execute if score @s hs_key matches 4 run return run tellraw @s {"text":"Chìa chương này đã ghi vào Sổ.","color":"yellow"}
execute unless predicate ashes:keys/c4 run return run tellraw @s {"text":"Phải đứng bên trong Đền rừng ở Overworld. Dùng /trigger ho_so set 8 lấy bản đồ.","color":"yellow"}
execute if entity @e[type=minecraft:vindicator,tag=hs_key_4,distance=..96] run return run tellraw @s {"text":"Boss giữ chìa đã xuất hiện quanh đây.","color":"yellow"}
summon minecraft:vindicator ~ ~ ~ {Tags:["hs_key_4"],CustomName:"{\"text\":\"Kẻ Giữ Đuốc Xanh\",\"color\":\"gold\"}",CustomNameVisible:1b,IsBaby:0b,PersistenceRequired:1b,Health:72.0f,HandItems:[{id:"minecraft:iron_axe",count:1},{}],HandDropChances:[0.0f,0.0f],attributes:[{id:"minecraft:generic.max_health",base:72.0d},{id:"minecraft:generic.attack_damage",base:7.0d},{id:"minecraft:generic.follow_range",base:32.0d}]}
tellraw @s {"text":"Kẻ Giữ Đuốc Xanh đã xuất hiện. Hạ đúng kẻ mang tên vàng để lấy chìa.","color":"gold"}
