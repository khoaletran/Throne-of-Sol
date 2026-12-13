scoreboard players add #phase7 bell 1
execute store result score @s bell run data get entity @s Health 1
execute if score #phase7 bell matches 65 run effect give @a[distance=..6,gamemode=survival] slowness 2 2 true
execute if score #phase7 bell matches 65 run playsound minecraft:block.bell.use master @a[distance=..46] ~ ~ ~ 4 0.6
execute if score #phase7 bell matches 65 run title @a[distance=..46] actionbar {"text":"Rễ xiết • Rời vòng 5 m!","color":"red"}
execute if score #phase7 bell matches 65 run execute if score @s bell matches ..310 at @a[distance=..45] run summon marker ~ ~ ~ {Tags:["lane7"]}
execute if score #phase7 bell matches 65..97 run execute at @e[tag=lane7,distance=..90] positioned ~-9 ~ ~9 run particle minecraft:soul_fire_flame ~ ~0.4 ~ 0.7 0.2 0.7 0.01 6
execute if score #phase7 bell matches 98 run execute at @e[tag=lane7,distance=..90] positioned ~-9 ~ ~9 as @a[distance=..2.25,gamemode=survival] run damage @s 4 minecraft:magic
execute if score #phase7 bell matches 65..97 run execute at @e[tag=lane7,distance=..90] positioned ~-6 ~ ~6 run particle minecraft:soul_fire_flame ~ ~0.4 ~ 0.7 0.2 0.7 0.01 6
execute if score #phase7 bell matches 98 run execute at @e[tag=lane7,distance=..90] positioned ~-6 ~ ~6 as @a[distance=..2.25,gamemode=survival] run damage @s 4 minecraft:magic
execute if score #phase7 bell matches 65..97 run execute at @e[tag=lane7,distance=..90] positioned ~-3 ~ ~3 run particle minecraft:soul_fire_flame ~ ~0.4 ~ 0.7 0.2 0.7 0.01 6
execute if score #phase7 bell matches 98 run execute at @e[tag=lane7,distance=..90] positioned ~-3 ~ ~3 as @a[distance=..2.25,gamemode=survival] run damage @s 4 minecraft:magic
execute if score #phase7 bell matches 65..97 run execute at @e[tag=lane7,distance=..90] positioned ~3 ~ ~-3 run particle minecraft:soul_fire_flame ~ ~0.4 ~ 0.7 0.2 0.7 0.01 6
execute if score #phase7 bell matches 98 run execute at @e[tag=lane7,distance=..90] positioned ~3 ~ ~-3 as @a[distance=..2.25,gamemode=survival] run damage @s 4 minecraft:magic
execute if score #phase7 bell matches 65..97 run execute at @e[tag=lane7,distance=..90] positioned ~6 ~ ~-6 run particle minecraft:soul_fire_flame ~ ~0.4 ~ 0.7 0.2 0.7 0.01 6
execute if score #phase7 bell matches 98 run execute at @e[tag=lane7,distance=..90] positioned ~6 ~ ~-6 as @a[distance=..2.25,gamemode=survival] run damage @s 4 minecraft:magic
execute if score #phase7 bell matches 65..97 run execute at @e[tag=lane7,distance=..90] positioned ~9 ~ ~-9 run particle minecraft:soul_fire_flame ~ ~0.4 ~ 0.7 0.2 0.7 0.01 6
execute if score #phase7 bell matches 98 run execute at @e[tag=lane7,distance=..90] positioned ~9 ~ ~-9 as @a[distance=..2.25,gamemode=survival] run damage @s 4 minecraft:magic
execute if score #phase7 bell matches 98 run kill @e[tag=lane7]
execute if score #phase7 bell matches 65 run execute at @a[distance=..45] run summon marker ~ ~ ~ {Tags:["hot7"]}
execute if score #phase7 bell matches 65..97 run execute at @e[tag=hot7,distance=..90] run particle happy_villager ~5.00 ~0.25 ~0.00 0.12 0.3 0.12 0.02 2
execute if score #phase7 bell matches 65..97 run execute at @e[tag=hot7,distance=..90] run particle happy_villager ~4.33 ~0.25 ~2.50 0.12 0.3 0.12 0.02 2
execute if score #phase7 bell matches 65..97 run execute at @e[tag=hot7,distance=..90] run particle happy_villager ~2.50 ~0.25 ~4.33 0.12 0.3 0.12 0.02 2
execute if score #phase7 bell matches 65..97 run execute at @e[tag=hot7,distance=..90] run particle happy_villager ~0.00 ~0.25 ~5.00 0.12 0.3 0.12 0.02 2
execute if score #phase7 bell matches 65..97 run execute at @e[tag=hot7,distance=..90] run particle happy_villager ~-2.50 ~0.25 ~4.33 0.12 0.3 0.12 0.02 2
execute if score #phase7 bell matches 65..97 run execute at @e[tag=hot7,distance=..90] run particle happy_villager ~-4.33 ~0.25 ~2.50 0.12 0.3 0.12 0.02 2
execute if score #phase7 bell matches 65..97 run execute at @e[tag=hot7,distance=..90] run particle happy_villager ~-5.00 ~0.25 ~0.00 0.12 0.3 0.12 0.02 2
execute if score #phase7 bell matches 65..97 run execute at @e[tag=hot7,distance=..90] run particle happy_villager ~-4.33 ~0.25 ~-2.50 0.12 0.3 0.12 0.02 2
execute if score #phase7 bell matches 65..97 run execute at @e[tag=hot7,distance=..90] run particle happy_villager ~-2.50 ~0.25 ~-4.33 0.12 0.3 0.12 0.02 2
execute if score #phase7 bell matches 65..97 run execute at @e[tag=hot7,distance=..90] run particle happy_villager ~-0.00 ~0.25 ~-5.00 0.12 0.3 0.12 0.02 2
execute if score #phase7 bell matches 65..97 run execute at @e[tag=hot7,distance=..90] run particle happy_villager ~2.50 ~0.25 ~-4.33 0.12 0.3 0.12 0.02 2
execute if score #phase7 bell matches 65..97 run execute at @e[tag=hot7,distance=..90] run particle happy_villager ~4.33 ~0.25 ~-2.50 0.12 0.3 0.12 0.02 2
execute if score #phase7 bell matches 98 run execute at @e[tag=hot7,distance=..90] as @a[distance=..5,gamemode=survival] run damage @s 7 minecraft:magic
execute if score #phase7 bell matches 98 run kill @e[tag=hot7]
execute if score #phase7 bell matches 99 run execute if score @s bell matches ..310 run scoreboard players set #phase7 bell 33
execute if score #phase7 bell matches 100.. run scoreboard players set #phase7 bell 0
execute if score @s bell matches 1..310 unless entity @s[tag=reinforced] at @e[tag=court7,limit=1] run function sol:crown/wave7
