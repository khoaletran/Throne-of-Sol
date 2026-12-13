scoreboard players set #time bell 0
scoreboard players add #gust bell 1
execute if score #gust bell matches 16.. run scoreboard players set #gust bell 1
execute as @a[gamemode=survival] at @s unless block ~ ~ ~ ladder unless entity @s[y=202,dy=117] unless entity @s[y=-64,dy=52] if dimension sol:thuy if entity @s[x=-98,y=-64,z=-180,dx=196,dy=383,dz=300] unless entity @e[tag=court0,distance=..32] unless entity @e[tag=port0,distance=..10] run function sol:weather0
execute as @a[gamemode=survival] at @s unless block ~ ~ ~ ladder unless entity @s[y=202,dy=117] unless entity @s[y=-64,dy=52] if dimension sol:kim if entity @s[x=-98,y=-64,z=-180,dx=196,dy=383,dz=300] unless entity @e[tag=court1,distance=..32] unless entity @e[tag=port1,distance=..10] run function sol:weather1
execute as @a[gamemode=survival] at @s unless block ~ ~ ~ ladder unless entity @s[y=202,dy=117] unless entity @s[y=-64,dy=52] if dimension sol:hoa if entity @s[x=-98,y=-64,z=-180,dx=196,dy=383,dz=300] unless entity @e[tag=court2,distance=..32] unless entity @e[tag=port2,distance=..10] run function sol:weather2
execute as @a[gamemode=survival] at @s unless block ~ ~ ~ ladder unless entity @s[y=202,dy=117] unless entity @s[y=-64,dy=52] if dimension sol:moc if entity @s[x=-98,y=-64,z=-180,dx=196,dy=383,dz=300] unless entity @e[tag=court3,distance=..32] unless entity @e[tag=port3,distance=..10] run function sol:weather3
execute as @a[gamemode=survival] at @s unless block ~ ~ ~ ladder unless entity @s[y=202,dy=117] unless entity @s[y=-64,dy=52] if dimension sol:tho if entity @s[x=-98,y=-64,z=-180,dx=196,dy=383,dz=300] unless entity @e[tag=court4,distance=..32] unless entity @e[tag=port4,distance=..10] run function sol:weather4
execute as @a[gamemode=survival] at @s unless block ~ ~ ~ ladder unless entity @s[y=202,dy=117] unless entity @s[y=-64,dy=52] if dimension sol:bang if entity @s[x=-98,y=-64,z=-180,dx=196,dy=383,dz=300] unless entity @e[tag=court5,distance=..32] unless entity @e[tag=port5,distance=..10] run function sol:weather5
execute as @a[gamemode=survival] at @s unless block ~ ~ ~ ladder unless entity @s[y=202,dy=117] unless entity @s[y=-64,dy=52] if dimension sol:hai if entity @s[x=-98,y=-64,z=-180,dx=196,dy=383,dz=300] unless entity @e[tag=court6,distance=..32] unless entity @e[tag=port6,distance=..10] run function sol:weather6
execute as @a[gamemode=survival] at @s unless block ~ ~ ~ ladder unless entity @s[y=202,dy=117] unless entity @s[y=-64,dy=52] if dimension sol:nhat unless entity @e[tag=court8,distance=..32] unless entity @e[tag=port8,distance=..10] run function sol:weather8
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
effect give @a[scores={race=2}] slow_falling 3 0 true
execute as @a[scores={race=3}] at @s if entity @s[y=-64,dy=119] run effect give @s haste 4 1 true
execute as @a[scores={race=3}] at @s if entity @s[y=-64,dy=119] run effect give @s night_vision 15 0 true
execute as @a[scores={race=4}] at @s if dimension sol:bang run effect give @s resistance 3 0 true
execute as @a[scores={race=4},gamemode=survival] at @s if block ~ ~ ~ fire run damage @s 2 minecraft:in_fire
execute as @a[scores={race=6}] at @s if block ~ ~ ~ water run effect give @s dolphins_grace 3 0 true
execute as @a[scores={race=6,lineage6=2..}] at @s if block ~ ~ ~ water run effect give @s water_breathing 4 0 true
execute as @a[scores={race=6,lineage6=3}] at @s if block ~ ~ ~ water run effect give @s regeneration 3 0 true
execute as @a[scores={race=7,lineage7=2..}] at @s if block ~ ~-1 ~ #minecraft:dirt run effect give @s regeneration 3 0 true
execute as @a[scores={race=8,lineage8=2..}] at @s store result score #time_day temp run time query daytime
execute as @a[scores={race=8,lineage8=2..}] if score #time_day temp matches 13000..23500 run effect give @s speed 3 0 true
execute as @a[scores={race=8,lineage8=3}] run effect give @s fire_resistance 4 0 true
execute as @a[scores={race=9,lineage9=2..}] run effect give @s fire_resistance 4 0 true
execute in sol:tuvien at @e[tag=hub,limit=1] if entity @a[distance=..64] unless entity @a[distance=..128,scores={td=..79}] run effect give @e[tag=guide_actor,distance=..9] invisibility 3 0 true
execute as @a[scores={td=8},tag=!hint0] at @s if dimension sol:thuy if entity @e[tag=ans0_1,distance=..13] run function sol:story/device0
execute as @a[tag=hint0] at @s unless entity @e[tag=ans0_1,distance=..16] run tag @s remove hint0
execute as @a[scores={td=18},tag=!hint1] at @s if dimension sol:kim if entity @e[tag=ans1_1,distance=..13] run function sol:story/device1
execute as @a[tag=hint1] at @s unless entity @e[tag=ans1_1,distance=..16] run tag @s remove hint1
execute as @a[scores={td=28},tag=!hint2] at @s if dimension sol:hoa if entity @e[tag=ans2_1,distance=..13] run function sol:story/device2
execute as @a[tag=hint2] at @s unless entity @e[tag=ans2_1,distance=..16] run tag @s remove hint2
execute as @a[scores={td=38},tag=!hint3] at @s if dimension sol:moc if entity @e[tag=ans3_1,distance=..13] run function sol:story/device3
execute as @a[tag=hint3] at @s unless entity @e[tag=ans3_1,distance=..16] run tag @s remove hint3
execute as @a[scores={td=48},tag=!hint4] at @s if dimension sol:tho if entity @e[tag=ans4_1,distance=..13] run function sol:story/device4
execute as @a[tag=hint4] at @s unless entity @e[tag=ans4_1,distance=..16] run tag @s remove hint4
execute as @a[scores={td=58},tag=!hint5] at @s if dimension sol:bang if entity @e[tag=ans5_1,distance=..13] run function sol:story/device5
execute as @a[tag=hint5] at @s unless entity @e[tag=ans5_1,distance=..16] run tag @s remove hint5
execute as @a[scores={td=68},tag=!hint6] at @s if dimension sol:hai if entity @e[tag=ans6_1,distance=..13] run function sol:story/device6
execute as @a[tag=hint6] at @s unless entity @e[tag=ans6_1,distance=..16] run tag @s remove hint6
execute as @a[scores={td=78},tag=!hint7] at @s if dimension minecraft:overworld if entity @e[tag=ans7_1,distance=..13] run function sol:story/device7
execute as @a[tag=hint7] at @s unless entity @e[tag=ans7_1,distance=..16] run tag @s remove hint7
