execute store success score #helios_q0 hs_wait run place template ashes:solar/hub_q0 -227 224 -35
execute store success score #helios_q1 hs_wait run place template ashes:solar/hub_q1 -192 224 -35
execute store success score #helios_q2 hs_wait run place template ashes:solar/hub_q2 -227 224 0
execute store success score #helios_q3 hs_wait run place template ashes:solar/hub_q3 -192 224 0
execute unless score #helios_q0 hs_wait matches 1 run return 0
execute unless score #helios_q1 hs_wait matches 1 run return 0
execute unless score #helios_q2 hs_wait matches 1 run return 0
execute unless score #helios_q3 hs_wait matches 1 run return 0
setblock -197 227 -3 minecraft:sea_lantern
setblock -196 226 -2 minecraft:oak_sign[rotation=0,waterlogged=false]
data merge block -196 226 -2 {front_text:{messages:['{"text":"Sao Thủy"}','""','"Đã có Tinh Cầu"','""'],has_glowing_text:1b}}
setblock -185 227 -4 minecraft:sea_lantern
setblock -184 226 -3 minecraft:oak_sign[rotation=0,waterlogged=false]
data merge block -184 226 -3 {front_text:{messages:['{"text":"Sao Kim"}','""','"Đã có Tinh Cầu"','""'],has_glowing_text:1b}}
setblock -181 227 9 minecraft:sea_lantern
setblock -180 226 10 minecraft:oak_sign[rotation=0,waterlogged=false]
data merge block -180 226 10 {front_text:{messages:['{"text":"Sao Hỏa"}','""','"Đã có Tinh Cầu"','""'],has_glowing_text:1b}}
setblock -205 227 -11 minecraft:sea_lantern
setblock -204 226 -10 minecraft:oak_sign[rotation=0,waterlogged=false]
data merge block -204 226 -10 {front_text:{messages:['{"text":"Sao Mộc"}','""','"Đã có Tinh Cầu"','""'],has_glowing_text:1b}}
setblock -176 227 -14 minecraft:sea_lantern
setblock -175 226 -13 minecraft:oak_sign[rotation=0,waterlogged=false]
data merge block -175 226 -13 {front_text:{messages:['{"text":"Sao Thổ"}','""','"Đã có Tinh Cầu"','""'],has_glowing_text:1b}}
setblock -203 227 21 minecraft:sea_lantern
setblock -202 226 22 minecraft:oak_sign[rotation=0,waterlogged=false]
data merge block -202 226 22 {front_text:{messages:['{"text":"Sao Thiên Vương"}','""','"Đã có Tinh Cầu"','""'],has_glowing_text:1b}}
setblock -164 227 11 minecraft:sea_lantern
setblock -163 226 12 minecraft:oak_sign[rotation=0,waterlogged=false]
data merge block -163 226 12 {front_text:{messages:['{"text":"Sao Hải Vương"}','""','"Đã có Tinh Cầu"','""'],has_glowing_text:1b}}
setblock -199 227 8 minecraft:sea_lantern
setblock -198 226 9 minecraft:oak_sign[rotation=0,waterlogged=false]
data merge block -198 226 9 {front_text:{messages:['{"text":"Trái Đất"}','""','"Đã có Tinh Cầu"','""'],has_glowing_text:1b}}
fill -194 226 7 -190 226 11 minecraft:ochre_froglight
summon minecraft:interaction -191.5 226 9.5 {Tags:["hs_gate9"],width:3.0f,height:2.0f,response:1b}
scoreboard players set #helios_abbey hs_wait 1
forceload remove -227 -35 -157 40
