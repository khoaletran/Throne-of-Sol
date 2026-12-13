effect give @s minecraft:slow_falling 180 0 true
execute in minecraft:overworld run tp @s 0.5 302 0.5
execute in minecraft:overworld run spreadplayers 0 0 0 16 false @s
tag @s remove hs_in_site
