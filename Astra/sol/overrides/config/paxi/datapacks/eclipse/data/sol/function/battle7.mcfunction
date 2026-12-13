execute unless entity @e[tag=keeper7,distance=..110] run kill @e[tag=hot7]
execute unless entity @e[tag=keeper7,distance=..110] run kill @e[tag=lane7]
execute if dimension minecraft:overworld unless entity @e[tag=keeper7,distance=..110] at @e[tag=court7,limit=1] run summon awakened:arbiter ~ ~1 ~ {Tags:["keeper7"],PersistenceRequired:1b}
scoreboard players set #phase7 bell 0
