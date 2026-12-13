scoreboard players set @s hs_gate_try 0
execute if score @s hs_stage matches 10 run function ashes:evidence
execute if score @s hs_stage matches 1 if score @s hs_key matches 1 if dimension unbound:mercury positioned 0 210 0 if entity @s[distance=..85] run scoreboard players set @s hs_gate_try 2
execute if score @s hs_stage matches 2 if score @s hs_key matches 2 if dimension unbound:venus positioned 0 210 0 if entity @s[distance=..85] run scoreboard players set @s hs_gate_try 2
execute if score @s hs_stage matches 3 if score @s hs_key matches 3 if dimension unbound:mars positioned 0 198 0 if entity @s[distance=..85] run scoreboard players set @s hs_gate_try 2
execute if score @s hs_stage matches 4 if score @s hs_key matches 4 if dimension unbound:jupiter positioned 0 218 0 if entity @s[distance=..85] run scoreboard players set @s hs_gate_try 2
execute if score @s hs_stage matches 5 if score @s hs_key matches 5 if dimension unbound:saturn positioned 0 218 0 if entity @s[distance=..85] run scoreboard players set @s hs_gate_try 2
execute if score @s hs_stage matches 6 if score @s hs_key matches 6 if dimension unbound:uranus positioned 0 218 0 if entity @s[distance=..85] run scoreboard players set @s hs_gate_try 2
execute if score @s hs_stage matches 7 if score @s hs_key matches 7 if dimension unbound:neptune positioned 0 218 0 if entity @s[distance=..85] run scoreboard players set @s hs_gate_try 2
execute if score @s hs_stage matches 8 if score @s hs_key matches 8 if dimension minecraft:overworld positioned 32768 291 0 if entity @s[distance=..85] run scoreboard players set @s hs_gate_try 2
execute if score @s hs_stage matches 9 if score @s hs_open matches 1 if dimension unbound:low_sun positioned 0 224 0 if entity @s[distance=..85] run scoreboard players set @s hs_gate_try 2
execute if score @s hs_stage matches 1 if score @s hs_key matches 1 if score @s hs_gate_try matches 0 if dimension ashes:archive positioned -1536 101 1 if entity @s[distance=..54] run scoreboard players set @s hs_gate_try 1
execute if score @s hs_stage matches 2 if score @s hs_key matches 2 if score @s hs_gate_try matches 0 if dimension ashes:archive positioned -1536 101 1 if entity @s[distance=..54] run scoreboard players set @s hs_gate_try 1
execute if score @s hs_stage matches 3 if score @s hs_key matches 3 if score @s hs_gate_try matches 0 if dimension ashes:archive positioned -1536 101 1 if entity @s[distance=..54] run scoreboard players set @s hs_gate_try 1
execute if score @s hs_stage matches 4 if score @s hs_key matches 4 if score @s hs_gate_try matches 0 if dimension ashes:archive positioned -1536 101 1 if entity @s[distance=..54] run scoreboard players set @s hs_gate_try 1
execute if score @s hs_stage matches 5 if score @s hs_key matches 5 if score @s hs_gate_try matches 0 if dimension ashes:archive positioned -1536 101 1 if entity @s[distance=..54] run scoreboard players set @s hs_gate_try 1
execute if score @s hs_stage matches 6 if score @s hs_key matches 6 if score @s hs_gate_try matches 0 if dimension ashes:archive positioned -1536 101 1 if entity @s[distance=..54] run scoreboard players set @s hs_gate_try 1
execute if score @s hs_stage matches 7 if score @s hs_key matches 7 if score @s hs_gate_try matches 0 if dimension ashes:archive positioned -1536 101 1 if entity @s[distance=..54] run scoreboard players set @s hs_gate_try 1
execute if score @s hs_stage matches 8 if score @s hs_key matches 8 if score @s hs_gate_try matches 0 if dimension ashes:archive positioned -1536 101 1 if entity @s[distance=..54] run scoreboard players set @s hs_gate_try 1
execute if score @s hs_stage matches 9 if score @s hs_open matches 1 if score @s hs_gate_try matches 0 if dimension unbound:low_sun positioned -192 226 0 if entity @s[distance=..52] if score #helios_abbey hs_wait matches 1 run scoreboard players set @s hs_gate_try 1
execute if score @s hs_stage matches 1 if score @s hs_gate_try matches 1 run function ashes:c1/travel
execute if score @s hs_stage matches 2 if score @s hs_gate_try matches 1 run function ashes:c2/travel
execute if score @s hs_stage matches 3 if score @s hs_gate_try matches 1 run function ashes:c3/travel
execute if score @s hs_stage matches 4 if score @s hs_gate_try matches 1 run function ashes:c4/travel
execute if score @s hs_stage matches 5 if score @s hs_gate_try matches 1 run function ashes:c5/travel
execute if score @s hs_stage matches 6 if score @s hs_gate_try matches 1 run function ashes:c6/travel
execute if score @s hs_stage matches 7 if score @s hs_gate_try matches 1 run function ashes:c7/travel
execute if score @s hs_stage matches 8 if score @s hs_gate_try matches 1 run function ashes:c8/travel
execute if score @s hs_stage matches 9 if score @s hs_gate_try matches 1 run function ashes:c9/travel
execute if score @s hs_stage matches 9 if score @s hs_open matches 1 if score @s hs_gate_try matches 0 run function ashes:hub/travel
execute if score @s hs_gate_try matches 2 run tellraw @s {"text":"Đã ở đúng vùng. Đi tới đài giữa sân rồi mở trận.","color":"green"}
execute if score @s hs_stage matches 1 if score @s hs_key matches 1 if score @s hs_gate_try matches 0 run function ashes:hub/travel
execute if score @s hs_stage matches 1 unless score @s hs_key matches 1 run tellraw @s {"text":"Cần đánh boss giữ chìa trong Overworld để mở cổng.","color":"yellow"}
execute if score @s hs_stage matches 2 if score @s hs_key matches 2 if score @s hs_gate_try matches 0 run function ashes:hub/travel
execute if score @s hs_stage matches 2 unless score @s hs_key matches 2 run tellraw @s {"text":"Cần đánh boss giữ chìa trong Overworld để mở cổng.","color":"yellow"}
execute if score @s hs_stage matches 3 if score @s hs_key matches 3 if score @s hs_gate_try matches 0 run function ashes:hub/travel
execute if score @s hs_stage matches 3 unless score @s hs_key matches 3 run tellraw @s {"text":"Cần đánh boss giữ chìa trong Overworld để mở cổng.","color":"yellow"}
execute if score @s hs_stage matches 4 if score @s hs_key matches 4 if score @s hs_gate_try matches 0 run function ashes:hub/travel
execute if score @s hs_stage matches 4 unless score @s hs_key matches 4 run tellraw @s {"text":"Cần đánh boss giữ chìa trong Overworld để mở cổng.","color":"yellow"}
execute if score @s hs_stage matches 5 if score @s hs_key matches 5 if score @s hs_gate_try matches 0 run function ashes:hub/travel
execute if score @s hs_stage matches 5 unless score @s hs_key matches 5 run tellraw @s {"text":"Cần đánh boss giữ chìa trong Overworld để mở cổng.","color":"yellow"}
execute if score @s hs_stage matches 6 if score @s hs_key matches 6 if score @s hs_gate_try matches 0 run function ashes:hub/travel
execute if score @s hs_stage matches 6 unless score @s hs_key matches 6 run tellraw @s {"text":"Cần đánh boss giữ chìa trong Overworld để mở cổng.","color":"yellow"}
execute if score @s hs_stage matches 7 if score @s hs_key matches 7 if score @s hs_gate_try matches 0 run function ashes:hub/travel
execute if score @s hs_stage matches 7 unless score @s hs_key matches 7 run tellraw @s {"text":"Cần đánh boss giữ chìa trong Overworld để mở cổng.","color":"yellow"}
execute if score @s hs_stage matches 8 if score @s hs_key matches 8 if score @s hs_gate_try matches 0 run function ashes:hub/travel
execute if score @s hs_stage matches 8 unless score @s hs_key matches 8 run tellraw @s {"text":"Cần đánh boss giữ chìa trong Overworld để mở cổng.","color":"yellow"}
