scoreboard players set #time bell 0
execute as @a[scores={race=2}] at @s run effect give @s slow_falling 3 0 true
execute as @a[scores={race=2},tag=!wing_set] run attribute @s minecraft:generic.max_health base set 16
tag @a[scores={race=2},tag=!wing_set] add wing_set
execute as @a[scores={race=3},tag=!reach_set] run attribute @s minecraft:player.block_interaction_range base set 3.5
tag @a[scores={race=3},tag=!reach_set] add reach_set
execute as @a[scores={race=3}] at @s if entity @s[y=-64,dy=119] run effect give @s haste 4 1 true
execute as @a[scores={race=4}] at @s if biome ~ ~ ~ minecraft:snowy_plains run effect give @s resistance 3 0 true
execute as @a[scores={race=4},gamemode=survival] at @s if block ~ ~ ~ fire run damage @s 2 minecraft:in_fire
execute as @a[gamemode=survival] at @s if dimension sol:thuy unless entity @e[tag=court,distance=..31] run function sol:sun
execute as @a[scores={race=0}] run title @s actionbar {"text":"Mở chat • /trigger tdmenu"}
