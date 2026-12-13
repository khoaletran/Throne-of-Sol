setblock ~1 ~0 ~30 ochre_froglight
setblock ~2 ~0 ~31 ochre_froglight
fill ~-39 ~6 ~0 ~-35 ~9 ~4 air
fill ~-39 ~5 ~0 ~-35 ~5 ~4 polished_blackstone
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
fill ~35 ~5 ~0 ~39 ~5 ~4 polished_blackstone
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
summon interaction ~0 ~1 ~34 {Tags:["homedeep3"],width:1.56f,height:1.65f,response:1b,Invulnerable:1b}
setblock ~-37 ~6 ~2 emerald_block
summon text_display ~-37 ~7.6 ~2 {alignment:"center",billboard:"center",text:'{"text":"Tây • Mở mạch địa tầng","color":"gold"}'}
summon interaction ~-37 ~6 ~2 {Tags:["wdeep3"],width:1.56f,height:1.65f,response:1b,Invulnerable:1b}
setblock ~-37 ~6 ~-1 polished_blackstone_wall
setblock ~-37 ~7 ~-1 lantern
setblock ~-37 ~6 ~5 polished_blackstone_wall
setblock ~-37 ~7 ~5 lantern
setblock ~37 ~6 ~2 emerald_block
summon text_display ~37 ~7.6 ~2 {alignment:"center",billboard:"center",text:'{"text":"Đông • Mở mạch địa tầng","color":"gold"}'}
summon interaction ~37 ~6 ~2 {Tags:["edeep3"],width:1.56f,height:1.65f,response:1b,Invulnerable:1b}
setblock ~37 ~6 ~-1 polished_blackstone_wall
setblock ~37 ~7 ~-1 lantern
setblock ~37 ~6 ~5 polished_blackstone_wall
setblock ~37 ~7 ~5 lantern
summon breeze ~40 ~6 ~4 {PersistenceRequired:1b,Tags:["guarddeep3"]}
setblock ~0 ~7 ~-26 beacon
summon text_display ~0 ~8.6 ~-26 {alignment:"center",billboard:"center",text:'{"text":"Buồng cộng hưởng sấm • Kết tinh","color":"gold"}'}
summon interaction ~0 ~7 ~-26 {Tags:["coredeep3"],width:1.56f,height:1.65f,response:1b,Invulnerable:1b}
summon text_display ~ ~3 ~2 {alignment:"center",billboard:"center",text:'{"text":"← Tây     ↑ Lõi     Đông →","color":"aqua"}'}
scoreboard players set #deep3 lift -1
scoreboard players set #busy3 lift 0
forceload remove -56 16 55 108
forceload add 0 0
forceload add 0 66
execute at @e[type=marker,tag=port3,limit=1] as @a[distance=..14] run function sol:rise/godeep3
