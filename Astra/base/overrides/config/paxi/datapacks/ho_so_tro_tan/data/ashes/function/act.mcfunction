execute if score @s ho_so matches 1 run function ashes:journal
execute if score @s ho_so matches 2 run function ashes:travel
execute if score @s ho_so matches 3 run function ashes:solve
execute if score @s ho_so matches 4 run function ashes:fight
execute if score @s ho_so matches 5 run function ashes:return
execute if score @s ho_so matches 6 run function ashes:evidence
execute if score @s ho_so matches 7 run function ashes:survey
execute if score @s ho_so matches 8..10 run function ashes:chart
execute if score @s ho_so matches 11 run function ashes:side/menu
execute if score @s ho_so matches 12 run function ashes:hub/travel
execute if score @s ho_so matches 13 run function ashes:hub/dialogue
execute if score @s ho_so matches 14 run function ashes:epic/manual
execute if score @s ho_so matches 16 if dimension unbound:mercury if score @s hs_stage matches 1 run tellraw @s {"text":"[ Xin Ấn công trình ]","color":"aqua","underlined":true,"clickEvent":{"action":"run_command","value":"/trigger ho_so set 17"},"hoverEvent":{"action":"show_text","contents":"Bấm để chọn"}}
execute if score @s ho_so matches 16 if dimension unbound:mercury if score @s hs_stage matches 1 run tellraw @s {"text":"[ Xin Ấn làng ]","color":"aqua","underlined":true,"clickEvent":{"action":"run_command","value":"/trigger ho_so set 18"},"hoverEvent":{"action":"show_text","contents":"Bấm để chọn"}}
execute if score @s ho_so matches 17 if dimension unbound:mercury if score @s hs_stage matches 1 run function ashes:planet/1/native_1_menu
execute if score @s ho_so matches 18 if dimension unbound:mercury if score @s hs_stage matches 1 run function ashes:planet/1/native_2_menu
execute if score @s ho_so matches 16 if dimension unbound:venus if score @s hs_stage matches 2 run tellraw @s {"text":"[ Xin Ấn công trình ]","color":"aqua","underlined":true,"clickEvent":{"action":"run_command","value":"/trigger ho_so set 17"},"hoverEvent":{"action":"show_text","contents":"Bấm để chọn"}}
execute if score @s ho_so matches 16 if dimension unbound:venus if score @s hs_stage matches 2 run tellraw @s {"text":"[ Xin Ấn làng ]","color":"aqua","underlined":true,"clickEvent":{"action":"run_command","value":"/trigger ho_so set 18"},"hoverEvent":{"action":"show_text","contents":"Bấm để chọn"}}
execute if score @s ho_so matches 17 if dimension unbound:venus if score @s hs_stage matches 2 run function ashes:planet/2/native_1_menu
execute if score @s ho_so matches 18 if dimension unbound:venus if score @s hs_stage matches 2 run function ashes:planet/2/native_2_menu
execute if score @s ho_so matches 16 if dimension unbound:mars if score @s hs_stage matches 3 run tellraw @s {"text":"[ Xin Ấn công trình ]","color":"aqua","underlined":true,"clickEvent":{"action":"run_command","value":"/trigger ho_so set 17"},"hoverEvent":{"action":"show_text","contents":"Bấm để chọn"}}
execute if score @s ho_so matches 16 if dimension unbound:mars if score @s hs_stage matches 3 run tellraw @s {"text":"[ Xin Ấn làng ]","color":"aqua","underlined":true,"clickEvent":{"action":"run_command","value":"/trigger ho_so set 18"},"hoverEvent":{"action":"show_text","contents":"Bấm để chọn"}}
execute if score @s ho_so matches 17 if dimension unbound:mars if score @s hs_stage matches 3 run function ashes:planet/3/native_1_menu
execute if score @s ho_so matches 18 if dimension unbound:mars if score @s hs_stage matches 3 run function ashes:planet/3/native_2_menu
execute if score @s ho_so matches 16 if dimension unbound:jupiter if score @s hs_stage matches 4 run tellraw @s {"text":"[ Xin Ấn công trình ]","color":"aqua","underlined":true,"clickEvent":{"action":"run_command","value":"/trigger ho_so set 17"},"hoverEvent":{"action":"show_text","contents":"Bấm để chọn"}}
execute if score @s ho_so matches 16 if dimension unbound:jupiter if score @s hs_stage matches 4 run tellraw @s {"text":"[ Xin Ấn làng ]","color":"aqua","underlined":true,"clickEvent":{"action":"run_command","value":"/trigger ho_so set 18"},"hoverEvent":{"action":"show_text","contents":"Bấm để chọn"}}
execute if score @s ho_so matches 17 if dimension unbound:jupiter if score @s hs_stage matches 4 run function ashes:planet/4/native_1_menu
execute if score @s ho_so matches 18 if dimension unbound:jupiter if score @s hs_stage matches 4 run function ashes:planet/4/native_2_menu
execute if score @s ho_so matches 16 if dimension unbound:saturn if score @s hs_stage matches 5 run tellraw @s {"text":"[ Xin Ấn công trình ]","color":"aqua","underlined":true,"clickEvent":{"action":"run_command","value":"/trigger ho_so set 17"},"hoverEvent":{"action":"show_text","contents":"Bấm để chọn"}}
execute if score @s ho_so matches 16 if dimension unbound:saturn if score @s hs_stage matches 5 run tellraw @s {"text":"[ Xin Ấn làng ]","color":"aqua","underlined":true,"clickEvent":{"action":"run_command","value":"/trigger ho_so set 18"},"hoverEvent":{"action":"show_text","contents":"Bấm để chọn"}}
execute if score @s ho_so matches 17 if dimension unbound:saturn if score @s hs_stage matches 5 run function ashes:planet/5/native_1_menu
execute if score @s ho_so matches 18 if dimension unbound:saturn if score @s hs_stage matches 5 run function ashes:planet/5/native_2_menu
execute if score @s ho_so matches 16 if dimension unbound:uranus if score @s hs_stage matches 6 run tellraw @s {"text":"[ Xin Ấn công trình ]","color":"aqua","underlined":true,"clickEvent":{"action":"run_command","value":"/trigger ho_so set 17"},"hoverEvent":{"action":"show_text","contents":"Bấm để chọn"}}
execute if score @s ho_so matches 16 if dimension unbound:uranus if score @s hs_stage matches 6 run tellraw @s {"text":"[ Xin Ấn làng ]","color":"aqua","underlined":true,"clickEvent":{"action":"run_command","value":"/trigger ho_so set 18"},"hoverEvent":{"action":"show_text","contents":"Bấm để chọn"}}
execute if score @s ho_so matches 17 if dimension unbound:uranus if score @s hs_stage matches 6 run function ashes:planet/6/native_1_menu
execute if score @s ho_so matches 18 if dimension unbound:uranus if score @s hs_stage matches 6 run function ashes:planet/6/native_2_menu
execute if score @s ho_so matches 16 if dimension unbound:neptune if score @s hs_stage matches 7 run tellraw @s {"text":"[ Xin Ấn công trình ]","color":"aqua","underlined":true,"clickEvent":{"action":"run_command","value":"/trigger ho_so set 17"},"hoverEvent":{"action":"show_text","contents":"Bấm để chọn"}}
execute if score @s ho_so matches 16 if dimension unbound:neptune if score @s hs_stage matches 7 run tellraw @s {"text":"[ Xin Ấn làng ]","color":"aqua","underlined":true,"clickEvent":{"action":"run_command","value":"/trigger ho_so set 18"},"hoverEvent":{"action":"show_text","contents":"Bấm để chọn"}}
execute if score @s ho_so matches 17 if dimension unbound:neptune if score @s hs_stage matches 7 run function ashes:planet/7/native_1_menu
execute if score @s ho_so matches 18 if dimension unbound:neptune if score @s hs_stage matches 7 run function ashes:planet/7/native_2_menu
execute if score @s ho_so matches 19 if score @s hs_stage matches 1 if score @s hs_key matches 1 if dimension unbound:mercury positioned 0 210 0 if entity @s[distance=..70] run function ashes:planet/1/surface
execute if score @s ho_so matches 20 if score @s hs_stage matches 1 if score @s hs_key matches 1 if dimension unbound:mercury run function ashes:c1/travel
execute if score @s ho_so matches 19 if score @s hs_stage matches 2 if score @s hs_key matches 2 if dimension unbound:venus positioned 0 210 0 if entity @s[distance=..70] run function ashes:planet/2/surface
execute if score @s ho_so matches 20 if score @s hs_stage matches 2 if score @s hs_key matches 2 if dimension unbound:venus run function ashes:c2/travel
execute if score @s ho_so matches 19 if score @s hs_stage matches 3 if score @s hs_key matches 3 if dimension unbound:mars positioned 0 198 0 if entity @s[distance=..70] run function ashes:planet/3/surface
execute if score @s ho_so matches 20 if score @s hs_stage matches 3 if score @s hs_key matches 3 if dimension unbound:mars run function ashes:c3/travel
execute if score @s ho_so matches 19 if score @s hs_stage matches 4 if score @s hs_key matches 4 if dimension unbound:jupiter positioned 0 218 0 if entity @s[distance=..70] run function ashes:planet/4/surface
execute if score @s ho_so matches 20 if score @s hs_stage matches 4 if score @s hs_key matches 4 if dimension unbound:jupiter run function ashes:c4/travel
execute if score @s ho_so matches 19 if score @s hs_stage matches 5 if score @s hs_key matches 5 if dimension unbound:saturn positioned 0 218 0 if entity @s[distance=..70] run function ashes:planet/5/surface
execute if score @s ho_so matches 20 if score @s hs_stage matches 5 if score @s hs_key matches 5 if dimension unbound:saturn run function ashes:c5/travel
execute if score @s ho_so matches 19 if score @s hs_stage matches 6 if score @s hs_key matches 6 if dimension unbound:uranus positioned 0 218 0 if entity @s[distance=..70] run function ashes:planet/6/surface
execute if score @s ho_so matches 20 if score @s hs_stage matches 6 if score @s hs_key matches 6 if dimension unbound:uranus run function ashes:c6/travel
execute if score @s ho_so matches 19 if score @s hs_stage matches 7 if score @s hs_key matches 7 if dimension unbound:neptune positioned 0 218 0 if entity @s[distance=..70] run function ashes:planet/7/surface
execute if score @s ho_so matches 20 if score @s hs_stage matches 7 if score @s hs_key matches 7 if dimension unbound:neptune run function ashes:c7/travel
execute if score @s ho_so matches 22 if score @s hs_stage matches 1 run function ashes:keys/c1/summon
execute if score @s ho_so matches 22 if score @s hs_stage matches 2 run function ashes:keys/c2/summon
execute if score @s ho_so matches 22 if score @s hs_stage matches 3 run function ashes:keys/c3/summon
execute if score @s ho_so matches 22 if score @s hs_stage matches 4 run function ashes:keys/c4/summon
execute if score @s ho_so matches 22 if score @s hs_stage matches 5 run function ashes:keys/c5/summon
execute if score @s ho_so matches 22 if score @s hs_stage matches 6 run function ashes:keys/c6/summon
execute if score @s ho_so matches 22 if score @s hs_stage matches 7 run function ashes:keys/c7/summon
execute if score @s ho_so matches 22 if score @s hs_stage matches 8 run function ashes:keys/c8/summon
execute if score @s ho_so matches 20 if score @s hs_stage matches 8 if score @s hs_key matches 8 if dimension minecraft:overworld if entity @s[tag=hs_in_site] run function ashes:c8/travel

execute if score @s ho_so matches 23 run function ashes:nav/clear
execute if score @s ho_so matches 24 if dimension minecraft:overworld run function ashes:nav/backup_map
