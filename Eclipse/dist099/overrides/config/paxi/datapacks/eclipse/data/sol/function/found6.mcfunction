item replace entity @s weapon.mainhand with air
scoreboard players set @s nav 7
scoreboard players set @s td 63
advancement grant @s only sol:q63
tellraw @s {"text":"Bia đá • Bảy tiếng gọi đi, không một tiếng vọng lại. Ngươi có chắc mình muốn nghe tiếng thứ tám?","color":"gold"}

execute if entity @e[tag=ruin6,tag=sol_v2,limit=1] run tellraw @s {"text": "Thánh Điện Triều Đen • Mở bốn cửa xả để đưa nước về đáy hố.", "color": "gold"}
