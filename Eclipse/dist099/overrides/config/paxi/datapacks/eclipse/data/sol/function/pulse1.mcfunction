scoreboard players add #phase1 bell 1
execute store result score @s bell run data get entity @s Health 1
execute if score #phase1 bell matches 95 run particle minecraft:spore_blossom_air ~ ~1 ~ 6 2 6 0.1 120
execute if score #phase1 bell matches 134 run effect give @a[distance=..6,gamemode=survival] poison 4 0 true
execute if score #phase1 bell matches 95 run playsound minecraft:block.bell.use master @a[distance=..46] ~ ~ ~ 4 0.6
execute if score #phase1 bell matches 95 run title @a[distance=..46] actionbar {"text":"Hơi axit • Rời vòng 4 m!","color":"red"}
execute if score #phase1 bell matches 95 run execute if score @s bell matches ..225 at @a[distance=..45] run summon marker ~ ~ ~ {Tags:["lane1"]}
execute if score #phase1 bell matches 95..133 run execute at @e[tag=lane1,distance=..90] positioned ~0 ~ ~-9 run particle minecraft:soul_fire_flame ~ ~0.4 ~ 0.7 0.2 0.7 0.01 6
execute if score #phase1 bell matches 134 run execute at @e[tag=lane1,distance=..90] positioned ~0 ~ ~-9 as @a[distance=..2.25,gamemode=survival] run damage @s 4 minecraft:magic
execute if score #phase1 bell matches 95..133 run execute at @e[tag=lane1,distance=..90] positioned ~0 ~ ~-6 run particle minecraft:soul_fire_flame ~ ~0.4 ~ 0.7 0.2 0.7 0.01 6
execute if score #phase1 bell matches 134 run execute at @e[tag=lane1,distance=..90] positioned ~0 ~ ~-6 as @a[distance=..2.25,gamemode=survival] run damage @s 4 minecraft:magic
execute if score #phase1 bell matches 95..133 run execute at @e[tag=lane1,distance=..90] positioned ~0 ~ ~-3 run particle minecraft:soul_fire_flame ~ ~0.4 ~ 0.7 0.2 0.7 0.01 6
execute if score #phase1 bell matches 134 run execute at @e[tag=lane1,distance=..90] positioned ~0 ~ ~-3 as @a[distance=..2.25,gamemode=survival] run damage @s 4 minecraft:magic
execute if score #phase1 bell matches 95..133 run execute at @e[tag=lane1,distance=..90] positioned ~0 ~ ~3 run particle minecraft:soul_fire_flame ~ ~0.4 ~ 0.7 0.2 0.7 0.01 6
execute if score #phase1 bell matches 134 run execute at @e[tag=lane1,distance=..90] positioned ~0 ~ ~3 as @a[distance=..2.25,gamemode=survival] run damage @s 4 minecraft:magic
execute if score #phase1 bell matches 95..133 run execute at @e[tag=lane1,distance=..90] positioned ~0 ~ ~6 run particle minecraft:soul_fire_flame ~ ~0.4 ~ 0.7 0.2 0.7 0.01 6
execute if score #phase1 bell matches 134 run execute at @e[tag=lane1,distance=..90] positioned ~0 ~ ~6 as @a[distance=..2.25,gamemode=survival] run damage @s 4 minecraft:magic
execute if score #phase1 bell matches 95..133 run execute at @e[tag=lane1,distance=..90] positioned ~0 ~ ~9 run particle minecraft:soul_fire_flame ~ ~0.4 ~ 0.7 0.2 0.7 0.01 6
execute if score #phase1 bell matches 134 run execute at @e[tag=lane1,distance=..90] positioned ~0 ~ ~9 as @a[distance=..2.25,gamemode=survival] run damage @s 4 minecraft:magic
execute if score #phase1 bell matches 134 run kill @e[tag=lane1]
execute if score #phase1 bell matches 95 run execute at @a[distance=..45] run summon marker ~ ~ ~ {Tags:["hot1"]}
execute if score #phase1 bell matches 95..133 run execute at @e[tag=hot1,distance=..90] run particle soul_fire_flame ~4.00 ~0.25 ~0.00 0.12 0.3 0.12 0.02 2
execute if score #phase1 bell matches 95..133 run execute at @e[tag=hot1,distance=..90] run particle soul_fire_flame ~3.46 ~0.25 ~2.00 0.12 0.3 0.12 0.02 2
execute if score #phase1 bell matches 95..133 run execute at @e[tag=hot1,distance=..90] run particle soul_fire_flame ~2.00 ~0.25 ~3.46 0.12 0.3 0.12 0.02 2
execute if score #phase1 bell matches 95..133 run execute at @e[tag=hot1,distance=..90] run particle soul_fire_flame ~0.00 ~0.25 ~4.00 0.12 0.3 0.12 0.02 2
execute if score #phase1 bell matches 95..133 run execute at @e[tag=hot1,distance=..90] run particle soul_fire_flame ~-2.00 ~0.25 ~3.46 0.12 0.3 0.12 0.02 2
execute if score #phase1 bell matches 95..133 run execute at @e[tag=hot1,distance=..90] run particle soul_fire_flame ~-3.46 ~0.25 ~2.00 0.12 0.3 0.12 0.02 2
execute if score #phase1 bell matches 95..133 run execute at @e[tag=hot1,distance=..90] run particle soul_fire_flame ~-4.00 ~0.25 ~0.00 0.12 0.3 0.12 0.02 2
execute if score #phase1 bell matches 95..133 run execute at @e[tag=hot1,distance=..90] run particle soul_fire_flame ~-3.46 ~0.25 ~-2.00 0.12 0.3 0.12 0.02 2
execute if score #phase1 bell matches 95..133 run execute at @e[tag=hot1,distance=..90] run particle soul_fire_flame ~-2.00 ~0.25 ~-3.46 0.12 0.3 0.12 0.02 2
execute if score #phase1 bell matches 95..133 run execute at @e[tag=hot1,distance=..90] run particle soul_fire_flame ~-0.00 ~0.25 ~-4.00 0.12 0.3 0.12 0.02 2
execute if score #phase1 bell matches 95..133 run execute at @e[tag=hot1,distance=..90] run particle soul_fire_flame ~2.00 ~0.25 ~-3.46 0.12 0.3 0.12 0.02 2
execute if score #phase1 bell matches 95..133 run execute at @e[tag=hot1,distance=..90] run particle soul_fire_flame ~3.46 ~0.25 ~-2.00 0.12 0.3 0.12 0.02 2
execute if score #phase1 bell matches 134 run execute at @e[tag=hot1,distance=..90] as @a[distance=..4,gamemode=survival] run damage @s 4 minecraft:magic
execute if score #phase1 bell matches 134 run kill @e[tag=hot1]
execute if score #phase1 bell matches 135 run execute if score @s bell matches ..225 run scoreboard players set #phase1 bell 63
execute if score #phase1 bell matches 136.. run scoreboard players set #phase1 bell 0
execute if score @s bell matches 1..225 unless entity @s[tag=reinforced] at @e[tag=court1,limit=1] run function sol:crown/wave1
