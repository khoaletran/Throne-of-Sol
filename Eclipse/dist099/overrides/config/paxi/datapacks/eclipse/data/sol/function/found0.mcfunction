item replace entity @s weapon.mainhand with air
scoreboard players set @s nav 1
scoreboard players set @s td 3
advancement grant @s only sol:q3
tellraw @s {"text":"Bia đá • Lò đã nguội. Ai gõ vào đá này sẽ đánh thức kẻ thề không mở cửa.","color":"gold"}

execute if entity @e[tag=ruin0,tag=sol_v2,limit=1] run tellraw @s {"text": "Lò Chuông Câm • Nhóm hai lò bát giác rồi gõ quả chuông treo phía trên trụ.", "color": "gold"}
