execute if score #gust bell matches 1..5 run title @s actionbar {"text":"Gió tây →","color":"aqua"}
execute if score #gust bell matches 1..5 run particle minecraft:cloud ~-2 ~1 ~ 1 0 0 0.2 0
execute if score #gust bell matches 1..5 if block ~-1 ~1 ~ air if block ~1 ~ ~ air if block ~1 ~1 ~ air unless block ~1 ~-1 ~ air run tp @s ~0.65 ~ ~
execute if score #gust bell matches 6..10 run title @s actionbar {"text":"← Gió đông","color":"aqua"}
execute if score #gust bell matches 6..10 run particle minecraft:cloud ~2 ~1 ~ -1 0 0 0.2 0
execute if score #gust bell matches 6..10 if block ~1 ~1 ~ air if block ~-1 ~ ~ air if block ~-1 ~1 ~ air unless block ~-1 ~-1 ~ air run tp @s ~-0.65 ~ ~
execute if score #gust bell matches 11..15 run title @s actionbar {"text":"Gió lặng","color":"aqua"}
effect give @s slow_falling 3 0 true
