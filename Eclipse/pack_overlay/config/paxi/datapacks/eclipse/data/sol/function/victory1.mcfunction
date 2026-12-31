scoreboard players set @s td 20
advancement grant @s only sol:q20
give @s solrpg:medal_venus[custom_data={medal1:1b},custom_name='{"text":"Huy hiệu • Sao Kim","color":"gold","italic":false}']
execute in sol:tuvien at @e[tag=hub,limit=1] run setblock ~16 ~3 ~-20 emerald_block
kill @e[tag=cohort1,distance=..96]
title @s times 10 80 20
title @s subtitle {"translate":"solrpg.dp.victory1.6","color":"aqua"}
stopsound @s music
scoreboard players set @s solbgm 0
scoreboard players set @s solbgm_t 90
playsound sol:music.victory music @s ~ ~ ~ 0.8 1.0 0.8
