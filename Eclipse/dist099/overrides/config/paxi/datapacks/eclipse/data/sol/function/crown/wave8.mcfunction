tag @s add reinforced
execute as @a[distance=..48] run tellraw @s {"text":"Vòng vây • Viện binh đến từ hai cánh!","color":"gold"}
summon mowziesmobs:umvuthana_raptor ~-13 ~1 ~3 {Tags:["cohort8"],Size:1,PersistenceRequired:1b}
summon mowziesmobs:umvuthana_raptor ~13 ~1 ~3 {Tags:["cohort8"],Size:1,PersistenceRequired:1b}
execute as @a[distance=..64] run tellraw @s {"text":"Sol-Aureon • KHÔNG! TA KHÔNG THỂ TẮT! TƯ TẾ, DÂNG LỬA LÊN! HỘ VỆ HAI CÁNH, XÉ XÁC KẺ PHẢN BỘI!","color":"gold"}
