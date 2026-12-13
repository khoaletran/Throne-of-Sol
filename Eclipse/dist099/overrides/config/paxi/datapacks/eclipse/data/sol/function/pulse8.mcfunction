scoreboard players add #phase8 bell 1
execute store result score @s bell run data get entity @s Health 1
execute if score #phase8 bell matches 60 run playsound minecraft:block.bell.use master @a[distance=..46] ~ ~ ~ 4 0.6
execute if score #phase8 bell matches 60 run title @a[distance=..46] actionbar {"text":"Thiêu nhật • Rời vòng 5 m!","color":"red"}
execute if score #phase8 bell matches 60 run execute if score @s bell matches ..416 at @a[distance=..45] run summon marker ~ ~ ~ {Tags:["lane8"]}
execute if score #phase8 bell matches 60..91 run execute at @e[tag=lane8,distance=..90] positioned ~-9 ~ ~0 run particle minecraft:soul_fire_flame ~ ~0.4 ~ 0.7 0.2 0.7 0.01 6
execute if score #phase8 bell matches 92 run execute at @e[tag=lane8,distance=..90] positioned ~-9 ~ ~0 as @a[distance=..2.25,gamemode=survival] run damage @s 4 minecraft:magic
execute if score #phase8 bell matches 60..91 run execute at @e[tag=lane8,distance=..90] positioned ~-6 ~ ~0 run particle minecraft:soul_fire_flame ~ ~0.4 ~ 0.7 0.2 0.7 0.01 6
execute if score #phase8 bell matches 92 run execute at @e[tag=lane8,distance=..90] positioned ~-6 ~ ~0 as @a[distance=..2.25,gamemode=survival] run damage @s 4 minecraft:magic
execute if score #phase8 bell matches 60..91 run execute at @e[tag=lane8,distance=..90] positioned ~-3 ~ ~0 run particle minecraft:soul_fire_flame ~ ~0.4 ~ 0.7 0.2 0.7 0.01 6
execute if score #phase8 bell matches 92 run execute at @e[tag=lane8,distance=..90] positioned ~-3 ~ ~0 as @a[distance=..2.25,gamemode=survival] run damage @s 4 minecraft:magic
execute if score #phase8 bell matches 60..91 run execute at @e[tag=lane8,distance=..90] positioned ~3 ~ ~0 run particle minecraft:soul_fire_flame ~ ~0.4 ~ 0.7 0.2 0.7 0.01 6
execute if score #phase8 bell matches 92 run execute at @e[tag=lane8,distance=..90] positioned ~3 ~ ~0 as @a[distance=..2.25,gamemode=survival] run damage @s 4 minecraft:magic
execute if score #phase8 bell matches 60..91 run execute at @e[tag=lane8,distance=..90] positioned ~6 ~ ~0 run particle minecraft:soul_fire_flame ~ ~0.4 ~ 0.7 0.2 0.7 0.01 6
execute if score #phase8 bell matches 92 run execute at @e[tag=lane8,distance=..90] positioned ~6 ~ ~0 as @a[distance=..2.25,gamemode=survival] run damage @s 4 minecraft:magic
execute if score #phase8 bell matches 60..91 run execute at @e[tag=lane8,distance=..90] positioned ~9 ~ ~0 run particle minecraft:soul_fire_flame ~ ~0.4 ~ 0.7 0.2 0.7 0.01 6
execute if score #phase8 bell matches 92 run execute at @e[tag=lane8,distance=..90] positioned ~9 ~ ~0 as @a[distance=..2.25,gamemode=survival] run damage @s 4 minecraft:magic
execute if score #phase8 bell matches 92 run kill @e[tag=lane8]
execute if score #phase8 bell matches 60 run execute at @a[distance=..45] run summon marker ~ ~ ~ {Tags:["hot8"]}
execute if score #phase8 bell matches 60..91 run execute at @e[tag=hot8,distance=..90] run particle flame ~5.00 ~0.25 ~0.00 0.12 0.3 0.12 0.02 2
execute if score #phase8 bell matches 60..91 run execute at @e[tag=hot8,distance=..90] run particle flame ~4.33 ~0.25 ~2.50 0.12 0.3 0.12 0.02 2
execute if score #phase8 bell matches 60..91 run execute at @e[tag=hot8,distance=..90] run particle flame ~2.50 ~0.25 ~4.33 0.12 0.3 0.12 0.02 2
execute if score #phase8 bell matches 60..91 run execute at @e[tag=hot8,distance=..90] run particle flame ~0.00 ~0.25 ~5.00 0.12 0.3 0.12 0.02 2
execute if score #phase8 bell matches 60..91 run execute at @e[tag=hot8,distance=..90] run particle flame ~-2.50 ~0.25 ~4.33 0.12 0.3 0.12 0.02 2
execute if score #phase8 bell matches 60..91 run execute at @e[tag=hot8,distance=..90] run particle flame ~-4.33 ~0.25 ~2.50 0.12 0.3 0.12 0.02 2
execute if score #phase8 bell matches 60..91 run execute at @e[tag=hot8,distance=..90] run particle flame ~-5.00 ~0.25 ~0.00 0.12 0.3 0.12 0.02 2
execute if score #phase8 bell matches 60..91 run execute at @e[tag=hot8,distance=..90] run particle flame ~-4.33 ~0.25 ~-2.50 0.12 0.3 0.12 0.02 2
execute if score #phase8 bell matches 60..91 run execute at @e[tag=hot8,distance=..90] run particle flame ~-2.50 ~0.25 ~-4.33 0.12 0.3 0.12 0.02 2
execute if score #phase8 bell matches 60..91 run execute at @e[tag=hot8,distance=..90] run particle flame ~-0.00 ~0.25 ~-5.00 0.12 0.3 0.12 0.02 2
execute if score #phase8 bell matches 60..91 run execute at @e[tag=hot8,distance=..90] run particle flame ~2.50 ~0.25 ~-4.33 0.12 0.3 0.12 0.02 2
execute if score #phase8 bell matches 60..91 run execute at @e[tag=hot8,distance=..90] run particle flame ~4.33 ~0.25 ~-2.50 0.12 0.3 0.12 0.02 2
execute if score #phase8 bell matches 92 run execute at @e[tag=hot8,distance=..90] as @a[distance=..5,gamemode=survival] run damage @s 8 minecraft:magic
execute if score #phase8 bell matches 92 run kill @e[tag=hot8]
execute if score #phase8 bell matches 93 run execute if score @s bell matches ..416 run scoreboard players set #phase8 bell 28
execute if score #phase8 bell matches 94.. run scoreboard players set #phase8 bell 0
execute if score @s bell matches 1..416 unless entity @s[tag=reinforced] at @e[tag=court8,limit=1] run function sol:crown/wave8
execute if score @s bell matches 1..192 unless entity @s[tag=sun_p3] run function sol:crown/sun_p3
