scoreboard players set @s td 50
advancement grant @s only sol:q50
give @s solrpg:medal_saturn[custom_data={medal4:1b},custom_name='{"text":"Huy hiệu • Sao Thổ","color":"gold","italic":false}']
execute in sol:tuvien at @e[tag=hub,limit=1] run setblock ~11 ~3 ~28 emerald_block
kill @e[tag=cohort4,distance=..96]
tellraw @s {"text":"Hộ Vệ Sao Thổ • Nhìn lên khoảng trống trên vành đai đi. Đường kính của nó vừa khít ngọn đèn khổng lồ treo giữa trần Tu Viện. Hắn không thắp đèn bằng phép màu — hắn tháo từng hành tinh ra để ghép thành mái vòm của riêng hắn.","color":"aqua"}
stopsound @s music
scoreboard players set @s solbgm 0
scoreboard players set @s solbgm_t 90
playsound sol:music.victory music @s ~ ~ ~ 0.8 1.0 0.8
