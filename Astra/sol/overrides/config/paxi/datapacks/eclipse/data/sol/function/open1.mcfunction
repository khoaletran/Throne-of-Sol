item replace entity @s weapon.mainhand with air
scoreboard players set @s td 15
advancement grant @s only sol:q15
execute at @e[tag=hub,limit=1] run setblock ~16 ~3 ~-20 cyan_stained_glass
function sol:depart1
