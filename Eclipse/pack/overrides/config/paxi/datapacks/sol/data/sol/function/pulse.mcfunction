scoreboard players add #phase bell 1
execute if score #phase bell matches 85 at @a[distance=..32] run summon marker ~ ~ ~ {Tags:["flare"]}
execute if score #phase bell matches 85 run playsound block.bell.use master @a[distance=..35] ~ ~ ~ 2 0.6
execute if score #phase bell matches 85..119 at @e[tag=flare,distance=..45] run particle flame ~ ~0.3 ~ 1.4 0.1 1.4 0.02 38
execute if score #phase bell matches 120 at @e[tag=flare,distance=..45] as @a[distance=..3,gamemode=survival] run damage @s 5 minecraft:in_fire
execute if score #phase bell matches 120.. run kill @e[tag=flare]
execute if score #phase bell matches 120.. run scoreboard players set #phase bell 0
