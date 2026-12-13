item replace entity @s weapon.mainhand with air
scoreboard players set @s td 65
advancement grant @s only sol:q65
execute at @e[tag=hub,limit=1] run setblock ~-24 ~3 ~14 cyan_stained_glass
function sol:depart6
