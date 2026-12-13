scoreboard players set @s td 30
advancement grant @s only sol:q30
give @s echo_shard[custom_data={medal2:1b},custom_name='{"text":"Huy hiệu • Sao Hỏa","color":"gold","italic":false}',custom_model_data=803]
tellraw @s {"text":"Những lá cờ về nhà đều trỏ tới một mái.","color":"gold"}
execute in sol:tuvien at @e[tag=hub,limit=1] run setblock ~25 ~3 ~-6 emerald_block
kill @e[tag=cohort2,distance=..96]
