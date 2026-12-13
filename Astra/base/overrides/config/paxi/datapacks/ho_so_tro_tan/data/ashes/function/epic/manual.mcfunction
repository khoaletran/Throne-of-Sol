tellraw @s {"text":"SỔ KIẾM THỨC • Guard đỡ thường; Parrying thưởng cho gạt chuẩn. Passive phải học và gắn đúng ô.","color":"gold"}
execute unless entity @s[tag=hs_epic_primer] if dimension ashes:archive positioned -1536 103 -24 if entity @s[distance=..10] run function ashes:epic/primer
execute unless entity @s[tag=hs_epic_primer] run tellraw @s {"text":"Đến bàn của Mặt Trời trong Đài Quan Tinh để nhận sách Guard và Roll.","color":"gray"}
tellraw @s {"text":"Sách nhận một lần; lên quỹ đạo mới có thêm lựa chọn sinh tồn hoặc phản công.","color":"gray"}
