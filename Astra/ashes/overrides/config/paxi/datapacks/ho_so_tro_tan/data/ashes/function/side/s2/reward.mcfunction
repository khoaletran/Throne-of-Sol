scoreboard players set @s hs_side2 4
tellraw @s {"text":"Đoàn xe giấu khoản phải trả. Họ đã tìm được người cứu nạn đang ở trạm giếng.","color":"green"}
give @s minecraft:emerald 8
experience add @s 5 levels
advancement grant @s only ashes:solar/side/s2_done
