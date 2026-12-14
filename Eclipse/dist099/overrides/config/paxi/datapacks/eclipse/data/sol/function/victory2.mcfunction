scoreboard players set @s td 30
advancement grant @s only sol:q30
give @s solrpg:medal_mars[custom_data={medal2:1b},custom_name='{"text":"Huy hiệu • Sao Hỏa","color":"gold","italic":false}']
execute in sol:tuvien at @e[tag=hub,limit=1] run setblock ~25 ~3 ~-6 emerald_block
kill @e[tag=cohort2,distance=..96]
tellraw @s {"text":"Hộ Vệ Sao Hỏa • Ngươi có để ý hướng gió không? Tất cả những lá cờ hồi hương mà người dẫn đường cắm cho chúng ta... đều chỉ thẳng về một mái nhà duy nhất. Hắn chưa từng muốn ai trở về nhà của họ.","color":"aqua"}
stopsound @s music
scoreboard players set @s solbgm 0
scoreboard players set @s solbgm_t 90
playsound sol:music.victory music @s ~ ~ ~ 0.8 1.0 0.8
