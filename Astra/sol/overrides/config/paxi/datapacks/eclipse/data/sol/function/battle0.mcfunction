execute unless entity @e[tag=keeper0,distance=..110] run kill @e[tag=hot0]
execute unless entity @e[tag=keeper0,distance=..110] run kill @e[tag=lane0]
execute if dimension sol:thuy unless entity @e[tag=keeper0,distance=..110] at @e[tag=court0,limit=1] run summon awakened:overseer ~ ~1 ~ {Tags:["keeper0"],PersistenceRequired:1b}
scoreboard players set #phase0 bell 0
