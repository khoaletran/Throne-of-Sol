scoreboard players set @s td 80
advancement grant @s only sol:q80
give @s echo_shard[custom_data={medal7:1b},custom_name='{"text":"Huy hiệu • Trái Đất","color":"gold","italic":false}',custom_model_data=808]
execute in sol:tuvien at @e[tag=hub,limit=1] run setblock ~-25 ~3 ~-7 emerald_block
effect give @s darkness 7 0 true
execute in sol:tuvien at @e[tag=hub,limit=1] run tp @s ~ ~ ~7 180 0
execute unless score #p8 td matches 1 unless score #p8 bell matches 1.. run function sol:begin/p8
scoreboard players set @s transit 9
kill @e[tag=cohort7,distance=..96]
tellraw @s {"text":"Hộ Vệ Trái Đất • Cảm ơn ngươi đã cắt bỏ thứ ký sinh ấy. Giờ hãy nghe trọn sự thật: Dẫn Đường chính là Sol-Aureon — Mặt Trời đang tắt dần. Hắn lừa ngươi gom tám Huy Hiệu để rút cạn tám cõi, đốt thành một bình minh ích kỷ cho riêng mình. Ta trao ngươi Huy Hiệu Thứ Tám không phải để nộp cho hắn, mà để ngươi giữ quyền cắt lệnh. Cẩn thận — tám chiếc chuông vừa đủ bộ, hắn đang kéo cả Tu Viện sang cõi lửa rồi!","color":"aqua"}
tellraw @s ["",{"text":"[Đọc lại lời chứng] ","color":"gold","clickEvent":{"action":"run_command","value":"/trigger solstory set 47"}}]
dialogue Dan_Duong Ta đã cho ngươi cơ hội đứng dưới mái sáng của ta. Ngươi vẫn chọn nghe lời một gốc cây mục. Được thôi — ta sẽ kéo cả Tu Viện này về tận lò lửa, để ngươi tận mắt thấy thứ gì xảy ra khi Mặt Trời không còn nhân nhượng nữa!
tellraw @s {"text":"Dẫn Đường • Ta đã cho ngươi cơ hội đứng dưới mái sáng của ta. Ngươi vẫn chọn nghe lời một gốc cây mục. Được thôi — ta sẽ kéo cả Tu Viện này về tận lò lửa, để ngươi tận mắt thấy thứ gì xảy ra khi Mặt Trời không còn nhân nhượng nữa!","color":"gold"}
