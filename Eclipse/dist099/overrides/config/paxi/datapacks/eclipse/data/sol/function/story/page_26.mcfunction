tellraw @s {"text":"Hồi Âm • Sao Hải Vương","color":"gold"}
execute if score @s td matches 66.. run tellraw @s {"text":"Sổ Thủy Triều • Thủy triều đen đã dâng phủ kín bậc thứ tư; bậc thứ sáu thì gãy sập từ đêm cổng Sao Thổ đóng. Người ghi chép phải đứng thu mình trên bậc thứ năm để nghe tiếng vọng cuối cùng.","color":"gold"}
execute if score @s td matches 67.. run tellraw @s {"text":"Danh Sách Đen • Chúng tôi vớt được bản mật lệnh rơi từ cổng Tu Viện: danh sách thứ tự ngắt lửa bảy cõi ngoài, kết thúc bằng Trái Đất — nơi có rễ cổ giữ chặt mạch sống cuối cùng.","color":"gold"}
execute if score @s td matches 68.. run tellraw @s {"text":"Bia Cân Áp Dưới Giếng • Ở sân trên có ba nhịp gió: gió tây, gió đông và khoảng lặng.","color":"gold"}
execute if entity @s[advancements={sol:side6=true}] run tellraw @s ["",{"text":"[Thư của Miên] ","color":"aqua","clickEvent":{"action":"run_command","value":"/trigger solstory set 36"}}]
execute if score @s td matches 70.. run tellraw @s ["",{"text":"[Lời chứng] ","color":"yellow","clickEvent":{"action":"run_command","value":"/trigger solstory set 46"}},{"text":"[Dẫn Đường] ","color":"gold","clickEvent":{"action":"run_command","value":"/trigger solstory set 56"}}]
tellraw @s ["",{"text":"[Mục lục] ","color":"gray","clickEvent":{"action":"run_command","value":"/trigger solstory set 6"}}]
