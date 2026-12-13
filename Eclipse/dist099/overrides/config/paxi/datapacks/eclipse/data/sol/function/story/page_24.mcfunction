tellraw @s {"text":"Hồi Âm • Sao Thổ","color":"gold"}
execute if score @s td matches 46.. run tellraw @s {"text":"Sổ Người Gác Lăng • Mộ đức vua cũ nằm đúng giữa mộ hai người con. Xưa nay bóng vành đai quét từ tây sang đông, chạm qua vua đúng vào lượt thứ hai để báo giờ thắp hương.","color":"gold"}
execute if score @s td matches 47.. run tellraw @s {"text":"Bia Thợ Đá • Nhưng mùa này bóng đi qua mộ vua lại lóe lên một tia sáng chói bất thường — vì có một lỗ tròn bị khoét sạch giữa vành đai. Ai đủ sức khoét cả bầu trời chỉ để làm một mảnh kính?","color":"gold"}
execute if score @s td matches 48.. run tellraw @s {"text":"Bia Đồng Hồ Dưới Giếng • Vành ngoài và vành trong lệch nhau từ ngày mảnh lõi bị lấy mất.","color":"gold"}
execute if entity @s[advancements={sol:side4=true}] run tellraw @s ["",{"text":"[Thư của Miên] ","color":"aqua","clickEvent":{"action":"run_command","value":"/trigger solstory set 34"}}]
execute if score @s td matches 50.. run tellraw @s ["",{"text":"[Lời chứng] ","color":"yellow","clickEvent":{"action":"run_command","value":"/trigger solstory set 44"}},{"text":"[Dẫn Đường] ","color":"gold","clickEvent":{"action":"run_command","value":"/trigger solstory set 54"}}]
tellraw @s ["",{"text":"[Mục lục] ","color":"gray","clickEvent":{"action":"run_command","value":"/trigger solstory set 6"}}]
