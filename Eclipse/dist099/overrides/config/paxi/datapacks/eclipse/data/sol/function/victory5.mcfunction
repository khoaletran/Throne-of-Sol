scoreboard players set @s td 60
advancement grant @s only sol:q60
give @s echo_shard[custom_data={medal5:1b},custom_name='{"text":"Huy hiệu • Sao Thiên Vương","color":"gold","italic":false}',custom_model_data=806]
execute in sol:tuvien at @e[tag=hub,limit=1] run setblock ~-13 ~3 ~28 emerald_block
kill @e[tag=cohort5,distance=..96]
tellraw @s {"text":"Hộ Vệ Sao Thiên Vương • Ta đã đếm đủ sáu lần. Mỗi lần một ngọn đèn trong Tu Viện của hắn bừng sáng — ở ngoài biên này lại có một ngôi làng quên mất bình minh trông như thế nào.","color":"aqua"}
tellraw @s ["",{"text":"[Đọc lại lời chứng] ","color":"gold","clickEvent":{"action":"run_command","value":"/trigger solstory set 45"}}]
