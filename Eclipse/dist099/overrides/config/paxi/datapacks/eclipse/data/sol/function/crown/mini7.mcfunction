summon awakened:arbiter ~ ~1 ~ {Tags:["keyboss7"],PersistenceRequired:1b}
execute as @e[tag=keyboss7,limit=1] run attribute @s minecraft:generic.max_health modifier add sol:sentinel -0.48 add_multiplied_total
execute as @e[tag=keyboss7,limit=1] store result entity @s Health float 0.01 run attribute @s minecraft:generic.max_health get 100
tellraw @s {"text":"Kẻ giữ ấn • Arbiter — Hạ gục rồi chạm lại bệ.","color":"gold"}
tellraw @s {"text":"Arbiter • Ta là lưỡi gươm cuối cùng mà Sol-Aureon cài vào Trái Đất! Ngươi đã đi quá giới hạn của một con cờ — nộp bảy Huy Hiệu lại đây!","color":"gold"}
