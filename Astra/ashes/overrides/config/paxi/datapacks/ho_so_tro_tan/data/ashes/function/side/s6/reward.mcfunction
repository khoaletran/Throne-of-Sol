scoreboard players set @s hs_side6 4
tellraw @s {"text":"Cọc đèn trên mái đã tắt; đường dưới núi không còn lạc vì thứ ánh sáng giả ấy.","color":"green"}
give @s minecraft:quartz 8
experience add @s 5 levels
advancement grant @s only ashes:solar/side/s6_done
