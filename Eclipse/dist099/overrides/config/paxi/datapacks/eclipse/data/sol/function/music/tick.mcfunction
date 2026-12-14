execute unless score @s solbgm matches -10..10 run scoreboard players set @s solbgm 0
execute unless score @s solbgm_t matches -10..1000 run scoreboard players set @s solbgm_t 45
scoreboard players set #want solbgm 0
execute if dimension sol:thuy if entity @e[tag=keyboss0,distance=..64] run scoreboard players set #want solbgm 1
execute if dimension sol:kim if entity @e[tag=keyboss1,distance=..64] run scoreboard players set #want solbgm 1
execute if dimension sol:hoa if entity @e[tag=keyboss2,distance=..64] run scoreboard players set #want solbgm 1
execute if dimension sol:moc if entity @e[tag=keyboss3,distance=..64] run scoreboard players set #want solbgm 1
execute if dimension sol:tho if entity @e[tag=keyboss4,distance=..64] run scoreboard players set #want solbgm 1
execute if dimension sol:bang if entity @e[tag=keyboss5,distance=..64] run scoreboard players set #want solbgm 1
execute if dimension sol:hai if entity @e[tag=keyboss6,distance=..64] run scoreboard players set #want solbgm 1
execute if dimension minecraft:overworld if entity @e[tag=keyboss7,distance=..64] run scoreboard players set #want solbgm 1
execute if dimension sol:nhat if entity @e[tag=keyboss8,distance=..64] run scoreboard players set #want solbgm 1
execute if dimension sol:thuy if entity @e[tag=keeper0,tag=!reinforced,distance=..64] run scoreboard players set #want solbgm 2
execute if dimension sol:thuy if entity @e[tag=keeper0,tag=reinforced,distance=..64] run scoreboard players set #want solbgm 3
execute if dimension sol:kim if entity @e[tag=keeper1,tag=!reinforced,distance=..64] run scoreboard players set #want solbgm 2
execute if dimension sol:kim if entity @e[tag=keeper1,tag=reinforced,distance=..64] run scoreboard players set #want solbgm 3
execute if dimension sol:hoa if entity @e[tag=keeper2,tag=!reinforced,distance=..64] run scoreboard players set #want solbgm 2
execute if dimension sol:hoa if entity @e[tag=keeper2,tag=reinforced,distance=..64] run scoreboard players set #want solbgm 3
execute if dimension sol:moc if entity @e[tag=keeper3,tag=!reinforced,distance=..64] run scoreboard players set #want solbgm 2
execute if dimension sol:moc if entity @e[tag=keeper3,tag=reinforced,distance=..64] run scoreboard players set #want solbgm 3
execute if dimension sol:tho if entity @e[tag=keeper4,tag=!reinforced,distance=..64] run scoreboard players set #want solbgm 2
execute if dimension sol:tho if entity @e[tag=keeper4,tag=reinforced,distance=..64] run scoreboard players set #want solbgm 3
execute if dimension sol:bang if entity @e[tag=keeper5,tag=!reinforced,distance=..64] run scoreboard players set #want solbgm 2
execute if dimension sol:bang if entity @e[tag=keeper5,tag=reinforced,distance=..64] run scoreboard players set #want solbgm 3
execute if dimension sol:hai if entity @e[tag=keeper6,tag=!reinforced,distance=..64] run scoreboard players set #want solbgm 2
execute if dimension sol:hai if entity @e[tag=keeper6,tag=reinforced,distance=..64] run scoreboard players set #want solbgm 3
execute if dimension minecraft:overworld if entity @e[tag=keeper7,tag=!reinforced,distance=..64] run scoreboard players set #want solbgm 2
execute if dimension minecraft:overworld if entity @e[tag=keeper7,tag=reinforced,distance=..64] run scoreboard players set #want solbgm 3
execute if dimension sol:nhat if entity @e[tag=keeper8,tag=!reinforced,distance=..64] run scoreboard players set #want solbgm 4
execute if dimension sol:nhat if entity @e[tag=keeper8,tag=reinforced,distance=..64] run scoreboard players set #want solbgm 5
execute unless score @s solbgm = #want solbgm run function sol:music/switch
scoreboard players remove @s solbgm_t 1
execute if score @s solbgm matches 0 if score @s solbgm_t matches ..0 run function sol:music/play_ambient
execute if score @s solbgm matches 1..5 if score @s solbgm_t matches ..0 run function sol:music/play_boss
