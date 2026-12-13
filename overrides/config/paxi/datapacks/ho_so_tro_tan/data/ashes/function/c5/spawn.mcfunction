execute if entity @e[type=cataclysm:maledictus,tag=hs_c5,distance=..90] run tellraw @s {"text":"Boss của chương đang ở trong sân.","color":"yellow"}
execute unless entity @e[type=cataclysm:maledictus,tag=hs_c5,distance=..90] run summon cataclysm:maledictus 0.5 218 -10.5 {Tags:["hs_c5"],PersistenceRequired:1b}
