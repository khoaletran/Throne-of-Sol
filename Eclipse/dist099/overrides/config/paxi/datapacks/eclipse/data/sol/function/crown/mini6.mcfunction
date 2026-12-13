summon awakened:leviathan ~ ~1 ~ {Tags:["keyboss6"],PersistenceRequired:1b}
execute as @e[tag=keyboss6,limit=1] run attribute @s minecraft:generic.max_health modifier add sol:sentinel -0.48 add_multiplied_total
execute as @e[tag=keyboss6,limit=1] store result entity @s Health float 0.01 run attribute @s minecraft:generic.max_health get 100
tellraw @s {"text":"Kẻ giữ ấn • Leviathan — Hạ gục rồi chạm lại bệ.","color":"gold"}
tellraw @s {"text":"Leviathan • Kẻ ngồi trên ngai lửa đã khóa đáy biển này bằng chính xác thân ta! Phá vỡ ta đi, nếu ngươi thực sự muốn cứu phần còn lại!","color":"gold"}
