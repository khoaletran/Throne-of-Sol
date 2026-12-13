execute store success score #planet2_q0 hs_wait run place template ashes:planet/venus_0 -47 205 -43
execute store success score #planet2_q1 hs_wait run place template ashes:planet/venus_1 0 205 -43
execute store success score #planet2_q2 hs_wait run place template ashes:planet/venus_2 -47 205 0
execute store success score #planet2_q3 hs_wait run place template ashes:planet/venus_3 0 205 0
execute unless score #planet2_q0 hs_wait matches 1 run return 0
execute unless score #planet2_q1 hs_wait matches 1 run return 0
execute unless score #planet2_q2 hs_wait matches 1 run return 0
execute unless score #planet2_q3 hs_wait matches 1 run return 0
scoreboard players set #planet2 hs_wait 1
tp @s 0.5 210 37.5 180 0
forceload remove -47 -43 47 44
setblock -1 210 38 minecraft:oak_sign[rotation=8,waterlogged=false]
data merge block -1 210 38 {front_text:{has_glowing_text:1b,messages:['{"text":"CẢNH BÁO"}','{"text":"Mưa axit đọng ngoài mái"}','{"text":"Đọc Sổ Hành Hương"}','""']}}
setblock -2 210 35 minecraft:oak_sign[rotation=8]
data merge block -2 210 35 {front_text:{has_glowing_text:1b,messages:['{"text":"DẤU III"}','{"text":"Mở Lộ Trình"}','{"text":"/trigger ho_so set 7"}','""']}}
