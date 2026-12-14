item replace entity @s weapon.mainhand with air
scoreboard players set @s nav 8
scoreboard players set @s td 73
advancement grant @s only sol:q73
tellraw @s {"text":"Bia đá • Chiếc chìa cuối cùng không khóa kẻ thù bên ngoài — nó khóa nỗi tuyệt vọng của chính chúng ta.","color":"gold"}

execute if entity @e[tag=ruin7,tag=sol_v2,limit=1] run tellraw @s {"text": "Đại Điện Rễ Tù • Chém vỡ ba lõi sáng trên năm rễ để mở lồng.", "color": "gold"}
