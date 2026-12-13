scoreboard players set @s td 70
advancement grant @s only sol:q70
give @s echo_shard[custom_data={medal6:1b},custom_name='{"text":"Huy hiệu • Sao Hải Vương","color":"gold","italic":false}',custom_model_data=807]
execute in sol:tuvien at @e[tag=hub,limit=1] run setblock ~-24 ~3 ~14 emerald_block
kill @e[tag=cohort6,distance=..96]
tellraw @s {"text":"Hộ Vệ Sao Hải Vương • Ta đã nghe bảy tiếng chuông gọi đi mà chưa một tiếng quay về — vì tất cả bị nhốt trong kho của hắn. Cầm lấy Huy Hiệu thứ bảy. Sang Trái Đất đi — nhưng đừng giao tám Huy Hiệu vào tay hắn.","color":"aqua"}
tellraw @s ["",{"text":"[Đọc lại lời chứng] ","color":"gold","clickEvent":{"action":"run_command","value":"/trigger solstory set 46"}}]
