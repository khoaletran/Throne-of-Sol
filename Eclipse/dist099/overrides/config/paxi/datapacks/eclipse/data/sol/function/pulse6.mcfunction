scoreboard players add #phase6 bell 1
execute store result score @s bell run data get entity @s Health 1
execute if score #phase6 bell matches 70 run particle minecraft:cloud ~ ~1 ~ 5 1 5 0.2 80
execute if score #phase6 bell matches 104 run effect give @a[distance=6..22,gamemode=survival] levitation 1 0 true
execute if score #phase6 bell matches 70 run playsound minecraft:block.bell.use master @a[distance=..46] ~ ~ ~ 4 0.6
execute if score #phase6 bell matches 70 run title @a[distance=..46] actionbar {"text":"Sóng ngầm • Rời vòng 4 m!","color":"red"}
execute if score #phase6 bell matches 70 run execute if score @s bell matches ..290 at @a[distance=..45] run summon marker ~ ~ ~ {Tags:["lane6"]}
execute if score #phase6 bell matches 70..103 run execute at @e[tag=lane6,distance=..90] positioned ~-9 ~ ~-9 run particle minecraft:soul_fire_flame ~ ~0.4 ~ 0.7 0.2 0.7 0.01 6
execute if score #phase6 bell matches 104 run execute at @e[tag=lane6,distance=..90] positioned ~-9 ~ ~-9 as @a[distance=..2.25,gamemode=survival] run damage @s 4 minecraft:magic
execute if score #phase6 bell matches 70..103 run execute at @e[tag=lane6,distance=..90] positioned ~-6 ~ ~-6 run particle minecraft:soul_fire_flame ~ ~0.4 ~ 0.7 0.2 0.7 0.01 6
execute if score #phase6 bell matches 104 run execute at @e[tag=lane6,distance=..90] positioned ~-6 ~ ~-6 as @a[distance=..2.25,gamemode=survival] run damage @s 4 minecraft:magic
execute if score #phase6 bell matches 70..103 run execute at @e[tag=lane6,distance=..90] positioned ~-3 ~ ~-3 run particle minecraft:soul_fire_flame ~ ~0.4 ~ 0.7 0.2 0.7 0.01 6
execute if score #phase6 bell matches 104 run execute at @e[tag=lane6,distance=..90] positioned ~-3 ~ ~-3 as @a[distance=..2.25,gamemode=survival] run damage @s 4 minecraft:magic
execute if score #phase6 bell matches 70..103 run execute at @e[tag=lane6,distance=..90] positioned ~3 ~ ~3 run particle minecraft:soul_fire_flame ~ ~0.4 ~ 0.7 0.2 0.7 0.01 6
execute if score #phase6 bell matches 104 run execute at @e[tag=lane6,distance=..90] positioned ~3 ~ ~3 as @a[distance=..2.25,gamemode=survival] run damage @s 4 minecraft:magic
execute if score #phase6 bell matches 70..103 run execute at @e[tag=lane6,distance=..90] positioned ~6 ~ ~6 run particle minecraft:soul_fire_flame ~ ~0.4 ~ 0.7 0.2 0.7 0.01 6
execute if score #phase6 bell matches 104 run execute at @e[tag=lane6,distance=..90] positioned ~6 ~ ~6 as @a[distance=..2.25,gamemode=survival] run damage @s 4 minecraft:magic
execute if score #phase6 bell matches 70..103 run execute at @e[tag=lane6,distance=..90] positioned ~9 ~ ~9 run particle minecraft:soul_fire_flame ~ ~0.4 ~ 0.7 0.2 0.7 0.01 6
execute if score #phase6 bell matches 104 run execute at @e[tag=lane6,distance=..90] positioned ~9 ~ ~9 as @a[distance=..2.25,gamemode=survival] run damage @s 4 minecraft:magic
execute if score #phase6 bell matches 104 run kill @e[tag=lane6]
execute if score #phase6 bell matches 70 run execute at @a[distance=..45] run summon marker ~ ~ ~ {Tags:["hot6"]}
execute if score #phase6 bell matches 70..103 run execute at @e[tag=hot6,distance=..90] run particle reverse_portal ~4.00 ~0.25 ~0.00 0.12 0.3 0.12 0.02 2
execute if score #phase6 bell matches 70..103 run execute at @e[tag=hot6,distance=..90] run particle reverse_portal ~3.46 ~0.25 ~2.00 0.12 0.3 0.12 0.02 2
execute if score #phase6 bell matches 70..103 run execute at @e[tag=hot6,distance=..90] run particle reverse_portal ~2.00 ~0.25 ~3.46 0.12 0.3 0.12 0.02 2
execute if score #phase6 bell matches 70..103 run execute at @e[tag=hot6,distance=..90] run particle reverse_portal ~0.00 ~0.25 ~4.00 0.12 0.3 0.12 0.02 2
execute if score #phase6 bell matches 70..103 run execute at @e[tag=hot6,distance=..90] run particle reverse_portal ~-2.00 ~0.25 ~3.46 0.12 0.3 0.12 0.02 2
execute if score #phase6 bell matches 70..103 run execute at @e[tag=hot6,distance=..90] run particle reverse_portal ~-3.46 ~0.25 ~2.00 0.12 0.3 0.12 0.02 2
execute if score #phase6 bell matches 70..103 run execute at @e[tag=hot6,distance=..90] run particle reverse_portal ~-4.00 ~0.25 ~0.00 0.12 0.3 0.12 0.02 2
execute if score #phase6 bell matches 70..103 run execute at @e[tag=hot6,distance=..90] run particle reverse_portal ~-3.46 ~0.25 ~-2.00 0.12 0.3 0.12 0.02 2
execute if score #phase6 bell matches 70..103 run execute at @e[tag=hot6,distance=..90] run particle reverse_portal ~-2.00 ~0.25 ~-3.46 0.12 0.3 0.12 0.02 2
execute if score #phase6 bell matches 70..103 run execute at @e[tag=hot6,distance=..90] run particle reverse_portal ~-0.00 ~0.25 ~-4.00 0.12 0.3 0.12 0.02 2
execute if score #phase6 bell matches 70..103 run execute at @e[tag=hot6,distance=..90] run particle reverse_portal ~2.00 ~0.25 ~-3.46 0.12 0.3 0.12 0.02 2
execute if score #phase6 bell matches 70..103 run execute at @e[tag=hot6,distance=..90] run particle reverse_portal ~3.46 ~0.25 ~-2.00 0.12 0.3 0.12 0.02 2
execute if score #phase6 bell matches 104 run execute at @e[tag=hot6,distance=..90] as @a[distance=..4,gamemode=survival] run damage @s 7 minecraft:magic
execute if score #phase6 bell matches 104 run kill @e[tag=hot6]
execute if score #phase6 bell matches 105 run execute if score @s bell matches ..290 run scoreboard players set #phase6 bell 38
execute if score #phase6 bell matches 106.. run scoreboard players set #phase6 bell 0
execute if score @s bell matches 1..290 unless entity @s[tag=reinforced] at @e[tag=court6,limit=1] run function sol:crown/wave6
