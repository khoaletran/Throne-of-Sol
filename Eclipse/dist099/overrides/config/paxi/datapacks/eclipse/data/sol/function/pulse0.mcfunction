scoreboard players add #phase0 bell 1
execute store result score @s bell run data get entity @s Health 1
execute if score #phase0 bell matches 100 run execute positioned 0 80 0 run fill ~-11 ~5 ~-90 ~11 ~5 ~-86 air replace tinted_glass
execute if score #phase0 bell matches 140 run execute positioned 0 80 0 run fill ~-2 ~5 ~-83 ~2 ~5 ~-80 tinted_glass
execute if score #phase0 bell matches 100 run playsound minecraft:block.bell.use master @a[distance=..46] ~ ~ ~ 4 0.6
execute if score #phase0 bell matches 100 run title @a[distance=..46] actionbar {"text":"Vết cháy • Rời vòng 3 m!","color":"red"}
execute if score #phase0 bell matches 100 run execute if score @s bell matches ..200 at @a[distance=..45] run summon marker ~ ~ ~ {Tags:["lane0"]}
execute if score #phase0 bell matches 100..139 run execute at @e[tag=lane0,distance=..90] positioned ~-9 ~ ~0 run particle minecraft:soul_fire_flame ~ ~0.4 ~ 0.7 0.2 0.7 0.01 6
execute if score #phase0 bell matches 140 run execute at @e[tag=lane0,distance=..90] positioned ~-9 ~ ~0 as @a[distance=..2.25,gamemode=survival] run damage @s 4 minecraft:magic
execute if score #phase0 bell matches 100..139 run execute at @e[tag=lane0,distance=..90] positioned ~-6 ~ ~0 run particle minecraft:soul_fire_flame ~ ~0.4 ~ 0.7 0.2 0.7 0.01 6
execute if score #phase0 bell matches 140 run execute at @e[tag=lane0,distance=..90] positioned ~-6 ~ ~0 as @a[distance=..2.25,gamemode=survival] run damage @s 4 minecraft:magic
execute if score #phase0 bell matches 100..139 run execute at @e[tag=lane0,distance=..90] positioned ~-3 ~ ~0 run particle minecraft:soul_fire_flame ~ ~0.4 ~ 0.7 0.2 0.7 0.01 6
execute if score #phase0 bell matches 140 run execute at @e[tag=lane0,distance=..90] positioned ~-3 ~ ~0 as @a[distance=..2.25,gamemode=survival] run damage @s 4 minecraft:magic
execute if score #phase0 bell matches 100..139 run execute at @e[tag=lane0,distance=..90] positioned ~3 ~ ~0 run particle minecraft:soul_fire_flame ~ ~0.4 ~ 0.7 0.2 0.7 0.01 6
execute if score #phase0 bell matches 140 run execute at @e[tag=lane0,distance=..90] positioned ~3 ~ ~0 as @a[distance=..2.25,gamemode=survival] run damage @s 4 minecraft:magic
execute if score #phase0 bell matches 100..139 run execute at @e[tag=lane0,distance=..90] positioned ~6 ~ ~0 run particle minecraft:soul_fire_flame ~ ~0.4 ~ 0.7 0.2 0.7 0.01 6
execute if score #phase0 bell matches 140 run execute at @e[tag=lane0,distance=..90] positioned ~6 ~ ~0 as @a[distance=..2.25,gamemode=survival] run damage @s 4 minecraft:magic
execute if score #phase0 bell matches 100..139 run execute at @e[tag=lane0,distance=..90] positioned ~9 ~ ~0 run particle minecraft:soul_fire_flame ~ ~0.4 ~ 0.7 0.2 0.7 0.01 6
execute if score #phase0 bell matches 140 run execute at @e[tag=lane0,distance=..90] positioned ~9 ~ ~0 as @a[distance=..2.25,gamemode=survival] run damage @s 4 minecraft:magic
execute if score #phase0 bell matches 140 run kill @e[tag=lane0]
execute if score #phase0 bell matches 100 run execute at @a[distance=..45] run summon marker ~ ~ ~ {Tags:["hot0"]}
execute if score #phase0 bell matches 100..139 run execute at @e[tag=hot0,distance=..90] run particle flame ~3.00 ~0.25 ~0.00 0.12 0.3 0.12 0.02 2
execute if score #phase0 bell matches 100..139 run execute at @e[tag=hot0,distance=..90] run particle flame ~2.60 ~0.25 ~1.50 0.12 0.3 0.12 0.02 2
execute if score #phase0 bell matches 100..139 run execute at @e[tag=hot0,distance=..90] run particle flame ~1.50 ~0.25 ~2.60 0.12 0.3 0.12 0.02 2
execute if score #phase0 bell matches 100..139 run execute at @e[tag=hot0,distance=..90] run particle flame ~0.00 ~0.25 ~3.00 0.12 0.3 0.12 0.02 2
execute if score #phase0 bell matches 100..139 run execute at @e[tag=hot0,distance=..90] run particle flame ~-1.50 ~0.25 ~2.60 0.12 0.3 0.12 0.02 2
execute if score #phase0 bell matches 100..139 run execute at @e[tag=hot0,distance=..90] run particle flame ~-2.60 ~0.25 ~1.50 0.12 0.3 0.12 0.02 2
execute if score #phase0 bell matches 100..139 run execute at @e[tag=hot0,distance=..90] run particle flame ~-3.00 ~0.25 ~0.00 0.12 0.3 0.12 0.02 2
execute if score #phase0 bell matches 100..139 run execute at @e[tag=hot0,distance=..90] run particle flame ~-2.60 ~0.25 ~-1.50 0.12 0.3 0.12 0.02 2
execute if score #phase0 bell matches 100..139 run execute at @e[tag=hot0,distance=..90] run particle flame ~-1.50 ~0.25 ~-2.60 0.12 0.3 0.12 0.02 2
execute if score #phase0 bell matches 100..139 run execute at @e[tag=hot0,distance=..90] run particle flame ~-0.00 ~0.25 ~-3.00 0.12 0.3 0.12 0.02 2
execute if score #phase0 bell matches 100..139 run execute at @e[tag=hot0,distance=..90] run particle flame ~1.50 ~0.25 ~-2.60 0.12 0.3 0.12 0.02 2
execute if score #phase0 bell matches 100..139 run execute at @e[tag=hot0,distance=..90] run particle flame ~2.60 ~0.25 ~-1.50 0.12 0.3 0.12 0.02 2
execute if score #phase0 bell matches 140 run execute at @e[tag=hot0,distance=..90] as @a[distance=..3,gamemode=survival] run damage @s 4 minecraft:magic
execute if score #phase0 bell matches 140 run kill @e[tag=hot0]
execute if score #phase0 bell matches 141 run execute if score @s bell matches ..200 run scoreboard players set #phase0 bell 68
execute if score #phase0 bell matches 142.. run scoreboard players set #phase0 bell 0
execute if score @s bell matches 1..200 unless entity @s[tag=reinforced] at @e[tag=court0,limit=1] run function sol:crown/wave0
