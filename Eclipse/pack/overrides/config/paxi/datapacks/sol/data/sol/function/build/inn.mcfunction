fill ~-8 ~-5 ~-8 ~8 ~ ~8 tuff_bricks
fill ~-8 ~1 ~-8 ~8 ~15 ~8 air
fill ~-8 ~ ~-8 ~8 ~ ~8 polished_tuff
summon marker ~ ~1 ~ {Tags:["td","inn"]}
fill ~-7 ~1 ~-7 ~-7 ~3 ~-7 mud_brick_wall
setblock ~-7 ~4 ~-7 lantern
fill ~-7 ~1 ~7 ~-7 ~3 ~7 mud_brick_wall
setblock ~-7 ~4 ~7 lantern
fill ~7 ~1 ~-7 ~7 ~3 ~-7 mud_brick_wall
setblock ~7 ~4 ~-7 lantern
fill ~7 ~1 ~7 ~7 ~3 ~7 mud_brick_wall
setblock ~7 ~4 ~7 lantern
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
summon villager ~-2 ~1 ~-2 {NoAI:1b,Invulnerable:1b}
setblock ~0 ~1 ~0 lectern
summon text_display ~0 ~2.4 ~0 {Tags:["td"],alignment:"center",background:1073741824,billboard:"center",text:'{"text": "Sổ người trú nắng", "color": "gold"}'}
summon interaction ~0 ~1 ~0 {Tags:["td","trace1"],width:1.4f,height:1.5f,response:1b}
fill ~-3 ~1 ~1 ~-3 ~1 ~3 hay_block
fill ~3 ~1 ~1 ~3 ~1 ~3 hay_block
fill ~-1 ~0 ~8 ~1 ~0 ~8 polished_tuff
fill ~-1 ~0 ~9 ~1 ~0 ~9 ladder[facing=south]
fill ~-1 ~-1 ~8 ~1 ~-1 ~8 polished_tuff
fill ~-1 ~-1 ~9 ~1 ~-1 ~9 ladder[facing=south]
fill ~-1 ~-2 ~8 ~1 ~-2 ~8 polished_tuff
fill ~-1 ~-2 ~9 ~1 ~-2 ~9 ladder[facing=south]
fill ~-1 ~-3 ~8 ~1 ~-3 ~8 polished_tuff
fill ~-1 ~-3 ~9 ~1 ~-3 ~9 ladder[facing=south]
fill ~-1 ~-4 ~8 ~1 ~-4 ~8 polished_tuff
fill ~-1 ~-4 ~9 ~1 ~-4 ~9 ladder[facing=south]
fill ~-1 ~-5 ~8 ~1 ~-5 ~8 polished_tuff
fill ~-1 ~-5 ~9 ~1 ~-5 ~9 ladder[facing=south]
fill ~-1 ~-6 ~8 ~1 ~-6 ~8 polished_tuff
fill ~-1 ~-6 ~9 ~1 ~-6 ~9 ladder[facing=south]
fill ~-1 ~-7 ~8 ~1 ~-7 ~8 polished_tuff
fill ~-1 ~-7 ~9 ~1 ~-7 ~9 ladder[facing=south]
scoreboard players set #inn td 1
