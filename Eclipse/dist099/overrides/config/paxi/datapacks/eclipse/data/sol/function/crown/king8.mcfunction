kill @e[tag=hot8]
kill @e[tag=lane8]
kill @e[tag=cohort8]
scoreboard players set #phase8 bell 0
summon mowziesmobs:umvuthi ~ ~0 ~ {Tags:["keeper8"],PersistenceRequired:1b}
execute as @e[tag=keeper8,limit=1] run attribute @s minecraft:generic.max_health base set 640
execute as @e[tag=keeper8,limit=1] run data modify entity @s Health set value 640f
title @s title {"text":"Umvuthi • Vua nhật thực","color":"gold"}
tellraw @s {"text":"Ưu tiên hạ người chữa trị. Khi ánh sáng tụ vào tâm, rời xa ngai.","color":"gold"}
tellraw @s {"text":"Sol-Aureon • Cuối cùng ngươi cũng đứng trước ta mà không còn chiếc mặt nạ tu sĩ nào nữa. Ngươi thấy rồi đấy — ta đang mục nát từng ngày. Đặt tám Huy Hiệu xuống đi. Ta sẽ giữ lại Tu Viện, giữ lại Trái Đất của ngươi... chỉ cần đừng bắt ta biến mất vào bóng tối!","color":"gold"}
