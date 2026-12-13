execute if score @s hs_key matches 8 run return run tellraw @s {"text":"Chìa chương này đã ghi vào Sổ.","color":"yellow"}
execute unless predicate ashes:keys/c8 run return run tellraw @s {"text":"Phải đứng bên trong Vọng gác Pillager ở Overworld. Dùng /trigger ho_so set 8 lấy bản đồ.","color":"yellow"}
execute if entity @e[type=minecraft:ravager,tag=hs_key_8,distance=..96] run return run tellraw @s {"text":"Boss giữ chìa đã xuất hiện quanh đây.","color":"yellow"}
summon minecraft:ravager ~ ~ ~ {Tags:["hs_key_8"],CustomName:"{\"text\":\"Quái Thú Giữ Vành\",\"color\":\"gold\"}",CustomNameVisible:1b,IsBaby:0b,PersistenceRequired:1b,Health:120.0f,attributes:[{id:"minecraft:generic.max_health",base:120.0d},{id:"minecraft:generic.attack_damage",base:9.0d},{id:"minecraft:generic.follow_range",base:32.0d}]}
tellraw @s {"text":"Quái Thú Giữ Vành đã xuất hiện. Hạ đúng kẻ mang tên vàng để lấy chìa.","color":"gold"}
