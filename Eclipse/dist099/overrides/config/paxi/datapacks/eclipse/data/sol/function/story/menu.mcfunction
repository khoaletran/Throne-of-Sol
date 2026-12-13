tag @s add heard99
tellraw @s {"text":"Aurelius • Ta đã chép tên tám Hộ Vệ lên chuông. Đêm qua có kẻ khắc thêm một cái tên dưới mỗi dòng.","color":"gold"}
tellraw @s [{"text":"Aurelius  ","color":"gold"},{"text":"[Vì sao có hai kẻ giữ điện?]  ","color":"aqua","clickEvent":{"action":"run_command","value":"/trigger solstory set 1"}},{"text":"[Ta sắp gặp ai?]  ","color":"aqua","clickEvent":{"action":"run_command","value":"/trigger solstory set 2"}},{"text":"[Hỏi Kael về thế đánh]  ","color":"aqua","clickEvent":{"action":"run_command","value":"/trigger solstory set 3"}}]
