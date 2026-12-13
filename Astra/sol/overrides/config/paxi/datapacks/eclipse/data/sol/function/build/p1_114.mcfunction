setblock ~31 ~0 ~-38 waxed_copper_grate
setblock ~31 ~2 ~-38 waxed_copper_grate
setblock ~31 ~4 ~-38 waxed_copper_grate
setblock ~31 ~6 ~-38 waxed_copper_grate
setblock ~31 ~8 ~-38 waxed_copper_grate
setblock ~31 ~10 ~-38 waxed_copper_grate
setblock ~64 ~9 ~-39 waxed_cut_copper
setblock ~64 ~8 ~-39 shroomlight
setblock ~64 ~9 ~-40 waxed_cut_copper
setblock ~64 ~8 ~-40 shroomlight
setblock ~64 ~9 ~-41 waxed_cut_copper
setblock ~64 ~8 ~-41 shroomlight
setblock ~64 ~10 ~-42 waxed_cut_copper
setblock ~64 ~9 ~-42 shroomlight
setblock ~64 ~10 ~-43 waxed_cut_copper
setblock ~64 ~9 ~-43 shroomlight
setblock ~64 ~10 ~-44 waxed_cut_copper
setblock ~64 ~9 ~-44 shroomlight
setblock ~64 ~11 ~-45 waxed_cut_copper
setblock ~64 ~10 ~-45 shroomlight
setblock ~64 ~11 ~-46 waxed_cut_copper
setblock ~64 ~10 ~-46 shroomlight
setblock ~64 ~11 ~-47 waxed_cut_copper
setblock ~64 ~10 ~-47 shroomlight
setblock ~64 ~12 ~-48 waxed_cut_copper
setblock ~64 ~11 ~-48 shroomlight
setblock ~64 ~12 ~-49 waxed_cut_copper
setblock ~64 ~11 ~-49 shroomlight
setblock ~64 ~12 ~-50 waxed_cut_copper
setblock ~64 ~11 ~-50 shroomlight
setblock ~64 ~13 ~-51 waxed_cut_copper
setblock ~64 ~12 ~-51 shroomlight
setblock ~64 ~13 ~-52 waxed_cut_copper
setblock ~64 ~12 ~-52 shroomlight
fill ~64 ~0 ~-39 ~64 ~10 ~-39 waxed_cut_copper
setblock ~64 ~0 ~-38 waxed_copper_grate
setblock ~64 ~2 ~-38 waxed_copper_grate
setblock ~64 ~4 ~-38 waxed_copper_grate
setblock ~64 ~6 ~-38 waxed_copper_grate
setblock ~64 ~8 ~-38 waxed_copper_grate
setblock ~64 ~10 ~-38 waxed_copper_grate
setblock ~9 ~1 ~-86 waxed_copper_grate
summon text_display ~9 ~2.6 ~-86 {alignment:"center",billboard:"center",text:'{"text":"Van giải áp","color":"gold"}'}
summon interaction ~9 ~1 ~-86 {Tags:["vent"],width:1.56f,height:1.65f,response:1b,Invulnerable:1b}
fill ~-32 ~-6 ~-14 ~0 ~-6 ~-12 polished_blackstone_bricks
fill ~-32 ~-5 ~-14 ~0 ~-2 ~-12 air
fill ~-33 ~-5 ~-14 ~-31 ~-2 ~-12 air
setblock ~-32 ~-5 ~-13 lectern
setblock ~-30 ~-6 ~-13 shroomlight
setblock ~-26 ~-6 ~-13 shroomlight
setblock ~-22 ~-6 ~-13 shroomlight
setblock ~-18 ~-6 ~-13 shroomlight
setblock ~-14 ~-6 ~-13 shroomlight
setblock ~-10 ~-6 ~-13 shroomlight
setblock ~-6 ~-6 ~-13 shroomlight
setblock ~-2 ~-6 ~-13 shroomlight
fill ~0 ~-6 ~-9 ~47 ~-6 ~-7 polished_blackstone_bricks
fill ~0 ~-5 ~-9 ~47 ~-2 ~-7 air
fill ~46 ~-5 ~-9 ~48 ~-2 ~-7 air
setblock ~47 ~-5 ~-8 barrel
setblock ~2 ~-6 ~-8 shroomlight
setblock ~6 ~-6 ~-8 shroomlight
setblock ~10 ~-6 ~-8 shroomlight
setblock ~14 ~-6 ~-8 shroomlight
setblock ~18 ~-6 ~-8 shroomlight
setblock ~22 ~-6 ~-8 shroomlight
setblock ~26 ~-6 ~-8 shroomlight
setblock ~30 ~-6 ~-8 shroomlight
setblock ~34 ~-6 ~-8 shroomlight
setblock ~38 ~-6 ~-8 shroomlight
setblock ~42 ~-6 ~-8 shroomlight
setblock ~46 ~-6 ~-8 shroomlight
fill ~0 ~-6 ~-29 ~33 ~-6 ~-27 polished_blackstone_bricks
fill ~0 ~-5 ~-29 ~33 ~-2 ~-27 air
fill ~32 ~-5 ~-29 ~34 ~-2 ~-27 air
setblock ~33 ~-5 ~-28 anvil
setblock ~2 ~-6 ~-28 shroomlight
setblock ~6 ~-6 ~-28 shroomlight
setblock ~10 ~-6 ~-28 shroomlight
setblock ~14 ~-6 ~-28 shroomlight
setblock ~18 ~-6 ~-28 shroomlight
setblock ~22 ~-6 ~-28 shroomlight
setblock ~26 ~-6 ~-28 shroomlight
setblock ~30 ~-6 ~-28 shroomlight
scoreboard players set #p1 td 1
scoreboard players set #p1 bell 0
forceload remove -96 -176 95 31
forceload add 0 5
forceload add 0 -90
forceload add 0 66
tellraw @a {"text":"Cổng đã mở.","color":"aqua"}
