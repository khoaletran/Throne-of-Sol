setblock ~42 ~4 ~18 light_blue_stained_glass
fill ~41 ~5 ~15 ~43 ~5 ~17 blue_ice
setblock ~42 ~5 ~18 light_blue_stained_glass
setblock ~42 ~6 ~16 blue_ice
setblock ~42 ~6 ~17 light_blue_stained_glass
setblock ~43 ~7 ~16 sea_lantern
setblock ~43 ~7 ~17 light_blue_stained_glass
setblock ~43 ~8 ~16 blue_ice
setblock ~43 ~8 ~17 light_blue_stained_glass
fill ~-2 ~1 ~30 ~2 ~4 ~34 air
fill ~-2 ~0 ~30 ~2 ~0 ~34 prismarine_bricks
setblock ~2 ~0 ~32 sea_lantern
setblock ~2 ~0 ~33 sea_lantern
setblock ~1 ~0 ~34 sea_lantern
setblock ~0 ~0 ~34 sea_lantern
setblock ~-1 ~0 ~34 sea_lantern
setblock ~-2 ~0 ~33 sea_lantern
setblock ~-2 ~0 ~32 sea_lantern
setblock ~-2 ~0 ~31 sea_lantern
setblock ~-1 ~0 ~30 sea_lantern
setblock ~0 ~0 ~30 sea_lantern
setblock ~1 ~0 ~30 sea_lantern
setblock ~2 ~0 ~31 sea_lantern
fill ~-39 ~6 ~0 ~-35 ~9 ~4 air
fill ~-39 ~5 ~0 ~-35 ~5 ~4 prismarine_bricks
setblock ~-35 ~5 ~2 sea_lantern
setblock ~-35 ~5 ~3 sea_lantern
setblock ~-36 ~5 ~4 sea_lantern
setblock ~-37 ~5 ~4 sea_lantern
setblock ~-38 ~5 ~4 sea_lantern
setblock ~-39 ~5 ~3 sea_lantern
setblock ~-39 ~5 ~2 sea_lantern
setblock ~-39 ~5 ~1 sea_lantern
setblock ~-38 ~5 ~0 sea_lantern
setblock ~-37 ~5 ~0 sea_lantern
setblock ~-36 ~5 ~0 sea_lantern
setblock ~-35 ~5 ~1 sea_lantern
fill ~35 ~6 ~0 ~39 ~9 ~4 air
fill ~35 ~5 ~0 ~39 ~5 ~4 prismarine_bricks
setblock ~39 ~5 ~2 sea_lantern
setblock ~39 ~5 ~3 sea_lantern
setblock ~38 ~5 ~4 sea_lantern
setblock ~37 ~5 ~4 sea_lantern
setblock ~36 ~5 ~4 sea_lantern
setblock ~35 ~5 ~3 sea_lantern
setblock ~35 ~5 ~2 sea_lantern
setblock ~35 ~5 ~1 sea_lantern
setblock ~36 ~5 ~0 sea_lantern
setblock ~37 ~5 ~0 sea_lantern
setblock ~38 ~5 ~0 sea_lantern
setblock ~39 ~5 ~1 sea_lantern
fill ~-2 ~7 ~-28 ~2 ~10 ~-24 air
fill ~-2 ~6 ~-28 ~2 ~6 ~-24 prismarine_bricks
setblock ~2 ~6 ~-26 sea_lantern
setblock ~2 ~6 ~-25 sea_lantern
setblock ~1 ~6 ~-24 sea_lantern
setblock ~0 ~6 ~-24 sea_lantern
setblock ~-1 ~6 ~-24 sea_lantern
setblock ~-2 ~6 ~-25 sea_lantern
setblock ~-2 ~6 ~-26 sea_lantern
setblock ~-2 ~6 ~-27 sea_lantern
setblock ~-1 ~6 ~-28 sea_lantern
setblock ~0 ~6 ~-28 sea_lantern
setblock ~1 ~6 ~-28 sea_lantern
setblock ~2 ~6 ~-27 sea_lantern
setblock ~0 ~1 ~34 lodestone
summon text_display ~0 ~2.6 ~34 {alignment:"center",billboard:"center",text:'{"text":"Về đài đến","color":"gold"}'}
summon interaction ~0 ~1 ~34 {Tags:["homedeep5"],width:1.56f,height:1.65f,response:1b,Invulnerable:1b}
setblock ~-37 ~6 ~2 emerald_block
summon text_display ~-37 ~7.6 ~2 {alignment:"center",billboard:"center",text:'{"text":"Tây • Mở mạch địa tầng","color":"gold"}'}
summon interaction ~-37 ~6 ~2 {Tags:["wdeep5"],width:1.56f,height:1.65f,response:1b,Invulnerable:1b}
setblock ~-37 ~6 ~-1 prismarine_wall
setblock ~-37 ~7 ~-1 soul_lantern
setblock ~-37 ~6 ~5 prismarine_wall
setblock ~-37 ~7 ~5 soul_lantern
setblock ~37 ~6 ~2 emerald_block
summon text_display ~37 ~7.6 ~2 {alignment:"center",billboard:"center",text:'{"text":"Đông • Mở mạch địa tầng","color":"gold"}'}
summon interaction ~37 ~6 ~2 {Tags:["edeep5"],width:1.56f,height:1.65f,response:1b,Invulnerable:1b}
setblock ~37 ~6 ~-1 prismarine_wall
setblock ~37 ~7 ~-1 soul_lantern
setblock ~37 ~6 ~5 prismarine_wall
setblock ~37 ~7 ~5 soul_lantern
summon stray ~40 ~6 ~4 {PersistenceRequired:1b,Tags:["guarddeep5"]}
setblock ~0 ~7 ~-26 beacon
summon text_display ~0 ~8.6 ~-26 {alignment:"center",billboard:"center",text:'{"text":"Động cực đêm • Kết tinh","color":"gold"}'}
summon interaction ~0 ~7 ~-26 {Tags:["coredeep5"],width:1.56f,height:1.65f,response:1b,Invulnerable:1b}
summon text_display ~ ~3 ~2 {alignment:"center",billboard:"center",text:'{"text":"← Tây     ↑ Lõi     Đông →","color":"aqua"}'}
scoreboard players set #deep5 lift -1
scoreboard players set #busy5 lift 0
forceload remove -56 16 55 108
forceload add 0 0
forceload add 0 66
execute at @e[type=marker,tag=port5,limit=1] as @a[distance=..14] run function sol:rise/godeep5
