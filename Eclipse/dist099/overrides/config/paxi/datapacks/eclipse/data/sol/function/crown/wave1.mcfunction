tag @s add reinforced
execute as @a[distance=..48] run tellraw @s {"text":"Vòng vây • Viện binh đến từ hai cánh!","color":"gold"}
summon minecraft:magma_cube ~-13 ~1 ~3 {Tags:["cohort1"],Size:1,PersistenceRequired:1b}
summon minecraft:magma_cube ~13 ~1 ~3 {Tags:["cohort1"],Size:1,PersistenceRequired:1b}
