execute if score @s td matches 8 run function sol:unlock
execute at @e[type=marker,tag=court,limit=1] run summon awakened:overseer ~ ~1 ~ {Tags:["keeper"],PersistenceRequired:1b}
scoreboard players set #phase bell 0
