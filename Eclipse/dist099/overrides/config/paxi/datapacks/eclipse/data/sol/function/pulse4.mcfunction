scoreboard players add #phase4 bell 1
execute store result score @s bell run data get entity @s Health 1
execute if score #phase4 bell matches 80 run scoreboard players add #zone bell 1
execute if score #phase4 bell matches 80 run execute if score #zone bell matches 7.. run scoreboard players set #zone bell 1
execute if score #phase4 bell matches 80..115 run execute if score #zone bell matches 1 positioned 10 163 -101 run particle minecraft:witch ~ ~ ~ 3 0.6 3 0.1 40
execute if score #phase4 bell matches 116 run execute if score #zone bell matches 1 positioned 10 163 -101 as @a[distance=..6,gamemode=survival] run damage @s 4 minecraft:magic
execute if score #phase4 bell matches 80..115 run execute if score #zone bell matches 2 positioned 0 163 -95 run particle minecraft:witch ~ ~ ~ 3 0.6 3 0.1 40
execute if score #phase4 bell matches 116 run execute if score #zone bell matches 2 positioned 0 163 -95 as @a[distance=..6,gamemode=survival] run damage @s 4 minecraft:magic
execute if score #phase4 bell matches 80..115 run execute if score #zone bell matches 3 positioned -10 163 -101 run particle minecraft:witch ~ ~ ~ 3 0.6 3 0.1 40
execute if score #phase4 bell matches 116 run execute if score #zone bell matches 3 positioned -10 163 -101 as @a[distance=..6,gamemode=survival] run damage @s 4 minecraft:magic
execute if score #phase4 bell matches 80..115 run execute if score #zone bell matches 4 positioned -10 163 -113 run particle minecraft:witch ~ ~ ~ 3 0.6 3 0.1 40
execute if score #phase4 bell matches 116 run execute if score #zone bell matches 4 positioned -10 163 -113 as @a[distance=..6,gamemode=survival] run damage @s 4 minecraft:magic
execute if score #phase4 bell matches 80..115 run execute if score #zone bell matches 5 positioned 0 163 -119 run particle minecraft:witch ~ ~ ~ 3 0.6 3 0.1 40
execute if score #phase4 bell matches 116 run execute if score #zone bell matches 5 positioned 0 163 -119 as @a[distance=..6,gamemode=survival] run damage @s 4 minecraft:magic
execute if score #phase4 bell matches 80..115 run execute if score #zone bell matches 6 positioned 10 163 -113 run particle minecraft:witch ~ ~ ~ 3 0.6 3 0.1 40
execute if score #phase4 bell matches 116 run execute if score #zone bell matches 6 positioned 10 163 -113 as @a[distance=..6,gamemode=survival] run damage @s 4 minecraft:magic
execute if score #phase4 bell matches 80 run playsound minecraft:block.bell.use master @a[distance=..46] ~ ~ ~ 4 0.6
execute if score #phase4 bell matches 80 run title @a[distance=..46] actionbar {"text":"Đứt vành • Rời vòng 4 m!","color":"red"}
execute if score #phase4 bell matches 80 run execute if score @s bell matches ..250 at @a[distance=..45] run summon marker ~ ~ ~ {Tags:["lane4"]}
execute if score #phase4 bell matches 80..115 run execute at @e[tag=lane4,distance=..90] positioned ~-9 ~ ~0 run particle minecraft:soul_fire_flame ~ ~0.4 ~ 0.7 0.2 0.7 0.01 6
execute if score #phase4 bell matches 116 run execute at @e[tag=lane4,distance=..90] positioned ~-9 ~ ~0 as @a[distance=..2.25,gamemode=survival] run damage @s 4 minecraft:magic
execute if score #phase4 bell matches 80..115 run execute at @e[tag=lane4,distance=..90] positioned ~-6 ~ ~0 run particle minecraft:soul_fire_flame ~ ~0.4 ~ 0.7 0.2 0.7 0.01 6
execute if score #phase4 bell matches 116 run execute at @e[tag=lane4,distance=..90] positioned ~-6 ~ ~0 as @a[distance=..2.25,gamemode=survival] run damage @s 4 minecraft:magic
execute if score #phase4 bell matches 80..115 run execute at @e[tag=lane4,distance=..90] positioned ~-3 ~ ~0 run particle minecraft:soul_fire_flame ~ ~0.4 ~ 0.7 0.2 0.7 0.01 6
execute if score #phase4 bell matches 116 run execute at @e[tag=lane4,distance=..90] positioned ~-3 ~ ~0 as @a[distance=..2.25,gamemode=survival] run damage @s 4 minecraft:magic
execute if score #phase4 bell matches 80..115 run execute at @e[tag=lane4,distance=..90] positioned ~3 ~ ~0 run particle minecraft:soul_fire_flame ~ ~0.4 ~ 0.7 0.2 0.7 0.01 6
execute if score #phase4 bell matches 116 run execute at @e[tag=lane4,distance=..90] positioned ~3 ~ ~0 as @a[distance=..2.25,gamemode=survival] run damage @s 4 minecraft:magic
execute if score #phase4 bell matches 80..115 run execute at @e[tag=lane4,distance=..90] positioned ~6 ~ ~0 run particle minecraft:soul_fire_flame ~ ~0.4 ~ 0.7 0.2 0.7 0.01 6
execute if score #phase4 bell matches 116 run execute at @e[tag=lane4,distance=..90] positioned ~6 ~ ~0 as @a[distance=..2.25,gamemode=survival] run damage @s 4 minecraft:magic
execute if score #phase4 bell matches 80..115 run execute at @e[tag=lane4,distance=..90] positioned ~9 ~ ~0 run particle minecraft:soul_fire_flame ~ ~0.4 ~ 0.7 0.2 0.7 0.01 6
execute if score #phase4 bell matches 116 run execute at @e[tag=lane4,distance=..90] positioned ~9 ~ ~0 as @a[distance=..2.25,gamemode=survival] run damage @s 4 minecraft:magic
execute if score #phase4 bell matches 116 run kill @e[tag=lane4]
execute if score #phase4 bell matches 80 run execute at @a[distance=..45] run summon marker ~ ~ ~ {Tags:["hot4"]}
execute if score #phase4 bell matches 80..115 run execute at @e[tag=hot4,distance=..90] run particle end_rod ~4.00 ~0.25 ~0.00 0.12 0.3 0.12 0.02 2
execute if score #phase4 bell matches 80..115 run execute at @e[tag=hot4,distance=..90] run particle end_rod ~3.46 ~0.25 ~2.00 0.12 0.3 0.12 0.02 2
execute if score #phase4 bell matches 80..115 run execute at @e[tag=hot4,distance=..90] run particle end_rod ~2.00 ~0.25 ~3.46 0.12 0.3 0.12 0.02 2
execute if score #phase4 bell matches 80..115 run execute at @e[tag=hot4,distance=..90] run particle end_rod ~0.00 ~0.25 ~4.00 0.12 0.3 0.12 0.02 2
execute if score #phase4 bell matches 80..115 run execute at @e[tag=hot4,distance=..90] run particle end_rod ~-2.00 ~0.25 ~3.46 0.12 0.3 0.12 0.02 2
execute if score #phase4 bell matches 80..115 run execute at @e[tag=hot4,distance=..90] run particle end_rod ~-3.46 ~0.25 ~2.00 0.12 0.3 0.12 0.02 2
execute if score #phase4 bell matches 80..115 run execute at @e[tag=hot4,distance=..90] run particle end_rod ~-4.00 ~0.25 ~0.00 0.12 0.3 0.12 0.02 2
execute if score #phase4 bell matches 80..115 run execute at @e[tag=hot4,distance=..90] run particle end_rod ~-3.46 ~0.25 ~-2.00 0.12 0.3 0.12 0.02 2
execute if score #phase4 bell matches 80..115 run execute at @e[tag=hot4,distance=..90] run particle end_rod ~-2.00 ~0.25 ~-3.46 0.12 0.3 0.12 0.02 2
execute if score #phase4 bell matches 80..115 run execute at @e[tag=hot4,distance=..90] run particle end_rod ~-0.00 ~0.25 ~-4.00 0.12 0.3 0.12 0.02 2
execute if score #phase4 bell matches 80..115 run execute at @e[tag=hot4,distance=..90] run particle end_rod ~2.00 ~0.25 ~-3.46 0.12 0.3 0.12 0.02 2
execute if score #phase4 bell matches 80..115 run execute at @e[tag=hot4,distance=..90] run particle end_rod ~3.46 ~0.25 ~-2.00 0.12 0.3 0.12 0.02 2
execute if score #phase4 bell matches 116 run execute at @e[tag=hot4,distance=..90] as @a[distance=..4,gamemode=survival] run damage @s 6 minecraft:magic
execute if score #phase4 bell matches 116 run kill @e[tag=hot4]
execute if score #phase4 bell matches 117 run execute if score @s bell matches ..250 run scoreboard players set #phase4 bell 48
execute if score #phase4 bell matches 118.. run scoreboard players set #phase4 bell 0
execute if score @s bell matches 1..250 unless entity @s[tag=reinforced] at @e[tag=court4,limit=1] run function sol:crown/wave4
