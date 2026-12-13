summon cataclysm:netherite_monstrosity ~ ~1 ~ {Tags:["keyboss1"],PersistenceRequired:1b}
execute as @e[tag=keyboss1,limit=1] run attribute @s minecraft:generic.max_health modifier add sol:sentinel -0.48 add_multiplied_total
execute as @e[tag=keyboss1,limit=1] store result entity @s Health float 0.01 run attribute @s minecraft:generic.max_health get 100
tellraw @s {"text":"Kẻ giữ ấn • Netherite Monstrosity — Hạ gục rồi chạm lại bệ.","color":"gold"}
tellraw @s {"text":"Netherite Monstrosity • Hầm sâu đã khóa! Lệnh từ trên cao: nghiền nát kẻ xuống đáy!","color":"gold"}
