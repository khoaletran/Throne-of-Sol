tag @s add reinforced
execute as @a[distance=..48] run tellraw @s {"text":"Vòng vây • Viện binh đến từ hai cánh!","color":"gold"}
summon minecraft:breeze ~-13 ~1 ~3 {Tags:["cohort3"],Size:1,PersistenceRequired:1b}
summon minecraft:breeze ~13 ~1 ~3 {Tags:["cohort3"],Size:1,PersistenceRequired:1b}
execute as @a[distance=..64] run tellraw @s {"text":"Night Lich • GIÓ BÃO TỤ LẠI! Để ta xem ngươi mang lửa của hắn chạy được bao xa!","color":"gold"}
