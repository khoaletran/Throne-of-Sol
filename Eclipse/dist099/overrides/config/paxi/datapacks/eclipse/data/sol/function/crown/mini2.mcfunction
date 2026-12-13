summon awakened:varkos ~ ~1 ~ {Tags:["keyboss2"],PersistenceRequired:1b}
execute as @e[tag=keyboss2,limit=1] run attribute @s minecraft:generic.max_health modifier add sol:sentinel -0.48 add_multiplied_total
execute as @e[tag=keyboss2,limit=1] store result entity @s Health float 0.01 run attribute @s minecraft:generic.max_health get 100
tellraw @s {"text":"Kẻ giữ ấn • Varkos — Hạ gục rồi chạm lại bệ.","color":"gold"}
tellraw @s {"text":"Varkos • Gió đỏ đã che mắt ngươi rồi, lữ hành. Bước qua xác ta nếu muốn chạm vào Thiết Giáp!","color":"gold"}
