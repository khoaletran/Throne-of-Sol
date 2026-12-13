execute if entity @e[type=awakened:archevoker,tag=hs_c3,distance=..90] run tellraw @s {"text":"Boss của chương đang ở trong sân.","color":"yellow"}
execute unless entity @e[type=awakened:archevoker,tag=hs_c3,distance=..90] run summon awakened:archevoker 0.5 198 -10.5 {Tags:["hs_c3"],PersistenceRequired:1b}
