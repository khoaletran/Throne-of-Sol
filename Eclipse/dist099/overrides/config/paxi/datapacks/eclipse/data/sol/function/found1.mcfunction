item replace entity @s weapon.mainhand with air
scoreboard players set @s nav 2
scoreboard players set @s td 13
advancement grant @s only sol:q13
tellraw @s {"text":"Bia đá • Ai bước vào không mang mặt nạ sẽ hít phải lời hứa rỗng.","color":"gold"}

execute if entity @e[tag=ruin1,tag=sol_v2,limit=1] run tellraw @s {"text": "Thánh Đường Hơi Độc • Vặn van Thấp, Trung rồi Cao. Sai thứ tự sẽ xả hơi.", "color": "gold"}
