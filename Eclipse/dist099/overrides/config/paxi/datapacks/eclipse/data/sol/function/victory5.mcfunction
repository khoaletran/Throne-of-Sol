scoreboard players set @s td 60
advancement grant @s only sol:q60
give @s echo_shard[custom_data={medal5:1b},custom_name='{"text":"Huy hiệu • Sao Thiên Vương","color":"gold","italic":false}',custom_model_data=806]
tellraw @s {"text":"Mỗi lần đèn ấy sáng, một làng quên mất bình minh.","color":"gold"}
execute in sol:tuvien at @e[tag=hub,limit=1] run setblock ~-13 ~3 ~28 emerald_block
kill @e[tag=cohort5,distance=..96]
