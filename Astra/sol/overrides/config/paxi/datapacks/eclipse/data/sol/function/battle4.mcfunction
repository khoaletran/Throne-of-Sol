execute unless entity @e[tag=keeper4,distance=..110] run kill @e[tag=hot4]
execute unless entity @e[tag=keeper4,distance=..110] run kill @e[tag=lane4]
execute if dimension sol:tho unless entity @e[tag=keeper4,distance=..110] at @e[tag=court4,limit=1] run summon cataclysm:ancient_remnant ~ ~1 ~ {has_necklace:1b,Tags:["keeper4"],PersistenceRequired:1b}
scoreboard players set #phase4 bell 0
