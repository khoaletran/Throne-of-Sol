item replace entity @s weapon.mainhand with air
scoreboard players set @s td 25
advancement grant @s only sol:q25
execute at @e[tag=hub,limit=1] run setblock ~25 ~3 ~-6 cyan_stained_glass
function sol:depart2
