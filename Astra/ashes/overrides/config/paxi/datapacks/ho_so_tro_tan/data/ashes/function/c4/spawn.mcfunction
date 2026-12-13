execute if entity @e[type=cataclysm:ignis,tag=hs_c4,distance=..90] run tellraw @s {"text":"Boss của chương đang ở trong sân.","color":"yellow"}
execute unless entity @e[type=cataclysm:ignis,tag=hs_c4,distance=..90] run summon cataclysm:ignis 0.5 218 -10.5 {Tags:["hs_c4"],PersistenceRequired:1b}
