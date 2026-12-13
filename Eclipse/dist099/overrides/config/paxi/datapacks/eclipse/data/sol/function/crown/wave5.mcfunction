tag @s add reinforced
execute as @a[distance=..48] run tellraw @s {"text":"Vòng vây • Viện binh đến từ hai cánh!","color":"gold"}
summon minecraft:stray ~-13 ~1 ~3 {Tags:["cohort5"],Size:1,PersistenceRequired:1b}
summon minecraft:stray ~13 ~1 ~3 {Tags:["cohort5"],Size:1,PersistenceRequired:1b}
execute as @a[distance=..64] run tellraw @s {"text":"Frostmaw • ĐÊM CỰC NUỐT CHỬNG TẤT CẢ! Cung thủ, khóa chặt hắn lại!","color":"gold"}
