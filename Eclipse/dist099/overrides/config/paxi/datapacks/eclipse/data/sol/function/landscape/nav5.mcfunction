$scoreboard players set #k td $(x)
$scoreboard players set #l td $(z)
execute store result score @s xx run data get entity @s Pos[0]
execute store result score @s zz run data get entity @s Pos[2]
scoreboard players operation @s xx -= #k td
scoreboard players operation @s zz -= #l td
scoreboard players operation @s xx *= @s xx
scoreboard players operation @s zz *= @s zz
scoreboard players operation @s xx += @s zz
scoreboard players operation @s zz = @s xx
scoreboard players set #two td 2
scoreboard players set #r td 512
scoreboard players operation @s zz = @s xx
scoreboard players operation @s zz /= #r td
scoreboard players operation #r td += @s zz
scoreboard players operation #r td /= #two td
scoreboard players add #r td 1
scoreboard players operation @s zz = @s xx
scoreboard players operation @s zz /= #r td
scoreboard players operation #r td += @s zz
scoreboard players operation #r td /= #two td
scoreboard players add #r td 1
scoreboard players operation @s zz = @s xx
scoreboard players operation @s zz /= #r td
scoreboard players operation #r td += @s zz
scoreboard players operation #r td /= #two td
scoreboard players add #r td 1
scoreboard players operation @s zz = @s xx
scoreboard players operation @s zz /= #r td
scoreboard players operation #r td += @s zz
scoreboard players operation #r td /= #two td
scoreboard players add #r td 1
scoreboard players operation @s zz = @s xx
scoreboard players operation @s zz /= #r td
scoreboard players operation #r td += @s zz
scoreboard players operation #r td /= #two td
scoreboard players add #r td 1
scoreboard players operation @s zz = @s xx
scoreboard players operation @s zz /= #r td
scoreboard players operation #r td += @s zz
scoreboard players operation #r td /= #two td
scoreboard players add #r td 1
scoreboard players operation @s zz = @s xx
scoreboard players operation @s zz /= #r td
scoreboard players operation #r td += @s zz
scoreboard players operation #r td /= #two td
scoreboard players add #r td 1
scoreboard players operation @s zz = @s xx
scoreboard players operation @s zz /= #r td
scoreboard players operation #r td += @s zz
scoreboard players operation #r td /= #two td
scoreboard players add #r td 1
scoreboard players operation @s zz = @s xx
scoreboard players operation @s zz /= #r td
scoreboard players operation #r td += @s zz
scoreboard players operation #r td /= #two td
scoreboard players add #r td 1
scoreboard players operation @s zz = @s xx
scoreboard players operation @s zz /= #r td
scoreboard players operation #r td += @s zz
scoreboard players operation #r td /= #two td
scoreboard players add #r td 1
scoreboard players remove #r td 1
$title @s actionbar [{"text":"Sao Thiên Vương • X$(x) Z$(z) • ngang ≈ ","color":"gold"},{"score":{"name":"#r","objective":"td"}},{"text":" m"}]
$execute if score #r td matches 61.. positioned ~ ~1.4 ~ facing $(x) ~ $(z) positioned ^ ^ ^4 run particle minecraft:end_rod ~ ~ ~ 0.08 0.08 0.08 0 6 force @s
execute if score #r td matches ..60 at @e[type=marker,tag=ruin5,limit=1] run particle minecraft:flame ~ ~0 ~ 0.07 0.3 0.07 0 4 force @s
execute if score #r td matches ..60 at @e[type=marker,tag=ruin5,limit=1] run particle minecraft:flame ~ ~1 ~ 0.07 0.3 0.07 0 4 force @s
execute if score #r td matches ..60 at @e[type=marker,tag=ruin5,limit=1] run particle minecraft:flame ~ ~2 ~ 0.07 0.3 0.07 0 4 force @s
execute if score #r td matches ..60 at @e[type=marker,tag=ruin5,limit=1] run particle minecraft:flame ~ ~3 ~ 0.07 0.3 0.07 0 4 force @s
execute if score #r td matches ..60 at @e[type=marker,tag=ruin5,limit=1] run particle minecraft:flame ~ ~4 ~ 0.07 0.3 0.07 0 4 force @s
execute if score #r td matches ..60 at @e[type=marker,tag=ruin5,limit=1] run particle minecraft:flame ~ ~5 ~ 0.07 0.3 0.07 0 4 force @s
execute if score #r td matches ..60 at @e[type=marker,tag=ruin5,limit=1] run particle minecraft:flame ~ ~6 ~ 0.07 0.3 0.07 0 4 force @s
execute if score #r td matches ..60 at @e[type=marker,tag=ruin5,limit=1] run particle minecraft:flame ~ ~7 ~ 0.07 0.3 0.07 0 4 force @s
execute if score #r td matches ..60 at @e[type=marker,tag=ruin5,limit=1] run particle minecraft:flame ~ ~8 ~ 0.07 0.3 0.07 0 4 force @s
execute if score #r td matches ..60 at @e[type=marker,tag=ruin5,limit=1] run particle minecraft:flame ~ ~9 ~ 0.07 0.3 0.07 0 4 force @s
execute if score #r td matches ..60 at @e[type=marker,tag=ruin5,limit=1] run particle minecraft:flame ~ ~10 ~ 0.07 0.3 0.07 0 4 force @s
execute if score #r td matches ..60 at @e[type=marker,tag=ruin5,limit=1] run particle minecraft:flame ~ ~11 ~ 0.07 0.3 0.07 0 4 force @s
execute if score #r td matches ..60 at @e[type=marker,tag=ruin5,limit=1] run particle minecraft:flame ~ ~12 ~ 0.07 0.3 0.07 0 4 force @s
execute if score #r td matches ..60 at @e[type=marker,tag=ruin5,limit=1] run particle minecraft:flame ~ ~13 ~ 0.07 0.3 0.07 0 4 force @s
execute if score #r td matches ..60 at @e[type=marker,tag=ruin5,limit=1] run particle minecraft:flame ~ ~14 ~ 0.07 0.3 0.07 0 4 force @s
execute if score #r td matches ..60 at @e[type=marker,tag=ruin5,limit=1] run particle minecraft:flame ~ ~15 ~ 0.07 0.3 0.07 0 4 force @s
execute if score #r td matches ..60 at @e[type=marker,tag=ruin5,limit=1] run particle minecraft:flame ~ ~16 ~ 0.07 0.3 0.07 0 4 force @s
execute if score #r td matches ..60 at @e[type=marker,tag=ruin5,limit=1] run particle minecraft:flame ~ ~17 ~ 0.07 0.3 0.07 0 4 force @s
execute if score #r td matches ..60 at @e[type=marker,tag=ruin5,limit=1] run particle minecraft:flame ~ ~18 ~ 0.07 0.3 0.07 0 4 force @s
execute if score #r td matches ..60 at @e[type=marker,tag=ruin5,limit=1] run particle minecraft:flame ~ ~19 ~ 0.07 0.3 0.07 0 4 force @s
execute if score #r td matches ..60 at @e[type=marker,tag=ruin5,limit=1] run particle minecraft:flame ~ ~20 ~ 0.07 0.3 0.07 0 4 force @s
execute if score #r td matches ..60 at @e[type=marker,tag=ruin5,limit=1] run particle minecraft:flame ~ ~21 ~ 0.07 0.3 0.07 0 4 force @s
execute if score #r td matches ..60 at @e[type=marker,tag=ruin5,limit=1] run particle minecraft:flame ~ ~22 ~ 0.07 0.3 0.07 0 4 force @s
execute if score #r td matches ..60 at @e[type=marker,tag=ruin5,limit=1] run particle minecraft:flame ~ ~23 ~ 0.07 0.3 0.07 0 4 force @s
execute if score #r td matches ..60 at @e[type=marker,tag=ruin5,limit=1] run particle minecraft:flame ~ ~24 ~ 0.07 0.3 0.07 0 4 force @s
execute if score #r td matches ..60 at @e[type=marker,tag=ruin5,limit=1] run particle minecraft:flame ~ ~25 ~ 0.07 0.3 0.07 0 4 force @s
