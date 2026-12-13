execute unless entity @e[tag=keeper8,distance=..110] run kill @e[tag=hot8]
execute unless entity @e[tag=keeper8,distance=..110] run kill @e[tag=lane8]
execute if dimension sol:nhat unless entity @e[tag=keeper8,distance=..110] at @e[tag=court8,limit=1] run summon cataclysm:ignis ~ ~1 ~ {Tags:["keeper8"],PersistenceRequired:1b}
scoreboard players set #phase8 bell 0
