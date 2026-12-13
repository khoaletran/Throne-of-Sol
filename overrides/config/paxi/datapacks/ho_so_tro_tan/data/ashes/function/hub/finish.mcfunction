setblock -1540 101 -2 minecraft:oak_sign[rotation=0,waterlogged=false]
data merge block -1540 101 -2 {front_text:{color:"black",has_glowing_text:1b,messages:['{"text":"01"}','{"text":"Sao Thủy"}','{"text":"Hộ Vệ"}','{"text":""}']}}
setblock -1528 101 -3 minecraft:oak_sign[rotation=0,waterlogged=false]
data merge block -1528 101 -3 {front_text:{color:"black",has_glowing_text:1b,messages:['{"text":"02"}','{"text":"Sao Kim"}','{"text":"Hộ Vệ"}','{"text":""}']}}
setblock -1524 101 10 minecraft:oak_sign[rotation=0,waterlogged=false]
data merge block -1524 101 10 {front_text:{color:"black",has_glowing_text:1b,messages:['{"text":"03"}','{"text":"Sao Hỏa"}','{"text":"Hộ Vệ"}','{"text":""}']}}
setblock -1548 101 -10 minecraft:oak_sign[rotation=0,waterlogged=false]
data merge block -1548 101 -10 {front_text:{color:"black",has_glowing_text:1b,messages:['{"text":"04"}','{"text":"Sao Mộc"}','{"text":"Hộ Vệ"}','{"text":""}']}}
setblock -1519 101 -13 minecraft:oak_sign[rotation=0,waterlogged=false]
data merge block -1519 101 -13 {front_text:{color:"black",has_glowing_text:1b,messages:['{"text":"05"}','{"text":"Sao Thổ"}','{"text":"Hộ Vệ"}','{"text":""}']}}
setblock -1546 101 22 minecraft:oak_sign[rotation=0,waterlogged=false]
data merge block -1546 101 22 {front_text:{color:"black",has_glowing_text:1b,messages:['{"text":"06"}','{"text":"Sao Thiên Vương"}','{"text":"Hộ Vệ"}','{"text":""}']}}
setblock -1507 101 12 minecraft:oak_sign[rotation=0,waterlogged=false]
data merge block -1507 101 12 {front_text:{color:"black",has_glowing_text:1b,messages:['{"text":"07"}','{"text":"Sao Hải Vương"}','{"text":"Hộ Vệ"}','{"text":""}']}}
setblock -1542 101 9 minecraft:oak_sign[rotation=0,waterlogged=false]
data merge block -1542 101 9 {front_text:{color:"black",has_glowing_text:1b,messages:['{"text":"08"}','{"text":"Trái Đất"}','{"text":"Hộ Vệ"}','{"text":""}']}}
summon minecraft:villager -1535.5 103 -26.5 {Tags:["hs_solar_guide"],CustomName:'{"text":"Mặt Trời · Hộ Vệ Dẫn Đường","color":"gold"}',CustomNameVisible:1b,Invulnerable:1b,NoAI:1b,Silent:1b,PersistenceRequired:1b}
summon minecraft:interaction -1535.5 103 -24.5 {Tags:["hs_dacall","hs_solar_guide"],width:1.4f,height:1.5f,response:1b}
scoreboard players set #solar_ready hs_wait 1
scoreboard players set #solar_stage hs_wait 0
tp @s -1535.5 101 35.5 180 0
function ashes:hub/restore_altar
execute unless entity @e[type=minecraft:interaction,tag=hs_gate1,distance=..70] run summon minecraft:interaction -1539.5 101 -1.5 {Tags:["hs_gate1"],width:1.0f,height:1.3f,response:1b}
execute unless entity @e[type=minecraft:interaction,tag=hs_gate2,distance=..70] run summon minecraft:interaction -1527.5 101 -2.5 {Tags:["hs_gate2"],width:1.0f,height:1.3f,response:1b}
execute unless entity @e[type=minecraft:interaction,tag=hs_gate3,distance=..70] run summon minecraft:interaction -1523.5 101 10.5 {Tags:["hs_gate3"],width:1.0f,height:1.3f,response:1b}
execute unless entity @e[type=minecraft:interaction,tag=hs_gate4,distance=..70] run summon minecraft:interaction -1547.5 101 -9.5 {Tags:["hs_gate4"],width:1.0f,height:1.3f,response:1b}
execute unless entity @e[type=minecraft:interaction,tag=hs_gate5,distance=..70] run summon minecraft:interaction -1518.5 101 -12.5 {Tags:["hs_gate5"],width:1.0f,height:1.3f,response:1b}
execute unless entity @e[type=minecraft:interaction,tag=hs_gate6,distance=..70] run summon minecraft:interaction -1545.5 101 22.5 {Tags:["hs_gate6"],width:1.0f,height:1.3f,response:1b}
execute unless entity @e[type=minecraft:interaction,tag=hs_gate7,distance=..70] run summon minecraft:interaction -1506.5 101 12.5 {Tags:["hs_gate7"],width:1.0f,height:1.3f,response:1b}
execute unless entity @e[type=minecraft:interaction,tag=hs_gate8,distance=..70] run summon minecraft:interaction -1541.5 101 9.5 {Tags:["hs_gate8"],width:1.0f,height:1.3f,response:1b}
execute unless entity @e[type=minecraft:interaction,tag=hs_gate9,distance=..70] run summon minecraft:interaction -1535.5 101 9.5 {Tags:["hs_gate9"],width:1.0f,height:1.3f,response:1b}
setblock -1536 100 9 minecraft:ochre_froglight
