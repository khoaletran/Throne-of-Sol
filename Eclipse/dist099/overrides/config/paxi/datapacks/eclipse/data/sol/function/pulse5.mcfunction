scoreboard players add #phase5 bell 1
execute store result score @s bell run data get entity @s Health 1
execute if score #phase5 bell matches 75 run effect give @a[distance=..8,gamemode=survival] slowness 2 1 true
execute if score #phase5 bell matches 75 run playsound minecraft:block.bell.use master @a[distance=..46] ~ ~ ~ 4 0.6
execute if score #phase5 bell matches 75 run title @a[distance=..46] actionbar {"text":"Băng vỡ • Rời vòng 3 m!","color":"red"}
execute if score #phase5 bell matches 75 run execute if score @s bell matches ..270 at @a[distance=..45] run summon marker ~ ~ ~ {Tags:["lane5"]}
execute if score #phase5 bell matches 75..109 run execute at @e[tag=lane5,distance=..90] positioned ~0 ~ ~-9 run particle minecraft:soul_fire_flame ~ ~0.4 ~ 0.7 0.2 0.7 0.01 6
execute if score #phase5 bell matches 110 run execute at @e[tag=lane5,distance=..90] positioned ~0 ~ ~-9 as @a[distance=..2.25,gamemode=survival] run damage @s 4 minecraft:magic
execute if score #phase5 bell matches 75..109 run execute at @e[tag=lane5,distance=..90] positioned ~0 ~ ~-6 run particle minecraft:soul_fire_flame ~ ~0.4 ~ 0.7 0.2 0.7 0.01 6
execute if score #phase5 bell matches 110 run execute at @e[tag=lane5,distance=..90] positioned ~0 ~ ~-6 as @a[distance=..2.25,gamemode=survival] run damage @s 4 minecraft:magic
execute if score #phase5 bell matches 75..109 run execute at @e[tag=lane5,distance=..90] positioned ~0 ~ ~-3 run particle minecraft:soul_fire_flame ~ ~0.4 ~ 0.7 0.2 0.7 0.01 6
execute if score #phase5 bell matches 110 run execute at @e[tag=lane5,distance=..90] positioned ~0 ~ ~-3 as @a[distance=..2.25,gamemode=survival] run damage @s 4 minecraft:magic
execute if score #phase5 bell matches 75..109 run execute at @e[tag=lane5,distance=..90] positioned ~0 ~ ~3 run particle minecraft:soul_fire_flame ~ ~0.4 ~ 0.7 0.2 0.7 0.01 6
execute if score #phase5 bell matches 110 run execute at @e[tag=lane5,distance=..90] positioned ~0 ~ ~3 as @a[distance=..2.25,gamemode=survival] run damage @s 4 minecraft:magic
execute if score #phase5 bell matches 75..109 run execute at @e[tag=lane5,distance=..90] positioned ~0 ~ ~6 run particle minecraft:soul_fire_flame ~ ~0.4 ~ 0.7 0.2 0.7 0.01 6
execute if score #phase5 bell matches 110 run execute at @e[tag=lane5,distance=..90] positioned ~0 ~ ~6 as @a[distance=..2.25,gamemode=survival] run damage @s 4 minecraft:magic
execute if score #phase5 bell matches 75..109 run execute at @e[tag=lane5,distance=..90] positioned ~0 ~ ~9 run particle minecraft:soul_fire_flame ~ ~0.4 ~ 0.7 0.2 0.7 0.01 6
execute if score #phase5 bell matches 110 run execute at @e[tag=lane5,distance=..90] positioned ~0 ~ ~9 as @a[distance=..2.25,gamemode=survival] run damage @s 4 minecraft:magic
execute if score #phase5 bell matches 110 run kill @e[tag=lane5]
execute if score #phase5 bell matches 75 run execute at @a[distance=..45] run summon marker ~ ~ ~ {Tags:["hot5"]}
execute if score #phase5 bell matches 75..109 run execute at @e[tag=hot5,distance=..90] run particle snowflake ~3.00 ~0.25 ~0.00 0.12 0.3 0.12 0.02 2
execute if score #phase5 bell matches 75..109 run execute at @e[tag=hot5,distance=..90] run particle snowflake ~2.60 ~0.25 ~1.50 0.12 0.3 0.12 0.02 2
execute if score #phase5 bell matches 75..109 run execute at @e[tag=hot5,distance=..90] run particle snowflake ~1.50 ~0.25 ~2.60 0.12 0.3 0.12 0.02 2
execute if score #phase5 bell matches 75..109 run execute at @e[tag=hot5,distance=..90] run particle snowflake ~0.00 ~0.25 ~3.00 0.12 0.3 0.12 0.02 2
execute if score #phase5 bell matches 75..109 run execute at @e[tag=hot5,distance=..90] run particle snowflake ~-1.50 ~0.25 ~2.60 0.12 0.3 0.12 0.02 2
execute if score #phase5 bell matches 75..109 run execute at @e[tag=hot5,distance=..90] run particle snowflake ~-2.60 ~0.25 ~1.50 0.12 0.3 0.12 0.02 2
execute if score #phase5 bell matches 75..109 run execute at @e[tag=hot5,distance=..90] run particle snowflake ~-3.00 ~0.25 ~0.00 0.12 0.3 0.12 0.02 2
execute if score #phase5 bell matches 75..109 run execute at @e[tag=hot5,distance=..90] run particle snowflake ~-2.60 ~0.25 ~-1.50 0.12 0.3 0.12 0.02 2
execute if score #phase5 bell matches 75..109 run execute at @e[tag=hot5,distance=..90] run particle snowflake ~-1.50 ~0.25 ~-2.60 0.12 0.3 0.12 0.02 2
execute if score #phase5 bell matches 75..109 run execute at @e[tag=hot5,distance=..90] run particle snowflake ~-0.00 ~0.25 ~-3.00 0.12 0.3 0.12 0.02 2
execute if score #phase5 bell matches 75..109 run execute at @e[tag=hot5,distance=..90] run particle snowflake ~1.50 ~0.25 ~-2.60 0.12 0.3 0.12 0.02 2
execute if score #phase5 bell matches 75..109 run execute at @e[tag=hot5,distance=..90] run particle snowflake ~2.60 ~0.25 ~-1.50 0.12 0.3 0.12 0.02 2
execute if score #phase5 bell matches 110 run execute at @e[tag=hot5,distance=..90] as @a[distance=..3,gamemode=survival] run damage @s 6 minecraft:magic
execute if score #phase5 bell matches 110 run kill @e[tag=hot5]
execute if score #phase5 bell matches 111 run execute if score @s bell matches ..270 run scoreboard players set #phase5 bell 43
execute if score #phase5 bell matches 112.. run scoreboard players set #phase5 bell 0
execute if score @s bell matches 1..270 unless entity @s[tag=reinforced] at @e[tag=court5,limit=1] run function sol:crown/wave5
