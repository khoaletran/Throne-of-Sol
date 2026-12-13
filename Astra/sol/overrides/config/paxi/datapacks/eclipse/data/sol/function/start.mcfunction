execute in minecraft:overworld at @e[type=marker,tag=hub,limit=1] run tp @s ~ ~ ~6 180 0
execute at @s run spawnpoint @s ~ ~ ~
scoreboard players set @s td 0
scoreboard players set @s race 0
scoreboard players set @s nav 0
scoreboard players enable @s tdmenu
tellraw @s {"text":"Khế ước mở khi Tu viện sẵn sàng. Sau khi chốt, chạm người dẫn đường.","color":"gold"}
