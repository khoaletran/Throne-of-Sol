tellraw @s {"text":"Hồi Âm • Sao Kim","color":"gold"}
execute if score @s td matches 16.. run tellraw @s {"text":"Sổ Thợ Van • Mùa mưa axit năm ấy, sứ giả Tu Viện bảo phải khóa van trên để tránh nước bẩn chảy vào bể chứa chung. Chúng tôi tin ông ta và khóa kín nắp đồng.","color":"gold"}
execute if score @s td matches 17.. run tellraw @s {"text":"Bia Nhà Trẻ • Van giữa bị bục từ lâu, hễ mở là khí lưu huỳnh tràn thẳng vào hầm trẻ nhỏ. Nhưng kỳ lạ là bể nước sạch ở đáy vẫn vơi đi từng đêm dù chẳng ai dùng.","color":"gold"}
execute if score @s td matches 18.. run tellraw @s {"text":"Nhật Ký Dưới Bể • Dưới đáy không có vết nứt — chỉ có một đường ống đồng mới hàn nối thẳng ngược lên cổng Tu Viện.","color":"gold"}
execute if entity @s[advancements={sol:side1=true}] run tellraw @s ["",{"text":"[Thư của Miên] ","color":"aqua","clickEvent":{"action":"run_command","value":"/trigger solstory set 31"}}]
execute if score @s td matches 20.. run tellraw @s ["",{"text":"[Lời chứng] ","color":"yellow","clickEvent":{"action":"run_command","value":"/trigger solstory set 41"}},{"text":"[Dẫn Đường] ","color":"gold","clickEvent":{"action":"run_command","value":"/trigger solstory set 51"}}]
tellraw @s ["",{"text":"[Mục lục] ","color":"gray","clickEvent":{"action":"run_command","value":"/trigger solstory set 6"}}]
