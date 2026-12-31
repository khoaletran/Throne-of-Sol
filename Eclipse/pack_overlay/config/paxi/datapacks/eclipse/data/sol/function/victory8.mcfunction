scoreboard players set @s td 81
advancement grant @s only sol:q81
give @s solrpg:free_dawn[custom_data={dawn:1b},custom_name='{"text":"Bình minh tự do","color":"gold","italic":false}']
kill @e[tag=cohort8,distance=..96]
title @s times 10 80 20
title @s subtitle {"translate":"solrpg.dp.victory8.5","color":"gold"}
title @s subtitle {"translate":"solrpg.dp.victory8.6","color":"aqua"}
stopsound @s music
scoreboard players set @s solbgm 0
scoreboard players set @s solbgm_t 90
playsound sol:music.victory music @s ~ ~ ~ 0.8 1.0 0.8
