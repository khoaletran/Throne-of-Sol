execute unless entity @e[tag=keeper2,distance=..110] run kill @e[tag=hot2]
execute unless entity @e[tag=keeper2,distance=..110] run kill @e[tag=lane2]
execute if dimension sol:hoa unless entity @e[tag=keeper2,distance=..110] at @e[tag=court2,limit=1] run summon awakened:varkos ~ ~1 ~ {Tags:["keeper2"],PersistenceRequired:1b}
scoreboard players set #phase2 bell 0
