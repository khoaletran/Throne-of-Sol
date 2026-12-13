tag @s add reinforced
execute as @a[distance=..48] run tellraw @s {"text":"Vòng vây • Viện binh đến từ hai cánh!","color":"gold"}
summon mowziesmobs:umvuthana_raptor ~-13 ~1 ~3 {Tags:["cohort8"],Size:1,PersistenceRequired:1b}
summon mowziesmobs:umvuthana_raptor ~13 ~1 ~3 {Tags:["cohort8"],Size:1,PersistenceRequired:1b}
