summon cataclysm:ender_guardian ~ ~1 ~ {Tags:["keyboss3"],PersistenceRequired:1b}
execute as @e[tag=keyboss3,limit=1] run attribute @s minecraft:generic.max_health modifier add sol:sentinel -0.48 add_multiplied_total
execute as @e[tag=keyboss3,limit=1] store result entity @s Health float 0.01 run attribute @s minecraft:generic.max_health get 100
tellraw @s {"text":"Kẻ giữ ấn • Ender Guardian — Hạ gục rồi chạm lại bệ.","color":"gold"}
tellraw @s {"text":"Ender Guardian • Không gian quanh tháp đã bị niêm phong. Kẻ xâm nhập không được phép nghe tên thật!","color":"gold"}
