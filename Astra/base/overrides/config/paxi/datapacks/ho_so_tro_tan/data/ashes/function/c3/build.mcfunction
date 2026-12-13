execute store success score #planet3_q0 hs_wait run place template ashes:planet/mars_0 -47 193 -43
execute store success score #planet3_q1 hs_wait run place template ashes:planet/mars_1 0 193 -43
execute store success score #planet3_q2 hs_wait run place template ashes:planet/mars_2 -47 193 0
execute store success score #planet3_q3 hs_wait run place template ashes:planet/mars_3 0 193 0
execute unless score #planet3_q0 hs_wait matches 1 run return 0
execute unless score #planet3_q1 hs_wait matches 1 run return 0
execute unless score #planet3_q2 hs_wait matches 1 run return 0
execute unless score #planet3_q3 hs_wait matches 1 run return 0
fill -29 196 -29 29 197 29 minecraft:dark_prismarine
fill -29 198 -29 29 200 -29 minecraft:dark_prismarine
fill -29 198 29 29 200 29 minecraft:dark_prismarine
fill -29 198 -28 -29 200 28 minecraft:dark_prismarine
fill 29 198 -28 29 200 28 minecraft:dark_prismarine
fill -5 197 -5 5 197 5 minecraft:purple_concrete
setblock 0 197 0 minecraft:pearlescent_froglight
fill -24 197 16 -20 197 20 minecraft:purple_concrete
setblock -22 198 18 minecraft:pearlescent_froglight
fill -2 197 -25 2 197 -21 minecraft:purple_concrete
setblock 0 198 -23 minecraft:pearlescent_froglight
fill 20 197 16 24 197 20 minecraft:purple_concrete
setblock 22 198 18 minecraft:pearlescent_froglight
fill -26 198 -26 -26 202 -26 minecraft:dark_prismarine
setblock -26 203 -26 minecraft:pearlescent_froglight
fill 26 198 -26 26 202 -26 minecraft:dark_prismarine
setblock 26 203 -26 minecraft:pearlescent_froglight
fill -26 198 26 -26 202 26 minecraft:dark_prismarine
setblock -26 203 26 minecraft:pearlescent_froglight
fill 26 198 26 26 202 26 minecraft:dark_prismarine
setblock 26 203 26 minecraft:pearlescent_froglight
fill -27 198 -12 -19 198 -8 minecraft:raw_copper_block
fill 19 198 -12 27 198 -8 minecraft:raw_gold_block
fill -1 198 10 -1 198 24 minecraft:rail
fill -3 198 29 3 200 29 minecraft:air
fill -3 197 29 3 197 40 minecraft:cut_red_sandstone
scoreboard players set #planet3 hs_wait 1
tp @s 0.5 198 37.5 180 0
forceload remove -47 -43 47 44
setblock -1 198 38 minecraft:oak_sign[rotation=8,waterlogged=false]
data merge block -1 198 38 {front_text:{has_glowing_text:1b,messages:['{"text":"CẢNH BÁO"}','{"text":"Bão bụi đỏ"}','{"text":"Đọc Sổ Hành Hương"}','""']}}
setblock -2 198 35 minecraft:oak_sign[rotation=8]
data merge block -2 198 35 {front_text:{has_glowing_text:1b,messages:['{"text":"DẤU III"}','{"text":"Mở Lộ Trình"}','{"text":"/trigger ho_so set 7"}','""']}}
