scoreboard players set @s hn_ok 0
execute store result score @s hn_px run data get entity @s Pos[0] 1
execute store result score @s hn_pz run data get entity @s Pos[2] 1
scoreboard players operation @s hn_dx = @s hn_x
scoreboard players operation @s hn_dz = @s hn_z
scoreboard players operation @s hn_dx -= @s hn_px
scoreboard players operation @s hn_dz -= @s hn_pz
execute unless score @s hn_dx matches -32767..32767 run return 0
execute unless score @s hn_dz matches -32767..32767 run return 0
scoreboard players operation @s hn_dx *= @s hn_dx
scoreboard players operation @s hn_dz *= @s hn_dz
scoreboard players operation @s hn_sd = @s hn_dx
scoreboard players operation @s hn_sd += @s hn_dz
scoreboard players set @s hn_ok 1
scoreboard players set @s hn_sq 0
execute if score @s hn_sd matches 0 run return 1
scoreboard players set @s hn_sq 65536
scoreboard players set @s hn_it 0
function ashes:nav/sqrt
