tellraw @s {"text":"Hồi Âm • Trái Đất","color":"gold"}
execute if score @s td matches 76.. run tellraw @s {"text":"Sổ Thánh Đường • Ba cột đá nâng mái điện thờ: cột tây mới dựng lại sau trận cháy, cột đông nhẵn bóng không có rễ. Chỉ cột giữa còn nguyên những rễ già ôm lấy lời thề đầu tiên của Bát Chung Hiệp Ước.","color":"gold"}
execute if score @s td matches 77.. run tellraw @s {"text":"Bia Lời Thề Gốc • Trên cột giữa khắc dòng chữ đã bị cạo dở: 'Khi Mặt Trời tắt dần, đừng để một mình Ngài ôm lửa chết theo. Tám chiếc chuông có thể tự nuôi nhau — nếu có người dám cắt đứt ngai vàng cũ'.","color":"gold"}
execute if score @s td matches 78.. run tellraw @s {"text":"Bia Mùa Sinh Trưởng • Rễ cổ chỉ mở đường vào đại điện cho kẻ biết nuôi sự sống, không phải kẻ đi gặt tro.","color":"gold"}
execute if entity @s[advancements={sol:side7=true}] run tellraw @s ["",{"text":"[Thư của Miên] ","color":"aqua","clickEvent":{"action":"run_command","value":"/trigger solstory set 37"}}]
execute if score @s td matches 80.. run tellraw @s ["",{"text":"[Lời chứng] ","color":"yellow","clickEvent":{"action":"run_command","value":"/trigger solstory set 47"}},{"text":"[Dẫn Đường] ","color":"gold","clickEvent":{"action":"run_command","value":"/trigger solstory set 57"}}]
tellraw @s ["",{"text":"[Mục lục] ","color":"gray","clickEvent":{"action":"run_command","value":"/trigger solstory set 6"}}]
