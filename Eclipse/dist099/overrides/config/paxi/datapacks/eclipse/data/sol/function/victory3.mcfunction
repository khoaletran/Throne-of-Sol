scoreboard players set @s td 40
advancement grant @s only sol:q40
give @s echo_shard[custom_data={medal3:1b},custom_name='{"text":"Huy hiệu • Sao Mộc","color":"gold","italic":false}',custom_model_data=804]
execute in sol:tuvien at @e[tag=hub,limit=1] run setblock ~21 ~3 ~17 emerald_block
kill @e[tag=cohort3,distance=..96]
tellraw @s {"text":"Hộ Vệ Sao Mộc • Ta đã nhớ ra giọng nói đó. Năm xưa hắn đứng dưới chân tháp, đọc từng cái tên trong pháo đài này. Tên ta vừa rời khỏi môi hắn — thì sấm lập tức lìa tháp, bay ngược về phía Mặt Trời.","color":"aqua"}
tellraw @s ["",{"text":"[Đọc lại lời chứng] ","color":"gold","clickEvent":{"action":"run_command","value":"/trigger solstory set 43"}}]
