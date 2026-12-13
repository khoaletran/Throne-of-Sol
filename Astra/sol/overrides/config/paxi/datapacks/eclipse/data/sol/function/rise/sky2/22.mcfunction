setblock ~44 ~14 ~5 spruce_planks
fill ~-2 ~1 ~30 ~2 ~4 ~34 air
fill ~-2 ~0 ~30 ~2 ~0 ~34 red_sandstone
setblock ~2 ~0 ~32 ochre_froglight
setblock ~2 ~0 ~33 ochre_froglight
setblock ~1 ~0 ~34 ochre_froglight
setblock ~0 ~0 ~34 ochre_froglight
setblock ~-1 ~0 ~34 ochre_froglight
setblock ~-2 ~0 ~33 ochre_froglight
setblock ~-2 ~0 ~32 ochre_froglight
setblock ~-2 ~0 ~31 ochre_froglight
setblock ~-1 ~0 ~30 ochre_froglight
setblock ~0 ~0 ~30 ochre_froglight
setblock ~1 ~0 ~30 ochre_froglight
setblock ~2 ~0 ~31 ochre_froglight
fill ~-39 ~6 ~0 ~-35 ~9 ~4 air
fill ~-39 ~5 ~0 ~-35 ~5 ~4 red_sandstone
setblock ~-35 ~5 ~2 ochre_froglight
setblock ~-35 ~5 ~3 ochre_froglight
setblock ~-36 ~5 ~4 ochre_froglight
setblock ~-37 ~5 ~4 ochre_froglight
setblock ~-38 ~5 ~4 ochre_froglight
setblock ~-39 ~5 ~3 ochre_froglight
setblock ~-39 ~5 ~2 ochre_froglight
setblock ~-39 ~5 ~1 ochre_froglight
setblock ~-38 ~5 ~0 ochre_froglight
setblock ~-37 ~5 ~0 ochre_froglight
setblock ~-36 ~5 ~0 ochre_froglight
setblock ~-35 ~5 ~1 ochre_froglight
fill ~35 ~6 ~0 ~39 ~9 ~4 air
fill ~35 ~5 ~0 ~39 ~5 ~4 red_sandstone
setblock ~39 ~5 ~2 ochre_froglight
setblock ~39 ~5 ~3 ochre_froglight
setblock ~38 ~5 ~4 ochre_froglight
setblock ~37 ~5 ~4 ochre_froglight
setblock ~36 ~5 ~4 ochre_froglight
setblock ~35 ~5 ~3 ochre_froglight
setblock ~35 ~5 ~2 ochre_froglight
setblock ~35 ~5 ~1 ochre_froglight
setblock ~36 ~5 ~0 ochre_froglight
setblock ~37 ~5 ~0 ochre_froglight
setblock ~38 ~5 ~0 ochre_froglight
setblock ~39 ~5 ~1 ochre_froglight
fill ~-2 ~7 ~-28 ~2 ~10 ~-24 air
fill ~-2 ~6 ~-28 ~2 ~6 ~-24 red_sandstone
setblock ~2 ~6 ~-26 ochre_froglight
setblock ~2 ~6 ~-25 ochre_froglight
setblock ~1 ~6 ~-24 ochre_froglight
setblock ~0 ~6 ~-24 ochre_froglight
setblock ~-1 ~6 ~-24 ochre_froglight
setblock ~-2 ~6 ~-25 ochre_froglight
setblock ~-2 ~6 ~-26 ochre_froglight
setblock ~-2 ~6 ~-27 ochre_froglight
setblock ~-1 ~6 ~-28 ochre_froglight
setblock ~0 ~6 ~-28 ochre_froglight
setblock ~1 ~6 ~-28 ochre_froglight
setblock ~2 ~6 ~-27 ochre_froglight
setblock ~0 ~1 ~34 lodestone
summon text_display ~0 ~2.6 ~34 {alignment:"center",billboard:"center",text:'{"text":"Về đài đến","color":"gold"}'}
summon interaction ~0 ~1 ~34 {Tags:["homesky2"],width:1.56f,height:1.65f,response:1b,Invulnerable:1b}
setblock ~-37 ~6 ~2 amethyst_block
summon text_display ~-37 ~7.6 ~2 {alignment:"center",billboard:"center",text:'{"text":"Tây • Thu ánh sao","color":"gold"}'}
summon interaction ~-37 ~6 ~2 {Tags:["wsky2"],width:1.56f,height:1.65f,response:1b,Invulnerable:1b}
setblock ~-37 ~6 ~-1 red_sandstone_wall
setblock ~-37 ~7 ~-1 lantern
setblock ~-37 ~6 ~5 red_sandstone_wall
setblock ~-37 ~7 ~5 lantern
setblock ~37 ~6 ~2 amethyst_block
summon text_display ~37 ~7.6 ~2 {alignment:"center",billboard:"center",text:'{"text":"Đông • Thu ánh sao","color":"gold"}'}
summon interaction ~37 ~6 ~2 {Tags:["esky2"],width:1.56f,height:1.65f,response:1b,Invulnerable:1b}
setblock ~37 ~6 ~-1 red_sandstone_wall
setblock ~37 ~7 ~-1 lantern
setblock ~37 ~6 ~5 red_sandstone_wall
setblock ~37 ~7 ~5 lantern
summon husk ~40 ~6 ~4 {PersistenceRequired:1b,Tags:["guardsky2"]}
setblock ~0 ~7 ~-26 beacon
summon text_display ~0 ~8.6 ~-26 {alignment:"center",billboard:"center",text:'{"text":"Bến tàu gió đỏ • Kết tinh","color":"gold"}'}
summon interaction ~0 ~7 ~-26 {Tags:["coresky2"],width:1.56f,height:1.65f,response:1b,Invulnerable:1b}
summon text_display ~ ~3 ~2 {alignment:"center",billboard:"center",text:'{"text":"← Tây     ↑ Lõi     Đông →","color":"aqua"}'}
scoreboard players set #sky2 lift -1
scoreboard players set #busy2 lift 0
forceload remove -56 16 55 108
forceload add 0 0
forceload add 0 66
execute at @e[type=marker,tag=port2,limit=1] as @a[distance=..14] run function sol:rise/gosky2
