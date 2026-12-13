scoreboard players set #time bell 0
scoreboard players add #gust bell 1
execute if score #gust bell matches 16.. run scoreboard players set #gust bell 1
effect give @a[scores={race=2}] slow_falling 3 0 true
execute as @a[scores={race=3}] at @s if entity @s[y=-64,dy=119] run effect give @s haste 4 1 true
execute as @a[scores={race=4}] at @s if dimension sol:bang run effect give @s resistance 3 0 true
execute as @a[scores={race=4},gamemode=survival] at @s if block ~ ~ ~ fire run damage @s 2 minecraft:in_fire
execute as @a[scores={race=6}] at @s if block ~ ~ ~ water run effect give @s dolphins_grace 3 0 true
execute as @a[gamemode=survival] at @s unless block ~ ~ ~ ladder unless entity @s[y=202,dy=117] unless entity @s[y=-64,dy=52] if dimension sol:thuy unless entity @e[tag=court0,distance=..32] unless entity @e[tag=port0,distance=..10] run function sol:weather0
execute as @a[gamemode=survival] at @s unless block ~ ~ ~ ladder unless entity @s[y=202,dy=117] unless entity @s[y=-64,dy=52] if dimension sol:kim unless entity @e[tag=court1,distance=..32] unless entity @e[tag=port1,distance=..10] run function sol:weather1
execute as @a[gamemode=survival] at @s unless block ~ ~ ~ ladder unless entity @s[y=202,dy=117] unless entity @s[y=-64,dy=52] if dimension sol:hoa unless entity @e[tag=court2,distance=..32] unless entity @e[tag=port2,distance=..10] run function sol:weather2
execute as @a[gamemode=survival] at @s unless block ~ ~ ~ ladder unless entity @s[y=202,dy=117] unless entity @s[y=-64,dy=52] if dimension sol:moc unless entity @e[tag=court3,distance=..32] unless entity @e[tag=port3,distance=..10] run function sol:weather3
execute as @a[gamemode=survival] at @s unless block ~ ~ ~ ladder unless entity @s[y=202,dy=117] unless entity @s[y=-64,dy=52] if dimension sol:tho unless entity @e[tag=court4,distance=..32] unless entity @e[tag=port4,distance=..10] run function sol:weather4
execute as @a[gamemode=survival] at @s unless block ~ ~ ~ ladder unless entity @s[y=202,dy=117] unless entity @s[y=-64,dy=52] if dimension sol:bang unless entity @e[tag=court5,distance=..32] unless entity @e[tag=port5,distance=..10] run function sol:weather5
execute as @a[gamemode=survival] at @s unless block ~ ~ ~ ladder unless entity @s[y=202,dy=117] unless entity @s[y=-64,dy=52] if dimension sol:hai unless entity @e[tag=court6,distance=..32] unless entity @e[tag=port6,distance=..10] run function sol:weather6
execute as @a[gamemode=survival] at @s unless block ~ ~ ~ ladder unless entity @s[y=202,dy=117] unless entity @s[y=-64,dy=52] if dimension sol:nhat unless entity @e[tag=court8,distance=..32] unless entity @e[tag=port8,distance=..10] run function sol:weather8
execute in minecraft:overworld at @e[type=marker,tag=landing,limit=1] as @a[tag=need_spawn97] run spawnpoint @s ~ ~ ~4
execute in minecraft:overworld if entity @e[type=marker,tag=landing,limit=1] run tag @a[tag=need_spawn97] remove need_spawn97
execute in sol:thuy at @e[tag=court0,limit=1] as @e[tag=keeper0,distance=56..] run tp @s ~ ~1 ~
execute in sol:thuy at @e[tag=court0,limit=1] as @e[tag=keyboss0,distance=56..] run tp @s ~ ~1 ~
execute in sol:kim at @e[tag=court1,limit=1] as @e[tag=keeper1,distance=56..] run tp @s ~ ~1 ~
execute in sol:kim at @e[tag=court1,limit=1] as @e[tag=keyboss1,distance=56..] run tp @s ~ ~1 ~
execute in sol:hoa at @e[tag=court2,limit=1] as @e[tag=keeper2,distance=56..] run tp @s ~ ~1 ~
execute in sol:hoa at @e[tag=court2,limit=1] as @e[tag=keyboss2,distance=56..] run tp @s ~ ~1 ~
execute in sol:moc at @e[tag=court3,limit=1] as @e[tag=keeper3,distance=56..] run tp @s ~ ~1 ~
execute in sol:moc at @e[tag=court3,limit=1] as @e[tag=keyboss3,distance=56..] run tp @s ~ ~1 ~
execute in sol:tho at @e[tag=court4,limit=1] as @e[tag=keeper4,distance=56..] run tp @s ~ ~1 ~
execute in sol:tho at @e[tag=court4,limit=1] as @e[tag=keyboss4,distance=56..] run tp @s ~ ~1 ~
execute in sol:bang at @e[tag=court5,limit=1] as @e[tag=keeper5,distance=56..] run tp @s ~ ~1 ~
execute in sol:bang at @e[tag=court5,limit=1] as @e[tag=keyboss5,distance=56..] run tp @s ~ ~1 ~
execute in sol:hai at @e[tag=court6,limit=1] as @e[tag=keeper6,distance=56..] run tp @s ~ ~1 ~
execute in sol:hai at @e[tag=court6,limit=1] as @e[tag=keyboss6,distance=56..] run tp @s ~ ~1 ~
execute in minecraft:overworld at @e[tag=court7,limit=1] as @e[tag=keeper7,distance=56..] run tp @s ~ ~1 ~
execute in minecraft:overworld at @e[tag=court7,limit=1] as @e[tag=keyboss7,distance=56..] run tp @s ~ ~1 ~
execute in sol:nhat at @e[tag=court8,limit=1] as @e[tag=keeper8,distance=56..] run tp @s ~ ~1 ~
execute in sol:nhat at @e[tag=court8,limit=1] as @e[tag=keyboss8,distance=56..] run tp @s ~ ~1 ~
execute in sol:tuvien at @e[tag=hub,limit=1] if entity @a[distance=..26] if loaded ~2 ~ ~-2 unless entity @e[tag=aurelius,distance=..30] run summon easy_npc:humanoid ~2 ~ ~-2 {Tags:["aurelius"],CustomName:'{"text":"Aurelius • Người chép sử","color":"gold"}',CustomNameVisible:1b,VariantType:"PROFESSOR_01",Invulnerable:1b,PersistenceRequired:1b,NoAI:1b,Silent:1b,Rotation:[0f,0f]}
execute in sol:tuvien as @e[tag=aurelius] at @s if entity @p[distance=..10] run tp @s ~ ~ ~ facing entity @p eyes
execute in sol:tuvien at @e[tag=hub,limit=1] if entity @a[distance=..26] if loaded ~-6 ~ ~0 unless entity @e[tag=kael,distance=..30] run summon easy_npc:humanoid ~-6 ~ ~0 {Tags:["kael"],CustomName:'{"text":"Kael • Thầy giữ kiếm","color":"gold"}',CustomNameVisible:1b,VariantType:"KNIGHT_01",Invulnerable:1b,PersistenceRequired:1b,NoAI:1b,Silent:1b,Rotation:[0f,0f]}
execute in sol:tuvien as @e[tag=kael] at @s if entity @p[distance=..10] run tp @s ~ ~ ~ facing entity @p eyes
execute in sol:tuvien as @a at @s if dimension sol:tuvien if entity @e[tag=aurelius,distance=..6] unless entity @s[tag=heard99] run function sol:story/menu
execute as @a[tag=heard99] at @s unless entity @e[tag=aurelius,distance=..10] run tag @s remove heard99
