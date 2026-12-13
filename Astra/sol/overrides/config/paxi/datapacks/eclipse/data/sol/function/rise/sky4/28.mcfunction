setblock ~39 ~5 ~2 pearlescent_froglight
setblock ~39 ~5 ~3 pearlescent_froglight
setblock ~38 ~5 ~4 pearlescent_froglight
setblock ~37 ~5 ~4 pearlescent_froglight
setblock ~36 ~5 ~4 pearlescent_froglight
setblock ~35 ~5 ~3 pearlescent_froglight
setblock ~35 ~5 ~2 pearlescent_froglight
setblock ~35 ~5 ~1 pearlescent_froglight
setblock ~36 ~5 ~0 pearlescent_froglight
setblock ~37 ~5 ~0 pearlescent_froglight
setblock ~38 ~5 ~0 pearlescent_froglight
setblock ~39 ~5 ~1 pearlescent_froglight
fill ~-2 ~7 ~-28 ~2 ~10 ~-24 air
fill ~-2 ~6 ~-28 ~2 ~6 ~-24 quartz_bricks
setblock ~2 ~6 ~-26 pearlescent_froglight
setblock ~2 ~6 ~-25 pearlescent_froglight
setblock ~1 ~6 ~-24 pearlescent_froglight
setblock ~0 ~6 ~-24 pearlescent_froglight
setblock ~-1 ~6 ~-24 pearlescent_froglight
setblock ~-2 ~6 ~-25 pearlescent_froglight
setblock ~-2 ~6 ~-26 pearlescent_froglight
setblock ~-2 ~6 ~-27 pearlescent_froglight
setblock ~-1 ~6 ~-28 pearlescent_froglight
setblock ~0 ~6 ~-28 pearlescent_froglight
setblock ~1 ~6 ~-28 pearlescent_froglight
setblock ~2 ~6 ~-27 pearlescent_froglight
setblock ~0 ~1 ~34 lodestone
summon text_display ~0 ~2.6 ~34 {alignment:"center",billboard:"center",text:'{"text":"Về đài đến","color":"gold"}'}
summon interaction ~0 ~1 ~34 {Tags:["homesky4"],width:1.56f,height:1.65f,response:1b,Invulnerable:1b}
setblock ~-37 ~6 ~2 amethyst_block
summon text_display ~-37 ~7.6 ~2 {alignment:"center",billboard:"center",text:'{"text":"Tây • Thu ánh sao","color":"gold"}'}
summon interaction ~-37 ~6 ~2 {Tags:["wsky4"],width:1.56f,height:1.65f,response:1b,Invulnerable:1b}
setblock ~-37 ~6 ~-1 end_stone_brick_wall
setblock ~-37 ~7 ~-1 lantern
setblock ~-37 ~6 ~5 end_stone_brick_wall
setblock ~-37 ~7 ~5 lantern
setblock ~37 ~6 ~2 amethyst_block
summon text_display ~37 ~7.6 ~2 {alignment:"center",billboard:"center",text:'{"text":"Đông • Thu ánh sao","color":"gold"}'}
summon interaction ~37 ~6 ~2 {Tags:["esky4"],width:1.56f,height:1.65f,response:1b,Invulnerable:1b}
setblock ~37 ~6 ~-1 end_stone_brick_wall
setblock ~37 ~7 ~-1 lantern
setblock ~37 ~6 ~5 end_stone_brick_wall
setblock ~37 ~7 ~5 lantern
summon shulker ~40 ~6 ~4 {PersistenceRequired:1b,Tags:["guardsky4"]}
setblock ~0 ~7 ~-26 beacon
summon text_display ~0 ~8.6 ~-26 {alignment:"center",billboard:"center",text:'{"text":"Quần đảo vườn tím • Kết tinh","color":"gold"}'}
summon interaction ~0 ~7 ~-26 {Tags:["coresky4"],width:1.56f,height:1.65f,response:1b,Invulnerable:1b}
summon text_display ~ ~3 ~2 {alignment:"center",billboard:"center",text:'{"text":"← Tây     ↑ Lõi     Đông →","color":"aqua"}'}
scoreboard players set #sky4 lift -1
scoreboard players set #busy4 lift 0
forceload remove -56 16 55 108
forceload add 0 0
forceload add 0 66
execute at @e[type=marker,tag=port4,limit=1] as @a[distance=..14] run function sol:rise/gosky4
