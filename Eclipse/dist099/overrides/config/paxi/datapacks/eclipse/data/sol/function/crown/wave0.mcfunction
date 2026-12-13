tag @s add reinforced
execute as @a[distance=..48] run tellraw @s {"text":"Vòng vây • Viện binh đến từ hai cánh!","color":"gold"}
summon cataclysm:the_watcher ~-13 ~1 ~3 {Tags:["cohort0"],Size:1,PersistenceRequired:1b}
summon cataclysm:the_watcher ~13 ~1 ~3 {Tags:["cohort0"],Size:1,PersistenceRequired:1b}
execute as @a[distance=..64] run tellraw @s {"text":"Harbinger • CẢNH BÁO QUÁ NHIỆT! Kích hoạt hộ vệ hai cánh — thiêu sạch vệt chân!","color":"gold"}
