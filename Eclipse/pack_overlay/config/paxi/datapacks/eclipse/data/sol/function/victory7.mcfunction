scoreboard players set @s td 80
advancement grant @s only sol:q80
give @s solrpg:medal_earth[custom_data={medal7:1b},custom_name='{"text":"Huy hiệu • Trái Đất","color":"gold","italic":false}']
execute in sol:tuvien at @e[tag=hub,limit=1] run setblock ~-25 ~3 ~-7 emerald_block
effect give @s darkness 7 0 true
execute in sol:tuvien at @e[tag=hub,limit=1] run tp @s ~ ~ ~7 180 0
scoreboard players set @s transit 9
kill @e[tag=cohort7,distance=..96]
title @s times 10 80 20
title @s subtitle {"translate":"solrpg.dp.victory7.9","color":"aqua"}
dialogue Dan_Duong Ta đã cho ngươi cơ hội đứng dưới mái sáng của ta. Ngươi vẫn chọn nghe lời một gốc cây mục. Được thôi — ta sẽ kéo cả Tu Viện này về tận lò lửa, để ngươi tận mắt thấy thứ gì xảy ra khi Mặt Trời không còn nhân nhượng nữa!
title @s subtitle {"translate":"solrpg.dp.victory7.11","color":"gold"}
stopsound @s music
scoreboard players set @s solbgm 0
scoreboard players set @s solbgm_t 90
playsound sol:music.victory music @s ~ ~ ~ 0.8 1.0 0.8
