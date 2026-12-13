setblock ~10 ~0 ~-89 sea_lantern
fill ~-8 ~0 ~-88 ~-6 ~0 ~-88 light_blue_concrete
setblock ~-5 ~0 ~-88 snow_block
fill ~-4 ~0 ~-88 ~-3 ~0 ~-88 light_blue_concrete
setblock ~-2 ~0 ~-88 snow_block
fill ~-1 ~0 ~-88 ~1 ~0 ~-88 light_blue_concrete
setblock ~2 ~0 ~-88 snow_block
fill ~3 ~0 ~-88 ~4 ~0 ~-88 light_blue_concrete
setblock ~5 ~0 ~-88 snow_block
fill ~6 ~0 ~-88 ~8 ~0 ~-88 light_blue_concrete
setblock ~-6 ~0 ~-87 light_blue_concrete
setblock ~-5 ~0 ~-87 snow_block
fill ~-4 ~0 ~-87 ~-3 ~0 ~-87 light_blue_concrete
setblock ~-2 ~0 ~-87 snow_block
fill ~-1 ~0 ~-87 ~1 ~0 ~-87 light_blue_concrete
setblock ~2 ~0 ~-87 snow_block
fill ~3 ~0 ~-87 ~4 ~0 ~-87 light_blue_concrete
setblock ~5 ~0 ~-87 snow_block
setblock ~6 ~0 ~-87 light_blue_concrete
setblock ~0 ~0 ~-86 light_blue_concrete
scoreboard players set #p5 td 1
scoreboard players set #p5 bell 0
forceload remove -96 -176 95 31
forceload add 0 5
forceload add 0 -90
forceload add 0 66
tellraw @a {"text":"Cổng đã mở.","color":"aqua"}
forceload add 0 -107
