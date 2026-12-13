execute if score @s race matches 1.. run tellraw @s ["", {"text": " [Xin ấn] ", "color": "aqua", "clickEvent": {"action": "run_command", "value": "/trigger tdmenu set 5"}}, {"text": " [Tắt dấu] ", "color": "aqua", "clickEvent": {"action": "run_command", "value": "/trigger tdmenu set 6"}}, {"text": " [Xin chìa] ", "color": "aqua", "clickEvent": {"action": "run_command", "value": "/trigger tdmenu set 7"}}]
execute if score @s tdmenu matches 6 run scoreboard players set @s nav 0
execute if score @s tdmenu matches 5 if score @s td matches 2..3 run function sol:seal0
execute if score @s tdmenu matches 7 if score @s td matches 4 run function sol:key0
execute if score @s tdmenu matches 5 if score @s td matches 12..13 run function sol:seal1
execute if score @s tdmenu matches 7 if score @s td matches 14 run function sol:key1
execute if score @s tdmenu matches 5 if score @s td matches 22..23 run function sol:seal2
execute if score @s tdmenu matches 7 if score @s td matches 24 run function sol:key2
execute if score @s tdmenu matches 5 if score @s td matches 32..33 run function sol:seal3
execute if score @s tdmenu matches 7 if score @s td matches 34 run function sol:key3
execute if score @s tdmenu matches 5 if score @s td matches 42..43 run function sol:seal4
execute if score @s tdmenu matches 7 if score @s td matches 44 run function sol:key4
execute if score @s tdmenu matches 5 if score @s td matches 52..53 run function sol:seal5
execute if score @s tdmenu matches 7 if score @s td matches 54 run function sol:key5
execute if score @s tdmenu matches 5 if score @s td matches 62..63 run function sol:seal6
execute if score @s tdmenu matches 7 if score @s td matches 64 run function sol:key6
execute if score @s tdmenu matches 5 if score @s td matches 72..73 run function sol:seal7
execute if score @s tdmenu matches 7 if score @s td matches 74 run function sol:key7
scoreboard players set @s tdmenu 0
