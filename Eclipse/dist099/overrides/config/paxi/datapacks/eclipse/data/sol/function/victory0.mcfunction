scoreboard players set @s td 10
advancement grant @s only sol:q10
give @s echo_shard[custom_data={medal0:1b},custom_name='{"text":"Huy hiệu • Sao Thủy","color":"gold","italic":false}',custom_model_data=801]
execute in sol:tuvien at @e[tag=hub,limit=1] run setblock ~-16 ~3 ~-20 emerald_block
kill @e[tag=cohort0,distance=..96]
tellraw @s {"text":"Hộ Vệ Sao Thủy • Ta từng tự tay gửi đi một tiếng chuông cầu cứu. Người hứa 'giữ hộ' đã tới rất nhanh... nhưng khi hắn quay về Tu Viện, hắn mang đi cả lưỡi chuông.","color":"aqua"}
tellraw @s ["",{"text":"[Đọc lại lời chứng] ","color":"gold","clickEvent":{"action":"run_command","value":"/trigger solstory set 40"}}]
