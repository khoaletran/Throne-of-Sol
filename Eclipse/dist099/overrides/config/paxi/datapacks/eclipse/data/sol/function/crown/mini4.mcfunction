summon cataclysm:ancient_remnant ~ ~1 ~ {has_necklace:1b,Tags:["keyboss4"],PersistenceRequired:1b}
execute as @e[tag=keyboss4,limit=1] run attribute @s minecraft:generic.max_health modifier add sol:sentinel -0.48 add_multiplied_total
execute as @e[tag=keyboss4,limit=1] store result entity @s Health float 0.01 run attribute @s minecraft:generic.max_health get 100
tellraw @s {"text":"Kẻ giữ ấn • Ancient Remnant — Hạ gục rồi chạm lại bệ.","color":"gold"}
tellraw @s {"text":"Ancient Remnant • Xương cốt của thời đại cũ không chấp nhận kẻ phục vụ lửa giả!","color":"gold"}
