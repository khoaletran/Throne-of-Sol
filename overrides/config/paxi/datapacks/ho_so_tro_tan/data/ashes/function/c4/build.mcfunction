execute store success score #planet4_q0 hs_wait run place template ashes:planet/jupiter_0 -47 213 -43
execute store success score #planet4_q1 hs_wait run place template ashes:planet/jupiter_1 0 213 -43
execute store success score #planet4_q2 hs_wait run place template ashes:planet/jupiter_2 -47 213 0
execute store success score #planet4_q3 hs_wait run place template ashes:planet/jupiter_3 0 213 0
execute unless score #planet4_q0 hs_wait matches 1 run return 0
execute unless score #planet4_q1 hs_wait matches 1 run return 0
execute unless score #planet4_q2 hs_wait matches 1 run return 0
execute unless score #planet4_q3 hs_wait matches 1 run return 0
fill -29 216 -29 29 217 29 minecraft:polished_blackstone_bricks
fill -29 218 -29 29 220 -29 minecraft:polished_blackstone_bricks
fill -29 218 29 29 220 29 minecraft:polished_blackstone_bricks
fill -29 218 -28 -29 220 28 minecraft:polished_blackstone_bricks
fill 29 218 -28 29 220 28 minecraft:polished_blackstone_bricks
fill -5 217 -5 5 217 5 minecraft:red_concrete
setblock 0 217 0 minecraft:shroomlight
fill -24 217 16 -20 217 20 minecraft:red_concrete
setblock -22 218 18 minecraft:shroomlight
fill -2 217 -25 2 217 -21 minecraft:red_concrete
setblock 0 218 -23 minecraft:shroomlight
fill 20 217 16 24 217 20 minecraft:red_concrete
setblock 22 218 18 minecraft:shroomlight
fill -26 218 -26 -26 222 -26 minecraft:polished_blackstone_bricks
setblock -26 223 -26 minecraft:shroomlight
fill 26 218 -26 26 222 -26 minecraft:polished_blackstone_bricks
setblock 26 223 -26 minecraft:shroomlight
fill -26 218 26 -26 222 26 minecraft:polished_blackstone_bricks
setblock -26 223 26 minecraft:shroomlight
fill 26 218 26 26 222 26 minecraft:polished_blackstone_bricks
setblock 26 223 26 minecraft:shroomlight
fill -26 218 -15 -24 220 8 minecraft:bookshelf
fill 24 218 -15 26 220 8 minecraft:bookshelf
fill -15 217 14 15 217 22 minecraft:purple_wool
fill -3 218 29 3 220 29 minecraft:air
fill -3 217 29 3 217 40 minecraft:polished_blackstone_bricks
scoreboard players set #planet4 hs_wait 1
tp @s 0.5 218 37.5 180 0
forceload remove -47 -43 47 44
setblock -1 218 38 minecraft:oak_sign[rotation=8,waterlogged=false]
data merge block -1 218 38 {front_text:{has_glowing_text:1b,messages:['{"text":"CẢNH BÁO"}','{"text":"Trọng lực ép"}','{"text":"Đọc Sổ Hành Hương"}','""']}}
setblock -2 218 35 minecraft:oak_sign[rotation=8]
data merge block -2 218 35 {front_text:{has_glowing_text:1b,messages:['{"text":"DẤU III"}','{"text":"Mở Lộ Trình"}','{"text":"/trigger ho_so set 7"}','""']}}
