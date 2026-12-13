execute in minecraft:overworld at @e[type=marker,tag=hub,limit=1] run tp @s ~ ~ ~6 180 0
execute at @s run spawnpoint @s ~ ~ ~
scoreboard players set @s td 0
scoreboard players set @s race 0
scoreboard players set @s nav 0
scoreboard players enable @s tdmenu
tellraw @s {"text": "Chọn tộc trong chat rồi chạm Hộ Vệ. /trigger tdmenu để mở lại.", "color": "gold"}
tellraw @s ["", {"text": " [Người] ", "color": "aqua", "clickEvent": {"action": "run_command", "value": "/trigger tdmenu set 1"}}, {"text": " [Điểu tộc] ", "color": "aqua", "clickEvent": {"action": "run_command", "value": "/trigger tdmenu set 2"}}, {"text": " [Người Lùn] ", "color": "aqua", "clickEvent": {"action": "run_command", "value": "/trigger tdmenu set 3"}}, {"text": " [Tộc Băng] ", "color": "aqua", "clickEvent": {"action": "run_command", "value": "/trigger tdmenu set 4"}}]
