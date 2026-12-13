execute store success score #planet1_q0 hs_wait run place template ashes:planet/mercury_0 -47 205 -43
execute store success score #planet1_q1 hs_wait run place template ashes:planet/mercury_1 0 205 -43
execute store success score #planet1_q2 hs_wait run place template ashes:planet/mercury_2 -47 205 0
execute store success score #planet1_q3 hs_wait run place template ashes:planet/mercury_3 0 205 0
execute unless score #planet1_q0 hs_wait matches 1 run return 0
execute unless score #planet1_q1 hs_wait matches 1 run return 0
execute unless score #planet1_q2 hs_wait matches 1 run return 0
execute unless score #planet1_q3 hs_wait matches 1 run return 0
fill -29 208 -29 29 209 29 minecraft:deepslate_tiles
fill -29 210 -29 29 212 -29 minecraft:deepslate_tiles
fill -29 210 29 29 212 29 minecraft:deepslate_tiles
fill -29 210 -28 -29 212 28 minecraft:deepslate_tiles
fill 29 210 -28 29 212 28 minecraft:deepslate_tiles
fill -5 209 -5 5 209 5 minecraft:cyan_concrete
setblock 0 209 0 minecraft:sea_lantern
fill -24 209 16 -20 209 20 minecraft:cyan_concrete
setblock -22 210 18 minecraft:sea_lantern
fill -2 209 -25 2 209 -21 minecraft:cyan_concrete
setblock 0 210 -23 minecraft:sea_lantern
fill 20 209 16 24 209 20 minecraft:cyan_concrete
setblock 22 210 18 minecraft:sea_lantern
fill -26 210 -26 -26 214 -26 minecraft:deepslate_tiles
setblock -26 215 -26 minecraft:sea_lantern
fill 26 210 -26 26 214 -26 minecraft:deepslate_tiles
setblock 26 215 -26 minecraft:sea_lantern
fill -26 210 26 -26 214 26 minecraft:deepslate_tiles
setblock -26 215 26 minecraft:sea_lantern
fill 26 210 26 26 214 26 minecraft:deepslate_tiles
setblock 26 215 26 minecraft:sea_lantern
fill -25 210 9 -13 210 14 minecraft:spruce_planks
fill 13 210 9 25 210 14 minecraft:spruce_planks
fill -8 209 20 8 209 28 minecraft:dark_oak_planks
fill -16 210 -25 16 210 -24 minecraft:cyan_terracotta
fill -3 210 29 3 212 29 minecraft:air
fill -3 209 29 3 209 40 minecraft:tuff_bricks
scoreboard players set #planet1 hs_wait 1
tp @s 0.5 210 37.5 180 0
forceload remove -47 -43 47 44
setblock -1 210 38 minecraft:oak_sign[rotation=8,waterlogged=false]
data merge block -1 210 38 {front_text:{has_glowing_text:1b,messages:['{"text":"CẢNH BÁO"}','{"text":"Nhật quang thiêu nóng"}','{"text":"Đọc Sổ Hành Hương"}','""']}}
setblock -2 210 35 minecraft:oak_sign[rotation=8]
data merge block -2 210 35 {front_text:{has_glowing_text:1b,messages:['{"text":"DẤU III"}','{"text":"Mở Lộ Trình"}','{"text":"/trigger ho_so set 7"}','""']}}
