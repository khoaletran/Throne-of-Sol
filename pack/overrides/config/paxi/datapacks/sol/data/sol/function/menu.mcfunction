execute if score @s race matches 0 if score @s tdmenu matches 1..4 run scoreboard players operation @s race = @s tdmenu
execute if score @s race matches 0 run tellraw @s ["", {"text": " [Người] ", "color": "aqua", "clickEvent": {"action": "run_command", "value": "/trigger tdmenu set 1"}}, {"text": " [Điểu tộc] ", "color": "aqua", "clickEvent": {"action": "run_command", "value": "/trigger tdmenu set 2"}}, {"text": " [Người Lùn] ", "color": "aqua", "clickEvent": {"action": "run_command", "value": "/trigger tdmenu set 3"}}, {"text": " [Tộc Băng] ", "color": "aqua", "clickEvent": {"action": "run_command", "value": "/trigger tdmenu set 4"}}]
execute if score @s race matches 1.. run tellraw @s ["", {"text": " [Xin ấn] ", "color": "aqua", "clickEvent": {"action": "run_command", "value": "/trigger tdmenu set 5"}}, {"text": " [Tắt dấu] ", "color": "aqua", "clickEvent": {"action": "run_command", "value": "/trigger tdmenu set 6"}}, {"text": " [Xin chìa] ", "color": "aqua", "clickEvent": {"action": "run_command", "value": "/trigger tdmenu set 7"}}]
execute if score @s tdmenu matches 5 if score @s td matches 2..3 run function sol:seal
execute if score @s tdmenu matches 6 run scoreboard players set @s nav 0
execute if score @s tdmenu matches 7 if score @s td matches 4 run function sol:key
scoreboard players set @s tdmenu 0
