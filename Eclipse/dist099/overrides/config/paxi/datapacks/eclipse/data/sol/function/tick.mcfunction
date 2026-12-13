execute unless score #astra_mode td matches 1..4 run return 0
scoreboard players add #clock district 1
execute if score #clock district matches 21.. run scoreboard players set #clock district 1
execute unless score #ready td matches 1 run function sol:setup
execute unless score #ready td matches 1 run effect give @a resistance 5 4 true
execute if score #hub td matches 1 as @a[tag=!abbey_born] run function sol:abbey_enter
execute if score #ready td matches 1 as @a at @s unless score @s td matches 0.. run function sol:start
scoreboard players enable @a choice
scoreboard players enable @a tdmenu
execute as @a[scores={tdmenu=1..}] at @s run function sol:menu
execute as @a[scores={use_td=1..}] at @s run function sol:locate
scoreboard players reset @a[scores={use_td=1..}] use_td
execute as @a at @s as @e[type=interaction,distance=..7] if data entity @s interaction run function sol:touch
execute as @a[scores={transit=1}] if score #p0 td matches 1 run function sol:arrive0
execute as @a[scores={transit=2}] if score #p1 td matches 1 run function sol:arrive1
execute as @a[scores={transit=3}] if score #p2 td matches 1 run function sol:arrive2
execute as @a[scores={transit=4}] if score #p3 td matches 1 run function sol:arrive3
execute as @a[scores={transit=5}] if score #p4 td matches 1 run function sol:arrive4
execute as @a[scores={transit=6}] if score #p5 td matches 1 run function sol:arrive5
execute as @a[scores={transit=7}] if score #p6 td matches 1 run function sol:arrive6
execute as @a[scores={transit=8}] if score #p7 td matches 1 run function sol:arrive7
execute as @a[scores={transit=9}] if score #p8 td matches 1 run function sol:arrive8
execute as @a at @s if dimension sol:tuvien if entity @s[y=-128,dy=152] run function sol:land97
execute in sol:thuy as @e[tag=keeper0,type=cataclysm:the_harbinger,limit=1] at @s if entity @a[distance=..50] run function sol:pulse0
execute in sol:kim as @e[tag=keeper1,type=bosses_of_mass_destruction:gauntlet,limit=1] at @s if entity @a[distance=..50] run function sol:pulse1
execute in sol:hoa as @e[tag=keeper2,type=mowziesmobs:ferrous_wroughtnaut,limit=1] at @s if entity @a[distance=..50] run function sol:pulse2
execute in sol:moc as @e[tag=keeper3,type=bosses_of_mass_destruction:lich,limit=1] at @s if entity @a[distance=..50] run function sol:pulse3
execute in sol:tho as @e[tag=keeper4,type=bosses_of_mass_destruction:obsidilith,limit=1] at @s if entity @a[distance=..50] run function sol:pulse4
execute in sol:bang as @e[tag=keeper5,type=mowziesmobs:frostmaw,limit=1] at @s if entity @a[distance=..50] run function sol:pulse5
execute in sol:hai as @e[tag=keeper6,type=cataclysm:scylla,limit=1] at @s if entity @a[distance=..50] run function sol:pulse6
execute in minecraft:overworld as @e[tag=keeper7,type=bosses_of_mass_destruction:void_blossom,limit=1] at @s if entity @a[distance=..50] run function sol:pulse7
execute in sol:nhat as @e[tag=keeper8,type=mowziesmobs:umvuthi,limit=1] at @s if entity @a[distance=..50] run function sol:pulse8

scoreboard players add #time bell 1
execute if score #time bell matches 20.. run function sol:second
execute if score #time bell matches 5 run function sol:scan
execute if score #time bell matches 15 run function sol:scan
execute if score #clock district matches 1 as @a at @s unless entity @s[gamemode=spectator] if dimension sol:thuy run function sol:wild/scan0
execute if score #clock district matches 1 as @a at @s unless entity @s[gamemode=spectator] if dimension sol:kim run function sol:wild/scan1
execute if score #clock district matches 1 as @a at @s unless entity @s[gamemode=spectator] if dimension sol:hoa run function sol:wild/scan2
execute if score #clock district matches 1 as @a at @s unless entity @s[gamemode=spectator] if dimension sol:moc run function sol:wild/scan3
execute if score #clock district matches 1 as @a at @s unless entity @s[gamemode=spectator] if dimension sol:tho run function sol:wild/scan4
execute if score #clock district matches 1 as @a at @s unless entity @s[gamemode=spectator] if dimension sol:bang run function sol:wild/scan5
execute if score #clock district matches 1 as @a at @s unless entity @s[gamemode=spectator] if dimension sol:hai run function sol:wild/scan6
execute if score #clock district matches 1 as @a at @s unless entity @s[gamemode=spectator] if dimension minecraft:overworld run function sol:wild/scan7
execute if score #clock district matches 1 as @a at @s unless entity @s[gamemode=spectator] if dimension sol:nhat run function sol:wild/scan8
execute as @a[scores={solstory=1..5}] at @s if dimension sol:tuvien if entity @e[tag=hub,distance=..14] run function sol:story/answer
execute as @a[scores={solstory=7}] at @s if dimension sol:tuvien if entity @e[tag=hub,distance=..14] run function sol:story/answer
execute as @a[scores={solstory=6}] run function sol:story/index
execute as @a[scores={solstory=8..71}] run function sol:story/archive
scoreboard players reset @a[scores={solstory=..-1}] solstory
scoreboard players reset @a[scores={solstory=1..}] solstory
scoreboard players enable @a solstory

execute as @a[tag=starter_kit,tag=!sol_pack98,gamemode=!spectator] run function sol:starter_pack
