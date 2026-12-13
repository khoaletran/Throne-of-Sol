scoreboard players set @s td 10
advancement grant @s only sol:q10
give @s echo_shard[custom_data={medal0:1b},custom_name='{"text":"Huy hiệu • Sao Thủy","color":"gold","italic":false}',custom_model_data=801]
tellraw @s {"text":"Ta gửi một tiếng. Kẻ giữ hộ lấy cả lưỡi chuông.","color":"gold"}
execute in sol:tuvien at @e[tag=hub,limit=1] run setblock ~-16 ~3 ~-20 emerald_block
kill @e[tag=cohort0,distance=..96]
