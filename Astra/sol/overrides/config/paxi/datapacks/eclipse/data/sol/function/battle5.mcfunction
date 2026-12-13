execute unless entity @e[tag=keeper5,distance=..110] run kill @e[tag=hot5]
execute unless entity @e[tag=keeper5,distance=..110] run kill @e[tag=lane5]
execute if dimension sol:bang unless entity @e[tag=keeper5,distance=..110] at @e[tag=court5,limit=1] run summon cataclysm:maledictus ~ ~1 ~ {Tags:["keeper5"],PersistenceRequired:1b}
scoreboard players set #phase5 bell 0
