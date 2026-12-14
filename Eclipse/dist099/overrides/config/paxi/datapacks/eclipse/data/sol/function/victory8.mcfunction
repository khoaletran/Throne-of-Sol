scoreboard players set @s td 81
advancement grant @s only sol:q81
give @s solrpg:free_dawn[custom_data={dawn:1b},custom_name='{"text":"Bình minh tự do","color":"gold","italic":false}']
kill @e[tag=cohort8,distance=..96]
tellraw @s {"text":"Sol-Aureon • Hóa ra... tám chiếc chuông... tự ngân được mà không cần ta... Ánh sáng ngoài kia... ấm hơn ta tưởng...","color":"gold"}
tellraw @s {"text":"Tám chiếc chuông đồng loạt ngân vang từ Sao Thủy đến Trái Đất. Lửa từ ngai vỡ tan thành tám dải sáng bay về từng quỹ đạo. Không còn vị thần nào giữ hộ ngày mai — bình minh từ nay thuộc về cả tám cõi.","color":"aqua"}
stopsound @s music
scoreboard players set @s solbgm 0
scoreboard players set @s solbgm_t 90
playsound sol:music.victory music @s ~ ~ ~ 0.8 1.0 0.8
