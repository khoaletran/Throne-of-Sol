execute if entity @e[type=awakened:varkos,tag=hs_c8,distance=..90] run tellraw @s {"text":"Boss của chương đang ở trong sân.","color":"yellow"}
execute unless entity @e[type=awakened:varkos,tag=hs_c8,distance=..90] run summon awakened:varkos 32768.5 291 -10.5 {Tags:["hs_c8"],PersistenceRequired:1b}
