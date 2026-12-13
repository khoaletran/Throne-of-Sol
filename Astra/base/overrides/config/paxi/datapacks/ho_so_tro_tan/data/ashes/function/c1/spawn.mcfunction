execute if entity @e[type=awakened:overseer,tag=hs_c1,distance=..90] run tellraw @s {"text":"Boss của chương đang ở trong sân.","color":"yellow"}
execute unless entity @e[type=awakened:overseer,tag=hs_c1,distance=..90] run summon awakened:overseer 0.5 210 -10.5 {Tags:["hs_c1"],PersistenceRequired:1b}
