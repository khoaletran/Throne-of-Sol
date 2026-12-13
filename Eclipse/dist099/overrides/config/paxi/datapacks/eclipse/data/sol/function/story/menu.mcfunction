tag @s add heard99
execute if score @s td matches ..79 run tellraw @s ["",{"text":"[Dẫn Đường] ","color":"yellow","clickEvent":{"action":"run_command","value":"/trigger solstory set 1"}}]
execute unless score @s td matches 80 run tellraw @s ["",{"text":"[Aurelius] ","color":"aqua","clickEvent":{"action":"run_command","value":"/trigger solstory set 7"}},{"text":"[Kael] ","color":"green","clickEvent":{"action":"run_command","value":"/trigger solstory set 3"}}]
tellraw @s ["",{"text":"[Hồi Âm] ","color":"gold","clickEvent":{"action":"run_command","value":"/trigger solstory set 6"}}]
execute if score @s td matches ..80 run tellraw @s ["",{"text":"[Ai giữ điện?] ","color":"gray","clickEvent":{"action":"run_command","value":"/trigger solstory set 2"}}]
execute if score @s td matches 40..79 run tellraw @s ["",{"text":"[Đối chất] ","color":"red","clickEvent":{"action":"run_command","value":"/trigger solstory set 4"}},{"text":"[Hỏi kín Aurelius] ","color":"light_purple","clickEvent":{"action":"run_command","value":"/trigger solstory set 5"}}]
