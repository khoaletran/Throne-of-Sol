summon cataclysm:ignis ~ ~1 ~ {Tags:["keyboss8"],PersistenceRequired:1b}
execute as @e[tag=keyboss8,limit=1] run attribute @s minecraft:generic.max_health modifier add sol:sentinel -0.48 add_multiplied_total
execute as @e[tag=keyboss8,limit=1] store result entity @s Health float 0.01 run attribute @s minecraft:generic.max_health get 100
tellraw @s {"text":"Kẻ giữ ấn • Ignis — Hạ gục rồi chạm lại bệ.","color":"gold"}
tellraw @s {"text":"Ignis • Ngươi bước tới tận bậc ngai mà vẫn mang theo tám chiếc chuông sao? Qua xác ta trước — lửa của Sol-Aureon không được phép tắt!","color":"gold"}
