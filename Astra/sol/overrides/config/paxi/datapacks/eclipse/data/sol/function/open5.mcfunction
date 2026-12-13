item replace entity @s weapon.mainhand with air
scoreboard players set @s td 55
advancement grant @s only sol:q55
execute at @e[tag=hub,limit=1] run setblock ~-13 ~3 ~28 cyan_stained_glass
function sol:depart5
