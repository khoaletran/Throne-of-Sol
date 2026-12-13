item replace entity @s weapon.mainhand with air
scoreboard players set @s td 45
advancement grant @s only sol:q45
execute at @e[tag=hub,limit=1] run setblock ~11 ~3 ~28 cyan_stained_glass
function sol:depart4
