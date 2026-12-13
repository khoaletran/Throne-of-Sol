tellraw @s {"text":"Hồi Âm • Chọn một mục","color":"gold"}
tellraw @s ["",{"text":"[Tu Viện] ","color":"gold","clickEvent":{"action":"run_command","value":"/trigger solstory set 8"}},{"text":"[Tám hành tinh] ","color":"aqua","clickEvent":{"action":"run_command","value":"/trigger solstory set 9"}}]
execute if score @s td matches 80.. run tellraw @s ["",{"text":"[Đài Thiêu Nhật] ","color":"red","clickEvent":{"action":"run_command","value":"/trigger solstory set 18"}}]
