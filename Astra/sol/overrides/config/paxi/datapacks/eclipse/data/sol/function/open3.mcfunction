item replace entity @s weapon.mainhand with air
scoreboard players set @s td 35
advancement grant @s only sol:q35
execute at @e[tag=hub,limit=1] run setblock ~21 ~3 ~17 cyan_stained_glass
function sol:depart3
