execute unless entity @e[tag=keeper6,distance=..110] run kill @e[tag=hot6]
execute unless entity @e[tag=keeper6,distance=..110] run kill @e[tag=lane6]
execute if dimension sol:hai unless entity @e[tag=keeper6,distance=..110] at @e[tag=court6,limit=1] run summon awakened:leviathan ~ ~1 ~ {Tags:["keeper6"],PersistenceRequired:1b}
scoreboard players set #phase6 bell 0
