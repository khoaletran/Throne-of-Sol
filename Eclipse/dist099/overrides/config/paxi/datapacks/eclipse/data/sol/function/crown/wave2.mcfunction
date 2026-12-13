tag @s add reinforced
execute as @a[distance=..48] run tellraw @s {"text":"Vòng vây • Viện binh đến từ hai cánh!","color":"gold"}
summon minecraft:husk ~-13 ~1 ~3 {Tags:["cohort2"],Size:1,PersistenceRequired:1b}
summon minecraft:husk ~13 ~1 ~3 {Tags:["cohort2"],Size:1,PersistenceRequired:1b}
