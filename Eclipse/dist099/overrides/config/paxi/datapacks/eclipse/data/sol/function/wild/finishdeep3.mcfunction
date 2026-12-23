setblock ~-36 ~6 ~3 chest[facing=south]{LootTable:"sol:wild/deep3"}
summon minecraft:breeze ~-37.5 ~6 ~3.5 {PersistenceRequired:1b,Size:1,Tags:["wildguard"]}
setblock ~38 ~6 ~3 chest[facing=south]{LootTable:"sol:wild/deep3"}
summon minecraft:breeze ~36.5 ~6 ~3.5 {PersistenceRequired:1b,Size:1,Tags:["wildguard"]}
setblock ~1 ~7 ~-25 chest[facing=south]{LootTable:"sol:wild/deep3_core"}
summon minecraft:breeze ~-0.5 ~7 ~-24.5 {PersistenceRequired:1b,Size:1,Tags:["wildguard"]}
summon cataclysm:the_watcher ~2 ~7 ~-24 {Tags:["wildelite"],PersistenceRequired:1b,Awaken:1b}
execute at @s run function sol:wild/deep
forceload remove ~-56 ~-46 ~56 ~46
kill @s
