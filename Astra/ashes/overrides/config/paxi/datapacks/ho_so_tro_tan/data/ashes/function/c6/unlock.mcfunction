advancement grant @s only ashes:solar/c6/seal
scoreboard players set @s hs_open 1
tellraw @s {"text":"Phong ấn tại Sao Thiên Vương đã giải. Giờ có thể thách đấu Hộ Vệ.","color":"gold"}
tellraw @s {"text":"[ Mở trận khi đứng tại đài trung tâm ]","color":"aqua","underlined":true,"clickEvent":{"action":"run_command","value":"/trigger ho_so set 4"}}
