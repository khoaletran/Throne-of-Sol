scoreboard players add #phase2 bell 1
execute store result score @s bell run data get entity @s Health 1
execute if score #phase2 bell matches 90 run effect give @a[distance=..24,gamemode=survival] blindness 2 0 true
execute if score #phase2 bell matches 90 run playsound minecraft:block.bell.use master @a[distance=..46] ~ ~ ~ 4 0.6
execute if score #phase2 bell matches 90 run title @a[distance=..46] actionbar {"text":"Mắt bão • Rời vòng 3 m!","color":"red"}
execute if score #phase2 bell matches 90 run execute if score @s bell matches ..48 at @a[distance=..45] run summon marker ~ ~ ~ {Tags:["lane2"]}
execute if score #phase2 bell matches 90..127 run execute at @e[tag=lane2,distance=..90] positioned ~-9 ~ ~-9 run particle minecraft:soul_fire_flame ~ ~0.4 ~ 0.7 0.2 0.7 0.01 6
execute if score #phase2 bell matches 128 run execute at @e[tag=lane2,distance=..90] positioned ~-9 ~ ~-9 as @a[distance=..2.25,gamemode=survival] run damage @s 4 minecraft:magic
execute if score #phase2 bell matches 90..127 run execute at @e[tag=lane2,distance=..90] positioned ~-6 ~ ~-6 run particle minecraft:soul_fire_flame ~ ~0.4 ~ 0.7 0.2 0.7 0.01 6
execute if score #phase2 bell matches 128 run execute at @e[tag=lane2,distance=..90] positioned ~-6 ~ ~-6 as @a[distance=..2.25,gamemode=survival] run damage @s 4 minecraft:magic
execute if score #phase2 bell matches 90..127 run execute at @e[tag=lane2,distance=..90] positioned ~-3 ~ ~-3 run particle minecraft:soul_fire_flame ~ ~0.4 ~ 0.7 0.2 0.7 0.01 6
execute if score #phase2 bell matches 128 run execute at @e[tag=lane2,distance=..90] positioned ~-3 ~ ~-3 as @a[distance=..2.25,gamemode=survival] run damage @s 4 minecraft:magic
execute if score #phase2 bell matches 90..127 run execute at @e[tag=lane2,distance=..90] positioned ~3 ~ ~3 run particle minecraft:soul_fire_flame ~ ~0.4 ~ 0.7 0.2 0.7 0.01 6
execute if score #phase2 bell matches 128 run execute at @e[tag=lane2,distance=..90] positioned ~3 ~ ~3 as @a[distance=..2.25,gamemode=survival] run damage @s 4 minecraft:magic
execute if score #phase2 bell matches 90..127 run execute at @e[tag=lane2,distance=..90] positioned ~6 ~ ~6 run particle minecraft:soul_fire_flame ~ ~0.4 ~ 0.7 0.2 0.7 0.01 6
execute if score #phase2 bell matches 128 run execute at @e[tag=lane2,distance=..90] positioned ~6 ~ ~6 as @a[distance=..2.25,gamemode=survival] run damage @s 4 minecraft:magic
execute if score #phase2 bell matches 90..127 run execute at @e[tag=lane2,distance=..90] positioned ~9 ~ ~9 run particle minecraft:soul_fire_flame ~ ~0.4 ~ 0.7 0.2 0.7 0.01 6
execute if score #phase2 bell matches 128 run execute at @e[tag=lane2,distance=..90] positioned ~9 ~ ~9 as @a[distance=..2.25,gamemode=survival] run damage @s 4 minecraft:magic
execute if score #phase2 bell matches 128 run kill @e[tag=lane2]
execute if score #phase2 bell matches 90 run execute at @a[distance=..45] run summon marker ~ ~ ~ {Tags:["hot2"]}
execute if score #phase2 bell matches 90..127 run execute at @e[tag=hot2,distance=..90] run particle ash ~3.00 ~0.25 ~0.00 0.12 0.3 0.12 0.02 2
execute if score #phase2 bell matches 90..127 run execute at @e[tag=hot2,distance=..90] run particle ash ~2.60 ~0.25 ~1.50 0.12 0.3 0.12 0.02 2
execute if score #phase2 bell matches 90..127 run execute at @e[tag=hot2,distance=..90] run particle ash ~1.50 ~0.25 ~2.60 0.12 0.3 0.12 0.02 2
execute if score #phase2 bell matches 90..127 run execute at @e[tag=hot2,distance=..90] run particle ash ~0.00 ~0.25 ~3.00 0.12 0.3 0.12 0.02 2
execute if score #phase2 bell matches 90..127 run execute at @e[tag=hot2,distance=..90] run particle ash ~-1.50 ~0.25 ~2.60 0.12 0.3 0.12 0.02 2
execute if score #phase2 bell matches 90..127 run execute at @e[tag=hot2,distance=..90] run particle ash ~-2.60 ~0.25 ~1.50 0.12 0.3 0.12 0.02 2
execute if score #phase2 bell matches 90..127 run execute at @e[tag=hot2,distance=..90] run particle ash ~-3.00 ~0.25 ~0.00 0.12 0.3 0.12 0.02 2
execute if score #phase2 bell matches 90..127 run execute at @e[tag=hot2,distance=..90] run particle ash ~-2.60 ~0.25 ~-1.50 0.12 0.3 0.12 0.02 2
execute if score #phase2 bell matches 90..127 run execute at @e[tag=hot2,distance=..90] run particle ash ~-1.50 ~0.25 ~-2.60 0.12 0.3 0.12 0.02 2
execute if score #phase2 bell matches 90..127 run execute at @e[tag=hot2,distance=..90] run particle ash ~-0.00 ~0.25 ~-3.00 0.12 0.3 0.12 0.02 2
execute if score #phase2 bell matches 90..127 run execute at @e[tag=hot2,distance=..90] run particle ash ~1.50 ~0.25 ~-2.60 0.12 0.3 0.12 0.02 2
execute if score #phase2 bell matches 90..127 run execute at @e[tag=hot2,distance=..90] run particle ash ~2.60 ~0.25 ~-1.50 0.12 0.3 0.12 0.02 2
execute if score #phase2 bell matches 128 run execute at @e[tag=hot2,distance=..90] as @a[distance=..3,gamemode=survival] run damage @s 5 minecraft:magic
execute if score #phase2 bell matches 128 run kill @e[tag=hot2]
execute if score #phase2 bell matches 129 run execute if score @s bell matches ..48 run scoreboard players set #phase2 bell 58
execute if score #phase2 bell matches 130.. run scoreboard players set #phase2 bell 0
execute if score @s bell matches 1..48 unless entity @s[tag=reinforced] at @e[tag=court2,limit=1] run function sol:crown/wave2
