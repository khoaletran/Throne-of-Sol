execute if score @s race matches 1.. if score @s td matches 0 run function sol:vow
execute if score @s race matches 1.. run tellraw @s ["", {"text": " [Xin ấn] ", "color": "aqua", "clickEvent": {"action": "run_command", "value": "/trigger tdmenu set 5"}}, {"text": " [Tắt dấu] ", "color": "aqua", "clickEvent": {"action": "run_command", "value": "/trigger tdmenu set 6"}}, {"text": " [Xin chìa] ", "color": "aqua", "clickEvent": {"action": "run_command", "value": "/trigger tdmenu set 7"}}]
function sol:story/menu
