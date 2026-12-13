scoreboard players set @s hs_gate_try 0
execute if score @s hs_stage matches 5 if score @s hs_key matches 5 if dimension ashes:archive positioned -1536 101 1 if entity @s[distance=..54] run scoreboard players set @s hs_gate_try 1
execute if score @s hs_gate_try matches 1 run function ashes:c5/travel
execute unless score @s hs_gate_try matches 1 run tellraw @s {"text":"Cổng Sao Thổ chưa mở. Hạ boss giữ chìa trong Overworld trước.","color":"gray"}
