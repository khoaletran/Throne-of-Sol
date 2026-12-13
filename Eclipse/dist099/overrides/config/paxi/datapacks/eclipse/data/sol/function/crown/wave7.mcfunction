tag @s add reinforced
execute as @a[distance=..48] run tellraw @s {"text":"Vòng vây • Viện binh đến từ hai cánh!","color":"gold"}
summon minecraft:cave_spider ~-13 ~1 ~3 {Tags:["cohort7"],Size:1,PersistenceRequired:1b}
summon minecraft:cave_spider ~13 ~1 ~3 {Tags:["cohort7"],Size:1,PersistenceRequired:1b}
execute as @a[distance=..64] run tellraw @s {"text":"Đóa Hoa Ký Sinh phát ra tiếng rít chói tai — đàn nhện rễ tràn ra từ hai cánh!","color":"gold"}
