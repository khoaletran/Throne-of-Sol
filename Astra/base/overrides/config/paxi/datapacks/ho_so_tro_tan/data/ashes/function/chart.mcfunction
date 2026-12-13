execute if score @s hs_stage matches 1 if score @s ho_so matches 8 run function ashes:keys/c1/map
execute if score @s hs_stage matches 2 if score @s ho_so matches 8 run function ashes:keys/c2/map
execute if score @s hs_stage matches 3 if score @s ho_so matches 8 run function ashes:keys/c3/map
execute if score @s hs_stage matches 4 if score @s ho_so matches 8 run function ashes:keys/c4/map
execute if score @s hs_stage matches 5 if score @s ho_so matches 8 run function ashes:keys/c5/map
execute if score @s hs_stage matches 6 if score @s ho_so matches 8 run function ashes:keys/c6/map
execute if score @s hs_stage matches 7 if score @s ho_so matches 8 run function ashes:keys/c7/map
execute if score @s hs_stage matches 8 if score @s ho_so matches 8 run function ashes:keys/c8/map
execute if score @s ho_so matches 9..10 run tellraw @s {"text":"[ Ấn sau khi qua cổng ]","color":"aqua","underlined":true,"clickEvent":{"action":"run_command","value":"/trigger ho_so set 16"}}
