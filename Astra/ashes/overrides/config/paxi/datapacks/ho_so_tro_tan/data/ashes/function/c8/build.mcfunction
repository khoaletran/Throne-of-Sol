execute store success score #planet8_q0 hs_wait run place template ashes:planet/earth_0 32721 286 -43
execute store success score #planet8_q1 hs_wait run place template ashes:planet/earth_1 32768 286 -43
execute store success score #planet8_q2 hs_wait run place template ashes:planet/earth_2 32721 286 0
execute store success score #planet8_q3 hs_wait run place template ashes:planet/earth_3 32768 286 0
execute unless score #planet8_q0 hs_wait matches 1 run return 0
execute unless score #planet8_q1 hs_wait matches 1 run return 0
execute unless score #planet8_q2 hs_wait matches 1 run return 0
execute unless score #planet8_q3 hs_wait matches 1 run return 0
fill 32739 289 -29 32797 290 29 minecraft:red_nether_bricks
fill 32739 291 -29 32797 293 -29 minecraft:red_nether_bricks
fill 32739 291 29 32797 293 29 minecraft:red_nether_bricks
fill 32739 291 -28 32739 293 28 minecraft:red_nether_bricks
fill 32797 291 -28 32797 293 28 minecraft:red_nether_bricks
fill 32763 290 -5 32773 290 5 minecraft:orange_concrete
setblock 32768 290 0 minecraft:shroomlight
fill 32744 290 16 32748 290 20 minecraft:orange_concrete
setblock 32746 291 18 minecraft:shroomlight
fill 32766 290 -25 32770 290 -21 minecraft:orange_concrete
setblock 32768 291 -23 minecraft:shroomlight
fill 32788 290 16 32792 290 20 minecraft:orange_concrete
setblock 32790 291 18 minecraft:shroomlight
fill 32742 291 -26 32742 295 -26 minecraft:red_nether_bricks
setblock 32742 296 -26 minecraft:shroomlight
fill 32794 291 -26 32794 295 -26 minecraft:red_nether_bricks
setblock 32794 296 -26 minecraft:shroomlight
fill 32742 291 26 32742 295 26 minecraft:red_nether_bricks
setblock 32742 296 26 minecraft:shroomlight
fill 32794 291 26 32794 295 26 minecraft:red_nether_bricks
setblock 32794 296 26 minecraft:shroomlight
fill 32765 291 29 32771 293 29 minecraft:air
fill 32765 290 29 32771 290 40 minecraft:mossy_stone_bricks
scoreboard players set #planet8 hs_wait 1
tp @s 32768.5 291 37.5 180 0
forceload remove 32721 -43 32815 44
setblock 32767 291 38 minecraft:oak_sign[rotation=8,waterlogged=false]
data merge block 32767 291 38 {front_text:{has_glowing_text:1b,messages:['{"text":"CẢNH BÁO"}','{"text":"Đất báo động"}','{"text":"Đọc Sổ Hành Hương"}','""']}}
setblock 32766 291 35 minecraft:oak_sign[rotation=8]
data merge block 32766 291 35 {front_text:{has_glowing_text:1b,messages:['{"text":"DẤU I"}','{"text":"Mở Lộ Trình"}','{"text":"/trigger ho_so set 7"}','""']}}
setblock 32747 291 18 minecraft:oak_sign[rotation=8]
data merge block 32747 291 18 {front_text:{has_glowing_text:1b,messages:['{"text":"DẤU II"}','{"text":"Mở Lộ Trình"}','{"text":"/trigger ho_so set 7"}','""']}}
setblock 32789 291 18 minecraft:oak_sign[rotation=8]
data merge block 32789 291 18 {front_text:{has_glowing_text:1b,messages:['{"text":"DẤU III"}','{"text":"Mở Lộ Trình"}','{"text":"/trigger ho_so set 7"}','""']}}
