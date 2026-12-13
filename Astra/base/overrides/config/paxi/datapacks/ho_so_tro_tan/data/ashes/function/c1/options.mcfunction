execute unless score @s hs_kit matches 1 run tellraw @s {"text":"Chưa chuẩn bị Ống nhòm. Mang nó theo rồi mở lộ trình.","color":"yellow"}
execute unless score @s hs_kit matches 1 run return 0
tellraw @s {"text":"Lối nào có thể dùng trong khoảng đó?","color":"white"}
tellraw @s {"text":"Nhật ký neo đò: Đò Đông rời bến trước hồi chuông thứ hai.","color":"yellow"}
tellraw @s {"text":"Bảng hiệu lệnh: Cổng Bắc chỉ mở sau hồi chuông thứ ba.","color":"yellow"}
tellraw @s {"text":"Sổ tuần: Người mang hồ sơ đi trong khoảng giữa hồi hai và hồi ba. Hai lối duy nhất là đò Đông và cửa xả Nam.","color":"yellow"}
tellraw @s {"text":"[1] Đò Đông","color":"aqua","underlined":true,"clickEvent":{"action":"run_command","value":"/trigger ho_giai set 1"},"hoverEvent":{"action":"show_text","contents":"Bấm để chọn"}}
tellraw @s {"text":"[2] Cửa xả Nam","color":"aqua","underlined":true,"clickEvent":{"action":"run_command","value":"/trigger ho_giai set 2"},"hoverEvent":{"action":"show_text","contents":"Bấm để chọn"}}
tellraw @s {"text":"[3] Cổng Bắc","color":"aqua","underlined":true,"clickEvent":{"action":"run_command","value":"/trigger ho_giai set 3"},"hoverEvent":{"action":"show_text","contents":"Bấm để chọn"}}
