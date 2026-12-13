scoreboard players set @s td 50
advancement grant @s only sol:q50
give @s echo_shard[custom_data={medal4:1b},custom_name='{"text":"Huy hiệu • Sao Thổ","color":"gold","italic":false}',custom_model_data=805]
tellraw @s {"text":"Lỗ trên vành vừa khít ngọn đèn Tu viện.","color":"gold"}
execute in sol:tuvien at @e[tag=hub,limit=1] run setblock ~11 ~3 ~28 emerald_block
kill @e[tag=cohort4,distance=..96]
