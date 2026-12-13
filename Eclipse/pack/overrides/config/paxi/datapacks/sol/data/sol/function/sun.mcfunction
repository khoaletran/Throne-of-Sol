execute store result score @s zz run data get entity @s Pos[1]
execute positioned over motion_blocking store result score @s xx run data get entity @s Pos[1]
scoreboard players add @s zz 1
execute if score @s xx > @s zz run scoreboard players set @s heat 0
execute unless score @s xx > @s zz run scoreboard players add @s heat 1
execute if score @s heat matches 12.. run title @s actionbar {"text":"Nắng xé da • Nấp dưới mái hoặc đặt khối trên đầu!","color":"red"}
execute if score @s heat matches 25.. run damage @s 2 minecraft:in_fire
execute if score @s heat matches 25.. run scoreboard players set @s heat 18
