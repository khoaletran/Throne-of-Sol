execute if entity @e[type=awakened:arbiter,tag=hs_c9,distance=..90] run tellraw @s {"text":"Boss của chương đang ở trong sân.","color":"yellow"}
execute unless entity @e[type=awakened:arbiter,tag=hs_c9,distance=..90] run summon awakened:arbiter 0.5 224 -10.5 {Tags:["hs_c9"],PersistenceRequired:1b,CustomName:'{"text":"Mặt Trời, Kẻ Độc Chiếm","color":"gold"}',CustomNameVisible:1b}
