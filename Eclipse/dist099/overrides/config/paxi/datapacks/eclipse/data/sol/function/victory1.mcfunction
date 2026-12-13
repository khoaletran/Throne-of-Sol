scoreboard players set @s td 20
advancement grant @s only sol:q20
give @s echo_shard[custom_data={medal1:1b},custom_name='{"text":"Huy hiệu • Sao Kim","color":"gold","italic":false}',custom_model_data=802]
execute in sol:tuvien at @e[tag=hub,limit=1] run setblock ~16 ~3 ~-20 emerald_block
kill @e[tag=cohort1,distance=..96]
tellraw @s {"text":"Hộ Vệ Sao Kim • Khi bể chứa cạn đến đáy, ta mới hiểu phép đo của người giữ hộ: hắn không chỉ lấy nước trong bể — hắn cân cả phần hơi đã bốc lên trời để đem về làm mát lò của mình.","color":"aqua"}
tellraw @s ["",{"text":"[Đọc lại lời chứng] ","color":"gold","clickEvent":{"action":"run_command","value":"/trigger solstory set 41"}}]
