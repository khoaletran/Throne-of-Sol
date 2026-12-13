scoreboard players set @s td 30
advancement grant @s only sol:q30
give @s echo_shard[custom_data={medal2:1b},custom_name='{"text":"Huy hiệu • Sao Hỏa","color":"gold","italic":false}',custom_model_data=803]
execute in sol:tuvien at @e[tag=hub,limit=1] run setblock ~25 ~3 ~-6 emerald_block
kill @e[tag=cohort2,distance=..96]
tellraw @s {"text":"Hộ Vệ Sao Hỏa • Ngươi có để ý hướng gió không? Tất cả những lá cờ hồi hương mà người dẫn đường cắm cho chúng ta... đều chỉ thẳng về một mái nhà duy nhất. Hắn chưa từng muốn ai trở về nhà của họ.","color":"aqua"}
tellraw @s ["",{"text":"[Đọc lại lời chứng] ","color":"gold","clickEvent":{"action":"run_command","value":"/trigger solstory set 42"}}]
