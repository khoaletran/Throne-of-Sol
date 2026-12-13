tellraw @s {"text":"Hồi Âm • Sao Thiên Vương","color":"gold"}
execute if score @s td matches 56.. run tellraw @s {"text":"Sổ Đài Cực Quang • Gió bắc thổi tắt hết đèn đỏ báo nhiệt. Đèn lam chỉ đường đã tắt lịm từ mùa trước — đúng hôm ngọn đèn thứ năm ở Tu Viện bật sáng.","color":"gold"}
execute if score @s td matches 57.. run tellraw @s {"text":"Bia Làng Tuyết • Đêm gió bắc hôm ấy, chỉ còn đúng ngọn đèn trắng trên thiên cầu còn le lói. Người già trong làng bảo: 'Lửa trên kia đang hút ngược hơi ấm từ dưới này lên'.","color":"gold"}
execute if score @s td matches 58.. run tellraw @s {"text":"Vết Khắc Trong Băng • Hai khối băng xanh đang khóa chặt thiên cầu.","color":"gold"}
execute if entity @s[advancements={sol:side5=true}] run tellraw @s ["",{"text":"[Thư của Miên] ","color":"aqua","clickEvent":{"action":"run_command","value":"/trigger solstory set 35"}}]
execute if score @s td matches 60.. run tellraw @s ["",{"text":"[Lời chứng] ","color":"yellow","clickEvent":{"action":"run_command","value":"/trigger solstory set 45"}},{"text":"[Dẫn Đường] ","color":"gold","clickEvent":{"action":"run_command","value":"/trigger solstory set 55"}}]
tellraw @s ["",{"text":"[Mục lục] ","color":"gray","clickEvent":{"action":"run_command","value":"/trigger solstory set 6"}}]
