item replace entity @s weapon.mainhand with air
scoreboard players set @s td 75
advancement grant @s only sol:q75
execute at @e[tag=hub,limit=1] run setblock ~-25 ~3 ~-7 cyan_stained_glass
function sol:depart7
