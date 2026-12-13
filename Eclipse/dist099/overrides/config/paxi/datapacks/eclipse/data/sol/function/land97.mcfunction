effect give @s slow_falling 3 0 true
effect give @s resistance 3 4 true
execute in minecraft:overworld at @e[type=marker,tag=landing,limit=1] run tp @s ~ ~ ~4 180 0
