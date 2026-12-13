scoreboard players set @s td 20
advancement grant @s only sol:q20
give @s echo_shard[custom_data={medal1:1b},custom_name='{"text":"Huy hiệu • Sao Kim","color":"gold","italic":false}',custom_model_data=802]
tellraw @s {"text":"Hắn cân cả phần nước đã bốc hơi.","color":"gold"}
execute in sol:tuvien at @e[tag=hub,limit=1] run setblock ~16 ~3 ~-20 emerald_block
kill @e[tag=cohort1,distance=..96]
