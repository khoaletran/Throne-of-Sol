execute at @e[tag=hub,type=marker,limit=1] run fill ~-1 ~ ~-13 ~1 ~3 ~-13 cyan_stained_glass
item replace entity @s weapon.mainhand with air
scoreboard players set @s td 5
advancement grant @s only sol:q4
function sol:travel
