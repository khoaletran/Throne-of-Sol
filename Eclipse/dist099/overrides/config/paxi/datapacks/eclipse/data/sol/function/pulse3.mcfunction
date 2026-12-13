scoreboard players add #phase3 bell 1
execute store result score @s bell run data get entity @s Health 1
execute if score #phase3 bell matches 85 run effect give @a[distance=..9,gamemode=survival] levitation 1 1 true
execute if score #phase3 bell matches 85 run playsound minecraft:block.bell.use master @a[distance=..46] ~ ~ ~ 4 0.6
execute if score #phase3 bell matches 85 run title @a[distance=..46] actionbar {"text":"Hồ quang • Rời vòng 5 m!","color":"red"}
execute if score #phase3 bell matches 85 run execute if score @s bell matches ..230 at @a[distance=..45] run summon marker ~ ~ ~ {Tags:["lane3"]}
execute if score #phase3 bell matches 85..121 run execute at @e[tag=lane3,distance=..90] positioned ~-9 ~ ~9 run particle minecraft:soul_fire_flame ~ ~0.4 ~ 0.7 0.2 0.7 0.01 6
execute if score #phase3 bell matches 122 run execute at @e[tag=lane3,distance=..90] positioned ~-9 ~ ~9 as @a[distance=..2.25,gamemode=survival] run damage @s 4 minecraft:magic
execute if score #phase3 bell matches 85..121 run execute at @e[tag=lane3,distance=..90] positioned ~-6 ~ ~6 run particle minecraft:soul_fire_flame ~ ~0.4 ~ 0.7 0.2 0.7 0.01 6
execute if score #phase3 bell matches 122 run execute at @e[tag=lane3,distance=..90] positioned ~-6 ~ ~6 as @a[distance=..2.25,gamemode=survival] run damage @s 4 minecraft:magic
execute if score #phase3 bell matches 85..121 run execute at @e[tag=lane3,distance=..90] positioned ~-3 ~ ~3 run particle minecraft:soul_fire_flame ~ ~0.4 ~ 0.7 0.2 0.7 0.01 6
execute if score #phase3 bell matches 122 run execute at @e[tag=lane3,distance=..90] positioned ~-3 ~ ~3 as @a[distance=..2.25,gamemode=survival] run damage @s 4 minecraft:magic
execute if score #phase3 bell matches 85..121 run execute at @e[tag=lane3,distance=..90] positioned ~3 ~ ~-3 run particle minecraft:soul_fire_flame ~ ~0.4 ~ 0.7 0.2 0.7 0.01 6
execute if score #phase3 bell matches 122 run execute at @e[tag=lane3,distance=..90] positioned ~3 ~ ~-3 as @a[distance=..2.25,gamemode=survival] run damage @s 4 minecraft:magic
execute if score #phase3 bell matches 85..121 run execute at @e[tag=lane3,distance=..90] positioned ~6 ~ ~-6 run particle minecraft:soul_fire_flame ~ ~0.4 ~ 0.7 0.2 0.7 0.01 6
execute if score #phase3 bell matches 122 run execute at @e[tag=lane3,distance=..90] positioned ~6 ~ ~-6 as @a[distance=..2.25,gamemode=survival] run damage @s 4 minecraft:magic
execute if score #phase3 bell matches 85..121 run execute at @e[tag=lane3,distance=..90] positioned ~9 ~ ~-9 run particle minecraft:soul_fire_flame ~ ~0.4 ~ 0.7 0.2 0.7 0.01 6
execute if score #phase3 bell matches 122 run execute at @e[tag=lane3,distance=..90] positioned ~9 ~ ~-9 as @a[distance=..2.25,gamemode=survival] run damage @s 4 minecraft:magic
execute if score #phase3 bell matches 122 run kill @e[tag=lane3]
execute if score #phase3 bell matches 85 run execute at @a[distance=..45] run summon marker ~ ~ ~ {Tags:["hot3"]}
execute if score #phase3 bell matches 85..121 run execute at @e[tag=hot3,distance=..90] run particle electric_spark ~5.00 ~0.25 ~0.00 0.12 0.3 0.12 0.02 2
execute if score #phase3 bell matches 85..121 run execute at @e[tag=hot3,distance=..90] run particle electric_spark ~4.33 ~0.25 ~2.50 0.12 0.3 0.12 0.02 2
execute if score #phase3 bell matches 85..121 run execute at @e[tag=hot3,distance=..90] run particle electric_spark ~2.50 ~0.25 ~4.33 0.12 0.3 0.12 0.02 2
execute if score #phase3 bell matches 85..121 run execute at @e[tag=hot3,distance=..90] run particle electric_spark ~0.00 ~0.25 ~5.00 0.12 0.3 0.12 0.02 2
execute if score #phase3 bell matches 85..121 run execute at @e[tag=hot3,distance=..90] run particle electric_spark ~-2.50 ~0.25 ~4.33 0.12 0.3 0.12 0.02 2
execute if score #phase3 bell matches 85..121 run execute at @e[tag=hot3,distance=..90] run particle electric_spark ~-4.33 ~0.25 ~2.50 0.12 0.3 0.12 0.02 2
execute if score #phase3 bell matches 85..121 run execute at @e[tag=hot3,distance=..90] run particle electric_spark ~-5.00 ~0.25 ~0.00 0.12 0.3 0.12 0.02 2
execute if score #phase3 bell matches 85..121 run execute at @e[tag=hot3,distance=..90] run particle electric_spark ~-4.33 ~0.25 ~-2.50 0.12 0.3 0.12 0.02 2
execute if score #phase3 bell matches 85..121 run execute at @e[tag=hot3,distance=..90] run particle electric_spark ~-2.50 ~0.25 ~-4.33 0.12 0.3 0.12 0.02 2
execute if score #phase3 bell matches 85..121 run execute at @e[tag=hot3,distance=..90] run particle electric_spark ~-0.00 ~0.25 ~-5.00 0.12 0.3 0.12 0.02 2
execute if score #phase3 bell matches 85..121 run execute at @e[tag=hot3,distance=..90] run particle electric_spark ~2.50 ~0.25 ~-4.33 0.12 0.3 0.12 0.02 2
execute if score #phase3 bell matches 85..121 run execute at @e[tag=hot3,distance=..90] run particle electric_spark ~4.33 ~0.25 ~-2.50 0.12 0.3 0.12 0.02 2
execute if score #phase3 bell matches 122 run execute at @e[tag=hot3,distance=..90] as @a[distance=..5,gamemode=survival] run damage @s 5 minecraft:magic
execute if score #phase3 bell matches 122 run kill @e[tag=hot3]
execute if score #phase3 bell matches 123 run execute if score @s bell matches ..230 run scoreboard players set #phase3 bell 53
execute if score #phase3 bell matches 124.. run scoreboard players set #phase3 bell 0
execute if score @s bell matches 1..230 unless entity @s[tag=reinforced] at @e[tag=court3,limit=1] run function sol:crown/wave3
