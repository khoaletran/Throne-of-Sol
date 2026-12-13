tellraw @s {"text":"Hồi Âm • Sao Thủy","color":"gold"}
execute if score @s td matches 6.. run tellraw @s {"text":"Sổ Bà Giữ Lò • Hôm chuông ngân tiếng cuối cùng, tôi tận mắt thấy thợ đúc vẫn đang rót vàng vào khuôn. Ai đó mặc áo trắng của Tu Viện đứng sau ống khói, bảo rằng ông ta đến chỉnh lại độ vang.","color":"gold"}
execute if score @s td matches 7.. run tellraw @s {"text":"Bia Xưởng Đúc • Chuông sắt chỉ được kéo lên tháp sau khi khuôn vàng đã nguội hẳn. Đêm đó người áo trắng rời đi trước lúc sắt đông — mang theo một bọc vải nặng kêu leng keng.","color":"gold"}
execute if score @s td matches 8.. run tellraw @s {"text":"Vết Khắc Dưới Giếng • Chỉ một quả chuông đã treo sẵn từ trước mới có thể ngân lên hôm ấy — quả chuông đồng.","color":"gold"}
execute if entity @s[advancements={sol:side0=true}] run tellraw @s ["",{"text":"[Thư của Miên] ","color":"aqua","clickEvent":{"action":"run_command","value":"/trigger solstory set 30"}}]
execute if score @s td matches 10.. run tellraw @s ["",{"text":"[Lời chứng] ","color":"yellow","clickEvent":{"action":"run_command","value":"/trigger solstory set 40"}},{"text":"[Dẫn Đường] ","color":"gold","clickEvent":{"action":"run_command","value":"/trigger solstory set 50"}}]
tellraw @s ["",{"text":"[Mục lục] ","color":"gray","clickEvent":{"action":"run_command","value":"/trigger solstory set 6"}}]
