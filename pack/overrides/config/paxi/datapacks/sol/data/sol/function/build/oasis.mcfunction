fill ~-7 ~-5 ~-7 ~7 ~ ~7 tuff_bricks
fill ~-7 ~1 ~-7 ~7 ~15 ~7 air
fill ~-7 ~ ~-7 ~7 ~ ~7 polished_tuff
summon marker ~ ~1 ~ {Tags:["td","oasis"]}
fill ~-6 ~1 ~-6 ~-6 ~3 ~-6 mud_brick_wall
setblock ~-6 ~4 ~-6 lantern
fill ~-6 ~1 ~6 ~-6 ~3 ~6 mud_brick_wall
setblock ~-6 ~4 ~6 lantern
fill ~6 ~1 ~-6 ~6 ~3 ~-6 mud_brick_wall
setblock ~6 ~4 ~-6 lantern
fill ~6 ~1 ~6 ~6 ~3 ~6 mud_brick_wall
setblock ~6 ~4 ~6 lantern
fill ~-4 ~1 ~-4 ~-4 ~4 ~-4 deepslate_tile_wall
setblock ~-4 ~5 ~-4 chiseled_tuff
setblock ~-3 ~4 ~-4 polished_blackstone_bricks
setblock ~-3 ~3 ~-4 lantern[hanging=true]
fill ~4 ~1 ~-4 ~4 ~4 ~-4 deepslate_tile_wall
setblock ~4 ~5 ~-4 chiseled_tuff
setblock ~3 ~4 ~-4 polished_blackstone_bricks
setblock ~3 ~3 ~-4 lantern[hanging=true]
fill ~-3 ~5 ~-4 ~3 ~5 ~-4 deepslate_tiles
setblock ~0 ~6 ~-4 gilded_blackstone
fill ~-4 ~1 ~4 ~-4 ~4 ~4 deepslate_tile_wall
setblock ~-4 ~5 ~4 chiseled_tuff
setblock ~-3 ~4 ~4 polished_blackstone_bricks
setblock ~-3 ~3 ~4 lantern[hanging=true]
fill ~4 ~1 ~4 ~4 ~4 ~4 deepslate_tile_wall
setblock ~4 ~5 ~4 chiseled_tuff
setblock ~3 ~4 ~4 polished_blackstone_bricks
setblock ~3 ~3 ~4 lantern[hanging=true]
fill ~-3 ~5 ~4 ~3 ~5 ~4 deepslate_tiles
setblock ~0 ~6 ~4 gilded_blackstone
fill ~-5 ~5 ~-5 ~5 ~5 ~-5 orange_terracotta
fill ~-5 ~5 ~-4 ~5 ~5 ~-4 red_sandstone
fill ~-5 ~5 ~-3 ~5 ~5 ~-3 orange_terracotta
fill ~-5 ~6 ~-2 ~5 ~6 ~-2 red_sandstone
fill ~-5 ~6 ~-1 ~5 ~6 ~-1 orange_terracotta
fill ~-5 ~6 ~0 ~5 ~6 ~0 red_sandstone
fill ~-5 ~6 ~1 ~5 ~6 ~1 orange_terracotta
fill ~-5 ~6 ~2 ~5 ~6 ~2 red_sandstone
fill ~-5 ~5 ~3 ~5 ~5 ~3 orange_terracotta
fill ~-5 ~5 ~4 ~5 ~5 ~4 red_sandstone
fill ~-5 ~5 ~5 ~5 ~5 ~5 orange_terracotta
setblock ~0 ~1 ~0 barrel
summon text_display ~0 ~2.4 ~0 {Tags:["td"],alignment:"center",background:1073741824,billboard:"center",text:'{"text": "Hòm người đưa thư", "color": "gold"}'}
summon interaction ~0 ~1 ~0 {Tags:["td","side"],width:1.4f,height:1.5f,response:1b}
fill ~-1 ~0 ~7 ~1 ~0 ~7 polished_tuff
fill ~-1 ~0 ~8 ~1 ~0 ~8 ladder[facing=south]
fill ~-1 ~-1 ~7 ~1 ~-1 ~7 polished_tuff
fill ~-1 ~-1 ~8 ~1 ~-1 ~8 ladder[facing=south]
fill ~-1 ~-2 ~7 ~1 ~-2 ~7 polished_tuff
fill ~-1 ~-2 ~8 ~1 ~-2 ~8 ladder[facing=south]
fill ~-1 ~-3 ~7 ~1 ~-3 ~7 polished_tuff
fill ~-1 ~-3 ~8 ~1 ~-3 ~8 ladder[facing=south]
fill ~-1 ~-4 ~7 ~1 ~-4 ~7 polished_tuff
fill ~-1 ~-4 ~8 ~1 ~-4 ~8 ladder[facing=south]
fill ~-1 ~-5 ~7 ~1 ~-5 ~7 polished_tuff
fill ~-1 ~-5 ~8 ~1 ~-5 ~8 ladder[facing=south]
fill ~-1 ~-6 ~7 ~1 ~-6 ~7 polished_tuff
fill ~-1 ~-6 ~8 ~1 ~-6 ~8 ladder[facing=south]
fill ~-1 ~-7 ~7 ~1 ~-7 ~7 polished_tuff
fill ~-1 ~-7 ~8 ~1 ~-7 ~8 ladder[facing=south]
scoreboard players set #oasis td 1
