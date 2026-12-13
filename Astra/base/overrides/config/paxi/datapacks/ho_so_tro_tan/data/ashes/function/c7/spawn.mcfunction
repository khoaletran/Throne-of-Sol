execute if entity @e[type=cataclysm:ender_guardian,tag=hs_c7,distance=..90] run tellraw @s {"text":"Boss của chương đang ở trong sân.","color":"yellow"}
execute unless entity @e[type=cataclysm:ender_guardian,tag=hs_c7,distance=..90] run summon cataclysm:ender_guardian 0.5 218 -10.5 {Tags:["hs_c7"],PersistenceRequired:1b}
