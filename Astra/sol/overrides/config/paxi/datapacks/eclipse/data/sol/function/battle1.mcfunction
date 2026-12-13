execute unless entity @e[tag=keeper1,distance=..110] run kill @e[tag=hot1]
execute unless entity @e[tag=keeper1,distance=..110] run kill @e[tag=lane1]
execute if dimension sol:kim unless entity @e[tag=keeper1,distance=..110] at @e[tag=court1,limit=1] run summon cataclysm:netherite_monstrosity ~ ~1 ~ {Tags:["keeper1"],PersistenceRequired:1b}
scoreboard players set #phase1 bell 0
