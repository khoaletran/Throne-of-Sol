scoreboard players set @s hs_side3 4
tellraw @s {"text":"Sổ đo tuyết đưa người đến đúng mái hầm. Trạm im lặng vì đội cứu hộ chuyển chuông đi cứu dân.","color":"green"}
give @s minecraft:golden_carrot 8
experience add @s 5 levels
advancement grant @s only ashes:solar/side/s3_done
