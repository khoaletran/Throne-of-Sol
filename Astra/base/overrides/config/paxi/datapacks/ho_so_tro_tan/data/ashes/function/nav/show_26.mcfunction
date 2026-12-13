function ashes:nav/distance
execute if score @s hn_ok matches 1 run title @s actionbar [{"text":"✦ Đài Quan Sát Nghiêng  ","color":"gold"},{"score":{"name":"@s","objective":"hn_sq"},"color":"yellow","bold":true},{"text":" m","color":"yellow"}]
execute unless score @s hn_ok matches 1 run title @s actionbar {"text":"✦ Đài Quan Sát Nghiêng  ·  xa hơn 32 km theo một trục","color":"gold"}
execute store result storage ashes:nav render.x int 1 run scoreboard players get @s hn_x
execute store result storage ashes:nav render.z int 1 run scoreboard players get @s hn_z
execute store result storage ashes:nav render.y double 0.001 run data get entity @s Pos[1] 1000
execute if score @s hn_ok matches 1 if score @s hn_sq matches ..112 run function ashes:nav/beam_true with storage ashes:nav render
execute unless score @s hn_ok matches 1 run function ashes:nav/beam_far with storage ashes:nav render
execute if score @s hn_ok matches 1 if score @s hn_sq matches 113.. run function ashes:nav/beam_far with storage ashes:nav render
