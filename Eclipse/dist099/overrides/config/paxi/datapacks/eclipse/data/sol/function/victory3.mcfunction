scoreboard players set @s td 40
advancement grant @s only sol:q40
give @s echo_shard[custom_data={medal3:1b},custom_name='{"text":"Huy hiệu • Sao Mộc","color":"gold","italic":false}',custom_model_data=804]
tellraw @s {"text":"Tên ta vừa được đọc thì sấm lìa tháp.","color":"gold"}
execute in sol:tuvien at @e[tag=hub,limit=1] run setblock ~21 ~3 ~17 emerald_block
kill @e[tag=cohort3,distance=..96]
