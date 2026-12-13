summon cataclysm:maledictus ~ ~1 ~ {Tags:["keyboss5"],PersistenceRequired:1b}
execute as @e[tag=keyboss5,limit=1] run attribute @s minecraft:generic.max_health modifier add sol:sentinel -0.48 add_multiplied_total
execute as @e[tag=keyboss5,limit=1] store result entity @s Health float 0.01 run attribute @s minecraft:generic.max_health get 100
tellraw @s {"text":"Kẻ giữ ấn • Maledictus — Hạ gục rồi chạm lại bệ.","color":"gold"}
tellraw @s {"text":"Maledictus • Lưỡi giáo này từng bảo vệ cực quang. Nay kẻ ngồi trên ngai lửa bắt ta đứng canh cửa cho hắn!","color":"gold"}
