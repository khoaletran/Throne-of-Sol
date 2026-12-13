execute unless entity @e[tag=keeper3,distance=..110] run kill @e[tag=hot3]
execute unless entity @e[tag=keeper3,distance=..110] run kill @e[tag=lane3]
execute if dimension sol:moc unless entity @e[tag=keeper3,distance=..110] at @e[tag=court3,limit=1] run summon cataclysm:ender_guardian ~ ~1 ~ {Tags:["keeper3"],PersistenceRequired:1b}
scoreboard players set #phase3 bell 0
