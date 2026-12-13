execute if entity @e[type=cataclysm:the_harbinger,tag=hs_c6,distance=..90] run tellraw @s {"text":"Boss của chương đang ở trong sân.","color":"yellow"}
execute unless entity @e[type=cataclysm:the_harbinger,tag=hs_c6,distance=..90] run summon cataclysm:the_harbinger 0.5 218 -10.5 {Tags:["hs_c6"],PersistenceRequired:1b}
