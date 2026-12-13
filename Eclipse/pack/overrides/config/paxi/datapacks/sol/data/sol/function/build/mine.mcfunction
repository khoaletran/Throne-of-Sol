fill ~-9 ~-5 ~-9 ~9 ~ ~9 tuff_bricks
fill ~-9 ~1 ~-9 ~9 ~15 ~9 air
fill ~-9 ~ ~-9 ~9 ~ ~9 polished_tuff
summon marker ~ ~1 ~ {Tags:["td","mine"]}
fill ~-8 ~1 ~-8 ~-8 ~3 ~-8 mud_brick_wall
setblock ~-8 ~4 ~-8 lantern
fill ~-8 ~1 ~8 ~-8 ~3 ~8 mud_brick_wall
setblock ~-8 ~4 ~8 lantern
fill ~8 ~1 ~-8 ~8 ~3 ~-8 mud_brick_wall
setblock ~8 ~4 ~-8 lantern
fill ~8 ~1 ~8 ~8 ~3 ~8 mud_brick_wall
setblock ~8 ~4 ~8 lantern
fill ~-2 ~0 ~-6 ~2 ~1 ~7 air
fill ~-2 ~0 ~-6 ~2 ~0 ~-6 cut_red_sandstone
fill ~-2 ~-1 ~-5 ~2 ~1 ~7 air
fill ~-2 ~-1 ~-5 ~2 ~-1 ~-5 cut_red_sandstone
fill ~-2 ~-2 ~-4 ~2 ~1 ~7 air
fill ~-2 ~-2 ~-4 ~2 ~-2 ~-4 cut_red_sandstone
fill ~-2 ~-3 ~-3 ~2 ~1 ~7 air
fill ~-2 ~-3 ~-3 ~2 ~-3 ~-3 cut_red_sandstone
fill ~-2 ~-4 ~-2 ~2 ~1 ~7 air
fill ~-2 ~-4 ~-2 ~2 ~-4 ~-2 cut_red_sandstone
fill ~-3 ~-5 ~-1 ~3 ~-5 ~7 copper_block
fill ~-3 ~1 ~-1 ~3 ~1 ~7 dark_oak_planks
summon text_display ~0 ~-2.6 ~5 {Tags:["td"],alignment:"center",background:1073741824,billboard:"center",text:'{"text": "Vết khắc dưới giếng", "color": "gold"}'}
summon interaction ~0 ~-4 ~5 {Tags:["td","trace3"],width:1.4f,height:1.5f,response:1b}
setblock ~0 ~-4 ~5 sea_lantern
fill ~-1 ~0 ~9 ~1 ~0 ~9 polished_tuff
fill ~-1 ~0 ~10 ~1 ~0 ~10 ladder[facing=south]
fill ~-1 ~-1 ~9 ~1 ~-1 ~9 polished_tuff
fill ~-1 ~-1 ~10 ~1 ~-1 ~10 ladder[facing=south]
fill ~-1 ~-2 ~9 ~1 ~-2 ~9 polished_tuff
fill ~-1 ~-2 ~10 ~1 ~-2 ~10 ladder[facing=south]
fill ~-1 ~-3 ~9 ~1 ~-3 ~9 polished_tuff
fill ~-1 ~-3 ~10 ~1 ~-3 ~10 ladder[facing=south]
fill ~-1 ~-4 ~9 ~1 ~-4 ~9 polished_tuff
fill ~-1 ~-4 ~10 ~1 ~-4 ~10 ladder[facing=south]
fill ~-1 ~-5 ~9 ~1 ~-5 ~9 polished_tuff
fill ~-1 ~-5 ~10 ~1 ~-5 ~10 ladder[facing=south]
fill ~-1 ~-6 ~9 ~1 ~-6 ~9 polished_tuff
fill ~-1 ~-6 ~10 ~1 ~-6 ~10 ladder[facing=south]
fill ~-1 ~-7 ~9 ~1 ~-7 ~9 polished_tuff
fill ~-1 ~-7 ~10 ~1 ~-7 ~10 ladder[facing=south]
scoreboard players set #mine td 1
