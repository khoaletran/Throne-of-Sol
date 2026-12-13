fill ~-3 ~0 ~-1 ~-3 ~3 ~-1 air
setblock ~-3 ~-1 ~-1 sea_lantern
setblock ~-3 ~0 ~-1 diamond_block
summon text_display ~-3 ~1.6 ~-1 {alignment:"center",billboard:"center",text:'{"text":"↑ Trên trời","color":"gold"}'}
summon interaction ~-3 ~0 ~-1 {Tags:["tosky7"],width:1.56f,height:1.65f,response:1b,Invulnerable:1b}
fill ~3 ~0 ~-1 ~3 ~3 ~-1 air
setblock ~3 ~-1 ~-1 sea_lantern
setblock ~3 ~0 ~-1 amethyst_block
summon text_display ~3 ~1.6 ~-1 {alignment:"center",billboard:"center",text:'{"text":"↓ Lòng đất","color":"gold"}'}
summon interaction ~3 ~0 ~-1 {Tags:["todeep7"],width:1.56f,height:1.65f,response:1b,Invulnerable:1b}
scoreboard players set #dock7 lift 1
