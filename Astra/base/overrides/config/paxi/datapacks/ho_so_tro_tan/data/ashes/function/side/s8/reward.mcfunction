scoreboard players set @s hs_side8 4
tellraw @s {"text":"Rồng đã kết thúc hẹn ước. Lượt này dùng bản vá Ender Dragon của Epic Fight, không cấp ấn hành tinh.","color":"green"}
give @s minecraft:end_stone 8
experience add @s 5 levels
advancement grant @s only ashes:solar/side/s8_done
