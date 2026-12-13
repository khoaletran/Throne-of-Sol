scoreboard players set #time bell 0
scoreboard players add #gust bell 1
execute if score #gust bell matches 16.. run scoreboard players set #gust bell 1
effect give @a[scores={race=2}] slow_falling 3 0 true
execute as @a[scores={race=3}] at @s if entity @s[y=-64,dy=119] run effect give @s haste 4 1 true
execute as @a[scores={race=4}] at @s if dimension sol:bang run effect give @s resistance 3 0 true
execute as @a[scores={race=4},gamemode=survival] at @s if block ~ ~ ~ fire run damage @s 2 minecraft:in_fire
execute as @a[scores={race=6}] at @s if block ~ ~ ~ water run effect give @s dolphins_grace 3 0 true
execute as @a[gamemode=survival] at @s unless entity @s[y=202,dy=117] unless entity @s[y=-64,dy=52] if dimension sol:thuy unless entity @e[tag=court0,distance=..32] unless entity @e[tag=port0,distance=..10] run function sol:weather0
execute as @a[gamemode=survival] at @s unless entity @s[y=202,dy=117] unless entity @s[y=-64,dy=52] if dimension sol:kim unless entity @e[tag=court1,distance=..32] unless entity @e[tag=port1,distance=..10] run function sol:weather1
execute as @a[gamemode=survival] at @s unless entity @s[y=202,dy=117] unless entity @s[y=-64,dy=52] if dimension sol:hoa unless entity @e[tag=court2,distance=..32] unless entity @e[tag=port2,distance=..10] run function sol:weather2
execute as @a[gamemode=survival] at @s unless entity @s[y=202,dy=117] unless entity @s[y=-64,dy=52] if dimension sol:moc unless entity @e[tag=court3,distance=..32] unless entity @e[tag=port3,distance=..10] run function sol:weather3
execute as @a[gamemode=survival] at @s unless entity @s[y=202,dy=117] unless entity @s[y=-64,dy=52] if dimension sol:tho unless entity @e[tag=court4,distance=..32] unless entity @e[tag=port4,distance=..10] run function sol:weather4
execute as @a[gamemode=survival] at @s unless entity @s[y=202,dy=117] unless entity @s[y=-64,dy=52] if dimension sol:bang unless entity @e[tag=court5,distance=..32] unless entity @e[tag=port5,distance=..10] run function sol:weather5
execute as @a[gamemode=survival] at @s unless entity @s[y=202,dy=117] unless entity @s[y=-64,dy=52] if dimension sol:hai unless entity @e[tag=court6,distance=..32] unless entity @e[tag=port6,distance=..10] run function sol:weather6
execute as @a[gamemode=survival] at @s unless entity @s[y=202,dy=117] unless entity @s[y=-64,dy=52] if dimension sol:nhat unless entity @e[tag=court8,distance=..32] unless entity @e[tag=port8,distance=..10] run function sol:weather8
execute unless score #dock0 lift matches 1 in sol:thuy at @e[type=marker,tag=port0,limit=1] if entity @a[distance=..16] positioned ~ ~ ~0 run function sol:rise/dock0
execute unless score #dock1 lift matches 1 in sol:kim at @e[type=marker,tag=port1,limit=1] if entity @a[distance=..16] positioned ~ ~ ~0 run function sol:rise/dock1
execute unless score #dock2 lift matches 1 in sol:hoa at @e[type=marker,tag=port2,limit=1] if entity @a[distance=..16] positioned ~ ~ ~0 run function sol:rise/dock2
execute unless score #dock3 lift matches 1 in sol:moc at @e[type=marker,tag=port3,limit=1] if entity @a[distance=..16] positioned ~ ~ ~0 run function sol:rise/dock3
execute unless score #dock4 lift matches 1 in sol:tho at @e[type=marker,tag=port4,limit=1] if entity @a[distance=..16] positioned ~ ~ ~0 run function sol:rise/dock4
execute unless score #dock5 lift matches 1 in sol:bang at @e[type=marker,tag=port5,limit=1] if entity @a[distance=..16] positioned ~ ~ ~0 run function sol:rise/dock5
execute unless score #dock6 lift matches 1 in sol:hai at @e[type=marker,tag=port6,limit=1] if entity @a[distance=..16] positioned ~ ~ ~0 run function sol:rise/dock6
execute unless score #dock7 lift matches 1 in minecraft:overworld at @e[type=marker,tag=port7,limit=1] if entity @a[distance=..16] positioned ~ ~ ~0 run function sol:rise/dock7
execute unless score #dock8 lift matches 1 in sol:nhat at @e[type=marker,tag=sunhub,limit=1] if entity @a[distance=..16] positioned ~ ~ ~7 run function sol:rise/dock8
execute unless score #dock9 lift matches 1 in minecraft:overworld at @e[type=marker,tag=hub,limit=1] if entity @a[distance=..16] positioned ~ ~ ~7 run function sol:rise/dock9
