execute in sol:nhat at @e[type=marker,tag=sunhub,limit=1] run tp @s ~ ~ ~7 180 0
scoreboard players set @s transit 0
execute at @s run playsound minecraft:block.portal.travel ambient @s ~ ~ ~ 0.35 0.7
title @s title {"text":"Mặt Trời","color":"gold"}
tellraw @s {"text":"Đài thiêu nhật • Hắn đang đợi sau cửa bắc.","color":"gold"}
advancement grant @s only sol:enter_sun
execute if score @s race matches 9 run tellraw @s {"text":"Tiếng vọng • Hậu duệ của Cổ Long... Ngươi cũng dám chĩa nanh vuốt vào chính Ngai Lửa đã sinh ra tổ tiên mình sao?","color":"aqua"}
