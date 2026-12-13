fill ~-10 ~-5 ~-10 ~10 ~ ~10 tuff_bricks
fill ~-10 ~1 ~-10 ~10 ~15 ~10 air
fill ~-10 ~ ~-10 ~10 ~ ~10 polished_tuff
summon marker ~ ~1 ~ {Tags:["td","kiln"]}
fill ~-9 ~1 ~-9 ~-9 ~3 ~-9 mud_brick_wall
setblock ~-9 ~4 ~-9 lantern
fill ~-9 ~1 ~9 ~-9 ~3 ~9 mud_brick_wall
setblock ~-9 ~4 ~9 lantern
fill ~9 ~1 ~-9 ~9 ~3 ~-9 mud_brick_wall
setblock ~9 ~4 ~-9 lantern
fill ~9 ~1 ~9 ~9 ~3 ~9 mud_brick_wall
setblock ~9 ~4 ~9 lantern
fill ~-6 ~1 ~-4 ~-4 ~4 ~-2 bricks
setblock ~-5 ~5 ~-3 campfire
setblock ~-5 ~1 ~-2 blast_furnace[lit=true,facing=south]
fill ~-1 ~1 ~-4 ~1 ~9 ~-2 bricks
setblock ~0 ~10 ~-3 campfire
setblock ~0 ~1 ~-2 blast_furnace[lit=true,facing=south]
fill ~4 ~1 ~-4 ~6 ~4 ~-2 bricks
setblock ~5 ~5 ~-3 campfire
setblock ~5 ~1 ~-2 blast_furnace[lit=true,facing=south]
setblock ~0 ~1 ~2 anvil
summon text_display ~0 ~2.4 ~2 {Tags:["td"],alignment:"center",background:1073741824,billboard:"center",text:'{"text": "Khuôn chuông nứt", "color": "gold"}'}
summon interaction ~0 ~1 ~2 {Tags:["td","trace2"],width:1.4f,height:1.5f,response:1b}
fill ~-1 ~0 ~10 ~1 ~0 ~10 polished_tuff
fill ~-1 ~0 ~11 ~1 ~0 ~11 ladder[facing=south]
fill ~-1 ~-1 ~10 ~1 ~-1 ~10 polished_tuff
fill ~-1 ~-1 ~11 ~1 ~-1 ~11 ladder[facing=south]
fill ~-1 ~-2 ~10 ~1 ~-2 ~10 polished_tuff
fill ~-1 ~-2 ~11 ~1 ~-2 ~11 ladder[facing=south]
fill ~-1 ~-3 ~10 ~1 ~-3 ~10 polished_tuff
fill ~-1 ~-3 ~11 ~1 ~-3 ~11 ladder[facing=south]
fill ~-1 ~-4 ~10 ~1 ~-4 ~10 polished_tuff
fill ~-1 ~-4 ~11 ~1 ~-4 ~11 ladder[facing=south]
fill ~-1 ~-5 ~10 ~1 ~-5 ~10 polished_tuff
fill ~-1 ~-5 ~11 ~1 ~-5 ~11 ladder[facing=south]
fill ~-1 ~-6 ~10 ~1 ~-6 ~10 polished_tuff
fill ~-1 ~-6 ~11 ~1 ~-6 ~11 ladder[facing=south]
fill ~-1 ~-7 ~10 ~1 ~-7 ~10 polished_tuff
fill ~-1 ~-7 ~11 ~1 ~-7 ~11 ladder[facing=south]
scoreboard players set #kiln td 1
