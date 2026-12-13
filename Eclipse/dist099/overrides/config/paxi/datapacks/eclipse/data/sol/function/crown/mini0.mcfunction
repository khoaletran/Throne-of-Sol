summon awakened:overseer ~ ~1 ~ {Tags:["keyboss0"],PersistenceRequired:1b}
execute as @e[tag=keyboss0,limit=1] run attribute @s minecraft:generic.max_health modifier add sol:sentinel -0.48 add_multiplied_total
execute as @e[tag=keyboss0,limit=1] store result entity @s Health float 0.01 run attribute @s minecraft:generic.max_health get 100
tellraw @s {"text":"Kẻ giữ ấn • Overseer — Hạ gục rồi chạm lại bệ.","color":"gold"}
tellraw @s {"text":"Overseer • Kẻ mang ấn Tu Viện... Lệnh khắc mới: giữ chặt cửa lò, không cho bất kỳ tiếng chuông nào lọt ra ngoài!","color":"gold"}
