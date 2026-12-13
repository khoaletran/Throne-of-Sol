tag @s add reinforced
execute as @a[distance=..48] run tellraw @s {"text":"Vòng vây • Viện binh đến từ hai cánh!","color":"gold"}
summon minecraft:shulker ~-13 ~1 ~3 {Tags:["cohort4"],Size:1,PersistenceRequired:1b}
summon minecraft:shulker ~13 ~1 ~3 {Tags:["cohort4"],Size:1,PersistenceRequired:1b}
execute as @a[distance=..64] run tellraw @s {"text":"Obsidilith • VÒNG CẮT SẬP XUỐNG! Phá nát mọi kẻ mang dấu Tu Viện!","color":"gold"}
