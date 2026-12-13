fill ~-2 ~6 ~-28 ~2 ~6 ~-24 polished_blackstone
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
summon interaction ~0 ~1 ~34 {Tags:["homesky3"],width:1.56f,height:1.65f,response:1b,Invulnerable:1b}
setblock ~-37 ~6 ~2 amethyst_block
summon text_display ~-37 ~7.6 ~2 {alignment:"center",billboard:"center",text:'{"text":"Tây • Thu ánh sao","color":"gold"}'}
summon interaction ~-37 ~6 ~2 {Tags:["wsky3"],width:1.56f,height:1.65f,response:1b,Invulnerable:1b}
setblock ~-37 ~6 ~-1 polished_blackstone_wall
setblock ~-37 ~7 ~-1 lantern
setblock ~-37 ~6 ~5 polished_blackstone_wall
setblock ~-37 ~7 ~5 lantern
setblock ~37 ~6 ~2 amethyst_block
summon text_display ~37 ~7.6 ~2 {alignment:"center",billboard:"center",text:'{"text":"Đông • Thu ánh sao","color":"gold"}'}
summon interaction ~37 ~6 ~2 {Tags:["esky3"],width:1.56f,height:1.65f,response:1b,Invulnerable:1b}
setblock ~37 ~6 ~-1 polished_blackstone_wall
setblock ~37 ~7 ~-1 lantern
setblock ~37 ~6 ~5 polished_blackstone_wall
setblock ~37 ~7 ~5 lantern
summon breeze ~40 ~6 ~4 {PersistenceRequired:1b,Tags:["guardsky3"]}
setblock ~0 ~7 ~-26 beacon
summon text_display ~0 ~8.6 ~-26 {alignment:"center",billboard:"center",text:'{"text":"Thành thu lôi • Kết tinh","color":"gold"}'}
summon interaction ~0 ~7 ~-26 {Tags:["coresky3"],width:1.56f,height:1.65f,response:1b,Invulnerable:1b}
summon text_display ~ ~3 ~2 {alignment:"center",billboard:"center",text:'{"text":"← Tây     ↑ Lõi     Đông →","color":"aqua"}'}
scoreboard players set #sky3 lift -1
scoreboard players set #busy3 lift 0
forceload remove -56 16 55 108
forceload add 0 0
forceload add 0 66
execute at @e[type=marker,tag=port3,limit=1] as @a[distance=..14] run function sol:rise/gosky3
