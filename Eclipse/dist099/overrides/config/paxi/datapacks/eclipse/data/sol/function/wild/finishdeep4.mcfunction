summon marker ~-37 ~6 ~2 {Tags:["sol_sealed","vault_deep4"]}
summon marker ~37 ~6 ~2 {Tags:["sol_sealed","vault_deep4"]}
summon marker ~0 ~7 ~-26 {Tags:["sol_sealed","vault_deep4","sol_core"]}
execute at @s run function sol:wild/deep
forceload remove ~-56 ~-46 ~56 ~46
kill @s
