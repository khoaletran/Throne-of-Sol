fill ~-10 ~-5 ~-10 ~10 ~ ~10 tuff_bricks
fill ~-10 ~1 ~-10 ~10 ~15 ~10 air
fill ~-10 ~ ~-10 ~10 ~ ~10 polished_tuff
summon marker ~ ~1 ~ {Tags:["td","ruin"]}
fill ~-9 ~1 ~-9 ~-9 ~3 ~-9 mud_brick_wall
setblock ~-9 ~4 ~-9 lantern
fill ~-9 ~1 ~9 ~-9 ~3 ~9 mud_brick_wall
setblock ~-9 ~4 ~9 lantern
fill ~9 ~1 ~-9 ~9 ~3 ~-9 mud_brick_wall
setblock ~9 ~4 ~-9 lantern
fill ~9 ~1 ~9 ~9 ~3 ~9 mud_brick_wall
setblock ~9 ~4 ~9 lantern
fill ~-8 ~1 ~-5 ~-8 ~5 ~-5 deepslate_tile_wall
setblock ~-8 ~6 ~-5 chiseled_tuff
setblock ~-7 ~5 ~-5 polished_blackstone_bricks
setblock ~-7 ~4 ~-5 lantern[hanging=true]
fill ~-4 ~1 ~-5 ~-4 ~5 ~-5 deepslate_tile_wall
setblock ~-4 ~6 ~-5 chiseled_tuff
setblock ~-5 ~5 ~-5 polished_blackstone_bricks
setblock ~-5 ~4 ~-5 lantern[hanging=true]
fill ~-7 ~6 ~-5 ~-5 ~6 ~-5 deepslate_tiles
setblock ~-6 ~7 ~-5 gilded_blackstone
fill ~-6 ~1 ~5 ~-6 ~7 ~5 cracked_deepslate_bricks
setblock ~-6 ~8 ~5 soul_campfire
fill ~4 ~1 ~-5 ~4 ~5 ~-5 deepslate_tile_wall
setblock ~4 ~6 ~-5 chiseled_tuff
setblock ~5 ~5 ~-5 polished_blackstone_bricks
setblock ~5 ~4 ~-5 lantern[hanging=true]
fill ~8 ~1 ~-5 ~8 ~5 ~-5 deepslate_tile_wall
setblock ~8 ~6 ~-5 chiseled_tuff
setblock ~7 ~5 ~-5 polished_blackstone_bricks
setblock ~7 ~4 ~-5 lantern[hanging=true]
fill ~5 ~6 ~-5 ~7 ~6 ~-5 deepslate_tiles
setblock ~6 ~7 ~-5 gilded_blackstone
fill ~6 ~1 ~5 ~6 ~7 ~5 cracked_deepslate_bricks
setblock ~6 ~8 ~5 soul_campfire
setblock ~0 ~1 ~0 lodestone
summon text_display ~0 ~2.4 ~0 {Tags:["td"],alignment:"center",background:1073741824,billboard:"center",text:'{"text": "Gõ cửa hầm tro", "color": "gold"}'}
summon interaction ~0 ~1 ~0 {Tags:["td","call"],width:1.4f,height:1.5f,response:1b}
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
scoreboard players set #ruin td 1
