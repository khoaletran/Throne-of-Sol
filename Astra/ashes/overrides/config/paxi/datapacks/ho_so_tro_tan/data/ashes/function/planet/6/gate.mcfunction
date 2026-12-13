scoreboard players set @s hs_gate_try 0
execute if score @s hs_stage matches 6 if score @s hs_key matches 6 if dimension ashes:archive positioned -1536 101 1 if entity @s[distance=..54] run scoreboard players set @s hs_gate_try 1
execute if score @s hs_gate_try matches 1 run function ashes:c6/travel
execute unless score @s hs_gate_try matches 1 run tellraw @s {"text":"Cổng Sao Thiên Vương chưa mở. Hạ boss giữ chìa trong Overworld trước.","color":"gray"}
