scoreboard players set @s td 70
advancement grant @s only sol:q70
give @s solrpg:medal_neptune[custom_data={medal6:1b},custom_name='{"text":"Huy hiệu • Sao Hải Vương","color":"gold","italic":false}']
execute in sol:tuvien at @e[tag=hub,limit=1] run setblock ~-24 ~3 ~14 emerald_block
kill @e[tag=cohort6,distance=..96]
title @s times 10 80 20
title @s subtitle {"translate":"solrpg.dp.victory6.6","color":"aqua"}
stopsound @s music
scoreboard players set @s solbgm 0
scoreboard players set @s solbgm_t 90
playsound sol:music.victory music @s ~ ~ ~ 0.8 1.0 0.8
