execute if entity @e[type=awakened:leviathan,tag=hs_c2,distance=..90] run tellraw @s {"text":"Boss của chương đang ở trong sân.","color":"yellow"}
execute unless entity @e[type=awakened:leviathan,tag=hs_c2,distance=..90] run summon awakened:leviathan 0.5 210 -10.5 {Tags:["hs_c2"],PersistenceRequired:1b}
