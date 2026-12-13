tellraw @s {"text":"Hồi Âm • Sao Mộc","color":"gold"}
execute if score @s td matches 36.. run tellraw @s {"text":"Sổ Thợ Sét • Đồng dẫn sét thẳng xuống giếng chứa năng lượng; cột đá thì nứt toác sau cơn bão lớn. Chúng tôi hỏi vị khách từ Tu Viện sao ông ta ghi chép tên từng thợ điện vào sổ đồng.","color":"gold"}
execute if score @s td matches 37.. run tellraw @s {"text":"Bia Tháp Sấm • Ông ta đáp rằng chỉ người còn sống mới đáng được giữ tên trên chuông. Đêm đó, tên ai vừa được đọc lên thì cột thu sét cạnh nhà người ấy lập tức tắt ngấm.","color":"gold"}
execute if score @s td matches 38.. run tellraw @s {"text":"Mạch Khắc Dưới Giếng • Cả ba cột thu sét trên sân đang bị khóa chéo.","color":"gold"}
execute if entity @s[advancements={sol:side3=true}] run tellraw @s ["",{"text":"[Thư của Miên] ","color":"aqua","clickEvent":{"action":"run_command","value":"/trigger solstory set 33"}}]
execute if score @s td matches 40.. run tellraw @s ["",{"text":"[Lời chứng] ","color":"yellow","clickEvent":{"action":"run_command","value":"/trigger solstory set 43"}},{"text":"[Dẫn Đường] ","color":"gold","clickEvent":{"action":"run_command","value":"/trigger solstory set 53"}}]
tellraw @s ["",{"text":"[Mục lục] ","color":"gray","clickEvent":{"action":"run_command","value":"/trigger solstory set 6"}}]
