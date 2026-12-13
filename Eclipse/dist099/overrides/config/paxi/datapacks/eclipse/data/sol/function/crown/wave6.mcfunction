tag @s add reinforced
execute as @a[distance=..48] run tellraw @s {"text":"Vòng vây • Viện binh đến từ hai cánh!","color":"gold"}
summon cataclysm:deepling ~-13 ~1 ~3 {Tags:["cohort6"],Size:1,PersistenceRequired:1b}
summon cataclysm:deepling ~13 ~1 ~3 {Tags:["cohort6"],Size:1,PersistenceRequired:1b}
execute as @a[distance=..64] run tellraw @s {"text":"Scylla • KHÁ LẮM! Vậy chịu nốt cơn thịnh nộ của biển sâu đi!","color":"gold"}
