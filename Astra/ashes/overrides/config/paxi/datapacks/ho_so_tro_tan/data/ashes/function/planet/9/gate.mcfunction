execute unless entity @s[tag=ast_sun] run return run function ashes:astra/status
scoreboard players set @s hs_gate_try 0
execute if score @s hs_stage matches 9 if score @s hs_open matches 1 if dimension unbound:low_sun positioned -192 226 0 if entity @s[distance=..52] if score #helios_abbey hs_wait matches 1 run scoreboard players set @s hs_gate_try 1
execute if score @s hs_gate_try matches 1 run function ashes:c9/travel
execute unless score @s hs_gate_try matches 1 run tellraw @s {"text":"Cổng Mặt Trời chưa mở cho chương của bạn.","color":"gray"}
